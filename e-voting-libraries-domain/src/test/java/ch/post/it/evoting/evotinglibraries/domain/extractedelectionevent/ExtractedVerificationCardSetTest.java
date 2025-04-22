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

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.generators.ExtractedElectionEventGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Constructing an ExtractedVerificationCardSet with")
class ExtractedVerificationCardSetTest {

	private static final Random random = RandomFactory.createRandom();
	private static final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();
	private static final ExtractedElectionEventGenerator extractedElectionEventGenerator = new ExtractedElectionEventGenerator();

	private String hashContext;
	private String verificationCardSetId;
	private int numberOfSelections;
	private int numberOfWriteInsPlusOne;
	private ImmutableList<String> longVoteCastReturnCodesAllowList;

	@BeforeEach
	void setup() {
		final ExtractedVerificationCardSet extractedVerificationCardSet = extractedElectionEventGenerator.generate()
				.extractedVerificationCardSets()
				.getFirst();
		hashContext = extractedVerificationCardSet.hashContext();
		verificationCardSetId = extractedVerificationCardSet.verificationCardSetId();
		numberOfSelections = extractedVerificationCardSet.numberOfSelections();
		numberOfWriteInsPlusOne = extractedVerificationCardSet.numberOfWriteInsPlusOne();
		longVoteCastReturnCodesAllowList = extractedVerificationCardSet.longVoteCastReturnCodesAllowList();
	}

	@Test
	@DisplayName("with null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCardSet(hashContext, null, numberOfSelections, numberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCardSet(null, verificationCardSetId, numberOfSelections, numberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, numberOfSelections, numberOfWriteInsPlusOne, null));
	}

	@Test
	@DisplayName("with invalid length of hash context throws an IllegalArgumentException")
	void constructWithInvalidLengthHashContextThrows() {
		final String invalidLengthHashContext = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(invalidLengthHashContext, verificationCardSetId, numberOfSelections, numberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format("The hash of the context must be of size l_HB64. [size: %s, l_HB64: %s]",
				invalidLengthHashContext.length(), BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid base64 encoded hash context throws a FailedValidationException")
	void constructWithInvalidBase64EncodedHashContextThrows() {
		final String invalidBase64EncodedHashContext = "!" + random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet);

		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCardSet(invalidBase64EncodedHashContext, verificationCardSetId, numberOfSelections,
						numberOfWriteInsPlusOne, longVoteCastReturnCodesAllowList));

		final String expected = String.format("The given string is not a valid Base64 encoded string. [string: %s].",
				invalidBase64EncodedHashContext);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid verification card set id throws a FailedValidationException")
	void constructWithInvalidVerificationCardSetIdThrows() {
		final String nonUuid = "non UUID!";
		assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCardSet(hashContext, nonUuid, numberOfSelections, numberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));
	}

	@Test
	@DisplayName("with negative number of selections throws an IllegalArgumentException")
	void constructWithNegativeNumberOfSelectionsThrows() {
		final int negativeNumberOfSelections = -2;

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, negativeNumberOfSelections, numberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format("The number of selections must be strictly positive. [psi: %s]", negativeNumberOfSelections);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with null number of selections throws an IllegalArgumentException")
	void constructWithNullNumberOfSelectionsThrows() {
		final int nullNumberOfSelections = 0;

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, nullNumberOfSelections, numberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format("The number of selections must be strictly positive. [psi: %s]", nullNumberOfSelections);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with too big number of selections throws an IllegalArgumentException")
	void constructWithTooBigNumberOfSelectionsThrows() {
		final int tooBigNumberOfSelections = MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1;

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, tooBigNumberOfSelections, numberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format(
				"The number of selections must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				tooBigNumberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with negative number of write-ins + 1 throws an IllegalArgumentException")
	void constructWithNegativeNumberOfWriteInsPlusOneThrows() {
		final int negativeNumberOfWriteInsPlusOne = -2;

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, numberOfSelections, negativeNumberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format("The number of write-ins + 1 must be strictly positive. [delta: %s]", negativeNumberOfWriteInsPlusOne);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with null number of write-ins + 1 throws an IllegalArgumentException")
	void constructWithNullNumberOfWriteInsPlusOneThrows() {
		final int nullNumberOfWriteInsPlusOne = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, numberOfSelections, nullNumberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format("The number of write-ins + 1 must be strictly positive. [delta: %s]", nullNumberOfWriteInsPlusOne);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with too big number of write-ins + 1 throws an IllegalArgumentException")
	void constructWithTooBigNumberOfWriteInsPlusOneThrows() {
		final int tooBigNumberOfWriteInsPlusOne = MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2;

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, numberOfSelections, tooBigNumberOfWriteInsPlusOne,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format(
				"The number of write-ins + 1 must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				tooBigNumberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with empty longVoteCastReturnCodesAllowList throws an IllegalArgumentException")
	void constructWithEmptyLongVoteCastReturnCodesAllowListThrows() {
		final ImmutableList<String> emptyLongVoteCastReturnCodesAllowList = ImmutableList.emptyList();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, numberOfSelections, numberOfWriteInsPlusOne,
						emptyLongVoteCastReturnCodesAllowList));

		assertEquals("The long Vote Cast Return Codes allow list must not be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid length of longVoteCastReturnCodes throws an IllegalArgumentException")
	void constructWithInvalidLengthLongVoteCastReturnCodesThrows() {
		final ImmutableList<String> invalidLengthLongVoteCastReturnCodes = ImmutableList.of(
				random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, numberOfSelections, numberOfWriteInsPlusOne,
						invalidLengthLongVoteCastReturnCodes));

		final String expected = String.format("The long Vote Cast Return Code must be of size l_HB64. [size: %s, l_HB64: %s]",
				invalidLengthLongVoteCastReturnCodes.getFirst().length(), BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid base64 encoded hash context throws a FailedValidationException")
	void constructWithInvalidBase64EncodedLongVoteCastReturnCodesThrows() {
		final ImmutableList<String> invalidBase64EncodedLongVoteCastReturnCodes = ImmutableList.of(
				"%" + random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet));

		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, numberOfSelections, numberOfWriteInsPlusOne,
						invalidBase64EncodedLongVoteCastReturnCodes));

		final String expected = String.format("The given string is not a valid Base64 encoded string. [string: %s].",
				invalidBase64EncodedLongVoteCastReturnCodes.getFirst());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}
}