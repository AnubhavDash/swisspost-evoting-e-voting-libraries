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
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotBoxType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotVoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.CountingCircleType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.DomainOfInfluenceType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.Results;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.VoteType;

public interface HashableResultsFactory {
	static Hashable fromResults(final Results results) {
		return HashableList.of(
				HashableString.from(results.getContestIdentification()),
				HashableBigInteger.from(results.getCastBallots()),
				HashableResultsFactory.fromBallotBoxes(results.getBallotsBox())
		);
	}

	private static Hashable fromBallotBoxes(final List<BallotBoxType> ballotBoxes) {
		return ballotBoxes.stream().map(HashableResultsFactory::fromBallotBox).collect(HashableList.toHashableList());
	}

	private static Hashable fromBallotBox(final BallotBoxType ballotBox) {
		return HashableList.of(
				HashableString.from(ballotBox.getBallotBoxIdentification()),
				HashableResultsFactory.fromCountingCircles(ballotBox.getCountingCircle())
		);
	}

	private static Hashable fromCountingCircles(final List<CountingCircleType> countingCircles) {
		return countingCircles.stream().map(HashableResultsFactory::fromCountingCircle).collect(HashableList.toHashableList());
	}

	private static Hashable fromCountingCircle(final CountingCircleType countingCircle) {
		return HashableList.of(
				HashableString.from(countingCircle.getCountingCircleIdentification()),
				HashableResultsFactory.fromDomainsOfInfluence(countingCircle.getDomainOfInfluence())
		);
	}

	private static Hashable fromDomainsOfInfluence(final List<DomainOfInfluenceType> domainsOfInfluence) {
		return domainsOfInfluence.stream().map(HashableResultsFactory::fromDomainOfInfluence).collect(HashableList.toHashableList());
	}

	private static Hashable fromDomainOfInfluence(final DomainOfInfluenceType domainOfInfluence) {
		return HashableList.of(
				HashableString.from(domainOfInfluence.getDomainOfInfluenceIdentification()),
				HashableUtils.fromNullableCollection(domainOfInfluence.getVote(), "vote", HashableResultsFactory::fromVotes),
				HashableUtils.fromNullableCollection(domainOfInfluence.getElectionGroup(), "electionGroup", HashableResultsFactory::fromElectionGroups)
		);
	}

	private static Hashable fromVotes(final List<VoteType> votes) {
		return votes.stream().map(HashableResultsFactory::fromVote).collect(HashableList.toHashableList());
	}

	private static Hashable fromVote(final VoteType vote) {
		return HashableList.of(
				HashableString.from(vote.getVoteIdentification()),
				HashableUtils.fromNullableCollection(vote.getBallot(), "ballot", HashableResultsFactory::fromBallotVotes)
		);
	}

	private static Hashable fromElectionGroups(final List<ElectionGroupType> electionGroups) {
		return electionGroups.stream().map(HashableResultsFactory::fromElectionGroup).collect(HashableList.toHashableList());
	}

	private static Hashable fromElectionGroup(final ElectionGroupType electionGroup) {
		return HashableList.of(
				HashableString.from(electionGroup.getElectionGroupIdentification()),
				HashableUtils.fromNullableCollection(electionGroup.getBallot(), "ballot", HashableResultsFactory::fromBallot)
		);
	}

	private static Hashable fromBallot(final List<BallotElectionGroupType> ballot) {
		return ballot.stream().map(HashableResultsFactory::fromBallotElectionGroup).collect(HashableList.toHashableList());
	}

	private static Hashable fromBallotVotes(final List<BallotVoteType> ballots) {
		return ballots.stream().map(HashableResultsFactory::fromBallotVote).collect(HashableList.toHashableList());
	}

	private static Hashable fromBallotVote(final BallotVoteType ballot) {
		return ballot.getChosenAnswerIdentification().stream().collect(HashableUtils.stringsToHashableList());
	}

	private static Hashable fromBallotElectionGroup(final BallotElectionGroupType ballotElectionGroup) {
		return ballotElectionGroup.getBallotElection().stream().map(HashableResultsFactory::fromBallotElection).collect(HashableList.toHashableList());
	}

	private static Hashable fromBallotElection(final BallotElectionType ballotElection) {
		return HashableList.of(
				HashableString.from(ballotElection.getElectionIdentification()),
				HashableUtils.fromNullableString(ballotElection.getChosenListIdentification(), "chosenListIdentification"),
				HashableUtils.fromNullableCollection(ballotElection.getChosenCandidateListIdentification(), "chosenCandidateListIdentification",
						list -> list.stream().collect(HashableUtils.stringsToHashableList())),
				HashableUtils.fromNullableCollection(ballotElection.getChosenCandidateIdentification(), "chosenCandidateIdentification",
						list -> list.stream().collect(HashableUtils.stringsToHashableList())),
				HashableUtils.fromNullableCollection(ballotElection.getChosenWriteInsCandidateValue(), "chosenWriteInsCandidateValue",
						list -> list.stream().collect(HashableUtils.stringsToHashableList()))
		);
	}

}

