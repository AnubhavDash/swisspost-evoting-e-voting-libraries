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
package ch.post.it.evoting.evotinglibraries.domain.electoralmodel;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

@JsonPropertyOrder({"election", "candidates", "lists", "emptyList", "writeInPositions"})
public record ElectionInformation(Election election,
								  ImmutableList<Candidate> candidates,
								  ImmutableList<ch.post.it.evoting.evotinglibraries.domain.electoralmodel.List> lists,
								  EmptyList emptyList,
								  ImmutableList<WriteInPosition> writeInPositions,
								  ImmutableList<String> implicitWriteInCandidates) {

	public ElectionInformation(
			final Election election,
			final ImmutableList<Candidate> candidates,
			final ImmutableList<List> lists, final EmptyList emptyList,
			final ImmutableList<WriteInPosition> writeInPositions,
			final ImmutableList<String> implicitWriteInCandidates) {
		this.election = checkNotNull(election);
		this.candidates = checkNotNull(candidates);
		this.lists = lists != null ? lists : ImmutableList.emptyList();
		this.emptyList = checkNotNull(emptyList);
		this.writeInPositions = writeInPositions != null ? writeInPositions : ImmutableList.emptyList();
		this.implicitWriteInCandidates = implicitWriteInCandidates != null ? implicitWriteInCandidates : ImmutableList.emptyList();

		checkArgument(emptyList.emptyPositions().size() == election.numberOfMandates(),
				"There must be as many empty positions as number of mandates.");

		if (election().writeInsAllowed()) {
			checkArgument(writeInPositions != null && !writeInPositions().isEmpty(),
					"The election must have write-in positions since it allows write-ins.");
			checkArgument(writeInPositions.size() == election.numberOfMandates(),
					"The size of the write-in positions list must be equal to the number of mandates.");
		} else {
			checkArgument(writeInPositions == null || writeInPositions().isEmpty(),
					"The election cannot have write-in positions when write-ins are not allowed.");
			checkArgument(implicitWriteInCandidates == null || implicitWriteInCandidates().isEmpty(), "The election cannot have implicit write-in candidates when write-ins are not allowed.");
		}
	}
}
