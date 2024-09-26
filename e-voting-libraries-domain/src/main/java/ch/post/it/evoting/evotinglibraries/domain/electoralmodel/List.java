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
package ch.post.it.evoting.evotinglibraries.domain.electoralmodel;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateLanguageMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record List(String listIdentification, Map<Language, String> listDescription, int listOrderOfPrecedence,
				   java.util.List<CandidatePosition> candidatePositions, Map<Language, String> displayListLine1,
				   Map<Language, String> displayListLine2, Map<Language, String> displayListLine3,
				   Map<Language, String> displayListLine4, Map<Language, String> displayListLine5) {

	public List {
		validateXsToken(listIdentification);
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
