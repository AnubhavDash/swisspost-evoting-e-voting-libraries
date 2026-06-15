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

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

@JsonPropertyOrder({ "presentationGroupIdentification", "presentationGroupDescriptions", "position", "abstentionAllowed", "votesTexts",
		"electionsTexts" })
public record PresentationGroup(String presentationGroupIdentification, ImmutableMap<Language, String> presentationGroupDescriptions, int position,
                                boolean abstentionAllowed, ImmutableList<VoteTexts> votesTexts, ImmutableList<ElectionTexts> electionsTexts) {

	public PresentationGroup {
		validateXsToken(presentationGroupIdentification);
		checkArgument(!presentationGroupIdentification.isBlank(), "The presentation group identification cannot be bank.");
		validateLanguageMap(presentationGroupDescriptions);
		checkArgument(position > 0, "The position must be a positive. [position: {}]", position);
		checkNotNull(votesTexts);
		checkNotNull(electionsTexts);
		checkArgument(!votesTexts.isEmpty() || !electionsTexts.isEmpty(), "There must be at least one votes texts or elections texts.");
	}

}