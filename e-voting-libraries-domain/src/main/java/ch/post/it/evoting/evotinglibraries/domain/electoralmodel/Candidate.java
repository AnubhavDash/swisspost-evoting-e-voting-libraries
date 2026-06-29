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
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({ "candidateIdentification", "familyName", "callName", "position", "eligibility", "displayCandidateLine1", "displayCandidateLine2", "displayCandidateLine3",
		"displayCandidateLine4", "displayCandidateLine5" })
public record Candidate(String candidateIdentification,
						String familyName,
						String callName,
						Integer position,
						Eligibility eligibility,
						ImmutableMap<Language, String> displayCandidateLine1,
						ImmutableMap<Language, String> displayCandidateLine2, ImmutableMap<Language, String> displayCandidateLine3,
						ImmutableMap<Language, String> displayCandidateLine4, ImmutableMap<Language, String> displayCandidateLine5) {

	public Candidate {
		validateXsToken(candidateIdentification);
		validateNonBlankUCS(familyName);
		validateNonBlankUCS(callName);
		checkArgument(position == null || position >= 0, "The position must be positive.");
		checkNotNull(eligibility);
		validateLanguageMap(displayCandidateLine1);
		validateLanguageMap(displayCandidateLine2);
		if (displayCandidateLine3 != null) {
			validateLanguageMap(displayCandidateLine3);
		}
		if (displayCandidateLine4 != null) {
			validateLanguageMap(displayCandidateLine4);
		}
		if (displayCandidateLine5 != null) {
			validateLanguageMap(displayCandidateLine5);
		}
	}
}
