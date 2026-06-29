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
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateTypeOfListUnion;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({ "listUnionIdentification", "listUnionDescription", "listUnionType", "referencedList" })
public record ListUnion(String listUnionIdentification,
                        ImmutableMap<Language, String> listUnionDescription,
                        int listUnionType,
                        ImmutableList<String> referencedList) {

	public ListUnion {
		validateXsToken(listUnionIdentification);
		validateTypeOfListUnion(listUnionType);
		validateLanguageMap(listUnionDescription);
		checkNotNull(referencedList).forEach(Validations::validateXsToken);
	}
}
