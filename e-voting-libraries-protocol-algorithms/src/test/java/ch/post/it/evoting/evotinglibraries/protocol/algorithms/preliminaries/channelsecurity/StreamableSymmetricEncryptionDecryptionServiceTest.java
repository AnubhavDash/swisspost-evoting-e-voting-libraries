/*
 * (c) Copyright 2024 Swiss Post Ltd.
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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.channelsecurity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.cryptoprimitives.internal.math.RandomService;
import ch.post.it.evoting.cryptoprimitives.math.Base32Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;

class StreamableSymmetricEncryptionDecryptionServiceTest {
	private final Argon2 argon2 = Argon2Factory.createArgon2(Argon2Profile.TEST);
	private final Random random = new RandomService();
	private final StreamableSymmetricEncryptionDecryptionService streamableSymmetricEncryptionDecryptionService = new StreamableSymmetricEncryptionDecryptionService(random, argon2);

	private final byte[] BYTES = random.genRandomString(4096, Base32Alphabet.getInstance()).getBytes(StandardCharsets.UTF_8);
	private final char[] PASSWORD = "password".toCharArray();

	private final ImmutableByteArray ASSOCIATED_DATA = ImmutableByteArray.EMPTY;

	@Test
	void genStreamCiphertextAndGetStreamPlaintext() throws IOException {

		try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(BYTES);
				final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

			streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, PASSWORD, ASSOCIATED_DATA);

			try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedStream.toByteArray())) {
				final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA);
				assertArrayEquals(BYTES, decryptedStream.readAllBytes());
			}
		}
	}

	@Test
	void genStreamCiphertextAndGetStreamPlaintextWrongPassword() throws IOException {

		try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(BYTES);
				final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

			streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, PASSWORD, ASSOCIATED_DATA);

			try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedStream.toByteArray())) {
				final IOException exception = assertThrows(IOException.class, () -> {
					final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, "ANOTHER_PASSWORD".toCharArray(),
							ASSOCIATED_DATA);
					decryptedStream.readAllBytes();
				});
				assertEquals("javax.crypto.AEADBadTagException: mac check in GCM failed", exception.getMessage());
			}
		}
	}

	@Test
	void genStreamCiphertextAndGetStreamPlaintextWrongAssociatedData() throws IOException {

		try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(BYTES);
				final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

			streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, PASSWORD, ASSOCIATED_DATA);

			try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedStream.toByteArray())) {
				final IOException exception = assertThrows(IOException.class, () -> {
					final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD,
							ImmutableByteArray.of((byte) 1, (byte) 2, (byte) 3));
					decryptedStream.readAllBytes();
				});
				assertEquals("javax.crypto.AEADBadTagException: mac check in GCM failed", exception.getMessage());
			}
		}
	}
}
