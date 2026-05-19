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
package ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Comparator;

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
	private ImmutableList<String> partialChoiceReturnCodesAllowList;
	private ImmutableList<String> longVoteCastReturnCodesAllowList;

	@BeforeEach
	void setup() {
		final ExtractedVerificationCardSet extractedVerificationCardSet = extractedElectionEventGenerator.generate()
				.extractedVerificationCardSets()
				.getFirst();
		hashContext = extractedVerificationCardSet.hashContext();
		verificationCardSetId = extractedVerificationCardSet.verificationCardSetId();
		partialChoiceReturnCodesAllowList = extractedVerificationCardSet.partialChoiceReturnCodesAllowList();
		longVoteCastReturnCodesAllowList = extractedVerificationCardSet.longVoteCastReturnCodesAllowList();
	}

	@Test
	@DisplayName("with null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCardSet(null, verificationCardSetId, partialChoiceReturnCodesAllowList,
						longVoteCastReturnCodesAllowList));
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCardSet(hashContext, null, partialChoiceReturnCodesAllowList, longVoteCastReturnCodesAllowList));
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, partialChoiceReturnCodesAllowList, null));
		assertThrows(NullPointerException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, null, longVoteCastReturnCodesAllowList));
	}

	@Test
	@DisplayName("with invalid length of hash context throws an IllegalArgumentException")
	void constructWithInvalidLengthHashContextThrows() {
		final String invalidLengthHashContext = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(invalidLengthHashContext, verificationCardSetId, partialChoiceReturnCodesAllowList,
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
				() -> new ExtractedVerificationCardSet(invalidBase64EncodedHashContext, verificationCardSetId, partialChoiceReturnCodesAllowList,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format("The given string is not a valid Base64 encoded string. [string: %s].",
				invalidBase64EncodedHashContext);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid verification card set id throws a FailedValidationException")
	void constructWithInvalidVerificationCardSetIdThrows() {
		final String nonUuid = "non UUID!";
		assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCardSet(hashContext, nonUuid, partialChoiceReturnCodesAllowList, longVoteCastReturnCodesAllowList));
	}

	@Test
	@DisplayName("with empty partialChoiceReturnCodesAllowList throws an IllegalArgumentException")
	void constructWithEmptyPartialChoiceReturnCodesAllowListThrows() {
		final ImmutableList<String> emptyPartialChoiceReturnCodesAllowList = ImmutableList.emptyList();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, emptyPartialChoiceReturnCodesAllowList,
						longVoteCastReturnCodesAllowList));

		assertEquals("The partial Choice Return Codes allow list must not be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid length of partialChoiceReturnCodes throws an IllegalArgumentException")
	void constructWithInvalidLengthPartialChoiceReturnCodesThrows() {
		final ImmutableList<String> invalidLengthPartialChoiceReturnCodes = ImmutableList.of(
				random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, invalidLengthPartialChoiceReturnCodes,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format("The partial Choice Return Code must be of size l_HB64. [size: %s, l_HB64: %s]",
				invalidLengthPartialChoiceReturnCodes.getFirst().length(), BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid base64 encoded hash partialChoiceReturnCodes throws a FailedValidationException")
	void constructWithInvalidBase64EncodedPartialChoiceReturnCodesThrows() {
		final ImmutableList<String> invalidBase64EncodedPartialChoiceReturnCodes = ImmutableList.of(
				"%" + random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet));

		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, invalidBase64EncodedPartialChoiceReturnCodes,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format("The given string is not a valid Base64 encoded string. [string: %s].",
				invalidBase64EncodedPartialChoiceReturnCodes.getFirst());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with empty longVoteCastReturnCodesAllowList throws an IllegalArgumentException")
	void constructWithEmptyLongVoteCastReturnCodesAllowListThrows() {
		final ImmutableList<String> emptyLongVoteCastReturnCodesAllowList = ImmutableList.emptyList();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, partialChoiceReturnCodesAllowList,
						emptyLongVoteCastReturnCodesAllowList));

		assertEquals("The long Vote Cast Return Codes allow list must not be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid length of longVoteCastReturnCodes throws an IllegalArgumentException")
	void constructWithInvalidLengthLongVoteCastReturnCodesThrows() {
		final ImmutableList<String> invalidLengthLongVoteCastReturnCodes = ImmutableList.of(
				random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, partialChoiceReturnCodesAllowList,
						invalidLengthLongVoteCastReturnCodes));

		final String expected = String.format("The long Vote Cast Return Code must be of size l_HB64. [size: %s, l_HB64: %s]",
				invalidLengthLongVoteCastReturnCodes.getFirst().length(), BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with invalid base64 encoded hash longVoteCastReturnCodes throws a FailedValidationException")
	void constructWithInvalidBase64EncodedLongVoteCastReturnCodesThrows() {
		final ImmutableList<String> invalidBase64EncodedLongVoteCastReturnCodes = ImmutableList.of(
				"%" + random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet));

		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, partialChoiceReturnCodesAllowList,
						invalidBase64EncodedLongVoteCastReturnCodes));

		final String expected = String.format("The given string is not a valid Base64 encoded string. [string: %s].",
				invalidBase64EncodedLongVoteCastReturnCodes.getFirst());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with partialChoiceReturnCodesAllowList size smaller than longVoteCastReturnCodesAllowList size throws an IllegalArgumentException")
	void constructWithPCCAllowListSizeSmallerThanLVCCAllowListSizeThrows() {
		final ImmutableList<String> tooSmallPartialChoiceReturnCodesAllowList = partialChoiceReturnCodesAllowList.subList(0, 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, tooSmallPartialChoiceReturnCodesAllowList,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format(
				"The partial Choice Return Codes allow list size must be a multiple of the long Vote Cast Return Codes allow list size. [n*N_E: %s, N_E: %s]",
				tooSmallPartialChoiceReturnCodesAllowList.size(), longVoteCastReturnCodesAllowList.size());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with partialChoiceReturnCodesAllowList size not multiple of longVoteCastReturnCodesAllowList size throws an IllegalArgumentException")
	void constructWithPCCAllowListSizeNotMultipleOfLVCCAllowListSizeThrows() {
		final ImmutableList<String> wrongPartialChoiceReturnCodesAllowListSize = partialChoiceReturnCodesAllowList.subList(0,
				partialChoiceReturnCodesAllowList.size() - 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedVerificationCardSet(hashContext, verificationCardSetId, wrongPartialChoiceReturnCodesAllowListSize,
						longVoteCastReturnCodesAllowList));

		final String expected = String.format(
				"The partial Choice Return Codes allow list size must be a multiple of the long Vote Cast Return Codes allow list size. [n*N_E: %s, N_E: %s]",
				wrongPartialChoiceReturnCodesAllowListSize.size(), longVoteCastReturnCodesAllowList.size());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("sorts partialChoiceReturnCodesAllowList")
	void constructWithPCCAllowListSorts() {
		final ImmutableList<String> partialChoiceReturnCodesAllowListUnsorted = partialChoiceReturnCodesAllowList.stream()
				.sorted(Comparator.reverseOrder())
				.collect(toImmutableList());

		final ExtractedVerificationCardSet extractedVerificationCardSet = new ExtractedVerificationCardSet(hashContext, verificationCardSetId,
				partialChoiceReturnCodesAllowListUnsorted, longVoteCastReturnCodesAllowList);

		final ImmutableList<String> expected = partialChoiceReturnCodesAllowListUnsorted.stream()
				.sorted()
				.collect(toImmutableList());

		assertEquals(expected, extractedVerificationCardSet.partialChoiceReturnCodesAllowList());
	}

	@Test
	@DisplayName("sorts longVoteCastReturnCodesAllowList")
	void constructWithLLVCCAllowListSorts() {
		final ImmutableList<String> longVoteCastReturnCodesAllowListUnsorted = longVoteCastReturnCodesAllowList.stream()
				.sorted(Comparator.reverseOrder())
				.collect(toImmutableList());

		final ExtractedVerificationCardSet extractedVerificationCardSet = new ExtractedVerificationCardSet(hashContext, verificationCardSetId,
				partialChoiceReturnCodesAllowList, longVoteCastReturnCodesAllowListUnsorted);

		final ImmutableList<String> expected = longVoteCastReturnCodesAllowListUnsorted.stream()
				.sorted()
				.collect(toImmutableList());

		assertEquals(expected, extractedVerificationCardSet.longVoteCastReturnCodesAllowList());
	}
}
