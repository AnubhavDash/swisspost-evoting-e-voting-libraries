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
package ch.post.it.evoting.evotinglibraries.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

class JarHashLoggerTest {

	@TempDir
	private static Path tempDir;
	private static Path jarFile;

	@BeforeAll
	static void setUp() {
		jarFile = tempDir.resolve("test.jar");
		final byte[] fileContent = "test content".getBytes();
		try {
			Files.write(jarFile, fileContent);
		} catch (final IOException e) {
			throw new RuntimeException(e);
		}
	}

	@Test
	void nullValueThrows() {
		assertThrows(NullPointerException.class, () -> JarHashLogger.getFingerprintLogMessage(null));
	}

	@Test
	void readBytesThrows() {
		try (final MockedStatic<Files> filesMock = mockStatic(Files.class)) {
			filesMock.when(() -> Files.readAllBytes(any()))
					.thenThrow(IOException.class);
			assertThrows(IOException.class, () -> JarHashLogger.getFingerprintLogMessage(jarFile));
		}
	}

	@Test
	void messageDigestThrows() {
		try (final MockedStatic<MessageDigest> messageDigestMock = mockStatic(MessageDigest.class)) {
			messageDigestMock.when(() -> MessageDigest.getInstance(any()))
					.thenThrow(NoSuchAlgorithmException.class);
			assertThrows(NoSuchAlgorithmException.class, () -> JarHashLogger.getFingerprintLogMessage(jarFile));
		}
	}

	@Test
	void happyPath() throws IOException, NoSuchAlgorithmException {
		final String fingerprintLogMessage = JarHashLogger.getFingerprintLogMessage(jarFile);
		assertEquals("JAR SHA-256 Fingerprint. [path: " + jarFile + ", hash: 6ae8a75555209fd6c44157c0aed8016e763ff435a19cf186f76863140143ff72]", fingerprintLogMessage);
	}

}
