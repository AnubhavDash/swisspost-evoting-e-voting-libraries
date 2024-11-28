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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.evotinglibraries.domain.MapperSetUp;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class ControlComponentShufflePayloadTest extends MapperSetUp {

	private static final String ELECTION_EVENT_ID = "4B7A8F063B564DBF8E24420D3F52F54F";
	private static final String BALLOT_BOX_ID = "CBF8AC1C1BCF444DA0CCF5D7E956153B";
	private static final int NBR_CIPHERTEXT = 4;
	private static final SecureRandom secureRandom = new SecureRandom();
	private static final byte[] randomBytes = new byte[10];

	private static ObjectNode rootNode;
	private static ControlComponentShufflePayload controlComponentShufflePayload;

	@BeforeAll
	static void setUpAll() throws JsonProcessingException {
		final String electionEventId = ELECTION_EVENT_ID;
		final String ballotBoxId = BALLOT_BOX_ID;

		final GqGroup gqGroup = SerializationTestData.getGqGroup();

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = SerializationTestData.getCiphertexts(NBR_CIPHERTEXT);

		final GroupVector<DecryptionProof, ZqGroup> decryptionProofs = SerializationTestData.getDecryptionProofs(ciphertexts.size());
		final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts, decryptionProofs);

		// Generate random bytes for signature content and create payload signature.
		secureRandom.nextBytes(randomBytes);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(new ImmutableByteArray(randomBytes));

		final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts, SerializationTestData.createShuffleArgument());

		controlComponentShufflePayload = new ControlComponentShufflePayload(gqGroup, electionEventId, ballotBoxId, 1, verifiableShuffle,
				verifiableDecryptions, signature);

		// Create expected json.
		rootNode = mapper.createObjectNode();

		final JsonNode encryptionGroupNode = mapper.readTree(mapper.writeValueAsString(gqGroup));
		rootNode.set("encryptionGroup", encryptionGroupNode);

		final JsonNode electionEventIdNode = mapper.readTree(mapper.writeValueAsString(electionEventId));
		rootNode.set("electionEventId", electionEventIdNode);

		final JsonNode ballotBoxIdNode = mapper.readTree(mapper.writeValueAsString(ballotBoxId));
		rootNode.set("ballotBoxId", ballotBoxIdNode);

		rootNode.put("nodeId", 1);

		final ObjectNode verifiableShuffleNode = SerializationTestData.createVerifiableShuffleNode(verifiableShuffle);
		rootNode.set("verifiableShuffle", verifiableShuffleNode);

		final JsonNode verifiableDecryptionNode = mapper.readTree(mapper.writeValueAsString(verifiableDecryptions));
		rootNode.set("verifiableDecryptions", verifiableDecryptionNode);

		final JsonNode signatureNode = SerializationTestData.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialize ShufflePayload gives expected json")
	void serializeShufflePayload() throws JsonProcessingException {
		final String serializedShufflePayload = mapper.writeValueAsString(controlComponentShufflePayload);

		assertEquals(rootNode.toString(), serializedShufflePayload);
	}

	@Test
	@DisplayName("deserialize ShufflePayload gives expected ShufflePayload")
	void deserializeShufflePayload() throws IOException {
		final ControlComponentShufflePayload deserializedPayload = mapper.readValue(rootNode.toString(), ControlComponentShufflePayload.class);

		assertEquals(controlComponentShufflePayload, deserializedPayload);
	}

	static Stream<String> getInvalidStructure() {
		final ObjectNode invalidElectionEventId = rootNode.deepCopy();
		invalidElectionEventId.put("electionEventId", "invalidId");

		final ObjectNode invalidBallotBoxId = rootNode.deepCopy();
		invalidBallotBoxId.put("ballotBoxId", "invalidId");

		final ObjectNode invalidVerifiableShuffle = rootNode.deepCopy();
		invalidVerifiableShuffle.put("verifiableShuffle", "invalidVerifiableShuffle");

		final ObjectNode invalidShuffleArgument = rootNode.deepCopy();
		final ObjectNode invalidVerifiableShuffleNode = mapper.createObjectNode();
		invalidVerifiableShuffleNode.put("verifiableShuffleArgument", "invalidShuffleArgument");
		invalidShuffleArgument.set("verifiableShuffle", invalidVerifiableShuffleNode);

		final ObjectNode additionalValue = rootNode.deepCopy();
		additionalValue.put("additionalValue", "additionalValue");

		return Stream.of(invalidElectionEventId.toString(), invalidBallotBoxId.toString(), invalidVerifiableShuffle.toString(),
				invalidShuffleArgument.toString(), additionalValue.toString());
	}

	@ParameterizedTest
	@MethodSource("getInvalidStructure")
	@DisplayName("deserialize with invalid structure throws a FailedValidationException")
	void deserializeWithInvalidStructure(final String invalidStructure) {
		assertThrows(FailedValidationException.class, () -> mapper.readValue(invalidStructure, ControlComponentShufflePayload.class));
	}

	@Test
	@DisplayName("serialize then deserialized gives original ShufflePayload")
	void cycle() throws IOException {
		final String serializedShufflePayload = mapper.writeValueAsString(controlComponentShufflePayload);

		final ControlComponentShufflePayload deserializedPayload = mapper.readValue(serializedShufflePayload, ControlComponentShufflePayload.class);

		assertEquals(controlComponentShufflePayload, deserializedPayload);
	}

	@Nested
	@DisplayName("Constructing a ControlComponentShufflePayload with")
	class ControlComponentShufflePayloadConsistencyCheckTest {

		private GqGroup encryptionGroup;
		private String electionEventId;
		private String ballotBoxId;
		private int nodeId;
		private VerifiableDecryptions verifiableDecryptions;
		private VerifiableShuffle verifiableShuffle;

		@BeforeEach
		void setup() {
			encryptionGroup = SerializationTestData.getGqGroup();
			electionEventId = ELECTION_EVENT_ID;
			ballotBoxId = BALLOT_BOX_ID;
			nodeId = secureRandom.nextInt(4) + 1;
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = SerializationTestData.getCiphertexts(NBR_CIPHERTEXT);

			final GroupVector<DecryptionProof, ZqGroup> decryptionProofs = SerializationTestData.getDecryptionProofs(ciphertexts.size());
			verifiableDecryptions = new VerifiableDecryptions(ciphertexts, decryptionProofs);

			verifiableShuffle = new VerifiableShuffle(ciphertexts, SerializationTestData.createShuffleArgument());
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void constructWithNullParameters() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponentShufflePayload(null, electionEventId, ballotBoxId, nodeId, verifiableShuffle,
									verifiableDecryptions
							)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponentShufflePayload(encryptionGroup, null, ballotBoxId, nodeId, verifiableShuffle,
									verifiableDecryptions
							)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponentShufflePayload(encryptionGroup, electionEventId, null, nodeId, verifiableShuffle,
									verifiableDecryptions
							)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponentShufflePayload(encryptionGroup, electionEventId, ballotBoxId, nodeId, verifiableShuffle, null)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponentShufflePayload(encryptionGroup, electionEventId, ballotBoxId, nodeId, null,
									verifiableDecryptions
							))
			);
		}

		@Test
		@DisplayName("nodeId out of range throws IllegalArgumentException")
		void constructWithBadNodeId() {
			final IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
					() -> new ControlComponentShufflePayload(encryptionGroup, electionEventId, ballotBoxId, 0, verifiableShuffle,
							verifiableDecryptions
					));
			assertEquals(String.format("The node id must be part of the known node ids. [nodeId: %s]", 0),
					Throwables.getRootCause(exception1).getMessage());

			final IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
					() -> new ControlComponentShufflePayload(encryptionGroup, electionEventId, ballotBoxId, 5, verifiableShuffle,
							verifiableDecryptions
					));
			assertEquals(String.format("The node id must be part of the known node ids. [nodeId: %s]", 5),
					Throwables.getRootCause(exception2).getMessage());
		}

		@Test
		@DisplayName("encryption group being different from VerifiableDecryptions' or VerifiableShuffle's group throws IllegalArgumentException")
		void constructWithInconsistentGroups() {
			final VerifiableDecryptions otherVerifiableDecryptions = spy(verifiableDecryptions);
			final GqGroup otherEncryptionGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
			doReturn(otherEncryptionGroup).when(otherVerifiableDecryptions).getGroup();
			final IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
					() -> new ControlComponentShufflePayload(encryptionGroup, electionEventId, ballotBoxId, nodeId, verifiableShuffle,
							otherVerifiableDecryptions
					));
			assertEquals("The verifiable decryptions' group should be equal to the encryption group.",
					Throwables.getRootCause(exception1).getMessage());

			final IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
					() -> new ControlComponentShufflePayload(otherEncryptionGroup, electionEventId, ballotBoxId, nodeId, verifiableShuffle,
							otherVerifiableDecryptions
					));
			assertEquals("The verifiable shuffle's group should be equal to the encryption group.", Throwables.getRootCause(exception2).getMessage());
		}

		@Test
		@DisplayName("VerifiableDecryptions' and VerifiableShuffle's number of ciphertexts being different throws IllegalArgumentException")
		void constructWithInconsistentNumberCiphertexts() {
			final VerifiableDecryptions otherVerifiableDecryptions = spy(verifiableDecryptions);
			doReturn(verifiableDecryptions.get_N() + 1).when(otherVerifiableDecryptions).get_N();
			final IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
					() -> new ControlComponentShufflePayload(encryptionGroup, electionEventId, ballotBoxId, nodeId, verifiableShuffle,
							otherVerifiableDecryptions
					));
			assertEquals("The verifiable decryptions and the verifiable shuffle must have the same number of ciphertexts.",
					Throwables.getRootCause(exception1).getMessage());
		}

		@Test
		@DisplayName("VerifiableDecryptions' and VerifiableShuffle's number of ciphertext elements being different throws IllegalArgumentException")
		void constructWithInconsistentNumberCiphertextElements() {
			final VerifiableDecryptions otherVerifiableDecryptions = spy(verifiableDecryptions);
			doReturn(verifiableDecryptions.get_l() + 1).when(otherVerifiableDecryptions).get_l();
			final IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
					() -> new ControlComponentShufflePayload(encryptionGroup, electionEventId, ballotBoxId, nodeId, verifiableShuffle,
							otherVerifiableDecryptions
					));
			assertEquals("The verifiable decryptions' and the verifiable shuffle's ciphertexts must have the same element size.",
					Throwables.getRootCause(exception1).getMessage());
		}
	}
}
