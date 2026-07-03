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
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.IntStream;

import com.fasterxml.jackson.annotation.JsonValue;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;

/**
 * Represents the presentation groups vector pg = (pg<sub>0</sub>, ..., pg<sub>t-1</sub>) &in; [0, &eta;)<sup>t</sup>.
 */
public record PresentationGroupsVector(@JsonValue
									   ImmutableList<Integer> values) implements HashableList {

	/**
	 * @throws NullPointerException     if the presentation groups vector is {@code null}.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the presentation groups vector is empty.</li>
	 *                                      <li>any presentation group is negative.</li>
	 *                                  </ul>
	 */
	public PresentationGroupsVector {
		checkNotNull(values);
		checkArgument(!values.isEmpty(), "The presentation groups vector must not be empty.");

		values = values.stream()
				.sorted()
				.collect(ImmutableList.toImmutableList());

		checkArgument(values.getFirst() == 0, "The first presentation group must be equal to zero.");
		final ImmutableList<Integer> presentationGroups = values;
		checkArgument(IntStream.range(0, values.size() - 1)
						.allMatch(i -> presentationGroups.get(i + 1) - presentationGroups.get(i) <= 1),
				"The difference between two consecutive presentation group values must not be greater than 1.");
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
