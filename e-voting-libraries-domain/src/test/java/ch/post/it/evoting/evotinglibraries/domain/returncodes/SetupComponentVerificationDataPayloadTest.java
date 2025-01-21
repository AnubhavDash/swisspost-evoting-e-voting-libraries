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
package ch.post.it.evoting.evotinglibraries.domain.returncodes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.MapperSetUp;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;

@DisplayName("A SetupComponentVerificationDataPayload")
class SetupComponentVerificationDataPayloadTest extends MapperSetUp {

	private static final String ELECTION_EVENT_ID = "4B7A8F063B564DBF8E24420D3F52F54F";
	private static final String VERIFICATION_CARD_SET_ID = "CBF8AC1C1BCF444DA0CCF5D7E956153B";
	private static final int CHUNK_ID = 1;

	private static SetupComponentVerificationDataPayload requestPayload;
	private static ObjectNode rootNode;

	@BeforeAll
	static void setupAll() throws IOException {
		requestPayload = SerializationTestData.getRequestPayload(ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, CHUNK_ID);

		// Create expected json.
		rootNode = SerializationTestData.createRequestPayloadNode(requestPayload);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializeReturnCodeGenerationRequestPayload() throws JsonProcessingException {
		final String serializedPayload = mapper.writeValueAsString(requestPayload);

		assertEquals(rootNode.toString(), serializedPayload);
	}

	@Test
	@DisplayName("deserialized gives expected payload")
	void deserializeReturnCodeGenerationRequestPayload() throws IOException {
		final SetupComponentVerificationDataPayload deserializedPayload = mapper
				.readValue(rootNode.toString(), SetupComponentVerificationDataPayload.class);

		assertEquals(requestPayload, deserializedPayload);
	}

	@Test
	@DisplayName("serialized then deserialized gives original payload")
	void cycle() throws IOException {
		final SetupComponentVerificationDataPayload deserializedPayload = mapper
				.readValue(mapper.writeValueAsString(requestPayload), SetupComponentVerificationDataPayload.class);

		assertEquals(requestPayload, deserializedPayload);
	}

	@Nested
	@DisplayName("constructed with")
	class SetupComponentVerificationDataPayloadConsistencyCheckTest {

		private ImmutableList<String> partialChoiceReturnCodesAllowList;
		private GqGroup encryptionGroup;
		private ImmutableList<SetupComponentVerificationData> setupComponentVerificationData;

		@BeforeEach
		void setup() {
			partialChoiceReturnCodesAllowList = requestPayload.getPartialChoiceReturnCodesAllowList();
			encryptionGroup = requestPayload.getEncryptionGroup();
			setupComponentVerificationData = requestPayload.getSetupComponentVerificationData();
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void constructWithNullParameters() {
			assertThrows(NullPointerException.class,
					() -> new SetupComponentVerificationDataPayload(null, ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							CHUNK_ID, partialChoiceReturnCodesAllowList, setupComponentVerificationData));
			assertThrows(NullPointerException.class,
					() -> new SetupComponentVerificationDataPayload(encryptionGroup, null, VERIFICATION_CARD_SET_ID, CHUNK_ID,
							partialChoiceReturnCodesAllowList, setupComponentVerificationData));
			assertThrows(NullPointerException.class,
					() -> new SetupComponentVerificationDataPayload(encryptionGroup, ELECTION_EVENT_ID, null, CHUNK_ID,
							partialChoiceReturnCodesAllowList, setupComponentVerificationData));
			assertThrows(NullPointerException.class,
					() -> new SetupComponentVerificationDataPayload(encryptionGroup, ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, CHUNK_ID, null,
							setupComponentVerificationData));
			assertThrows(NullPointerException.class,
					() -> new SetupComponentVerificationDataPayload(encryptionGroup, ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							CHUNK_ID, partialChoiceReturnCodesAllowList, null));
			assertThrows(NullPointerException.class,
					() -> new SetupComponentVerificationDataPayload(encryptionGroup, ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							CHUNK_ID, partialChoiceReturnCodesAllowList, setupComponentVerificationData, null));
		}

		@Test
		@DisplayName("empty partialChoiceReturnCodesAllowList throws IllegalArgumentException")
		void constructWithEmptyPartialChoiceReturnCodesAllowList() {
			final ImmutableList<String> emptyPartialChoiceReturnCodesAllowList = ImmutableList.emptyList();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SetupComponentVerificationDataPayload(encryptionGroup, ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID,
							CHUNK_ID, emptyPartialChoiceReturnCodesAllowList, setupComponentVerificationData));
			assertEquals("The partial Choice Return Codes Allow List must not be empty.", Throwables.getRootCause(exception).getMessage());
		}

	}
}
