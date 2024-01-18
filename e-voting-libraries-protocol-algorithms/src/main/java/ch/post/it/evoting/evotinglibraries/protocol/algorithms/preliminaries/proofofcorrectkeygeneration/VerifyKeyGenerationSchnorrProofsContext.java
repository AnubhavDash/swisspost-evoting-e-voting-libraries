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

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Regroups the context values needed by the VerifyKeyGenerationSchnorrProofs algorithm.
 *
 * <ul>
 *     <li>(p, q, g), the encryption group. Not null.</li>
 *     <li>ee, the election event ID. Not null and a valid UUID.</li>
 *     <li>&psi;<sub>max</sub>, the maximum number of selections. In range (0, &phi;].</li>
 *     <li>&delta;, the maximum number of write-ins + 1. In range (0, &mu;].</li>
 * </ul>
 */
public class VerifyKeyGenerationSchnorrProofsContext {

	private final GqGroup encryptionGroup;
	private final int maximumNumberOfSelections;
	private final int maximumNumberOfWriteInsPlusOne;
	private final String electionEventId;

	public VerifyKeyGenerationSchnorrProofsContext(final GqGroup encryptionGroup, final String electionEventId, final int maximumNumberOfSelections,
			final int maximumNumberOfWriteInsPlusOne) {
		checkNotNull(encryptionGroup);
		validateUUID(electionEventId);

		checkArgument(maximumNumberOfSelections > 0, "The maximum number of selections must be strictly positive.");
		checkArgument(maximumNumberOfSelections <= MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS,
				"The maximum number of selections must be smaller or equal to phi. [psi_max: %s, phi: %s]", maximumNumberOfSelections,
				MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS);
		checkArgument(maximumNumberOfWriteInsPlusOne > 0, "The maximum number of write-ins + 1 must be strictly positive.");
		checkArgument(maximumNumberOfWriteInsPlusOne <= MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS + 1,
				"The maximum number of write-ins + 1 must be smaller or equal to mu. [delta: %s, mu: %s]", maximumNumberOfWriteInsPlusOne,
				MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS + 1);

		this.encryptionGroup = encryptionGroup;
		this.maximumNumberOfSelections = maximumNumberOfSelections;
		this.maximumNumberOfWriteInsPlusOne = maximumNumberOfWriteInsPlusOne;
		this.electionEventId = electionEventId;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public int getMaximumNumberOfSelections() {
		return maximumNumberOfSelections;
	}

	public int getMaximumNumberOfWriteInsPlusOne() {
		return maximumNumberOfWriteInsPlusOne;
	}

	public String getElectionEventId() {
		return electionEventId;
	}
}
