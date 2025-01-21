/*
 * (c) Copyright 2024 Swiss Post Ltd.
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

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class SetupComponentTallyDataPayloadDeserializer extends JsonDeserializer<SetupComponentTallyDataPayload> {

	@Override
	public SetupComponentTallyDataPayload deserialize(final JsonParser parser, final DeserializationContext context)
			throws IOException {

		final ObjectMapper mapper = DomainObjectMapper.getNewInstance();

		final JsonNode node = validate(mapper.readTree(parser), SETUP_COMPONENT_TALLY_DATA_PAYLOAD_SCHEMA);
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(mapper, encryptionGroupNode);
		final String electionEventId = mapper.readValue(node.get("electionEventId").toString(), String.class);
		final String verificationCardSetId = mapper.readValue(node.get("verificationCardSetId").toString(), String.class);
		final String[] verificationCardIds = mapper.readValue(node.get("verificationCardIds").toString(), String[].class);
		final String ballotBoxDefaultTitle = mapper.readValue(node.get("ballotBoxDefaultTitle").toString(), String.class);
		final ElGamalMultiRecipientPublicKey[] verificationCardPublicKeys = mapper.reader()
				.withAttribute("group", encryptionGroup)
				.readValue(node.get("verificationCardPublicKeys"), ElGamalMultiRecipientPublicKey[].class);
		final CryptoPrimitivesSignature signature = mapper.readValue(node.get("signature").toString(), CryptoPrimitivesSignature.class);

		return new SetupComponentTallyDataPayload(encryptionGroup, electionEventId, verificationCardSetId, ImmutableList.of(verificationCardIds),
				ballotBoxDefaultTitle, GroupVector.of(verificationCardPublicKeys), signature);
	}
}
