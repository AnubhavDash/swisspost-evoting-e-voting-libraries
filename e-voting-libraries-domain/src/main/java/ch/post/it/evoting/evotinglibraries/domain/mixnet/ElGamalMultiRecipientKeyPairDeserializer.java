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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class ElGamalMultiRecipientKeyPairDeserializer extends ValueDeserializer<ElGamalMultiRecipientKeyPair> {

	private static final String GROUP_ATTRIBUTE = "group";

	@Override
	public ElGamalMultiRecipientKeyPair deserialize(final JsonParser parser, final DeserializationContext context) {

		final GqGroup gqGroup = (GqGroup) context.getAttribute(GROUP_ATTRIBUTE);
		final JsonNode rootNode = parser.readValueAsTree();

		final ElGamalMultiRecipientPrivateKey privateKey = context
				.setAttribute(GROUP_ATTRIBUTE, gqGroup)
				.readTreeAsValue(rootNode.get("privateKey"), ElGamalMultiRecipientPrivateKey.class);
		final ElGamalMultiRecipientPublicKey publicKey = context
				.setAttribute(GROUP_ATTRIBUTE, gqGroup)
				.readTreeAsValue(rootNode.get("publicKey"), ElGamalMultiRecipientPublicKey.class);

		final ElGamalMultiRecipientKeyPair keyPair = ElGamalMultiRecipientKeyPair.from(privateKey, publicKey.getGroup().getGenerator());

		if (!keyPair.getPublicKey().equals(publicKey)) {
			throw new IllegalArgumentException("The public key does not match the re-constructed key pair's public key.");
		}

		return keyPair;
	}
}
