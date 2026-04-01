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
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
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
	private ImmutableList<ExtractedVerificationCardSet> extractedVerificationCardSets;

	@BeforeEach
	void setup() {
		final ExtractedElectionEvent extractedElectionEvent = extractedElectionEventGenerator.generate();
		hashElectionEventContext = extractedElectionEvent.hashElectionEventContext();
		encryptionGroup = extractedElectionEvent.encryptionGroup();
		electionEventId = extractedElectionEvent.electionEventId();
		extractedVerificationCardSets = extractedElectionEvent.extractedVerificationCardSets();
	}

	@Test
	@DisplayName("null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new ExtractedElectionEvent(null, encryptionGroup, electionEventId, extractedVerificationCardSets));
		assertThrows(NullPointerException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, null, electionEventId, extractedVerificationCardSets));
		assertThrows(NullPointerException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, null, extractedVerificationCardSets));
		assertThrows(NullPointerException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, null));
	}

	@Test
	@DisplayName("invalid length of hash election event context throws an IllegalArgumentException")
	void constructWithInvalidLengthHashElectionEventContextThrows() {
		final String invalidLengthHashElectionEventContext = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1, base64Alphabet);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(invalidLengthHashElectionEventContext, encryptionGroup, electionEventId,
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
						extractedVerificationCardSets));

		final String expected = String.format("The given string is not a valid Base64 encoded string. [string: %s].",
				invalidBase64EncodedHashElectionEventContext);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid election event id throws a FailedValidationException")
	void constructWithInvalidElectionEventIdThrows() {
		final String nonUuid = "non UUID!";
		assertThrows(FailedValidationException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, nonUuid, extractedVerificationCardSets));
	}

	@Test
	@DisplayName("empty extracted verification card sets throws an IllegalArgumentException")
	void constructWithEmptyExtractedVerificationCardSetsThrows() {
		final ImmutableList<ExtractedVerificationCardSet> emptyExtractedVerificationCardSets = ImmutableList.emptyList();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, emptyExtractedVerificationCardSets));

		assertEquals("The list of extracted verification card sets must not be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("duplicated verification card set id throws an IllegalArgumentException")
	void constructWithDuplicatedVerificationCardSetIdThrows() {
		final ImmutableList<ExtractedVerificationCardSet> duplicatedVerificationCardSetId = extractedVerificationCardSets.append(
				extractedVerificationCardSets.getFirst());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, duplicatedVerificationCardSetId));

		final String expected = "The verification card set ids must be unique.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid arguments sorts extracted verification card sets")
	void constructSortsExtractedVerificationCardSets() {
		final ImmutableList<ExtractedVerificationCardSet> reverseOrderExtractedVerificationCardSets = extractedVerificationCardSets.stream()
				.sorted(Collections.reverseOrder(Comparator.comparing(ExtractedVerificationCardSet::verificationCardSetId)))
				.collect(toImmutableList());

		final ExtractedElectionEvent extractedElectionEvent = assertDoesNotThrow(
				() -> new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId,
						reverseOrderExtractedVerificationCardSets));

		final ImmutableList<ExtractedVerificationCardSet> expected = reverseOrderExtractedVerificationCardSets.stream()
				.sorted(Comparator.comparing(ExtractedVerificationCardSet::verificationCardSetId))
				.collect(toImmutableList());
		assertEquals(expected, extractedElectionEvent.extractedVerificationCardSets());
	}
}
