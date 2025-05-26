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
package ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.generators.ExtractedVerificationCardGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("An ExtractedVerificationCard constructed with")
class ExtractedVerificationCardTest {

	private static final Random random = RandomFactory.createRandom();
	private static final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();

	private String verificationCardId;
	private String verificationCardSetId;
	private ElGamalMultiRecipientCiphertext encryptedVote;
	private ImmutableList<String> hashedLongVoteCastReturnCodeShares;
	private ElGamalGenerator elGamalGenerator;

	@BeforeEach
	void setup() {
		final ExtractedVerificationCardGenerator generator = new ExtractedVerificationCardGenerator();
		final ExtractedVerificationCard extractedVerificationCard = generator.generate();

		verificationCardId = extractedVerificationCard.verificationCardId();
		verificationCardSetId = extractedVerificationCard.verificationCardSetId();
		encryptedVote = extractedVerificationCard.encryptedVote();
		hashedLongVoteCastReturnCodeShares = extractedVerificationCard.hashedLongVoteCastReturnCodeShares();

		elGamalGenerator = new ElGamalGenerator(encryptedVote.getGroup());
	}

	@Test
	@DisplayName("null arguments throws NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCard(null, verificationCardSetId, encryptedVote, hashedLongVoteCastReturnCodeShares));
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCard(verificationCardId, null, encryptedVote, hashedLongVoteCastReturnCodeShares));
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCard(verificationCardId, verificationCardSetId, null, hashedLongVoteCastReturnCodeShares));
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCard(verificationCardId, verificationCardSetId, encryptedVote, null));
	}

	@Test
	@DisplayName("an invalid verification card id throws IllegalArgumentException")
	void constructWithInvalidVerificationCardIdThrows() {
		assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCard("invalid verification card id", verificationCardSetId, encryptedVote,
						hashedLongVoteCastReturnCodeShares));
	}

	@Test
	@DisplayName("an invalid verification card set id throws IllegalArgumentException")
	void constructWithInvalidVerificationCardSetIdThrows() {
		assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCard(verificationCardId, "invalid verification card set id", encryptedVote,
						hashedLongVoteCastReturnCodeShares));
	}

	@Test
	@DisplayName("an invalid encrypted vote size throws IllegalArgumentException")
	void constructWithInvalidEncryptedVoteSizeThrows() {
		final int invalidDelta = MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2;
		final ElGamalMultiRecipientCiphertext invalidEncryptedVote = elGamalGenerator.genRandomCiphertext(invalidDelta);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCard(verificationCardId, verificationCardSetId, invalidEncryptedVote,
						hashedLongVoteCastReturnCodeShares));

		final String expected = String.format(
				"The size of the encrypted vote must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				invalidDelta, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("an invalid number of hashedLongVoteCastReturnCodeShares throws IllegalArgumentException")
	void constructWithInvalidNumberOfHashedLVCCSharesThrows() {
		final ImmutableList<String> invalidHashedLongVoteCastReturnCodeShares = Stream.generate(
						() -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
				.limit(ControlComponentNode.ids().size() + 1)
				.collect(ImmutableList.toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCard(verificationCardId, verificationCardSetId, encryptedVote,
						invalidHashedLongVoteCastReturnCodeShares));

		final String expected = String.format("There must be exactly %s hashed Long Vote Cast Return Code shares.",
				ControlComponentNode.ids().size());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid length of hashedLongVoteCastReturnCodeShares throws an IllegalArgumentException")
	void constructWithInvalidLengthOfHashedLVCCSharesThrows() {
		final ImmutableList<String> invalidLengthHashedLVCCShares = Stream.generate(
						() -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet))
				.limit(ControlComponentNode.ids().size())
				.collect(ImmutableList.toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCard(verificationCardId, verificationCardSetId, encryptedVote, invalidLengthHashedLVCCShares));

		final String expected = String.format("The hashed long Vote Cast Return Code shares must be of size l_HB64. [size: %s, l_HB64: %s]",
				invalidLengthHashedLVCCShares.getFirst().length(), BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid base64 encoded hashedLongVoteCastReturnCodeShares throws a FailedValidationException")
	void constructWithInvalidBase64EncodedHashedLVCCSharesThrows() {
		final ImmutableList<String> invalidBase64EncodedHashedLVCCShares = Stream.generate(
						() -> "%" + random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet))
				.limit(ControlComponentNode.ids().size())
				.collect(ImmutableList.toImmutableList());

		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCard(verificationCardId, verificationCardSetId, encryptedVote, invalidBase64EncodedHashedLVCCShares));

		final String expected = String.format("The given string is not a valid Base64 encoded string. [string: %s].",
				invalidBase64EncodedHashedLVCCShares.getFirst());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid arguments does not throw")
	void constructWithValidArgumentsCreatesInstance() {
		assertDoesNotThrow(
				() -> new ExtractedVerificationCard(verificationCardId, verificationCardSetId, encryptedVote, hashedLongVoteCastReturnCodeShares));
	}

	@Test
	@DisplayName("an empty hashedLongVoteCastReturnCodeShares does not throw")
	void constructWithEmptyHashedLVCCSharesCreatesInstance() {
		final ImmutableList<String> emptyHashedLongVoteCastReturnCodeShares = ImmutableList.emptyList();

		assertDoesNotThrow(() -> new ExtractedVerificationCard(verificationCardId, verificationCardSetId, encryptedVote,
				emptyHashedLongVoteCastReturnCodeShares));
	}
}
