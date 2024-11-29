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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixonline;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;

/**
 * Tests of GetMixnetInitialCiphertextsAlgorithm.
 */
@DisplayName("A GetMixnetInitialCiphertextsAlgorithm calling")
class GetMixnetInitialCiphertextsAlgorithmTest extends TestGroupSetup {

	private static final Random RANDOM_SERVICE = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private static GetMixnetInitialCiphertextsAlgorithm getMixnetInitialCiphertextsAlgorithm;
	private static ElGamal elGamal;

	private ImmutableMap<String, ElGamalMultiRecipientCiphertext> listOfConfirmedVotes;

	private int numberOfWriteInsPlusOne;
	private ElGamalMultiRecipientPublicKey electionPublicKey;
	private EncryptedVerifiableVote encryptedVerifiableVote1;
	private EncryptedVerifiableVote encryptedVerifiableVote2;
	private EncryptedVerifiableVote encryptedVerifiableVote3;
	private GetMixnetInitialCiphertextsContext getMixnetInitialCiphertextsContext;
	private GetMixnetInitialCiphertextsInput getMixnetInitialCiphertextsInput;

	@BeforeAll
	static void setupAll() {
		elGamal = ElGamalFactory.createElGamal();
		getMixnetInitialCiphertextsAlgorithm = new GetMixnetInitialCiphertextsAlgorithm(HashFactory.createHash(), BaseEncodingFactory.createBase64(),
				elGamal);
	}

