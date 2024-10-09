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

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Regroups the input values needed by the VerifyCCSchnorrProofs algorithm.
 *
 * <ul>
 *     <li>pk<sub>CC</sub>, the vector of public keys. Not null.</li>
 *     <li>&pi;<sub>pkCC</sub>, the vector of Schnorr proofs of knowledge. Not null.</li>
 *     <li>i<sub>aux</sub>, the additional information. Not null and a list of valid non blank UTF8 strings.</li>
 * </ul>
 */
public record VerifyCCSchnorrProofsInput(GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccPublicKeys,
										 GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> ccSchnorrProofs,
										 List<String> additionalInformation) {

	public VerifyCCSchnorrProofsInput {
		checkNotNull(ccPublicKeys);
		checkNotNull(ccSchnorrProofs);

		additionalInformation = checkNotNull(additionalInformation).stream()
				.map(Validations::validateNonBlankUCS)
				.toList();

		checkArgument(ccPublicKeys.getGroup().hasSameOrderAs(ccSchnorrProofs.getGroup()),
				"The groups of the CC public keys and the CC Schnorr proofs must be of same order.");
		checkArgument(ccPublicKeys.size() == ccSchnorrProofs.size(),
				"The size of the CC public keys must be equal to the size of the CC Schnorr proofs.");
		checkArgument(ccPublicKeys.getElementSize() == ccSchnorrProofs.getElementSize(),
				"The CC public keys and the CC Schnorr proofs must be of same size.");
	}

	@Override
	public List<String> additionalInformation() {
		return List.copyOf(additionalInformation);
	}
}
