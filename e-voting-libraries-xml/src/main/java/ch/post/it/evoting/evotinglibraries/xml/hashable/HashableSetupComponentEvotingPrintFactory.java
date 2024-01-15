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
package ch.post.it.evoting.evotinglibraries.xml.hashable;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.AnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.CandidateListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.QuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.VoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.VotingCardList;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.VotingCardType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.WriteInCandidateType;

public interface HashableSetupComponentEvotingPrintFactory {
	static Hashable fromVotingCardList(final VotingCardList votingCardList) {
		return HashableList.of(
				HashableSetupComponentEvotingPrintFactory.fromContest(votingCardList.getContest())
		);
	}

	private static Hashable fromContest(final ContestType contest) {
		return HashableList.of(
				HashableString.from(contest.getContestIdentification()),
				HashableUtils.fromNullableCollection(contest.getVotingCard(), "votingCard",
						HashableSetupComponentEvotingPrintFactory::fromVotingCards)
		);
	}

	private static Hashable fromVotingCards(final List<VotingCardType> votingCards) {
		return votingCards.stream().map(HashableSetupComponentEvotingPrintFactory::fromVotingCard).collect(HashableList.toHashableList());
	}

	private static Hashable fromVotingCard(final VotingCardType votingCard) {
		return HashableList.of(
				HashableString.from(votingCard.getVoterIdentification()),
				HashableString.from(votingCard.getVotingCardId()),
				HashableString.from(votingCard.getStartVotingKey()),
				HashableString.from(votingCard.getBallotCastingKey()),
				HashableString.from(votingCard.getVoteCastReturnCode()),
				HashableUtils.fromNullableCollection(votingCard.getElection(), "election", HashableSetupComponentEvotingPrintFactory::fromElections),
				HashableUtils.fromNullableCollection(votingCard.getVote(), "vote", HashableSetupComponentEvotingPrintFactory::fromVotes)
		);
	}

	private static Hashable fromVotes(final List<VoteType> votes) {
		return votes.stream().map(HashableSetupComponentEvotingPrintFactory::fromVote).collect(HashableList.toHashableList());
	}

	private static Hashable fromVote(final VoteType vote) {
		return HashableList.of(
				HashableString.from(vote.getVoteIdentification()),
				HashableSetupComponentEvotingPrintFactory.fromQuestions(vote.getQuestion())
		);
	}

	private static Hashable fromQuestions(final List<QuestionType> ballots) {
		return ballots.stream().map(HashableSetupComponentEvotingPrintFactory::fromQuestion).collect(HashableList.toHashableList());
	}

	private static Hashable fromQuestion(final QuestionType question) {
		return HashableList.of(
				HashableString.from(question.getQuestionIdentification()),
				HashableSetupComponentEvotingPrintFactory.fromAnswers(question.getAnswer())
		);
	}

	private static Hashable fromAnswers(final List<AnswerType> answers) {
		return answers.stream().map(HashableSetupComponentEvotingPrintFactory::fromAnswer).collect(HashableList.toHashableList());
	}

	private static Hashable fromAnswer(final AnswerType answer) {
		return HashableList.of(
				HashableString.from(answer.getAnswerIdentification()),
				HashableString.from(answer.getChoiceReturnCode())
		);
	}

	private static Hashable fromElections(final List<ElectionType> elections) {
		return elections.stream().map(HashableSetupComponentEvotingPrintFactory::fromElection).collect(HashableList.toHashableList());
	}

	private static Hashable fromElection(final ElectionType election) {
		return HashableList.of(
				HashableString.from(election.getElectionIdentification()),
				HashableUtils.fromNullableCollection(election.getList(), "list", HashableSetupComponentEvotingPrintFactory::fromLists),
				HashableUtils.fromNullableCollection(election.getCandidate(), "candidate", HashableSetupComponentEvotingPrintFactory::fromCandidates),
				HashableUtils.fromNullableCollection(election.getWriteInCandidate(), "writeInCandidate",
						HashableSetupComponentEvotingPrintFactory::fromWriteInCandidates)
		);
	}

	private static Hashable fromWriteInCandidates(final List<WriteInCandidateType> writeInCandidates) {
		return writeInCandidates.stream().map(HashableSetupComponentEvotingPrintFactory::fromWriteInCandidate)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromWriteInCandidate(final WriteInCandidateType writeInCandidateType) {
		return HashableList.of(
				HashableString.from(writeInCandidateType.getWriteInCandidateIdentification()),
				HashableString.from(writeInCandidateType.getChoiceReturnCode())
		);
	}

	private static Hashable fromLists(final List<ListType> lists) {
		return lists.stream().map(HashableSetupComponentEvotingPrintFactory::fromList).collect(HashableList.toHashableList());
	}

	private static Hashable fromList(final ListType list) {
		return HashableList.of(
				HashableString.from(list.getListIdentification()),
				HashableUtils.fromNullableString(list.getChoiceReturnCode(), "choiceReturnCode"),
				HashableUtils.fromNullableCollection(list.getCandidate(), "candidate", HashableSetupComponentEvotingPrintFactory::fromCandidateLists)
		);
	}

	private static Hashable fromCandidates(final List<CandidateType> candidates) {
		return candidates.stream().map(HashableSetupComponentEvotingPrintFactory::fromCandidate).collect(HashableList.toHashableList());
	}

	private static Hashable fromCandidate(final CandidateType candidate) {
		return HashableList.of(
				HashableString.from(candidate.getCandidateIdentification()),
				candidate.getChoiceReturnCode().stream().collect(HashableUtils.stringsToHashableList())
		);
	}

	private static Hashable fromCandidateLists(final List<CandidateListType> candidateLists) {
		return candidateLists.stream().map(HashableSetupComponentEvotingPrintFactory::fromCandidateList).collect(HashableList.toHashableList());
	}

	private static Hashable fromCandidateList(final CandidateListType candidateList) {
		return HashableList.of(
				HashableString.from(candidateList.getCandidateListIdentification()),
				candidateList.getChoiceReturnCode().stream().collect(HashableUtils.stringsToHashableList())
		);
	}

}

