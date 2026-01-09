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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.evotinglibraries.domain.validations.ActualVotingOptionsValidation.validate;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVectorElement;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.validations.CorrectnessInformationValidation;
import ch.post.it.evoting.evotinglibraries.domain.validations.SemanticInformationValidation;

/**
 * Represents an entry, say the i-th entry, of the primes mapping table - pTable.
 *
 * @param actualVotingOption     v<sub>i</sub>, the actual voting option. Must be non-null. It must not be blank and its length must be at most
 *                               {@value ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants#MAXIMUM_ACTUAL_VOTING_OPTION_LENGTH}.
 * @param encodedVotingOption    p&#771;<sub>i</sub>, the encoded voting option. Must be non-null.
 * @param semanticInformation    &#963;<sub>i</sub>, the semantic information related to the voting option. Must be non-null. It must not be blank.
 * @param correctnessInformation &#964;<sub>i</sub>, the correctness information related to the voting option. Must be non-null and a valid
 *                               combination of xml xs:token.
 */
@JsonPropertyOrder({"actualVotingOption", "encodedVotingOption", "semanticInformation", "correctnessInformation"})
public record PrimesMappingTableEntry(String actualVotingOption, PrimeGqElement encodedVotingOption, String semanticInformation,
									  String correctnessInformation) implements GroupVectorElement<GqGroup>, HashableList {

	public PrimesMappingTableEntry {
		validate(actualVotingOption);
		checkNotNull(encodedVotingOption);
		SemanticInformationValidation.validate(semanticInformation);
		CorrectnessInformationValidation.validate(correctnessInformation);
	}

	@JsonIgnore
	@Override
	public GqGroup getGroup() {
		return encodedVotingOption.getGroup();
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(actualVotingOption),
				HashableBigInteger.from(encodedVotingOption.getValue()),
				HashableString.from(semanticInformation),
				HashableString.from(correctnessInformation));
	}
}
