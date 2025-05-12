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
package ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.mapper.EncryptionGroupUtils;

public class ExtractedElectionEventDeserializer extends JsonDeserializer<ExtractedElectionEvent> {

	private static final String GROUP_ATTRIBUTE = "group";

	@Override
	public ExtractedElectionEvent deserialize(final JsonParser parser, final DeserializationContext deserializationContext)
			throws IOException {

		final ObjectMapper mapper = (ObjectMapper) parser.getCodec();

		final JsonNode node = mapper.readTree(parser);
		final String hashElectionEventContext = node.get("hashElectionEventContext").asText();

		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = EncryptionGroupUtils.getEncryptionGroup(mapper, encryptionGroupNode);

		final String electionEventId = node.get("electionEventId").asText();

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> choiceReturnCodesEncryptionPublicKeys = GroupVector.of(mapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, encryptionGroup)
				.readValue(node.get("ccrChoiceReturnCodesEncryptionPublicKeys").traverse(), ElGamalMultiRecipientPublicKey[].class));

		final ImmutableList<ExtractedVerificationCardSet> extractedVerificationCardSets = mapper.reader()
				.withAttribute(GROUP_ATTRIBUTE, encryptionGroup)
				.readValue(node.get("extractedVerificationCardSets").traverse(), new TypeReference<>() {
				});

		return new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, choiceReturnCodesEncryptionPublicKeys,
				extractedVerificationCardSets);
	}
}
