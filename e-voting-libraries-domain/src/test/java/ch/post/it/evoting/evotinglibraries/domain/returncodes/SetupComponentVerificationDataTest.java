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
package ch.post.it.evoting.evotinglibraries.domain.returncodes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.MapperSetUp;
import ch.post.it.evoting.evotinglibraries.domain.SerializationTestData;

import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@DisplayName("A SetupComponentVerificationData")
class SetupComponentVerificationDataTest extends MapperSetUp {

	private static final String VERIFICATION_CARD_ID = "4B7A8F063B564DBF8E24420D3F52F54F";

	private static SetupComponentVerificationData setupComponentVerificationData;
	private static ObjectNode rootNode;
	private static GqGroup gqGroup;

	@BeforeAll
	static void setUpAll() {
		gqGroup = SerializationTestData.getGqGroup();

		final ElGamalMultiRecipientCiphertext encryptedHashedSquaredConfirmationKey = SerializationTestData.getSinglePhiCiphertext();
		final ElGamalMultiRecipientCiphertext encryptedHashedSquaredPartialChoiceReturnCodes = SerializationTestData.getCiphertexts(1).get(0);
		final ElGamalMultiRecipientPublicKey verificationCardPublicKey = SerializationTestData.getSingleElementPublicKey();

		setupComponentVerificationData = new SetupComponentVerificationData(VERIFICATION_CARD_ID, verificationCardPublicKey,
				encryptedHashedSquaredPartialChoiceReturnCodes, encryptedHashedSquaredConfirmationKey
		);

		// Create expected json.
		rootNode = mapper.createObjectNode();
		rootNode.put("verificationCardId", VERIFICATION_CARD_ID);

		final ArrayNode verificationCardPublicKeyNode = SerializationTestData.createPublicKeyNode(verificationCardPublicKey);
		rootNode.set("verificationCardPublicKey", verificationCardPublicKeyNode);

		final ObjectNode partialChoiceCodesNode = SerializationTestData.createCiphertextNode(encryptedHashedSquaredPartialChoiceReturnCodes);
		rootNode.set("encryptedHashedSquaredPartialChoiceReturnCodes", partialChoiceCodesNode);

		final ObjectNode confirmationKeyNode = SerializationTestData.createCiphertextNode(encryptedHashedSquaredConfirmationKey);
		rootNode.set("encryptedHashedSquaredConfirmationKey", confirmationKeyNode);
	}

	@Test
	@DisplayName("serialized gives expected json")
	void serializeReturnCodeGenerationInput() {
		final String serializedInput = mapper.writeValueAsString(setupComponentVerificationData);

		assertEquals(rootNode.toString(), serializedInput);
	}

	@Test
	@DisplayName("deserialized gives expected input")
	void deserializeReturnCodeGenerationInput() {
		final SetupComponentVerificationData deserializedInput = mapper.readerFor(SetupComponentVerificationData.class)
				.withAttribute("group", gqGroup)
				.readValue(rootNode.toString());

		assertEquals(setupComponentVerificationData, deserializedInput);
	}

	@Test
	@DisplayName("serialized then deserialized gives original input")
	void cycle() {
		final SetupComponentVerificationData deserializedInput = mapper.readerFor(SetupComponentVerificationData.class)
				.withAttribute("group", gqGroup)
				.readValue(mapper.writeValueAsString(setupComponentVerificationData));

		assertEquals(setupComponentVerificationData, deserializedInput);
	}

	@Nested
	@DisplayName("constructed with")
	class SetupComponentVerificationDataConsistencyCheckTest {

		private ElGamalMultiRecipientCiphertext encryptedHashedSquaredConfirmationKey;
		private ElGamalMultiRecipientCiphertext encryptedHashedSquaredPartialChoiceReturnCodes;
		private ElGamalMultiRecipientPublicKey verificationCardPublicKey;

