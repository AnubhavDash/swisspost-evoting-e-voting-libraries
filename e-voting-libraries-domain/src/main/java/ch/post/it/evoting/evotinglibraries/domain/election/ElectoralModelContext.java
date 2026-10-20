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

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Represents the electoral model context &Lambda; = (&psi;, DoI, pg, ag).
 *
 * @param numberOfSelectionsVector &psi; = (&psi;<sub>0</sub>, ..., &psi;<sub>t-1</sub>), the number of selections vector. Must be non-null.
 * @param domainsOfInfluence       DoI = (DoI<sub>0</sub>, ..., DoI<sub>k-1</sub>), the domains of influence. Must be non-null, non-empty, contain
 *                                 valid xs:tokens and have no duplicates.
 * @param presentationGroupsVector pg = (pg<sub>0</sub>, ..., pg<sub>t-1</sub>), the presentation groups vector. Must be non-null.
 * @param abstentionGroupsVector   ag = (ag<sub>0</sub>, ..., ag<sub>&eta;-1</sub>), the abstention groups vector. Must be non-null.
 */
@JsonPropertyOrder({ "numberOfSelectionsVector", "domainsOfInfluence", "presentationGroupsVector", "abstentionGroupsVector" })
public record ElectoralModelContext(NumberOfSelectionsVector numberOfSelectionsVector,
									ImmutableList<String> domainsOfInfluence,
									PresentationGroupsVector presentationGroupsVector,
									AbstentionGroupsVector abstentionGroupsVector) implements HashableList {

	/**
	 * @throws NullPointerException      if any parameter is {@code null}.
	 * @throws FailedValidationException if any domain of influence is not a valid xs:token.
	 * @throws IllegalArgumentException  if
	 *                                   <ul>
	 *                                       <li>the size of the number of selections vector and the size of the presentation groups vector are not equal.</li>
	 *                                       <li>the size of the domains of influence vector should be smaller or equal to the size of the number of selections vector.</li>
	 *                                       <li>the domains of influence vector is empty.</li>
	 *                                       <li>the domains of influence vector contains duplicates.</li>
	 *                                       <li>the last element of the presentation groups vector is not equal to the size of the abstention groups vector.</li>
	 *                                   </ul>
	 */
	public ElectoralModelContext {
		checkNotNull(numberOfSelectionsVector);
		checkNotNull(domainsOfInfluence);
		checkNotNull(presentationGroupsVector);
		checkNotNull(abstentionGroupsVector);

		domainsOfInfluence.stream().forEach(Validations::validateXsToken);

		final int t = numberOfSelectionsVector.size();
		checkArgument(t == presentationGroupsVector.size(),
				"The size of the number of selections vector and the size of the presentation groups vector must be equal. [numberOfSelectionsVectorSize: %s, presentationGroupsVectorSize: %s]",
				t, presentationGroupsVector.size());
		checkArgument(domainsOfInfluence.size() <= t,
				"The size of the domains of influence must be smaller or equal to t. [domainsOfInfluenceSize: %s, t: %s].",
				domainsOfInfluence.size(), t);
		checkArgument(!domainsOfInfluence.isEmpty(), "The domains of influence must not be empty.");
		checkArgument(hasNoDuplicates(domainsOfInfluence), "The domains of influence must not contain duplicates. [domainsOfInfluence: %s]",
				domainsOfInfluence);

		final int eta = abstentionGroupsVector.size();
		checkArgument(eta - 1 == presentationGroupsVector.values().getLast(),
				"The last element of the presentation groups vector must be equal to the size of the abstention groups vector - 1. [presentationGroupsLastElement: %s, abstentionGroupsVectorSize - 1: %s]",
				presentationGroupsVector.values().getLast(), eta - 1);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				numberOfSelectionsVector,
				domainsOfInfluence.stream()
						.map(HashableString::from)
						.collect(HashableList.toHashableList()),
				presentationGroupsVector,
				abstentionGroupsVector
		);
	}
}
