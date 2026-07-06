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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.agreementalgorithms;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.InputStream;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.internal.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.AbstentionGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;
import ch.post.it.evoting.evotinglibraries.domain.election.NumberOfSelectionsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;

@DisplayName("GetHashContextAlgorithm calling")
class GetHashContextAlgorithmTest {

	private static final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator();

	private static GetHashContextAlgorithm getHashContextAlgorithm;

	private GqGroup encryptionGroup;
	private String electionEventId;
	private String verificationCardSetId;
	private PrimesMappingTable primesMappingTable;
	private ElectoralModelContext electoralModelContext;
	private ElGamalMultiRecipientPublicKey electionPublicKey;
	private ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;

	@BeforeAll
	static void setupAll() {
		getHashContextAlgorithm = new GetHashContextAlgorithm(BaseEncodingFactory.createBase64(), HashFactory.createHash(),
				new PrimesMappingTableAlgorithms());
	}

	@BeforeEach
	void setup() {
		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		electionEventId = uuidGenerator.generate();
		verificationCardSetId = uuidGenerator.generate();

		primesMappingTable = primesMappingTableGenerator.generate(1);
		encryptionGroup = primesMappingTable.getEncryptionGroup();

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		final SecureRandom secureRandom = new SecureRandom();
		final int electionPublicKeyLength = secureRandom.nextInt(MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1) + 1;
		electionPublicKey = elGamalGenerator.genRandomPublicKey(electionPublicKeyLength);

		final int choiceReturnCodesEncryptionPublicKeyLength =
				secureRandom.nextInt(electionPublicKeyLength, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS) + 1;
		choiceReturnCodesEncryptionPublicKey = elGamalGenerator.genRandomPublicKey(choiceReturnCodesEncryptionPublicKeyLength);

		electoralModelContext = ElectionEventContextPayloadGenerator.generateElectoralModelContext();
	}

