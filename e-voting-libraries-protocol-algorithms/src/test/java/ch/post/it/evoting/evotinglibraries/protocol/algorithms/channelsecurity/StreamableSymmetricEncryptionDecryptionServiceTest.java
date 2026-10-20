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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray.EMPTY;
import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.MAX_CIPHERTEXT_BYTE_LENGTH;
import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.MAX_PLAINTEXT_BYTE_LENGTH;
import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validateCiphertextSize;
import static ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity.StreamableSymmetricEncryptionDecryptionService.validatePlaintextSize;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import javax.crypto.AEADBadTagException;

import org.bouncycastle.crypto.io.InvalidCipherTextIOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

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
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@SuppressWarnings({ "java:S117", "java:S116" })
@DisplayName("StreamableSymmetricEncryptionDecryptionService with")
class StreamableSymmetricEncryptionDecryptionServiceTest {

	private final AEAD aead = SecurityLevelConfig.getSystemSecurityLevel().getSymmetricAEAD();
	private final Random random = RandomFactory.createRandom();
	private final Argon2 argon2 = Argon2Factory.createArgon2(Argon2Profile.TEST);
	private final StreamableSymmetricEncryptionDecryptionService streamableSymmetricEncryptionDecryptionService = new StreamableSymmetricEncryptionDecryptionService(
			random, argon2);

	private final byte[] BYTES = random.genRandomString(4096, Base32Alphabet.getInstance()).getBytes(StandardCharsets.UTF_8);
	private final char[] PASSWORD = "password".toCharArray();
	private final ImmutableByteArray ASSOCIATED_DATA = ImmutableByteArray.of(new byte[] { 0b11111 });

	private static final int SALT_LENGTH = 16;
	private static final int NONCE_LENGTH = 12;
	private static final int TAG_LENGTH = 16;
	private static final int HEADER_LENGTH = SALT_LENGTH + NONCE_LENGTH;
	private static final int FORMAT_OVERHEAD = HEADER_LENGTH + TAG_LENGTH;

	@Test
	@DisplayName("size limits match NIST SP 800-38D and the salt || nonce || C format.")
	void sizeLimits() {
		// See NIST SP 800-38D (https://doi.org/10.6028/NIST.SP.800-38D page 8)
		assertEquals(((1L << 39) - 256) / 8, MAX_PLAINTEXT_BYTE_LENGTH);
		assertEquals(MAX_PLAINTEXT_BYTE_LENGTH + FORMAT_OVERHEAD, MAX_CIPHERTEXT_BYTE_LENGTH);
	}

	@Nested
	@DisplayName("validatePlaintextSize and validateCiphertextSize with")
	class ValidateSize {

		private static final String PLAINTEXT_SIZE_EXCEEDED = "The plaintext size exceeds the maximum size supported by AES-GCM.";
		private static final String CIPHERTEXT_SIZE_EXCEEDED = "The ciphertext size exceeds the maximum size supported by AES-GCM.";

		@Nested
		@DisplayName("a length")
		class LengthChecks {

			@Test
			@DisplayName("plaintext length at the limit does not throw.")
			void plaintextLengthAtLimit() {
				assertDoesNotThrow(() -> validatePlaintextSize(MAX_PLAINTEXT_BYTE_LENGTH));
			}

			@Test
			@DisplayName("plaintext length above the limit throws a FailedValidationException.")
			void plaintextLengthAboveLimit() {
				final FailedValidationException exception = assertThrowsExactly(FailedValidationException.class,
						() -> validatePlaintextSize(MAX_PLAINTEXT_BYTE_LENGTH + 1));
				assertTrue(exception.getMessage().startsWith(PLAINTEXT_SIZE_EXCEEDED));
			}

			@Test
			@DisplayName("ciphertext length at the limit does not throw.")
			void ciphertextLengthAtLimit() {
				assertDoesNotThrow(() -> validateCiphertextSize(MAX_CIPHERTEXT_BYTE_LENGTH));
			}

