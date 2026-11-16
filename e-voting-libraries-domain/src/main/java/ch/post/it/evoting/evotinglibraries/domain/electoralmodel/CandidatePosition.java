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

public record CandidatePosition(String candidateListIdentification, int positionOnList, String candidateReferenceOnPosition, String candidateIdentification) {

	public CandidatePosition {
		validateXsToken(candidateListIdentification);
		checkArgument(positionOnList >= 0, "The position on list must be positive.");
		if (candidateReferenceOnPosition != null) {
			validateNonBlankUCS(candidateReferenceOnPosition);
		}
		validateXsToken(candidateIdentification);
	}

	public CandidatePosition(final String candidateListIdentification, final int positionOnList, final String candidateIdentification) {
		this(candidateListIdentification, positionOnList, null, candidateIdentification);
	}
}
