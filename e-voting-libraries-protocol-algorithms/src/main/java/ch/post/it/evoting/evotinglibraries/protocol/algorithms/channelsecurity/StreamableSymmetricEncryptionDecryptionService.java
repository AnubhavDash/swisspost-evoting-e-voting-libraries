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

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.CipherOutputStream;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.bouncycastle.jcajce.io.CipherInputStream;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2;
import ch.post.it.evoting.cryptoprimitives.hashing.Argon2Hash;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Class implementing the {@code genStreamCiphertext} and {@code getStreamPlaintext} algorithms.
 */
@SuppressWarnings("java:S117")
public class StreamableSymmetricEncryptionDecryptionService {

	private static final String AES = "AES";
	private static final int AES_GCM_TAG_BYTE_LENGTH = 16;
	private static final int SALT_BYTE_LENGTH = 16;
	private static final int NONCE_BYTE_LENGTH = 12;

	/**
	 * The maximum plaintext length of a single AES-GCM invocation permitted by NIST SP 800-38D is 2<sup>36</sup> − 32 bytes (68_719_476_704 bytes).
	 */
	public static final long MAX_PLAINTEXT_BYTE_LENGTH = (1L << 36) - 32;

	/**
	 * The maximum length of the full encrypted input salt || nonce || C (C including the authentication tag) is 2<sup>36</sup> + 12 bytes
	 * (68_719_476_748 bytes).
	 */
	public static final long MAX_CIPHERTEXT_BYTE_LENGTH = SALT_BYTE_LENGTH + NONCE_BYTE_LENGTH + MAX_PLAINTEXT_BYTE_LENGTH + AES_GCM_TAG_BYTE_LENGTH;

	private static final String ALGORITHM_NAME = "AES/GCM/NoPadding";
	private final Random random;
	private final Argon2 argon2;

	public StreamableSymmetricEncryptionDecryptionService(final Random random, final Argon2 argon2) {
		this.random = random;
		this.argon2 = argon2;
	}

	/**
	 * Validates that a plaintext does not exceed {@link #MAX_PLAINTEXT_BYTE_LENGTH}, the maximum plaintext length that a single AES-GCM invocation
	 * can safely process. Callers must perform this validation before invoking {@link #genStreamCiphertext} to avoid producing a partially written,
	 * invalid output once the provider aborts at the limit.
	 *
	 * @param plaintextByteLength the plaintext length, in bytes. Must be non-negative.
	 * @throws IllegalArgumentException  if {@code plaintextByteLength} is negative.
	 * @throws FailedValidationException if {@code plaintextByteLength} exceeds {@link #MAX_PLAINTEXT_BYTE_LENGTH}.
	 */
	public static void validatePlaintextSize(final long plaintextByteLength) {
		checkArgument(plaintextByteLength >= 0, "The plaintext byte length must be non-negative. [plaintextByteLength: %s]", plaintextByteLength);
		if (plaintextByteLength > MAX_PLAINTEXT_BYTE_LENGTH) {
			throw new FailedValidationException(
					String.format("The plaintext size exceeds the maximum size supported by AES-GCM. [size: %s, maxSize: %s]", plaintextByteLength,
							MAX_PLAINTEXT_BYTE_LENGTH));
		}
	}

	/**
	 * Validates that the plaintext file stored at the given path does not exceed {@link #MAX_PLAINTEXT_BYTE_LENGTH}.
	 *
	 * @param plaintextFile the path of the plaintext file to validate. Must be non-null.
	 * @throws NullPointerException      if {@code plaintextFile} is null.
	 * @throws FailedValidationException if the file exceeds {@link #MAX_PLAINTEXT_BYTE_LENGTH}.
	 * @throws UncheckedIOException      if the size of the file cannot be read.
	 */
	public static void validatePlaintextSize(final Path plaintextFile) {
		checkNotNull(plaintextFile);
		final long size = fileByteLength(plaintextFile);
		if (size > MAX_PLAINTEXT_BYTE_LENGTH) {
			throw new FailedValidationException(
					String.format("The plaintext size exceeds the maximum size supported by AES-GCM. [path: %s, size: %s, maxSize: %s]",
							plaintextFile, size, MAX_PLAINTEXT_BYTE_LENGTH));
		}
	}

