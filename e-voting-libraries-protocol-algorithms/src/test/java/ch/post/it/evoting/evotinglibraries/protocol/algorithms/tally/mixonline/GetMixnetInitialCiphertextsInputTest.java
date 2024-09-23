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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixonline;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("A GetMixnetInitialCiphertextsInput built with")
class GetMixnetInitialCiphertextsInputTest {

	private static final Random RANDOM_SERVICE = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private ElGamalGenerator elGamalGenerator;
	private String verificationCardId;
	private ImmutableMap<String, ElGamalMultiRecipientCiphertext> encryptedConfirmedVotes;
	private ElGamalMultiRecipientCiphertext encryptedVote;

	@BeforeEach
	void setUp() {
		final GqGroup encryptionGroup = GroupTestData.getGqGroup();
		elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		verificationCardId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);
		encryptedVote = elGamalGenerator.genRandomCiphertext(1);

		encryptedConfirmedVotes = ImmutableMap.of(
				verificationCardId, encryptedVote
		);
	}

	@Test
	@DisplayName("null parameters throws NullPointerException.")
	void nullParametersThrows() {
		assertThrows(NullPointerException.class, () -> new GetMixnetInitialCiphertextsInput(null));
	}

	@Test
	@DisplayName("invalid verification card id throws FailedValidationException.")
	void invalidVerificationCardIdThrows() {
		final ImmutableMap<String, ElGamalMultiRecipientCiphertext> invalidUUIDVotes = ImmutableMap.of(
				"invalid UUID", encryptedVote
		);

		assertThrows(FailedValidationException.class,
				() -> new GetMixnetInitialCiphertextsInput(invalidUUIDVotes));
	}

	@Test
	@DisplayName("different size votes throws IllegalArgumentException.")
	void differentSizeVotesThrows() {
		final ElGamalMultiRecipientCiphertext differentSizeEncryptedVote = elGamalGenerator.genRandomCiphertext(encryptedVote.size() + 1);
		final ImmutableMap<String, ElGamalMultiRecipientCiphertext> differentSizeVotes = ImmutableMap.of(
				RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet), encryptedVote,
				RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet), differentSizeEncryptedVote
		);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsInput(differentSizeVotes));
		assertEquals("All vector elements must be the same size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different encryption group votes throws IllegalArgumentException.")
	void differentGroupVotesThrows() {
		final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(encryptedVote.getGroup());
		final ElGamalGenerator differentGroupElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final ElGamalMultiRecipientCiphertext differentGroupEncryptedVote = differentGroupElGamalGenerator.genRandomCiphertext(encryptedVote.size());
		final ImmutableMap<String, ElGamalMultiRecipientCiphertext> differentGroupVotes = ImmutableMap.of(
				RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet), encryptedVote,
				RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet), differentGroupEncryptedVote
		);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsInput(differentGroupVotes));
		assertEquals("All elements must belong to the same group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("empty encrypted confirmed votes does not throw.")
	void emptyEncryptedConfirmedVotesDoesNotThrow() {
		final GetMixnetInitialCiphertextsInput result = assertDoesNotThrow(
				() -> new GetMixnetInitialCiphertextsInput(ImmutableMap.emptyMap()));

		assertEquals(ImmutableMap.emptyMap(), result.encryptedConfirmedVotes());
	}

	@Test
	@DisplayName("valid parameters does not throw.")
	void validParametersDoesNotThrow() {
		final GetMixnetInitialCiphertextsInput result = assertDoesNotThrow(
				() -> new GetMixnetInitialCiphertextsInput(encryptedConfirmedVotes));

		assertEquals(encryptedConfirmedVotes, result.encryptedConfirmedVotes());
	}
}
