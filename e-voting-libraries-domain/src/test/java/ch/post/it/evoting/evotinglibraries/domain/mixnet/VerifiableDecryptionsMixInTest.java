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

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.evotinglibraries.domain.MapperSetUp;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;

import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@DisplayName("VerifiableDecryptions")
class VerifiableDecryptionsMixInTest extends MapperSetUp {

	private static final int NBR_CIPHERTEXT = 2;

	private static GqGroup gqGroup;
	private static VerifiableDecryptions verifiableDecryptions;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setUpAll() {
		gqGroup = SerializationTestData.getGqGroup();

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = SerializationTestData.getCiphertexts(NBR_CIPHERTEXT);

		final GroupVector<DecryptionProof, ZqGroup> decryptionProofs = SerializationTestData.getDecryptionProofs(ciphertexts.size());
		verifiableDecryptions = new VerifiableDecryptions(GroupVector.from(ciphertexts), decryptionProofs);

		// Create expected json.
		rootNode = mapper.createObjectNode();
		final ArrayNode ciphertextsNode = SerializationTestData.createCiphertextsNode(ciphertexts);
		rootNode.set("ciphertexts", ciphertextsNode);

		final ArrayNode decryptionProofsNode = SerializationTestData.createDecryptionProofsNode(decryptionProofs);
		rootNode.set("decryptionProofs", decryptionProofsNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializedVerifiableDecryption() {
		final String serializedVerifiableDecryption = mapper.writeValueAsString(verifiableDecryptions);

		assertEquals(rootNode.toString(), serializedVerifiableDecryption);
	}

	@Test
	@DisplayName("deserialized gives expected VerifiableDecryptions")
	void deserializedVerifiableDecryption() {
		final VerifiableDecryptions deserializedVerifiableDecryption = mapper.readerFor(VerifiableDecryptions.class)
				.withAttribute("group", gqGroup)
				.readValue(rootNode.toString());

		assertEquals(verifiableDecryptions, deserializedVerifiableDecryption);
	}

	@Test
	@DisplayName("serialized then deserialized gives original VerifiableDecryptions")
	void cycle() {
		final String serializedVerifiableDecryption = mapper.writeValueAsString(verifiableDecryptions);

		final VerifiableDecryptions deserializedVerifiableDecryption = mapper.readerFor(VerifiableDecryptions.class)
				.withAttribute("group", gqGroup)
				.readValue(serializedVerifiableDecryption);

		assertEquals(verifiableDecryptions, deserializedVerifiableDecryption);
	}

}
