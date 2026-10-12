/*
 * (c) Copyright 2026 Swiss Post Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ch.post.it.evoting.evotinglibraries.toolbox;

import static com.google.common.base.Preconditions.checkArgument;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.UncheckedIOException;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

/**
 * Class that helps to convert an OutputStream to an InputStream without caring of threads. Exception that occurs in the writing thread are caught and
 * rethrown in the main thread.
 *
 * <pre>
 * [ Writing Thread ]                       [ Main Thread ]
 *       |                                        |
 *       | writes in the pipe                     | reads from the pipe
 *       v                                        ^
 * +-----------------+                     +------------------+
 * |  OutputStream   |   ----------------> |    InputStream   |
 * +-----------------+                      +-----------------+
 * </pre>
 *
 * @see OutputStream
 * @see InputStream
 */
public class OutputToInputStreamConverter implements Closeable {

	private static final int DEFAULT_PIPE_SIZE = 1024 * 1024;

	private final PipedOutputStream pipedOutputStream;
	private final PipedInputStream pipedInputStream;

	private Throwable outputStreamException;
	private boolean outputStreamExceptionProcessed = false;

	private final CountDownLatch outputProcessBeginLatch = new CountDownLatch(1);
	private final CountDownLatch outputProcessFinishLatch = new CountDownLatch(1);

	/**
	 * Creates a new converter with the default pipe buffer size of 1 MB. Cannot be reused.
	 *
	 * @throws IOException if the initialization of the streams fails.
	 */
	public OutputToInputStreamConverter() throws IOException {
		this(DEFAULT_PIPE_SIZE);
	}

	/**
	 * Creates a new converter with the given pipe buffer size. Cannot be reused.
	 *
	 * @param pipeSize the size of the pipe's buffer, in bytes. Must be strictly positive.
	 * @throws IOException              if the initialization of the streams fails.
	 * @throws IllegalArgumentException if {@code pipeSize <= 0}.
	 */
	public OutputToInputStreamConverter(final int pipeSize) throws IOException {
		checkArgument(pipeSize > 0, "The pipe size must be strictly positive. [pipeSize: %s]", pipeSize);

		// Initialize the piped input stream. Wrap some calls to manage the throw of detected output stream exception
		pipedInputStream = new PipedInputStream(pipeSize) {

			@Override
			public synchronized int read() throws IOException {
				// Ensure the output stream starts the conversion
				awaitLatch(outputProcessBeginLatch);
				return wrapCall(super::read);
			}

			@Override
			public void close() throws IOException {
				// Ensure the output stream finishes the conversion
				awaitLatch(outputProcessFinishLatch);
				wrapCall(() -> {
					super.close();
					return 0;
				});
			}

			private void awaitLatch(final CountDownLatch latch) throws IOException {
				try {
					latch.await();
				} catch (final InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IOException(e);
				}
			}

			private <T> T wrapCall(final Callable<T> callable) throws IOException {
				T result = null;
				IOException inputStreamException = null;
				try {
					result = callable.call();
				} catch (final Exception e) {
					inputStreamException = (e instanceof final IOException ioException) ? ioException : new IOException(e);
				}

				handleExceptions(inputStreamException);
				return result;
			}

			private void handleExceptions(final IOException inputStreamException) throws IOException {
				if (outputStreamException != null && !outputStreamExceptionProcessed) {
					throwOutputStreamException(inputStreamException);
				}

				if (inputStreamException != null) {
					throw inputStreamException;
				}
			}

			private void throwOutputStreamException(final IOException inputStreamException) throws IOException {
				outputStreamExceptionProcessed = true;
				if (inputStreamException != null) {
					outputStreamException.addSuppressed(inputStreamException);
				}
				throw new IOException(outputStreamException.getMessage(), outputStreamException);
			}
		};

		// Initialize the piped output stream and connect it to the piped input stream
		pipedOutputStream = new PipedOutputStream(pipedInputStream);
	}

	/**
	 * Converts an OutputStream to an InputStream by writing data in a background thread.
	 * <p>
	 * The exception is stored before closing the pipe so that the reader always sees it when it detects end-of-stream. This eliminates a race between
	 * the writer thread dying and the reader checking for errors.
	 *
	 * @param outputStreamWriteCode a consumer giving the OutputStream where data should be written.
	 * @return the resulting InputStream
	 */
	@SuppressWarnings("java:S1181")
	public InputStream convert(final Consumer<OutputStream> outputStreamWriteCode) {
		final Thread thread = new Thread(() -> {
			try {
				outputProcessBeginLatch.countDown();
				outputStreamWriteCode.accept(pipedOutputStream);
			} catch (final Throwable t) {
				// Record the exception BEFORE closing the pipe so the reader always sees it.
				outputStreamException = t;
			} finally {
				// Manual close (instead of try-with-resources) so we can record the exception before signalling EOF.
				// Also, safely handles close() failures if the stream is ever wrapped with a decorator (e.g. BufferedOutputStream).
				try {
					pipedOutputStream.close();
				} catch (final IOException e) {
					if (outputStreamException != null) {
						outputStreamException.addSuppressed(e);
					} else {
						outputStreamException = new UncheckedIOException(e);
					}
				}
				outputProcessFinishLatch.countDown();
			}
		}, "piped-stream-writer");
		thread.setDaemon(true);
		thread.start();

		return pipedInputStream;
	}

	@Override
	public void close() throws IOException {
		pipedOutputStream.close();
		pipedInputStream.close();
	}
}
