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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import static ch.post.it.evoting.evotinglibraries.domain.JsonSchemaConstants.ELECTION_EVENT_CONTEXT_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class ElectionEventContextPayloadDeserializer extends ValueDeserializer<ElectionEventContextPayload> {

	@Override
	public ElectionEventContextPayload deserialize(final JsonParser parser, final DeserializationContext context) {

		final JsonNode node = validate(parser.readValueAsTree(), ELECTION_EVENT_CONTEXT_PAYLOAD_SCHEMA);

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(context, encryptionGroupNode);
		final String groupAttribute = "group";

		final String seed = context.readTreeAsValue(node.get("seed"), String.class);

		final JsonNode smallPrimesNode = node.get("smallPrimes");
		final PrimeGqElement[] smallPrimesEntries = context
				.setAttribute(groupAttribute, encryptionGroup)
				.readTreeAsValue(smallPrimesNode, PrimeGqElement[].class);

		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = GroupVector.of(smallPrimesEntries);

		final ElectionEventContext electionEventContext = context
				.setAttribute(groupAttribute, encryptionGroup)
				.readTreeAsValue(node.get("electionEventContext"), ElectionEventContext.class);

		final String tenantId = context.readTreeAsValue(node.get("tenantId"), String.class);

		final CryptoPrimitivesSignature signature = context.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes, electionEventContext, tenantId, signature);
	}
}
