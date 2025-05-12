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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.extractedelectionevent;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashableList.toHashableList;
import static ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory.createBase64;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedElectionEvent;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.generators.ExtractedElectionEventGenerator;

@DisplayName("GetHashExtractedElectionEventAlgorithm with")
class GetHashExtractedElectionEventAlgorithmTest {

	private static GetHashExtractedElectionEventAlgorithm getHashExtractedElectionEventAlgorithm;

	private ExtractedElectionEvent extractedElectionEvent;

	@BeforeAll
	static void setupAll() {
		getHashExtractedElectionEventAlgorithm = new GetHashExtractedElectionEventAlgorithm(createBase64(), createHash());
	}

	@BeforeEach
	void setup() {
		final ExtractedElectionEventGenerator generator = new ExtractedElectionEventGenerator();
		extractedElectionEvent = generator.generate();
	}

	@Test
	@DisplayName("null argument throws a NullPointerException")
	void getHashExtractedElectionEventWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> getHashExtractedElectionEventAlgorithm.getHashExtractedElectionEvent(null));
	}

	@Test
	@DisplayName("valid arguments returns a Base64 encoded string")
	void getHashExtractedElectionEventWithValidArgumentsReturns() {
		final String result = assertDoesNotThrow(
				() -> getHashExtractedElectionEventAlgorithm.getHashExtractedElectionEvent(extractedElectionEvent));
		final Base64 base64 = createBase64();
		assertEquals(BASE64_ENCODED_HASH_OUTPUT_LENGTH, result.length());
		assertDoesNotThrow(() -> base64.base64Decode(result));
	}

	@Test
	@DisplayName("implementation aligned to spec gives same result")
	void getHashExtractedElectionEventSpecAlignment() {
		final String expected = getHashExtractedElectionEventAlgorithm.getHashExtractedElectionEvent(extractedElectionEvent);
		assertEquals(expected, getHashExtractedElectionEventSpec(extractedElectionEvent));
	}

	@SuppressWarnings("java:S117")
	private String getHashExtractedElectionEventSpec(final ExtractedElectionEvent extractedElectionEvent) {
		final ImmutableList<HashableList> h_evcs = extractedElectionEvent.extractedVerificationCardSets().stream()
				// for i in [0, N_bb)
				.map(evcs -> {
					// h_evcs_i
					return HashableList.of(
							HashableString.from(evcs.hashContext()),
							HashableString.from(evcs.verificationCardSetId()),
							HashableBigInteger.from(evcs.numberOfSelections()),
							HashableBigInteger.from(evcs.numberOfWriteInsPlusOne()),
							evcs.longVoteCastReturnCodesAllowList().stream().map(HashableString::from).collect(toHashableList())
					);
				}).collect(toImmutableList());

		final GqGroup encryptionGroup = extractedElectionEvent.encryptionGroup();
		final HashableList p_q_g = HashableList.of(
				HashableBigInteger.from(encryptionGroup.getP()),
				HashableBigInteger.from(encryptionGroup.getQ()),
				HashableBigInteger.from(encryptionGroup.getGenerator().getValue()));
		final HashableList h = HashableList.of(
				HashableString.from(extractedElectionEvent.hashElectionEventContext()),
				p_q_g,
				HashableString.from(extractedElectionEvent.electionEventId()),
				HashableList.from(extractedElectionEvent.ccrChoiceReturnCodesEncryptionPublicKeys().stream().collect(toImmutableList())),
				HashableList.from(h_evcs)
		);

		return createBase64().base64Encode(createHash().recursiveHash(h));
	}
}
