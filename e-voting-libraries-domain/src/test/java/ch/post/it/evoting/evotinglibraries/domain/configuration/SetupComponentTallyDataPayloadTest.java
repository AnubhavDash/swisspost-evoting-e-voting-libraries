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
package ch.post.it.evoting.evotinglibraries.domain.configuration;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.SerializationUtils;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class SetupComponentTallyDataPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final Random random = RandomFactory.createRandom();
	private static final Hash hash = HashFactory.createHash();
	private static SetupComponentTallyDataPayload setupComponentTallyDataPayload;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		// Create payload.
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String ballotBoxDefaultTitle = random.genRandomString(ID_LENGTH, base16Alphabet);
		final GqGroup encryptionGroup = SerializationUtils.getGqGroup();
		final ImmutableList<String> verificationCardIds = ImmutableList.of(
				random.genRandomString(ID_LENGTH, base16Alphabet),
				random.genRandomString(ID_LENGTH, base16Alphabet),
				random.genRandomString(ID_LENGTH, base16Alphabet));
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> verificationCardPublicKeys = GroupVector.of(
				SerializationUtils.getPublicKey(),
				SerializationUtils.getPublicKey(),
				SerializationUtils.getPublicKey());

		setupComponentTallyDataPayload = new SetupComponentTallyDataPayload(encryptionGroup, electionEventId, verificationCardSetId,
				verificationCardIds, ballotBoxDefaultTitle,
				verificationCardPublicKeys);

		final ImmutableByteArray payloadHash = hash.recursiveHash(setupComponentTallyDataPayload);

		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		setupComponentTallyDataPayload.setSignature(signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.set("encryptionGroup", mapper.readTree(mapper.writeValueAsString(encryptionGroup)));
		rootNode.set("electionEventId", mapper.readTree(mapper.writeValueAsString(electionEventId)));
		rootNode.set("verificationCardSetId", mapper.readTree(mapper.writeValueAsString(verificationCardSetId)));
		rootNode.set("verificationCardIds", mapper.readTree(mapper.writeValueAsString(verificationCardIds)));
		rootNode.set("ballotBoxDefaultTitle", mapper.readTree(mapper.writeValueAsString(ballotBoxDefaultTitle)));
		rootNode.set("verificationCardPublicKeys", mapper.readTree(mapper.writeValueAsString(verificationCardPublicKeys)));
		rootNode.set("signature", mapper.readTree(mapper.writeValueAsString(signature)));

	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(setupComponentTallyDataPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws IOException {
		final SetupComponentTallyDataPayload deserializedPayload = mapper.readValue(rootNode.toString(), SetupComponentTallyDataPayload.class);
		assertEquals(setupComponentTallyDataPayload, deserializedPayload);
	}

	static Stream<String> getInvalidStructure() {
		final ObjectNode invalidElectionEventId = rootNode.deepCopy();
		invalidElectionEventId.put("electionEventId", "invalidId");

		final ObjectNode invalidVerificationCardSetId = rootNode.deepCopy();
		invalidVerificationCardSetId.put("verificationCardSetId", "invalidId");

		final ObjectNode invalidSignature = rootNode.deepCopy();
		invalidSignature.put("signature", "invalidSignature");

		final ObjectNode additionalValue = rootNode.deepCopy();
		additionalValue.put("additionalValue", "additionalValue");

		return Stream.of(invalidElectionEventId.toString(), invalidVerificationCardSetId.toString(), invalidSignature.toString(),
				additionalValue.toString());
	}

	@ParameterizedTest
	@MethodSource("getInvalidStructure")
	@DisplayName("deserialized with invalid structure throws a FailedValidationException")
	void deserializeWithInvalidStructure(final String invalidStructure) {
		assertThrows(FailedValidationException.class, () -> mapper.readValue(invalidStructure, SetupComponentTallyDataPayload.class));
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final SetupComponentTallyDataPayload deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(setupComponentTallyDataPayload), SetupComponentTallyDataPayload.class);

		assertEquals(setupComponentTallyDataPayload, deserializedPayload);
	}
}
