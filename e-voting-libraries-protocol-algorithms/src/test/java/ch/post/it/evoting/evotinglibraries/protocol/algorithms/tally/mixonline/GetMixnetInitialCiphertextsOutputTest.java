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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixonline;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("A GetMixnetInitialCiphertextsOutput built with")
class GetMixnetInitialCiphertextsOutputTest extends TestGroupSetup {
	private static final int N = 2;
	private static final int l = 1;
	private static final Random random = RandomFactory.createRandom();
	private static String encryptedConfirmedVotesHash;
	private static GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> mixnetInitialCiphertexts;

	@BeforeEach
	void setUp() {
		encryptedConfirmedVotesHash = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance());
		mixnetInitialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
	}

	@Test
	@DisplayName("null parameter throws")
	void nullThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class, () -> new GetMixnetInitialCiphertextsOutput(null, mixnetInitialCiphertexts)),
				() -> assertThrows(NullPointerException.class, () -> new GetMixnetInitialCiphertextsOutput(encryptedConfirmedVotesHash, null))
		);
	}

	@Test
	@DisplayName("longer encrypted confirmed votes hash throws IllegalArgumentException")
	void longerEncryptedConfirmedVotesHash() {
		final String longerEncryptedConfirmedVotesHash = Stream.generate(() -> Base64Alphabet.getInstance().get(0))
				.limit(BASE64_ENCODED_HASH_OUTPUT_LENGTH + 1)
				.collect(Collectors.joining());

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsOutput(longerEncryptedConfirmedVotesHash, mixnetInitialCiphertexts));
		assertEquals(String.format("The hash of the encrypted, confirmed votes must be of size %s. [size: %s]", BASE64_ENCODED_HASH_OUTPUT_LENGTH,
				longerEncryptedConfirmedVotesHash.length()), Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("shorter encrypted confirmed votes hash throws IllegalArgumentException")
	void shorterEncryptedConfirmedVotesHash() {
		final String shorterEncryptedConfirmedVotesHash = Stream.generate(() -> Base64Alphabet.getInstance().get(0))
				.limit(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1)
				.collect(Collectors.joining());

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsOutput(shorterEncryptedConfirmedVotesHash, mixnetInitialCiphertexts));
		assertEquals(String.format("The hash of the encrypted, confirmed votes must be of size %s. [size: %s]", BASE64_ENCODED_HASH_OUTPUT_LENGTH,
				shorterEncryptedConfirmedVotesHash.length()), Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("non-Base64 encoded encrypted confirmed votes hash throws IllegalArgumentException")
	void nonBase64EncryptedConfirmedVotesHash() {
		final String nonBase64EncryptedConfirmedVotesHash = Stream.generate(() -> Base64Alphabet.getInstance().get(0))
				.limit(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1)
				.collect(Collectors.joining()) + "$";

		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				() -> new GetMixnetInitialCiphertextsOutput(nonBase64EncryptedConfirmedVotesHash, mixnetInitialCiphertexts));
		assertEquals(String.format("The given string is not a valid Base64 encoded string. [string: %s].", nonBase64EncryptedConfirmedVotesHash),
				Throwables.getRootCause(failedValidationException).getMessage());
	}
}
