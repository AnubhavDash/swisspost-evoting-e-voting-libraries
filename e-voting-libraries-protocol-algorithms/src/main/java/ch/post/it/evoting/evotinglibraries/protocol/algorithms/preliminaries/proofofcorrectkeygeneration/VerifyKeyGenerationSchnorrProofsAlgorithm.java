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

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;

/**
 * Implements the VerifyKeyGenerationSchnorrProofs algorithm.
 */
public class VerifyKeyGenerationSchnorrProofsAlgorithm {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyKeyGenerationSchnorrProofsAlgorithm.class);

	private final VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm;

	public VerifyKeyGenerationSchnorrProofsAlgorithm(final VerifyCCSchnorrProofsAlgorithm verifyCCSchnorrProofsAlgorithm) {
		this.verifyCCSchnorrProofsAlgorithm = verifyCCSchnorrProofsAlgorithm;
	}

	/**
	 * Verifies the CCRj, CCMj and Electoral Board Schnorr proofs of knowledge.
	 *
	 * @param context the context for the VerifyKeyGenerationSchnorrProofs algorithm. Must be non-null.
	 * @param input   the input for the VerifyKeyGenerationSchnorrProofs algorithm. Must be non-null.
	 * @return true if all proofs are valid, false otherwise.
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyKeyGenerationSchnorrProofs(final VerifyKeyGenerationSchnorrProofsContext context,
			final VerifyKeyGenerationSchnorrProofsInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Cross-group check.
		checkArgument(context.getEncryptionGroup().equals(input.getCcrjChoiceReturnCodesEncryptionKeys().getGroup()),
				"The context and input's public keys must have the same encryption group.");

		// Context.
		final GqGroup group = context.getEncryptionGroup();
		final int phi = context.getMaximumNumberOfSelections();
		final int mu = context.getMaximumNumberOfWriteInOptionsPlusOne();
		final int delta = context.getNumberOfWriteInsPlusOne();
		final String ee = context.getElectionEventId();

		// Input.
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> pk_CCR = input.getCcrjChoiceReturnCodesEncryptionKeys();
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_pkCCR = input.getCcrjSchnorrProofs();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> EL_pk = input.getCcmjElectionPublicKeys();
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_ELpk = input.getCcmjSchnorrProofs();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> EB_pk = GroupVector.of(input.getElectoralBoardPublicKey());
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_EB = GroupVector.of(input.getElectoralBoardSchnorrProofs());

		// Cross-checks.
		checkArgument(pk_CCR.getElementSize() == phi && pi_pkCCR.getElementSize() == phi,
				"The size of the CCRj Choice Return Codes encryption keys and Schnorr proofs must be equal to the maximum number of selections.");
		checkArgument(EL_pk.getElementSize() == mu && pi_ELpk.getElementSize() == mu,
				"The size of the CCMj election public keys and Schnorr proofs must be equal to the maximum number of write-in options + 1.");
		checkArgument(EB_pk.get(0).size() == delta && pi_EB.get(0).size() == delta,
				"The size of the electoral board public key and Schnorr proofs must be equal to the number of write-ins + 1.");

		// Require.
		checkArgument(delta <= mu && mu <= phi, "The maximum supported number of write-ins + 1 must be between the number of "
				+ "write-ins + 1 and the maximum number of selections. [mu: %s, delta: %s, phi: %s]", mu, delta, phi);

		// Operation.
		final VerifyCCSchnorrProofsContext verifyCcrjSchnorrProofsContext = new VerifyCCSchnorrProofsContext(group, ee, NODE_IDS.size(), phi);
		final VerifyCCSchnorrProofsInput verifyCcrjSchnorrProofsInput = new VerifyCCSchnorrProofsInput(pk_CCR, pi_pkCCR, "GenKeysCCR");
		final boolean verifSchnorrCCR = verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(verifyCcrjSchnorrProofsContext,
				verifyCcrjSchnorrProofsInput);
		if (!verifSchnorrCCR) {
			LOGGER.error("The CCRj Schnorr proofs of knowledge are invalid. [electionEventId: {}]", ee);
		}

		final VerifyCCSchnorrProofsContext verifyCcmjSchnorrProofsContext = new VerifyCCSchnorrProofsContext(group, ee, NODE_IDS.size(), mu);
		final VerifyCCSchnorrProofsInput verifyCcmjSchnorrProofsInput = new VerifyCCSchnorrProofsInput(EL_pk, pi_ELpk, "SetupTallyCCM");
		final boolean verifSchnorrCCM = verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(verifyCcmjSchnorrProofsContext,
				verifyCcmjSchnorrProofsInput);
		if (!verifSchnorrCCM) {
			LOGGER.error("The CCMj Schnorr proofs of knowledge are invalid. [electionEventId: {}]", ee);
		}

		final VerifyCCSchnorrProofsContext verifyEBSchnorrProofsContext = new VerifyCCSchnorrProofsContext(group, ee, 1, delta);
		final VerifyCCSchnorrProofsInput verifyEBSchnorrProofsInput = new VerifyCCSchnorrProofsInput(EB_pk, pi_EB, "SetupTallyEB");
		final boolean verifSchnorrEB = verifyCCSchnorrProofsAlgorithm.verifyCCSchnorrProofs(verifyEBSchnorrProofsContext, verifyEBSchnorrProofsInput);
		if (!verifSchnorrEB) {
			LOGGER.error("The electoral board Schnorr proofs of knowledge are invalid. [electionEventId: {}]", ee);
		}

		return verifSchnorrCCR && verifSchnorrCCM && verifSchnorrEB;
	}
}