			@Test
			@DisplayName("ciphertext length above the limit throws a FailedValidationException.")
			void ciphertextLengthAboveLimit() {
				final FailedValidationException exception = assertThrowsExactly(FailedValidationException.class,
						() -> validateCiphertextSize(MAX_CIPHERTEXT_BYTE_LENGTH + 1));
				assertTrue(exception.getMessage().startsWith(CIPHERTEXT_SIZE_EXCEEDED));
			}

			@Test
			@DisplayName("negative plaintext length throws an IllegalArgumentException.")
			void negativePlaintextLength() {
				assertThrowsExactly(IllegalArgumentException.class, () -> validatePlaintextSize(-1));
			}

			@Test
			@DisplayName("negative ciphertext length throws an IllegalArgumentException.")
			void negativeCiphertextLength() {
				assertThrowsExactly(IllegalArgumentException.class, () -> validateCiphertextSize(-1));
			}
		}

		@Nested
		@DisplayName("a file")
		class FileChecks {

			@TempDir
			Path tempDir;

			@Test
			@DisplayName("null plaintext file throws a NullPointerException.")
			void nullPlaintextFile() {
				assertThrowsExactly(NullPointerException.class, () -> validatePlaintextSize(null));
			}

			@Test
			@DisplayName("small plaintext file does not throw.")
			void smallPlaintextFile() throws IOException {
				final Path file = Files.write(tempDir.resolve("plaintext"), BYTES);
				assertDoesNotThrow(() -> validatePlaintextSize(file));
			}

			@Test
			@DisplayName("plaintext file above the limit throws a FailedValidationException containing the path.")
			void plaintextFileAboveLimit() throws IOException {
				final Path file = createFileWithoutTakingDiskSpace("plaintext", MAX_PLAINTEXT_BYTE_LENGTH + 1);
				final FailedValidationException exception = assertThrowsExactly(FailedValidationException.class, () -> validatePlaintextSize(file));
				assertTrue(exception.getMessage().startsWith(PLAINTEXT_SIZE_EXCEEDED));
				assertTrue(exception.getMessage().contains(file.toString()));
			}

			@Test
			@DisplayName("missing plaintext file throws an UncheckedIOException.")
			void missingPlaintextFile() {
				final Path file = tempDir.resolve("missing");
				assertThrowsExactly(UncheckedIOException.class, () -> validatePlaintextSize(file));
			}

			@Test
			@DisplayName("null ciphertext file throws a NullPointerException.")
			void nullCiphertextFile() {
				assertThrowsExactly(NullPointerException.class, () -> validateCiphertextSize(null));
			}

			@Test
			@DisplayName("small ciphertext file does not throw.")
			void smallCiphertextFile() throws IOException {
				final Path file = Files.write(tempDir.resolve("ciphertext"), BYTES);
				assertDoesNotThrow(() -> validateCiphertextSize(file));
			}

			@Test
			@DisplayName("ciphertext file above the limit throws a FailedValidationException containing the path.")
			void ciphertextFileAboveLimit() throws IOException {
				final Path file = createFileWithoutTakingDiskSpace("ciphertext", MAX_CIPHERTEXT_BYTE_LENGTH + 1);
				final FailedValidationException exception = assertThrowsExactly(FailedValidationException.class, () -> validateCiphertextSize(file));
				assertTrue(exception.getMessage().startsWith(CIPHERTEXT_SIZE_EXCEEDED));
				assertTrue(exception.getMessage().contains(file.toString()));
			}

			@Test
			@DisplayName("missing ciphertext file throws an UncheckedIOException.")
			void missingCiphertextFile() {
				final Path file = tempDir.resolve("missing");
				assertThrowsExactly(UncheckedIOException.class, () -> validateCiphertextSize(file));
			}

