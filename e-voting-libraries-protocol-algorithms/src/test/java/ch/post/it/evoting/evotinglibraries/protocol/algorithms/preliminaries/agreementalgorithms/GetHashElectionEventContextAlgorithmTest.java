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
import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashableList.toHashableList;
import static ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory.createBase64;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils.getEncryptionGroup;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.InputStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.internal.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;

import tools.jackson.databind.json.JsonMapper;

@SuppressWarnings("java:S117")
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

	@Disabled("Waiting on testdata adaptation.")
	@ParameterizedTest
	@MethodSource("jsonFileArgumentProvider")
	@DisplayName("specific values returns expected output")
	void getHashContextWithSpecificValues(final ElectionEventContext electionEventContext, final String hString, final String d,
			final String description) {

		final HashContext hashContext = getHashElectionEventContextSpec(electionEventContext);
		assertEquals(hString, hashContext.hString, "The h value in the json file (from testdata) needs to be updated.");

		assertEquals(d, getHashElectionEventContextAlgorithm.getHashElectionEventContext(electionEventContext),
				String.format("assertion failed for: %s", description));
	}

	@Test
	@DisplayName("implementation aligned to spec gives same result")
	void getHashElectionEventContextSpecAlignment() {
		final String expected = getHashElectionEventContextAlgorithm.getHashElectionEventContext(electionEventContext);
		assertEquals(expected, getHashElectionEventContextSpec(electionEventContext).d);
	}

	@SuppressWarnings("java:S117")
	private HashContext getHashElectionEventContextSpec(final ElectionEventContext electionEventContext) {
		final ImmutableList<HashableList> h_vcs = electionEventContext.verificationCardSetContexts().stream()
				.map(v -> {
					final PrimesMappingTable p = v.getPrimesMappingTable();
					final ImmutableList<HashableList> v_p_tau_sigma = p.pTable().stream()
							.map(pTable -> HashableList.of(
									HashableString.from(pTable.actualVotingOption().value()),
									HashableBigInteger.from(pTable.encodedVotingOption().getValue()),
									HashableString.from(pTable.semanticInformation().value()),
									HashableString.from(pTable.correctnessInformation().value())))
							.collect(toImmutableList());
					final HashableList h_pTable_j = HashableList.of(HashableList.from(v_p_tau_sigma));

					final HashableList h_Lambda_j = HashableList.of(
							v.getElectoralModelContext().numberOfSelectionsVector().values().stream()
									.map(HashableBigInteger::from)
									.collect(toHashableList()),
							v.getElectoralModelContext().domainsOfInfluence().stream()
									.map(HashableString::from)
									.collect(toHashableList()),
							v.getElectoralModelContext().presentationGroupsVector().values().stream()
									.map(HashableBigInteger::from)
									.collect(toHashableList()),
							v.getElectoralModelContext().abstentionGroupsVector().values().stream()
									.map(ZqElement::getValue)
									.map(HashableBigInteger::from).collect(toHashableList())
					);

					// h_vcs_j
					return HashableList.of(
							HashableString.from(v.getVerificationCardSetId()),
							HashableString.from(v.getVerificationCardSetAlias()),
							HashableString.from(v.getVerificationCardSetDescription()),
							HashableString.from(v.getBallotBoxId()),
							HashableString.from(LocalDateTimeUtils.format(v.getBallotBoxStartTime())),
							HashableString.from(LocalDateTimeUtils.format(v.getBallotBoxFinishTime())),
							HashableString.from(String.valueOf(v.isTestBallotBox())),
							HashableBigInteger.from(v.getNumberOfEligibleVoters()),
							HashableBigInteger.from(v.getGracePeriod()),
							h_pTable_j,
							h_Lambda_j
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
				HashableString.from(LocalDateTimeUtils.format(electionEventContext.startTime())),
				HashableString.from(LocalDateTimeUtils.format(electionEventContext.finishTime())),
				HashableBigInteger.from(electionEventContext.maximumNumberOfVotingOptions()),
				HashableBigInteger.from(electionEventContext.maximumNumberOfSelections()),
				HashableBigInteger.from(electionEventContext.maximumNumberOfWriteInsPlusOne())
		);
		final String d = createBase64().base64Encode(createHash().recursiveHash(h));
		// Specification implementation ends here.

		final JsonMapper mapper = HashableDomainJsonMapper.getNewInstance();

		return new HashContext(mapper.writeValueAsString(h), d);
	}

	static Stream<Arguments> jsonFileArgumentProvider() {
		final InputStream inputStream = GetHashElectionEventContextAlgorithm.class.getResourceAsStream("/get-hash-election-event-context.json");
		final ImmutableList<TestParameters> parametersList = ImmutableList.of(
				DomainJsonMapper.getNewInstance().readValue(inputStream, TestParameters[].class));

		return parametersList.stream().parallel().map(testParameters -> {
			try (final MockedStatic<SecurityLevelConfig> mockedSecurityLevel = Mockito.mockStatic(SecurityLevelConfig.class)) {
				mockedSecurityLevel.when(SecurityLevelConfig::getSystemSecurityLevel).thenReturn(testParameters.getSecurityLevel());

				// Context.
				final JsonMapper mapper = DomainJsonMapper.getNewInstance();
				final JsonData context = testParameters.getContext();
				final GqGroup encryptionGroup = getEncryptionGroup(mapper._deserializationContext(),
						context.getJsonData("encryptionGroup").jsonNode());
				final ElectionEventContext electionEventContext = mapper.readerFor(ElectionEventContext.class)
						.withAttribute("group", encryptionGroup)
						.readValue(context.getJsonData("electionEventContext").jsonNode());

				// Output.
				final JsonData output = testParameters.getOutput();
				final String hString = output.getJsonData("h").toString();
				final String d = output.get("d", String.class);

				return Arguments.of(electionEventContext, hString, d, testParameters.getDescription());
			}
		});
	}

	private record HashContext(String hString, String d) {}
}
