/*
 * (c) Copyright 2025 Swiss Post Ltd.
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

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({ "ballotBoxId", "description", "numberOfEligibleVoters", "numberOfVotes", "voteTexts", "votesResults", "electionTexts",
		"electionsResults", "writeInsResults" })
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
