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

import java.math.BigInteger;

import com.fasterxml.jackson.annotation.JsonValue;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;

import tools.jackson.databind.annotation.JsonDeserialize;

/**
 * Represents the abstention groups vector ag = (ag<sub>0</sub>, ..., ag<sub>&eta;-1</sub>) &in; Z<sub>2</sub><sup>&eta;</sup>.
 */
@JsonDeserialize(using = AbstentionGroupsVectorDeserializer.class)
public record AbstentionGroupsVector(@JsonValue
									 GroupVector<ZqElement, ZqGroup> values) implements HashableList {

	private static final ZqGroup Z_2 = new ZqGroup(BigInteger.TWO);

	/**
	 * @throws NullPointerException     if the abstention groups vector is {@code null}.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the abstention groups vector is empty.</li>
	 *                                      <li>the group of the abstention groups vector is not of order 2.</li>
	 *                                  </ul>
	 */
	public AbstentionGroupsVector {
		checkNotNull(values);
		checkArgument(!values.isEmpty(), "The abstention groups vector must not be empty.");
		checkArgument(Z_2.equals(values.getGroup()), "The group of the abstention groups vector must be of order 2.");
	}

	public int size() {
		return values.size();
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return values.stream().collect(toImmutableList());
	}
}
