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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class VerifyCCSchnorrProofsTest extends TestGroupSetup {

	private static final ZeroKnowledgeProof ZERO_KNOWLEDGE_PROOF = mock(ZeroKnowledgeProof.class);
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final String electionEventId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
	private static VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm;
	private static int numberOfComponentsToVerify;
	private static int numberOfElementsOfPublicKey;
	private static GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> publicKeys;
	private static GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> schnorrProofs;
	private static String additionalInformation;
	private static VerifyCCSchnorrProofsContext context;
	private static VerifyCCSchnorrProofsInput input;

	@BeforeAll
	static void setUpAll() {
		numberOfComponentsToVerify = 4;
		numberOfElementsOfPublicKey = 2;
		context = new VerifyCCSchnorrProofsContext(gqGroup, electionEventId, numberOfComponentsToVerify, numberOfElementsOfPublicKey);

		publicKeys = IntStream.range(0, numberOfComponentsToVerify)
				.mapToObj(j -> new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(numberOfElementsOfPublicKey)))
				.collect(GroupVector.toGroupVector());
		schnorrProofs = IntStream.range(0, numberOfComponentsToVerify)
				.mapToObj(j -> IntStream.range(0, numberOfElementsOfPublicKey)
						.mapToObj(i -> new SchnorrProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
						.collect(GroupVector.toGroupVector()))
				.collect(GroupVector.toGroupVector());
		additionalInformation = "GenKeysCCR";
		input = new VerifyCCSchnorrProofsInput(publicKeys, schnorrProofs, additionalInformation);

		verifyCCSchnorrProofsAlgorithm = new VerifyCCSchnorrProofsAlgorithm(ZERO_KNOWLEDGE_PROOF);
	}

	@Nested
	@DisplayName("Context with")
	class VerifyCCSchnorrProofsContextTest {
		@Test
		@DisplayName("null parameters throws NullPointerException.")
		void nullParametersThrows() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> new VerifyCCSchnorrProofsContext(null, electionEventId, numberOfComponentsToVerify, numberOfElementsOfPublicKey)),
					() -> assertThrows(NullPointerException.class,
							() -> new VerifyCCSchnorrProofsContext(gqGroup, null, numberOfComponentsToVerify, numberOfElementsOfPublicKey))
			);
		}

		@Test
		@DisplayName("invalid election event id throws FailedValidationException.")
		void invalidElectionEventIdThrows() {
			assertThrows(FailedValidationException.class,
					() -> new VerifyCCSchnorrProofsContext(gqGroup, "not UUID", numberOfComponentsToVerify, numberOfElementsOfPublicKey));
		}

		@Test
		@DisplayName("number of components to verify not equal to 1 or 4 throws IllegalArgumentException.")
		void invalidNumberOfComponentsToVerifyThrows() {
			final int invalidNumberOfComponentsToVerify = 3;
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new VerifyCCSchnorrProofsContext(gqGroup, electionEventId, invalidNumberOfComponentsToVerify,
							numberOfElementsOfPublicKey));
			assertEquals(String.format("The number of components to verify must be equal to 1 or %s. [numberOfComponentsToVerify: %s]", 4,
					invalidNumberOfComponentsToVerify), Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("number of components to verify equal to 1 or 4 is accepted.")
		void validNumberOfComponentsToVerify() {
			assertDoesNotThrow(() -> new VerifyCCSchnorrProofsContext(gqGroup, electionEventId, 1, numberOfElementsOfPublicKey));
			assertDoesNotThrow(() -> new VerifyCCSchnorrProofsContext(gqGroup, electionEventId, 4, numberOfElementsOfPublicKey));
		}

		@Test
		@DisplayName("negative number of elements of public keys throws IllegalArgumentException.")
		void invalidNumberOfElementsOfPublicKeyThrows() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new VerifyCCSchnorrProofsContext(gqGroup, electionEventId, numberOfComponentsToVerify, 0));
			assertEquals(String.format("The number of elements of public keys must be strictly positive. [numberOfElementsOfPublicKey: %s]", 0),
					Throwables.getRootCause(exception).getMessage());

			final int negativeNumberOfElementsOfPublicKey = -3;
			final IllegalArgumentException exceptionNegative = assertThrows(IllegalArgumentException.class,
					() -> new VerifyCCSchnorrProofsContext(gqGroup, electionEventId, numberOfComponentsToVerify,
							negativeNumberOfElementsOfPublicKey));
			assertEquals(String.format("The number of elements of public keys must be strictly positive. [numberOfElementsOfPublicKey: %s]",
					negativeNumberOfElementsOfPublicKey), Throwables.getRootCause(exceptionNegative).getMessage());
		}
	}

	@Nested
	@DisplayName("Input with")
	class VerifyCCSchnorrProofsInputTest {
		@Test
		@DisplayName("null parameters throws NullPointerException.")
		void nullParametersThrows() {
			assertAll(
					() -> assertThrows(NullPointerException.class, () -> new VerifyCCSchnorrProofsInput(null, schnorrProofs, additionalInformation)),
					() -> assertThrows(NullPointerException.class, () -> new VerifyCCSchnorrProofsInput(publicKeys, null, additionalInformation)),
					() -> assertThrows(NullPointerException.class, () -> new VerifyCCSchnorrProofsInput(publicKeys, schnorrProofs, null))
			);
		}

		@Test
		@DisplayName("not or not UTF8 additional information throws FailedValidationException.")
		void invalidAdditionalInformationThrows() {
			final String nonUTF8 = "invalidAdditionalInformation\uDFFF";
			assertThrows(FailedValidationException.class, () -> new VerifyCCSchnorrProofsInput(publicKeys, schnorrProofs, nonUTF8));
		}

		@Test
		@DisplayName("groups of different order throws IllegalArgumentException.")
		void differentGroupsThrows() {
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherGroupPublicKeys = IntStream.range(0, numberOfComponentsToVerify)
					.mapToObj(j -> new ElGamalMultiRecipientPublicKey(otherGqGroupGenerator.genRandomGqElementVector(numberOfElementsOfPublicKey)))
					.collect(GroupVector.toGroupVector());

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new VerifyCCSchnorrProofsInput(otherGroupPublicKeys, schnorrProofs, additionalInformation));
			assertEquals("The groups of the CC public keys and the CC Schnorr proofs must be of same order.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("different size of public keys and Schnorr proofs throws IllegalArgumentException.")
		void differentSizeThrows() {
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> differentSizePublicKeys = publicKeys.subVector(0,
					numberOfComponentsToVerify - 1);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new VerifyCCSchnorrProofsInput(differentSizePublicKeys, schnorrProofs, additionalInformation));
			assertEquals("The size of the CC public keys must be equal to the size of the CC Schnorr proofs.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("different element size of public keys and Schnorr proofs throws IllegalArgumentException.")
		void differentElementSize() {
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> differentElementSizePublicKeys = IntStream.range(0, numberOfComponentsToVerify)
					.mapToObj(j -> new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(numberOfElementsOfPublicKey + 1)))
					.collect(GroupVector.toGroupVector());

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new VerifyCCSchnorrProofsInput(differentElementSizePublicKeys, schnorrProofs, additionalInformation));
			assertEquals("The CC public keys and the CC Schnorr proofs must be of same size.", Throwables.getRootCause(exception).getMessage());
		}
	}

	@Nested
	@DisplayName("Algorithm with")
	class VerifyCCSchnorrProofsAlgorithmTest {
		@BeforeEach
		void setUp() {
			reset(ZERO_KNOWLEDGE_PROOF);
		}

		@Test
		@DisplayName("null parameters throws NullPointerException.")
		void nullParametersThrows() {
			assertAll(
					() -> assertThrows(NullPointerException.class, () -> verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(null, input)),
					() -> assertThrows(NullPointerException.class, () -> verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(context, null))
			);
		}

		@Test
		@DisplayName("different groups throws IllegalArgumentException.")
		void differentGroupsThrows() {
			final VerifyCCSchnorrProofsContext otherGroupContext = new VerifyCCSchnorrProofsContext(otherGqGroup, electionEventId,
					numberOfComponentsToVerify, numberOfElementsOfPublicKey);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(otherGroupContext, input));
			assertEquals("The context and input must have the same encryption group.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("different size of public keys and Schnorr proofs throws IllegalArgumentException.")
		void differentSizeThrows() {
			final int differentSize = 1;
			final VerifyCCSchnorrProofsContext differentSizeContext = new VerifyCCSchnorrProofsContext(gqGroup, electionEventId, differentSize,
					numberOfElementsOfPublicKey);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(differentSizeContext, input));
			assertEquals(
					String.format("The number of CC public keys and Schnorr proofs is not as expected. [expected: %s, actual: %s]", differentSize,
							numberOfComponentsToVerify), Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("different element size of public keys and Schnorr proofs throws IllegalArgumentException.")
		void differentElementSizeThrows() {
			final int differentElementSize = numberOfElementsOfPublicKey + 1;
			final VerifyCCSchnorrProofsContext differentElementSizeContext = new VerifyCCSchnorrProofsContext(gqGroup, electionEventId,
					numberOfComponentsToVerify, differentElementSize);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(differentElementSizeContext, input));
			assertEquals(
					String.format("The size of the CC public keys and Schnorr proofs is not as expected. [expected: %s, actual: %s]",
							differentElementSize, numberOfElementsOfPublicKey), Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("invalid Schnorr proofs returns false.")
		void invalidSchnorrProofsReturnsFalse() {
			when(ZERO_KNOWLEDGE_PROOF.verifySchnorrProof(any(), any(), any())).thenReturn(false, true);

			assertFalse(verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(context, input));
			verify(ZERO_KNOWLEDGE_PROOF, times(numberOfComponentsToVerify * numberOfElementsOfPublicKey)).verifySchnorrProof(any(), any(), any());
		}

		@Test
		@DisplayName("valid Schnorr proofs returns true.")
		void validSchnorrProofsReturnsTrue() {
			when(ZERO_KNOWLEDGE_PROOF.verifySchnorrProof(any(), any(), any())).thenReturn(true);

			assertTrue(verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(context, input));
			verify(ZERO_KNOWLEDGE_PROOF, times(numberOfComponentsToVerify * numberOfElementsOfPublicKey)).verifySchnorrProof(any(), any(), any());
		}
	}
}