			private Path createFileWithoutTakingDiskSpace(final String name, final long size) throws IOException {
				final Path file = tempDir.resolve(name);
				try (final FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE,
						StandardOpenOption.SPARSE)) {
					channel.write(ByteBuffer.wrap(new byte[] { 1 }), size - 1);
				}
				return file;
			}
		}
	}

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
				final InvalidCipherTextIOException exception = assertThrowsExactly(InvalidCipherTextIOException.class,
						() -> streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, "ANOTHER_PASSWORD".toCharArray(),
								ASSOCIATED_DATA).readAllBytes());

				assertInstanceOf(AEADBadTagException.class, exception.getCause());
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
				final InvalidCipherTextIOException exception = assertThrowsExactly(InvalidCipherTextIOException.class,
						() -> streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD,
								ImmutableByteArray.of((byte) 1, (byte) 2, (byte) 3)).readAllBytes());

				assertInstanceOf(AEADBadTagException.class, exception.getCause());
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

	@ParameterizedTest(name = "with {0}")
	@MethodSource("ciphertextCorruptions")
	@DisplayName("a corrupted ciphertext is rejected with an AEADBadTagException cause when the whole stream is read.")
	void genStreamCiphertextAndGetStreamPlaintextCorruptedRejectedOnFullRead(final String description, final UnaryOperator<byte[]> corruption)
			throws IOException {
		final byte[] ciphertext = encrypt(BYTES, PASSWORD, ASSOCIATED_DATA);
		final byte[] corrupted = corruption.apply(ciphertext);

		try (final ByteArrayInputStream is = new ByteArrayInputStream(corrupted)) {
			final InvalidCipherTextIOException exception = assertThrowsExactly(InvalidCipherTextIOException.class,
					() -> streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA).readAllBytes(),
					"expected an authentication failure for %s".formatted(description));
			assertInstanceOf(AEADBadTagException.class, exception.getCause(), "expected an AEADBadTagException cause for %s".formatted(description));
		}
	}

	@Test
	@DisplayName("an authentication failure surfaces as an IOException caused by a GeneralSecurityException.")
	void genStreamCiphertextAndGetStreamPlaintextAuthenticationFailureExceptionContract() throws IOException {
		final byte[] ciphertext = encrypt(BYTES, PASSWORD, ASSOCIATED_DATA);
		final byte[] tampered = flipAt(ciphertext, ciphertext.length - 1);

		try (final ByteArrayInputStream is = new ByteArrayInputStream(tampered)) {
			final Throwable thrown = assertThrowsExactly(InvalidCipherTextIOException.class,
					() -> streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA).readAllBytes());
			assertInstanceOf(IOException.class, thrown);
			assertInstanceOf(GeneralSecurityException.class, thrown.getCause());
		}
	}

	@Test
	@DisplayName("a partial read of a large payload followed by a close throws.")
	void genStreamCiphertextAndGetStreamPlaintextCloseAfterPartialReadThrows() throws IOException {
		final byte[] ciphertext = encrypt(deterministicBytes(64 * 1024), PASSWORD, ASSOCIATED_DATA);

		try (final ByteArrayInputStream is = new ByteArrayInputStream(ciphertext)) {
			final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA);

			assertDoesNotThrow(() -> decryptedStream.readNBytes(1));
			assertThrowsExactly(InvalidCipherTextIOException.class, decryptedStream::close);
		}
	}

	@Test
	@DisplayName("a close without reading throws.")
	void genStreamCiphertextAndGetStreamPlaintextCloseWithoutReadingThrows() throws IOException {
		final byte[] ciphertext = encrypt(deterministicBytes(64 * 1024), PASSWORD, ASSOCIATED_DATA);

		try (final ByteArrayInputStream is = new ByteArrayInputStream(ciphertext)) {
			final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA);

			assertThrowsExactly(InvalidCipherTextIOException.class, decryptedStream::close);
		}
	}

	@Test
	@DisplayName("a partial read of a tampered large payload followed by a close throws.")
	void genStreamCiphertextAndGetStreamPlaintextTamperedCloseAfterPartialReadThrows() throws IOException {
		final byte[] ciphertext = encrypt(deterministicBytes(64 * 1024), PASSWORD, ASSOCIATED_DATA);
		final byte[] tampered = flipAt(ciphertext, ciphertext.length - 1);

		try (final ByteArrayInputStream is = new ByteArrayInputStream(tampered)) {
			final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA);

			assertDoesNotThrow(() -> decryptedStream.readNBytes(1));
			assertThrowsExactly(InvalidCipherTextIOException.class, decryptedStream::close);
		}
	}

	@Test
	@DisplayName("a close after a full read is idempotent and does not throw.")
	void genStreamCiphertextAndGetStreamPlaintextDoubleCloseAfterFullReadDoesNotThrow() throws IOException {
		final byte[] ciphertext = encrypt(BYTES, PASSWORD, ASSOCIATED_DATA);

		try (final ByteArrayInputStream is = new ByteArrayInputStream(ciphertext)) {
			final InputStream decryptedStream = streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA);

			assertArrayEquals(BYTES, decryptedStream.readAllBytes());
			assertDoesNotThrow(decryptedStream::close);
			assertDoesNotThrow(decryptedStream::close);
		}
	}

	@ParameterizedTest(name = "a plaintext of {0} bytes")
	@ValueSource(ints = { 0, 1, 15, 16, 17, 511, 512, 513 })
	@DisplayName("a block-boundary plaintext round-trips and tampering is detected.")
	void genStreamCiphertextAndGetStreamPlaintextBlockBoundary(final int length) throws IOException {
		final byte[] plaintext = deterministicBytes(length);
		final byte[] ciphertext = encrypt(plaintext, PASSWORD, ASSOCIATED_DATA);

		try (final ByteArrayInputStream is = new ByteArrayInputStream(ciphertext)) {
			assertArrayEquals(plaintext,
					streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA).readAllBytes());
		}

		final byte[] tampered = flipAt(ciphertext, ciphertext.length - 1);
		try (final ByteArrayInputStream is = new ByteArrayInputStream(tampered)) {
			final InvalidCipherTextIOException exception = assertThrowsExactly(InvalidCipherTextIOException.class,
					() -> streamableSymmetricEncryptionDecryptionService.getStreamPlaintext(is, PASSWORD, ASSOCIATED_DATA).readAllBytes());
			assertInstanceOf(AEADBadTagException.class, exception.getCause());
		}
	}

	@ParameterizedTest(name = "a plaintext of {0} bytes")
	@ValueSource(ints = { 0, 1, 16, 100, 4096 })
	@DisplayName("the ciphertext length equals the plaintext length plus the format overhead.")
	void genStreamCiphertextCiphertextLength(final int length) throws IOException {
		final byte[] ciphertext = encrypt(deterministicBytes(length), PASSWORD, ASSOCIATED_DATA);

		assertEquals(length + FORMAT_OVERHEAD, ciphertext.length);
	}

	private byte[] encrypt(final byte[] plaintext, final char[] password, final ImmutableByteArray associatedData) throws IOException {
		try (final ByteArrayInputStream dataStream = new ByteArrayInputStream(plaintext);
				final ByteArrayOutputStream encryptedStream = new ByteArrayOutputStream()) {
			streamableSymmetricEncryptionDecryptionService.genStreamCiphertext(encryptedStream, dataStream, password, associatedData);
			return encryptedStream.toByteArray();
		}
	}

	private static Stream<Arguments> ciphertextCorruptions() {
		return Stream.of(
				corruption("a bit flipped in the salt", input -> flipAt(input, 0)),
				corruption("a bit flipped in the nonce", input -> flipAt(input, SALT_LENGTH)),
				corruption("a bit flipped in the first ciphertext block", input -> flipAt(input, HEADER_LENGTH)),
				corruption("a bit flipped in a middle ciphertext block",
						input -> flipAt(input, HEADER_LENGTH + (input.length - FORMAT_OVERHEAD) / 2)),
				corruption("a bit flipped in the authentication tag", input -> flipAt(input, input.length - 1)),
				corruption("the whole authentication tag removed", input -> Arrays.copyOf(input, input.length - TAG_LENGTH)),
				corruption("the last authentication tag byte removed", input -> Arrays.copyOf(input, input.length - 1)),
				corruption("the ciphertext truncated in the middle",
						input -> Arrays.copyOf(input, HEADER_LENGTH + (input.length - FORMAT_OVERHEAD) / 2)),
				corruption("trailing garbage appended after the tag", StreamableSymmetricEncryptionDecryptionServiceTest::appendGarbage));
	}

	private static Arguments corruption(final String description, final UnaryOperator<byte[]> operator) {
		return Arguments.of(description, operator);
	}

	private static byte[] deterministicBytes(final int length) {
		final byte[] bytes = new byte[length];
		for (int i = 0; i < length; i++) {
			bytes[i] = (byte) (i % 256);
		}
		return bytes;
	}

	private static byte[] flipAt(final byte[] input, final int index) {
		final byte[] copy = input.clone();
		copy[index] ^= 0x01;
		return copy;
	}

	private static byte[] appendGarbage(final byte[] input) {
		final byte[] copy = Arrays.copyOf(input, input.length + 4);
		Arrays.fill(copy, input.length, copy.length, (byte) 0x13);
		return copy;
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

		private static Stream<Arguments> genStreamCiphertextJsonFileArgumentProvider() {
			final InputStream inputStream = StreamableSymmetricEncryptionDecryptionServiceTest.class.getResourceAsStream(
					"/gen-stream-ciphertext.json");
			final ImmutableList<TestParameters> parametersList = ImmutableList.of(
					DomainJsonMapper.getNewInstance().readValue(inputStream, TestParameters[].class));

			return parametersList.stream().parallel().map(testParameters -> {
				// Input.
				final JsonData input = testParameters.getInput();
				final ImmutableByteArray P = input.get("P", ImmutableByteArray.class);
				final char[] password = input.get("password", String.class).toCharArray();
				final ImmutableByteArray associated = input.get("associated", ImmutableByteArray.class);

				// Output.
				final JsonData output = testParameters.getOutput();
				final ImmutableByteArray salt = output.get("salt", ImmutableByteArray.class);
				final ImmutableByteArray nonce = output.get("nonce", ImmutableByteArray.class);
				final ImmutableByteArray C = output.get("C", ImmutableByteArray.class);

				return Arguments.of(P, password, associated, salt, nonce, C, testParameters.getDescription());
			});
		}

		private static Stream<Arguments> getStreamPlaintextJsonFileArgumentProvider() {
			final InputStream inputStream = StreamableSymmetricEncryptionDecryptionServiceTest.class.getResourceAsStream(
					"/get-stream-plaintext.json");
			final ImmutableList<TestParameters> parametersList = ImmutableList.of(
					DomainJsonMapper.getNewInstance().readValue(inputStream, TestParameters[].class));

			return parametersList.stream().parallel().map(testParameters -> {
				// Input.
				final JsonData input = testParameters.getInput();
				final ImmutableByteArray salt = input.get("salt", ImmutableByteArray.class);
				final ImmutableByteArray nonce = input.get("nonce", ImmutableByteArray.class);
				final ImmutableByteArray C = input.get("C", ImmutableByteArray.class);
				final char[] password = input.get("password", String.class).toCharArray();
				final ImmutableByteArray associated = input.get("associated", ImmutableByteArray.class);

				// Output.
				final JsonData output = testParameters.getOutput();
				final ImmutableByteArray P = output.get("P", ImmutableByteArray.class);

				return Arguments.of(salt, nonce, C, password, associated, P, testParameters.getDescription());
			});
		}
	}
}