	/**
	 * Validates that a full encrypted input salt || nonce || C (C including the authentication tag) does not exceed
	 * {@link #MAX_CIPHERTEXT_BYTE_LENGTH}, the maximum length that could have been produced by {@link #genStreamCiphertext}. Callers must perform this
	 * validation before invoking {@link #getStreamPlaintext} to avoid exposing unauthenticated plaintext before the provider aborts at the limit.
	 *
	 * @param ciphertextByteLength the full encrypted input length, in bytes. Must be non-negative.
	 * @throws IllegalArgumentException  if {@code ciphertextByteLength} is negative.
	 * @throws FailedValidationException if {@code ciphertextByteLength} exceeds {@link #MAX_CIPHERTEXT_BYTE_LENGTH}.
	 */
	public static void validateCiphertextSize(final long ciphertextByteLength) {
		checkArgument(ciphertextByteLength >= 0, "The ciphertext byte length must be non-negative. [ciphertextByteLength: %s]", ciphertextByteLength);
		if (ciphertextByteLength > MAX_CIPHERTEXT_BYTE_LENGTH) {
			throw new FailedValidationException(
					String.format("The ciphertext size exceeds the maximum size supported by AES-GCM. [size: %s, maxSize: %s]", ciphertextByteLength,
							MAX_CIPHERTEXT_BYTE_LENGTH));
		}
	}

	/**
	 * Validates that the full encrypted input stored at the given path does not exceed {@link #MAX_CIPHERTEXT_BYTE_LENGTH}.
	 *
	 * @param ciphertextFile the path of the full encrypted input file to validate. Must be non-null.
	 * @throws NullPointerException      if {@code ciphertextFile} is null.
	 * @throws FailedValidationException if the file exceeds {@link #MAX_CIPHERTEXT_BYTE_LENGTH}.
	 * @throws UncheckedIOException      if the size of the file cannot be read.
	 */
	public static void validateCiphertextSize(final Path ciphertextFile) {
		checkNotNull(ciphertextFile);
		final long size = fileByteLength(ciphertextFile);
		if (size > MAX_CIPHERTEXT_BYTE_LENGTH) {
			throw new FailedValidationException(
					String.format("The ciphertext size exceeds the maximum size supported by AES-GCM. [path: %s, size: %s, maxSize: %s]",
							ciphertextFile, size, MAX_CIPHERTEXT_BYTE_LENGTH));
		}
	}

	private static long fileByteLength(final Path file) {
		try {
			return Files.size(file);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Failed to read the file size. [path: %s]", file), e);
		}
	}

