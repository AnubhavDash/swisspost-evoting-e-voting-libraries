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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray.EMPTY;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Iterator;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Factory;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Profile;
import ch.post.it.evoting.cryptoprimitives.internal.securitylevel.AEAD;
import ch.post.it.evoting.cryptoprimitives.internal.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.cryptoprimitives.math.Base32Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;

@SuppressWarnings({ "java:S117", "java:S116" })
@DisplayName("genStreamCiphertext and getStreamPlaintext with")
class StreamableSymmetricEncryptionDecryptionServiceTest {

	private final AEAD aead = SecurityLevelConfig.getSystemSecurityLevel().getSymmetricAEAD();
	private final Random random = RandomFactory.createRandom();
	private final Argon2 argon2 = Argon2Factory.createArgon2(Argon2Profile.TEST);
	private final StreamableSymmetricEncryptionDecryptionService streamableSymmetricEncryptionDecryptionService = new StreamableSymmetricEncryptionDecryptionService(
			random, argon2);

	private final byte[] BYTES = random.genRandomString(4096, Base32Alphabet.getInstance()).getBytes(StandardCharsets.UTF_8);
	private final char[] PASSWORD = "password".toCharArray();
	private final ImmutableByteArray ASSOCIATED_DATA = ImmutableByteArray.of(new byte[] { 0b11111 });

	@Test
	@DisplayName("valid values gives the expected plaintext.")
	void genStreamCiphertextAndGetStreamPlaintext() throws IOException {

		try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(BYTES);
				final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

			streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, PASSWORD, ASSOCIATED_DATA);

