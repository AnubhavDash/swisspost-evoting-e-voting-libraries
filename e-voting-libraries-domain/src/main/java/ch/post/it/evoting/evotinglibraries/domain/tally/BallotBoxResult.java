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

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record BallotBoxResult(String ballotBoxId, String description, int numberOfEligibleVoters, int numberOfVotes, ImmutableMap<String, Integer> votesResults,
							  ImmutableMap<String, Integer> electionsResults, ImmutableMap<String, ImmutableList<String>> writeInsResults) {

	public BallotBoxResult {
		validateUUID(ballotBoxId);
		checkNotNull(description);
		checkArgument(numberOfEligibleVoters > 0);
		checkArgument(numberOfVotes >= 0);
		checkNotNull(votesResults);
		checkNotNull(electionsResults);
		checkNotNull(writeInsResults);
	}
}
