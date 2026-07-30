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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

/**
 * Regroups the context values needed by the DecodeWriteIns algorithm.
 * <ul>
 *     <li>p&#771;<sub>w</sub>, the encoded write-in voting options. Not-null.</li>
 *     <li>&psi;, the number of allowed selections for this specific ballot box. In range [1, &psi;<sub>sup</sub>].</li>
 *     <li>&delta;, the number of allowed write-ins + 1 for this specific ballot box. In range [1, &delta;<sub>sup</sub>].</li>
 * </ul>
 */
public record DecodeWriteInsContext(GroupVector<PrimeGqElement, GqGroup> encodedWriteInVotingOptions, int numberOfSelections,
									int numberOfWriteInsPlusOne) {

	public DecodeWriteInsContext {
		checkNotNull(encodedWriteInVotingOptions);

		checkArgument(numberOfSelections > 0, "The number of selections must be strictly positive.");
		checkArgument(numberOfSelections <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS,
				"The number of selections must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				numberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		checkArgument(numberOfWriteInsPlusOne > 0, "The number of write-ins + 1 must be strictly positive.");
		checkArgument(numberOfWriteInsPlusOne <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1,
				"The number of write-ins + 1 must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				numberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);

		checkArgument(numberOfWriteInsPlusOne - 1 <= numberOfSelections, "delta - 1 must be smaller or equal to psi. [delta: %s, psi: %s]",
				numberOfWriteInsPlusOne, numberOfSelections);

		checkArgument(encodedWriteInVotingOptions.size() == numberOfWriteInsPlusOne - 1,
				"The number of encoded write-in voting options must be equal to the number of write-ins. [p_w_tilde_size: %s, delta - 1: %s]",
				encodedWriteInVotingOptions.size(), numberOfWriteInsPlusOne - 1);
	}
}

