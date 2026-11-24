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

import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.candidatePosition;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.configuration;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.election;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.electionGroup;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationGenerator.partyList;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import ch.ech.xmlns.ech_0222._3.Delivery;
import ch.ech.xmlns.ech_0222._3.ElectionRawDataType;
import ch.ech.xmlns.ech_0222._3.EventRawDataDelivery;
import ch.ech.xmlns.ech_0222._3.RawDataType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;

@DisplayName("RawDataDeliveryPostProcessor")
class RawDataDeliveryPostProcessorTest {

	private static final String ELECTION_ID = "E1";
	private static final String SHARED_CANDIDATE_ID = "C1";
	private static final String ONE_LIST_CANDIDATE_ID = "C3";
	private static final String LIST_A_ID = "L_A";
	private static final String LIST_B_ID = "L_B";
	private static final String LIST_C_ID = "L_C";
	private static final String LIST_X_ID = "L_X";
	private static final String EMPTY_LIST_ID = ELECTION_ID + "-EMPTY-LIST";
	private static final String STEP_1_REFERENCE = "STEP1";

	@Nested
	@DisplayName("postProcess with")
	class PostProcessTest {

		private Configuration configuration;
		private Delivery delivery;

		@BeforeEach
		void setUp() {
			configuration = majoritarianConfiguration(
					partyList(LIST_A_ID, 1, candidatePosition(LIST_A_ID, 1, SHARED_CANDIDATE_ID, "A1")),
					partyList(LIST_B_ID, 2, candidatePosition(LIST_B_ID, 1, SHARED_CANDIDATE_ID, "B1")),
					partyList(LIST_X_ID, 3, candidatePosition(LIST_X_ID, 1, ONE_LIST_CANDIDATE_ID, "X1")));
			delivery = delivery(countingCircle("CC1", ballot(LIST_A_ID, SHARED_CANDIDATE_ID)));
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class, () -> RawDataDeliveryPostProcessor.postProcess(null, delivery));
			assertThrowsExactly(NullPointerException.class, () -> RawDataDeliveryPostProcessor.postProcess(configuration, null));
		}

		@ParameterizedTest(name = "ballot on list {0} gets reference {2}")
		@CsvSource({ "L_A, L_B, A1", "L_B, L_A, B1" })
		@DisplayName("ballot on a list of the shared candidate gets the reference of the candidate on this list")
		void ballotOnListOfSharedCandidate(final String listId, final String otherListId, final String expectedReference) {
			final Delivery ballotOnList = delivery(countingCircle("CC1",
					ballot(listId, SHARED_CANDIDATE_ID), ballot(otherListId), ballot(otherListId)));

			RawDataDeliveryPostProcessor.postProcess(configuration, ballotOnList);

			assertEquals(List.of(expectedReference), candidateReferences(ballotOnList));
		}

		@ParameterizedTest(name = "ballot with list {0} gets the reference of the split")
		@NullSource
		@ValueSource(strings = { EMPTY_LIST_ID, LIST_X_ID })
		@DisplayName("ballot without a list of the shared candidate gets the reference of the split")
		void ballotWithoutListOfSharedCandidate(final String listId) {
			final Delivery unassignableBallot = delivery(countingCircle("CC1",
					ballot(listId, SHARED_CANDIDATE_ID), ballot(LIST_B_ID), ballot(LIST_B_ID), ballot(LIST_B_ID)));

			RawDataDeliveryPostProcessor.postProcess(configuration, unassignableBallot);

			assertEquals(List.of("B1"), candidateReferences(unassignableBallot));
		}

		@Test
		@DisplayName("unassignable votes are split in proportion to the ballots per list and interleaved")
		void unassignableVotesSplitInProportion() {
			final Delivery unassignableBallots = delivery(countingCircle("CC1",
					ballot(LIST_A_ID), ballot(LIST_A_ID), ballot(LIST_A_ID), ballot(LIST_B_ID),
					ballot(null, SHARED_CANDIDATE_ID), ballot(null, SHARED_CANDIDATE_ID), ballot(null, SHARED_CANDIDATE_ID),
					ballot(null, SHARED_CANDIDATE_ID)));

			RawDataDeliveryPostProcessor.postProcess(configuration, unassignableBallots);

			assertEquals(List.of("A1", "A1", "B1", "A1"), candidateReferences(unassignableBallots));
		}

