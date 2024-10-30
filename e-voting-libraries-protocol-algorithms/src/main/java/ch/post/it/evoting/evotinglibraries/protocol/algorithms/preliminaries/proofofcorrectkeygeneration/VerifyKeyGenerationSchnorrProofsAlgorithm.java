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

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.cryptoprimitives.collection.AuxiliaryInformation;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electioneventcontext.GetHashElectionEventContextAlgorithm;

/**
 * Implements the VerifyKeyGenerationSchnorrProofs algorithm.
 */
public class VerifyKeyGenerationSchnorrProofsAlgorithm {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyKeyGenerationSchnorrProofsAlgorithm.class);

	private final VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm;
	private final GetHashElectionEventContextAlgorithm getHashElectionEventContextAlgorithm;

	public VerifyKeyGenerationSchnorrProofsAlgorithm(final VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm,
			final GetHashElectionEventContextAlgorithm getHashElectionEventContextAlgorithm) {
		this.verifyCCSchnorrProofsAlgorithm = verifyCCSchnorrProofsAlgorithm;
		this.getHashElectionEventContextAlgorithm = getHashElectionEventContextAlgorithm;
	}

	/**
	 * Verifies the CCR, CCM and Electoral Board Schnorr proofs of knowledge.
	 *
	 * @param electionEventContext election event context, the {@link ElectionEventContext}. Must be non-null.
	 * @param input                the {@link VerifyKeyGenerationSchnorrProofsInput}. Must be non-null.
	 * @return true if all proofs are valid, false otherwise.
	 * @throws NullPointerException     if the context or input is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the context and the input do not have the same group.</li>
	 *                                      <li>the size of the CCR Choice Return Codes encryption keys is not equal to the maximum number of selections.</li>
	 *                                      <li>the size of the CCM election public keys is not equal to the maximum number of write-ins + 1.</li>
	 *                                      <li>the size of the electoral board public key is not equal to the maximum number of write-ins + 1.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyKeyGenerationSchnorrProofs(final ElectionEventContext electionEventContext,
			final VerifyKeyGenerationSchnorrProofsInput input) {
		checkNotNull(electionEventContext);
		checkNotNull(input);

		// Cross-group check.
		checkArgument(electionEventContext.encryptionGroup().equals(input.getCcrChoiceReturnCodesEncryptionPublicKeys().getGroup()),
				"The context and input's public keys must have the same encryption group.");

		// Context.
		final GqGroup p_q_g = electionEventContext.encryptionGroup();
		final String ee = electionEventContext.electionEventId();
		final int psi_max = electionEventContext.maximumNumberOfSelections();
		final int delta_max = electionEventContext.maximumNumberOfWriteInsPlusOne();

		// Input.
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> pk_CCR = input.getCcrChoiceReturnCodesEncryptionPublicKeys();
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_pkCCR = input.getCcrSchnorrProofs();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> EL_pk = input.getCcmElectionPublicKeys();
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_ELpk = input.getCcmSchnorrProofs();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> EB_pk = GroupVector.of(input.getElectoralBoardPublicKey());
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_EB = GroupVector.of(input.getElectoralBoardSchnorrProofs());

		// Cross-checks.
		checkArgument(pk_CCR.getElementSize() == psi_max,
				"The size of the CCR Choice Return Codes encryption keys and Schnorr proofs must be equal to the maximum number of selections.");
		checkArgument(EL_pk.getElementSize() == delta_max,
				"The size of the CCM election public keys and Schnorr proofs must be equal to the maximum number of write-ins + 1.");
		checkArgument(EB_pk.getElementSize() == delta_max,
				"The size of the electoral board public key and Schnorr proofs must be equal to the maximum number of write-ins + 1.");

		// Operation.
		final String hContext = getHashElectionEventContextAlgorithm.getHashElectionEventContext(electionEventContext);

		final VerifyCCSchnorrProofsContext verifyCcrSchnorrProofsContext = new VerifyCCSchnorrProofsContext(p_q_g, ControlComponentNode.ids().size(),
				psi_max);
		final VerifyCCSchnorrProofsInput verifyCcrSchnorrProofsInput = new VerifyCCSchnorrProofsInput(pk_CCR, pi_pkCCR,
				AuxiliaryInformation.of(ee, "GenKeysCCR"));
		final boolean verifSchnorrCCR = verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(verifyCcrSchnorrProofsContext,
				verifyCcrSchnorrProofsInput);
		if (!verifSchnorrCCR) {
			LOGGER.error("The CCR Schnorr proofs of knowledge are invalid. [electionEventId: {}]", ee);
		}

		final VerifyCCSchnorrProofsContext verifyCcmSchnorrProofsContext = new VerifyCCSchnorrProofsContext(p_q_g, ControlComponentNode.ids().size(),
				delta_max);
		final VerifyCCSchnorrProofsInput verifyCcmSchnorrProofsInput = new VerifyCCSchnorrProofsInput(EL_pk, pi_ELpk,
				AuxiliaryInformation.of(hContext, "SetupTallyCCM"));
		final boolean verifSchnorrCCM = verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(verifyCcmSchnorrProofsContext,
				verifyCcmSchnorrProofsInput);
		if (!verifSchnorrCCM) {
			LOGGER.error("The CCM Schnorr proofs of knowledge are invalid. [electionEventId: {}]", ee);
		}

		final VerifyCCSchnorrProofsContext verifyEBSchnorrProofsContext = new VerifyCCSchnorrProofsContext(p_q_g, 1, delta_max);
		final VerifyCCSchnorrProofsInput verifyEBSchnorrProofsInput = new VerifyCCSchnorrProofsInput(EB_pk, pi_EB,
				AuxiliaryInformation.of(hContext, "SetupTallyEB"));
		final boolean verifSchnorrEB = verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(verifyEBSchnorrProofsContext, verifyEBSchnorrProofsInput);
		if (!verifSchnorrEB) {
			LOGGER.error("The electoral board Schnorr proofs of knowledge are invalid. [electionEventId: {}]", ee);
		}

		return verifSchnorrCCR && verifSchnorrCCM && verifSchnorrEB;
	}
}
