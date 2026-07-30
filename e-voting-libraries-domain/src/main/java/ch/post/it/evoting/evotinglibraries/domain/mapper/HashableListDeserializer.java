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
package ch.post.it.evoting.evotinglibraries.domain.mapper;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class HashableListDeserializer extends ValueDeserializer<HashableList> {

	@Override
	public HashableList deserialize(final JsonParser parser, final DeserializationContext context) {
		final JsonNode rootNode = parser.readValueAsTree();

		// Recursively parse the JSON array and create the HashableList
		final List<Hashable> elements = parseHashableElements(rootNode);
		return HashableList.from(ImmutableList.from(elements));
	}

	private List<Hashable> parseHashableElements(final JsonNode node) {
		final List<Hashable> list = new ArrayList<>();

		for (final JsonNode elementNode : node) {
			if (elementNode.isArray()) {
				// Nested list: recursively parse the array into a HashableList
				final HashableList nestedList = HashableList.from(ImmutableList.from(parseHashableElements(elementNode)));
				list.add(nestedList);
			} else {
				// Parse individual Hashable elements (e.g., HashableBigInteger)
				final Hashable hashableElement = parseHashableElement(elementNode);
				list.add(hashableElement);
			}
		}
		return list;
	}

	private Hashable parseHashableElement(final JsonNode node) {
		if (node.isNumber()) {
			return HashableBigInteger.from(node.bigIntegerValue());
		}
		if (node.isString()) {
			return HashableString.from(node.asString());
		}

		throw new IllegalArgumentException("Unsupported Hashable type");
	}
}
