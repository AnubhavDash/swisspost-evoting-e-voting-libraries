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
package ch.post.it.evoting.evotinglibraries.domain.mapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

public class HashableListDeserializer extends JsonDeserializer<HashableList> {

	@Override
	public HashableList deserialize(final JsonParser jsonParser, final DeserializationContext deserializationContext) throws IOException {
		final ObjectMapper mapper = (ObjectMapper) jsonParser.getCodec();
		final JsonNode rootNode = mapper.readTree(jsonParser);

		// Recursively parse the JSON array and create the HashableList
		final List<Hashable> elements = parseHashableElements(rootNode, mapper);
		return HashableList.from(ImmutableList.from(elements));
	}

	private List<Hashable> parseHashableElements(final JsonNode node, final ObjectMapper mapper) {
		final List<Hashable> list = new ArrayList<>();

		for (final JsonNode elementNode : node) {
			if (elementNode.isArray()) {
				// Nested list: recursively parse the array into a HashableList
				final HashableList nestedList = HashableList.from(ImmutableList.from(parseHashableElements(elementNode, mapper)));
				list.add(nestedList);
			} else {
				// Parse individual Hashable elements (e.g., HashableBigInteger)
				final Hashable hashableElement = parseHashableElement(elementNode, mapper);
				list.add(hashableElement);
			}
		}
		return list;
	}

	private Hashable parseHashableElement(final JsonNode node, final ObjectMapper mapper) {
		if (node.isNumber()) {
			return HashableBigInteger.from(node.bigIntegerValue());
		}
		if (node.isTextual()) {
			return HashableString.from(node.textValue());
		}

		throw new IllegalArgumentException("Unsupported Hashable type");
	}
}