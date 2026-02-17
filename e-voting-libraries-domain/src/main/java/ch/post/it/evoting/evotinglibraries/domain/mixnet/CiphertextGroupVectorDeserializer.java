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

import java.util.Arrays;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

/**
 * Deserializes a json into a {@link GroupVector} of {@link ElGamalMultiRecipientCiphertext}s.
 */
class CiphertextGroupVectorDeserializer extends ValueDeserializer<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>> {

	/**
	 * The {@code context} must provide the {@link GqGroup} that will be used to reconstruct the various {@link GqElement}s.
	 * <p>
	 * {@inheritDoc}
	 */
	@Override
	public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> deserialize(final JsonParser parser, final DeserializationContext context) {

		final GqGroup gqGroup = (GqGroup) context.getAttribute("group");

		final ElGamalMultiRecipientCiphertext[] elementsArray = context
				.setAttribute("group", gqGroup)
				.readValue(parser, ElGamalMultiRecipientCiphertext[].class);

		return GroupVector.from(Arrays.asList(elementsArray));
	}

}
