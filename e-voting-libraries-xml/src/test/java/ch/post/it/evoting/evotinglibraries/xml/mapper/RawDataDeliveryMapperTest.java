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
package ch.post.it.evoting.evotinglibraries.xml.mapper;

import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.authorization;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.authorizationObject;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.ballot;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.configuration;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.election;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.electionGroup;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.partyList;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.presentationGroup;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.presentationGroups;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.standardQuestion;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.tieBreakAnswer;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.tieBreakQuestion;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.variantBallot;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.vote;
import static com.google.common.base.Preconditions.checkArgument;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.opentest4j.AssertionFailedError;

import ch.ech.xmlns.ech_0222._3.Delivery;
import ch.ech.xmlns.ech_0222._3.ElectionRawDataType;
import ch.ech.xmlns.ech_0222._3.RawDataType;
import ch.ech.xmlns.ech_0222._3.VoteRawDataType;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.TallyComponentVotesPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.xml.XmlFileRepository;
import ch.post.it.evoting.evotinglibraries.xml.XmlUtils;
import ch.post.it.evoting.evotinglibraries.xml.XsdConstants;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationObjectType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.WriteInPositionType;

@DisplayName("RawDataDeliveryMapper")
class RawDataDeliveryMapperTest {

	private static final String DOI_CH = "CH";
	private static final String DOI_CT = "CT";
	private static final String COUNTING_CIRCLE_2 = "CC10002";
	private static final String COUNTING_CIRCLE_3 = "CC10003";
	private static final String TESTDATA_EVENT = "/testdata/election-events/Post_E2E_DEV";
	private static final String TALLY_RESOURCE = TESTDATA_EVENT + "/D3/secure-data-manager-tally/tally";
	private static final String ANONYMIZED_CONFIGURATION_RESOURCE =
			TESTDATA_EVENT + "/D1/data-integration-service/configuration-anonymized.xml";
	private static final String ELECTION_EVENT_CONTEXT_RESOURCE =
			TESTDATA_EVENT + "/D2/secure-data-manager-setup/context/electionEventContextPayload.json";
	private static final String EXPECTED_ECH_0222_RESOURCE = TALLY_RESOURCE + "/eCH-0222_v3-1_NE_20231124_TT05.xml";
	private static final String VERIFICATION_CARD_SET_ALIAS_PREFIX = "vcs_";
	private static final boolean WRITE_INS_ALLOWED = true;

	private static final TallyComponentVotesPayloadGenerator TALLY_COMPONENT_VOTES_PAYLOAD_GENERATOR =
			new TallyComponentVotesPayloadGenerator();

	private static AuthorizationType authorizationA;
	private static AuthorizationType authorizationB;
	private static Configuration configuration;

	@BeforeAll
	static void setupAll() {
		final List<VoteType> votes = List.of(
				vote("V-CH", DOI_CH,
						ballot("V-CH-B1", "V-CH-B1-Q1", "V-CH-B1-Q1-YES", "V-CH-B1-Q1-NO", "V-CH-B1-Q1-EMPTY"),
						ballot("V-CH-B2", "V-CH-B2-Q1", "V-CH-B2-Q1-YES", "V-CH-B2-Q1-NO", "V-CH-B2-Q1-EMPTY"))
						.withVotePosition(1),
				vote("V-CT", DOI_CT, variantBallot("V-CT-B1",
						List.of(standardQuestion("V-CT-B1-Q1", 0, "V-CT-B1-Q1-YES", "V-CT-B1-Q1-NO", "V-CT-B1-Q1-EMPTY"),
								standardQuestion("V-CT-B1-Q2", 1, "V-CT-B1-Q2-YES", "V-CT-B1-Q2-NO", "V-CT-B1-Q2-EMPTY")),
						List.of(tieBreakQuestion("V-CT-B1-Q3", 2,
								tieBreakAnswer("V-CT-B1-Q3-Initiative", 0, "V-CT-B1-Q1"),
								tieBreakAnswer("V-CT-B1-Q3-CounterProposal", 1, "V-CT-B1-Q2"),
								tieBreakAnswer("V-CT-B1-Q3-EMPTY", 2, null)))))
						.withVotePosition(4)
		);
		final List<ElectionGroupType> electionGroups = List.of(
				electionGroup("EG-CH", DOI_CH,
						election("EG-CH-E1", 0, 3, !WRITE_INS_ALLOWED, "EG-CH-E1-C1", "EG-CH-E1-C2", "EG-CH-E1-C3", "EG-CH-E1-C4"))
						.withElectionGroupPosition(2),
				electionGroup("EG-CH2", DOI_CH, election("EG-CH2-E1", 0, 2, WRITE_INS_ALLOWED,
						partyList("EG-CH2-E1-L1", "EG-CH2-E1-C11", "EG-CH2-E1-C12"),
						partyList("EG-CH2-E1-L2", "EG-CH2-E1-C21", "EG-CH2-E1-C22")))
						.withElectionGroupPosition(3),
				electionGroup("EG-CT", DOI_CT, election("EG-CT-E1", 1, 2, !WRITE_INS_ALLOWED,
						partyList("EG-CT-E1-L1", "EG-CT-E1-C11", "EG-CT-E1-C12"),
						partyList("EG-CT-E1-L2", "EG-CT-E1-C21", "EG-CT-E1-C22")))
						.withElectionGroupPosition(5),
				electionGroup("EG-CT2", DOI_CT, election("EG-CT2-E1", 1, 2, WRITE_INS_ALLOWED,
						partyList("EG-CT2-E1-L1", "EG-CT2-E1-C11", "EG-CT2-E1-C12"),
						partyList("EG-CT2-E1-L2", "EG-CT2-E1-C21", "EG-CT2-E1-C22")))
						.withElectionGroupPosition(5),
				electionGroup("EG-W", DOI_CT,
						election("EG-W-E1", 1, 2, WRITE_INS_ALLOWED, "EG-W-E1-C1", "EG-W-E1-C2"),
						election("EG-W-E2", 1, 2, WRITE_INS_ALLOWED, "EG-W-E2-C1", "EG-W-E2-C2"))
						.withElectionGroupPosition(6)
		);
		final PresentationGroupsType presentationGroups = new PresentationGroupsType();
		authorizationA = authorization("AUTH-A",
				authorizationObject(DOI_CH, COUNTING_CIRCLE_3),
				authorizationObject(DOI_CT, COUNTING_CIRCLE_2));
		authorizationB = authorization("AUTH-B",
				authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
		configuration = configuration(votes, electionGroups, presentationGroups, authorizationA, authorizationB);
	}

	@Nested
	@DisplayName("createECH0222 with")
	class CreateECH0222Test {

		private TallyComponentVotesPayload payloadA;
		private TallyComponentVotesPayload payloadB;

		@BeforeEach
		void setUp() {
			payloadA = createTallyComponentVotesPayload("BB000000000000000000000000000001", 3,
					"V-CH-B1-Q1|V-CH-B1-Q1-YES",                                         // V-CH-B1-Q1
					"EG-CH-E1|EG-CH-E1-EMPTY-LIST", "EG-CH-E1|EG-CH-E1-C1|0",                           // EG-CH-E1
					"EG-CH2-E1|EG-CH2-E1-L2", "EG-CH2-E1|EG-CH2-E1-EP-1", "EG-CH2-E1|EG-CH2-E1-EP-2",   // EG-CH2-E1
					"V-CT-B1-Q1|V-CT-B1-Q1-YES",                                                        // V-CT-B1-Q1
					"V-CT-B1-Q2|V-CT-B1-Q2-YES",                                                        // V-CT-B1-Q2
					"V-CT-B1-Q3|V-CT-B1-Q3-Initiative",                                                 // V-CT-B1-Q3
					"EG-CT-E1|EG-CT-E1-L1", "EG-CT-E1|EG-CT-E1-C11", "EG-CT-E1|EG-CT-E1-C12",           // EG-CT-E1
					"EG-W-E1|EG-W-E1-C1", "EG-W-E1|EG-W-E1-C2",                                         // EG-W-E1
					"EG-W-E2|EG-W-E2-C1", "EG-W-E2|EG-W-E2-C2");                                        // EG-W-E2

			payloadB = createTallyComponentVotesPayload("BB000000000000000000000000000002", 4,
					"V-CT-B1-Q1|V-CT-B1-Q1-NO",                                         // V-CT-B1-Q1
					"V-CT-B1-Q2|V-CT-B1-Q2-NO",                                                        // V-CT-B1-Q2
					"V-CT-B1-Q3|V-CT-B1-Q3-EMPTY",                                                     // V-CT-B1-Q3
					"EG-CT-E1|EG-CT-E1-L2", "EG-CT-E1|EG-CT-E1-C21", "EG-CT-E1|EG-CT-E1-C22",          // EG-CT-E1
					"EG-W-E1|EG-W-E1-C1", "EG-W-E1|EG-W-E1-C2",                                        // EG-W-E1
					"EG-W-E2|EG-W-E2-C1", "EG-W-E2|EG-W-E2-C2");                                       // EG-W-E2

		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class,
					() -> RawDataDeliveryMapper.createECH0222(null, ImmutableMap.of()));
			assertThrowsExactly(NullPointerException.class,
					() -> RawDataDeliveryMapper.createECH0222(configuration, null));
		}

		@Test
		@DisplayName("an actual voting option that is never mapped is rejected")
		void unmappedActualVotingOptionIsRejected() {
			final AuthorizationType authorization = authorization("AUTH-INCOMPLETE", authorizationObject(DOI_CH, COUNTING_CIRCLE_3));
			final Configuration incompleteConfiguration = configuration(
					List.of(vote("VOTE-CH", DOI_CH, ballot("BALLOT-CH", "Q-CH", "Q-CH-A-YES"))),
					List.of(),
					authorization);
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"Q-CH|Q-CH-A-YES", "PHANTOM|UNUSED");
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> RawDataDeliveryMapper.createECH0222(incompleteConfiguration, payloads));

