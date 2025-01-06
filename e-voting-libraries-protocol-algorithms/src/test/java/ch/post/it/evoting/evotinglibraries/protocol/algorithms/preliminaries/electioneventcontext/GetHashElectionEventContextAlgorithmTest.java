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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electioneventcontext;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashableList.toHashableList;
import static ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory.createBase64;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ISO8601_LOCAL_DATETIME_WITHOUT_TIMEZONE_FORMAT;
import static ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils.getEncryptionGroup;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.net.URL;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.internal.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;

@DisplayName("GetHashElectionEventContextAlgorithm with")
class GetHashElectionEventContextAlgorithmTest {

	private static GetHashElectionEventContextAlgorithm getHashElectionEventContextAlgorithm;

	private ElectionEventContext electionEventContext;

	@BeforeAll
	static void setupAll() {
		getHashElectionEventContextAlgorithm = new GetHashElectionEventContextAlgorithm(createBase64(), createHash());
	}

	@BeforeEach
	void setup() {
		final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();
		electionEventContext = electionEventContextPayloadGenerator.generate().getElectionEventContext();
	}

	@Test
	@DisplayName("null argument throws a NullPointerException")
	void getHashContextWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> getHashElectionEventContextAlgorithm.getHashElectionEventContext(null));
	}

	@Test
	@DisplayName("valid arguments returns a Base64 encoded string")
	void getHashContextWithValidArgumentsReturns() {
		final String result = assertDoesNotThrow(
				() -> getHashElectionEventContextAlgorithm.getHashElectionEventContext(electionEventContext));
		final Base64 base64 = createBase64();
		assertEquals(BASE64_ENCODED_HASH_OUTPUT_LENGTH, result.length());
		assertDoesNotThrow(() -> base64.base64Decode(result));
	}

	@ParameterizedTest
	@MethodSource("jsonFileArgumentProvider")
	@DisplayName("specific values returns expected output")
	void getHashContextWithSpecificValues(final ElectionEventContext electionEventContext, final String hash, final String description) {
		assertEquals(hash, getHashElectionEventContextAlgorithm.getHashElectionEventContext(electionEventContext),
				String.format("assertion failed for: %s", description));
	}

	@Test
	@DisplayName("implementation aligned to spec gives same result")
	void getHashElectionEventContextSpecAlignment() {
		final String expected = getHashElectionEventContextAlgorithm.getHashElectionEventContext(electionEventContext);
		assertEquals(expected, getHashElectionEventContextSpec(electionEventContext));
	}

	private String getHashElectionEventContextSpec(final ElectionEventContext electionEventContext) {
		final ImmutableList<HashableList> h_vcs = electionEventContext.verificationCardSetContexts().stream()
				.map(v -> {
					final PrimesMappingTable p = v.getPrimesMappingTable();
					final ImmutableList<HashableList> v_p_tau_sigma = p.pTable().stream()
							.map(pTable -> HashableList.of(
									HashableString.from(pTable.actualVotingOption()),
									HashableBigInteger.from(pTable.encodedVotingOption().getValue()),
									HashableString.from(pTable.semanticInformation()),
									HashableString.from(pTable.correctnessInformation())))
							.collect(toImmutableList());
					final HashableList h_pTable_j = HashableList.of(HashableList.from(v_p_tau_sigma));

					// h_vcs_j
					return HashableList.of(
							HashableString.from(v.getVerificationCardSetId()),
							HashableString.from(v.getVerificationCardSetAlias()),
							HashableString.from(v.getVerificationCardSetDescription()),
							HashableString.from(v.getBallotBoxId()),
							HashableString.from(v.getBallotBoxStartTime().format(ISO8601_LOCAL_DATETIME_WITHOUT_TIMEZONE_FORMAT)),
							HashableString.from(v.getBallotBoxFinishTime().format(ISO8601_LOCAL_DATETIME_WITHOUT_TIMEZONE_FORMAT)),
							HashableString.from(String.valueOf(v.isTestBallotBox())),
							HashableBigInteger.from(v.getNumberOfEligibleVoters()),
							HashableBigInteger.from(v.getGracePeriod()),
							h_pTable_j,
							v.getDomainsOfInfluence().stream().map(HashableString::from).collect(toHashableList())
					);
				}).collect(toImmutableList());

		final GqGroup encryptionGroup = electionEventContext.encryptionGroup();
		final HashableList p_q_g = HashableList.of(
				HashableBigInteger.from(encryptionGroup.getP()),
				HashableBigInteger.from(encryptionGroup.getQ()),
				HashableBigInteger.from(encryptionGroup.getGenerator().getValue()));
		final HashableList h = HashableList.of(
				p_q_g,
				HashableString.from(electionEventContext.electionEventId()),
				HashableString.from(electionEventContext.electionEventAlias()),
				HashableString.from(electionEventContext.electionEventDescription()),
				HashableList.from(h_vcs),
				HashableString.from(electionEventContext.startTime().format(ISO8601_LOCAL_DATETIME_WITHOUT_TIMEZONE_FORMAT)),
				HashableString.from(electionEventContext.finishTime().format(ISO8601_LOCAL_DATETIME_WITHOUT_TIMEZONE_FORMAT)),
				HashableBigInteger.from(electionEventContext.maximumNumberOfVotingOptions()),
				HashableBigInteger.from(electionEventContext.maximumNumberOfSelections()),
				HashableBigInteger.from(electionEventContext.maximumNumberOfWriteInsPlusOne())
		);

		return createBase64().base64Encode(createHash().recursiveHash(h));
	}

	static Stream<Arguments> jsonFileArgumentProvider() throws IOException {
		final URL url = GetHashElectionEventContextAlgorithm.class.getResource(
				"/getHashElectionEventContext/get-hash-election-event-context.json");
		final ImmutableList<TestParameters> parametersList = ImmutableList.of(
				DomainObjectMapper.getNewInstance().readValue(url, TestParameters[].class));

		return parametersList.stream().parallel().map(testParameters -> {
			try (final MockedStatic<SecurityLevelConfig> mockedSecurityLevel = Mockito.mockStatic(SecurityLevelConfig.class)) {
				mockedSecurityLevel.when(SecurityLevelConfig::getSystemSecurityLevel).thenReturn(testParameters.getSecurityLevel());

				// Context.
				final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
				final JsonData context = testParameters.getContext();
				final GqGroup encryptionGroup = getEncryptionGroup(mapper, context.getJsonData("encryptionGroup").jsonNode());
				final ElectionEventContext electionEventContext = mapper.reader()
						.withAttribute("group", encryptionGroup)
						.readValue(context.getJsonData("electionEventContext").jsonNode(), ElectionEventContext.class);

				// Output.
				final JsonData output = testParameters.getOutput();
				final String hash = output.get("d", String.class);

				return Arguments.of(electionEventContext, hash, testParameters.getDescription());
			} catch (final IOException e) {
				throw new RuntimeException(e);
			}
		});
	}
}
