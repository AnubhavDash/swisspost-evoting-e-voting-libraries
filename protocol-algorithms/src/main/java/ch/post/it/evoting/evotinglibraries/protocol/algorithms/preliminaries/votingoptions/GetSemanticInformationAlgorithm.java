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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTable;
import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTableEntry;

/**
 * Implements the GetSemanticInformation algorithm.
 */
public class GetSemanticInformationAlgorithm {

	/**
	 * @param primesMappingTable pTable, the primes mapping table of size n. Must be non-null. {@link PrimesMappingTableEntry} constructor validates
	 *                           the actual voting option.
	 * @return (sigma<sub>0</sub>, ..., sigma<sub>m-1</sub>), the list of semantic information.
	 * @throws NullPointerException if any input is null.
	 */
	public List<String> getSemanticInformation(final PrimesMappingTable primesMappingTable) {
		checkNotNull(primesMappingTable);

		// Operation
		return primesMappingTable.getPTable().stream()
				.map(PrimesMappingTableEntry::semanticInformation)
				.toList();
	}

}