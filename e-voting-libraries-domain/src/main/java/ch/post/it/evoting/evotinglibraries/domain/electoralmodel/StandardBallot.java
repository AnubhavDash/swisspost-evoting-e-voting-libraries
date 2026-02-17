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

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

@JsonPropertyOrder({"ballotIdentification", "ballotPosition", "questionIdentification", "questionNumber", "ballotQuestion", "answers"})
public final class StandardBallot extends Ballot {

	private final String questionIdentification;
	private final String questionNumber;
	private final BallotQuestion ballotQuestion;
	private final ImmutableList<StandardAnswer> answers;

	@JsonCreator
	public StandardBallot(
			@JsonProperty(value = "ballotIdentification", required = true)
			final String ballotIdentification,
			@JsonProperty(value = "ballotPosition", required = true)
			final int ballotPosition,
			@JsonProperty(value = "questionIdentification", required = true)
			final String questionIdentification,
			@JsonProperty(value = "questionNumber", required = true)
			final String questionNumber,
			@JsonProperty(value = "ballotQuestion", required = true)
			final BallotQuestion ballotQuestion,
			@JsonProperty(value = "answers", required = true)
			final ImmutableList<StandardAnswer> answers) {
		super(ballotIdentification, ballotPosition);
		this.questionIdentification = validateXsToken(questionIdentification);
		this.questionNumber = validateNonBlankUCS(questionNumber);
		this.ballotQuestion = checkNotNull(ballotQuestion);
		this.answers = checkNotNull(answers);

		checkArgument(!answers.isEmpty(), "There must be at least one answer.");
	}

	public String getQuestionIdentification() {
		return questionIdentification;
	}

	public String getQuestionNumber() {
		return questionNumber;
	}

	public BallotQuestion getBallotQuestion() {
		return ballotQuestion;
	}

	public ImmutableList<StandardAnswer> getAnswers() {
		return answers;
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
		final StandardBallot that = (StandardBallot) o;
		return Objects.equals(questionIdentification, that.questionIdentification) && Objects.equals(questionNumber,
				that.questionNumber) && Objects.equals(ballotQuestion, that.ballotQuestion) && Objects.equals(answers, that.answers);
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), questionIdentification, questionNumber, ballotQuestion, answers);
	}
}
