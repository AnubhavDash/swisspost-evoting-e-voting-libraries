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
package ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;

import tools.jackson.core.JsonParser;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class ExtractedElectionEventDeserializer extends ValueDeserializer<ExtractedElectionEvent> {

	private static final String GROUP_ATTRIBUTE = "group";

	@Override
	public ExtractedElectionEvent deserialize(final JsonParser parser, final DeserializationContext context) {

		final JsonNode node = parser.readValueAsTree();
		final String hashElectionEventContext = node.get("hashElectionEventContext").asString();

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(context, encryptionGroupNode);

		final String electionEventId = node.get("electionEventId").asString();

		final ImmutableList<ExtractedVerificationCardSet> extractedVerificationCardSets = context
				.setAttribute(GROUP_ATTRIBUTE, encryptionGroup)
				.readValue(node.get("extractedVerificationCardSets").traverse(parser.objectReadContext()), new TypeReference<>() {});

		return new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, extractedVerificationCardSets);
	}
}
