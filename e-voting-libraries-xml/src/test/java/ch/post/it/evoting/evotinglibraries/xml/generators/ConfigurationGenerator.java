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
package ch.post.it.evoting.evotinglibraries.xml.generators;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AbstentionPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AbstentionPositionsType;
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
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupVoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupVotesType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.WriteInPositionType;

public final class ConfigurationGenerator {

	private ConfigurationGenerator() {
		// Intentionally left blank.
	}

	public static Configuration configuration(final List<VoteType> votes, final List<ElectionGroupType> electionGroups,
			final AuthorizationType... authorizations) {
		return configuration(votes, electionGroups, new PresentationGroupsType(), authorizations);
	}

	public static Configuration configuration(final List<VoteType> votes, final List<ElectionGroupType> electionGroups,
			final PresentationGroupsType presentationGroups, final AuthorizationType... authorizations) {
		final ContestType contest = new ContestType()
				.withContestIdentification("CONTEST")
				.withVoteInformation(votes.stream().map(vote -> new VoteInformationType().withVote(vote)).toList())
				.withElectionGroup(electionGroups);
		if (presentationGroups != null) {
			contest.withPresentationGroups(presentationGroups);
		}
		return new Configuration()
				.withContest(contest)
				.withAuthorizations(new AuthorizationsType().withAuthorization(authorizations));
	}

	public static BallotType ballot(final String ballotId, final String questionId, final String... answerIds) {
		return new BallotType().withBallotIdentification(ballotId).withStandardBallot(new StandardBallotType()
				.withQuestionIdentification(questionId)
				.withAnswer(IntStream.range(0, answerIds.length)
						.mapToObj(index -> new StandardAnswerType()
								.withAnswerIdentification(answerIds[index])
								.withAnswerPosition(index + 1))
						.toList()));
	}

	public static VoteType vote(final String voteId, final String doiId, final BallotType... ballots) {
		return new VoteType()
				.withVoteIdentification(voteId)
				.withDomainOfInfluence(doiId)
				.withBallot(ballots);
	}

	public static ElectionInformationType election(final String electionId, final int minimalCandidateSelection,
			final String... candidateIds) {
		return new ElectionInformationType()
				.withElection(new ElectionType().withElectionIdentification(electionId)
						.withMinimalCandidateSelectionInList(minimalCandidateSelection))
				.withEmptyList(emptyList("EMPTY", "EMPTY-POSITION"))
				.withCandidate(Arrays.stream(candidateIds).map(ConfigurationGenerator::candidate).toList())
				.withList(partyList("LIST", candidateIds));
	}

	public static ElectionInformationType election(final String electionId, final int minimalCandidateSelection, final int numberOfMandates,
			final boolean writeInsAllowed, final String... candidateIds) {
		final ElectionInformationType electionInformation = new ElectionInformationType()
				.withElection(new ElectionType().withElectionIdentification(electionId)
						.withMinimalCandidateSelectionInList(minimalCandidateSelection))
				.withEmptyList(emptyList(electionId + "-EMPTY-LIST",
						IntStream.range(0, numberOfMandates).mapToObj(i -> electionId + "-EP-" + (i + 1)).toArray(String[]::new)))
				.withCandidate(Arrays.stream(candidateIds).map(ConfigurationGenerator::candidate).toList());

		if (writeInsAllowed) {
			return electionInformation.withWriteInPosition(IntStream.range(0, numberOfMandates)
					.mapToObj(i -> new WriteInPositionType()
							.withWriteInPositionIdentification(electionId + "-WP-" + (i+1))
							.withPosition(i))
					.toList());
		}

		return electionInformation;
	}

	public static ElectionInformationType election(final String electionId, final int minimalCandidateSelection, final int numberOfMandates,
			final boolean writeInsAllowed, final ListType... lists) {
		return election(electionId, minimalCandidateSelection, numberOfMandates, writeInsAllowed, Arrays.stream(lists)
				.flatMap(list -> list.getCandidatePosition().stream())
				.map(CandidatePositionType::getCandidateIdentification)
				.distinct()
				.toArray(String[]::new))
				.withList(lists);
	}

	public static ElectionGroupType electionGroup(final String groupId, final String doiId, final ElectionInformationType... elections) {
		return new ElectionGroupType()
				.withElectionGroupIdentification(groupId)
				.withDomainOfInfluence(doiId)
				.withElectionInformation(elections);
	}

	public static ElectionInformationType writeInElection(final String electionId, final String... writeInIds) {
		final ElectionInformationType election = election(electionId, 0);
		election.getElection().setWriteInsAllowed(true);
		return election.withWriteInPosition(IntStream.range(0, writeInIds.length)
				.mapToObj(index -> writeInPosition(writeInIds[index], index + 1))
				.toList());
	}

	public static AuthorizationType authorization(final String authorizationId, final AuthorizationObjectType... authorizationObjects) {
		return new AuthorizationType()
				.withAuthorizationIdentification(authorizationId)
				.withAuthorizationName(authorizationId)
				.withAuthorizationObject(authorizationObjects);
	}

	public static AuthorizationObjectType authorizationObject(final String doiId, final String countingCircleId) {
		return new AuthorizationObjectType()
				.withDomainOfInfluence(new DomainOfInfluenceType().withDomainOfInfluenceIdentification(doiId))
				.withCountingCircle(new CountingCircleType().withCountingCircleIdentification(countingCircleId));
	}

	public static CandidateType candidate(final String candidateId) {
		return new CandidateType()
				.withCandidateIdentification(candidateId)
				.withReferenceOnPosition("1");
	}

