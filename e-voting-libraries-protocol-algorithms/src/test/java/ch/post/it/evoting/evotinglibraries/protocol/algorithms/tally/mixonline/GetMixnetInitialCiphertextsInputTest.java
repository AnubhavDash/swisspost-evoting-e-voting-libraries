/*
 * (c) Copyright 2023 Swiss Post Ltd.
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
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
	private Map<String, ElGamalMultiRecipientCiphertext> encryptedConfirmedVotes;
	private ElGamalMultiRecipientPublicKey electionPublicKey;
	private ElGamalMultiRecipientCiphertext encryptedVote;

	@BeforeEach
	void setUp() {
		final GqGroup encryptionGroup = GroupTestData.getGqGroup();
		elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		verificationCardId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);
		encryptedVote = elGamalGenerator.genRandomCiphertext(1);

		encryptedConfirmedVotes = new HashMap<>();
		encryptedConfirmedVotes.put(verificationCardId, encryptedVote);

		electionPublicKey = elGamalGenerator.genRandomPublicKey(1);
	}

	@Test
	@DisplayName("null parameters throws NullPointerException.")
	void nullParametersThrows() {
		assertThrows(NullPointerException.class, () -> new GetMixnetInitialCiphertextsInput(null, electionPublicKey));
		assertThrows(NullPointerException.class,
				() -> new GetMixnetInitialCiphertextsInput(encryptedConfirmedVotes, null));
	}

	@Test
	@DisplayName("encrypted confirmed votes with null keys or values throws.")
	void nullInEncryptedConfirmedVotesThrows() {
		final Map<String, ElGamalMultiRecipientCiphertext> nullKey = new HashMap<>();
		nullKey.put(null, encryptedVote);
		assertThrows(NullPointerException.class,
				() -> new GetMixnetInitialCiphertextsInput(nullKey, electionPublicKey));

		final Map<String, ElGamalMultiRecipientCiphertext> nullValue = new HashMap<>();
		nullValue.put(verificationCardId, null);
		assertThrows(NullPointerException.class,
				() -> new GetMixnetInitialCiphertextsInput(nullValue, electionPublicKey));
	}

	@Test
	@DisplayName("invalid verification card id throws FailedValidationException.")
	void invalidVerificationCardIdThrows() {
		final Map<String, ElGamalMultiRecipientCiphertext> invalidUUIDVotes = new HashMap<>();
		invalidUUIDVotes.put("invalid UUID", encryptedVote);

		assertThrows(FailedValidationException.class,
				() -> new GetMixnetInitialCiphertextsInput(invalidUUIDVotes, electionPublicKey));
	}

	@Test
	@DisplayName("different size votes throws IllegalArgumentException.")
	void differentSizeVotesThrows() {
		final ElGamalMultiRecipientCiphertext differentSizeEncryptedVote = elGamalGenerator.genRandomCiphertext(encryptedVote.size() + 1);
		final Map<String, ElGamalMultiRecipientCiphertext> differentSizeVotes = new HashMap<>();
		differentSizeVotes.put(RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet), encryptedVote);
		differentSizeVotes.put(RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet), differentSizeEncryptedVote);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsInput(differentSizeVotes, electionPublicKey));
		assertEquals("All vector elements must be the same size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different encryption group votes throws IllegalArgumentException.")
	void differentGroupVotesThrows() {
		final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(encryptedVote.getGroup());
		final ElGamalGenerator differentGroupElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final ElGamalMultiRecipientCiphertext differentGroupEncryptedVote = differentGroupElGamalGenerator.genRandomCiphertext(encryptedVote.size());
		final Map<String, ElGamalMultiRecipientCiphertext> differentGroupVotes = new HashMap<>();
		differentGroupVotes.put(RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet), encryptedVote);
		differentGroupVotes.put(RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet), differentGroupEncryptedVote);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsInput(differentGroupVotes, electionPublicKey));
		assertEquals("All elements must belong to the same group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid parameters has immutable encrypted confirmed votes.")
	void immutableEncryptedConfirmedVotes() {
		final GetMixnetInitialCiphertextsInput input = new GetMixnetInitialCiphertextsInput(encryptedConfirmedVotes, electionPublicKey);
		final Map<String, ElGamalMultiRecipientCiphertext> inputEncryptedConfirmedVotes = input.encryptedConfirmedVotes();
		assertEquals(encryptedConfirmedVotes, inputEncryptedConfirmedVotes);

		final String otherVerificationCardId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);
		encryptedConfirmedVotes.put(otherVerificationCardId, encryptedVote);
		assertNotEquals(encryptedConfirmedVotes, inputEncryptedConfirmedVotes);
		assertFalse(inputEncryptedConfirmedVotes.containsKey(otherVerificationCardId));

		encryptedConfirmedVotes.remove(otherVerificationCardId);
		encryptedConfirmedVotes.replace(verificationCardId, elGamalGenerator.genRandomCiphertext(encryptedVote.size() + 1));
		assertNotEquals(encryptedConfirmedVotes, inputEncryptedConfirmedVotes);

		assertThrows(UnsupportedOperationException.class,
				() -> inputEncryptedConfirmedVotes.put(verificationCardId, encryptedVote));
	}

	@Test
	@DisplayName("empty encrypted confirmed votes does not throw.")
	void emptyEncryptedConfirmedVotesDoesNotThrow() {
		final GetMixnetInitialCiphertextsInput result = assertDoesNotThrow(
				() -> new GetMixnetInitialCiphertextsInput(Map.of(), electionPublicKey));

		assertEquals(Map.of(), result.encryptedConfirmedVotes());
		assertEquals(electionPublicKey, result.electionPublicKey());
	}

	@Test
	@DisplayName("valid parameters does not throw.")
	void validParametersDoesNotThrow() {
		final GetMixnetInitialCiphertextsInput result = assertDoesNotThrow(
				() -> new GetMixnetInitialCiphertextsInput(encryptedConfirmedVotes, electionPublicKey));

		assertEquals(encryptedConfirmedVotes, result.encryptedConfirmedVotes());
		assertEquals(electionPublicKey, result.electionPublicKey());
	}
}