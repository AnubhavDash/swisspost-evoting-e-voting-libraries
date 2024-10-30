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

import static ch.post.it.evoting.cryptoprimitives.math.RandomFactory.createRandom;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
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
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.AuxiliaryInformation;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

@DisplayName("VerifyCCSchnorrProofsAlgorithm with")
class VerifyCCSchnorrProofsAlgorithmTest extends TestGroupSetup {

	private static final ZeroKnowledgeProof ZERO_KNOWLEDGE_PROOF = mock(ZeroKnowledgeProof.class);
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm;
	private static int numberOfComponentsToVerify;
	private static int numberOfElementsOfPublicKey;
	private static VerifyCCSchnorrProofsContext context;
	private static VerifyCCSchnorrProofsInput input;

	@BeforeAll
	static void setUpAll() {
		numberOfComponentsToVerify = 4;
		numberOfElementsOfPublicKey = 2;
		context = new VerifyCCSchnorrProofsContext(gqGroup, numberOfComponentsToVerify, numberOfElementsOfPublicKey);

		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> publicKeys = IntStream.range(0, numberOfComponentsToVerify)
				.mapToObj(j -> new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(numberOfElementsOfPublicKey)))
				.collect(GroupVector.toGroupVector());
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> schnorrProofs = IntStream.range(0, numberOfComponentsToVerify)
				.mapToObj(j -> IntStream.range(0, numberOfElementsOfPublicKey)
						.mapToObj(i -> new SchnorrProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
						.collect(GroupVector.toGroupVector()))
				.collect(GroupVector.toGroupVector());
		final AuxiliaryInformation additionalInformation = AuxiliaryInformation.of(createRandom().genRandomString(ID_LENGTH, base16Alphabet),
				"GenKeysCCR");
		input = new VerifyCCSchnorrProofsInput(publicKeys, schnorrProofs, additionalInformation);

		verifyCCSchnorrProofsAlgorithm = new VerifyCCSchnorrProofsAlgorithm(ZERO_KNOWLEDGE_PROOF);
	}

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
		final VerifyCCSchnorrProofsContext otherGroupContext = new VerifyCCSchnorrProofsContext(otherGqGroup,
				numberOfComponentsToVerify, numberOfElementsOfPublicKey);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(otherGroupContext, input));
		assertEquals("The context and input must have the same encryption group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different size of public keys and Schnorr proofs throws IllegalArgumentException.")
	void differentSizeThrows() {
		final int differentSize = numberOfComponentsToVerify ^ 5;
		final VerifyCCSchnorrProofsContext differentSizeContext = new VerifyCCSchnorrProofsContext(gqGroup, differentSize,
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
		final VerifyCCSchnorrProofsContext differentElementSizeContext = new VerifyCCSchnorrProofsContext(gqGroup,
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
