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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.evotinglibraries.domain.MapperSetUp;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ControlComponentVotesHashPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("A ControlComponentVotesHashPayload")
class ControlComponentVotesHashPayloadTest extends MapperSetUp {
	private static final int NODE_ID = 1;
	private static final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();
	private static final ControlComponentVotesHashPayloadGenerator controlComponentVotesHashPayloadGenerator = new ControlComponentVotesHashPayloadGenerator();
	private static String electionEventId;
	private static String ballotBoxId;
	private static String encryptedConfirmedVotesHash;

	private static ObjectNode rootNode;
	private static ControlComponentVotesHashPayload controlComponentVotesHashPayload;

	@BeforeAll
	static void setUpAll() throws JsonProcessingException {

		controlComponentVotesHashPayload = controlComponentVotesHashPayloadGenerator.generate(NODE_ID);

		electionEventId = controlComponentVotesHashPayload.getElectionEventId();
		ballotBoxId = controlComponentVotesHashPayload.getBallotBoxId();
		encryptedConfirmedVotesHash = controlComponentVotesHashPayload.getEncryptedConfirmedVotesHash();
		final CryptoPrimitivesSignature signature = controlComponentVotesHashPayload.getSignature();

		// Create expected json.
		rootNode = mapper.createObjectNode();

		final JsonNode electionEventIdNode = mapper.readTree(mapper.writeValueAsString(electionEventId));
		rootNode.set("electionEventId", electionEventIdNode);

		final JsonNode ballotBoxIdNode = mapper.readTree(mapper.writeValueAsString(ballotBoxId));
		rootNode.set("ballotBoxId", ballotBoxIdNode);

		rootNode.put("nodeId", NODE_ID);

		final JsonNode encryptedConfirmedVotesHashNode = mapper.readTree(mapper.writeValueAsString(encryptedConfirmedVotesHash));
		rootNode.set("encryptedConfirmedVotesHash", encryptedConfirmedVotesHashNode);

		final JsonNode signatureNode = SerializationTestData.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serialized = mapper.writeValueAsString(controlComponentVotesHashPayload);

		assertEquals(rootNode.toString(), serialized);
	}

	@Test
	@DisplayName("deserialized gives expected")
	void deserializePayload() throws IOException {
		final ControlComponentVotesHashPayload deserializedPayload = mapper.readValue(rootNode.toString(), ControlComponentVotesHashPayload.class);

		assertEquals(controlComponentVotesHashPayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialize then deserialized gives original payload")
	void cycle() throws IOException {
		final String serializedPayload = mapper.writeValueAsString(controlComponentVotesHashPayload);

		final ControlComponentVotesHashPayload deserializedPayload = mapper.readValue(serializedPayload, ControlComponentVotesHashPayload.class);

		assertEquals(controlComponentVotesHashPayload, deserializedPayload);
	}

	@Nested
	@DisplayName("built with")
	class ControlComponentVotesHashPayloadConsistencyCheckTest {

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void constructWithNullParameters() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponentVotesHashPayload(null, ballotBoxId, NODE_ID, encryptedConfirmedVotesHash)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponentVotesHashPayload(electionEventId, null, NODE_ID, encryptedConfirmedVotesHash)),
					() -> assertThrows(NullPointerException.class,
							() -> new ControlComponentVotesHashPayload(electionEventId, ballotBoxId, NODE_ID, null))
			);
		}

		@Test
		@DisplayName("nodeId out of range throws IllegalArgumentException")
		void invalidNodeId() {
			final int invalidNodeId = 0;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ControlComponentVotesHashPayload(electionEventId, ballotBoxId, invalidNodeId, encryptedConfirmedVotesHash));
			assertEquals(String.format("The node id must be part of the known node ids. [nodeId: %s]", invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("longer encrypted confirmed votes hash throws IllegalArgumentException")
		void longerEncryptedConfirmedVotesHash() {
			final String longerEncryptedConfirmedVotesHash = Stream.generate(() -> Base64Alphabet.getInstance().get(0))
					.limit(BASE64_ENCODED_HASH_OUTPUT_LENGTH + 1)
					.collect(Collectors.joining());

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ControlComponentVotesHashPayload(electionEventId, ballotBoxId, NODE_ID, longerEncryptedConfirmedVotesHash));
			assertEquals(String.format("The hash of the encrypted, confirmed votes must be of size %s. [size: %s]", BASE64_ENCODED_HASH_OUTPUT_LENGTH,
					longerEncryptedConfirmedVotesHash.length()), Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("shorter encrypted confirmed votes hash throws IllegalArgumentException")
		void shorterEncryptedConfirmedVotesHash() {
			final String shorterEncryptedConfirmedVotesHash = Stream.generate(() -> Base64Alphabet.getInstance().get(0))
					.limit(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1)
					.collect(Collectors.joining());

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ControlComponentVotesHashPayload(electionEventId, ballotBoxId, NODE_ID, shorterEncryptedConfirmedVotesHash));
			assertEquals(String.format("The hash of the encrypted, confirmed votes must be of size %s. [size: %s]", BASE64_ENCODED_HASH_OUTPUT_LENGTH,
					shorterEncryptedConfirmedVotesHash.length()), Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("non-Base64 encoded encrypted confirmed votes hash throws IllegalArgumentException")
		void nonBase64EncryptedConfirmedVotesHash() {
			final String nonBase64EncryptedConfirmedVotesHash = Stream.generate(() -> base64Alphabet.get(0))
					.limit(BASE64_ENCODED_HASH_OUTPUT_LENGTH - 1)
					.collect(Collectors.joining()) + "$";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> new ControlComponentVotesHashPayload(electionEventId, ballotBoxId, NODE_ID, nonBase64EncryptedConfirmedVotesHash));
			assertEquals(String.format("The given string is not a valid Base64 encoded string. [string: %s].", nonBase64EncryptedConfirmedVotesHash),
					Throwables.getRootCause(failedValidationException).getMessage());
		}

	}
}
