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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import static ch.post.it.evoting.evotinglibraries.domain.JsonSchemaConstants.ELECTION_EVENT_CONTEXT_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ElectionEventContextPayloadDeserializer extends JsonDeserializer<ElectionEventContextPayload> {

	@Override
	public ElectionEventContextPayload deserialize(final JsonParser parser, final DeserializationContext deserializationContext)
			throws IOException {

		final ObjectMapper mapper = (ObjectMapper) parser.getCodec();

		final JsonNode node = validate(mapper.readTree(parser), ELECTION_EVENT_CONTEXT_PAYLOAD_SCHEMA);

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(mapper, encryptionGroupNode);
		final String groupAttribute = "group";

		final String seed = mapper.readValue(node.get("seed").toString(), String.class);

		final JsonNode smallPrimesNode = node.get("smallPrimes");
		final PrimeGqElement[] smallPrimesEntries = mapper.reader()
				.withAttribute(groupAttribute, encryptionGroup)
				.readValue(smallPrimesNode, PrimeGqElement[].class);

		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = GroupVector.of(smallPrimesEntries);

		final ElectionEventContext electionEventContext = mapper.reader()
				.withAttribute(groupAttribute, encryptionGroup)
				.readValue(node.get("electionEventContext"), ElectionEventContext.class);

		final String tenantId = mapper.readValue(node.get("tenantId").toString(), String.class);

		final CryptoPrimitivesSignature signature = mapper.readValue(node.get("signature").toString(), CryptoPrimitivesSignature.class);

		return new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes, electionEventContext, tenantId, signature);
	}
}
