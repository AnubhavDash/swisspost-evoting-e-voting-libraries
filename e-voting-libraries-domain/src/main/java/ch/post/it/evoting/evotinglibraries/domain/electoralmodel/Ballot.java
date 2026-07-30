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
package ch.post.it.evoting.evotinglibraries.domain.electoralmodel;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.DEDUCTION)
@JsonSubTypes({ @JsonSubTypes.Type(StandardBallot.class), @JsonSubTypes.Type(VariantBallot.class) })
public abstract sealed class Ballot permits StandardBallot, VariantBallot {

	private final String ballotIdentification;
	private final int ballotPosition;

	protected Ballot(final String ballotIdentification, final int ballotPosition) {
		this.ballotIdentification = validateXsToken(ballotIdentification);
		this.ballotPosition = ballotPosition;

		checkArgument(ballotPosition >= 0, "The ballot position must be positive.");
	}

	public int getBallotPosition() {
		return ballotPosition;
	}

	public String getBallotIdentification() {
		return ballotIdentification;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final Ballot ballot = (Ballot) o;
		return ballotPosition == ballot.ballotPosition && Objects.equals(ballotIdentification, ballot.ballotIdentification);
	}

	@Override
	public int hashCode() {
		return Objects.hash(ballotIdentification, ballotPosition);
	}
}
