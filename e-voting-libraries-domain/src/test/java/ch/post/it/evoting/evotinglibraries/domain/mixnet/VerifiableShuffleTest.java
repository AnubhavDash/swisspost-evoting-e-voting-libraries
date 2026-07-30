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

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.ShuffleArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.evotinglibraries.domain.MapperSetUp;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;

import tools.jackson.databind.node.ObjectNode;

@DisplayName("A VerifiableShuffle")
class VerifiableShuffleTest extends MapperSetUp {

	private static final int NBR_CIPHERTEXT = 4;

	private static ObjectNode rootNode;
	private static VerifiableShuffle verifiableShuffle;
	private static GqGroup gqGroup;

	@BeforeAll
	static void setUpAll() {
		gqGroup = SerializationTestData.getGqGroup();

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = SerializationTestData.getCiphertexts(NBR_CIPHERTEXT);
		final ShuffleArgument shuffleArgument = SerializationTestData.createShuffleArgument();

		verifiableShuffle = new VerifiableShuffle(GroupVector.from(ciphertexts), shuffleArgument);

		// Create expected json.
		rootNode = SerializationTestData.createVerifiableShuffleNode(verifiableShuffle);
	}

	@Test
	@DisplayName("serialized with mixIn gives expected json")
	void serializeVerifiableShuffleWithMixIn() {
		final String serializedShuffle = mapper.writeValueAsString(verifiableShuffle);

		assertEquals(rootNode.toString(), serializedShuffle);
	}

	@Test
	@DisplayName("deserialized with mixIn gives expected json")
	void deserializeVerifiableShuffleWithMixIn() {
		final VerifiableShuffle deserializedVerifiableShuffle = mapper.readerFor(VerifiableShuffle.class)
				.withAttribute("group", gqGroup)
				.readValue(rootNode.toString());

		assertEquals(verifiableShuffle, deserializedVerifiableShuffle);
	}

	@Test
	@DisplayName("serialized then deserialized with mixIn gives original VerifiableShuffle")
	void mixInCycle() {
		final String serializedShuffle = mapper.writeValueAsString(verifiableShuffle);

		final VerifiableShuffle deserializedVerifiableShuffle = mapper.readerFor(VerifiableShuffle.class)
				.withAttribute("group", gqGroup)
				.readValue(serializedShuffle);

		assertEquals(verifiableShuffle, deserializedVerifiableShuffle);
	}

}
