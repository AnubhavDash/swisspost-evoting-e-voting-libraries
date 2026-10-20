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

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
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

/**
 * Class implementing the {@code genStreamCiphertext} and {@code getStreamPlaintext} algorithms.
 */
@SuppressWarnings("java:S117")
public class StreamableSymmetricEncryptionDecryptionService {

	private static final String AES = "AES";
	private static final int AES_GCM_TAG_BYTE_LENGTH = 16;
	private static final int SALT_BYTE_LENGTH = 16;
	private static final int NONCE_BYTE_LENGTH = 12;

	private static final String ALGORITHM_NAME = "AES/GCM/NoPadding";
	private final Random random;
	private final Argon2 argon2;

	public StreamableSymmetricEncryptionDecryptionService(final Random random, final Argon2 argon2) {
		this.random = random;
		this.argon2 = argon2;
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
	 * The plaintext must not exceed 2<sup>36</sup> − 32 bytes (64 GiB minus 32 bytes, i.e. 68,719,476,704 bytes), the maximum plaintext length
	 * permitted by NIST SP 800-38D for a single AES-GCM invocation. Exceeding this limit would cause the 32-bit GCM counter to wrap around and reuse
	 * keystream, compromising both confidentiality and authenticity. The caller is responsible for ensuring that the input stream respects this
	 * bound; the underlying provider aborts the encryption with an {@link IllegalStateException} once the limit is reached, leaving a partially
	 * written, invalid output.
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
	 * must not exceed 2<sup>36</sup> + 12 bytes (68,719,476,748 bytes). This corresponds to the maximum plaintext length of 2<sup>36</sup> − 32 bytes
	 * permitted by NIST SP 800-38D for a single AES-GCM invocation. Larger inputs cannot have been produced by {@link #genStreamCiphertext} and are
	 * rejected by the underlying provider with an {@link IllegalStateException}, but only after the plaintext preceding the limit has already been
	 * exposed.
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