	public static CandidateType candidate(final String candidateId, final String familyName) {
		return candidate(candidateId).withFamilyName(familyName);
	}

	public static EmptyListType emptyList(final String listId, final String... emptyPositionIds) {
		return new EmptyListType()
				.withListIdentification(listId)
				.withEmptyPosition(IntStream.range(0, emptyPositionIds.length)
						.mapToObj(index -> new EmptyPositionType()
								.withEmptyPositionIdentification(emptyPositionIds[index])
								.withPositionOnList(index + 1))
						.toList());
	}

	public static ListType partyList(final String listId, final String... candidateIds) {
		return new ListType()
				.withListIdentification(listId)
				.withCandidatePosition(IntStream.range(0, candidateIds.length)
						.mapToObj(index -> new CandidatePositionType()
								.withCandidateListIdentification(listId)
								.withPositionOnList(index + 1)
								.withCandidateReferenceOnPosition("1")
								.withCandidateIdentification(candidateIds[index]))
						.toList());
	}

	public static ListType partyList(final String listId, final int listOrderOfPrecedence, final CandidatePositionType... candidatePositions) {
		return new ListType()
				.withListIdentification(listId)
				.withListOrderOfPrecedence(listOrderOfPrecedence)
				.withCandidatePosition(candidatePositions);
	}

	public static CandidatePositionType candidatePosition(final String listId, final int positionOnList, final String candidateId,
			final String candidateReferenceOnPosition) {
		return new CandidatePositionType()
				.withCandidateListIdentification(listId)
				.withPositionOnList(positionOnList)
				.withCandidateReferenceOnPosition(candidateReferenceOnPosition)
				.withCandidateIdentification(candidateId);
	}

	public static WriteInPositionType writeInPosition(final String writeInId, final int position) {
		return new WriteInPositionType()
				.withWriteInPositionIdentification(writeInId)
				.withPosition(position);
	}

	public static StandardQuestionType standardQuestion(final String questionId, final int questionPosition, final String... answerIds) {
		return new StandardQuestionType()
				.withQuestionIdentification(questionId)
				.withQuestionPosition(questionPosition)
				.withAnswer(IntStream.range(0, answerIds.length)
						.mapToObj(index -> new StandardAnswerType()
								.withAnswerIdentification(answerIds[index])
								.withAnswerPosition(index + 1))
						.toList());
	}

	public static TiebreakAnswerType tieBreakAnswer(final String answerId, final int answerPosition, final String standardQuestionReference) {
		return new TiebreakAnswerType()
				.withAnswerIdentification(answerId)
				.withAnswerPosition(answerPosition)
				.withStandardQuestionReference(standardQuestionReference);
	}

	public static TieBreakQuestionType tieBreakQuestion(final String questionId, final int questionPosition, final TiebreakAnswerType... answers) {
		return new TieBreakQuestionType()
				.withQuestionIdentification(questionId)
				.withQuestionPosition(questionPosition)
				.withAnswer(answers);
	}

	public static BallotType variantBallot(final String ballotId, final List<StandardQuestionType> standardQuestions,
			final List<TieBreakQuestionType> tieBreakQuestions) {
		return new BallotType()
				.withBallotIdentification(ballotId)
				.withVariantBallot(new VariantBallotType()
						.withStandardQuestion(standardQuestions)
						.withTieBreakQuestion(tieBreakQuestions));
	}

	public static AbstentionPositionsType abstentionPositions(final String... abstentionPositionIds) {
		return new AbstentionPositionsType()
				.withAbstentionPosition(IntStream.range(0, abstentionPositionIds.length)
						.mapToObj(index -> new AbstentionPositionType()
								.withAbstentionPositionIdentification(abstentionPositionIds[index])
								.withPosition(index + 1))
						.toList());
	}

	public static PresentationGroupVoteType presentationGroupVote(final String voteId, final AbstentionPositionsType abstentionPositions) {
		return new PresentationGroupVoteType()
				.withVoteIdentification(voteId)
				.withAbstentionPositions(abstentionPositions);
	}

	public static PresentationGroupElectionType presentationGroupElection(final String electionId,
			final AbstentionPositionsType abstentionPositions) {
		return new PresentationGroupElectionType()
				.withElectionIdentification(electionId)
				.withAbstentionPositions(abstentionPositions);
	}

	public static PresentationGroupElectionGroupType presentationGroupElectionGroup(final String groupId,
			final PresentationGroupElectionType... elections) {
		return new PresentationGroupElectionGroupType()
				.withElectionGroupIdentification(groupId)
				.withElections(new PresentationGroupElectionsType().withElection(elections));
	}

	public static PresentationGroupType presentationGroup(final String presentationGroupId, final int position, final boolean abstentionAllowed,
			final List<PresentationGroupVoteType> votes, final List<PresentationGroupElectionGroupType> electionGroups) {
		final PresentationGroupType presentationGroup = new PresentationGroupType()
				.withPresentationGroupIdentification(presentationGroupId)
				.withPosition(position)
				.withAbstentionAllowed(abstentionAllowed);
		if (!votes.isEmpty()) {
			presentationGroup.withVotes(new PresentationGroupVotesType().withVote(votes));
		}
		if (!electionGroups.isEmpty()) {
			presentationGroup.withElectionGroups(new PresentationGroupElectionGroupsType().withElectionGroup(electionGroups));
		}
		return presentationGroup;
	}

	public static PresentationGroupsType presentationGroups(final PresentationGroupType... presentationGroups) {
		return new PresentationGroupsType().withPresentationGroup(presentationGroups);
	}
}
