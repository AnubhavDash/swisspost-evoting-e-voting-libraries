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

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.evotinglibraries.domain.MapperSetUp;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;

import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@DisplayName("A VerifiablePlaintextDecryption")
class VerifiablePlaintextDecryptionTest extends MapperSetUp {

	private static ObjectNode rootNode;

	private static GqGroup gqGroup;
	private static VerifiablePlaintextDecryption verifiablePlaintextDecryption;

	@BeforeAll
	static void setUpAll() {
		final int nbrMessage = 2;
		gqGroup = SerializationTestData.getGqGroup();

		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> messages = SerializationTestData.getMessages(nbrMessage);
		final GroupVector<DecryptionProof, ZqGroup> decryptionProofs = SerializationTestData.getDecryptionProofs(nbrMessage);
		verifiablePlaintextDecryption = new VerifiablePlaintextDecryption(messages, decryptionProofs);

		// Create expected json.
		rootNode = mapper.createObjectNode();

		final ArrayNode messagesNode = SerializationTestData.createMessagesNode(messages);
		rootNode.set("decryptedVotes", messagesNode);

		final ArrayNode decryptionProofsNode = SerializationTestData.createDecryptionProofsNode(decryptionProofs);
		rootNode.set("decryptionProofs", decryptionProofsNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializeVerifiablePlaintextDecryption() {
		final String serializedVerifiablePlaintextDecryption = mapper.writeValueAsString(verifiablePlaintextDecryption);

		assertEquals(rootNode.toString(), serializedVerifiablePlaintextDecryption);
	}

	@Test
	@DisplayName("deserialized gives expected verifiablePlaintextDecryption")
	void deserializeVerificationPlaintextDecryption() {
		final VerifiablePlaintextDecryption deserializedVerifiablePlaintextDecryption = mapper.readerFor(VerifiablePlaintextDecryption.class)
				.withAttribute("group", gqGroup)
				.readValue(rootNode.toString());

		assertEquals(verifiablePlaintextDecryption, deserializedVerifiablePlaintextDecryption);
	}

	@Test
	@DisplayName("serialized then deserialized gives original verifiablePlaintextDecryption")
	void cycle() {
		final VerifiablePlaintextDecryption result = mapper.readerFor(VerifiablePlaintextDecryption.class)
				.withAttribute("group", gqGroup)
				.readValue(mapper.writeValueAsString(verifiablePlaintextDecryption));

		assertEquals(verifiablePlaintextDecryption, result);
	}

}