	@Test
	@DisplayName("getHashContext with null arguments throws a NullPointerException")
	void getHashContextWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(null, electionEventId, verificationCardSetId, primesMappingTable, electoralModelContext,
						electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, null, verificationCardSetId, primesMappingTable, electoralModelContext,
						electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, null, primesMappingTable, electoralModelContext,
						electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, null, electoralModelContext,
						electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable, null,
						electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
						electoralModelContext, null, choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
						electoralModelContext, electionPublicKey, null));
	}

	@Test
	@DisplayName("getHashContext with non UUIDs throws a FailedValidationException")
	void getHashContextWithNonUuidsThrows() {
		assertThrows(FailedValidationException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, "nonUUID", verificationCardSetId, primesMappingTable,
						electoralModelContext, electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertThrows(FailedValidationException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, "nonUUID", primesMappingTable, electoralModelContext,
						electionPublicKey, choiceReturnCodesEncryptionPublicKey));
	}

	@Test
	@DisplayName("getHashContext with the primes mapping table group different from the encryption group throws an IllegalArgumentException")
	void getHashContextWithBadPrimeMappingTableGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final PrimesMappingTableGenerator differentGroupPrimesMappingTableGenerator = new PrimesMappingTableGenerator(differentGqGroup);
		final PrimesMappingTable differentGroupPrimesMappingTable = differentGroupPrimesMappingTableGenerator.generate(1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId,
						differentGroupPrimesMappingTable, electoralModelContext, electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertEquals("The pTable's group must be the same as the encryption group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("getHashContext with the election public key's group different from the encryption group throws an IllegalArgumentException")
	void getHashContextWithBadElectionPublicKeyGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(differentGqGroup);
		final ElGamalMultiRecipientPublicKey differentElectionPublicKey = elGamalGenerator.genRandomPublicKey(electionPublicKey.size());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
						electoralModelContext, differentElectionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertEquals("The election public key's group must be the same as the encryption group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("getHashContext with the choice return codes public key's group different from the encryption group throws an IllegalArgumentException")
	void getHashContextWithBadChoiceReturnCodesEncryptionPublicKeyGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(differentGqGroup);
		final ElGamalMultiRecipientPublicKey differentChoiceReturnCodesEncryptionPublicKey = elGamalGenerator.genRandomPublicKey(
				choiceReturnCodesEncryptionPublicKey.size());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
						electoralModelContext, electionPublicKey, differentChoiceReturnCodesEncryptionPublicKey));
		assertEquals("The choice return codes encryption public key's group must be the same as the encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("getHashContext with valid arguments returns a Base64 encoded string")
	void getHashContextWithValidArgumentsReturns() {
		final String result = assertDoesNotThrow(
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
						electoralModelContext, electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		final Base64 base64 = BaseEncodingFactory.createBase64();
		assertEquals(BASE64_ENCODED_HASH_OUTPUT_LENGTH, result.length());
		assertDoesNotThrow(() -> base64.base64Decode(result));
	}

	@ParameterizedTest
	@MethodSource("jsonFileArgumentProvider")
	@DisplayName("getHashContext with specific values returns expected output")
	void getHashContextWithSpecificValues(final GqGroup gqGroup, final String electionEventId, final String verificationCardSetId,
			final PrimesMappingTable primesMappingTable, final ElectoralModelContext electoralModelContext,
			final ElGamalMultiRecipientPublicKey electionPublicKey, final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey,
			final String hash, final String description) {
		assertEquals(hash,
				getHashContextAlgorithm.getHashContext(gqGroup, electionEventId, verificationCardSetId, primesMappingTable, electoralModelContext,
						electionPublicKey, choiceReturnCodesEncryptionPublicKey), String.format("assertion failed for: %s", description));
	}

	static Stream<Arguments> jsonFileArgumentProvider() {
		final InputStream inputStream = GetHashContextAlgorithmTest.class.getResourceAsStream("/get-hash-context.json");
		final ImmutableList<TestParameters> parametersList = ImmutableList.of(
				DomainJsonMapper.getNewInstance().readValue(inputStream, TestParameters[].class));

		return parametersList.stream().parallel().map(testParameters -> {
			try (final MockedStatic<SecurityLevelConfig> mockedSecurityLevel = Mockito.mockStatic(SecurityLevelConfig.class)) {
				mockedSecurityLevel.when(SecurityLevelConfig::getSystemSecurityLevel).thenReturn(testParameters.getSecurityLevel());

				// Context.
				final JsonData context = testParameters.getContext();
				final BigInteger p = context.get("p", BigInteger.class);
				final BigInteger q = context.get("q", BigInteger.class);
				final BigInteger g = context.get("g", BigInteger.class);
				final GqGroup gqGroup = new GqGroup(p, q, g);

				final String electionEventId = context.get("ee", String.class);
				final String verificationCardSetId = context.get("vcs", String.class);

				final JsonData pTableData = context.getJsonData("pTable");
				if (!pTableData.jsonNode().isArray()) {
					throw new IllegalStateException("pTable must be an array");
				}
				final ArrayNode nodes = (ArrayNode) pTableData.jsonNode();
				final ImmutableList<PrimesMappingTableEntry> primesMappingTableEntries = StreamSupport.stream(nodes.spliterator(), false)
						.map(JsonData::new)
						.map(nodeData -> {
									final ActualVotingOption v = new ActualVotingOption(nodeData.get("v", String.class));
									final PrimeGqElement pTilde = PrimeGqElement.PrimeGqElementFactory.fromValue(nodeData.get("pTilde", Integer.class),
											gqGroup);
									final SemanticInformation sigma = new SemanticInformation(nodeData.get("sigma", String.class));
									final CorrectnessInformation tau = new CorrectnessInformation(nodeData.get("tau", String.class));
									return new PrimesMappingTableEntry(v, pTilde, sigma, tau);
								}
						).collect(toImmutableList());

				final PrimesMappingTable pTable = PrimesMappingTable.from(primesMappingTableEntries);

				final JsonData electoralModelContextData = context.getJsonData("Lambda");
				final ImmutableList<Integer> psiElements = electoralModelContextData.getJsonData("psi").jsonNode().values().stream()
						.map(JsonNode::asInt)
						.collect(toImmutableList());
				final ImmutableList<String> domainsOfInfluence = Arrays.stream(electoralModelContextData.get("DoI", String[].class))
						.collect(toImmutableList());
				final ImmutableList<Integer> pgElements = electoralModelContextData.getJsonData("pg").jsonNode().values().stream()
						.map(JsonNode::asInt)
						.collect(toImmutableList());
				final ZqGroup zTwo = new ZqGroup(BigInteger.TWO);
				final GroupVector<ZqElement, ZqGroup> agElements = Arrays.stream(electoralModelContextData.get("ag", BigInteger[].class))
						.map(agElement -> ZqElement.create(agElement, zTwo))
						.collect(toGroupVector());
				final ElectoralModelContext electoralModelContext = new ElectoralModelContext(new NumberOfSelectionsVector(psiElements),
						domainsOfInfluence, new PresentationGroupsVector(pgElements), new AbstentionGroupsVector(agElements));

				final BigInteger[] electionPublicKeyElements = context.get("ELpk", BigInteger[].class);
				final GroupVector<GqElement, GqGroup> electionPublicKeyVector = Arrays.stream(electionPublicKeyElements)
						.map(bi -> GqElement.GqElementFactory.fromValue(bi, gqGroup))
						.collect(toGroupVector());
				final ElGamalMultiRecipientPublicKey electionPublicKey = new ElGamalMultiRecipientPublicKey(electionPublicKeyVector);

				final BigInteger[] ccrEncryptionPublicKeyElements = context.get("pkCCR", BigInteger[].class);
				final GroupVector<GqElement, GqGroup> ccrEncryptionPublicKeyVector = Arrays.stream(ccrEncryptionPublicKeyElements)
						.map(bi -> GqElement.GqElementFactory.fromValue(bi, gqGroup))
						.collect(toGroupVector());
				final ElGamalMultiRecipientPublicKey ccrEncryptionPublicKey = new ElGamalMultiRecipientPublicKey(ccrEncryptionPublicKeyVector);

				// Output.
				final JsonData output = testParameters.getOutput();
				final String hash = output.jsonNode().asString();

				return Arguments.of(gqGroup, electionEventId, verificationCardSetId, pTable, electoralModelContext, electionPublicKey,
						ccrEncryptionPublicKey, hash, testParameters.getDescription());
			}
		});
	}
}