	@BeforeEach
	void setup() {
		final String electionEventId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);
		numberOfWriteInsPlusOne = 2;
		final String verificationCardSetId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);

		// To be able to verify order.
		final String verificationCardId1 = "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB";
		final ContextIds contextIds1 = new ContextIds(electionEventId, verificationCardSetId, verificationCardId1);
		final String verificationCardId2 = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
		final ContextIds contextIds2 = new ContextIds(electionEventId, verificationCardSetId, verificationCardId2);
		final String verificationCardId3 = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAB";
		final ContextIds contextIds3 = new ContextIds(electionEventId, verificationCardSetId, verificationCardId3);

		encryptedVerifiableVote1 = genEncryptedVerifiableVote(elGamalGenerator, contextIds1);
		encryptedVerifiableVote2 = genEncryptedVerifiableVote(elGamalGenerator, contextIds2);
		encryptedVerifiableVote3 = genEncryptedVerifiableVote(elGamalGenerator, contextIds3);

		listOfConfirmedVotes = ImmutableMap.of(
				encryptedVerifiableVote1.contextIds().verificationCardId(), encryptedVerifiableVote1.encryptedVote(),
				encryptedVerifiableVote2.contextIds().verificationCardId(), encryptedVerifiableVote2.encryptedVote(),
				encryptedVerifiableVote3.contextIds().verificationCardId(), encryptedVerifiableVote3.encryptedVote()
		);

		electionPublicKey = elGamalGenerator.genRandomPublicKey(numberOfWriteInsPlusOne);

		getMixnetInitialCiphertextsContext = new GetMixnetInitialCiphertextsContext(gqGroup, 40, numberOfWriteInsPlusOne, electionPublicKey);
		getMixnetInitialCiphertextsInput = new GetMixnetInitialCiphertextsInput(listOfConfirmedVotes);
	}

	@Test
	@DisplayName("getMixnetInitialCiphertexts with null arguments throws a NullPointerException")
	void nullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(getMixnetInitialCiphertextsContext, null));
		assertThrows(NullPointerException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(null, getMixnetInitialCiphertextsInput));
	}

	@Test
	@DisplayName("getMixnetInitialCiphertexts with different encryption group for context and input throws IllegalArgumentException")
	void differentEncryptionGroupThrows() {
		final GetMixnetInitialCiphertextsContext contextDifferentGroup = spy(getMixnetInitialCiphertextsContext);
		doReturn(otherGqGroup).when(contextDifferentGroup).encryptionGroup();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(contextDifferentGroup, getMixnetInitialCiphertextsInput));
		assertEquals("The context and input must have the same encryption group.", exception.getMessage());
	}

	@Test
	@DisplayName("size of ciphertexts different than number of write-ins + 1 throws IllegalArgumentException.")
	void differentSizeOfCiphertextsThrows() {
		final ElGamalMultiRecipientCiphertext differentSizeEncryptedVote = elGamalGenerator.genRandomCiphertext(listOfConfirmedVotes.size() + 1);
		final ImmutableMap<String, ElGamalMultiRecipientCiphertext> differentSizeVotes = ImmutableMap.of(
				RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet),
				differentSizeEncryptedVote);
		final GetMixnetInitialCiphertextsInput differentSizeVotesInput = new GetMixnetInitialCiphertextsInput(differentSizeVotes);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(getMixnetInitialCiphertextsContext, differentSizeVotesInput));
		assertEquals("The ciphertexts must be of size number of write-ins + 1.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("getMixnetInitialCiphertexts with one vote adds trivial votes")
	void oneVoteAddsTrivialVotes() {
		final ImmutableMap<String, ElGamalMultiRecipientCiphertext> oneVote = ImmutableMap.of(
				encryptedVerifiableVote1.contextIds().verificationCardId(),
				encryptedVerifiableVote1.encryptedVote());
		final GetMixnetInitialCiphertextsInput oneVoteInput = new GetMixnetInitialCiphertextsInput(oneVote);
		final GetMixnetInitialCiphertextsOutput getMixnetInitialCiphertextsOutput = assertDoesNotThrow(
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(getMixnetInitialCiphertextsContext, oneVoteInput));
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = getMixnetInitialCiphertextsOutput.mixnetInitialCiphertexts();

		assertEquals(3, initialCiphertexts.size());

		final GqGroup group = electionPublicKey.getGroup();
		final ElGamalMultiRecipientMessage oneMessage = elGamal.ones(group, numberOfWriteInsPlusOne);
		final ZqElement oneExponent = ZqElement.create(1, ZqGroup.sameOrderAs(group));
		final ElGamalMultiRecipientCiphertext E_trivial = elGamal.getCiphertext(oneMessage, oneExponent, electionPublicKey);
		assertEquals(E_trivial, initialCiphertexts.get(1));
		assertEquals(E_trivial, initialCiphertexts.get(2));
	}

	@Test
	@DisplayName("getMixnetInitialCiphertexts with no vote adds trivial votes")
	void noVoteAddsTrivialVotes() {
		final GetMixnetInitialCiphertextsInput noVoteInput = new GetMixnetInitialCiphertextsInput(ImmutableMap.emptyMap());
		final GetMixnetInitialCiphertextsOutput getMixnetInitialCiphertextsOutput = assertDoesNotThrow(
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(getMixnetInitialCiphertextsContext, noVoteInput));
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = getMixnetInitialCiphertextsOutput.mixnetInitialCiphertexts();

		assertEquals(2, initialCiphertexts.size());

		final GqGroup group = electionPublicKey.getGroup();
		final ElGamalMultiRecipientMessage oneMessage = elGamal.ones(group, numberOfWriteInsPlusOne);
		final ZqElement oneExponent = ZqElement.create(1, ZqGroup.sameOrderAs(group));
		final ElGamalMultiRecipientCiphertext E_trivial = elGamal.getCiphertext(oneMessage, oneExponent, electionPublicKey);
		assertEquals(E_trivial, initialCiphertexts.get(0));
		assertEquals(E_trivial, initialCiphertexts.get(1));
	}

	@Test
	@DisplayName("two votes gets valid ciphertexts")
	void twoVotesGetsValidOutput() {
		final GetMixnetInitialCiphertextsOutput getMixnetInitialCiphertextsOutput = assertDoesNotThrow(
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(getMixnetInitialCiphertextsContext,
						getMixnetInitialCiphertextsInput));
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = getMixnetInitialCiphertextsOutput.mixnetInitialCiphertexts();

		assertEquals(3, initialCiphertexts.size());

		// Ensure ordering has been done.
		assertEquals(initialCiphertexts.get(0), encryptedVerifiableVote2.encryptedVote());
		assertEquals(initialCiphertexts.get(1), encryptedVerifiableVote3.encryptedVote());
		assertEquals(initialCiphertexts.get(2), encryptedVerifiableVote1.encryptedVote());
	}

	@Test
	@DisplayName("order correctly orders confirmed votes")
	void correctlyOrdersVotes() {
		final ImmutableMap<String, ElGamalMultiRecipientCiphertext> votes = ImmutableMap.of(
				"BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB", elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne),
				"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne),
				"11111111111111111111111111111111", elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne),
				"CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC", elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne)
		);

		final Map<String, ElGamalMultiRecipientCiphertext> orderedVotes = getMixnetInitialCiphertextsAlgorithm.order(votes);

		final ImmutableList<String> verificationCardIds = orderedVotes.keySet().stream().collect(toImmutableList());
		assertEquals("11111111111111111111111111111111", verificationCardIds.get(0));
		assertEquals("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", verificationCardIds.get(1));
		assertEquals("BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB", verificationCardIds.get(2));
		assertEquals("CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC", verificationCardIds.get(3));
	}

	@ParameterizedTest(name = "{3}")
	@DisplayName("getMixnetInitialCiphertexts with real values gives expected result")
	@MethodSource("jsonFileArgumentProvider")
	void realValuesDoesNotThrow(final GetMixnetInitialCiphertextsContext context, final GetMixnetInitialCiphertextsInput input,
			final GetMixnetInitialCiphertextsOutput expected, final String description) {

		final GetMixnetInitialCiphertextsOutput output = getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(context, input);
		assertEquals(expected, output, String.format("assertion failed for: %s", description));
	}

	static Stream<Arguments> jsonFileArgumentProvider() throws IOException {
		final URL url = GetMixnetInitialCiphertextsAlgorithm.class.getResource(
				"/getMixnetInitialCiphertexts/get-mixnet-initial-ciphertexts.json");

		final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();
		final ImmutableList<TestParameters> parametersList = ImmutableList.of(
				objectMapper.readValue(url, TestParameters[].class));

		return parametersList.stream().parallel().map(testParameters -> {
			try {
				// Context.
				final JsonData context = testParameters.getContext();
				final GqGroup encryptionGroup = objectMapper.readValue(context.getJsonData("encryptionGroup").jsonNode().toString(), GqGroup.class);
				final int numberOfEligibleVoters = context.get("numberOfEligibleVoters", Integer.class);
				final int numberOfWriteInsPlusOne = context.get("numberOfWriteInsPlusOne", Integer.class);
				final ElGamalMultiRecipientPublicKey electionPublicKey = objectMapper.reader()
						.withAttribute("group", encryptionGroup)
						.readValue(context.getJsonData("electionPublicKey").jsonNode().toString(), ElGamalMultiRecipientPublicKey.class);

				final GetMixnetInitialCiphertextsContext getMixnetInitialCiphertextsContext = new GetMixnetInitialCiphertextsContext(encryptionGroup,
						numberOfEligibleVoters, numberOfWriteInsPlusOne, electionPublicKey);

				// Input.
				final JsonData input = testParameters.getInput();

				final ImmutableMap<String, ElGamalMultiRecipientCiphertext> encryptedConfirmedVotes = objectMapper.reader()
						.withAttribute("group", encryptionGroup)
						.readValue(input.getJsonData("encryptedConfirmedVotes").jsonNode().traverse(), new TypeReference<>() {
						});

				final GetMixnetInitialCiphertextsInput getMixnetInitialCiphertextsInput = new GetMixnetInitialCiphertextsInput(
						encryptedConfirmedVotes);

				// Output.
				final JsonData output = testParameters.getOutput();
				final String encryptedConfirmedVotesHash = output.get("encryptedConfirmedVotesHash", String.class);
				final List<ElGamalMultiRecipientCiphertext> elements = objectMapper.reader()
						.withAttribute("group", encryptionGroup)
						.readValue(output.getJsonData("mixnetInitialCiphertexts").jsonNode().traverse(), new TypeReference<>() {
						});
				final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> mixnetInitialCiphertexts = GroupVector.from(elements);

				final GetMixnetInitialCiphertextsOutput getMixnetInitialCiphertextsOutput = new GetMixnetInitialCiphertextsOutput(
						encryptedConfirmedVotesHash, mixnetInitialCiphertexts);

				return Arguments.of(getMixnetInitialCiphertextsContext, getMixnetInitialCiphertextsInput, getMixnetInitialCiphertextsOutput,
						testParameters.getDescription());
			} catch (final Exception e) {
				throw new RuntimeException("Failed to read json test file.", e);
			}
		});
	}

	private EncryptedVerifiableVote genEncryptedVerifiableVote(final ElGamalGenerator elGamalGenerator, final ContextIds contextIds) {
		final ElGamalMultiRecipientCiphertext encryptedVote = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);
		final GqGroup encryptionGroup = encryptedVote.getGroup();
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(encryptionGroup);
		final BigInteger exponentValue = RandomFactory.createRandom().genRandomInteger(encryptionGroup.getQ());
		final ZqElement exponent = ZqElement.create(exponentValue, zqGroup);
		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = encryptedVote.getCiphertextExponentiation(exponent);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);
		final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final PlaintextEqualityProof plaintextEqualityProof = new PlaintextEqualityProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(2));
		final ElGamalMultiRecipientCiphertext encryptedPartialChoieReturnCodes = elGamalGenerator.genRandomCiphertext(1);
		return new EncryptedVerifiableVote(contextIds, encryptedVote, encryptedPartialChoieReturnCodes, exponentiatedEncryptedVote,
				exponentiationProof, plaintextEqualityProof);
	}

}
