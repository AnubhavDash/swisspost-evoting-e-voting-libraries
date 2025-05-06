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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import java.util.Comparator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.generators.ExtractedElectionEventGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Constructing an ExtractedElectionEvent with")
class ExtractedElectionEventTest {

	private static final Random random = RandomFactory.createRandom();
	private static final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();
	private static final ExtractedElectionEventGenerator extractedElectionEventGenerator = new ExtractedElectionEventGenerator();

	private String hashElectionEventContext;
	private GqGroup encryptionGroup;
	private String electionEventId;
	private GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionPublicKeys;
	private ImmutableList<ExtractedVerificationCardSet> extractedVerificationCardSets;

	@BeforeEach
	void setup() {
		final ExtractedElectionEvent extractedElectionEvent = extractedElectionEventGenerator.generate();
		hashElectionEventContext = extractedElectionEvent.hashElectionEventContext();
		encryptionGroup = extractedElectionEvent.encryptionGroup();
		electionEventId = extractedElectionEvent.electionEventId();
		ccrChoiceReturnCodesEncryptionPublicKeys = extractedElectionEvent.ccrChoiceReturnCodesEncryptionPublicKeys();
		extractedVerificationCardSets = extractedElectionEvent.extractedVerificationCardSets();
	}

	@Test
	@DisplayName("null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new ExtractedElectionEvent(null, encryptionGroup, electionEventId, ccrChoiceReturnCodesEncryptionPublicKeys,
						extractedVerificationCardSets));
		assertThrows(NullPointerException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, null, electionEventId, ccrChoiceReturnCodesEncryptionPublicKeys,
						extractedVerificationCardSets));
		assertThrows(NullPointerException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, null, ccrChoiceReturnCodesEncryptionPublicKeys,
						extractedVerificationCardSets));
		assertThrows(NullPointerException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, null, extractedVerificationCardSets));
		assertThrows(NullPointerException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, ccrChoiceReturnCodesEncryptionPublicKeys,
						null));
	}

	@Test
	@DisplayName("invalid length of hash election event context throws an IllegalArgumentException")
	void constructWithInvalidLengthHashElectionEventContextThrows() {
		final String invalidLengthHashElectionEventContext = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(invalidLengthHashElectionEventContext, encryptionGroup, electionEventId,
						ccrChoiceReturnCodesEncryptionPublicKeys,
						extractedVerificationCardSets));

		final String expected = String.format("The hash of the election event context must be of size l_HB64. [size: %s, l_HB64: %s]",
				invalidLengthHashElectionEventContext.length(), BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid base64 encoded hash election event context throws a FailedValidationException")
	void constructWithInvalidBase64EncodedHashElectionEventContextThrows() {
		final String invalidBase64EncodedHashElectionEventContext =
				"!" + random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet);

		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new ExtractedElectionEvent(invalidBase64EncodedHashElectionEventContext, encryptionGroup, electionEventId,
						ccrChoiceReturnCodesEncryptionPublicKeys, extractedVerificationCardSets));

		final String expected = String.format("The given string is not a valid Base64 encoded string. [string: %s].",
				invalidBase64EncodedHashElectionEventContext);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid election event id throws a FailedValidationException")
	void constructWithInvalidElectionEventIdThrows() {
		final String nonUuid = "non UUID!";
		assertThrows(FailedValidationException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, nonUuid, ccrChoiceReturnCodesEncryptionPublicKeys,
						extractedVerificationCardSets));
	}

	@Test
	@DisplayName("invalid number of Choice Return Codes encryption public keys throws an IllegalArgumentException")
	void constructWithInvalidNumberOfChoiceReturnCodesEncryptionPublicKeysThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> invalidNumberOfPublicKeys = ccrChoiceReturnCodesEncryptionPublicKeys.subVector(0,
				ControlComponentNode.ids().size() - 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, invalidNumberOfPublicKeys,
						extractedVerificationCardSets));

		final String expected = String.format("There must be exactly %s CCR's Choice Return Codes encryption public keys.",
				ControlComponentNode.ids().size());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid Choice Return Codes encryption public keys size throws an IllegalArgumentException")
	void constructWithInvalidChoiceReturnCodesEncryptionPublicKeysSizeThrows() {
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> invalidPublicKeysSize = ControlComponentNode.ids().stream()
				.map(i -> elGamalGenerator.genRandomPublicKey(MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1))
				.collect(GroupVector.toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, invalidPublicKeysSize,
						extractedVerificationCardSets));

		final String expected = String.format(
				"The maximum number of selections must be smaller or equal to the maximum supported number of selections. [psi_max: %s, psi_sup: %s]",
				MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different encryption group throws an IllegalArgumentException")
	void constructWithDifferentEncryptionGroupThrows() {
		final GqGroup otherEncryptionGroup = GroupTestData.getGroupP59();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, otherEncryptionGroup, electionEventId,
						ccrChoiceReturnCodesEncryptionPublicKeys, extractedVerificationCardSets));

		final String expected = "All parameters must have the same group.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("empty extracted verification card sets throws an IllegalArgumentException")
	void constructWithEmptyExtractedVerificationCardSetsThrows() {
		final ImmutableList<ExtractedVerificationCardSet> emptyExtractedVerificationCardSets = ImmutableList.emptyList();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, ccrChoiceReturnCodesEncryptionPublicKeys,
						emptyExtractedVerificationCardSets));

		assertEquals("The list of extracted verification card sets must not be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("duplicated verification card set id throws a IllegalArgumentException")
	void constructWithDuplicatedVerificationCardSetIdThrows() {
		final ImmutableList<ExtractedVerificationCardSet> duplicatedVerificationCardSetId = extractedVerificationCardSets.append(
				extractedVerificationCardSets.getFirst());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, ccrChoiceReturnCodesEncryptionPublicKeys,
						duplicatedVerificationCardSetId));

		final String expected = "The verification card set ids must be unique.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("wrong maximum number of selections throws an IllegalArgumentException")
	void constructWithWrongMaximumNumberOfSelectionsThrows() {
		final int maximumNumberOfSelections = ccrChoiceReturnCodesEncryptionPublicKeys.getElementSize();
		final ImmutableList<ExtractedVerificationCardSet> wrongMaximumNumberOfSelections = extractedVerificationCardSets.stream()
				.map(extractedVerificationCardSet -> new ExtractedVerificationCardSet(extractedVerificationCardSet.hashContext(),
						extractedVerificationCardSet.verificationCardSetId(), maximumNumberOfSelections - 1,
						extractedVerificationCardSet.numberOfWriteInsPlusOne(), extractedVerificationCardSet.longVoteCastReturnCodesAllowList()))
				.collect(toImmutableList());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, ccrChoiceReturnCodesEncryptionPublicKeys,
						wrongMaximumNumberOfSelections));

		final String expected = "The maximum number of selections must be equal to the element size of the CCR's Choice Return Codes encryption public keys.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid arguments sorts extracted verification card sets")
	void constructSortsExtractedVerificationCardSets() {
		final ImmutableList<ExtractedVerificationCardSet> reverseOrderExtractedVerificationCardSets = extractedVerificationCardSets.stream()
				.sorted(Collections.reverseOrder(Comparator.comparing(ExtractedVerificationCardSet::verificationCardSetId)))
				.collect(toImmutableList());

		final ExtractedElectionEvent extractedElectionEvent = assertDoesNotThrow(
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, ccrChoiceReturnCodesEncryptionPublicKeys,
						reverseOrderExtractedVerificationCardSets));

		final ImmutableList<ExtractedVerificationCardSet> expected = reverseOrderExtractedVerificationCardSets.stream()
				.sorted(Comparator.comparing(ExtractedVerificationCardSet::verificationCardSetId))
				.collect(toImmutableList());
		assertEquals(expected, extractedElectionEvent.extractedVerificationCardSets());
	}
}