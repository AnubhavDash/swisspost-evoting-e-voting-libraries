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

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionObjectValidations;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Implements the GetEncodedVotingOptions algorithm.
 */
public class GetEncodedVotingOptionsAlgorithm {

	/**
	 * @param primesMappingTable  pTable, the primes mapping table of size n. Must be non-null. {@link PrimesMappingTableEntry} constructor validates
	 *                            the actual voting option.
	 * @param actualVotingOptions (v<sub>0</sub>, ..., v<sub>m'-1</sub>), the actual voting options. Must be non-null and a subset of the pTable's
	 *                            actual voting options. All actual voting options must be valid xs:token.
	 * @return (p&#771;<sub>0</sub>, ..., p&#771;<sub>m-1</sub>), the list of encoded voting options.
	 * @throws NullPointerException      if any input is null.
	 * @throws IllegalArgumentException  if m_prime is strictly bigger than n.
	 * @throws FailedValidationException if any actual voting option is not a valid xs:token.
	 */
	@SuppressWarnings("java:S117")
	public GroupVector<PrimeGqElement, GqGroup> getEncodedVotingOptions(final PrimesMappingTable primesMappingTable,
			final List<String> actualVotingOptions) {
		checkNotNull(primesMappingTable);
		checkNotNull(actualVotingOptions);

		// Input
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTable = primesMappingTable.getPTable();
		final List<String> v_vector = List.copyOf(actualVotingOptions);
		v_vector.stream().parallel().forEach(ElectionObjectValidations::validateActualVotingOption);

		final int m_prime = v_vector.size();
		final int n = primesMappingTable.size(); // Guaranteed to be strictly positive by the Object itself.

		// Require
		checkArgument(m_prime <= n,
				"The size of the actual voting options must be smaller or equal to the size of the primes mapping table. [m_prime: %s, n: %s]",
				m_prime, n);
		final List<String> pTable_v_vector = new ArrayList<>(pTable.stream()
				.map(PrimesMappingTableEntry::actualVotingOption)
				.toList());
		// We remove each element to treat duplicate actual voting options. The method remove will return true if the element is present in the list.
		final List<String> actualVotingOptionsInPTable = v_vector.stream().filter(pTable_v_vector::remove).toList();
		checkArgument(actualVotingOptionsInPTable.size() == v_vector.size(),
				"The actual voting options must be a subset of the primes mapping table's actual voting options.");

		// Operation
		if (m_prime == 0) {
			// m <- n
			return pTable.stream()
					.map(PrimesMappingTableEntry::encodedVotingOption)
					.collect(GroupVector.toGroupVector());
		} else {
			// m <- m'
			return pTable.stream()
					.filter(pTableEntry -> v_vector.contains(pTableEntry.actualVotingOption()))
					.map(PrimesMappingTableEntry::encodedVotingOption)
					.collect(GroupVector.toGroupVector());
		}
	}

}