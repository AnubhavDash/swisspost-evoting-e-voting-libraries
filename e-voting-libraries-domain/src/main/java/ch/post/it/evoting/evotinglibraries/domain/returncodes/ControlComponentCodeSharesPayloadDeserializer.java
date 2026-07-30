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
package ch.post.it.evoting.evotinglibraries.domain.returncodes;

import static ch.post.it.evoting.evotinglibraries.domain.JsonSchemaConstants.CONTROL_COMPONENT_CODE_SHARES_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class ControlComponentCodeSharesPayloadDeserializer extends ValueDeserializer<ControlComponentCodeSharesPayload> {

	@Override
	public ControlComponentCodeSharesPayload deserialize(final JsonParser parser, final DeserializationContext context) {
		final JsonNode node = validate(parser.readValueAsTree(), CONTROL_COMPONENT_CODE_SHARES_PAYLOAD_SCHEMA);
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(context, encryptionGroupNode);
		final String groupAttribute = "group";

		final String electionEventId = context.readTreeAsValue(node.get("electionEventId"), String.class);
		final String verificationCardSetId = context.readTreeAsValue(node.get("verificationCardSetId"), String.class);

		final int nodeId = context.readTreeAsValue(node.get("nodeId"), Integer.class);

		final int chunkId = context.readTreeAsValue(node.get("chunkId"), Integer.class);

		final ImmutableList<ControlComponentCodeShare> returnCodeGenerationInputs = context
				.setAttribute(groupAttribute, encryptionGroup)
				.readValue(node.get("controlComponentCodeShares").traverse(parser.objectReadContext()), new TypeReference<>() {});

		final CryptoPrimitivesSignature signature = context.readTreeAsValue(node.get("signature"),  CryptoPrimitivesSignature.class);

		return new ControlComponentCodeSharesPayload(encryptionGroup, electionEventId, verificationCardSetId, nodeId, chunkId,
				returnCodeGenerationInputs, signature);
	}

}
