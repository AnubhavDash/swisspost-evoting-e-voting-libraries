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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class SetupComponentPublicKeysPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final Hash hash = HashFactory.createHash();
	private static final GqGroup encryptionGroup = SerializationTestData.getGqGroup();
	private static final Random random = RandomFactory.createRandom();
	private static final GroupVector<SchnorrProof, ZqGroup> schnorrProofs = SerializationTestData.createSchnorrProofs(2);
	private static SetupComponentPublicKeysPayload setupComponentPublicKeysPayload;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {
		final String electionEventId = random.genRandomString(ID_LENGTH, Base16Alphabet.getInstance());

		// Create payload.
		final ImmutableList<ControlComponentPublicKeys> combinedControlComponentPublicKeys = IntStream.rangeClosed(1, 4)
				.mapToObj(SetupComponentPublicKeysPayloadTest::generateCombinedControlComponentPublicKeys)
				.collect(toImmutableList());

		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = SerializationTestData.getPublicKey();

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodePublicKeys = combinedControlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::ccrjChoiceReturnCodesEncryptionPublicKey).collect(GroupVector.toGroupVector());

		final ElGamal elGamal = ElGamalFactory.createElGamal();
		final ElGamalMultiRecipientPublicKey choiceReturnCodesPublicKey = elGamal.combinePublicKeys(ccrChoiceReturnCodePublicKeys);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = Streams.concat(
				combinedControlComponentPublicKeys.stream()
						.map(ControlComponentPublicKeys::ccmjElectionPublicKey),
				Stream.of(electoralBoardPublicKey)).collect(GroupVector.toGroupVector());

		final ElGamalMultiRecipientPublicKey electionPublicKey = elGamal.combinePublicKeys(ccmElectionPublicKeys);

		final SetupComponentPublicKeys setupComponentPublicKeys = new SetupComponentPublicKeys(combinedControlComponentPublicKeys,
				electoralBoardPublicKey, schnorrProofs, electionPublicKey, choiceReturnCodesPublicKey);
		setupComponentPublicKeysPayload = new SetupComponentPublicKeysPayload(encryptionGroup, electionEventId, setupComponentPublicKeys);

		final ImmutableByteArray payloadHash = hash.recursiveHash(setupComponentPublicKeysPayload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		setupComponentPublicKeysPayload.setSignature(signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		final JsonNode encryptionGroupNode = SerializationTestData.createEncryptionGroupNode(encryptionGroup);
		rootNode.set("encryptionGroup", encryptionGroupNode);

		rootNode.put("electionEventId", electionEventId);

		final ObjectNode setupComponentPublicKeysNode = mapper.createObjectNode();

		final ArrayNode combinedControlComponentPublicKeysNodes = mapper.createArrayNode();

		for (final ControlComponentPublicKeys combinedControlComponentPublicKey : combinedControlComponentPublicKeys) {
			final ObjectNode combinedControlComponentPublicKeyNode = mapper.createObjectNode();
			combinedControlComponentPublicKeyNode.put("nodeId", combinedControlComponentPublicKey.nodeId());

			final ElGamalMultiRecipientPublicKey ccrChoiceReturnCodesEncryptionPublicKey = combinedControlComponentPublicKey.ccrjChoiceReturnCodesEncryptionPublicKey();
			final ArrayNode ccrChoiceReturnCodesEncryptionPublicKeyElements = SerializationTestData.createPublicKeyNode(
					ccrChoiceReturnCodesEncryptionPublicKey);

			final ElGamalMultiRecipientPublicKey ccmElectionPublicKey = combinedControlComponentPublicKey.ccmjElectionPublicKey();
			final ArrayNode ccmElectionPublicKeyElements = SerializationTestData.createPublicKeyNode(ccmElectionPublicKey);

			// schnorrProof
			final JsonNode schnorrProofsNodes = mapper.readTree(mapper.writeValueAsString(schnorrProofs));

			combinedControlComponentPublicKeyNode.set("ccrjChoiceReturnCodesEncryptionPublicKey", ccrChoiceReturnCodesEncryptionPublicKeyElements);
			combinedControlComponentPublicKeyNode.set("ccrjSchnorrProofs", schnorrProofsNodes);
			combinedControlComponentPublicKeyNode.set("ccmjElectionPublicKey", ccmElectionPublicKeyElements);
			combinedControlComponentPublicKeyNode.set("ccmjSchnorrProofs", schnorrProofsNodes);
			combinedControlComponentPublicKeysNodes.add(combinedControlComponentPublicKeyNode);
		}

		setupComponentPublicKeysNode.set("combinedControlComponentPublicKeys", combinedControlComponentPublicKeysNodes);

		final ArrayNode electoralBoardPublicKeyNodeElements = SerializationTestData.createPublicKeyNode(electoralBoardPublicKey);
		setupComponentPublicKeysNode.set("electoralBoardPublicKey", electoralBoardPublicKeyNodeElements);

		final JsonNode schnorrProofsNodes = mapper.readTree(mapper.writeValueAsString(schnorrProofs));
		setupComponentPublicKeysNode.set("electoralBoardSchnorrProofs", schnorrProofsNodes);

		final ArrayNode electionPublicKeyNodeElements = SerializationTestData.createPublicKeyNode(electionPublicKey);
		setupComponentPublicKeysNode.set("electionPublicKey", electionPublicKeyNodeElements);

		final ArrayNode choiceReturnCodesPublicKeyNodeElements = SerializationTestData.createPublicKeyNode(choiceReturnCodesPublicKey);
		setupComponentPublicKeysNode.set("choiceReturnCodesEncryptionPublicKey", choiceReturnCodesPublicKeyNodeElements);

		rootNode.set("setupComponentPublicKeys", setupComponentPublicKeysNode);

		final JsonNode signatureNode = SerializationTestData.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(setupComponentPublicKeysPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws IOException {
		final SetupComponentPublicKeysPayload deserializedPayload = mapper.readValue(rootNode.toString(), SetupComponentPublicKeysPayload.class);
		assertEquals(setupComponentPublicKeysPayload, deserializedPayload);
	}

	static Stream<String> getInvalidStructure() {
		final ObjectNode invalidElectionEventId = rootNode.deepCopy();
		invalidElectionEventId.put("electionEventId", "invalidId");

		final ObjectNode invalidSignature = rootNode.deepCopy();
		invalidSignature.put("signature", "invalidSignature");

		final ObjectNode additionalValue = rootNode.deepCopy();
		additionalValue.put("additionalValue", "additionalValue");

		return Stream.of(invalidElectionEventId.toString(), invalidSignature.toString(), additionalValue.toString());
	}

	@ParameterizedTest
	@MethodSource("getInvalidStructure")
	@DisplayName("deserialized with invalid structure throws a FailedValidationException")
	void deserializeWithInvalidStructure(final String invalidStructure) {
		assertThrows(FailedValidationException.class, () -> mapper.readValue(invalidStructure, SetupComponentPublicKeysPayload.class));
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final SetupComponentPublicKeysPayload deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(setupComponentPublicKeysPayload), SetupComponentPublicKeysPayload.class);

		assertEquals(setupComponentPublicKeysPayload, deserializedPayload);
	}

	private static ControlComponentPublicKeys generateCombinedControlComponentPublicKeys(final int nodeId) {
		final ElGamalMultiRecipientPublicKey ccrChoiceReturnCodesEncryptionPublicKey = SerializationTestData.getPublicKey();
		final ElGamalMultiRecipientPublicKey ccmElectionPublicKey = SerializationTestData.getPublicKey();
		return new ControlComponentPublicKeys(nodeId, ccrChoiceReturnCodesEncryptionPublicKey, schnorrProofs, ccmElectionPublicKey, schnorrProofs);
	}
}
