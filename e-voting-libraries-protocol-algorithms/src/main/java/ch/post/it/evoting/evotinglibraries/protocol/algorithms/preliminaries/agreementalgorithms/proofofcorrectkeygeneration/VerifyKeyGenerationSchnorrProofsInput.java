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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.agreementalgorithms.proofofcorrectkeygeneration;

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;

/**
 * Regroups the input values needed by the VerifyKeyGenerationSchnorrProofs algorithm.
 *
 * <ul>
 *     <li>pk<sub>CCR</sub>, the CCR Choice Return Codes encryption public keys. Not null.</li>
 *     <li>&pi;<sub>pkCCR</sub>, the CCR Schnorr proofs of knowledge. Not null.</li>
 *     <li>EL<sub>pk</sub>, the CCM election public keys. Not null.</li>
 *     <li>&pi;<sub>ELpk</sub>, the CCM Schnorr proofs of knowledge. Not null.</li>
 *     <li>EB<sub>pk</sub>, the electoral board public key. Not Null.</li>
 *     <li>&pi;<sub>EB</sub>, the electoral board Schnorr proofs of knowledge. Not Null.</li>
 * </ul>
 */
public class VerifyKeyGenerationSchnorrProofsInput {

	private final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccrChoiceReturnCodesEncryptionPublicKeys;
	private final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> ccrSchnorrProofs;
	private final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys;
	private final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> ccmSchnorrProofs;
	private final ElGamalMultiRecipientPublicKey electoralBoardPublicKey;
	private final GroupVector<SchnorrProof, ZqGroup> electoralBoardSchnorrProofs;

	public VerifyKeyGenerationSchnorrProofsInput(final SetupComponentPublicKeys setupComponentPublicKeys) {
		checkNotNull(setupComponentPublicKeys);

		this.ccrChoiceReturnCodesEncryptionPublicKeys = setupComponentPublicKeys.combinedControlComponentPublicKeys().stream()
				.map(ControlComponentPublicKeys::ccrjChoiceReturnCodesEncryptionPublicKey)
				.collect(GroupVector.toGroupVector());
		this.ccrSchnorrProofs = setupComponentPublicKeys.combinedControlComponentPublicKeys().stream()
				.map(ControlComponentPublicKeys::ccrjSchnorrProofs)
				.collect(GroupVector.toGroupVector());
		this.ccmElectionPublicKeys = setupComponentPublicKeys.combinedControlComponentPublicKeys().stream()
				.map(ControlComponentPublicKeys::ccmjElectionPublicKey)
				.collect(GroupVector.toGroupVector());
		this.ccmSchnorrProofs = setupComponentPublicKeys.combinedControlComponentPublicKeys().stream()
				.map(ControlComponentPublicKeys::ccmjSchnorrProofs)
				.collect(GroupVector.toGroupVector());
		this.electoralBoardPublicKey = setupComponentPublicKeys.electoralBoardPublicKey();
		this.electoralBoardSchnorrProofs = setupComponentPublicKeys.electoralBoardSchnorrProofs();

		// the cross-checks are done in the SetupComponentPublicKeys and ControlComponentPublicKeys constructor.
	}

	public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getCcrChoiceReturnCodesEncryptionPublicKeys() {
		return ccrChoiceReturnCodesEncryptionPublicKeys;
	}

	public GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> getCcrSchnorrProofs() {
		return ccrSchnorrProofs;
	}

	public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getCcmElectionPublicKeys() {
		return ccmElectionPublicKeys;
	}

	public GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> getCcmSchnorrProofs() {
		return ccmSchnorrProofs;
	}

	public ElGamalMultiRecipientPublicKey getElectoralBoardPublicKey() {
		return electoralBoardPublicKey;
	}

	public GroupVector<SchnorrProof, ZqGroup> getElectoralBoardSchnorrProofs() {
		return electoralBoardSchnorrProofs;
	}
}
