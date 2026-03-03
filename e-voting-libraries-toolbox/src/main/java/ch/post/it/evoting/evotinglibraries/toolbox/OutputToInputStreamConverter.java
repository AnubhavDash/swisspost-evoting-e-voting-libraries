/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
 * Class that helps to convert an OutputStream to an InputStream without caring of threads.
 * Exception that occurs in the writing thread are caught and rethrown in the main thread.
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

	private final PipedOutputStream pipedOutputStream;
	private final PipedInputStream pipedInputStream;

	private Throwable outputStreamException;
	private boolean outputStreamExceptionProcessed = false;

	private final CountDownLatch outputProcessBeginLatch = new CountDownLatch(1);
	private final CountDownLatch outputProcessFinishLatch = new CountDownLatch(1);

	/**
	 * Creates a new converter. Cannot be reused.
	 * @throws IOException When the initialization of the streams fails.
	 */
	public OutputToInputStreamConverter() throws IOException {

		// Initialize the piped input stream. Wrap some calls to manage the throw of detected output stream exception
		pipedInputStream = new PipedInputStream() {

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
	 * Converts an OutputStream to an InputStream
	 * @param outputStreamWriteCode a consumer giving the OutputStream where data should be written.
	 * @return the resulting InputStream
	 */
	public InputStream convert(final Consumer<OutputStream> outputStreamWriteCode) {
		final Thread thread = new Thread(() -> {
			try (pipedOutputStream) {
				outputProcessBeginLatch.countDown();
				outputStreamWriteCode.accept(pipedOutputStream);
			} catch (final IOException e) {
				throw new UncheckedIOException(e);
			} finally {
				outputProcessFinishLatch.countDown();
			}
		});
		thread.setUncaughtExceptionHandler((t, e) -> outputStreamException = e);
		thread.start();

		return pipedInputStream;
	}

	@Override
	public void close() throws IOException {
		pipedOutputStream.close();
		pipedInputStream.close();
	}
}
