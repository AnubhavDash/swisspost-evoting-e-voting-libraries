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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.agreementalgorithms.proofofcorrectkeygeneration;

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

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.SetupComponentPublicKeysPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.agreementalgorithms.GetHashElectionEventContextAlgorithm;

@DisplayName("VerifyKeyGenerationSchnorrProofsAlgorithm with")
class VerifyKeyGenerationSchnorrProofsAlgorithmTest {

	private static final VerifyCCSchnorrProofsAlgorithm VERIFY_CC_SCHNORR_PROOFS_ALGORITHM = mock(VerifyCCSchnorrProofsAlgorithm.class);
	private static GqGroup gqGroup;
	private static int maximumNumberOfSelections;
	private static int maximumNumberOfWriteInsPlusOne;
	private static ElectionEventContext electionEventContext;
	private static VerifyKeyGenerationSchnorrProofsInput input;
	private static VerifyKeyGenerationSchnorrProofsAlgorithm verifyKeyGenerationSchnorrProofsAlgorithm;
	private static SetupComponentPublicKeysPayloadGenerator setupComponentPublicKeysPayloadGenerator;

	@BeforeAll
	static void setUpAll() {
		final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();
		electionEventContext = electionEventContextPayloadGenerator.generate().getElectionEventContext();
		gqGroup = electionEventContext.verificationCardSetContexts().get(0).getPrimesMappingTable().getEncryptionGroup();

		maximumNumberOfSelections = electionEventContext.maximumNumberOfSelections();
		maximumNumberOfWriteInsPlusOne = electionEventContext.maximumNumberOfWriteInsPlusOne();
		setupComponentPublicKeysPayloadGenerator = new SetupComponentPublicKeysPayloadGenerator(gqGroup);
		final SetupComponentPublicKeys setupComponentPublicKeys = setupComponentPublicKeysPayloadGenerator.generate(maximumNumberOfSelections,
						maximumNumberOfWriteInsPlusOne)
				.getSetupComponentPublicKeys();
		input = new VerifyKeyGenerationSchnorrProofsInput(setupComponentPublicKeys);

		final GetHashElectionEventContextAlgorithm getHashElectionEventContextAlgorithm = new GetHashElectionEventContextAlgorithm(
				BaseEncodingFactory.createBase64(), HashFactory.createHash());
		verifyKeyGenerationSchnorrProofsAlgorithm = new VerifyKeyGenerationSchnorrProofsAlgorithm(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM,
				getHashElectionEventContextAlgorithm);
	}

	@BeforeEach
	void setUp() {
		reset(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM);
	}

	@Test
	@DisplayName("null parameters throws NullPointerException.")
	void nullParametersThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(null, input)),
				() -> assertThrows(NullPointerException.class,
						() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(electionEventContext, null))
		);
	}

	@Test
	@DisplayName("different groups throws IllegalArgumentException.")
	void differentGroupsThrows() {
		final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(gqGroup);
		final SetupComponentPublicKeysPayloadGenerator otherGqGroupSetupComponentPublicKeysPayloadGenerator = new SetupComponentPublicKeysPayloadGenerator(
				otherGqGroup);
		final SetupComponentPublicKeys otherGqGroupSetupComponentPublicKeys = otherGqGroupSetupComponentPublicKeysPayloadGenerator.generate(
						maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne)
				.getSetupComponentPublicKeys();
		final VerifyKeyGenerationSchnorrProofsInput otherGroupInput = new VerifyKeyGenerationSchnorrProofsInput(otherGqGroupSetupComponentPublicKeys);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(electionEventContext, otherGroupInput));
		assertEquals("The context and input's public keys must have the same encryption group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different element size of CCR public keys and Schnorr proofs throws IllegalArgumentException.")
	void differentElementSizeCCRThrows() {
		final SetupComponentPublicKeys differentElementSizeSetupComponentPublicKeys = setupComponentPublicKeysPayloadGenerator.generate(
						maximumNumberOfSelections + 1, maximumNumberOfWriteInsPlusOne)
				.getSetupComponentPublicKeys();
		final VerifyKeyGenerationSchnorrProofsInput differentElementSizeInput = new VerifyKeyGenerationSchnorrProofsInput(
				differentElementSizeSetupComponentPublicKeys);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(electionEventContext, differentElementSizeInput));
		assertEquals(
				"The size of the CCR Choice Return Codes encryption keys and Schnorr proofs must be equal to the maximum number of selections.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different element size of CCM public keys and Schnorr proofs throws IllegalArgumentException.")
	void differentElementSizeCCMThrows() {
		final SetupComponentPublicKeys differentElementSizeSetupComponentPublicKeys = setupComponentPublicKeysPayloadGenerator.generate(
						maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne + 1)
				.getSetupComponentPublicKeys();
		final VerifyKeyGenerationSchnorrProofsInput differentElementSizeInput = new VerifyKeyGenerationSchnorrProofsInput(
				differentElementSizeSetupComponentPublicKeys);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(electionEventContext, differentElementSizeInput));
		assertEquals(
				"The size of the CCM election public keys and Schnorr proofs must be equal to the maximum number of write-ins + 1.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid CCR Schnorr proofs returns false.")
	void invalidCCRSchnorrProofsReturnsFalse() {
		when(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM.verifyCCSchnorrProofs(any(), any())).thenReturn(false, true, true);

		assertFalse(verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(electionEventContext, input));
	}

	@Test
	@DisplayName("invalid CCM Schnorr proofs returns false.")
	void invalidCCMSchnorrProofsReturnsFalse() {
		when(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM.verifyCCSchnorrProofs(any(), any())).thenReturn(true, false, true);

		assertFalse(verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(electionEventContext, input));
	}

	@Test
	@DisplayName("invalid EB Schnorr proofs returns false.")
	void invalidEBSchnorrProofsReturnsFalse() {
		when(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM.verifyCCSchnorrProofs(any(), any())).thenReturn(true, true, false);

		assertFalse(verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(electionEventContext, input));
	}

	@Test
	@DisplayName("valid Schnorr proofs returns true.")
	void validSchnorrProofsReturnsTrue() {
		when(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM.verifyCCSchnorrProofs(any(), any())).thenReturn(true);

		assertTrue(verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(electionEventContext, input));
		verify(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM, times(3)).verifyCCSchnorrProofs(any(), any());
	}
}
