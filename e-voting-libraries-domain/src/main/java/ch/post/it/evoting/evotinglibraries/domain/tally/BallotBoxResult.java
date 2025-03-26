/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.evotinglibraries.domain.tally;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record BallotBoxResult(String ballotBoxId, String description, int numberOfEligibleVoters, int numberOfVotes,
							  ImmutableList<VoteTexts> voteTexts, ImmutableMap<String, Integer> votesResults,
							  ImmutableList<ElectionTexts> electionTexts, ImmutableMap<String, Integer> electionsResults,
							  ImmutableMap<String, ImmutableList<String>> writeInsResults) {

	public BallotBoxResult {
		validateUUID(ballotBoxId);
		checkNotNull(description);
		checkArgument(numberOfEligibleVoters > 0);
		checkArgument(numberOfVotes >= 0);
		checkNotNull(voteTexts);
		checkNotNull(votesResults);
		checkNotNull(electionTexts);
		checkNotNull(electionsResults);
		checkNotNull(writeInsResults);
	}
}
