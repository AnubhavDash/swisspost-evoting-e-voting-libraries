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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Represents a {@link PrimesMappingTableEntry} without the encoding voting option.
 *
 * @param actualVotingOption     v<sub>i</sub>, the actual voting option. Must be non-null.
 * @param semanticInformation    &#963;<sub>i</sub>, the semantic information related to the voting option. Must be non-null, not blank and a valid
 *                               semantic information.
 * @param correctnessInformation &#964;<sub>i</sub>, the correctness information related to the voting option. Must be non-null, not blank and a valid
 *                               correctness information.
 */
public record PartialPrimesMappingTableEntry(ActualVotingOption actualVotingOption, SemanticInformation semanticInformation,
											 CorrectnessInformation correctnessInformation) {

	public PartialPrimesMappingTableEntry {
		checkNotNull(actualVotingOption);
		checkNotNull(semanticInformation);
		checkNotNull(correctnessInformation);
	}
}
