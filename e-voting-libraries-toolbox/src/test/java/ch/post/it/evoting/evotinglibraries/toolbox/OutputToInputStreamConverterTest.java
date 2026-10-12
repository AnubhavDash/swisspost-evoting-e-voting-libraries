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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.google.common.base.Throwables;

@DisplayName("OutputToInputStreamConverter")
class OutputToInputStreamConverterTest {

	private static final String EXCEPTION_MESSAGE = "exception message";

	private static final SecureRandom random = new SecureRandom();

	@Nested
	@DisplayName("constructed with")
	class ConstructorTest {

		@ParameterizedTest()
		@ValueSource(ints = { 0, -1 })
		@DisplayName("a non-positive pipe size throws IllegalArgumentException")
		@SuppressWarnings("resource") // An exception is expected to be thrown, so the resource is not created.
		void rejectsNonPositivePipeSize(final int pipeSize) {
			final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
				() -> new OutputToInputStreamConverter(pipeSize));
			assertEquals("The pipe size must be strictly positive. [pipeSize: %s]".formatted(pipeSize), exception.getMessage());
		}
	}

	@Nested
	@DisplayName("convert with")
	class ConvertTest {

		@ParameterizedTest()
		@ValueSource(ints = { 0, 1, 1024, 10 * 1024 * 1024 })
		@DisplayName("a valid writer returns all the written bytes")
		@Timeout(value = 10, unit = TimeUnit.SECONDS)
		void happyPath(final int length) throws IOException {
			final byte[] bytes = new byte[length];
			random.nextBytes(bytes);

			try (final OutputToInputStreamConverter converter = new OutputToInputStreamConverter();
					final InputStream is = converter.convert(os -> {
						try {
							os.write(bytes);
						} catch (final IOException e) {
							throw new UncheckedIOException(e);
						}
					})) {

				final byte[] result = is.readAllBytes();
				assertArrayEquals(bytes, result);
			}
		}

		@ParameterizedTest()
		@ValueSource(ints = { 1, 16, 1024 })
		@DisplayName("a small custom pipe size returns all the written bytes")
		@Timeout(value = 10, unit = TimeUnit.SECONDS)
		void happyPathWithCustomPipeSize(final int pipeSize) throws IOException {
			final byte[] bytes = new byte[10 * 1024];
			random.nextBytes(bytes);

			try (final OutputToInputStreamConverter converter = new OutputToInputStreamConverter(pipeSize);
					final InputStream is = converter.convert(os -> {
						try {
							os.write(bytes);
						} catch (final IOException e) {
							throw new UncheckedIOException(e);
						}
					})) {

				final byte[] result = is.readAllBytes();
				assertArrayEquals(bytes, result);
			}
		}

		@ParameterizedTest()
		@ValueSource(ints = { 0, 1, 1024 })
		@DisplayName("a writer that fails surfaces the exception to the reader")
		@Timeout(value = 10, unit = TimeUnit.SECONDS)
		void writerFailureIsSurfacedToReader(final int length) throws IOException {
			final byte[] bytes = new byte[length];
			random.nextBytes(bytes);

			try (final OutputToInputStreamConverter converter = new OutputToInputStreamConverter();
					final InputStream is = converter.convert(os -> {
						try {
							os.write(bytes);
						} catch (final IOException e) {
							throw new UncheckedIOException(e);
						}
						throw new RuntimeException(EXCEPTION_MESSAGE);
					})) {

				final IOException exception = assertThrowsExactly(IOException.class, is::readAllBytes);
				assertEquals(EXCEPTION_MESSAGE, exception.getMessage());
				assertEquals(EXCEPTION_MESSAGE, Throwables.getRootCause(exception).getMessage());
			}
		}

		@Test
		@DisplayName("a writer that fails after exceeding the pipe size still surfaces the exception")
		@Timeout(value = 10, unit = TimeUnit.SECONDS)
		void writerFailingAfterExceedingPipeSizeSurfacesException() throws IOException {
			final int pipeSize = 16;
			final byte[] bytes = new byte[pipeSize * 4];
			random.nextBytes(bytes);

			try (final OutputToInputStreamConverter converter = new OutputToInputStreamConverter(pipeSize);
					final InputStream is = converter.convert(os -> {
						try {
							os.write(bytes);
						} catch (final IOException e) {
							throw new UncheckedIOException(e);
						}
						throw new RuntimeException(EXCEPTION_MESSAGE);
					})) {

				final IOException exception = assertThrowsExactly(IOException.class, is::readAllBytes);
				assertEquals(EXCEPTION_MESSAGE, exception.getMessage());
				assertEquals(EXCEPTION_MESSAGE, Throwables.getRootCause(exception).getMessage());
			}
		}

		@Test
		@DisplayName("a null writer is surfaced as an exception to the reader")
		@Timeout(value = 10, unit = TimeUnit.SECONDS)
		void nullWriterIsSurfacedToReader() throws IOException {
			try (final OutputToInputStreamConverter converter = new OutputToInputStreamConverter();
					final InputStream is = converter.convert(null)) {

				final IOException exception = assertThrowsExactly(IOException.class, is::readAllBytes);
				assertInstanceOf(NullPointerException.class, Throwables.getRootCause(exception));
			}
		}
	}
}