		@Test
		@DisplayName("leftover vote goes to the list with the largest remainder")
		void leftoverVoteGoesToLargestRemainder() {
			final Configuration threeListsConfiguration = majoritarianConfiguration(
					partyList(LIST_A_ID, 1, candidatePosition(LIST_A_ID, 1, SHARED_CANDIDATE_ID, "A1")),
					partyList(LIST_B_ID, 2, candidatePosition(LIST_B_ID, 1, SHARED_CANDIDATE_ID, "B1")),
					partyList(LIST_C_ID, 3, candidatePosition(LIST_C_ID, 1, SHARED_CANDIDATE_ID, "C1")));
			final Delivery unassignableBallots = delivery(countingCircle("CC1",
					ballot(LIST_A_ID), ballot(LIST_A_ID), ballot(LIST_A_ID), ballot(LIST_A_ID), ballot(LIST_A_ID),
					ballot(LIST_B_ID), ballot(LIST_B_ID), ballot(LIST_B_ID),
					ballot(LIST_C_ID), ballot(LIST_C_ID),
					ballot(null, SHARED_CANDIDATE_ID), ballot(null, SHARED_CANDIDATE_ID), ballot(null, SHARED_CANDIDATE_ID),
					ballot(null, SHARED_CANDIDATE_ID)));

			RawDataDeliveryPostProcessor.postProcess(threeListsConfiguration, unassignableBallots);

			assertEquals(List.of("A1", "B1", "C1", "A1"), candidateReferences(unassignableBallots));
		}

		@Test
		@DisplayName("tied remainders go to the list with the lowest order of precedence, not to the first list of the configuration")
		void tiedRemaindersGoToLowestOrderOfPrecedence() {
			final Configuration reversedListsConfiguration = majoritarianConfiguration(
					partyList(LIST_B_ID, 2, candidatePosition(LIST_B_ID, 1, SHARED_CANDIDATE_ID, "B1")),
					partyList(LIST_A_ID, 1, candidatePosition(LIST_A_ID, 1, SHARED_CANDIDATE_ID, "A1")));
			final Delivery unassignableBallot = delivery(countingCircle("CC1",
					ballot(LIST_B_ID), ballot(LIST_A_ID), ballot(null, SHARED_CANDIDATE_ID)));

			RawDataDeliveryPostProcessor.postProcess(reversedListsConfiguration, unassignableBallot);

			assertEquals(List.of("A1"), candidateReferences(unassignableBallot));
		}

		@Test
		@DisplayName("no ballot on the lists of the shared candidate splits the unassignable votes with equal weights")
		void noBallotOnListsOfSharedCandidateSplitsEqually() {
			final Delivery unassignableBallots = delivery(countingCircle("CC1",
					ballot(LIST_X_ID), ballot(LIST_X_ID), ballot(null, SHARED_CANDIDATE_ID), ballot(null, SHARED_CANDIDATE_ID)));

			RawDataDeliveryPostProcessor.postProcess(configuration, unassignableBallots);

			assertEquals(List.of("A1", "B1"), candidateReferences(unassignableBallots));
		}

		@Test
		@DisplayName("several counting circles spread the split references over the counting circles")
		void severalCountingCirclesSpreadSplitReferences() {
			final RawDataType.CountingCircleRawData firstCountingCircle = countingCircle("CC1",
					ballot(LIST_A_ID), ballot(null, SHARED_CANDIDATE_ID), ballot(null, SHARED_CANDIDATE_ID));
			final RawDataType.CountingCircleRawData secondCountingCircle = countingCircle("CC2",
					ballot(LIST_B_ID), ballot(null, SHARED_CANDIDATE_ID), ballot(null, SHARED_CANDIDATE_ID));

			RawDataDeliveryPostProcessor.postProcess(configuration, delivery(firstCountingCircle, secondCountingCircle));

			assertEquals(List.of("A1", "B1"), candidateReferences(firstCountingCircle));
			assertEquals(List.of("A1", "B1"), candidateReferences(secondCountingCircle));
		}

