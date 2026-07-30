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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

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
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

class ElectionEventContextPayloadTest {

	private static final JsonMapper mapper = DomainJsonMapper.getNewInstance();
	private static final Hash hash = HashFactory.createHash();
	private static final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();

	private static GqGroup encryptionGroup;
	private static String seed;
	private static GroupVector<PrimeGqElement, GqGroup> smallPrimes;
	private static ElectionEventContext electionEventContext;
	private static ElectionEventContextPayload electionEventContextPayload;
	private static String tenantId;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() {

		// Create payload.
		electionEventContextPayload = electionEventContextPayloadGenerator.generate();
		encryptionGroup = electionEventContextPayload.getEncryptionGroup();
		seed = electionEventContextPayload.getSeed();
		smallPrimes = electionEventContextPayload.getSmallPrimes();
		electionEventContext = electionEventContextPayload.getElectionEventContext();
		tenantId = electionEventContextPayload.getTenantId();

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
			verificationCardSetContextNode.put("numberOfEligibleVoters", verificationCardSetContext.getNumberOfEligibleVoters());
			verificationCardSetContextNode.put("gracePeriod", verificationCardSetContext.getGracePeriod());
			verificationCardSetContextNode.set("primesMappingTable",
					mapper.readTree(mapper.writeValueAsString(verificationCardSetContext.getPrimesMappingTable())));
			final ObjectNode electoralModelContextNode = mapper.createObjectNode();
			final ElectoralModelContext electoralModelContext = verificationCardSetContext.getElectoralModelContext();
			electoralModelContextNode.set("numberOfSelectionsVector", mapper.readTree(
					mapper.writeValueAsString(mapper.readTree(mapper.writeValueAsString(electoralModelContext.numberOfSelectionsVector())))));
			electoralModelContextNode.set("domainsOfInfluence",
					mapper.readTree(mapper.writeValueAsString(electoralModelContext.domainsOfInfluence())));
			electoralModelContextNode.set("presentationGroupsVector",
					mapper.readTree(mapper.writeValueAsString(electoralModelContext.presentationGroupsVector())));
			electoralModelContextNode.set("abstentionGroupsVector",
					mapper.readTree(mapper.writeValueAsString(electoralModelContext.abstentionGroupsVector())));
			verificationCardSetContextNode.set("electoralModelContext", electoralModelContextNode);

			verificationCardSetContextsNodes.add(verificationCardSetContextNode);
		}
		electionEventContextNode.set("verificationCardSetContexts", verificationCardSetContextsNodes);

		electionEventContextNode.set("startTime", mapper.readTree(mapper.writeValueAsString(electionEventContext.startTime())));
		electionEventContextNode.set("finishTime", mapper.readTree(mapper.writeValueAsString(electionEventContext.finishTime())));
		electionEventContextNode.put("maximumNumberOfVotingOptions", electionEventContext.maximumNumberOfVotingOptions());
		electionEventContextNode.put("maximumNumberOfSelections", electionEventContext.maximumNumberOfSelections());
		electionEventContextNode.put("maximumNumberOfWriteInsPlusOne", electionEventContext.maximumNumberOfWriteInsPlusOne());
		electionEventContextNode.set("presentationGroups", mapper.readTree(mapper.writeValueAsString(electionEventContext.presentationGroups())));

		rootNode.set("electionEventContext", electionEventContextNode);

		rootNode.put("tenantId", tenantId);

		final JsonNode signatureNode = SerializationTestData.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() {
		final String serializedPayload = mapper.writeValueAsString(electionEventContextPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() {
		final ElectionEventContextPayload deserializedPayload = mapper.readValue(rootNode.toString(), ElectionEventContextPayload.class);
		assertEquals(electionEventContextPayload, deserializedPayload);
	}

	static Stream<String> getInvalidStructure() {
		final ObjectNode invalidEncryptionGroup = rootNode.deepCopy();
		final ObjectNode encryptionGroupMissingG = mapper.createObjectNode();
		encryptionGroupMissingG.put("p", "Ag==");
		encryptionGroupMissingG.put("q", "Bx==");
		invalidEncryptionGroup.set("encryptionGroup", encryptionGroupMissingG);

		final ObjectNode invalidSmallPrimes = rootNode.deepCopy();
		final ArrayNode invalidSmallPrimesNode = mapper.createArrayNode();
		invalidSmallPrimesNode.add(5);
		invalidSmallPrimes.set("smallPrimes", invalidSmallPrimesNode);

		final ObjectNode invalidSeed = rootNode.deepCopy();
		invalidSeed.put("seed", "Y1_n1289022_TT00");

		final ObjectNode invalidSignature = rootNode.deepCopy();
		final ObjectNode invalidSignatureNode = mapper.createObjectNode();
		invalidSignatureNode.put("signatureContents", "invalidSignature");
		invalidSignature.set("signature", invalidSignatureNode);

		return Stream.of(invalidEncryptionGroup.toString(), invalidSmallPrimes.toString(), invalidSeed.toString(), invalidSignatureNode.toString());
	}

	@ParameterizedTest
	@MethodSource("getInvalidStructure")
	@DisplayName("deserialized with invalid structure throws a FailedValidationException")
	void deserializeInvalidStructure(final String invalidStructure) {
		assertThrows(FailedValidationException.class, () -> mapper.readValue(invalidStructure, ElectionEventContextPayload.class));
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() {
		final ElectionEventContextPayload deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(electionEventContextPayload), ElectionEventContextPayload.class);

		assertEquals(electionEventContextPayload, deserializedPayload);
	}

	@Test
	@DisplayName("construct with null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> new ElectionEventContextPayload(null, seed, smallPrimes, electionEventContext, tenantId));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContextPayload(encryptionGroup, null, smallPrimes, electionEventContext, tenantId));
		assertThrows(NullPointerException.class, () -> new ElectionEventContextPayload(encryptionGroup, seed, null, electionEventContext, tenantId));
		assertThrows(NullPointerException.class, () -> new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes, null, tenantId));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes, electionEventContext, null));
	}

	@Test
	@DisplayName("construct with encryption group different from primes mapping table's group throws an IllegalArgumentException")
	void constructWithInconsistentGroupsThrows() {
		final GqGroup differentEncryptionGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContextPayload(differentEncryptionGroup, seed, smallPrimes, electionEventContext, tenantId));
		assertEquals("The groups of the smallPrimes and the encryptionGroup must be equal.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("smallPrimes not in ascending order throws IllegalArgumentException")
	void smallPrimesNotInOrderThrows() {

		// Create payload with prime not in ascending order.
		final GroupVector<PrimeGqElement, GqGroup> smallPrimesNonAscending =
				smallPrimes.subVector(2, smallPrimes.size()).prepend(smallPrimes.get(0)).prepend(smallPrimes.get(1));

		final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContextPayload(encryptionGroup, seed, smallPrimesNonAscending, electionEventContext, tenantId));

		assertEquals("The elements of smallPrimes must be in ascending order.", ex.getMessage());
	}
}
