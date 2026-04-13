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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixonline;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Regroups the context values needed by the GetMixnetInitialCiphertexts algorithm.
 *
 * <ul>
 *     <li>(p, q, g), the encryption group. Not null.</li>
 *     <li>N<sub>E</sub>, the number of eligible voters. Strictly positive.</li>
 *     <li>&delta;, the number of allowed write-ins + 1 for this specific ballot box. In range [1, &delta;<sub>sup</sub>].</li>
 *     <li>EL<sub>pk</sub>, the election public key. Not null.</li>
 * </ul>
 */
public record GetMixnetInitialCiphertextsContext(GqGroup encryptionGroup,
												 int numberOfEligibleVoters,
												 int numberOfWriteInsPlusOne,
												 ElGamalMultiRecipientPublicKey electionPublicKey) {

	public GetMixnetInitialCiphertextsContext {
		checkNotNull(encryptionGroup);
		checkNotNull(electionPublicKey);

		checkArgument(numberOfEligibleVoters > 0, "The number of eligible voters must be strictly positive.");

		checkArgument(numberOfWriteInsPlusOne > 0, "The number of write-ins + 1 must be strictly positive.");
		checkArgument(numberOfWriteInsPlusOne <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1,
				"The number of write-ins + 1 must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				numberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);

		checkArgument(encryptionGroup.equals(electionPublicKey.getGroup()), "The election public key's group must be equal to the encryption group.");
		final int delta_max = electionPublicKey.size();
		checkArgument(numberOfWriteInsPlusOne <= delta_max,
				"The election public key must have at least as many elements as the number of write-ins + 1. [delta: %s, delta_max: %s]",
				numberOfWriteInsPlusOne, delta_max);
	}
}
