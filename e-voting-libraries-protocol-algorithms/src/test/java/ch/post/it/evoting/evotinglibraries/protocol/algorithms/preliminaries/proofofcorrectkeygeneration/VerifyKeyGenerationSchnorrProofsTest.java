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

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;
import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class VerifyKeyGenerationSchnorrProofsTest extends TestGroupSetup {

	private static final VerifyCCSchnorrProofsAlgorithm VERIFY_CC_SCHNORR_PROOFS_ALGORITHM = mock(VerifyCCSchnorrProofsAlgorithm.class);
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final String electionEventId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
	private static VerifyKeyGenerationSchnorrProofsAlgorithm verifyKeyGenerationSchnorrProofsAlgorithm;
	private static int numberOfWriteInsPlusOne;
	private static VerifyKeyGenerationSchnorrProofsContext context;
	private static VerifyKeyGenerationSchnorrProofsInput input;

	@BeforeAll
	static void setUpAll() {
		numberOfWriteInsPlusOne = 2;
		context = new VerifyKeyGenerationSchnorrProofsContext(gqGroup, electionEventId, numberOfWriteInsPlusOne);

		final SetupComponentPublicKeys setupComponentPublicKeys = createSetupComponentPublicKeys(context.getMaximumNumberOfSelections(),
				context.getMaximumNumberOfWriteInOptionsPlusOne(), numberOfWriteInsPlusOne);
		input = new VerifyKeyGenerationSchnorrProofsInput(setupComponentPublicKeys);

		verifyKeyGenerationSchnorrProofsAlgorithm = new VerifyKeyGenerationSchnorrProofsAlgorithm(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM);
	}

	private static SetupComponentPublicKeys createSetupComponentPublicKeys(final int maximumNumberOfSelections,
			final int maximumNumberOfWriteInOptionsPlusOne, final int numberOfWriteInsPlusOne) {
		final List<ControlComponentPublicKeys> controlComponentPublicKeys = IntStream.range(0, 4)
				.mapToObj(j -> new ControlComponentPublicKeys(
						j + 1, // due to zero indexing
						// pk_CCR and pi_pkCCR
						new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(maximumNumberOfSelections)),
						IntStream.range(0, maximumNumberOfSelections)
								.mapToObj(i -> new SchnorrProof(zqGroupGenerator.genRandomZqElementMember(),
										zqGroupGenerator.genRandomZqElementMember()))
								.collect(GroupVector.toGroupVector()),
						// EL_pk and pi_ELpk
						new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(maximumNumberOfWriteInOptionsPlusOne)),
						IntStream.range(0, maximumNumberOfWriteInOptionsPlusOne)
								.mapToObj(i -> new SchnorrProof(zqGroupGenerator.genRandomZqElementMember(),
										zqGroupGenerator.genRandomZqElementMember()))
								.collect(GroupVector.toGroupVector())))
				.toList();
		// EB_pk and pi_EB
		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = new ElGamalMultiRecipientPublicKey(
				gqGroupGenerator.genRandomGqElementVector(numberOfWriteInsPlusOne));
		final GroupVector<SchnorrProof, ZqGroup> electoralBoardSchnorrProofs = IntStream.range(0, numberOfWriteInsPlusOne)
				.mapToObj(i -> new SchnorrProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
				.collect(GroupVector.toGroupVector());

		// ignored fields for tests, needed only for SetupComponentPublicKeys creation.
		final ElGamal elGamal = ElGamalFactory.createElGamal();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodePublicKeys = controlComponentPublicKeys.stream()
				.map(ControlComponentPublicKeys::ccrjChoiceReturnCodesEncryptionPublicKey)
				.collect(GroupVector.toGroupVector());
		final ElGamalMultiRecipientPublicKey combinedCCrChoiceReturnCodesPublicKeys = elGamal.combinePublicKeys(ccrChoiceReturnCodePublicKeys);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> publicKeys = Streams.concat(
						controlComponentPublicKeys.stream()
								.map(ControlComponentPublicKeys::ccmjElectionPublicKey)
								.filter(ccmElectionPublicKey -> ccmElectionPublicKey.size() >= numberOfWriteInsPlusOne)
								.map(ccmElectionPublicKey ->
										new ElGamalMultiRecipientPublicKey(
												GroupVector.from(ccmElectionPublicKey.getKeyElements().subList(0, numberOfWriteInsPlusOne)))),
						Stream.of(electoralBoardPublicKey))
				.collect(GroupVector.toGroupVector());

		return new SetupComponentPublicKeys(controlComponentPublicKeys, electoralBoardPublicKey, electoralBoardSchnorrProofs,
				elGamal.combinePublicKeys(publicKeys), combinedCCrChoiceReturnCodesPublicKeys);
	}

	@Nested
	@DisplayName("Context with")
	class VerifyKeyGenerationSchnorrProofsContextTest {
		@Test
		@DisplayName("null parameters throws NullPointerException.")
		void nullParametersThrows() {
			assertAll(
					() -> assertThrows(NullPointerException.class,
							() -> new VerifyKeyGenerationSchnorrProofsContext(null, electionEventId, numberOfWriteInsPlusOne)),
					() -> assertThrows(NullPointerException.class,
							() -> new VerifyKeyGenerationSchnorrProofsContext(gqGroup, null, numberOfWriteInsPlusOne))
			);
		}

		@Test
		@DisplayName("invalid election event id throws FailedValidationException.")
		void invalidElectionEventIdThrows() {
			assertThrows(FailedValidationException.class,
					() -> new VerifyKeyGenerationSchnorrProofsContext(gqGroup, "not UUID", numberOfWriteInsPlusOne));
		}

		@Test
		@DisplayName("negative number of write ins + 1 throws IllegalArgumentException.")
		void invalidNumberOfWriteInsPlusOneThrows() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new VerifyKeyGenerationSchnorrProofsContext(gqGroup, electionEventId, -2));
			assertEquals("The number of write-ins for this election + 1 must be strictly positive.", Throwables.getRootCause(exception).getMessage());
		}
	}

	@Nested
	@DisplayName("Input with")
	class VerifyKeyGenerationSchnorrProofsInputTest {
		@Test
		@DisplayName("null parameters throws NullPointerException.")
		void nullParametersThrows() {
			assertThrows(NullPointerException.class, () -> new VerifyKeyGenerationSchnorrProofsInput(null));
		}
	}

	@Nested
	@DisplayName("Algorithm with")
	class VerifyKeyGenerationSchnorrProofsAlgorithmTest {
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
							() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(context, null))
			);
		}

		@Test
		@DisplayName("different groups throws IllegalArgumentException.")
		void differentGroupsThrows() {
			final VerifyKeyGenerationSchnorrProofsContext otherGroupContext = new VerifyKeyGenerationSchnorrProofsContext(otherGqGroup,
					electionEventId, numberOfWriteInsPlusOne);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(otherGroupContext, input));
			assertEquals("The context and input's public keys must have the same encryption group.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("different element size of CCR public keys and Schnorr proofs throws IllegalArgumentException.")
		void differentElementSizeCCRThrows() {
			final SetupComponentPublicKeys differentElementSizeSetupComponentPublicKeys = createSetupComponentPublicKeys(
					context.getMaximumNumberOfSelections() + 1, context.getMaximumNumberOfWriteInOptionsPlusOne(), numberOfWriteInsPlusOne);
			final VerifyKeyGenerationSchnorrProofsInput differentElementSizeInput = new VerifyKeyGenerationSchnorrProofsInput(
					differentElementSizeSetupComponentPublicKeys);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(context, differentElementSizeInput));
			assertEquals(
					"The size of the CCRj Choice Return Codes encryption keys and Schnorr proofs must be equal to the maximum number of selections.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("different element size of CCM public keys and Schnorr proofs throws IllegalArgumentException.")
		void differentElementSizeCCMThrows() {
			final SetupComponentPublicKeys differentElementSizeSetupComponentPublicKeys = createSetupComponentPublicKeys(
					context.getMaximumNumberOfSelections(), context.getMaximumNumberOfWriteInOptionsPlusOne() + 1, numberOfWriteInsPlusOne);
			final VerifyKeyGenerationSchnorrProofsInput differentElementSizeInput = new VerifyKeyGenerationSchnorrProofsInput(
					differentElementSizeSetupComponentPublicKeys);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(context, differentElementSizeInput));
			assertEquals(
					"The size of the CCMj election public keys and Schnorr proofs must be equal to the maximum number of write-in options + 1.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("different element size of EB public keys and Schnorr proofs throws IllegalArgumentException.")
		void differentElementSizeEBThrows() {
			final VerifyKeyGenerationSchnorrProofsContext differentElementSizeContext = new VerifyKeyGenerationSchnorrProofsContext(gqGroup,
					electionEventId, numberOfWriteInsPlusOne + 1);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(differentElementSizeContext, input));
			assertEquals("The size of the electoral board public key and Schnorr proofs must be equal to the number of write-ins + 1.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("invalid requires throws IllegalArgumentException.")
		void invalidRequiresThrows() {
			final int deltaBiggerThanMu = context.getMaximumNumberOfWriteInOptionsPlusOne() + 1;
			final VerifyKeyGenerationSchnorrProofsInput invalidRequiresInput = new VerifyKeyGenerationSchnorrProofsInput(
					createSetupComponentPublicKeys(context.getMaximumNumberOfSelections(), context.getMaximumNumberOfWriteInOptionsPlusOne(),
							deltaBiggerThanMu));
			final VerifyKeyGenerationSchnorrProofsContext invalidRequiresContext = new VerifyKeyGenerationSchnorrProofsContext(gqGroup,
					electionEventId, deltaBiggerThanMu);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(invalidRequiresContext, invalidRequiresInput));
			assertEquals(String.format(
							"The maximum supported number of write-ins + 1 must be between the number of write-ins + 1 and the maximum number of selections. [mu: %s, delta: %s, phi: %s]",
							context.getMaximumNumberOfWriteInOptionsPlusOne(), deltaBiggerThanMu, context.getMaximumNumberOfSelections()),
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("invalid CCR Schnorr proofs returns false.")
		void invalidCCRSchnorrProofsReturnsFalse() {
			when(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM.verifyCCSchnorrProofs(any(), any())).thenReturn(false, true, true);

			assertFalse(verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(context, input));
		}

		@Test
		@DisplayName("invalid CCM Schnorr proofs returns false.")
		void invalidCCMSchnorrProofsReturnsFalse() {
			when(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM.verifyCCSchnorrProofs(any(), any())).thenReturn(true, false, true);

			assertFalse(verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(context, input));
		}

		@Test
		@DisplayName("invalid EB Schnorr proofs returns false.")
		void invalidEBSchnorrProofsReturnsFalse() {
			when(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM.verifyCCSchnorrProofs(any(), any())).thenReturn(true, true, false);

			assertFalse(verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(context, input));
		}

		@Test
		@DisplayName("valid Schnorr proofs returns true.")
		void validSchnorrProofsReturnsTrue() {
			when(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM.verifyCCSchnorrProofs(any(), any())).thenReturn(true);

			assertTrue(verifyKeyGenerationSchnorrProofsAlgorithm.verifyKeyGenerationSchnorrProofs(context, input));
			verify(VERIFY_CC_SCHNORR_PROOFS_ALGORITHM, times(3)).verifyCCSchnorrProofs(any(), any());
		}
	}
}