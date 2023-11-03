/*
 * (c) Copyright 2023 Swiss Post Ltd.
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
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Regroups the context values needed by the VerifyCCSchnorrProofs algorithm.
 *
 * <ul>
 *     <li>encryptionGroup, the encryption group. Not null.</li>
 *     <li>ee, the election event id. Not null and valid UUID.</li>
 *     <li>N<sub>V</sub>, the number of components to verify. Equal to 1 or the number of control components.</li>
 *     <li>N<sub>pk</sub>, the number of elements of the public key. Strictly positive.</li>
 * </ul>
 */
public record VerifyCCSchnorrProofsContext(GqGroup encryptionGroup,
										   String electionEventId,
										   int numberOfComponentsToVerify,
										   int numberOfElementsOfPublicKey) {

	public VerifyCCSchnorrProofsContext {
		checkNotNull(encryptionGroup);
		validateUUID(electionEventId);

		checkArgument(numberOfComponentsToVerify == 1 || numberOfComponentsToVerify == NODE_IDS.size(),
				"The number of components to verify must be equal to 1 or %s. [numberOfComponentsToVerify: %s]", NODE_IDS.size(),
				numberOfComponentsToVerify);
		checkArgument(numberOfElementsOfPublicKey > 0,
				"The number of elements of public keys must be strictly positive. [numberOfElementsOfPublicKey: %s]", numberOfElementsOfPublicKey);
	}
}
