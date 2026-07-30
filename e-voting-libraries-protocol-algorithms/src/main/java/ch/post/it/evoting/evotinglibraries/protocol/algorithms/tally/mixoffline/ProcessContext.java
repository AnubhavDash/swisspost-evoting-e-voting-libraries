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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.election.NumberOfSelectionsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;

/**
 * Represents the context values needed by the ProcessPlaintexts, ProcessInvalidEncoding, and VerifyProcessPlaintexts algorithms.
 *
 * <ul>
 *     <li>(p, q, g), the encryption group. Not null.</li>
 *     <li>pTable, the primes mapping table. Not null.</li>
 *     <li>&psi;, the number of selections vector. Not null</li>
 *     <li>pg, the presentation groups vector. Not null.</li>
 * </ul>
 */
public record ProcessContext(GqGroup encryptionGroup,
							 PrimesMappingTable primesMappingTable,
							 NumberOfSelectionsVector numberOfSelectionsVector,
                             PresentationGroupsVector presentationGroupsVector) {

	public ProcessContext {
		checkNotNull(encryptionGroup);
		checkNotNull(primesMappingTable);
		checkNotNull(numberOfSelectionsVector);
		checkNotNull(presentationGroupsVector);

		checkArgument(primesMappingTable.getEncryptionGroup().equals(encryptionGroup),
				"The primes mapping table's entries must belong to the encryption group.");

		final int t = numberOfSelectionsVector.size();
		checkArgument(t == presentationGroupsVector.size(),
				"The size of the number of selections vector and the size of the presentation groups vector must be equal. [numberOfSelectionsVectorSize: %s, presentationGroupsVectorSize: %s]",
				t, presentationGroupsVector.size());
	}
}