		@Test
		@DisplayName("mixed ballots get the expected references and keep the number of votes per candidate")
		void mixedBallotsGetExpectedReferencesAndKeepVotesPerCandidate() {
			final Delivery mixedBallots = delivery(
					countingCircle("CC1", ballot(LIST_A_ID, SHARED_CANDIDATE_ID), ballot(null, SHARED_CANDIDATE_ID, ONE_LIST_CANDIDATE_ID),
							ballot(EMPTY_LIST_ID, SHARED_CANDIDATE_ID)),
					countingCircle("CC2", ballot(LIST_B_ID, SHARED_CANDIDATE_ID), ballot(LIST_X_ID, ONE_LIST_CANDIDATE_ID, SHARED_CANDIDATE_ID),
							ballot(LIST_X_ID, ONE_LIST_CANDIDATE_ID)));

			RawDataDeliveryPostProcessor.postProcess(configuration, mixedBallots);

			assertAll(
					() -> assertEquals(List.of("A1", "A1", STEP_1_REFERENCE, "B1", "B1", STEP_1_REFERENCE, "A1", STEP_1_REFERENCE),
							candidateReferences(mixedBallots)),
					() -> assertEquals(Map.of(SHARED_CANDIDATE_ID, 5L, ONE_LIST_CANDIDATE_ID, 3L), votesPerCandidate(mixedBallots)));
		}

		@ParameterizedTest(name = "type of election {0} keeps the references")
		@NullSource
		@ValueSource(strings = { "1" })
		@DisplayName("election that is not majoritarian keeps the references")
		void notMajoritarianElectionKeepsReferences(final BigInteger typeOfElection) {
			configuration.getContest().getElectionGroup().getFirst().getElectionInformation().getFirst().getElection()
					.setTypeOfElection(typeOfElection);
			final Delivery ballots = delivery(countingCircle("CC1",
					ballot(LIST_B_ID, SHARED_CANDIDATE_ID), ballot(LIST_A_ID), ballot(null, SHARED_CANDIDATE_ID)));

			RawDataDeliveryPostProcessor.postProcess(configuration, ballots);

			assertEquals(List.of(STEP_1_REFERENCE, STEP_1_REFERENCE), candidateReferences(ballots));
		}

		@Test
		@DisplayName("majoritarian election without a shared candidate keeps the references")
		void majoritarianElectionWithoutSharedCandidateKeepsReferences() {
			final String otherCandidateId = "C4";
			final Configuration noSharedCandidateConfiguration = majoritarianConfiguration(
					partyList(LIST_A_ID, 1, candidatePosition(LIST_A_ID, 1, ONE_LIST_CANDIDATE_ID, "A1")),
					partyList(LIST_B_ID, 2, candidatePosition(LIST_B_ID, 1, otherCandidateId, "B1")));
			final Delivery ballots = delivery(countingCircle("CC1",
					ballot(LIST_A_ID, ONE_LIST_CANDIDATE_ID), ballot(null, ONE_LIST_CANDIDATE_ID),
					ballot(LIST_B_ID, otherCandidateId), ballot(EMPTY_LIST_ID, otherCandidateId)));

			RawDataDeliveryPostProcessor.postProcess(noSharedCandidateConfiguration, ballots);

			assertEquals(List.of(STEP_1_REFERENCE, STEP_1_REFERENCE, STEP_1_REFERENCE, STEP_1_REFERENCE), candidateReferences(ballots));
		}

		@Test
		@DisplayName("candidate on one list only keeps the reference in an election with a shared candidate")
		void candidateOnOneListKeepsReference() {
			final Delivery ballots = delivery(countingCircle("CC1",
					ballot(null, ONE_LIST_CANDIDATE_ID, SHARED_CANDIDATE_ID), ballot(LIST_X_ID, ONE_LIST_CANDIDATE_ID), ballot(LIST_A_ID)));

			RawDataDeliveryPostProcessor.postProcess(configuration, ballots);

			assertEquals(List.of(STEP_1_REFERENCE, "A1", STEP_1_REFERENCE), candidateReferences(ballots));
		}

