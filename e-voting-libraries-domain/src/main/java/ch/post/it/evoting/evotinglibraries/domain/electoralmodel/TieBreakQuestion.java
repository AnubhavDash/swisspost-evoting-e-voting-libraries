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

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

@JsonPropertyOrder({"questionIdentification", "questionPosition", "questionNumber", "ballotQuestion", "answers"})
public record TieBreakQuestion(String questionIdentification, int questionPosition, String questionNumber, BallotQuestion ballotQuestion,
							   ImmutableList<TieBreakAnswer> answers) {

	public TieBreakQuestion {
		validateXsToken(questionIdentification);
		checkArgument(questionPosition >= 0, "The question position must be positive.");
		validateNonBlankUCS(questionNumber);
		checkNotNull(ballotQuestion);
		checkNotNull(answers);
		checkArgument(!answers.isEmpty(), "There must be at least one answer.");
	}
}
