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

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateLanguageMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({ "listIdentification", "listIndentureNumber", "listDescription", "listOrderOfPrecedence", "candidatePositions",
		"displayListLine1", "displayListLine2", "displayListLine3", "displayListLine4", "displayListLine5" })
public record List(String listIdentification, String listIndentureNumber, ImmutableMap<Language, String> listDescription, int listOrderOfPrecedence,
				   ImmutableList<CandidatePosition> candidatePositions, ImmutableMap<Language, String> displayListLine1,
				   ImmutableMap<Language, String> displayListLine2, ImmutableMap<Language, String> displayListLine3,
				   ImmutableMap<Language, String> displayListLine4, ImmutableMap<Language, String> displayListLine5) {

	public List {
		validateXsToken(listIdentification);
		validateXsToken(listIndentureNumber);
		validateLanguageMap(listDescription);
		checkArgument(listOrderOfPrecedence >= 0, "The list order of precedence must be positive.");
		checkNotNull(candidatePositions);
		checkArgument(!candidatePositions.isEmpty(), "There must be at least one candidate position.");
		validateLanguageMap(displayListLine1);
		if (displayListLine2 != null) {
			validateLanguageMap(displayListLine2);
		}
		if (displayListLine3 != null) {
			validateLanguageMap(displayListLine3);
		}
		if (displayListLine4 != null) {
			validateLanguageMap(displayListLine4);
		}
		if (displayListLine5 != null) {
			validateLanguageMap(displayListLine5);
		}
	}
}
