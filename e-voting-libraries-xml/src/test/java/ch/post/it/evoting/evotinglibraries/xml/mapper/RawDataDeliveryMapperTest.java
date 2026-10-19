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

import static com.google.common.base.Preconditions.checkArgument;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import java.util.stream.Stream;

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
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.xml.XmlFileRepository;
import ch.post.it.evoting.evotinglibraries.xml.XmlUtils;
import ch.post.it.evoting.evotinglibraries.xml.XsdConstants;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationObjectType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CountingCircleType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.DomainOfInfluenceType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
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
	private static final String PAYLOAD_RESOURCE =
			TALLY_RESOURCE + "/ballotBoxes/0714BDBDEB2BDC8B04D5E163BCB7350A/tallyComponentVotesPayload.json";
	private static final String ANONYMIZED_CONFIGURATION_RESOURCE =
			TESTDATA_EVENT + "/D1/data-integration-service/configuration-anonymized.xml";
	private static final String ELECTION_EVENT_CONTEXT_RESOURCE =
			TESTDATA_EVENT + "/D2/secure-data-manager-setup/context/electionEventContextPayload.json";
	private static final String EXPECTED_ECH_0222_RESOURCE = TALLY_RESOURCE + "/eCH-0222_v3-1_NE_20231124_TT05.xml";
	private static final String VERIFICATION_CARD_SET_ALIAS_PREFIX = "vcs_";

	private static TallyComponentVotesPayload sourcePayload;

	@BeforeAll
	static void setUpAll() throws IOException {
		try (final InputStream inputStream = RawDataDeliveryMapperTest.class.getResourceAsStream(PAYLOAD_RESOURCE)) {
			sourcePayload = DomainJsonMapper.getNewInstance().readValue(inputStream, TallyComponentVotesPayload.class);
		}
	}

	@Nested
	@DisplayName("createECH0222 with")
	class CreateECH0222Test {

		private TallyComponentVotesPayload payloadA;
		private TallyComponentVotesPayload payloadB;
		private AuthorizationType authorizationA;
		private AuthorizationType authorizationB;
		private Configuration configuration;

		@BeforeEach
		void setUp() {
			payloadA = createTallyComponentVotesPayload("00000000000000000000000000000001", 3,
					"QUESTION-CH|YES", "QUESTION-CT|YES",
					"ELECTION-CH|EMPTY", "ELECTION-CH|C-A|0",
					"ELECTION-CT|EMPTY", "ELECTION-CT|C-A|0");
			payloadB = createTallyComponentVotesPayload("00000000000000000000000000000002", 4,
					"QUESTION-CT|NO", "ELECTION-CT|EMPTY", "ELECTION-CT|C-B|0");
			authorizationA = authorization("AUTH-A",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3),
					authorizationObject(DOI_CT, COUNTING_CIRCLE_2));
			authorizationB = authorization("AUTH-B",
					authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			configuration = configuration(
					List.of(
							vote("VOTE-CH", DOI_CH, ballot("BALLOT-CH", "QUESTION-CH", "YES", "NO", "BLANK")),
							vote("VOTE-CT", DOI_CT, ballot("BALLOT-CT", "QUESTION-CT", "YES", "NO", "BLANK"))),
					List.of(
							electionGroup("EG-CH", DOI_CH, election("ELECTION-CH", 0, "C-A", "C-B")),
							electionGroup("EG-CT", DOI_CT, election("ELECTION-CT", 0, "C-A", "C-B"))),
					authorizationA, authorizationB);
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class,
					() -> RawDataDeliveryMapper.createECH0222(null, ImmutableMap.of()));
			assertThrowsExactly(NullPointerException.class,
					() -> RawDataDeliveryMapper.createECH0222(new Configuration(), null));
		}

		@Test
		@DisplayName("split-circle authorizations emit only their own vote and election ballots")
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
			assertEquals(List.of("VOTE-CT"), cc10002.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertEquals(List.of("VOTE-CH", "VOTE-CT"), cc10003.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertVoteBallots(cc10002, "VOTE-CT", "BALLOT-CT", List.of("YES", "YES", "YES"));
			assertVoteBallots(cc10003, "VOTE-CH", "BALLOT-CH", List.of("YES", "YES", "YES"));
			assertVoteBallots(cc10003, "VOTE-CT", "BALLOT-CT", List.of("NO", "NO", "NO", "NO"));

			assertEquals(List.of("EG-CT"), cc10002.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			assertEquals(List.of("EG-CH", "EG-CT"), cc10003.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			assertElectionBallots(cc10002, "EG-CT", "ELECTION-CT", List.of("C-A", "C-A", "C-A"));
			assertElectionBallots(cc10003, "EG-CH", "ELECTION-CH", List.of("C-A", "C-A", "C-A"));
			assertElectionBallots(cc10003, "EG-CT", "ELECTION-CT", List.of("C-B", "C-B", "C-B", "C-B"));
			assertEquals(3,
					cc10002.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValue());
			assertEquals(7,
					cc10003.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValue());
			assertEquals(0, cc10002.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertEquals(0, cc10003.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("authorizations sharing both DOIs in one counting circle emit each payload's ballots exactly once")
		void sharedCountingCircleCombinesAuthorizationBallots() {
			final AuthorizationType sharedAuthorizationA = authorization("AUTH-A",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3),
					authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final AuthorizationType sharedAuthorizationB = authorization("AUTH-B",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3),
					authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final TallyComponentVotesPayload sharedPayloadB = createTallyComponentVotesPayload("00000000000000000000000000000002", 4,
					"QUESTION-CH|NO", "QUESTION-CT|NO",
					"ELECTION-CH|EMPTY", "ELECTION-CH|C-B|0",
					"ELECTION-CT|EMPTY", "ELECTION-CT|C-B|0");
			final Configuration sharedConfiguration = new Configuration()
					.withContest(configuration.getContest())
					.withAuthorizations(new AuthorizationsType().withAuthorization(sharedAuthorizationA, sharedAuthorizationB));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(sharedAuthorizationB, sharedPayloadB, sharedAuthorizationA, payloadA);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(sharedConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertEquals(List.of("VOTE-CH", "VOTE-CT"),
					countingCircle.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertEquals(List.of("EG-CH", "EG-CT"), countingCircle.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			final List<String> expectedAnswers = List.of("YES", "YES", "YES", "NO", "NO", "NO", "NO");
			final List<String> expectedCandidates = List.of("C-A", "C-A", "C-A", "C-B", "C-B", "C-B", "C-B");
			assertVoteBallots(countingCircle, "VOTE-CH", "BALLOT-CH", expectedAnswers);
			assertVoteBallots(countingCircle, "VOTE-CT", "BALLOT-CT", expectedAnswers);
			assertElectionBallots(countingCircle, "EG-CH", "ELECTION-CH", expectedCandidates);
			assertElectionBallots(countingCircle, "EG-CT", "ELECTION-CT", expectedCandidates);
			assertEquals(7, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertBallotConservation(sharedConfiguration, payloads, delivery);
		}

		@Test
		@DisplayName("vote ballots retain ballot-first ordering, then sorted payload and original voter order")
		void voteBallotsPreserveBallotThenPayloadThenVoterOrder() {
			final TallyComponentVotesPayload firstPayload = createTallyComponentVotesPayload("00000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(new ActualVotingOption("QUESTION-1|YES"), new ActualVotingOption("QUESTION-2|NO")),
							ImmutableList.of(new ActualVotingOption("QUESTION-1|BLANK"), new ActualVotingOption("QUESTION-2|YES"))),
					ImmutableList.of(ImmutableList.of(), ImmutableList.of()));
			final TallyComponentVotesPayload secondPayload = createTallyComponentVotesPayload("00000000000000000000000000000002", 1,
					"QUESTION-1|NO", "QUESTION-2|BLANK");
			final AuthorizationType firstAuthorization = authorization("AUTH-A", authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final AuthorizationType secondAuthorization = authorization("AUTH-B", authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final Configuration orderingConfiguration = configuration(
					List.of(vote("VOTE-CT", DOI_CT,
							ballot("b1", "QUESTION-1", "YES", "NO", "BLANK"),
							ballot("b2", "QUESTION-2", "YES", "NO", "BLANK"))),
					List.of(), firstAuthorization, secondAuthorization);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(secondAuthorization, secondPayload, firstAuthorization, firstPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(orderingConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertEquals(1, countingCircle.getVoteRawData().size());
			assertEquals("VOTE-CT", countingCircle.getVoteRawData().getFirst().getVoteIdentification());
			final List<VoteRawDataType.BallotRawData> ballots = countingCircle.getVoteRawData().getFirst().getBallotRawData();
			assertEquals(List.of("b1", "b1", "b1", "b2", "b2", "b2"),
					ballots.stream().map(VoteRawDataType.BallotRawData::getElectronicBallotIdentification).toList());
			assertEquals(List.of("YES", "BLANK", "NO", "NO", "YES", "BLANK"), voteAnswerIds(countingCircle, "VOTE-CT"));
			assertEquals(List.of("QUESTION-1", "QUESTION-1", "QUESTION-1", "QUESTION-2", "QUESTION-2", "QUESTION-2"),
					ballots.stream().flatMap(ballot -> ballot.getBallotCasted().getQuestionRawData().stream())
							.map(VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData::getQuestionIdentification).toList());
			assertEquals(0, countingCircle.getElectionGroupBallotRawData().size());
			assertEquals(3, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertBallotConservation(orderingConfiguration, payloads, delivery);
		}

		@Test
		@DisplayName("election groups retain configuration ordering, then sorted payload and original voter order")
		void electionGroupsPreserveConfigurationThenPayloadThenVoterOrder() {
			final TallyComponentVotesPayload firstPayload = createTallyComponentVotesPayload("00000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("ELECTION-1|EMPTY"), new ActualVotingOption("ELECTION-1|C-A1|0"),
									new ActualVotingOption("ELECTION-2|EMPTY"), new ActualVotingOption("ELECTION-2|C-A2|0")),
							ImmutableList.of(
									new ActualVotingOption("ELECTION-1|EMPTY"), new ActualVotingOption("ELECTION-1|C-A2|0"),
									new ActualVotingOption("ELECTION-2|EMPTY"), new ActualVotingOption("ELECTION-2|C-A1|0"))),
					ImmutableList.of(ImmutableList.of(), ImmutableList.of()));
			final TallyComponentVotesPayload secondPayload = createTallyComponentVotesPayload("00000000000000000000000000000002", 1,
					"ELECTION-1|EMPTY", "ELECTION-1|C-B|0", "ELECTION-2|EMPTY", "ELECTION-2|C-B|0");
			final AuthorizationType firstAuthorization = authorization("AUTH-A",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3), authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final AuthorizationType secondAuthorization = authorization("AUTH-B",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3), authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final Configuration orderingConfiguration = configuration(List.of(),
					List.of(
							electionGroup("EG-1", DOI_CH, election("ELECTION-1", 0, "C-A1", "C-A2", "C-B")),
							electionGroup("EG-2", DOI_CT, election("ELECTION-2", 0, "C-A1", "C-A2", "C-B"))),
					firstAuthorization, secondAuthorization);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(secondAuthorization, secondPayload, firstAuthorization, firstPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(orderingConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertEquals(List.of("EG-1", "EG-1", "EG-1", "EG-2", "EG-2", "EG-2"),
					countingCircle.getElectionGroupBallotRawData().stream().map(
							RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).toList());
			assertElectionBallots(countingCircle, "EG-1", "ELECTION-1", List.of("C-A1", "C-A2", "C-B"));
			assertElectionBallots(countingCircle, "EG-2", "ELECTION-2", List.of("C-A2", "C-A1", "C-B"));
			assertEquals(0, countingCircle.getVoteRawData().size());
			assertEquals(3, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertBallotConservation(orderingConfiguration, payloads, delivery);
		}

		@ParameterizedTest(name = "CT before CH: {0}")
		@ValueSource(booleans = { false, true })
		@DisplayName("write-ins remain associated with their elections across different counting circles")
		void writeInsRespectAuthorizationMappings(final boolean ctFirst) {
			final List<String> electionDois = ctFirst ? List.of(DOI_CT, DOI_CH) : List.of(DOI_CH, DOI_CT);
			final ImmutableList<ActualVotingOption> decodedVote = electionDois.stream()
					.flatMap(doi -> Stream.of(
							new ActualVotingOption("ELECTION-%s|EMPTY".formatted(doi)),
							new ActualVotingOption("ELECTION-%s|WRITE-IN-%s".formatted(doi, doi))))
					.collect(ImmutableList.toImmutableList());
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("00000000000000000000000000000001",
					ImmutableList.of(decodedVote),
					ImmutableList.of(electionDois.stream().map("%s-write-in"::formatted)
							.collect(ImmutableList.toImmutableList())));
			final Configuration writeInConfiguration = configuration(List.of(),
					electionDois.stream().map(doi -> electionGroup("EG-%s".formatted(doi), doi,
							writeInElection("ELECTION-%s".formatted(doi), "WRITE-IN-%s".formatted(doi)))).toList(),
					authorizationA);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationA, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(writeInConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			countingCircles.forEach(circle -> {
				assertEquals(1, circle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
				assertEquals(0, circle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
				assertEquals(1, circle.getElectionGroupBallotRawData().size());
			});
			assertElectionWriteIns(countingCircle(countingCircles, COUNTING_CIRCLE_3),
					"EG-CH", "ELECTION-CH", List.of(List.of("CH-write-in")));
			assertElectionWriteIns(countingCircle(countingCircles, COUNTING_CIRCLE_2),
					"EG-CT", "ELECTION-CT", List.of(List.of("CT-write-in")));
			assertBallotConservation(writeInConfiguration, payloads, delivery);
		}

		@Test
		@DisplayName("multiple write-ins retain their election order and voter association within a single counting circle")
		void singleCountingCirclePreservesWriteInsForEachVoter() {
			final ImmutableList<ActualVotingOption> decodedVote = ImmutableList.of(
					new ActualVotingOption("ELECTION-CH|EMPTY"),
					new ActualVotingOption("ELECTION-CH|WRITE-IN-CH-1"),
					new ActualVotingOption("ELECTION-CH|WRITE-IN-CH-2"),
					new ActualVotingOption("ELECTION-CT|EMPTY"),
					new ActualVotingOption("ELECTION-CT|WRITE-IN-CT"));
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("00000000000000000000000000000001",
					ImmutableList.of(decodedVote, decodedVote),
					ImmutableList.of(
							ImmutableList.of("CH-voter-1-first", "CH-voter-1-second", "CT-voter-1"),
							ImmutableList.of("CH-voter-2-first", "CH-voter-2-second", "CT-voter-2")));
			final AuthorizationType sharedAuthorization = authorization("AUTH-A",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_3),
					authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final Configuration writeInConfiguration = configuration(List.of(),
					List.of(
							electionGroup("EG-CH", DOI_CH, writeInElection("ELECTION-CH", "WRITE-IN-CH-1", "WRITE-IN-CH-2")),
							electionGroup("EG-CT", DOI_CT, writeInElection("ELECTION-CT", "WRITE-IN-CT"))),
					sharedAuthorization);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(sharedAuthorization, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(writeInConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> countingCircles = delivery.getRawDataDelivery().getRawData()
					.getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3),
					countingCircles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData countingCircle = countingCircles.getFirst();
			assertEquals(2, countingCircle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, countingCircle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertEquals(4, countingCircle.getElectionGroupBallotRawData().size());
			assertElectionWriteIns(countingCircle, "EG-CH", "ELECTION-CH",
					List.of(List.of("CH-voter-1-first", "CH-voter-1-second"), List.of("CH-voter-2-first", "CH-voter-2-second")));
			assertElectionWriteIns(countingCircle, "EG-CT", "ELECTION-CT",
					List.of(List.of("CT-voter-1"), List.of("CT-voter-2")));
			assertBallotConservation(writeInConfiguration, payloads, delivery);
		}

		@ParameterizedTest
		@EnumSource(ConservationMutation.class)
		@DisplayName("conservation assertions reject lost, duplicated, misassigned, or substituted output")
		void conservationDetectsCorruptedOutput(final ConservationMutation mutation) {
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(authorizationA, payloadA, authorizationB, payloadB);
			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);
			assertBallotConservation(configuration, payloads, delivery);
			final List<RawDataType.CountingCircleRawData> circles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			final RawDataType.CountingCircleRawData cc10002 = countingCircle(circles, COUNTING_CIRCLE_2);
			final List<VoteRawDataType.BallotRawData> ballots = cc10002.getVoteRawData().getFirst().getBallotRawData();
			final List<ElectionRawDataType> elections = cc10002.getElectionGroupBallotRawData().getFirst().getElectionRawData();
			switch (mutation) {
			case MISSING_VOTE -> ballots.removeFirst();
			case DUPLICATED_VOTE -> ballots.add(ballots.getFirst());
			case MISASSIGNED_VOTE -> countingCircle(circles, COUNTING_CIRCLE_3).getVoteRawData().stream()
					.filter(vote -> "VOTE-CT".equals(vote.getVoteIdentification())).findFirst().orElseThrow()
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
			case DUPLICATED_CIRCLE -> circles.add(cc10002);
			}

			assertThrowsExactly(AssertionFailedError.class, () -> assertBallotConservation(configuration, payloads, delivery));
		}

		@Test
		@DisplayName("conservation accounts for filtered elections and counts invalid voters once only in their assigned circle")
		void conservationAccountsForInvalidElections() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("00000000000000000000000000000001", 1,
					"ELECTION-CH|EMPTY", "ELECTION-CH|C-A|0",
					"ELECTION-CT|LIST", "ELECTION-CT|EMPTY-POSITION",
					"ELECTION-CT-SECOND|LIST", "ELECTION-CT-SECOND|EMPTY-POSITION");
			final Configuration invalidElectionConfiguration = configuration(List.of(),
					List.of(
							electionGroup("EG-CH", DOI_CH, election("ELECTION-CH", 1, "C-A")),
							electionGroup("EG-CT", DOI_CT,
									election("ELECTION-CT", 1, "C-A"),
									election("ELECTION-CT-SECOND", 1, "C-A"))),
					authorizationA);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationA, payload);
			final Delivery delivery = RawDataDeliveryMapper.createECH0222(invalidElectionConfiguration, payloads);
			final List<RawDataType.CountingCircleRawData> circles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			final RawDataType.CountingCircleRawData cc10002 = countingCircle(circles, COUNTING_CIRCLE_2);
			final RawDataType.CountingCircleRawData cc10003 = countingCircle(circles, COUNTING_CIRCLE_3);
			assertEquals(0, cc10002.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(1, cc10002.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertEquals(0, cc10002.getElectionGroupBallotRawData().size());
			assertEquals(1, cc10003.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact());
			assertEquals(0, cc10003.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact());
			assertEquals(List.of("C-A"), electionCandidateIds(cc10003, "EG-CH"));
			assertBallotConservation(invalidElectionConfiguration, payloads, delivery);

			cc10002.getVotingCardsInformation().setCountOfReceivedValidVotingCardsTotal(BigInteger.ONE);
			cc10002.getVotingCardsInformation().setCountOfReceivedInvalidVotingCardsTotal(BigInteger.ZERO);

			assertThrowsExactly(AssertionFailedError.class, () -> assertBallotConservation(invalidElectionConfiguration, payloads, delivery));
		}

		@Test
		@DisplayName("invalid votes aggregate across payloads using each authorization's own DOI-to-circle mappings")
		void invalidVotesAcrossPayloadsRespectAuthorizationMappings() {
			final TallyComponentVotesPayload firstPayload = createTallyComponentVotesPayload("00000000000000000000000000000001",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("ELECTION-CH|EMPTY"), new ActualVotingOption("ELECTION-CH|C-A|0"),
									new ActualVotingOption("ELECTION-CT|LIST"), new ActualVotingOption("ELECTION-CT|EMPTY-POSITION")),
							ImmutableList.of(
									new ActualVotingOption("ELECTION-CH|LIST"), new ActualVotingOption("ELECTION-CH|EMPTY-POSITION"),
									new ActualVotingOption("ELECTION-CT|EMPTY"), new ActualVotingOption("ELECTION-CT|C-A|0"))),
					ImmutableList.of(ImmutableList.of(), ImmutableList.of()));
			final TallyComponentVotesPayload secondPayload = createTallyComponentVotesPayload("00000000000000000000000000000002",
					ImmutableList.of(
							ImmutableList.of(
									new ActualVotingOption("ELECTION-CH|LIST"), new ActualVotingOption("ELECTION-CH|EMPTY-POSITION"),
									new ActualVotingOption("ELECTION-CT|EMPTY"), new ActualVotingOption("ELECTION-CT|C-B1|0")),
							ImmutableList.of(
									new ActualVotingOption("ELECTION-CH|EMPTY"), new ActualVotingOption("ELECTION-CH|C-B1|0"),
									new ActualVotingOption("ELECTION-CT|LIST"), new ActualVotingOption("ELECTION-CT|EMPTY-POSITION")),
							ImmutableList.of(
									new ActualVotingOption("ELECTION-CH|EMPTY"), new ActualVotingOption("ELECTION-CH|C-B2|0"),
									new ActualVotingOption("ELECTION-CT|LIST"), new ActualVotingOption("ELECTION-CT|EMPTY-POSITION"))),
					ImmutableList.of(ImmutableList.of(), ImmutableList.of(), ImmutableList.of()));
			final AuthorizationType secondAuthorization = authorization("AUTH-B",
					authorizationObject(DOI_CH, COUNTING_CIRCLE_2), authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final Configuration invalidElectionConfiguration = configuration(List.of(),
					List.of(
							electionGroup("EG-CH", DOI_CH, election("ELECTION-CH", 1, "C-A", "C-B1", "C-B2")),
							electionGroup("EG-CT", DOI_CT, election("ELECTION-CT", 1, "C-A", "C-B1", "C-B2"))),
					authorizationA, secondAuthorization);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(secondAuthorization, secondPayload, authorizationA, firstPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(invalidElectionConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> circles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					circles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData cc10002 = countingCircle(circles, COUNTING_CIRCLE_2);
			final RawDataType.CountingCircleRawData cc10003 = countingCircle(circles, COUNTING_CIRCLE_3);
			assertVotingCardCounts(cc10002, 3, 2);
			assertVotingCardCounts(cc10003, 2, 3);
			assertElectionBallots(cc10002, "EG-CH", "ELECTION-CH", List.of("C-B1", "C-B2"));
			assertElectionBallots(cc10002, "EG-CT", "ELECTION-CT", List.of("C-A"));
			assertElectionBallots(cc10003, "EG-CH", "ELECTION-CH", List.of("C-A"));
			assertElectionBallots(cc10003, "EG-CT", "ELECTION-CT", List.of("C-B1"));
			assertBallotConservation(invalidElectionConfiguration, payloads, delivery);
		}

		@Test
		@DisplayName("a list with a write-in is valid when at least one candidate selection is required")
		void listWithWriteInSatisfiesMinimumCandidateSelection() {
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("00000000000000000000000000000001",
					ImmutableList.of(ImmutableList.of(
							new ActualVotingOption("ELECTION-CT|LIST"), new ActualVotingOption("ELECTION-CT|WRITE-IN-CT"))),
					ImmutableList.of(ImmutableList.of("CT-write-in")));
			final ElectionInformationType election = writeInElection("ELECTION-CT", "WRITE-IN-CT");
			election.getElection().setMinimalCandidateSelectionInList(1);
			final AuthorizationType authorization = authorization("AUTH-WRITE-IN", authorizationObject(DOI_CT, COUNTING_CIRCLE_3));
			final Configuration writeInConfiguration = configuration(List.of(),
					List.of(electionGroup("EG-CT", DOI_CT, election)), authorization);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(writeInConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> circles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_3), circles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData circle = circles.getFirst();
			assertVotingCardCounts(circle, 1, 0);
			assertEquals(1, circle.getElectionGroupBallotRawData().size());
			assertElectionWriteIns(circle, "EG-CT", "ELECTION-CT", List.of(List.of("CT-write-in")));
			assertEquals("LIST", circle.getElectionGroupBallotRawData().getFirst().getElectionRawData().getFirst()
					.getListRawData().getListIdentification());
			assertBallotConservation(writeInConfiguration, payloads, delivery);
		}

		@Test
		@DisplayName("an empty payload preserves its assigned counting circles with zero card counts and no ballots")
		void emptyPayloadPreservesAssignedCountingCircles() {
			final TallyComponentVotesPayload emptyPayload = createTallyComponentVotesPayload("00000000000000000000000000000001", 0);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorizationA, emptyPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> circles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					circles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			circles.forEach(circle -> {
				assertVotingCardCounts(circle, 0, 0);
				assertNoBallots(circle);
			});
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("empty and nonempty payloads share a circle without adding ballots or losing the empty-only circle")
		void mixedEmptyAndNonemptyPayloadsPreserveBallotsAndCircles() {
			final TallyComponentVotesPayload emptyPayload = createTallyComponentVotesPayload("00000000000000000000000000000001", 0);
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads =
					ImmutableMap.of(authorizationB, payloadB, authorizationA, emptyPayload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(configuration, payloads);

			final List<RawDataType.CountingCircleRawData> circles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			assertEquals(List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3),
					circles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData emptyCircle = countingCircle(circles, COUNTING_CIRCLE_2);
			assertVotingCardCounts(emptyCircle, 0, 0);
			assertNoBallots(emptyCircle);
			final RawDataType.CountingCircleRawData populatedCircle = countingCircle(circles, COUNTING_CIRCLE_3);
			assertVotingCardCounts(populatedCircle, 4, 0);
			assertEquals(List.of("VOTE-CT"), populatedCircle.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertEquals(List.of("EG-CT"), populatedCircle.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			assertVoteBallots(populatedCircle, "VOTE-CT", "BALLOT-CT", List.of("NO", "NO", "NO", "NO"));
			assertElectionBallots(populatedCircle, "EG-CT", "ELECTION-CT", List.of("C-B", "C-B", "C-B", "C-B"));
			assertBallotConservation(configuration, payloads, delivery);
		}

		@Test
		@DisplayName("an empty authorization-to-payload map emits no counting circles")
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
			final TallyComponentVotesPayload payload = createTallyComponentVotesPayload("00000000000000000000000000000001", 2,
					"QUESTION-CH|YES", "ELECTION-CH|EMPTY", "ELECTION-CH|C-A|0");
			final Configuration contentConfiguration = new Configuration()
					.withContest(configuration.getContest())
					.withAuthorizations(new AuthorizationsType().withAuthorization(authorization));
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads = ImmutableMap.of(authorization, payload);

			final Delivery delivery = RawDataDeliveryMapper.createECH0222(contentConfiguration, payloads);

			final List<RawDataType.CountingCircleRawData> circles = delivery.getRawDataDelivery().getRawData().getCountingCircleRawData();
			final List<String> expectedCircles = COUNTING_CIRCLE_3.equals(contentFreeCircleId)
					? List.of(COUNTING_CIRCLE_3) : List.of(COUNTING_CIRCLE_2, COUNTING_CIRCLE_3);
			assertEquals(expectedCircles, circles.stream().map(RawDataType.CountingCircleRawData::getCountingCircleId).toList());
			final RawDataType.CountingCircleRawData populatedCircle = countingCircle(circles, COUNTING_CIRCLE_3);
			assertVotingCardCounts(populatedCircle, 2, 0);
			assertEquals(List.of("VOTE-CH"), populatedCircle.getVoteRawData().stream().map(VoteRawDataType::getVoteIdentification).toList());
			assertEquals(List.of("EG-CH"), populatedCircle.getElectionGroupBallotRawData().stream()
					.map(RawDataType.CountingCircleRawData.ElectionGroupBallotRawData::getElectionGroupIdentification).distinct().toList());
			assertVoteBallots(populatedCircle, "VOTE-CH", "BALLOT-CH", List.of("YES", "YES"));
			assertElectionBallots(populatedCircle, "EG-CH", "ELECTION-CH", List.of("C-A", "C-A"));
			if (COUNTING_CIRCLE_2.equals(contentFreeCircleId)) {
				final RawDataType.CountingCircleRawData contentFreeCircle = countingCircle(circles, COUNTING_CIRCLE_2);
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
			final String groupId, final String electionId, final List<List<String>> expectedWriteIns) {
		final List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> ballots = countingCircle.getElectionGroupBallotRawData().stream()
				.filter(group -> groupId.equals(group.getElectionGroupIdentification()))
				.toList();
		assertEquals(expectedWriteIns.size(), ballots.size());
		for (int voter = 0; voter < ballots.size(); voter++) {
			assertEquals(1, ballots.get(voter).getElectionRawData().size());
			final ElectionRawDataType election = ballots.get(voter).getElectionRawData().getFirst();
			assertEquals(electionId, election.getElectionIdentification());
			assertEquals(expectedWriteIns.get(voter).size(), election.getBallotPosition().size());
			final List<String> writeIns = election.getBallotPosition().stream().map(position -> {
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
		final int voterCount = decodedVotes.size();
		final int selectedOptionCount = decodedVotes.isEmpty() ? 0 : decodedVotes.get(0).size();
		checkArgument(voterCount <= sourcePayload.getDecryptedVotes().size(), "The fixture must contain enough voters.");
		checkArgument(selectedOptionCount <= sourcePayload.getDecryptedVotes().getElementSize(),
				"The fixture must contain enough voting options per voter.");
		checkArgument(voterCount == writeIns.size(), "Each voter must have a decoded write-in list.");
		decodedVotes.forEach(vote -> checkArgument(selectedOptionCount == vote.size(),
				"All decoded votes in a payload must have the same number of voting options."));

		return new TallyComponentVotesPayload(sourcePayload.getEncryptionGroup(), sourcePayload.getElectionEventId(), ballotBoxId,
				IntStream.range(0, voterCount)
						.mapToObj(index -> sourcePayload.getDecryptedVotes().get(index).subVector(0, selectedOptionCount))
						.collect(GroupVector.toGroupVector()),
				decodedVotes, writeIns);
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

	private static Configuration configuration(final List<VoteType> votes, final List<ElectionGroupType> electionGroups,
			final AuthorizationType... authorizations) {
		return new Configuration()
				.withContest(new ContestType()
						.withContestIdentification("CONTEST")
						.withVoteInformation(votes.stream().map(vote -> new VoteInformationType().withVote(vote)).toList())
						.withElectionGroup(electionGroups))
				.withAuthorizations(new AuthorizationsType().withAuthorization(authorizations));
	}

	private static BallotType ballot(final String ballotId, final String questionId, final String... answerIds) {
		return new BallotType().withBallotIdentification(ballotId).withStandardBallot(new StandardBallotType()
				.withQuestionIdentification(questionId)
				.withAnswer(IntStream.range(0, answerIds.length)
						.mapToObj(index -> new StandardAnswerType()
								.withAnswerIdentification(answerIds[index])
								.withAnswerPosition(index + 1))
						.toList()));
	}

	private static VoteType vote(final String voteId, final String doiId, final BallotType... ballots) {
		return new VoteType()
				.withVoteIdentification(voteId)
				.withDomainOfInfluence(doiId)
				.withBallot(ballots);
	}

	private static ElectionInformationType election(final String electionId, final int minimalCandidateSelection,
			final String... candidateIds) {
		return new ElectionInformationType()
				.withElection(new ElectionType().withElectionIdentification(electionId)
						.withMinimalCandidateSelectionInList(minimalCandidateSelection))
				.withEmptyList(new EmptyListType().withListIdentification("EMPTY")
						.withEmptyPosition(new EmptyPositionType().withEmptyPositionIdentification("EMPTY-POSITION").withPositionOnList(1)))
				.withCandidate(Arrays.stream(candidateIds)
						.map(candidateId -> new CandidateType()
								.withCandidateIdentification(candidateId)
								.withReferenceOnPosition("1"))
						.toList())
				.withList(new ListType().withListIdentification("LIST")
						.withCandidatePosition(IntStream.range(0, candidateIds.length)
								.mapToObj(index -> new CandidatePositionType()
										.withCandidateListIdentification("LIST")
										.withPositionOnList(index + 1)
										.withCandidateReferenceOnPosition("1")
										.withCandidateIdentification(candidateIds[index]))
								.toList()));
	}

	private static ElectionGroupType electionGroup(final String groupId, final String doiId, final ElectionInformationType... elections) {
		return new ElectionGroupType()
				.withElectionGroupIdentification(groupId)
				.withDomainOfInfluence(doiId)
				.withElectionInformation(elections);
	}

	private static ElectionInformationType writeInElection(final String electionId, final String... writeInIds) {
		final ElectionInformationType election = election(electionId, 0);
		election.getElection().setWriteInsAllowed(true);
		return election.withWriteInPosition(IntStream.range(0, writeInIds.length)
				.mapToObj(index -> new WriteInPositionType().withWriteInPositionIdentification(writeInIds[index]).withPosition(index + 1))
				.toList());
	}

	private static AuthorizationType authorization(final String authorizationId, final AuthorizationObjectType... authorizationObjects) {
		return new AuthorizationType()
				.withAuthorizationIdentification(authorizationId)
				.withAuthorizationName(authorizationId)
				.withAuthorizationObject(authorizationObjects);
	}

	private static AuthorizationObjectType authorizationObject(final String doiId, final String countingCircleId) {
		return new AuthorizationObjectType()
				.withDomainOfInfluence(new DomainOfInfluenceType().withDomainOfInfluenceIdentification(doiId))
				.withCountingCircle(new CountingCircleType().withCountingCircleIdentification(countingCircleId));
	}

	private static RawDataType.CountingCircleRawData countingCircle(
			final List<RawDataType.CountingCircleRawData> countingCircles, final String countingCircleId) {
		return countingCircles.stream()
				.filter(circle -> countingCircleId.equals(circle.getCountingCircleId()))
				.findFirst()
				.orElseThrow();
	}

	private static List<String> voteAnswerIds(final RawDataType.CountingCircleRawData countingCircle, final String voteId) {
		return countingCircle.getVoteRawData().stream()
				.filter(vote -> voteId.equals(vote.getVoteIdentification()))
				.flatMap(vote -> vote.getBallotRawData().stream())
				.flatMap(ballot -> ballot.getBallotCasted().getQuestionRawData().stream())
				.map(question -> question.getCasted().getAnswerOptionIdentification().getAnswerIdentification())
				.toList();
	}

	private static List<String> electionCandidateIds(final RawDataType.CountingCircleRawData countingCircle, final String groupId) {
		return countingCircle.getElectionGroupBallotRawData().stream()
				.filter(group -> groupId.equals(group.getElectionGroupIdentification()))
				.flatMap(group -> group.getElectionRawData().stream())
				.flatMap(election -> election.getBallotPosition().stream())
				.map(position -> position.getCandidate().getCandidateIdentification())
				.toList();
	}

	private static void assertVoteBallots(final RawDataType.CountingCircleRawData countingCircle,
			final String voteId, final String ballotId, final List<String> expectedAnswers) {
		final List<VoteRawDataType.BallotRawData> ballots = countingCircle.getVoteRawData().stream()
				.filter(vote -> voteId.equals(vote.getVoteIdentification()))
				.flatMap(vote -> vote.getBallotRawData().stream())
				.toList();
		assertEquals(expectedAnswers.size(), ballots.size());
		ballots.forEach(ballot -> {
			assertEquals(ballotId, ballot.getElectronicBallotIdentification());
			assertEquals(1, ballot.getBallotCasted().getQuestionRawData().size());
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
			final String groupId, final String electionId, final List<String> expectedCandidates) {
		final List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> ballots = countingCircle.getElectionGroupBallotRawData().stream()
				.filter(group -> groupId.equals(group.getElectionGroupIdentification()))
				.toList();
		assertEquals(expectedCandidates.size(), ballots.size());
		ballots.forEach(ballot -> {
			assertEquals(1, ballot.getElectionRawData().size());
			assertEquals(electionId, ballot.getElectionRawData().getFirst().getElectionIdentification());
			assertEquals(1, ballot.getElectionRawData().getFirst().getBallotPosition().size());
		});
		assertEquals(expectedCandidates, electionCandidateIds(countingCircle, groupId));
	}

	static void assertBallotConservation(final Configuration configuration,
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> payloads, final Delivery delivery) {
		final ConservationCounts expected = expectedConservationCounts(configuration.getContest(), payloads);
		final ConservationCounts actual = actualConservationCounts(delivery);

		assertEquals(expected.totalCardsByCountingCircle(), actual.totalCardsByCountingCircle(),
				"Every payload voter must be counted once in each assigned circle.");
		assertEquals(expected.invalidCardsByCountingCircle(), actual.invalidCardsByCountingCircle(),
				"Invalid voters must be counted only in their assigned circles.");
		assertEquals(expected.entryCounts(), actual.entryCounts(), "Every eligible key must occur exactly once in its assigned circle.");
		assertEquals(expected.contentCounts(), actual.contentCounts(), "Ballot contents must be conserved without substitution or regrouping.");
		for (final BallotKind kind : BallotKind.values()) {
			assertEquals(totalBallots(expected, kind), totalBallots(actual, kind),
					"The total number of %s ballots across counting circles must be conserved.".formatted(kind));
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
		invalidCountingCircles.forEach(circleId -> expected.invalidCardsByCountingCircle().merge(circleId, 1, Integer::sum));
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
		for (final RawDataType.CountingCircleRawData circle : delivery.getRawDataDelivery().getRawData().getCountingCircleRawData()) {
			final String circleId = circle.getCountingCircleId();
			final int validCards = circle.getVotingCardsInformation().getCountOfReceivedValidVotingCardsTotal().intValueExact();
			final int invalidCards = circle.getVotingCardsInformation().getCountOfReceivedInvalidVotingCardsTotal().intValueExact();
			assertNull(actual.totalCardsByCountingCircle().put(circleId, validCards + invalidCards), "A counting circle must occur only once.");
			actual.invalidCardsByCountingCircle().put(circleId, invalidCards);
			for (final VoteRawDataType vote : circle.getVoteRawData()) {
				assertFalse(vote.getBallotRawData().isEmpty(), "An emitted vote must contain ballots.");
				for (final VoteRawDataType.BallotRawData ballot : vote.getBallotRawData()) {
					final EntryKey key = new EntryKey(circleId, BallotKind.VOTE,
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
			for (final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData group : circle.getElectionGroupBallotRawData()) {
				assertFalse(group.getElectionRawData().isEmpty(), "An emitted election group must contain elections.");
				final List<Selection> groupSelections = new ArrayList<>();
				for (final ElectionRawDataType election : group.getElectionRawData()) {
					final EntryKey key = new EntryKey(circleId, BallotKind.ELECTION,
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
				actual.addBallot(new EntryKey(circleId, BallotKind.ELECTION_GROUP,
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
