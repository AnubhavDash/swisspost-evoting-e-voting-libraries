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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

class ElectionEventContextPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final Hash hash = HashFactory.createHash();
	private static final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();

	private static GqGroup encryptionGroup;
	private static String seed;
	private static GroupVector<PrimeGqElement, GqGroup> smallPrimes;
	private static ElectionEventContext electionEventContext;
	private static ElectionEventContextPayload electionEventContextPayload;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create payload.
		electionEventContextPayload = electionEventContextPayloadGenerator.generate();
		encryptionGroup = electionEventContextPayload.getEncryptionGroup();
		seed = electionEventContextPayload.getSeed();
		smallPrimes = electionEventContextPayload.getSmallPrimes();
		electionEventContext = electionEventContextPayload.getElectionEventContext();

		final ImmutableByteArray payloadHash = hash.recursiveHash(electionEventContextPayload);

		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		electionEventContextPayload.setSignature(signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		final JsonNode encryptionGroupNode = SerializationTestData.createEncryptionGroupNode(encryptionGroup);
		rootNode.set("encryptionGroup", encryptionGroupNode);
		rootNode.put("seed", seed);
		rootNode.set("smallPrimes", mapper.readTree(mapper.writeValueAsString(smallPrimes)));

		final ObjectNode electionEventContextNode = mapper.createObjectNode();
		electionEventContextNode.put("electionEventId", electionEventContext.electionEventId());
		electionEventContextNode.put("electionEventAlias", electionEventContext.electionEventAlias());
		electionEventContextNode.put("electionEventDescription", electionEventContext.electionEventDescription());

		final ArrayNode verificationCardSetContextsNodes = mapper.createArrayNode();
		for (final VerificationCardSetContext verificationCardSetContext : electionEventContext.verificationCardSetContexts()) {
			final ObjectNode verificationCardSetContextNode = mapper.createObjectNode();
			verificationCardSetContextNode.put("verificationCardSetId", verificationCardSetContext.getVerificationCardSetId());
			verificationCardSetContextNode.put("verificationCardSetAlias", verificationCardSetContext.getVerificationCardSetAlias());
			verificationCardSetContextNode.put("verificationCardSetDescription", verificationCardSetContext.getVerificationCardSetDescription());
			verificationCardSetContextNode.put("ballotBoxId", verificationCardSetContext.getBallotBoxId());
			verificationCardSetContextNode.set("ballotBoxStartTime",
					mapper.readTree(mapper.writeValueAsString(verificationCardSetContext.getBallotBoxStartTime())));
			verificationCardSetContextNode.set("ballotBoxFinishTime",
					mapper.readTree(mapper.writeValueAsString(verificationCardSetContext.getBallotBoxFinishTime())));
			verificationCardSetContextNode.put("testBallotBox", verificationCardSetContext.isTestBallotBox());
			verificationCardSetContextNode.put("numberOfVotingCards", verificationCardSetContext.getNumberOfVotingCards());
			verificationCardSetContextNode.put("gracePeriod", verificationCardSetContext.getGracePeriod());
			verificationCardSetContextNode.set("primesMappingTable",
					mapper.readTree(mapper.writeValueAsString(verificationCardSetContext.getPrimesMappingTable())));
			verificationCardSetContextNode.set("domainsOfInfluence",
					mapper.readTree(mapper.writeValueAsString(verificationCardSetContext.getDomainsOfInfluence())));

			verificationCardSetContextsNodes.add(verificationCardSetContextNode);
		}
		electionEventContextNode.set("verificationCardSetContexts", verificationCardSetContextsNodes);

		electionEventContextNode.set("startTime", mapper.readTree(mapper.writeValueAsString(electionEventContext.startTime())));
		electionEventContextNode.set("finishTime", mapper.readTree(mapper.writeValueAsString(electionEventContext.finishTime())));
		electionEventContextNode.put("maximumNumberOfVotingOptions", electionEventContext.maximumNumberOfVotingOptions());
		electionEventContextNode.put("maximumNumberOfSelections", electionEventContext.maximumNumberOfSelections());
		electionEventContextNode.put("maximumNumberOfWriteInsPlusOne", electionEventContext.maximumNumberOfWriteInsPlusOne());
		electionEventContextNode.set("votesTexts", mapper.readTree(mapper.writeValueAsString(electionEventContext.votesTexts())));
		electionEventContextNode.set("electionsTexts", mapper.readTree(mapper.writeValueAsString(electionEventContext.electionsTexts())));

		rootNode.set("electionEventContext", electionEventContextNode);

		final JsonNode signatureNode = SerializationTestData.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(electionEventContextPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws IOException {
		final ElectionEventContextPayload deserializedPayload = mapper.readValue(rootNode.toString(), ElectionEventContextPayload.class);
		assertEquals(electionEventContextPayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final ElectionEventContextPayload deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(electionEventContextPayload), ElectionEventContextPayload.class);

		assertEquals(electionEventContextPayload, deserializedPayload);
	}

	@Test
	@DisplayName("construct with null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		assertThrows(NullPointerException.class, () -> new ElectionEventContextPayload(null, seed, smallPrimes, electionEventContext));
		assertThrows(NullPointerException.class, () -> new ElectionEventContextPayload(encryptionGroup, null, smallPrimes, electionEventContext));
		assertThrows(NullPointerException.class, () -> new ElectionEventContextPayload(encryptionGroup, seed, null, electionEventContext));
		assertThrows(NullPointerException.class, () -> new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes, null));
	}

	@Test
	@DisplayName("construct with encryption group different from primes mapping table's group throws an IllegalArgumentException")
	void constructWithInconsistentGroupsThrows() {
		final GqGroup differentEncryptionGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContextPayload(differentEncryptionGroup, seed, smallPrimes, electionEventContext));
		assertEquals("The groups of the smallPrimes and the encryptionGroup must be equal.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("smallPrimes not in ascending order throws IllegalArgumentException")
	void smallPrimesNotInOrderThrows() {

		// Create payload with prime not in ascending order.
		final List<PrimeGqElement> mutableSmallPrimes = new ArrayList<>(smallPrimes);
		mutableSmallPrimes.set(0, smallPrimes.get(1));
		mutableSmallPrimes.set(1, smallPrimes.get(0));
		final GroupVector<PrimeGqElement, GqGroup> smallPrimesNonAscending = GroupVector.from(mutableSmallPrimes);

		final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContextPayload(encryptionGroup, seed, smallPrimesNonAscending, electionEventContext));

		assertEquals("The elements of smallPrimes must be in ascending order.", ex.getMessage());
	}
}