			try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedStream.toByteArray())) {
				final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD,
						ASSOCIATED_DATA);
				assertArrayEquals(BYTES, decryptedStream.readAllBytes());
			}
		}
	}

	@Test
	@DisplayName("different password throws an IOException.")
	void genStreamCiphertextAndGetStreamPlaintextWrongPassword() throws IOException {

		try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(BYTES);
				final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

			streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, PASSWORD, ASSOCIATED_DATA);

			try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedStream.toByteArray())) {
				final IOException exception = assertThrows(IOException.class, () -> {
					final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is,
							"ANOTHER_PASSWORD".toCharArray(), ASSOCIATED_DATA);
					decryptedStream.readAllBytes();
				});
				assertEquals("javax.crypto.AEADBadTagException: mac check in GCM failed", exception.getMessage());
			}
		}
	}

	@Test
	@DisplayName("different associated data throws an IOException.")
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

	@Test
	@DisplayName("an empty associated data gives the expected plaintext.")
	void genStreamCiphertextAndGetStreamPlaintextEmptyAssociatedData() throws IOException {

		try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(BYTES);
				final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

			streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, PASSWORD, EMPTY);

			try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedStream.toByteArray())) {
				final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, EMPTY);
				assertArrayEquals(BYTES, decryptedStream.readAllBytes());
			}
		}
	}

	@Test
	@DisplayName("an empty plaintext gives the expected empty plaintext.")
	void genStreamCiphertextAndGetStreamPlaintextEmptyPlaintext() throws IOException {

		try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(EMPTY.elements());
				final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

			streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, PASSWORD, ASSOCIATED_DATA);

			try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedStream.toByteArray())) {
				final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD,
						ASSOCIATED_DATA);
				assertArrayEquals(EMPTY.elements(), decryptedStream.readAllBytes());
			}
		}
	}

	@Test
	@DisplayName("an empty password gives the expected plaintext.")
	void genStreamCiphertextAndGetStreamPlaintextEmptyPassword() throws IOException {
		final char[] emptyPassword = new char[0];

		try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(BYTES);
				final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

			streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, emptyPassword, ASSOCIATED_DATA);

			try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedStream.toByteArray())) {
				final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, emptyPassword,
						ASSOCIATED_DATA);
				assertArrayEquals(BYTES, decryptedStream.readAllBytes());
			}
		}
	}

	@Nested
	@DisplayName("implementation aligned to spec for")
	class SpecAlignment {

		private final int NONCE_BYTE_LENGTH = aead.getNonceLengthBytes();

		@Test
		@DisplayName("genStreamCiphertext gives the expected plaintext.")
		void genStreamCiphertextSpecAlignedToSpec() throws IOException {
			final GenStreamCiphertextOutput output = genStreamCiphertextSpec(ImmutableByteArray.of(BYTES), PASSWORD, ASSOCIATED_DATA);
			final ImmutableByteArray outputByteArray = output.concat;

			try (final ByteArrayInputStream is = new ByteArrayInputStream(outputByteArray.elements())) {
				final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA);
				assertArrayEquals(BYTES, decryptedStream.readAllBytes());
			}
		}

		@Test
		@DisplayName("getStreamPlaintext gives the expected plaintext.")
		void getStreamPlaintextSpecAlignedToSpec() throws IOException {
			try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(BYTES);
					final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

				streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, PASSWORD, ASSOCIATED_DATA);

				try (final ByteArrayInputStream encryptedBytes = new ByteArrayInputStream(encryptedStream.toByteArray())) {
					final ImmutableByteArray salt = ImmutableByteArray.of(encryptedBytes.readNBytes(16));
					final ImmutableByteArray nonce = ImmutableByteArray.of(encryptedBytes.readNBytes(NONCE_BYTE_LENGTH));
					final ImmutableByteArray C = ImmutableByteArray.of(encryptedBytes.readAllBytes());

					final ImmutableByteArray plaintext = getStreamPlaintextSpec(salt, nonce, C, PASSWORD, ASSOCIATED_DATA);

					assertArrayEquals(BYTES, plaintext.elements());
				}
			}
		}

		/**
		 * Symmetrically encrypts a streamable byte array using a key derived from a password. The key derivation uses the memory-hard Argon2 PBKDF to
		 * enhance security against brute-force attacks.
		 *
		 * @param plaintext      P, the plaintext to be encrypted.
		 * @param password       the password to be used.
		 * @param associatedData associated, additional and non-encrypted input that is authenticated during encryption.
		 */
		private GenStreamCiphertextOutput genStreamCiphertextSpec(final ImmutableByteArray plaintext, final char[] password,
				final ImmutableByteArray associatedData) {

			// Input.
			final ImmutableByteArray P = plaintext;
			final ImmutableByteArray associated = associatedData;

			// Operation.
			final Argon2Hash argon2Hash = argon2.genArgon2id(streamableSymmetricEncryptionDecryptionService.toBytes(password));
			final ImmutableByteArray derivedKey = argon2Hash.tag();
			final ImmutableByteArray salt = argon2Hash.salt();

			final ImmutableByteArray nonce = random.randomBytes(NONCE_BYTE_LENGTH);
			ImmutableByteArray C = EMPTY;

			// The block size is the size of the plaintext because aead.authenticatedEncryption doesn't work for multiple blocks.
			final ImmutableByteArrayIterator iterator = new ImmutableByteArrayIterator(P, P.length());
			while (iterator.hasNext()) { // Corresponds to !endOfData(P).
				final ImmutableByteArray block = iterator.next(); // Corresponds to readNextBlock(P).
				final ImmutableByteArray encryptedBlock = aead.authenticatedEncryption(derivedKey, nonce, block, associated);

				C = ImmutableByteArray.concat(C, encryptedBlock);
			}

			return new GenStreamCiphertextOutput(ImmutableByteArray.concat(salt, nonce, C));
		}

		/**
		 * Symmetrically decrypts a streamable byte array representation of the ciphertext using a key derived from a password. The key derivation
		 * uses the memory-hard Argon2 PBKDF to enhance security against brute-force attacks.
		 *
		 * @param salt           the salt used for key derivation.
		 * @param nonce          the nonce used for decryption.
		 * @param ciphertext     C, the authenticated ciphertext to be decrypted.
		 * @param password       the password to be used.
		 * @param associatedData associated, additional and non-encrypted input that is authenticated during decryption.
		 * @return the plaintext
		 */
		private ImmutableByteArray getStreamPlaintextSpec(final ImmutableByteArray salt, final ImmutableByteArray nonce,
				final ImmutableByteArray ciphertext, final char[] password, final ImmutableByteArray associatedData) {

			// Input.
			final ImmutableByteArray C = ciphertext;
			final ImmutableByteArray associated = associatedData;

			// Operation.
			final ImmutableByteArray derivedKey = argon2.getArgon2id(streamableSymmetricEncryptionDecryptionService.toBytes(password), salt);

			ImmutableByteArray P = EMPTY;

			// The block size is the size of the ciphertext because aead.authenticatedDecryption doesn't work for multiple blocks.
			final ImmutableByteArrayIterator iterator = new ImmutableByteArrayIterator(C, C.length());
			while (iterator.hasNext()) { // Corresponds to !endOfData(C).
				final ImmutableByteArray block = iterator.next(); // Corresponds to readNextBlock(C).
				final ImmutableByteArray decryptedBlock = aead.authenticatedDecryption(derivedKey, nonce, associated, block);

				P = ImmutableByteArray.concat(P, decryptedBlock);
			}

			return P;
		}

		private static class ImmutableByteArrayIterator implements Iterator<ImmutableByteArray> {

			private final ImmutableByteArray array;
			private final int blockSize;

			private int index = 0;

			public ImmutableByteArrayIterator(final ImmutableByteArray array, final int blockSize) {
				this.array = checkNotNull(array);
				checkArgument(blockSize > 0, "blockSize must be greater than 0");
				this.blockSize = blockSize;
			}

			@Override
			public boolean hasNext() {
				return index < array.length();
			}

			@Override
			public ImmutableByteArray next() {
				checkState(hasNext(), "No more elements to iterate over.");

				final int remaining = array.length() - index;
				final int size = Math.min(blockSize, remaining);
				final byte[] block = new byte[size];
				System.arraycopy(array.elements(), index, block, 0, size);
				index += size;

				return ImmutableByteArray.of(block);
			}
		}

		private record GenStreamCiphertextOutput(ImmutableByteArray concat) {
		}
	}

	@Nested
	@DisplayName("JSON test values for")
	class JsonTestValues {

		final Random mockRandom = spy(Random.class);
		private final Argon2 argon2Standard = spy(Argon2Factory.createArgon2(Argon2Profile.STANDARD));
		private final StreamableSymmetricEncryptionDecryptionService argon2StandardEncryptionDecryptionService = new StreamableSymmetricEncryptionDecryptionService(
				mockRandom, argon2Standard);

		@ParameterizedTest()
		@DisplayName("genStreamCiphertext gives expected salt, nonce and ciphertext.")
		@MethodSource("genStreamCiphertextJsonFileArgumentProvider")
		void genStreamCiphertextJsonValues(final ImmutableByteArray P, final char[] password, final ImmutableByteArray associated,
				final ImmutableByteArray expectedSalt, final ImmutableByteArray expectedNonce, final ImmutableByteArray expectedC,
				final String description)
				throws IOException {
			// mock Random to use the same nonce as in the test file.
			when(mockRandom.randomBytes(12)).thenReturn(expectedNonce);

			// mock Argon2 to use the same salt as in the test file.
			final ImmutableByteArray passwordBytes = streamableSymmetricEncryptionDecryptionService.toBytes(password);
			final ImmutableByteArray tag = argon2Standard.getArgon2id(passwordBytes, expectedSalt);
			final Argon2Hash argon2Hash = new Argon2Hash(tag, expectedSalt);
			doReturn(argon2Hash).when(argon2Standard).genArgon2id(passwordBytes);

			try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(P.elements());
					final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {

				argon2StandardEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, password, associated);

				try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedStream.toByteArray())) {
					final ImmutableByteArray actualSalt = new ImmutableByteArray(is.readNBytes(16));
					final ImmutableByteArray actualNonce = new ImmutableByteArray(is.readNBytes(12));
					final ImmutableByteArray actualC = new ImmutableByteArray(is.readAllBytes());

					assertArrayEquals(expectedSalt.elements(), actualSalt.elements(), String.format("assertion failed for salt: %s", description));
					assertArrayEquals(expectedNonce.elements(), actualNonce.elements(), String.format("assertion failed for nonce: %s", description));
					assertArrayEquals(expectedC.elements(), actualC.elements(), String.format("assertion failed for C: %s", description));
				}
			}
		}

		@ParameterizedTest()
		@DisplayName("getStreamPlaintext gives expected plaintext.")
		@MethodSource("getStreamPlaintextJsonFileArgumentProvider")
		void getStreamPlaintextJsonValues(final ImmutableByteArray salt, final ImmutableByteArray nonce, final ImmutableByteArray C,
				final char[] password, final ImmutableByteArray associated, final ImmutableByteArray expected, final String description)
				throws IOException {
			final ImmutableByteArray encryptedBytes = ImmutableByteArray.concat(salt, nonce, C);
			try (final ByteArrayInputStream is = new ByteArrayInputStream(encryptedBytes.elements())) {
				final InputStream actual = argon2StandardEncryptionDecryptionService.getStreamPlaintext(is, password, associated);

				assertArrayEquals(expected.elements(), actual.readAllBytes(), String.format("assertion failed for: %s", description));
			}
		}

		private static Stream<Arguments> genStreamCiphertextJsonFileArgumentProvider() throws IOException {
			final URL url = StreamableSymmetricEncryptionDecryptionServiceTest.class.getResource(
					"/genStreamCiphertext/gen-stream-ciphertext.json");
			final ImmutableList<TestParameters> parametersList = ImmutableList.of(
					DomainObjectMapper.getNewInstance().readValue(url, TestParameters[].class));

			return parametersList.stream().parallel().map(testParameters -> {
				// Input.
				final JsonData input = testParameters.getInput();
				final ImmutableByteArray P = input.get("P", ImmutableByteArray.class);
				final char[] password = input.get("password", String.class).toCharArray();
				final ImmutableByteArray associated = Arrays.stream(input.get("associated", String[].class))
						.map(data -> data.getBytes(StandardCharsets.UTF_8))
						.map(ImmutableByteArray::of)
						.reduce(ImmutableByteArray.of(), ImmutableByteArray::concat);

				// Output.
				final JsonData output = testParameters.getOutput();
				final ImmutableByteArray salt = output.get("salt", ImmutableByteArray.class);
				final ImmutableByteArray nonce = output.get("nonce", ImmutableByteArray.class);
				final ImmutableByteArray C = output.get("C", ImmutableByteArray.class);

				return Arguments.of(P, password, associated, salt, nonce, C, testParameters.getDescription());
			});
		}

		private static Stream<Arguments> getStreamPlaintextJsonFileArgumentProvider() throws IOException {
			final URL url = StreamableSymmetricEncryptionDecryptionServiceTest.class.getResource(
					"/getStreamPlaintext/get-stream-plaintext.json");
			final ImmutableList<TestParameters> parametersList = ImmutableList.of(
					DomainObjectMapper.getNewInstance().readValue(url, TestParameters[].class));

			return parametersList.stream().parallel().map(testParameters -> {
				// Input.
				final JsonData input = testParameters.getInput();
				final ImmutableByteArray salt = input.get("salt", ImmutableByteArray.class);
				final ImmutableByteArray nonce = input.get("nonce", ImmutableByteArray.class);
				final ImmutableByteArray C = input.get("C", ImmutableByteArray.class);
				final char[] password = input.get("password", String.class).toCharArray();
				final ImmutableByteArray associated = Arrays.stream(input.get("associated", String[].class))
						.map(data -> data.getBytes(StandardCharsets.UTF_8))
						.map(ImmutableByteArray::of)
						.reduce(ImmutableByteArray.of(), ImmutableByteArray::concat);

				// Output.
				final JsonData output = testParameters.getOutput();
				final ImmutableByteArray P = output.get("P", ImmutableByteArray.class);

				return Arguments.of(salt, nonce, C, password, associated, P, testParameters.getDescription());
			});
		}
	}
}
