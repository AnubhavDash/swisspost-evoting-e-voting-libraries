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

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;

/**
 * Implements the GetActualVotingOptions algorithm.
 */
public class GetActualVotingOptionsAlgorithm {

	/**
	 * @param primesMappingTable   pTable, the primes mapping table of size n. Must be non-null. {@link PrimesMappingTableEntry} constructor validates
	 *                             the actual voting option.
	 * @param encodedVotingOptions (p&#771;<sub>0</sub>, ..., p&#771;<sub>m'-1</sub>), the encoded voting options. Must be non-null and a subset of
	 *                             the pTable's encoded voting options. All encoded voting options must be distinct.
	 * @return (v<sub>0</sub>, ..., v<sub>m-1</sub>), the list of actual voting options.
	 * @throws NullPointerException     if any input is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the inputs don't have the same group.</li>
	 *                                      <li>m_prime is strictly bigger than n.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public List<String> getActualVotingOptions(final PrimesMappingTable primesMappingTable,
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		checkNotNull(encodedVotingOptions);
		checkNotNull(primesMappingTable);
		checkArgument(encodedVotingOptions.isEmpty() || primesMappingTable.getPTable().getGroup().equals(encodedVotingOptions.getGroup()),
				"The groups of the primes mapping table and the encoded voting options must be equal.");

		// Input
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTable = primesMappingTable.getPTable();
		final GroupVector<PrimeGqElement, GqGroup> p_vector = encodedVotingOptions;

		final int m_prime = p_vector.size();
		final int n = primesMappingTable.size(); // Guaranteed to be strictly positive by the Object itself.

		// Require
		checkArgument(m_prime <= n,
				"The size of the encoded voting options must be smaller or equal to the size of the primes mapping table. [m_prime: %s, n: %s]",
				m_prime, n);
		checkArgument(hasNoDuplicates(p_vector), "The encoded voting options must all be distinct.");
		final Set<PrimeGqElement> pTable_p_vector = pTable.stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(Collectors.toSet());
		checkArgument(pTable_p_vector.containsAll(p_vector),
				"The encoded voting options must be a subset of the primes mapping table's encoded voting options.");

		// Operation
		if (m_prime == 0) {
			// m <- n
			return pTable.stream()
					.map(PrimesMappingTableEntry::actualVotingOption)
					.toList();
		} else {
			// m <- m'
			return p_vector.stream()
					.map(primesMappingTable::getPrimesMappingTableEntry)
					.map(PrimesMappingTableEntry::actualVotingOption)
					.toList();
		}
	}

}