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

import static ch.post.it.evoting.evotinglibraries.domain.ConversionUtils.base64ToBigInteger;

import java.math.BigInteger;

import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

/**
 * Deserializes a json into a {@link AbstentionGroupsVector}.
 */
class AbstentionGroupsVectorDeserializer extends ValueDeserializer<AbstentionGroupsVector> {

	@Override
	public AbstentionGroupsVector deserialize(final JsonParser parser, final DeserializationContext context) {
		final JsonNode node = parser.readValueAsTree();

		return new AbstentionGroupsVector(node.valueStream()
				.map(v -> ZqElement.create(base64ToBigInteger(v.asString()), new ZqGroup(BigInteger.TWO)))
				.collect(GroupVector.toGroupVector()));
	}

}
