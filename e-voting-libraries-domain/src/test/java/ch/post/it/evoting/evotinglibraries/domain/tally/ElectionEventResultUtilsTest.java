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
package ch.post.it.evoting.evotinglibraries.domain.tally;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.AnswerType;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.BallotQuestion;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Candidate;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Election;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionInformation;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Eligibility;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyPosition;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardAnswer;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.TallyComponentVotesPayloadGenerator;

@DisplayName("ElectionEventResultUtils")
class ElectionEventResultUtilsTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
	private static final TallyComponentVotesPayloadGenerator tallyComponentVotesPayloadGenerator = new TallyComponentVotesPayloadGenerator();
	private static final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();

	private static TallyComponentVotesPayload tallyComponentVotesPayload;
	private static ElectionEventContextPayload electionEventContextPayload;

	@BeforeAll
	static void setUpAll() {
		electionEventContextPayload = electionEventContextPayloadGenerator.generate();
		final String electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();
		final String ballotBoxId = electionEventContextPayload.getElectionEventContext().verificationCardSetContexts().getFirst().getBallotBoxId();
		tallyComponentVotesPayload = tallyComponentVotesPayloadGenerator.generate(electionEventId, ballotBoxId);
	}

	@Nested
	@DisplayName("getBallotBoxResult with")
	class GetBallotBoxResultTest {

		@Test
		@DisplayName("valid parameters returns the expected ballot box result")
		void returnsExpectedResult() {
			final BallotBoxResult ballotBoxResult = ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload,
					tallyComponentVotesPayload);

			final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
			final VerificationCardSetContext verificationCardSetContext = electionEventContext.verificationCardSetContexts().getFirst();
			final StandardBallot standardBallot = (StandardBallot) electionEventContext.votesTexts().getFirst().ballots().getFirst();
			final ElectionInformation electionInformation = electionEventContext.electionsTexts().getFirst().electionsInformation().getFirst();

			final String questionIdentification = standardBallot.getQuestionIdentification();
			final Map<String, Integer> expectedVotesResults = standardBallot.getAnswers().stream()
					.collect(Collectors.toMap(answer -> questionIdentification + "|" + answer.answerIdentification(), answer -> 0));
			final String electionIdentification = electionInformation.election().electionIdentification();
			final Map<String, Integer> expectedElectionsResults = electionInformation.candidates().stream()
					.collect(Collectors.toMap(candidate -> electionIdentification + "|" + candidate.candidateIdentification(), candidate -> 0));

			assertEquals(tallyComponentVotesPayload.getBallotBoxId(), ballotBoxResult.ballotBoxId());
			assertEquals(verificationCardSetContext.getVerificationCardSetDescription(), ballotBoxResult.description());
			assertEquals(verificationCardSetContext.getNumberOfEligibleVoters(), ballotBoxResult.numberOfEligibleVoters());
			assertEquals(tallyComponentVotesPayload.getDecodedVotes().size(), ballotBoxResult.numberOfVotes());
			assertEquals(electionEventContext.votesTexts(), ballotBoxResult.voteTexts());
			assertEquals(expectedVotesResults, ballotBoxResult.votesResults().asMap());
			assertEquals(electionEventContext.electionsTexts(), ballotBoxResult.electionTexts());
			assertEquals(expectedElectionsResults, ballotBoxResult.electionsResults().asMap());
			assertTrue(ballotBoxResult.writeInsResults().isEmpty());
		}

		@Test
		@DisplayName("selected candidate counts its occurrence into the elections results")
		void countsSelectedCandidateIntoElectionsResults() {
			final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();
			final String electionEventId = electionEventContext.electionEventId();
			final String ballotBoxId = electionEventContext.verificationCardSetContexts().getFirst().getBallotBoxId();
			final ElectionInformation electionInformation = electionEventContext.electionsTexts().getFirst().electionsInformation().getFirst();
			final String electionIdentification = electionInformation.election().electionIdentification();
			final String selectedCandidateIdentification = electionInformation.candidates().getFirst().candidateIdentification();
			final String unselectedCandidateIdentification = electionInformation.candidates().get(1).candidateIdentification();

			final ActualVotingOption selectedCandidate = ActualVotingOption.getCandidateActualVotingOption(electionIdentification,
					selectedCandidateIdentification, 0);
			final GqGroup encryptionGroup = GroupTestData.getLargeGqGroup();
			final GroupVector<PrimeGqElement, GqGroup> primeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
					encryptionGroup, 1);
			final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> decryptedVotes = GroupVector.of(GroupVector.from(primeGroupMembers));
			final ImmutableList<ImmutableList<ActualVotingOption>> decodedVotes = ImmutableList.of(ImmutableList.of(selectedCandidate));
			final ImmutableList<ImmutableList<String>> decodedWriteIns = ImmutableList.of(ImmutableList.<String>emptyList());
			final TallyComponentVotesPayload craftedPayload = new TallyComponentVotesPayload(encryptionGroup, electionEventId, ballotBoxId,
					decryptedVotes, decodedVotes, decodedWriteIns);

			final BallotBoxResult ballotBoxResult = ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload, craftedPayload);

			final Map<String, Integer> expectedElectionsResults = Map.of(
					electionIdentification + "|" + selectedCandidateIdentification, 1,
					electionIdentification + "|" + unselectedCandidateIdentification, 0);
			assertEquals(expectedElectionsResults, ballotBoxResult.electionsResults().asMap());
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrowsExactly(NullPointerException.class,
					() -> ElectionEventResultUtils.getBallotBoxResult(null, tallyComponentVotesPayload));
			assertThrowsExactly(NullPointerException.class,
					() -> ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload, null));
		}

		@Test
		@DisplayName("not related election event ids throws IllegalArgumentException")
		void electionEventIdNotRelatedPayloadsThrow() {
			final String notRelatedElectionEventId = uuidGenerator.generate();
			final String ballotBoxId = electionEventContextPayload.getElectionEventContext().verificationCardSetContexts().getFirst().getBallotBoxId();

			final TallyComponentVotesPayload notRelatedPayload = tallyComponentVotesPayloadGenerator.generate(notRelatedElectionEventId, ballotBoxId);
			final IllegalArgumentException illegalArgumentException = assertThrowsExactly(IllegalArgumentException.class,
					() -> ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload, notRelatedPayload));

			final String expectedMessage = "Payloads are not related, election event ids mismatch. [first id: %s, second id: %s]"
					.formatted(electionEventContextPayload.getElectionEventContext().electionEventId(), notRelatedElectionEventId);
			assertEquals(expectedMessage, illegalArgumentException.getMessage());
		}

		@Test
		@DisplayName("not related ballot box id throws IllegalArgumentException")
		void ballotBoxIdNotRelatedPayloadsThrow() {
			final String electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();
			final String notRelatedBallotBoxId = uuidGenerator.generate();

			final TallyComponentVotesPayload notRelatedPayload = tallyComponentVotesPayloadGenerator.generate(electionEventId, notRelatedBallotBoxId);
			final IllegalArgumentException illegalArgumentException = assertThrowsExactly(IllegalArgumentException.class,
					() -> ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload, notRelatedPayload));

			final String expectedMessage = "Payloads are not related, ballot box id not found. [ballotBoxId: %s]".formatted(notRelatedBallotBoxId);
			assertEquals(expectedMessage, illegalArgumentException.getMessage());
		}
	}

	@Nested
	@DisplayName("mergeElectionsResults with")
	class MergeElectionsResultsTest {

		@Test
		@DisplayName("overlapping keys throws IllegalStateException listing the overlapping keys")
		void overlappingKeysThrows() {
			final Map<String, Integer> electionCandidatesResults = Map.of("election1|candidateB", 3, "election1|candidateA", 5);
			final Map<String, Integer> electionSupplementaryVotesResults = Map.of("election1|candidateB", 7, "election1|candidateA", 2);

			final IllegalStateException illegalStateException = assertThrowsExactly(IllegalStateException.class,
					() -> ElectionEventResultUtils.mergeElectionsResults(electionCandidatesResults, electionSupplementaryVotesResults));

			final String expectedMessage = ("The election candidates results and the election supplementary votes results must not share keys. "
					+ "[overlappingKeys: [election1|candidateA, election1|candidateB]]");
			assertEquals(expectedMessage, illegalStateException.getMessage());
		}

		@Test
		@DisplayName("disjoint keys returns the union of both maps")
		void disjointKeysReturnsUnion() {
			final Map<String, Integer> electionCandidatesResults = Map.of("election1|candidateA", 5, "election1|candidateB", 3);
			final Map<String, Integer> electionSupplementaryVotesResults = Map.of("election1|list1", 7, "election1|list2", 2);

			final Map<String, Integer> electionsResults = ElectionEventResultUtils.mergeElectionsResults(electionCandidatesResults,
					electionSupplementaryVotesResults);

			final Map<String, Integer> expectedResults = Map.of("election1|candidateA", 5, "election1|candidateB", 3, "election1|list1", 7,
					"election1|list2", 2);
			assertEquals(expectedResults, electionsResults);
		}
	}

	@Test
	@DisplayName("computeVotesResults with duplicate answer identifications throw IllegalStateException")
	void computeVotesResultsWithDuplicateIdentificationsThrow() {
		final StandardAnswer answer1 = new StandardAnswer("answer1", 1, AnswerType.YES, languageMap("Yes"));
		final StandardAnswer answer2 = new StandardAnswer("answer1", 2, AnswerType.NO, languageMap("No"));
		final BallotQuestion ballotQuestion = new BallotQuestion(languageMap("Question"));
		final StandardBallot standardBallot = new StandardBallot("ballot1", 1, "question1", "1", ballotQuestion,
				ImmutableList.of(answer1, answer2));
		final VoteTexts voteTexts = new VoteTexts("vote1", "doid-ch1-mu", 1, languageMap("Vote"), ImmutableList.of(standardBallot),
				ImmutableList.emptyList());

		assertThrowsExactly(IllegalStateException.class,
				() -> ElectionEventResultUtils.computeVotesResults(ImmutableList.of(voteTexts), Map.of()));
	}

	@Test
	@DisplayName("computeElectionCandidatesResults with duplicate candidate identifications throw IllegalStateException")
	void computeElectionCandidatesResultsWithDuplicateIdentificationsThrow() {
		final Candidate candidate1 = new Candidate("candidate1", "family1", "call1", 1, Eligibility.EXPLICIT, languageMap("line1"),
				languageMap("line2"), null, null, null);
		final Candidate candidate2 = new Candidate("candidate1", "family2", "call2", 2, Eligibility.EXPLICIT, languageMap("line1"),
				languageMap("line2"), null, null, null);
		final Election election = new Election("election1", 2, languageMap("election"), null, 1, 1, false, 0, 0, null);
		final EmptyPosition emptyPosition = new EmptyPosition("emptyPosition1", 1, languageMap("empty"));
		final EmptyList emptyList = new EmptyList("emptyList1", "1", languageMap("empty"), ImmutableList.of(emptyPosition));
		final ElectionInformation electionInformation = new ElectionInformation(election, ImmutableList.of(candidate1, candidate2),
				ImmutableList.emptyList(), emptyList, ImmutableList.emptyList(), ImmutableList.emptyList(), ImmutableList.emptyList(),
				ImmutableList.emptyList());
		final ElectionTexts electionTexts = new ElectionTexts("electionGroup1", "doid-ct1-mu", 1, ImmutableList.of(electionInformation));

		assertThrowsExactly(IllegalStateException.class,
				() -> ElectionEventResultUtils.computeElectionCandidatesResults(ImmutableList.of(electionTexts), Map.of()));
	}

	private static ImmutableMap<Language, String> languageMap(final String text) {
		return ImmutableMap.of(Language.DE, text, Language.FR, text, Language.IT, text, Language.RM, text);
	}
}
