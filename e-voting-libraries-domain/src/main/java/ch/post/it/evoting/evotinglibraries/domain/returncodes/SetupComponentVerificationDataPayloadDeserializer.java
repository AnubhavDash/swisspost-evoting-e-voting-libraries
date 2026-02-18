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
package ch.post.it.evoting.evotinglibraries.domain.returncodes;

import static ch.post.it.evoting.evotinglibraries.domain.JsonSchemaConstants.SETUP_COMPONENT_VERIFICATION_DATA_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class SetupComponentVerificationDataPayloadDeserializer extends JsonDeserializer<SetupComponentVerificationDataPayload> {

	@Override
	public SetupComponentVerificationDataPayload deserialize(final JsonParser parser, final DeserializationContext context) throws IOException {
		final ObjectMapper mapper = (ObjectMapper) parser.getCodec();

		final JsonNode node = validate(mapper.readTree(parser), SETUP_COMPONENT_VERIFICATION_DATA_PAYLOAD_SCHEMA);
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(mapper, encryptionGroupNode);
		final String groupAttribute = "group";

		final String electionEventId = mapper.readValue(node.get("electionEventId").toString(), String.class);
		final String verificationCardSetId = mapper.readValue(node.get("verificationCardSetId").toString(), String.class);
		final int chunkId = mapper.readValue(node.get("chunkId").toString(), Integer.class);

		final ImmutableList<String> partialChoiceReturnCodesAllowList = ImmutableList.of(
				mapper.readValue(node.get("partialChoiceReturnCodesAllowList").toString(), String[].class));

		final ImmutableList<SetupComponentVerificationData> setupComponentVerificationData = ImmutableList.of(mapper.reader()
				.withAttribute(groupAttribute, encryptionGroup)
				.readValue(node.get("setupComponentVerificationData").toString(), SetupComponentVerificationData[].class));

		final CryptoPrimitivesSignature signature = mapper.reader()
				.readValue(node.get("signature").toString(), CryptoPrimitivesSignature.class);

		return new SetupComponentVerificationDataPayload(encryptionGroup, electionEventId, verificationCardSetId, chunkId,
				partialChoiceReturnCodesAllowList, setupComponentVerificationData, signature);
	}

}
