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
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateTypeOfElection;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({ "electionIdentification", "typeOfElection", "electionDescription", "electionRulesExplanation", "electionPosition",
		"numberOfMandates", "writeInsAllowed", "candidateAccumulation", "minimalCandidateSelectionInList", "referencedElectionsInformation" })
public record Election(String electionIdentification,
                       int typeOfElection,
                       ImmutableMap<Language, String> electionDescription,
                       ImmutableMap<Language, String> electionRulesExplanation,
                       int electionPosition,
                       int numberOfMandates,
                       boolean writeInsAllowed,
                       int candidateAccumulation,
                       int minimalCandidateSelectionInList,
                       @JsonInclude(JsonInclude.Include.NON_EMPTY)
					   ImmutableList<ReferencedElectionInformation> referencedElectionsInformation) {

	public Election {
		validateXsToken(electionIdentification);
		validateTypeOfElection(typeOfElection);
		validateLanguageMap(electionDescription);
		if (electionRulesExplanation != null) {
			validateLanguageMap(electionRulesExplanation);
		}
		checkArgument(electionPosition >= 0, "The election position must be positive.");
		checkArgument(numberOfMandates > 0, "The number of mandates must be strictly positive.");
		checkArgument(candidateAccumulation >= 0, "The candidate accumulation must be positive.");
		checkArgument(minimalCandidateSelectionInList >= 0, "The minimal candidate selection in list must be positive.");
	}
}
