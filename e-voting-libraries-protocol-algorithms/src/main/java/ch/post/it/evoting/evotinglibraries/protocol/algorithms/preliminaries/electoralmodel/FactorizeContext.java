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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

/**
 * Regroups the context values needed by the Factorize algorithm.
 *
 * <ul>
 *     <li>(p, q, g), the encryption group. Not null.</li>
 *     <li>p&#771;, the encoded voting options. Not null.</li>
 *     <li>&psi;, the number of selections. In range [1, &psi;<sub>sup</sub>].</li>
 * </ul>
 */
public record FactorizeContext(GqGroup encryptionGroup, GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions, int numberOfSelections) {

	public FactorizeContext {
		checkNotNull(encryptionGroup);
		checkNotNull(encodedVotingOptions);

		checkArgument(!encodedVotingOptions.isEmpty(), "There must be at least one encoded voting option.");
		checkArgument(hasNoDuplicates(encodedVotingOptions), "The encoded voting options must not contain duplicates.");

		checkArgument(encodedVotingOptions.getGroup().equals(encryptionGroup),
				"The encoded voting options' group must be the same as the encryption group.");

		checkArgument(numberOfSelections >= 1, "The number of selections must be strictly positive.");
		checkArgument(numberOfSelections <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS,
				"The number of selections must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				numberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
	}
}
