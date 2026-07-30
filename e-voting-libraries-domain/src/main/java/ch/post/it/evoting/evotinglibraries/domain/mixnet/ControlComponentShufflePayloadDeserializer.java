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

import static ch.post.it.evoting.evotinglibraries.domain.JsonSchemaConstants.CONTROL_COMPONENT_SHUFFLE_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

/**
 * Deserializes a json into a {@link ControlComponentShufflePayload}.
 */
class ControlComponentShufflePayloadDeserializer extends ValueDeserializer<ControlComponentShufflePayload> {

	@Override
	public ControlComponentShufflePayload deserialize(final JsonParser parser, final DeserializationContext context) {
		final JsonNode node = validate(parser.readValueAsTree(), CONTROL_COMPONENT_SHUFFLE_PAYLOAD_SCHEMA);

		final String electionEventId = node.get("electionEventId").asString();
		final String ballotBoxId = node.get("ballotBoxId").asString();

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(context, encryptionGroupNode);
		final String groupAttribute = "group";

		final VerifiableDecryptions verifiableDecryptions = context
				.setAttribute(groupAttribute, encryptionGroup)
				.readTreeAsValue(node.get("verifiableDecryptions"), VerifiableDecryptions.class);

		final VerifiableShuffle verifiableShuffle = context
				.setAttribute(groupAttribute, encryptionGroup)
				.readTreeAsValue(node.get("verifiableShuffle"), VerifiableShuffle.class);

		final int nodeId = node.get("nodeId").asInt();

		final CryptoPrimitivesSignature signature = context.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new ControlComponentShufflePayload(encryptionGroup, electionEventId, ballotBoxId, nodeId, verifiableShuffle, verifiableDecryptions,
				signature);
	}
}
