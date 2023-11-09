/*
 * (c) Copyright 2023 Swiss Post Ltd.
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

import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

class EncryptionParametersPayloadTest extends TestGroupSetup {

	private static final ObjectMapper mapper = DomainObjectMapper.getNewInstance();
	private static final Random random = RandomFactory.createRandom();

	private static EncryptionParametersPayload encryptionParametersPayload;
	private static ObjectNode rootNode;

	private final GqGroup encryptionGroup = GroupTestData.getLargeGqGroup();

	private String seed;
	private GroupVector<PrimeGqElement, GqGroup> smallPrimes;
	private CryptoPrimitivesSignature signature;

	@BeforeEach
	void setup() throws JsonProcessingException {
		final int desiredNumberOfPrimes = VotingOptionsConstants.MAXIMUM_NUMBER_OF_VOTING_OPTIONS;

		// Create payload.
		seed = integerToString(random.genRandomInteger(267));
		smallPrimes = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(encryptionGroup, desiredNumberOfPrimes);
		signature = new CryptoPrimitivesSignature("signature".getBytes(StandardCharsets.UTF_8));

		encryptionParametersPayload = new EncryptionParametersPayload(encryptionGroup, seed, smallPrimes, signature);

		// Create expected Json.
		rootNode = mapper.createObjectNode();
		rootNode.set("encryptionGroup", mapper.readTree(mapper.writeValueAsString(encryptionGroup)));
		rootNode.put("seed", seed);
		rootNode.set("smallPrimes", mapper.readTree(mapper.writeValueAsString(smallPrimes)));
		rootNode.set("signature", mapper.readTree(mapper.writeValueAsString(signature)));

	}

	@Test
	@DisplayName("check that smallPrimes are in ascending order")
	void checkSmallprimesOrder() {

		// Create payload with prime not in ascending order.
		final List<PrimeGqElement> mutableSmallPrimes = new ArrayList<>(smallPrimes);
		mutableSmallPrimes.set(0, smallPrimes.get(1));
		mutableSmallPrimes.set(1, smallPrimes.get(0));
		final GroupVector<PrimeGqElement, GqGroup> smallPrimesNonAscending = GroupVector.from(mutableSmallPrimes);

		final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> new EncryptionParametersPayload(encryptionGroup, seed, smallPrimesNonAscending, signature));

		assertEquals("The elements of smallPrimes must be in ascending order.", ex.getMessage());
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializePayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(encryptionParametersPayload);
		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializePayload() throws IOException {
		final String serialized = rootNode.toString();
		final EncryptionParametersPayload deserializedPayload = mapper.readValue(serialized, EncryptionParametersPayload.class);
		assertEquals(encryptionParametersPayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final String serialized = mapper.writeValueAsString(encryptionParametersPayload);
		final EncryptionParametersPayload deserializedPayload = mapper.readValue(serialized, EncryptionParametersPayload.class);

		assertEquals(encryptionParametersPayload, deserializedPayload);
	}
}