			assertEquals("Some actual voting options were not completely processed. "
					+ "[actual voting options: [ActualVotingOption[value=PHANTOM|UNUSED]]]", exception.getMessage());
		}

		@Test
		@DisplayName("an actual voting option that is mapped but was not counted is rejected")
		void uncountedMappedActualVotingOptionIsRejected() {
			// The question identifier deliberately collides with the generated presentation group identifier ("PRESENTATION-" + vote id), so the
			// selected option is treated as an abstention and excluded from the completeness count, yet still maps to a question.
			final AuthorizationType authorization = authorization("AUTH-UNCOUNTED", authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final PresentationGroupsType collidingPresentationGroups = presentationGroups(
					presentationGroup("PRESENTATION-VOTE-X", 1, true, List.of(), List.of()));
			final Configuration collidingConfiguration = configuration(
					List.of(vote("VOTE-X", DOI_CT, ballot("BALLOT-X", "PRESENTATION-VOTE-X", "A-YES"))),
					List.of(),
					collidingPresentationGroups,
					authorization);
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"PRESENTATION-VOTE-X|A-YES");
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> RawDataDeliveryMapper.createECH0222(collidingConfiguration, payloads));

			assertEquals("Unknown actual voting option for answer. "
					+ "[actual voting option: ActualVotingOption[value=PRESENTATION-VOTE-X|A-YES]]", exception.getMessage());
		}

		@Test
		@DisplayName("an actual voting option mapped more often than counted is rejected")
		void overMappedActualVotingOptionIsRejected() {
			// The election identifier deliberately collides with the ballot question identifier, so the single selected option is decremented
			// twice: once by the vote mapping and once by the election mapping.
			final AuthorizationType authorization = authorization("AUTH-OVER", authorizationObject(DOI_CH, COUNTING_CIRCLE_3));
			final Configuration collidingConfiguration = configuration(
					List.of(vote("VOTE-S", DOI_CH, ballot("BALLOT-S", "SHARED", "A-YES", "A-NO"))),
					List.of(electionGroup("EG-S", DOI_CH, election("SHARED", 0, "A-YES"))),
					authorization);
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("00000000000000000000000000000001", 1, "SHARED|A-YES");
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final IllegalStateException exception = assertThrowsExactly(IllegalStateException.class,
					() -> RawDataDeliveryMapper.createECH0222(collidingConfiguration, payloads));

			assertEquals("No more remaining actual voting options for candidate. "
					+ "[actual voting option: ActualVotingOption[value=SHARED|A-YES]]", exception.getMessage());
		}

		@Test
		@DisplayName("split-counting circle authorizations emit only their own vote and election ballots")
		void payloadBallotsRespectAuthorizationMappings() {
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(authorizationA, payloadA, authorizationB, payloadB);
			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration,
					payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData cc10002 = countingCircle(countingCircles, COUNTING_CIRCLE_2);
			final RawDataType.CountingCircleRawData cc10003 = countingCircle(countingCircles, COUNTING_CIRCLE_3);
			assertEquals(List.of("V-CT"), cc10002.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertEquals(List.of("V-CH", "V-CT"), cc10003.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertVoteBallots(cc10002, "V-CT", "V-CT-B1", List.of(
					List.of("V-CT-B1-Q1-YES", "V-CT-B1-Q2-YES", "V-CT-B1-Q3-Initiative"),
					List.of("V-CT-B1-Q1-YES", "V-CT-B1-Q2-YES", "V-CT-B1-Q3-Initiative"),
					List.of("V-CT-B1-Q1-YES", "V-CT-B1-Q2-YES", "V-CT-B1-Q3-Initiative")));
			assertVoteBallots(cc10003, "V-CH", "V-CH-B1", List.of(
					List.of("V-CH-B1-Q1-YES"),
					List.of("V-CH-B1-Q1-YES"),
					List.of("V-CH-B1-Q1-YES")));
			assertVoteBallots(cc10003, "V-CT", "V-CT-B1", List.of(
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY")));

			assertEquals(List.of("EG-CT", "EG-W"), cc10002.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			assertEquals(List.of("EG-CH", "EG-CH2", "EG-CT", "EG-W"), cc10003.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			assertElectionBallots(cc10002, "EG-CT", "EG-CT-E1", List.of(
					List.of("EG-CT-E1-C11", "EG-CT-E1-C12"),
					List.of("EG-CT-E1-C11", "EG-CT-E1-C12"),
					List.of("EG-CT-E1-C11", "EG-CT-E1-C12")));
			assertElectionBallots(cc10002, "EG-W", "EG-W-E1", List.of(
					List.of("EG-W-E1-C1", "EG-W-E1-C2"),
					List.of("EG-W-E1-C1", "EG-W-E1-C2"),
					List.of("EG-W-E1-C1", "EG-W-E1-C2")));
			assertElectionBallots(cc10002, "EG-W", "EG-W-E2", List.of(
					List.of("EG-W-E2-C1", "EG-W-E2-C2"),
					List.of("EG-W-E2-C1", "EG-W-E2-C2"),
					List.of("EG-W-E2-C1", "EG-W-E2-C2")));
			assertElectionBallots(cc10003, "EG-CH", "EG-CH-E1", List.of(
					List.of("EG-CH-E1-C1"),
					List.of("EG-CH-E1-C1"),
					List.of("EG-CH-E1-C1")));
			assertElectionBallots(cc10003, "EG-CH2", "EG-CH2-E1", List.of(
					List.of(),
					List.of(),
					List.of()));
			assertElectionBallots(cc10003, "EG-CT", "EG-CT-E1", List.of(
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22")));
			assertEquals(3,
					cc10002.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValue());
			assertEquals(7,
					cc10003.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValue());
			assertEquals(0, cc10002.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertEquals(0, cc10003.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("authorizations sharing both DOIs in one counting countingCircle emit each payload's ballots exactly once")
		void sharedCountingCircleCombinesAuthorizationBallots() {
			final AuthorizationType sharedAuthorizationA = authorization("AUTH-A",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3),
					authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final AuthorizationType sharedAuthorizationB = authorization("AUTH-B",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3),
					authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final Configuration sharedConfiguration = new Configuration()
					.withContest(configuration.getContest())
					.withAuthorizations(new AuthorizationsType().withAuthorization(sharedAuthorizationA, sharedAuthorizationB));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(sharedAuthorizationB, payloadB, sharedAuthorizationA, payloadA);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(sharedConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertEquals(List.of("V-CH", "V-CT"),
					countingCircle.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertEquals(List.of("EG-CH", "EG-CH2", "EG-CT", "EG-W"), countingCircle.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			assertVoteBallots(countingCircle, "V-CH", "V-CH-B1", List.of(
					List.of("V-CH-B1-Q1-YES"),
					List.of("V-CH-B1-Q1-YES"),
					List.of("V-CH-B1-Q1-YES")));
			assertVoteBallots(countingCircle, "V-CT", "V-CT-B1", List.of(
					List.of("V-CT-B1-Q1-YES", "V-CT-B1-Q2-YES", "V-CT-B1-Q3-Initiative"),
					List.of("V-CT-B1-Q1-YES", "V-CT-B1-Q2-YES", "V-CT-B1-Q3-Initiative"),
					List.of("V-CT-B1-Q1-YES", "V-CT-B1-Q2-YES", "V-CT-B1-Q3-Initiative"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY")));
			assertElectionBallots(countingCircle, "EG-CH", "EG-CH-E1", List.of(
					List.of("EG-CH-E1-C1"),
					List.of("EG-CH-E1-C1"),
					List.of("EG-CH-E1-C1")));
			assertElectionBallots(countingCircle, "EG-CH2", "EG-CH2-E1", List.of(
					List.of(),
					List.of(),
					List.of()));
			assertElectionBallots(countingCircle, "EG-CT", "EG-CT-E1", List.of(
					List.of("EG-CT-E1-C11", "EG-CT-E1-C12"),
					List.of("EG-CT-E1-C11", "EG-CT-E1-C12"),
					List.of("EG-CT-E1-C11", "EG-CT-E1-C12"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22")));
			assertEquals(7, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertBallotConservation(sharedConfiguration, payloads, delivery);
		}

		@Test
		@DisplayName("vote ballots retain ballot-first ordering, then sorted payload and original voter order")
		void voteBallotsPreserveBallotThenPayloadThenVoterOrder() {
			final TallyComponentVotesPayload firstPayload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("V-CH-B1-Q1|V-CH-B1-Q1-YES"),
									new ActualVotingOption("V-CH-B2-Q1|V-CH-B2-Q1-YES")),
							ImmutableList.of(
									new ActualVotingOption("V-CH-B1-Q1|V-CH-B1-Q1-EMPTY"),
									new ActualVotingOption("V-CH-B2-Q1|V-CH-B2-Q1-NO"))),
					ImmutableList.of(ImmutableList.of(), ImmutableList.of()));
			final TallyComponentVotesPayload secondPayload = createTallyComponentVotesPayload("BB000000000000000000000000000002", 1,
					"V-CH-B1-Q1|V-CH-B1-Q1-NO", "V-CH-B2-Q1|V-CH-B2-Q1-EMPTY");
			final AuthorizationType firstAuthorization = authorization("AUTH-A", authorizationObject(DOI_CH, COUNTING_CIRCLE_3));
			final AuthorizationType secondAuthorization = authorization("AUTH-B", authorizationObject(DOI_CH, COUNTING_CIRCLE_3));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(secondAuthorization, secondPayload, firstAuthorization, firstPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertEquals(1, countingCircle.getVoteRawData().size());
			assertEquals("V-CH", countingCircle.getVoteRawData().getFirst().getVoteIdentification());
			final List<VoteRawDataType.BallotRawData> ballots = countingCircle.getVoteRawData().getFirst().getBallotRawData();
			assertEquals(List.of("V-CH-B1", "V-CH-B1", "V-CH-B1", "V-CH-B2", "V-CH-B2", "V-CH-B2"),
					ballots.stream().map(VoteRawDataType.BallotRawData::getElectronicBallotIdentification).toList());
			assertEquals(List.of(List.of("V-CH-B1-Q1-YES"), List.of("V-CH-B1-Q1-EMPTY"), List.of("V-CH-B1-Q1-NO"), List.of("V-CH-B2-Q1-YES"),
							List.of("V-CH-B2-Q1-NO"), List.of("V-CH-B2-Q1-EMPTY")),
					voteAnswerIds(countingCircle, "V-CH"));
			assertEquals(List.of("V-CH-B1-Q1", "V-CH-B1-Q1", "V-CH-B1-Q1", "V-CH-B2-Q1", "V-CH-B2-Q1", "V-CH-B2-Q1"),
					ballots.stream().flatMap(ballot -> ballot.getBallotCasted().getQuestionRawData().stream())
							.map(VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData::getQuestionIdentification).toList());
			assertEquals(0, countingCircle.getElectionGroupBallotRawData().size());
			assertEquals(3, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("election groups retain configuration ordering, then sorted payload and original voter order")
		void electionGroupsPreserveConfigurationThenPayloadThenVoterOrder() {
			final TallyComponentVotesPayload firstPayload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("EG-CH-E1|EG-CH-E1-EP-1"),
									new ActualVotingOption("EG-CH-E1|EG-CH-E1-C1|0"),
									new ActualVotingOption("EG-CH-E1|EG-CH-E1-C2|0"),
									new ActualVotingOption("EG-CT-E1|EG-CT-E1-L1"),
									new ActualVotingOption("EG-CT-E1|EG-CT-E1-C11|0"),
									new ActualVotingOption("EG-CT-E1|EG-CT-E1-C12|0")),
							ImmutableList.of(
									new ActualVotingOption("EG-CH-E1|EG-CH-E1-C1|0"),
									new ActualVotingOption("EG-CH-E1|EG-CH-E1-C2|0"),
									new ActualVotingOption("EG-CH-E1|EG-CH-E1-C3|0"),
									new ActualVotingOption("EG-CT-E1|EG-CT-E1-L2"),
									new ActualVotingOption("EG-CT-E1|EG-CT-E1-C21|0"),
									new ActualVotingOption("EG-CT-E1|EG-CT-E1-C22|0"))),
					ImmutableList.of(ImmutableList.of(), ImmutableList.of()));
			final TallyComponentVotesPayload secondPayload = createTallyComponentVotesPayload("00000000000000000000000000000002", 1,
					"EG-CH-E1|EG-CH-E1-C3", "EG-CH-E1|EG-CH-E1-C1|0", "EG-CH-E1|EG-CH-E1-EP-3",
					"EG-CT-E1|EG-CT-E1-EMPTY-LIST", "EG-CT-E1|EG-CT-E1-EP-1", "EG-CT-E1|EG-CT-E1-EP-2");
			final AuthorizationType firstAuthorization = authorization("AUTH-A",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3), authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final AuthorizationType secondAuthorization = authorization("AUTH-B",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3), authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(firstAuthorization, firstPayload, secondAuthorization, secondPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertEquals(List.of("EG-CH", "EG-CH", "EG-CH", "EG-CT", "EG-CT", "EG-CT"),
					countingCircle.getElectionGroupBallotRawData().stream().map(
							RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).toList());
			assertElectionBallots(countingCircle, "EG-CH", "EG-CH-E1",
					List.of(List.of("EG-CH-E1-C3", "EG-CH-E1-C1"),
							List.of("EG-CH-E1-C1", "EG-CH-E1-C2"),
							List.of("EG-CH-E1-C1", "EG-CH-E1-C2", "EG-CH-E1-C3")));
			assertElectionBallots(countingCircle, "EG-CT", "EG-CT-E1",
					List.of(List.of(),
							List.of("EG-CT-E1-C11", "EG-CT-E1-C12"),
							List.of("EG-CT-E1-C21", "EG-CT-E1-C22")));
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(3, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("write-ins remain associated with their elections across different counting countingCircles")
		void writeInsRespectAuthorizationMappings() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-EMPTY-LIST"),
									new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-WP-1"),
									new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-WP-2"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2")
							)
					),
					ImmutableList.of(ImmutableList.of("EG-CH2-E1 W1", "EG-CH2-E1 W2", "EG-W-E1 W1", "EG-W-E1 W2")));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationA, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			countingCircles.forEach(countingCircle -> {
				assertEquals(1, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
				assertEquals(0, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
				assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());
			});
			assertElectionWriteIns(countingCircle(countingCircles, COUNTING_CIRCLE_3),
					"EG-CH2", "EG-CH2-E1", List.of(List.of("EG-CH2-E1 W1", "EG-CH2-E1 W2")));
			assertElectionWriteIns(countingCircle(countingCircles, COUNTING_CIRCLE_2),
					"EG-W", "EG-W-E1", List.of(List.of("EG-W-E1 W1", "EG-W-E1 W2")));
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("multiple write-ins retain their election order and voter association within a single countingCircle")
		void singleCountingCirclePreservesWriteInsForEachVoter() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-EMPTY-LIST"),
									new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-WP-1"),
									new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-WP-2"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2")
							),
							ImmutableList.of(
									new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-EMPTY-LIST"),
									new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-WP-1"),
									new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-WP-2"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2")
							)
					),
					ImmutableList.of(
							ImmutableList.of("EG-CH2-E1 W11", "EG-CH2-E1 W21", "EG-W-E1 W11", "EG-W-E1 W21"),
							ImmutableList.of("EG-CH2-E1 W12", "EG-CH2-E1 W22", "EG-W-E1 W12", "EG-W-E1 W22")));
			final AuthorizationType sharedAuthorization = authorization("AUTH-A",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3),
					authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(sharedAuthorization, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertEquals(2, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertEquals(4, countingCircle.getElectionGroupBallotRawData().size());
			assertElectionWriteIns(countingCircle, "EG-CH2", "EG-CH2-E1",
					List.of(List.of("EG-CH2-E1 W11", "EG-CH2-E1 W21"), List.of("EG-CH2-E1 W12", "EG-CH2-E1 W22")));
			assertElectionWriteIns(countingCircle, "EG-W", "EG-W-E1",
					List.of(List.of("EG-W-E1 W11", "EG-W-E1 W21"), List.of("EG-W-E1 W12", "EG-W-E1 W22")));
			assertBallotConservation(configuration, payloads, delivery);
		}

		@ParameterizedTest
		@EnumSource(ConservationMutation.class)
		@DisplayName("conservation assertions reject lost, duplicated, misassigned, or substituted output")
		void conservationDetectsCorruptedOutput(final ConservationMutation mutation) {
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(authorizationA, payloadA, authorizationB, payloadB);
			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);
			assertBallotConservation(configuration, payloads, delivery);
			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			final RawDataType.CountingCircleRawData cc10002 = countingCircle(countingCircles, COUNTING_CIRCLE_2);
			final List<VoteRawDataType.BallotRawData> ballots = cc10002.getVoteRawData().getFirst().getBallotRawData();
			final List<ElectionRawDataType> elections = cc10002.getElectionGroupBallotRawData().getFirst().getElectionRawData();
			switch (mutation) {
			case MISSING_VOTE -> ballots.removeFirst();
			case DUPLICATED_VOTE -> ballots.add(ballots.getFirst());
			case MISASSIGNED_VOTE -> countingCircle(countingCircles, COUNTING_CIRCLE_3).getVoteRawData().stream()
					.filter(vote -> "V-CT".equals(vote.getVoteIdentification())).findFirst().orElseThrow()
					.getBallotRawData().add(ballots.removeFirst());
			case SUBSTITUTED_ANSWER -> ballots.getFirst().getBallotCasted().getQuestionRawData().getFirst().getCasted()
					.getAnswerOptionIdentification().setAnswerIdentification("NO");
			case MISSING_ELECTION -> elections.removeFirst();
			case SUBSTITUTED_CANDIDATE -> elections.getFirst().getBallotPosition().getFirst().getCandidate().setCandidateIdentification("C-B");
			case REGROUPED_CANDIDATES -> {
				final ElectionRawDataType otherVoterElection = cc10002.getElectionGroupBallotRawData().get(1).getElectionRawData().getFirst();
				elections.getFirst().getBallotPosition().add(otherVoterElection.getBallotPosition().removeFirst());
			}
			case WRONG_CARD_COUNT -> cc10002.getVotingCardsInformation().setCountOfReceivedValidVotingCardsTotal(BigInteger.valueOf(4));
			case DUPLICATED_CIRCLE -> countingCircles.add(cc10002);
			}

			assertThrowsExactly(AssertionFailedError.class, () -> assertBallotConservation(configuration, payloads, delivery));
		}

		@Test
		@DisplayName("an empty payload preserves its assigned counting countingCircles with zero card counts and no ballots")
		void emptyPayloadPreservesAssignedCountingCircles() {
			final TallyComponentVotesPayload emptyPayload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 0);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationA, emptyPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			countingCircles.forEach(countingCircle -> {
				assertVotingCardCounts(countingCircle, 0, 0);
				assertNoBallots(countingCircle);
			});
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("empty and nonempty payloads share a countingCircle without adding ballots or losing the empty-only countingCircle")
		void mixedEmptyAndNonemptyPayloadsPreserveBallotsAndCircles() {
			final TallyComponentVotesPayload emptyPayload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 0);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(authorizationB, payloadB, authorizationA, emptyPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData emptyCircle = countingCircle(countingCircles, COUNTING_CIRCLE_2);
			assertVotingCardCounts(emptyCircle, 0, 0);
			assertNoBallots(emptyCircle);
			final RawDataType.CountingCircleRawData populatedCircle = countingCircle(countingCircles, COUNTING_CIRCLE_3);
			assertVotingCardCounts(populatedCircle, 4, 0);
			assertEquals(List.of("V-CT"), populatedCircle.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertEquals(List.of("EG-CT", "EG-W"), populatedCircle.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			assertVoteBallots(populatedCircle, "V-CT", "V-CT-B1", List.of(
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY"),
					List.of("V-CT-B1-Q1-NO", "V-CT-B1-Q2-NO", "V-CT-B1-Q3-EMPTY")));
			assertElectionBallots(populatedCircle, "EG-CT", "EG-CT-E1", List.of(
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22"),
					List.of("EG-CT-E1-C21", "EG-CT-E1-C22")));
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("an empty authorization-to-payload map emits no counting countingCircles")
		void emptyPayloadMapEmitsNoCountingCircles() {
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of();

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			assertEquals("CONTEST", delivery.getRawDataDelivery().getRawData().getContestIdentification());
			assertTrue(delivery.getRawDataDelivery().getRawData().getCountingCircleRawData().isEmpty());
			assertBallotConservation(configuration, payloads, delivery);
		}

		@ParameterizedTest(name = "content-free DOI maps to {0}")
		@ValueSource(strings = { COUNTING_CIRCLE_2, COUNTING_CIRCLE_3 })
		@DisplayName("a DOI without voting content preserves card counts without duplicating ballots")
		void contentFreeDoiPreservesCardCounts(final String contentFreeCircleId) {
			final AuthorizationType authorization = authorization("AUTH-CONTENT",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3), authorizationObject("UNUSED", contentFreeCircleId));
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 2,
					"V-CH-B1-Q1|V-CH-B1-Q1-YES", "EG-CH-E1|EG-CH-E1-C1|0");
			final Configuration contentConfiguration = new Configuration()
					.withContest(configuration.getContest())
					.withAuthorizations(new AuthorizationsType().withAuthorization(authorization));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(contentConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			final List<String> expectedCircles = COUNTING_CIRCLE_3.equals(contentFreeCircleId)
					? List.of(COUNTING_CIRCLE_3) : List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3);
			assertEquals(expectedCircles, countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData populatedCircle = countingCircle(countingCircles, COUNTING_CIRCLE_3);
			assertVotingCardCounts(populatedCircle, 2, 0);
			assertEquals(List.of("V-CH"), populatedCircle.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertEquals(List.of("EG-CH"), populatedCircle.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			assertVoteBallots(populatedCircle, "V-CH", "V-CH-B1", List.of(List.of("V-CH-B1-Q1-YES"), List.of("V-CH-B1-Q1-YES")));
			assertElectionBallots(populatedCircle, "EG-CH", "EG-CH-E1", List.of(List.of("EG-CH-E1-C1"), List.of("EG-CH-E1-C1")));
			if (COUNTING_CIRCLE_2.equals(contentFreeCircleId)) {
				final RawDataType.CountingCircleRawData contentFreeCircle = countingCircle(countingCircles, COUNTING_CIRCLE_2);
				assertVotingCardCounts(contentFreeCircle, 2, 0);
				assertNoBallots(contentFreeCircle);
			}
			assertBallotConservation(contentConfiguration, payloads, delivery);
		}

		@Test
		@DisplayName("ordinary configuration maps to the expected eCH-0222 raw data delivery")
		void ordinaryConfigurationMapsToExpectedDelivery(
				@TempDir
				final Path temporaryDirectory) throws IOException {
			final Configuration ordinaryConfiguration = readConfiguration();
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = readTallyComponentVotesPayloads(ordinaryConfiguration);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(ordinaryConfiguration, payloads);

			final Delivery expectedDelivery = readExpectedDelivery();
			expectedDelivery.getRawDataDelivery().setExtension(null);
			final String actualXml = writeNormalizedXml(delivery, temporaryDirectory.resolve("actual.xml"));
			final String expectedXml = writeNormalizedXml(expectedDelivery, temporaryDirectory.resolve("expected.xml"));
			assertEquals(expectedXml, actualXml);
		}

		@ParameterizedTest(name = "duplicate DOI maps to CC10002 and {0}")
		@ValueSource(strings = { COUNTING_CIRCLE_2, COUNTING_CIRCLE_3 })
		@DisplayName("an authorization cannot map a DOI more than once")
		void duplicateDoiAssignmentsAreRejected(final String duplicateCountingCircleId) {
			final AuthorizationType authorization = authorization("AUTH-DUPLICATE",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_2),
					authorizationObject(DOI_CH, duplicateCountingCircleId));
			final Configuration configurationWithDuplicateDOIs = new Configuration()
					.withAuthorizations(new AuthorizationsType().withAuthorization(authorization));

			final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
					() -> RawDataDeliveryMapper.createECH0222(configurationWithDuplicateDOIs, ImmutableMap.of()));

			assertEquals(("An authorization must not assign the same domain of influence more than once. "
							+ "[authorizationIdentification: AUTH-DUPLICATE, authorizationName: AUTH-DUPLICATE]"),
					exception.getMessage());
		}
	}

	@Nested
	@DisplayName("createECH0222 party-list mapping")
	class CreateECH0222PartyListTest {

		@Test
		@DisplayName("conservation accounts for filtered elections and counts invalid voters once only in their assigned countingCircle")
		void conservationAccountsForInvalidElections() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"E-CH|EMPTY", "E-CH|E-CH-C-A|0",
					"E-CT|LIST", "E-CT|EMPTY-POSITION",
					"E-CT-2|LIST", "E-CT-2|EMPTY-POSITION");
			final Configuration invalidElectionConfiguration = configuration(List.of(),
					List.of(
							electionGroup("EG-CH", DOI_CH, election("E-CH", 1, "E-CH-C-A")),
							electionGroup("EG-CT", DOI_CT,
									election("E-CT", 1, "E-CT-C-A"),
									election("E-CT-2", 1, "E-CT-2-C-A"))),
					new PresentationGroupsType(), authorizationA);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationA, payload);
			final Delivery delivery = RawDataDeliveryMapper.createECH0222(invalidElectionConfiguration, payloads);
			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			final RawDataType.CountingCircleRawData cc10002 = countingCircle(countingCircles, COUNTING_CIRCLE_2);
			final RawDataType.CountingCircleRawData cc10003 = countingCircle(countingCircles, COUNTING_CIRCLE_3);
			assertEquals(0, cc10002.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(1, cc10002.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertEquals(0, cc10002.getElectionGroupBallotRawData().size());
			assertEquals(1, cc10003.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, cc10003.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertEquals(List.of(List.of("E-CH-C-A")), electionCandidateIds(cc10003, "EG-CH"));
			assertBallotConservation(invalidElectionConfiguration, payloads, delivery);

			cc10002.getVotingCardsInformation().setCountOfReceivedValidVotingCardsTotal(BigInteger.ONE);
			cc10002.getVotingCardsInformation().setCountOfReceivedInvalidVotingCardsTotal(BigInteger.ZERO);

			assertThrowsExactly(AssertionFailedError.class, () -> assertBallotConservation(invalidElectionConfiguration, payloads, delivery));
		}

		@Test
		@DisplayName("a list ballot filled only with empty positions counts as one invalid vote")
		void listWithOnlyEmptyPositionsIsInvalid() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"EG-CT-E1|EG-CT-E1-L1", "EG-CT-E1|EG-CT-E1-EP-1", "EG-CT-E1|EG-CT-E1-EP-2");
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 0, 1);
			assertNoBallots(countingCircle);
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("a list ballot filled only with empty positions is a valid vote that keeps the list and empty positions when no candidate selection is required")
		void listWithOnlyEmptyPositionsIsValidWhenNoCandidateSelectionRequired() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"EG-CH2-E1|EG-CH2-E1-L2", "EG-CH2-E1|EG-CH2-E1-EP-1", "EG-CH2-E1|EG-CH2-E1-EP-2");
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationA, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.get(1);
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());
			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup = countingCircle.getElectionGroupBallotRawData()
					.getFirst();
			assertEquals("EG-CH2", electionGroup.getElectionGroupIdentification());
			assertEquals(1, electionGroup.getElectionRawData().size());
			final ElectionRawDataType electionRawData = electionGroup.getElectionRawData().getFirst();
			assertEquals("EG-CH2-E1", electionRawData.getElectionIdentification());
			assertNotNull(electionRawData.getListRawData());
			assertEquals("EG-CH2-E1-L2", electionRawData.getListRawData().getListIdentification());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());
			electionRawData.getBallotPosition().forEach(RawDataDeliveryMapperTest::assertEmpty);
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("a list ballot with one list candidate and one empty position is a valid changed vote that keeps the list, the candidate and the empty position in order")
		void listWithOneCandidateAndOneEmptyPositionIsValidChangedVote() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"EG-CT-E1|EG-CT-E1-L1", "EG-CT-E1|EG-CT-E1-C11", "EG-CT-E1|EG-CT-E1-EP-2");
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());
			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group = countingCircle.getElectionGroupBallotRawData().getFirst();
			assertEquals("EG-CT", group.getElectionGroupIdentification());
			assertEquals(1, group.getElectionRawData().size());
			final ElectionRawDataType electionRawData = group.getElectionRawData().getFirst();
			assertEquals("EG-CT-E1", electionRawData.getElectionIdentification());
			assertNotNull(electionRawData.getListRawData());
			assertEquals("EG-CT-E1-L1", electionRawData.getListRawData().getListIdentification());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertCandidate("EG-CT-E1-C11", electionRawData.getBallotPosition().getFirst());
			assertEmpty(electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("a ballot keeping one list but voting a candidate from a different list (panachage) is a valid changed vote that keeps the selected list, the cross-list candidate and the empty position in order")
		void ballotWithPanachagedCandidateFromAnotherListIsValidChangedVote() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"EG-CT-E1|EG-CT-E1-L1", "EG-CT-E1|EG-CT-E1-C21", "EG-CT-E1|EG-CT-E1-EP-1");
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup = countingCircle.getElectionGroupBallotRawData()
					.getFirst();
			assertEquals("EG-CT", electionGroup.getElectionGroupIdentification());
			assertEquals(1, electionGroup.getElectionRawData().size());
			final ElectionRawDataType electionRawData = electionGroup.getElectionRawData().getFirst();
			assertEquals("EG-CT-E1", electionRawData.getElectionIdentification());
			assertNotNull(electionRawData.getListRawData());
			assertEquals("EG-CT-E1-L1", electionRawData.getListRawData().getListIdentification());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertCandidate("EG-CT-E1-C21", electionRawData.getBallotPosition().getFirst());
			assertEmpty(electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("a list ballot selecting the list and all its own candidates is a valid unchanged vote that keeps the list and all candidate positions in order")
		void listWithAllOwnCandidatesIsValidUnchangedVote() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"EG-CT-E1|EG-CT-E1-L1", "EG-CT-E1|EG-CT-E1-C11", "EG-CT-E1|EG-CT-E1-C12");
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());
			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group = countingCircle.getElectionGroupBallotRawData().getFirst();
			assertEquals("EG-CT", group.getElectionGroupIdentification());
			assertEquals(1, group.getElectionRawData().size());
			final ElectionRawDataType electionRawData = group.getElectionRawData().getFirst();
			assertEquals("EG-CT-E1", electionRawData.getElectionIdentification());
			assertNotNull(electionRawData.getListRawData());
			assertEquals("EG-CT-E1-L1", electionRawData.getListRawData().getListIdentification());
			assertTrue(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertCandidate("EG-CT-E1-C11", electionRawData.getBallotPosition().getFirst());
			assertCandidate("EG-CT-E1-C12", electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("invalid votes aggregate across payloads using each authorization's own DOI-to-countingCircle mappings")
		void invalidVotesAcrossPayloadsRespectAuthorizationMappings() {
			final TallyComponentVotesPayload firstPayload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("E-CH|EMPTY"), new ActualVotingOption("E-CH|C-A|0"),
									new ActualVotingOption("E-CT|LIST"), new ActualVotingOption("E-CT|EMPTY-POSITION")),
							ImmutableList.of(
									new ActualVotingOption("E-CH|LIST"), new ActualVotingOption("E-CH|EMPTY-POSITION"),
									new ActualVotingOption("E-CT|EMPTY"), new ActualVotingOption("E-CT|C-A|0"))),
					ImmutableList.of(ImmutableList.of(), ImmutableList.of()));
			final TallyComponentVotesPayload secondPayload = createTallyComponentVotesPayload("00000000000000000000000000000002",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("E-CH|LIST"), new ActualVotingOption("E-CH|EMPTY-POSITION"),
									new ActualVotingOption("E-CT|EMPTY"), new ActualVotingOption("E-CT|C-B1|0")),
							ImmutableList.of(
									new ActualVotingOption("E-CH|EMPTY"), new ActualVotingOption("E-CH|C-B1|0"),
									new ActualVotingOption("E-CT|LIST"), new ActualVotingOption("E-CT|EMPTY-POSITION")),
							ImmutableList.of(
									new ActualVotingOption("E-CH|EMPTY"), new ActualVotingOption("E-CH|C-B2|0"),
									new ActualVotingOption("E-CT|LIST"), new ActualVotingOption("E-CT|EMPTY-POSITION"))),
					ImmutableList.of(ImmutableList.of(), ImmutableList.of(), ImmutableList.of()));
			final AuthorizationType secondAuthorization = authorization("AUTH-B",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_2), authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final Configuration invalidElectionConfiguration = configuration(List.of(),
					List.of(
							electionGroup("EG-CH", DOI_CH, election("E-CH", 1, "C-A", "C-B1", "C-B2")),
							electionGroup("EG-CT", DOI_CT, election("E-CT", 1, "C-A", "C-B1", "C-B2"))),
					new PresentationGroupsType(), authorizationA, secondAuthorization);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(secondAuthorization, secondPayload, authorizationA, firstPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(invalidElectionConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData cc10002 = countingCircle(countingCircles, COUNTING_CIRCLE_2);
			final RawDataType.CountingCircleRawData cc10003 = countingCircle(countingCircles, COUNTING_CIRCLE_3);
			assertVotingCardCounts(cc10002, 3, 2);
			assertVotingCardCounts(cc10003, 2, 3);
			assertElectionBallots(cc10002, "EG-CH", "E-CH", List.of(List.of("C-B1"), List.of("C-B2")));
			assertElectionBallots(cc10002, "EG-CT", "E-CT", List.of(List.of("C-A")));
			assertElectionBallots(cc10003, "EG-CH", "E-CH", List.of(List.of("C-A")));
			assertElectionBallots(cc10003, "EG-CT", "E-CT", List.of(List.of("C-B1")));
			assertBallotConservation(invalidElectionConfiguration, payloads, delivery);
		}

		@Test
		@DisplayName("a list with a write-in is valid when at least one candidate selection is required")
		void listWithWriteInSatisfiesMinimumCandidateSelection() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(ImmutableList.of(
							new ActualVotingOption("EG-CT2-E1|EG-CT2-E1-L1"),
							new ActualVotingOption("EG-CT2-E1|EG-CT2-E1-WP-1"),
							new ActualVotingOption("EG-CT2-E1|EG-CT2-E1-EP-2"))),
					ImmutableList.of(ImmutableList.of("Write-in 1")));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());
			assertElectionWriteIns(countingCircle, "EG-CT2", "EG-CT2-E1", List.of(List.of("Write-in 1")));
			assertEquals("EG-CT2-E1-L1", countingCircle.getElectionGroupBallotRawData().getFirst().getElectionRawData().getFirst()
					.getListRawData().getListIdentification());
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("a list ballot selecting the list, one empty position and one write-in is a valid changed vote that keeps the list and the empty position before the write-in in mapping-table order")
		void listWithEmptyPositionAndWriteInIsValidChangedVote() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(ImmutableList.of(
							new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-L1"),
							new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-EP-1"),
							new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-WP-1"))),
					ImmutableList.of(ImmutableList.of("Jane Doe")));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationA, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.get(1);
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());
			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group = countingCircle.getElectionGroupBallotRawData().getFirst();
			assertEquals("EG-CH2", group.getElectionGroupIdentification());
			assertEquals(1, group.getElectionRawData().size());
			final ElectionRawDataType electionRawData = group.getElectionRawData().getFirst();
			assertEquals("EG-CH2-E1", electionRawData.getElectionIdentification());
			assertNotNull(electionRawData.getListRawData());
			assertEquals("EG-CH2-E1-L1", electionRawData.getListRawData().getListIdentification());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertEmpty(electionRawData.getBallotPosition().getFirst());
			assertWriteIn("Jane Doe", electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("a ballot selecting the empty list and two empty positions is a valid unchanged vote that keeps the empty list and both empty positions in order even when a candidate selection is required")
		void emptyListSelectionWithOnlyEmptyPositionsIsValidUnchangedVote() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"EG-CT-E1|EG-CT-E1-EMPTY-LIST", "EG-CT-E1|EG-CT-E1-EP-1", "EG-CT-E1|EG-CT-E1-EP-2");
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());
			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group = countingCircle.getElectionGroupBallotRawData().getFirst();
			assertEquals("EG-CT", group.getElectionGroupIdentification());
			assertEquals(1, group.getElectionRawData().size());
			final ElectionRawDataType electionRawData = group.getElectionRawData().getFirst();
			assertEquals("EG-CT-E1", electionRawData.getElectionIdentification());
			assertNotNull(electionRawData.getListRawData());
			assertEquals("EG-CT-E1-EMPTY-LIST", electionRawData.getListRawData().getListIdentification());
			assertTrue(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertEmpty(electionRawData.getBallotPosition().getFirst());
			assertEmpty(electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("an election without party lists and with three empty positions is a valid unchanged vote without list raw data")
		void electionWithoutPartyListsWithOnlyEmptyPositionsIsValidUnchangedVote() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001", 1,
					"EG-CH-E1|EG-CH-E1-EP-1", "EG-CH-E1|EG-CH-E1-EP-2", "EG-CH-E1|EG-CH-E1-EP-3");
			final AuthorizationType authorization = authorization("AUTH-L9", authorizationObject(DOI_CH, COUNTING_CIRCLE_3));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());
			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group = countingCircle.getElectionGroupBallotRawData().getFirst();
			assertEquals("EG-CH", group.getElectionGroupIdentification());
			assertEquals(1, group.getElectionRawData().size());
			final ElectionRawDataType electionRawData = group.getElectionRawData().getFirst();
			assertEquals("EG-CH-E1", electionRawData.getElectionIdentification());
			assertNull(electionRawData.getListRawData());
			assertTrue(electionRawData.isIsUnchangedBallot());
			assertEquals(3, electionRawData.getBallotPosition().size());

			electionRawData.getBallotPosition().forEach(RawDataDeliveryMapperTest::assertEmpty);

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("invalid voters before and after a valid voter in one payload are filtered out and only the middle ballot remains")
		void invalidVotersSurroundingValidVoterLeaveOnlyMiddleBallot() {
			final ImmutableList<ActualVotingOption> invalidVote = ImmutableList.of(
					new ActualVotingOption("EG-CT-E1|EG-CT-E1-L1"),
					new ActualVotingOption("EG-CT-E1|EG-CT-E1-EP-1"),
					new ActualVotingOption("EG-CT-E1|EG-CT-E1-EP-2"));
			final ImmutableList<ActualVotingOption> validVote = ImmutableList.of(
					new ActualVotingOption("EG-CT-E1|EG-CT-E1-L2"),
					new ActualVotingOption("EG-CT-E1|EG-CT-E1-C21|0"),
					new ActualVotingOption("EG-CT-E1|EG-CT-E1-EP-2"));
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(invalidVote, validVote, invalidVote),
					ImmutableList.of(ImmutableList.of(), ImmutableList.of(), ImmutableList.of()));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 2);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());
			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group = countingCircle.getElectionGroupBallotRawData().getFirst();
			assertEquals("EG-CT", group.getElectionGroupIdentification());
			assertEquals(1, group.getElectionRawData().size());
			final ElectionRawDataType electionRawData = group.getElectionRawData().getFirst();
			assertEquals("EG-CT-E1", electionRawData.getElectionIdentification());
			assertNotNull(electionRawData.getListRawData());
			assertEquals("EG-CT-E1-L2", electionRawData.getListRawData().getListIdentification());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertCandidate("EG-CT-E1-C21", electionRawData.getBallotPosition().getFirst());
			assertEmpty(electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}
	}

	@Nested
	@DisplayName("createECH0222 write-in mapping")
	class CreateECH0222WriteInTest {

		@Test
		@DisplayName("an election without party lists selecting one configured candidate and one write-in is a valid changed vote that keeps the candidate before the write-in as mutually exclusive positions in mapping-table order")
		void candidateAndWriteInKeepsTypedPositionsInOrder() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(ImmutableList.of(
							new ActualVotingOption("EG-W-E1|EG-W-E1-C1|0"),
							new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2"))),
					ImmutableList.of(ImmutableList.of("Jane Doe")));
			final AuthorizationType authorization = authorization("AUTH-W2", authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group = countingCircle.getElectionGroupBallotRawData().getFirst();
			assertEquals("EG-W", group.getElectionGroupIdentification());
			assertEquals(1, group.getElectionRawData().size());
			final ElectionRawDataType electionRawData = group.getElectionRawData().getFirst();
			assertEquals("EG-W-E1", electionRawData.getElectionIdentification());
			assertNull(electionRawData.getListRawData());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertCandidate("EG-W-E1-C1", electionRawData.getBallotPosition().getFirst());
			assertWriteIn("Jane Doe", electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("an election without party lists selecting one empty position and one write-in keeps the empty position before the write-in")
		void emptyPositionAndWriteInKeepsTypedPositionsInOrder() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(ImmutableList.of(
							new ActualVotingOption("EG-W-E1|EG-W-E1-EP-1"),
							new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2"))),
					ImmutableList.of(ImmutableList.of("Jane Doe")));
			final AuthorizationType authorization = authorization("AUTH-W3", authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group = countingCircle.getElectionGroupBallotRawData().getFirst();
			assertEquals("EG-W", group.getElectionGroupIdentification());
			assertEquals(1, group.getElectionRawData().size());
			final ElectionRawDataType electionRawData = group.getElectionRawData().getFirst();
			assertEquals("EG-W-E1", electionRawData.getElectionIdentification());
			assertNull(electionRawData.getListRawData());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertEmpty(electionRawData.getBallotPosition().getFirst());
			assertWriteIn("Jane Doe", electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("two elections with write-in selected in the second keeps write-in the second election")
		void writeInSecondElectionKeepsTypedPositionsInOrder() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(ImmutableList.of(
							new ActualVotingOption("EG-W-E1|EG-W-E1-C1"),
							new ActualVotingOption("EG-W-E1|EG-W-E1-C2"),
							new ActualVotingOption("EG-W-E2|EG-W-E2-WP-1"),
							new ActualVotingOption("EG-W-E2|EG-W-E2-C2"))),
					ImmutableList.of(ImmutableList.of("Jane Doe")));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup = countingCircle.getElectionGroupBallotRawData()
					.getFirst();
			assertEquals("EG-W", electionGroup.getElectionGroupIdentification());
			assertEquals(2, electionGroup.getElectionRawData().size());
			final ElectionRawDataType electionRawData1 = electionGroup.getElectionRawData().getFirst();
			assertEquals("EG-W-E1", electionRawData1.getElectionIdentification());
			assertNull(electionRawData1.getListRawData());
			assertFalse(electionRawData1.isIsUnchangedBallot());
			assertEquals(2, electionRawData1.getBallotPosition().size());

			assertCandidate("EG-W-E1-C1", electionRawData1.getBallotPosition().getFirst());
			assertCandidate("EG-W-E1-C2", electionRawData1.getBallotPosition().getLast());

			final ElectionRawDataType electionRawData2 = electionGroup.getElectionRawData().getLast();
			assertEquals("EG-W-E2", electionRawData2.getElectionIdentification());
			assertNull(electionRawData2.getListRawData());
			assertFalse(electionRawData2.isIsUnchangedBallot());
			assertEquals(2, electionRawData2.getBallotPosition().size());

			assertWriteIn("Jane Doe", electionRawData2.getBallotPosition().getFirst());
			assertCandidate("EG-W-E2-C2", electionRawData2.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("vote placed between two elections with write-ins does not consume write-ins")
		void votePlacedBetweenElectionsWithWriteInsKeepsTypedPositionsInOrder() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(ImmutableList.of(
							// Election with write-ins
							new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-EMPTY-LIST"),
							new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-C11"),
							new ActualVotingOption("EG-CH2-E1|EG-CH2-E1-WP-1"),
							// Vote
							new ActualVotingOption("V-CT-B1-Q1|V-CT-B1-Q1-YES"),
							new ActualVotingOption("V-CT-B1-Q2|V-CT-B1-Q2-YES"),
							new ActualVotingOption("V-CT-B1-Q3|V-CT-B1-Q3-Initiative"),
							// Election with write-ins
							new ActualVotingOption("EG-W-E1|EG-W-E1-WP-1"),
							new ActualVotingOption("EG-W-E1|EG-W-E1-C2"))),
					ImmutableList.of(ImmutableList.of("Jane Doe", "John Doe")));
			final AuthorizationType authorization = authorization("AUTH-W10", authorizationObject(DOI_CH, COUNTING_CIRCLE_3),
					authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(1, countingCircle.getVoteRawData().size());
			assertEquals(2, countingCircle.getElectionGroupBallotRawData().size());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup1 = countingCircle.getElectionGroupBallotRawData()
					.getFirst();
			assertEquals("EG-CH2", electionGroup1.getElectionGroupIdentification());
			assertEquals(1, electionGroup1.getElectionRawData().size());
			final ElectionRawDataType electionRawData1 = electionGroup1.getElectionRawData().getFirst();
			assertEquals("EG-CH2-E1", electionRawData1.getElectionIdentification());
			assertEquals("EG-CH2-E1-EMPTY-LIST", electionRawData1.getListRawData().getListIdentification());
			assertFalse(electionRawData1.isIsUnchangedBallot());
			assertEquals(2, electionRawData1.getBallotPosition().size());

			assertCandidate("EG-CH2-E1-C11", electionRawData1.getBallotPosition().getFirst());
			assertWriteIn("Jane Doe", electionRawData1.getBallotPosition().getLast());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup2 = countingCircle.getElectionGroupBallotRawData()
					.getLast();
			assertEquals("EG-W", electionGroup2.getElectionGroupIdentification());
			assertEquals(1, electionGroup2.getElectionRawData().size());
			final ElectionRawDataType electionRawData2 = electionGroup2.getElectionRawData().getFirst();
			assertEquals("EG-W-E1", electionRawData2.getElectionIdentification());
			assertNull(electionRawData2.getListRawData());
			assertFalse(electionRawData2.isIsUnchangedBallot());
			assertEquals(2, electionRawData2.getBallotPosition().size());

			assertWriteIn("John Doe", electionRawData2.getBallotPosition().getFirst());
			assertCandidate("EG-W-E1-C2", electionRawData2.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("voters with different number of write-ins keep their write-ins")
		void votersWithDifferentNumberOfWriteInsKeepsTypedPositionsInOrder() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2")),
							ImmutableList.of(
									new ActualVotingOption("EG-W-E1|EG-W-E1-C1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-C2")
							),
							ImmutableList.of(
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-C1"))
					),
					ImmutableList.of(
							ImmutableList.of("Jane Doe", "John Doe"),
							ImmutableList.emptyList(),
							ImmutableList.of("Jane Woe")
					));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 3, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(3, countingCircle.getElectionGroupBallotRawData().size());

			countingCircle.getElectionGroupBallotRawData()
					.forEach(electionGroup -> {
						assertEquals("EG-W", electionGroup.getElectionGroupIdentification());
						assertEquals(1, electionGroup.getElectionRawData().size());
						final ElectionRawDataType electionRawData = electionGroup.getElectionRawData().getFirst();
						assertEquals("EG-W-E1", electionRawData.getElectionIdentification());
						assertNull(electionRawData.getListRawData());
						assertFalse(electionRawData.isIsUnchangedBallot());
						assertEquals(2, electionRawData.getBallotPosition().size());
					});

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup1 = countingCircle.getElectionGroupBallotRawData()
					.getFirst();
			final ElectionRawDataType electionRawData1 = electionGroup1.getElectionRawData().getFirst();
			assertWriteIn("Jane Doe", electionRawData1.getBallotPosition().getFirst());
			assertWriteIn("John Doe", electionRawData1.getBallotPosition().getLast());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup2 = countingCircle.getElectionGroupBallotRawData().get(1);
			final ElectionRawDataType electionRawData2 = electionGroup2.getElectionRawData().getFirst();
			assertCandidate("EG-W-E1-C1", electionRawData2.getBallotPosition().getFirst());
			assertCandidate("EG-W-E1-C2", electionRawData2.getBallotPosition().getLast());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup3 = countingCircle.getElectionGroupBallotRawData()
					.getLast();
			final ElectionRawDataType electionRawData3 = electionGroup3.getElectionRawData().getFirst();
			assertWriteIn("Jane Woe", electionRawData3.getBallotPosition().getFirst());
			assertCandidate("EG-W-E1-C1", electionRawData3.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("same write-in in two elections are kept")
		void electionsWithSameWriteInKeepsTypedPositionsInOrder() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("EG-W-E1|EG-W-E1-C1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2"),
									new ActualVotingOption("EG-W-E2|EG-W-E2-C1"),
									new ActualVotingOption("EG-W-E2|EG-W-E2-WP-2"))
					),
					ImmutableList.of(ImmutableList.of("Jane Doe", "Jane Doe")));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup = countingCircle.getElectionGroupBallotRawData()
					.getFirst();
			assertEquals("EG-W", electionGroup.getElectionGroupIdentification());
			assertEquals(2, electionGroup.getElectionRawData().size());
			final ElectionRawDataType electionRawData1 = electionGroup.getElectionRawData().getFirst();
			assertEquals("EG-W-E1", electionRawData1.getElectionIdentification());
			assertNull(electionRawData1.getListRawData());
			assertFalse(electionRawData1.isIsUnchangedBallot());
			assertEquals(2, electionRawData1.getBallotPosition().size());

			final ElectionRawDataType electionRawData2 = electionGroup.getElectionRawData().getLast();
			assertEquals("EG-W-E2", electionRawData2.getElectionIdentification());
			assertNull(electionRawData2.getListRawData());
			assertFalse(electionRawData2.isIsUnchangedBallot());
			assertEquals(2, electionRawData2.getBallotPosition().size());

			assertCandidate("EG-W-E1-C1", electionRawData1.getBallotPosition().getFirst());
			assertWriteIn("Jane Doe", electionRawData1.getBallotPosition().getLast());

			assertCandidate("EG-W-E2-C1", electionRawData2.getBallotPosition().getFirst());
			assertWriteIn("Jane Doe", electionRawData2.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("same write-in text as candidate name keeps as write-in")
		void electionsWithSameWriteInAsCandidateNameKeepsTypedPositionsInOrder() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("EG-W-E1|EG-W-E1-C1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2")
							)),
					ImmutableList.of(ImmutableList.of("EG-W-E1-C2")));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup = countingCircle.getElectionGroupBallotRawData()
					.getFirst();
			assertEquals("EG-W", electionGroup.getElectionGroupIdentification());
			assertEquals(1, electionGroup.getElectionRawData().size());
			final ElectionRawDataType electionRawData = electionGroup.getElectionRawData().getFirst();
			assertEquals("EG-W-E1", electionRawData.getElectionIdentification());
			assertNull(electionRawData.getListRawData());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertCandidate("EG-W-E1-C1", electionRawData.getBallotPosition().getFirst());
			assertWriteIn("EG-W-E1-C2", electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("write-ins get normalized")
		void electionsWithWriteInsNormalize() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2")
							)),
					ImmutableList.of(ImmutableList.of("    a b     ", " ")));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup = countingCircle.getElectionGroupBallotRawData()
					.getFirst();
			assertEquals("EG-W", electionGroup.getElectionGroupIdentification());
			assertEquals(1, electionGroup.getElectionRawData().size());
			final ElectionRawDataType electionRawData = electionGroup.getElectionRawData().getFirst();
			assertEquals("EG-W-E1", electionRawData.getElectionIdentification());
			assertNull(electionRawData.getListRawData());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertWriteIn("a b", electionRawData.getBallotPosition().getFirst());
			assertWriteIn("-", electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("write-ins of maximum length are kept unchanged")
		void electionsWithMaximumLengthWriteInsKeptUnchanged() {
			final String writeIn1 = "dbnjhowbjnqhubilg huasilhcnauchualhu1il2h3897z790uzhfskn fh8c9z89zng --- jfiwofjomodjfiosjosdmf /hd)";
			final String writeIn2 = "eéèë iìíï aäà oö nñ (/-.) abcdefghijklmnopqrstuvwxyz ABCDEFGHIJKLMNOPQRSTUVWXYZ 0123456789 âôû .....";
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("BB000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-1"),
									new ActualVotingOption("EG-W-E1|EG-W-E1-WP-2")
							)),
					ImmutableList.of(ImmutableList.of(writeIn1, writeIn2)));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationB, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertVotingCardCounts(countingCircle, 1, 0);
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(1, countingCircle.getElectionGroupBallotRawData().size());

			final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroup = countingCircle.getElectionGroupBallotRawData()
					.getFirst();
			assertEquals("EG-W", electionGroup.getElectionGroupIdentification());
			assertEquals(1, electionGroup.getElectionRawData().size());
			final ElectionRawDataType electionRawData = electionGroup.getElectionRawData().getFirst();
			assertEquals("EG-W-E1", electionRawData.getElectionIdentification());
			assertNull(electionRawData.getListRawData());
			assertFalse(electionRawData.isIsUnchangedBallot());
			assertEquals(2, electionRawData.getBallotPosition().size());

			assertWriteIn(writeIn1, electionRawData.getBallotPosition().getFirst());
			assertWriteIn(writeIn2, electionRawData.getBallotPosition().getLast());

			assertBallotConservation(configuration, payloads, delivery);
		}
	}

	private enum ConservationMutation {
		MISSING_VOTE,
		DUPLICATED_VOTE,
		MISASSIGNED_VOTE,
		SUBSTITUTED_ANSWER,
		MISSING_ELECTION,
		SUBSTITUTED_CANDIDATE,
		REGROUPED_CANDIDATES,
		WRONG_CARD_COUNT,
		DUPLICATED_CIRCLE
	}

	private static void assertElectionWriteIns(final RawDataType.CountingCircleRawData countingCircle,
			final String electionGroupId, final String electionId, final List<List<String>> expectedWriteIns) {
		final List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> ballots = countingCircle.getElectionGroupBallotRawData().stream()
				.filter(group -> electionGroupId.equals(group.getElectionGroupIdentification()))
				.toList();
		assertEquals(expectedWriteIns.size(), ballots.size());
		for (int voter = 0; voter < ballots.size(); voter++) {
			assertEquals(1, ballots.get(voter).getElectionRawData().size());
			final ElectionRawDataType election = ballots.get(voter).getElectionRawData().getFirst();
			assertEquals(electionId, election.getElectionIdentification());
			final List<ElectionRawDataType.BallotPosition> candidatePositions = election.getBallotPosition().stream()
					.filter(ballotPosition -> ballotPosition.getCandidate() != null).toList();
			assertEquals(expectedWriteIns.get(voter).size(), candidatePositions.size());
			final List<String> writeIns = candidatePositions.stream().map(position -> {
				assertNotNull(position.getCandidate());
				assertNull(position.getCandidate().getCandidateIdentification());
				return position.getCandidate().getWriteIn();
			}).toList();
			assertEquals(expectedWriteIns.get(voter), writeIns);
		}
	}

	private static TallyComponentVotesPayload createTallyComponentVotesPayload(final String ballotBoxId, final int voterCount,
			final String... selectedOptions) {
		checkArgument(voterCount >= 0, "voter count must not be negative");
		final ImmutableList<ActualVotingOption> decodedVote = Arrays.stream(selectedOptions)
				.map(ActualVotingOption::new)
				.collect(ImmutableList.toImmutableList());
		return createTallyComponentVotesPayload(ballotBoxId,
				IntStream.range(0, voterCount).mapToObj(ignored -> decodedVote).collect(ImmutableList.toImmutableList()),
				IntStream.range(0, voterCount).mapToObj(ignored -> ImmutableList.<String>of()).collect(ImmutableList.toImmutableList()));
	}

	private static TallyComponentVotesPayload createTallyComponentVotesPayload(final String ballotBoxId,
			final ImmutableList<ImmutableList<ActualVotingOption>> decodedVotes, final ImmutableList<ImmutableList<String>> writeIns) {
		return TALLY_COMPONENT_VOTES_PAYLOAD_GENERATOR.generate(ballotBoxId, decodedVotes, writeIns);
	}

	private static Configuration readConfiguration() throws IOException {
		try (final InputStream inputStream = RawDataDeliveryMapperTest.class.getResourceAsStream(ANONYMIZED_CONFIGURATION_RESOURCE)) {
			return new XmlFileRepository<Configuration>().read(inputStream, XsdConstants.CANTON_CONFIG_XSD, Configuration.class);
		}
	}

	private static ImmutableMap<AuthorizationType, TallyComponentVotesPayload> readTallyComponentVotesPayloads(final Configuration configuration)
			throws IOException {
		final Map<String, AuthorizationType> authorizationById = new HashMap<>();
		configuration.getAuthorizations().getAuthorization()
				.forEach(authorization -> authorizationById.put(authorization.getAuthorizationIdentification(), authorization));

		final ElectionEventContextPayload contextPayload;
		try (final InputStream inputStream = RawDataDeliveryMapperTest.class.getResourceAsStream(ELECTION_EVENT_CONTEXT_RESOURCE)) {
			contextPayload = DomainJsonMapper.getNewInstance().readValue(inputStream, ElectionEventContextPayload.class);
		}

		final Map<AuthorizationType, TallyComponentVotesPayload> payloads = new HashMap<>();
		for (final VerificationCardSetContext context : contextPayload.getElectionEventContext().verificationCardSetContexts()) {
			final String authorizationId = context.getVerificationCardSetAlias().substring(VERIFICATION_CARD_SET_ALIAS_PREFIX.length());
			final AuthorizationType authorization = authorizationById.get(authorizationId);
			payloads.put(authorization, readTallyComponentVotesPayload(context.getBallotBoxId()));
		}
		return ImmutableMap.from(payloads);
	}

	private static TallyComponentVotesPayload readTallyComponentVotesPayload(final String ballotBoxId) throws IOException {
		final String resource = "%s/ballotBoxes/%s/tallyComponentVotesPayload.json".formatted(TALLY_RESOURCE, ballotBoxId);
		try (final InputStream inputStream = RawDataDeliveryMapperTest.class.getResourceAsStream(resource)) {
			return DomainJsonMapper.getNewInstance().readValue(inputStream, TallyComponentVotesPayload.class);
		}
	}

	private static Delivery readExpectedDelivery() throws IOException {
		try (final InputStream inputStream = RawDataDeliveryMapperTest.class.getResourceAsStream(EXPECTED_ECH_0222_RESOURCE)) {
			return new XmlFileRepository<Delivery>().read(inputStream, XsdConstants.TALLY_COMPONENT_ECH_0222, Delivery.class);
		}
	}

	private static String writeNormalizedXml(final Delivery delivery, final Path destination) throws IOException {
		final Path output = new XmlFileRepository<Delivery>().write(delivery, XsdConstants.TALLY_COMPONENT_ECH_0222, destination);
		return Files.readString(output, StandardCharsets.UTF_8).replace("\r\n", "\n");
	}

	private static RawDataType.CountingCircleRawData countingCircle(
			final List<RawDataType.CountingCircleRawData> countingCircles, final String countingCircleId) {
		return countingCircles.stream()
				.filter(countingCircle -> countingCircleId.equals(countingCircle.getCountingCircleId()))
				.findFirst()
				.orElseThrow();
	}

	private static List<List<String>> voteAnswerIds(final RawDataType.CountingCircleRawData countingCircle, final String voteId) {
		return countingCircle.getVoteRawData().stream()
				.filter(vote -> voteId.equals(vote.getVoteIdentification()))
				.flatMap(vote -> vote.getBallotRawData().stream())
				.map(ballot -> ballot.getBallotCasted().getQuestionRawData())
				.map(questions -> questions.stream()
						.map(question -> question.getCasted().getAnswerOptionIdentification().getAnswerIdentification())
						.toList())
				.toList();
	}

	private static List<List<String>> electionCandidateIds(final RawDataType.CountingCircleRawData countingCircle, final String groupId) {
		return countingCircle.getElectionGroupBallotRawData().stream()
				.filter(group -> groupId.equals(group.getElectionGroupIdentification()))
				.flatMap(group -> group.getElectionRawData().stream())
				.map(ElectionRawDataType::getBallotPosition)
				.map(positions -> positions.stream()
						.map(position -> position.getCandidate().getCandidateIdentification())
						.toList())
				.toList();
	}

	private static void assertVoteBallots(final RawDataType.CountingCircleRawData countingCircle,
			final String voteId, final String ballotId, final List<List<String>> expectedAnswers) {
		final List<VoteRawDataType.BallotRawData> ballots = countingCircle.getVoteRawData().stream()
				.filter(vote -> voteId.equals(vote.getVoteIdentification()))
				.flatMap(vote -> vote.getBallotRawData().stream())
				.toList();
		assertEquals(expectedAnswers.size(), ballots.size());
		ballots.forEach(ballot -> {
			assertEquals(ballotId, ballot.getElectronicBallotIdentification());
			assertEquals(expectedAnswers.getFirst().size(), ballot.getBallotCasted().getQuestionRawData().size());
		});
		assertEquals(expectedAnswers, voteAnswerIds(countingCircle, voteId));
	}

	private static void assertVotingCardCounts(final RawDataType.CountingCircleRawData countingCircle,
			final int expectedValidCards, final int expectedInvalidCards) {
		assertEquals(expectedValidCards, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
		assertEquals(expectedInvalidCards, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
	}

	private static void assertNoBallots(final RawDataType.CountingCircleRawData countingCircle) {
		assertEquals(0, countingCircle.getVoteRawData().size());
		assertEquals(0, countingCircle.getElectionGroupBallotRawData().size());
	}

	private static void assertElectionBallots(final RawDataType.CountingCircleRawData countingCircle,
			final String electionGroupId, final String electionId, final List<List<String>> expectedCandidates) {
		final List<ElectionRawDataType> elections = countingCircle.getElectionGroupBallotRawData().stream()
				.filter(group -> electionGroupId.equals(group.getElectionGroupIdentification()))
				.flatMap(group -> group.getElectionRawData().stream())
				.filter(election -> electionId.equals(election.getElectionIdentification()))
				.toList();
		assertEquals(expectedCandidates.size(), elections.size());
		final List<List<String>> actualCandidates = elections.stream()
				.map(election -> election.getBallotPosition().stream()
						.filter(position -> position.getCandidate() != null)
						.map(position -> position.getCandidate().getCandidateIdentification())
						.toList())
				.toList();
		assertEquals(expectedCandidates, actualCandidates);
	}

	private static void assertCandidate(final String expectedCandidateId, final ElectionRawDataType.BallotPosition candidatePosition) {
		assertNotNull(candidatePosition.getCandidate());
		assertEquals(expectedCandidateId, candidatePosition.getCandidate().getCandidateIdentification());
		assertEquals("1", candidatePosition.getCandidate().getCandidateReferenceOnPosition());
		assertNull(candidatePosition.getCandidate().getWriteIn());
		assertNotEquals(Boolean.TRUE, candidatePosition.isIsEmpty());
	}

	private static void assertWriteIn(final String expectedWriteIn, final ElectionRawDataType.BallotPosition writeInBallotPosition) {
		assertNotNull(writeInBallotPosition.getCandidate());
		assertEquals(expectedWriteIn, writeInBallotPosition.getCandidate().getWriteIn());
		assertNull(writeInBallotPosition.getCandidate().getCandidateIdentification());
		assertNull(writeInBallotPosition.getCandidate().getCandidateReferenceOnPosition());
		assertNotEquals(Boolean.TRUE, writeInBallotPosition.isIsEmpty());
	}

	private static void assertEmpty(final ElectionRawDataType.BallotPosition emptyPosition) {
		assertTrue(emptyPosition.isIsEmpty());
		assertNull(emptyPosition.getCandidate());
	}

	static void assertBallotConservation(final Configuration configuration,
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads, final Delivery delivery) {
		final ConservationCounts expected = expectedConservationCounts(configuration.getContest(), payloads);
		final ConservationCounts actual = actualConservationCounts(delivery);

		assertEquals(expected.totalCardsByCountingCircle(), actual.totalCardsByCountingCircle(),
				"Every payload voter must be counted once in each assigned countingCircle.");
		assertEquals(expected.invalidCardsByCountingCircle(), actual.invalidCardsByCountingCircle(),
				"Invalid voters must be counted only in their assigned countingCircles.");
		assertEquals(expected.entryCounts(), actual.entryCounts(), "Every eligible key must occur exactly once in its assigned countingCircle.");
		assertEquals(expected.contentCounts(), actual.contentCounts(), "Ballot contents must be conserved without substitution or regrouping.");
		for (final BallotKind kind : BallotKind.values()) {
			assertEquals(totalBallots(expected, kind), totalBallots(actual, kind),
					"The total number of %s ballots across counting countingCircles must be conserved.".formatted(kind));
		}
	}

	private static ConservationCounts expectedConservationCounts(final ContestType contest,
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationToTallyComponentVotesPayloads) {
		final ConservationCounts expected = new ConservationCounts();
		final Set<ActualVotingOption> writeInOptions = new HashSet<>();
		for (final ElectionGroupType group : contest.getElectionGroup()) {
			for (final ElectionInformationType election : group.getElectionInformation()) {
				for (final WriteInPositionType position : election.getWriteInPosition()) {
					writeInOptions.add(new ActualVotingOption(
							election.getElection().getElectionIdentification() + "|" + position.getWriteInPositionIdentification()));
				}
			}
		}

		for (final ImmutableMap.Entry<AuthorizationType, TallyComponentVotesPayload> entry : authorizationToTallyComponentVotesPayloads.entrySet()) {
			final Map<String, String> countingCircleByDoi = new HashMap<>();
			for (final AuthorizationObjectType assignment : entry.key().getAuthorizationObject()) {
				assertNull(countingCircleByDoi.put(assignment.getDomainOfInfluence().getDomainOfInfluenceIdentification(),
								assignment.getCountingCircle().getCountingCircleIdentification()),
						"A conservation fixture must not assign a DOI twice.");
			}
			final TallyComponentVotesPayload payload = entry.value();
			for (final String countingCircleId : new HashSet<>(countingCircleByDoi.values())) {
				expected.totalCardsByCountingCircle().merge(countingCircleId, payload.getDecodedVotes().size(), Integer::sum);
				expected.invalidCardsByCountingCircle().putIfAbsent(countingCircleId, 0);
			}
			for (int voter = 0; voter < payload.getDecodedVotes().size(); voter++) {
				final ImmutableList<ActualVotingOption> selections = payload.getDecodedVotes().get(voter);
				final Map<ActualVotingOption, String> writeIns = new HashMap<>();
				int writeInIndex = 0;
				for (final ActualVotingOption selection : selections) {
					if (writeInOptions.contains(selection)) {
						final String text = XmlUtils.xsTokenNormalize(payload.getDecodedWriteIns().get(voter).get(writeInIndex++));
						assertNull(writeIns.put(selection, text.isEmpty() ? "-" : text),
								"A voter must not select the same write-in position twice.");
					}
				}
				assertEquals(payload.getDecodedWriteIns().get(voter).size(), writeInIndex,
						"Every decoded write-in must correspond to a selected write-in position.");
				addExpectedVotes(expected, contest, countingCircleByDoi, selections);
				addExpectedElections(expected, contest, countingCircleByDoi, selections, writeIns);
			}
		}
		return expected;
	}

	private static void addExpectedVotes(final ConservationCounts expected, final ContestType contest,
			final Map<String, String> countingCircleByDoi, final ImmutableList<ActualVotingOption> selections) {
		for (final VoteInformationType information : contest.getVoteInformation()) {
			final VoteType vote = information.getVote();
			final String countingCircleId = countingCircleByDoi.get(vote.getDomainOfInfluence());
			if (countingCircleId != null) {
				for (final BallotType ballot : vote.getBallot()) {
					final Set<String> questions = new HashSet<>();
					if (ballot.getStandardBallot() != null) {
						questions.add(ballot.getStandardBallot().getQuestionIdentification());
					} else {
						assertNotNull(ballot.getVariantBallot(), "A key must define standard or variant questions.");
						ballot.getVariantBallot().getStandardQuestion().forEach(question ->
								questions.add(question.getQuestionIdentification()));
						ballot.getVariantBallot().getTieBreakQuestion().forEach(question ->
								questions.add(question.getQuestionIdentification()));
					}
					final EntryKey key = new EntryKey(countingCircleId, BallotKind.VOTE,
							vote.getVoteIdentification(), ballot.getBallotIdentification());
					final List<Selection> ballotSelections = new ArrayList<>();
					for (final ActualVotingOption selection : selections) {
						if (questions.contains(selection.getFirstIdentifier())) {
							ballotSelections.add(new Selection(key, SelectionKind.ANSWER,
									selection.getFirstIdentifier(), selection.getSecondIdentifier()));
						}
					}
					if (!ballotSelections.isEmpty()) {
						expected.addBallot(key, ballotSelections);
					}
				}
			}
		}
	}

	private static void addExpectedElections(final ConservationCounts expected, final ContestType contest,
			final Map<String, String> countingCircleByDoi, final ImmutableList<ActualVotingOption> selections,
			final Map<ActualVotingOption, String> writeIns) {
		final Set<String> invalidCountingCircles = new HashSet<>();
		for (final ElectionGroupType group : contest.getElectionGroup()) {
			final String countingCircleId = countingCircleByDoi.get(group.getDomainOfInfluence());
			if (countingCircleId != null) {
				boolean hasValidElection = false;
				final List<Selection> groupSelections = new ArrayList<>();
				for (final ElectionInformationType election : group.getElectionInformation()) {
					final String electionId = election.getElection().getElectionIdentification();
					final EntryKey key = new EntryKey(countingCircleId, BallotKind.ELECTION,
							group.getElectionGroupIdentification(), electionId);
					final Map<String, Selection> configuredOptions = electionOptions(election, key, writeIns);
					final List<Selection> selectedOptions = new ArrayList<>();
					for (final ActualVotingOption selection : selections) {
						if (electionId.equals(selection.getFirstIdentifier())) {
							final Selection option = configuredOptions.get(selection.getSecondIdentifier());
							assertNotNull(option, "Every election selection must reference a configured option.");
							selectedOptions.add(option);
						}
					}
					if (!selectedOptions.isEmpty()) {
						final boolean ordinaryListSelected = selectedOptions.stream().anyMatch(option ->
								option.kind() == SelectionKind.LIST
										&& !election.getEmptyList().getListIdentification().equals(option.identifier()));
						final boolean candidateSelected = selectedOptions.stream().anyMatch(option ->
								option.kind() == SelectionKind.CANDIDATE || option.kind() == SelectionKind.WRITE_IN);
						if (ordinaryListSelected && !candidateSelected
								&& election.getElection().getMinimalCandidateSelectionInList() > 0) {
							invalidCountingCircles.add(countingCircleId);
						} else {
							hasValidElection = true;
							expected.addBallot(key, selectedOptions);
							groupSelections.addAll(selectedOptions);
						}
					}
				}
				if (hasValidElection) {
					expected.addBallot(new EntryKey(countingCircleId, BallotKind.ELECTION_GROUP,
							group.getElectionGroupIdentification(), null), groupSelections);
				}
			}
		}
		invalidCountingCircles.forEach(countingCircleId -> expected.invalidCardsByCountingCircle().merge(countingCircleId, 1, Integer::sum));
	}

	private static Map<String, Selection> electionOptions(final ElectionInformationType election, final EntryKey key,
			final Map<ActualVotingOption, String> writeIns) {
		final Map<String, Selection> options = new HashMap<>();
		final String emptyListId = election.getEmptyList().getListIdentification();
		options.put(emptyListId, new Selection(key, SelectionKind.LIST, emptyListId, null));
		election.getList().forEach(list -> options.put(list.getListIdentification(),
				new Selection(key, SelectionKind.LIST, list.getListIdentification(), null)));
		election.getCandidate().forEach(candidate -> options.put(candidate.getCandidateIdentification(),
				new Selection(key, SelectionKind.CANDIDATE, candidate.getCandidateIdentification(), candidate.getReferenceOnPosition())));
		election.getEmptyList().getEmptyPosition().forEach(position -> options.put(position.getEmptyPositionIdentification(),
				new Selection(key, SelectionKind.EMPTY, null, null)));
		election.getWriteInPosition().forEach(position -> options.put(position.getWriteInPositionIdentification(),
				new Selection(key, SelectionKind.WRITE_IN, null, writeIns.get(new ActualVotingOption(
						key.childId() + "|" + position.getWriteInPositionIdentification())))));
		return options;
	}

	private static ConservationCounts actualConservationCounts(final Delivery delivery) {
		final ConservationCounts actual = new ConservationCounts();
		for (final RawDataType.CountingCircleRawData countingCircle : delivery.getRawDataDelivery().getRawData().getCountingCircleRawData()) {
			final String countingCircleId = countingCircle.getCountingCircleId();
			final int validCards = countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact();
			final int invalidCards = countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact();
			assertNull(actual.totalCardsByCountingCircle().put(countingCircleId, validCards + invalidCards),
					"A counting countingCircle must occur only once.");
			actual.invalidCardsByCountingCircle().put(countingCircleId, invalidCards);
			for (final VoteRawDataType vote : countingCircle.getVoteRawData()) {
				assertFalse(vote.getBallotRawData().isEmpty(), "An emitted vote must contain ballots.");
				for (final VoteRawDataType.BallotRawData ballot : vote.getBallotRawData()) {
					final EntryKey key = new EntryKey(countingCircleId, BallotKind.VOTE,
							vote.getVoteIdentification(), ballot.getElectronicBallotIdentification());
					final List<Selection> ballotSelections = new ArrayList<>();
					assertFalse(ballot.getBallotCasted().getQuestionRawData().isEmpty(), "An emitted vote key must contain selections.");
					for (final VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData question : ballot.getBallotCasted().getQuestionRawData()) {
						assertNotNull(question.getCasted(), "A selected question must contain a cast answer.");
						ballotSelections.add(new Selection(key, SelectionKind.ANSWER, question.getQuestionIdentification(),
								question.getCasted().getAnswerOptionIdentification().getAnswerIdentification()));
					}
					actual.addBallot(key, ballotSelections);
				}
			}
			for (final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group : countingCircle.getElectionGroupBallotRawData()) {
				assertFalse(group.getElectionRawData().isEmpty(), "An emitted election group must contain elections.");
				final List<Selection> groupSelections = new ArrayList<>();
				for (final ElectionRawDataType election : group.getElectionRawData()) {
					final EntryKey key = new EntryKey(countingCircleId, BallotKind.ELECTION,
							group.getElectionGroupIdentification(), election.getElectionIdentification());
					final List<Selection> electionSelections = new ArrayList<>();
					if (election.getListRawData() != null) {
						electionSelections.add(new Selection(key, SelectionKind.LIST,
								election.getListRawData().getListIdentification(), null));
					}
					for (final ElectionRawDataType.BallotPosition position : election.getBallotPosition()) {
						final Selection selection;
						if (Boolean.TRUE.equals(position.isIsEmpty())) {
							selection = new Selection(key, SelectionKind.EMPTY, null, null);
						} else {
							final ElectionRawDataType.BallotPosition.Candidate candidate = position.getCandidate();
							assertNotNull(candidate, "A nonempty key position must contain a candidate or write-in.");
							if (candidate.getCandidateIdentification() != null) {
								selection = new Selection(key, SelectionKind.CANDIDATE,
										candidate.getCandidateIdentification(), candidate.getCandidateReferenceOnPosition());
							} else {
								assertNotNull(candidate.getWriteIn(), "A write-in key position must contain text.");
								selection = new Selection(key, SelectionKind.WRITE_IN, null, candidate.getWriteIn());
							}
						}
						electionSelections.add(selection);
					}
					actual.addBallot(key, electionSelections);
					groupSelections.addAll(electionSelections);
				}
				actual.addBallot(new EntryKey(countingCircleId, BallotKind.ELECTION_GROUP,
						group.getElectionGroupIdentification(), null), groupSelections);
			}
		}
		return actual;
	}

	private static int totalBallots(final ConservationCounts conservationCounts, final BallotKind kind) {
		return conservationCounts.entryCounts().entrySet().stream().filter(entry -> entry.getKey().kind() == kind)
				.mapToInt(Map.Entry::getValue).sum();
	}

	private enum BallotKind {
		VOTE,
		ELECTION_GROUP,
		ELECTION
	}

	private enum SelectionKind {
		ANSWER,
		LIST,
		CANDIDATE,
		EMPTY,
		WRITE_IN
	}

	private record EntryKey(String countingCircleId, BallotKind kind, String parentId, String childId) {
	}

	private record Selection(EntryKey key, SelectionKind kind, String identifier, String value) {
	}

	private record EntryContent(EntryKey key, List<Selection> selections) {
	}

	private record ConservationCounts(Map<EntryKey, Integer> entryCounts, Map<EntryContent, Integer> contentCounts,
									  Map<String, Integer> totalCardsByCountingCircle, Map<String, Integer> invalidCardsByCountingCircle) {

		private ConservationCounts() {
			this(new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>());
		}

		private void addBallot(final EntryKey key, final List<Selection> selections) {
			entryCounts.merge(key, 1, Integer::sum);
			contentCounts.merge(new EntryContent(key, List.copyOf(selections)), 1, Integer::sum);
		}
	}
}
