/*
 * (c) Copyright 2023 Swiss Post Ltd.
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

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

class ElectionEventContextPayloadTest {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final Hash hash = HashFactory.createHash();
	private static final GqGroup encryptionGroup = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(2));
	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final Alphabet BASE_64_ALPHABET = Base64Alphabet.getInstance();
	private static ElectionEventContextPayload electionEventContextPayload;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws JsonProcessingException {

		// Create payload.
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String electionEventAlias = random.genRandomString(100, BASE_64_ALPHABET) + "!";
		final String electionEventDescription = random.genRandomString(100, BASE_64_ALPHABET) + "?";
		final List<VerificationCardSetContext> verificationCardSetContexts = new ArrayList<>();

		IntStream.rangeClosed(1, 2).forEach(i -> verificationCardSetContexts.add(generatedVerificationCardSetContext()));

		final LocalDateTime startTime = LocalDateTime.now().minusDays(1);
		final LocalDateTime finishTime = startTime.plusWeeks(1);

		final ElectionEventContext electionEventContext = new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription,
				verificationCardSetContexts, startTime, finishTime);

		electionEventContextPayload = new ElectionEventContextPayload(encryptionGroup, electionEventContext);

		final byte[] payloadHash = hash.recursiveHash(electionEventContextPayload);

		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		electionEventContextPayload.setSignature(signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		final JsonNode encryptionGroupNode = SerializationTestData.createEncryptionGroupNode(encryptionGroup);
		rootNode.set("encryptionGroup", encryptionGroupNode);

		final ObjectNode electionEventContextNode = mapper.createObjectNode();
		electionEventContextNode.put("electionEventId", electionEventId);
		electionEventContextNode.put("electionEventAlias", electionEventAlias);
		electionEventContextNode.put("electionEventDescription", electionEventDescription);

		final ArrayNode verificationCardSetContextsNodes = mapper.createArrayNode();
		for (final VerificationCardSetContext verificationCardSetContext : verificationCardSetContexts) {
			final ObjectNode verificationCardSetContextNode = mapper.createObjectNode();
			verificationCardSetContextNode.put("verificationCardSetId", verificationCardSetContext.verificationCardSetId());
			verificationCardSetContextNode.put("verificationCardSetAlias", verificationCardSetContext.verificationCardSetAlias());
			verificationCardSetContextNode.put("verificationCardSetDescription", verificationCardSetContext.verificationCardSetDescription());
			verificationCardSetContextNode.put("ballotBoxId", verificationCardSetContext.ballotBoxId());
			verificationCardSetContextNode.set("ballotBoxStartTime",
					mapper.readTree(mapper.writeValueAsString(verificationCardSetContext.ballotBoxStartTime())));
			verificationCardSetContextNode.set("ballotBoxFinishTime",
					mapper.readTree(mapper.writeValueAsString(verificationCardSetContext.ballotBoxFinishTime())));
			verificationCardSetContextNode.put("testBallotBox", verificationCardSetContext.testBallotBox());
			verificationCardSetContextNode.put("numberOfVotingCards", verificationCardSetContext.numberOfVotingCards());
			verificationCardSetContextNode.put("gracePeriod", verificationCardSetContext.gracePeriod());
			verificationCardSetContextNode.set("primesMappingTable",
					mapper.readTree(mapper.writeValueAsString(verificationCardSetContext.primesMappingTable())));

			final JsonNode ciSelectionsJson;
			final JsonNode listOfWriteInOptionsJson;

			ciSelectionsJson = mapper.readTree(
					mapper.writeValueAsString(verificationCardSetContext.ciSelections()));
			listOfWriteInOptionsJson = mapper.readTree(
					mapper.writeValueAsString(verificationCardSetContext.listOfWriteInOptions()));

			verificationCardSetContextNode.set("ciSelections", ciSelectionsJson);
			verificationCardSetContextNode.set("listOfWriteInOptions", listOfWriteInOptionsJson);

			verificationCardSetContextsNodes.add(verificationCardSetContextNode);
		}
		electionEventContextNode.set("verificationCardSetContexts", verificationCardSetContextsNodes);

		electionEventContextNode.set("startTime", mapper.readTree(mapper.writeValueAsString(startTime)));
		electionEventContextNode.set("finishTime", mapper.readTree(mapper.writeValueAsString(finishTime)));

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
		assertThrows(NullPointerException.class, () -> new ElectionEventContextPayload(null, electionEventContext));
		assertThrows(NullPointerException.class, () -> new ElectionEventContextPayload(encryptionGroup, null));
	}

	@Test
	@DisplayName("construct with encryption group different from primes mapping table's group throws an IllegalArgumentException")
	void constructWithInconsistentGroupsThrows() {
		final GqGroup differentEncryptionGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContextPayload(differentEncryptionGroup, electionEventContext));
		assertEquals("The encryption group and the verification card set contexts' primes mapping tables' groups must be the same.",
				Throwables.getRootCause(exception).getMessage());
	}

	private static VerificationCardSetContext generatedVerificationCardSetContext() {
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetAlias = random.genRandomString(100, BASE_64_ALPHABET);
		final String verificationCardSetDescription = random.genRandomString(100, BASE_64_ALPHABET);
		final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final LocalDateTime ballotBoxStartTime = LocalDateTime.now();
		final LocalDateTime ballotBoxFinishTime = ballotBoxStartTime.plusDays(5);
		final boolean testBallotBox = Math.random() < 0.5;
		final int numberOfVotingCards = 10;
		final int gracePeriod = 900;

		final PrimesMappingTable primesMappingTable = PrimesMappingTableUtils.genPrimesMappingTable(encryptionGroup, 2);

		final List<String> ciSelections = List.of(primesMappingTable.getCiVotingOptions().get(0));

		final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions = GroupVector.of(primesMappingTable.getPTable().get(0).encodedVotingOption());

		return new VerificationCardSetContext.Builder()
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardSetAlias(verificationCardSetAlias)
				.setVerificationCardSetDescription(verificationCardSetDescription)
				.setBallotBoxId(ballotBoxId)
				.setBallotBoxStartTime(ballotBoxStartTime)
				.setBallotBoxFinishTime(ballotBoxFinishTime)
				.setTestBallotBox(testBallotBox)
				.setNumberOfVotingCards(numberOfVotingCards)
				.setGracePeriod(gracePeriod)
				.setPrimesMappingTable(primesMappingTable)
				.setCiSelections(ciSelections)
				.setListOfWriteInOptions(listOfWriteInOptions)
				.build();

	}
}