	/**
	 * Symmetrically encrypts a streamable byte array using a key derived from a password. The key derivation uses the memory-hard Argon2 PBKDF to
	 * enhance security against brute-force attacks.
	 * <p>
	 * The method leverages Java's built-in objects for stream handling, which introduces slight deviations from the pseudo-code specification.
	 * Instead of accepting a byte array as input, the method takes an input stream as argument. Rather than returning an explicit result, the method
	 * writes the algorithm's output directly to a stream. Internally, the method does not explicitly use a while loop with endOfData and
	 * readNextChunk methods. Moreover, the implementation does not explicitly invoke the InitAuthenticatedEncryption, UpdatedAuthenticatedEncryption
	 * and FinalizeAuthenticatedEncryption methods, but relies on Java built-in methods instead.
	 * <p>
	 * Be aware that the security of this mechanism depends on ensuring that nonces are never reused. Consequently, operational measures must
	 * guarantee that the system calling this method has access to a source of high-quality entropy.
	 * <p>
	 * The plaintext must not exceed 2<sup>36</sup> − 32 bytes (68_719_476_704 bytes), the maximum plaintext length permitted by NIST SP 800-38D for
	 * a single AES-GCM invocation. Exceeding this limit would cause the 32-bit GCM counter to wrap around and reuse keystream, compromising both
	 * confidentiality and authenticity. The caller is responsible for ensuring that the input stream respects this bound
	 * ({@link #MAX_PLAINTEXT_BYTE_LENGTH}) before creating any output, by calling {@link #validatePlaintextSize(long)} or
	 * {@link #validatePlaintextSize(Path)}; the underlying provider aborts the encryption with an {@link IllegalStateException} once the limit is
	 * reached, leaving a partially written, invalid output.
	 *
	 * @param outputStream   salt || nonce || C, the salt, nonce and authenticated ciphertext resulting from the encryption.
	 * @param inputStream    P, the plaintext to be encrypted.
	 * @param password       password, the password to be used.
	 * @param associatedData associated, additional and non-encrypted input that is authenticated during encryption.
	 */
	public void genStreamCiphertext(final OutputStream outputStream, final InputStream inputStream, final char[] password,
			final ImmutableByteArray associatedData) {

		checkNotNull(password);

		// Input.
		final InputStream P = checkNotNull(inputStream);
		final ImmutableByteArray associated = checkNotNull(associatedData);

		// Output.
		final OutputStream salt_nonce_C = checkNotNull(outputStream);

		// Operation.
		try {
			final Argon2Hash argon2Hash = argon2.genArgon2id(toBytes(password));
			final ImmutableByteArray derivedKey = argon2Hash.tag();
			final ImmutableByteArray salt = argon2Hash.salt();
			final ImmutableByteArray nonce = random.randomBytes(NONCE_BYTE_LENGTH);

			// This is equivalent to the for loop in the specification.
			try (final CipherOutputStream cipherOutputStream = encryptionStream(derivedKey, nonce, associated, salt_nonce_C)) {
				salt_nonce_C.write(salt.elements());
				salt_nonce_C.write(nonce.elements());
				P.transferTo(cipherOutputStream);

				// If we are writing to a file, then ensure the file to be fully written to the disk.
				// This ensures eventual exceptions to be caught in the java process.
				if (outputStream instanceof final FileOutputStream fos) {
					fos.getFD().sync();
				}
			}

		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/**
	 * Symmetrically decrypts a streamable byte array representation of the ciphertext using a key derived from a password. The key derivation uses
	 * the memory-hard Argon2 PBKDF to enhance security against brute-force attacks.
	 * <p>
	 * The method leverages Java's built-in objects for stream handling, which introduces slight deviations from the pseudo-code specification.
	 * Instead of accepting a byte array as input, the method takes an input stream and an output stream as arguments. Internally, the method does not
	 * explicitly use a while loop with endOfData and readNextChunk methods. Instead, it employs an equivalent stream cipher object to process the
	 * data. Moreover, the implementation does not explicitly invoke the InitAuthenticatedDecryption, UpdatedAuthenticatedDecryption and
	 * FinalizeAuthenticatedDecryption methods, but relies on Java built-in methods instead.
	 * <p>
	 * The ciphertext C (including the 16-byte authentication tag) must not exceed 2<sup>36</sup> − 16 bytes, so the full input salt || nonce || C
	 * must not exceed 2<sup>36</sup> + 12 bytes (68_719_476_748 bytes). This corresponds to the maximum plaintext length of 2<sup>36</sup> − 32 bytes
	 * permitted by NIST SP 800-38D for a single AES-GCM invocation. Larger inputs cannot have been produced by {@link #genStreamCiphertext} and are
	 * rejected by the underlying provider with an {@link IllegalStateException}, but only after the plaintext preceding the limit has already been
	 * exposed. Callers should therefore validate the input size against {@link #MAX_CIPHERTEXT_BYTE_LENGTH} beforehand, by calling
	 * {@link #validateCiphertextSize(long)} or {@link #validateCiphertextSize(Path)}.
	 * <p>
	 * The returned plaintext is unauthenticated until the stream reaches its end without an exception being thrown; callers must not store or act on
	 * the returned bytes before then. Closing the stream before its end is reached throws an exception since authentication cannot be completed. Any
	 * bytes already read must be discarded.
	 *
	 * @param inputStream    salt || nonce || C, the salt, nonce and authenticated ciphertext to be decrypted.
	 * @param password       password, the password to be used.
	 * @param associatedData additional, non-encrypted input that is authenticated during decryption.
	 * @return an input stream yielding the decrypted plaintext bytes, authenticated only once the stream has been fully read to its end without an
	 * exception being thrown.
	 */
	public InputStream getStreamPlaintext(final InputStream inputStream, final char[] password, final ImmutableByteArray associatedData) {
		checkNotNull(password);

		// Input.
		final InputStream salt_nonce_C = checkNotNull(inputStream);
		final ImmutableByteArray associated = checkNotNull(associatedData);

		// Operation.
		try {
			final ImmutableByteArray salt = new ImmutableByteArray(salt_nonce_C.readNBytes(SALT_BYTE_LENGTH));
			final ImmutableByteArray nonce = new ImmutableByteArray(salt_nonce_C.readNBytes(NONCE_BYTE_LENGTH));
			final ImmutableByteArray derivedKey = argon2.getArgon2id(toBytes(password), salt);
			return decryptionStream(derivedKey, nonce, associated, salt_nonce_C);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@VisibleForTesting
	ImmutableByteArray toBytes(final char[] chars) {
		final CharBuffer charBuffer = CharBuffer.wrap(chars);
		final ByteBuffer byteBuffer = StandardCharsets.UTF_8.encode(charBuffer);
		final byte[] bytes = Arrays.copyOfRange(byteBuffer.array(), byteBuffer.position(), byteBuffer.limit());
		Arrays.fill(byteBuffer.array(), (byte) 0);
		return new ImmutableByteArray(bytes);
	}

	private CipherOutputStream encryptionStream(final ImmutableByteArray derivedKey, final ImmutableByteArray nonce,
			final ImmutableByteArray associatedData, final OutputStream output) {
		final Cipher cipher = getCipher(derivedKey, nonce, Cipher.ENCRYPT_MODE);
		cipher.updateAAD(associatedData.elements());

		return new CipherOutputStream(output, cipher);
	}

	private CipherInputStream decryptionStream(final ImmutableByteArray derivedKey, final ImmutableByteArray nonce,
			final ImmutableByteArray associatedData, final InputStream input) {
		final Cipher cipher = getCipher(derivedKey, nonce, Cipher.DECRYPT_MODE);
		cipher.updateAAD(associatedData.elements());

		return new CipherInputStream(input, cipher);
	}

	private Cipher getCipher(final ImmutableByteArray encryptionKey, final ImmutableByteArray nonce, final int opmode) {
		// Get Cipher Instance
		final Cipher cipher;
		try {
			cipher = Cipher.getInstance(ALGORITHM_NAME, new BouncyCastleProvider());
		} catch (final NoSuchAlgorithmException | NoSuchPaddingException e) {
			throw new IllegalStateException(
					"Requested cryptographic algorithm or padding in the algorithm is not available in the environment.", e);
		}

		// Create the encryptionKey
		final Key key = new SecretKeySpec(encryptionKey.elements(), AES);

		// Create the algorithm used for the authentication
		final AlgorithmParameterSpec params = new GCMParameterSpec(AES_GCM_TAG_BYTE_LENGTH * 8, nonce.elements());

		// Initialize Cipher for the authentication
		try {
			cipher.init(opmode, key, params);
		} catch (final InvalidKeyException e) {
			throw new IllegalArgumentException("Error with the given encryptionKey during Cipher initialization", e);
		} catch (final InvalidAlgorithmParameterException e) {
			throw new IllegalStateException("Configured algorithm parameters are invalid or inappropriate.", e);
		}

		return cipher;
	}
}
