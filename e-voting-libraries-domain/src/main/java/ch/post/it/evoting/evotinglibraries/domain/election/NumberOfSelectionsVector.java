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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonValue;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;

/**
 * Represents the number of selections vector &psi; = (&psi;<sub>0</sub>, ..., &psi;<sub>t-1</sub>) &in; (N<sup>+</sup>)<sup>t</sup>.
 */
public record NumberOfSelectionsVector(@JsonValue
									   ImmutableList<Integer> values) implements HashableList {

	/**
	 * @throws NullPointerException     if the number of selections vector is {@code null}.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the number of selections vector is empty.</li>
	 *                                      <li>the number of selections are not all strictly positive.</li>
	 *                                      <li>the number of selections are not all smaller than or equal to the maximum supported number of selections.</li>
	 *                                  </ul>
	 */
	public NumberOfSelectionsVector {
		checkNotNull(values);
		checkArgument(!values.isEmpty(), "The number of selections vector must not be empty.");
		checkArgument(values.stream().allMatch(numberOfSelections ->
						numberOfSelections > 0 && numberOfSelections <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS),
				"The number of selections must be strictly greater than zero and smaller than or equal to the maximum supported number of selections. [psi_sup: %s]",
				MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
	}

	public int size() {
		return values.size();
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return values.stream()
				.map(HashableBigInteger::from)
				.collect(toImmutableList());
	}
}
