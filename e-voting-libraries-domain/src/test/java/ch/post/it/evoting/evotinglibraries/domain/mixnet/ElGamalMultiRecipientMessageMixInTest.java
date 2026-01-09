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

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.MapperSetUp;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;

import tools.jackson.databind.node.ObjectNode;

@DisplayName("An ElGamalMultiRecipientMessage")
class ElGamalMultiRecipientMessageMixInTest extends MapperSetUp {

	private static ObjectNode rootNode;

	private static GqGroup gqGroup;
	private static ElGamalMultiRecipientMessage elGamalMultiRecipientMessage;

	@BeforeAll
	static void setUpAll() {
		gqGroup = SerializationTestData.getGqGroup();
		elGamalMultiRecipientMessage = SerializationTestData.getMessage();

		// Create expected json.
		rootNode = SerializationTestData.createMessageNode(elGamalMultiRecipientMessage);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializeElGamalMultiRecipientMessage() {
		final String serializedMessage = mapper.writeValueAsString(elGamalMultiRecipientMessage);

		assertEquals(rootNode.toString(), serializedMessage);
	}

	@Test
	@DisplayName("deserialized gives expected message")
	void deserializeElGamalMultiRecipientMessage() {
		final ElGamalMultiRecipientMessage deserializedMessage = mapper.readerFor(ElGamalMultiRecipientMessage.class)
				.withAttribute("group", gqGroup)
				.readValue(rootNode.toString());

		assertEquals(elGamalMultiRecipientMessage, deserializedMessage);
	}

	@Test
	@DisplayName("serialized then deserialized gives original message")
	void cycle() {
		final ElGamalMultiRecipientMessage result = mapper.readerFor(ElGamalMultiRecipientMessage.class)
				.withAttribute("group", gqGroup)
				.readValue(mapper.writeValueAsString(elGamalMultiRecipientMessage));

		assertEquals(elGamalMultiRecipientMessage, result);
	}

}
