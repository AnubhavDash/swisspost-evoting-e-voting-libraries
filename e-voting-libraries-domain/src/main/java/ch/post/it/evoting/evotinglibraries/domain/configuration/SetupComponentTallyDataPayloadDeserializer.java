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
package ch.post.it.evoting.evotinglibraries.domain.configuration;

import static ch.post.it.evoting.evotinglibraries.domain.JsonSchemaConstants.SETUP_COMPONENT_TALLY_DATA_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class SetupComponentTallyDataPayloadDeserializer extends ValueDeserializer<SetupComponentTallyDataPayload> {

	@Override
	public SetupComponentTallyDataPayload deserialize(final JsonParser parser, final DeserializationContext context) {

		final JsonNode node = validate(parser.readValueAsTree(), SETUP_COMPONENT_TALLY_DATA_PAYLOAD_SCHEMA);
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(context, encryptionGroupNode);
		final String electionEventId = context.readTreeAsValue(node.get("electionEventId"), String.class);
		final String verificationCardSetId = context.readTreeAsValue(node.get("verificationCardSetId"), String.class);
		final String[] verificationCardIds = context.readTreeAsValue(node.get("verificationCardIds"), String[].class);
		final String ballotBoxDefaultTitle = context.readTreeAsValue(node.get("ballotBoxDefaultTitle"), String.class);
		final ElGamalMultiRecipientPublicKey[] verificationCardPublicKeys = context
				.setAttribute("group", encryptionGroup)
				.readTreeAsValue(node.get("verificationCardPublicKeys"), ElGamalMultiRecipientPublicKey[].class);
		final CryptoPrimitivesSignature signature = context.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new SetupComponentTallyDataPayload(encryptionGroup, electionEventId, verificationCardSetId, ImmutableList.of(verificationCardIds),
				ballotBoxDefaultTitle, GroupVector.of(verificationCardPublicKeys), signature);
	}
}