		@BeforeEach
		void setup() {
			encryptedHashedSquaredConfirmationKey = SerializationTestData.getSinglePhiCiphertext();
			encryptedHashedSquaredPartialChoiceReturnCodes = SerializationTestData.getCiphertexts(1).getFirst();
			verificationCardPublicKey = SerializationTestData.getSingleElementPublicKey();
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void constructWithNullParameters() {
			assertThrows(NullPointerException.class, () -> new SetupComponentVerificationData(null, verificationCardPublicKey,
					encryptedHashedSquaredPartialChoiceReturnCodes, encryptedHashedSquaredConfirmationKey
			));
			assertThrows(NullPointerException.class,
					() -> new SetupComponentVerificationData(VERIFICATION_CARD_ID, verificationCardPublicKey,
							encryptedHashedSquaredPartialChoiceReturnCodes, null
					));
			assertThrows(NullPointerException.class,
					() -> new SetupComponentVerificationData(VERIFICATION_CARD_ID, verificationCardPublicKey, null,
							encryptedHashedSquaredConfirmationKey
					));
			assertThrows(NullPointerException.class,
					() -> new SetupComponentVerificationData(VERIFICATION_CARD_ID, null, encryptedHashedSquaredPartialChoiceReturnCodes,
							encryptedHashedSquaredConfirmationKey
					));
		}

		@Test
		@DisplayName("confirmation key having different group than partial Choice Return Codes throws IllegalArgumentException")
		void constructWithConfirmationKeyPartialChoiceReturnCodesDifferentGroup() {
			final ElGamalMultiRecipientCiphertext otherEncryptedHashedSquaredPartialChoiceReturnCodes = spy(
					encryptedHashedSquaredPartialChoiceReturnCodes);
			final GqGroup otherEncryptionGroup = GroupTestData.getDifferentGqGroup(SerializationTestData.getGqGroup());
			doReturn(otherEncryptionGroup).when(otherEncryptedHashedSquaredPartialChoiceReturnCodes).getGroup();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SetupComponentVerificationData(VERIFICATION_CARD_ID, verificationCardPublicKey,
							otherEncryptedHashedSquaredPartialChoiceReturnCodes, encryptedHashedSquaredConfirmationKey
					));
			assertEquals(
					"The encrypted hashed squared confirmation key and the encrypted hashed squared partial Choice Return Codes must have the same group.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("verification card public key having different group than confirmation key throws IllegalArgumentException")
		void constructWithVerificationCardPublicKeyConfirmationKeyDifferentGroup() {
			final ElGamalMultiRecipientPublicKey otherVerificationCardPublicKey = spy(verificationCardPublicKey);
			final GqGroup otherEncryptionGroup = GroupTestData.getDifferentGqGroup(SerializationTestData.getGqGroup());
			doReturn(otherEncryptionGroup).when(otherVerificationCardPublicKey).getGroup();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SetupComponentVerificationData(VERIFICATION_CARD_ID, otherVerificationCardPublicKey,
							encryptedHashedSquaredPartialChoiceReturnCodes, encryptedHashedSquaredConfirmationKey
					));
			assertEquals("The encrypted hashed squared confirmation key and the verification card public key must have the same group.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("encrypted hashed squared confirmation key with more than 1 element throws IllegalArgumentException")
		void constructWithTooLargeEncryptedHashedSquaredConfirmationKey() {
			final ElGamalMultiRecipientCiphertext tooLargeEncryptedHashedSquaredConfirmationKey = SerializationTestData.getCiphertexts(1).getFirst();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SetupComponentVerificationData(VERIFICATION_CARD_ID, verificationCardPublicKey,
							encryptedHashedSquaredPartialChoiceReturnCodes, tooLargeEncryptedHashedSquaredConfirmationKey
					));
			assertEquals("The encrypted hashed squared confirmation key must be of size 1.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("verification card public key with more than 1 element throws IllegalArgumentException")
		void constructWithTooLargeVerificationCardPublicKey() {
			final ElGamalMultiRecipientPublicKey tooLargeVerificationCardPublicKey = SerializationTestData.getPublicKey();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SetupComponentVerificationData(VERIFICATION_CARD_ID, tooLargeVerificationCardPublicKey,
							encryptedHashedSquaredPartialChoiceReturnCodes, encryptedHashedSquaredConfirmationKey
					));
			assertEquals("The verification card public key must be of size 1.", Throwables.getRootCause(exception).getMessage());
		}
	}
}
