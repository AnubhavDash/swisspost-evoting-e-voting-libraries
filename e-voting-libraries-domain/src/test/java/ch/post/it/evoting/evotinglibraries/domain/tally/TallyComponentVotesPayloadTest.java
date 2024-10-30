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
package ch.post.it.evoting.evotinglibraries.domain.tally;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.SerializationUtils;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class TallyComponentVotesPayloadTest {

	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
	private static final Random random = RandomFactory.createRandom();
	private static final Hash hash = HashFactory.createHash();
	private static ObjectNode rootNode;
	private static TallyComponentVotesPayload tallyComponentVotesPayload;
	private static String electionEventId;
	private static String ballotBoxId;
	private static GqGroup gqGroup;
	private static GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> votes;
	private static ImmutableList<ImmutableList<String>> decodedWriteInVotes;

	@BeforeAll
	static void setUpAll() {
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();

		// Create payload.
		electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);

		gqGroup = GroupTestData.getLargeGqGroup();

		final int desiredNumberOfPrimes = 3;
		final GroupVector<PrimeGqElement, GqGroup> primeGroupMembers =
				PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, desiredNumberOfPrimes);
		votes = GroupVector.of(GroupVector.from(primeGroupMembers),
				GroupVector.from(primeGroupMembers));

		final ImmutableList<ImmutableList<String>> actualSelectedVotingOptions = votes.stream()
				.map(actualSelectedVotingOption -> actualSelectedVotingOption.stream()
						.map(v -> "124124aa-154153|id-for-candidate")
						.collect(toImmutableList()))
				.collect(toImmutableList());

		decodedWriteInVotes = votes.stream()
				.map(actualSelectedVotingOption -> actualSelectedVotingOption.stream()
						.map(v -> "James Bond")
						.collect(toImmutableList()))
				.collect(toImmutableList());

		final TallyComponentVotesPayload payload = new TallyComponentVotesPayload(electionEventId, ballotBoxId, gqGroup, votes,
				actualSelectedVotingOptions, decodedWriteInVotes);
		final ImmutableByteArray payloadHash = hash.recursiveHash(payload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		payload.setSignature(signature);

		tallyComponentVotesPayload = payload;

		// Create expected Json.
		rootNode = objectMapper.createObjectNode();

		final JsonNode encryptionGroupNode = SerializationUtils.createEncryptionGroupNode(gqGroup);
		rootNode.put("electionEventId", electionEventId);
		rootNode.put("ballotBoxId", ballotBoxId);
		rootNode.set("encryptionGroup", encryptionGroupNode);
		rootNode.set("encryptionGroup", encryptionGroupNode);

		final JsonNode votesNode = SerializationUtils.createVotesNode(votes);
		rootNode.set("votes", votesNode);

		final JsonNode actualSelectedVotingOptionsNode = SerializationUtils.createActualSelectedVotingOptionsNode(actualSelectedVotingOptions);
		rootNode.set("actualSelectedVotingOptions", actualSelectedVotingOptionsNode);

		final JsonNode decodedWriteInVotesNode = SerializationUtils.createDecodedWriteInVotesNode(decodedWriteInVotes);
		rootNode.set("decodedWriteInVotes", decodedWriteInVotesNode);

		final JsonNode signatureNode = SerializationUtils.createSignatureNode(signature);
		rootNode.set("signature", signatureNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = objectMapper.writeValueAsString(tallyComponentVotesPayload);

		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws JsonProcessingException {
		final TallyComponentVotesPayload deserializedPayload = objectMapper.readValue(rootNode.toString(),
				TallyComponentVotesPayload.class);

		assertEquals(tallyComponentVotesPayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws JsonProcessingException {
		final TallyComponentVotesPayload deserializedPayload = objectMapper
				.readValue(objectMapper.writeValueAsString(tallyComponentVotesPayload), TallyComponentVotesPayload.class);

		assertEquals(tallyComponentVotesPayload, deserializedPayload);
	}

	@ParameterizedTest
	@MethodSource("invalidActualVotingOptions")
	@DisplayName("created with invalid actual voting options throws FailedValidationException.")
	void invalidActualVotingOptionThrows(final ImmutableList<ImmutableList<String>> invalidVotingOptions) {
		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> new TallyComponentVotesPayload(electionEventId, ballotBoxId, gqGroup, votes, invalidVotingOptions, decodedWriteInVotes));

		assertTrue(Throwables.getRootCause(exception).getMessage().startsWith("The given string does not comply with the required format."));
	}

	private static Stream<Arguments> invalidActualVotingOptions() {
		final ImmutableList<ImmutableList<String>> greaterThanMax = ImmutableList.of(
				ImmutableList.of("valid|0", "valid|1", "valid|2"),
				ImmutableList.of("123456789101112131415161718192021222324252627282930|0", "valid|4", "valid|3"));
		final ImmutableList<ImmutableList<String>> blank = ImmutableList.of(
				ImmutableList.of("valid|0", "valid|1", "valid|2"),
				ImmutableList.of("   |  ", "valid|4", "valid|3"));
		final ImmutableList<ImmutableList<String>> invalidXml = ImmutableList.of(
				ImmutableList.of("valid|0", "valid|1", "valid|2"),
				ImmutableList.of("invalid| ", "valid|4", "valid|3"));

		return Stream.of(
				Arguments.of(greaterThanMax),
				Arguments.of(blank),
				Arguments.of(invalidXml)
		);
	}
}
