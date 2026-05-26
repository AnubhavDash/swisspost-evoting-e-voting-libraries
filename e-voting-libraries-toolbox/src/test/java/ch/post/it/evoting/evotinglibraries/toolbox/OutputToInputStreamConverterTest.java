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
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.google.common.base.Throwables;

class OutputToInputStreamConverterTest {

	private static final String EXCEPTION_MESSAGE = "exception message";

	private static final SecureRandom random = new SecureRandom();

	@ParameterizedTest()
	@ValueSource(ints = { 0, 1, 1024, 10 * 1024 * 1024 })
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
	@ValueSource(ints = { 0, 1, 1024 })
	@Timeout(value = 10, unit = TimeUnit.SECONDS)
	void shouldThrowsOutputStreamException(final int length) throws IOException {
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
			assertEquals(EXCEPTION_MESSAGE, Throwables.getRootCause(exception).getMessage());
		}
	}
}