		@Test
		@DisplayName("write-in keeps no reference next to a vote for a shared candidate")
		void writeInKeepsNoReference() {
			final String writeInText = "Jane Doe";
			final ElectionRawDataType writeInBallot = ballot(null, SHARED_CANDIDATE_ID);
			writeInBallot.getBallotPosition().add(new ElectionRawDataType.BallotPosition()
					.withCandidate(new ElectionRawDataType.BallotPosition.Candidate().withWriteIn(writeInText)));

			RawDataDeliveryPostProcessor.postProcess(configuration, delivery(countingCircle("CC1", writeInBallot, ballot(LIST_B_ID))));

			final ElectionRawDataType.BallotPosition.Candidate writeIn = writeInBallot.getBallotPosition().getLast().getCandidate();
			assertEquals("B1", writeInBallot.getBallotPosition().getFirst().getCandidate().getCandidateReferenceOnPosition());
			assertEquals(writeInText, writeIn.getWriteIn());
			assertNull(writeIn.getCandidateIdentification());
			assertNull(writeIn.getCandidateReferenceOnPosition());
		}
	}

	private static Configuration majoritarianConfiguration(final ListType... lists) {
		final ElectionInformationType election = election(ELECTION_ID, 0, 1, false, lists);
		election.getElection().setTypeOfElection(BigInteger.TWO);
		return configuration(List.of(), List.of(electionGroup("EG1", "DOI1", election)));
	}

	private static Map<String, Long> votesPerCandidate(final Delivery delivery) {
		return delivery.getRawDataDelivery().getRawData().getCountingCircleRawData().stream()
				.flatMap(countingCircle -> countingCircle.getElectionGroupBallotRawData().stream())
				.flatMap(electionGroupBallot -> electionGroupBallot.getElectionRawData().stream())
				.flatMap(electionRawData -> electionRawData.getBallotPosition().stream())
				.map(ElectionRawDataType.BallotPosition::getCandidate)
				.collect(Collectors.groupingBy(ElectionRawDataType.BallotPosition.Candidate::getCandidateIdentification, Collectors.counting()));
	}

	private static List<String> candidateReferences(final Delivery delivery) {
		return delivery.getRawDataDelivery().getRawData().getCountingCircleRawData().stream()
				.flatMap(countingCircle -> candidateReferences(countingCircle).stream())
				.toList();
	}

	private static List<String> candidateReferences(final RawDataType.CountingCircleRawData countingCircle) {
		return countingCircle.getElectionGroupBallotRawData().stream()
				.flatMap(electionGroupBallot -> electionGroupBallot.getElectionRawData().stream())
				.flatMap(electionRawData -> electionRawData.getBallotPosition().stream())
				.map(ElectionRawDataType.BallotPosition::getCandidate)
				.map(ElectionRawDataType.BallotPosition.Candidate::getCandidateReferenceOnPosition)
				.toList();
	}

	private static Delivery delivery(final RawDataType.CountingCircleRawData... countingCircles) {
		return new Delivery().withRawDataDelivery(new EventRawDataDelivery()
				.withRawData(new RawDataType().withCountingCircleRawData(countingCircles)));
	}

	private static RawDataType.CountingCircleRawData countingCircle(final String countingCircleId, final ElectionRawDataType... ballots) {
		return new RawDataType.CountingCircleRawData()
				.withCountingCircleId(countingCircleId)
				.withElectionGroupBallotRawData(Arrays.stream(ballots)
						.map(ballot -> new RawDataType.CountingCircleRawData.ElectionGroupBallotRawData()
								.withElectionGroupIdentification("EG1")
								.withElectionRawData(ballot))
						.toList());
	}

	private static ElectionRawDataType ballot(final String listId, final String... candidateIds) {
		return new ElectionRawDataType()
				.withElectionIdentification(ELECTION_ID)
				.withListRawData(listId == null ? null : new ElectionRawDataType.ListRawData().withListIdentification(listId))
				.withBallotPosition(Arrays.stream(candidateIds)
						.map(candidateId -> new ElectionRawDataType.BallotPosition()
								.withCandidate(new ElectionRawDataType.BallotPosition.Candidate()
										.withCandidateIdentification(candidateId)
										.withCandidateReferenceOnPosition(STEP_1_REFERENCE)))
						.toList());
	}
}
