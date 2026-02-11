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

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

@JsonPropertyOrder({"ballotIdentification", "ballotPosition", "standardQuestions", "tieBreakQuestions"})
public final class VariantBallot extends Ballot {

	private final ImmutableList<StandardQuestion> standardQuestions;
	private final ImmutableList<TieBreakQuestion> tieBreakQuestions;

	@JsonCreator
	public VariantBallot(
			@JsonProperty(value = "ballotIdentification", required = true)
			final String ballotIdentification,
			@JsonProperty(value = "ballotPosition", required = true)
			final int ballotPosition,
			@JsonProperty(value = "standardQuestions", required = true)
			final ImmutableList<StandardQuestion> standardQuestions,
			@JsonProperty(value = "tieBreakQuestions", required = true)
			final ImmutableList<TieBreakQuestion> tieBreakQuestions) {
		super(ballotIdentification, ballotPosition);
		this.standardQuestions = checkNotNull(standardQuestions);
		this.tieBreakQuestions = checkNotNull(tieBreakQuestions);

		checkArgument(standardQuestions.size() >= 2, "There must be at least two standard questions.");
	}

	public ImmutableList<StandardQuestion> getStandardQuestions() {
		return standardQuestions;
	}

	public ImmutableList<TieBreakQuestion> getTieBreakQuestions() {
		return tieBreakQuestions;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		if (!super.equals(o)) {
			return false;
		}
		final VariantBallot that = (VariantBallot) o;
		return Objects.equals(standardQuestions, that.standardQuestions) && Objects.equals(tieBreakQuestions, that.tieBreakQuestions);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), standardQuestions, tieBreakQuestions);
	}

}
