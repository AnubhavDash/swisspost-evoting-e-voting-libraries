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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.IntStream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.validations.ActualVotingOptionsValidation;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Implements the GetEncodedVotingOptions algorithm.
 */
final class GetEncodedVotingOptionsAlgorithm {

	/**
	 * @param primesMappingTable  pTable=((v<sub>0</sub>, p&#771;<sub>0</sub>, &#963;<sub>0</sub>, &#964;<sub>0</sub>),...,(v<sub>n-1</sub>,
	 *                            p&#771;<sub>n-1</sub>, &#963;<sub>n-1</sub>, &#964;<sub>n-1</sub>)), the primes mapping table. Must be non-null.
	 * @param actualVotingOptions (v'<sub>0</sub>, ..., v'<sub>m'-1</sub>), the actual voting options. Must be non-null and a subset of the pTable's
	 *                            actual voting options. All actual voting options must be valid xs:token.
	 * @return &#40;p&#771;'<sub>0</sub>, ..., p&#771;'<sub>m-1</sub>&#41;, the list of encoded voting options.
	 * @throws NullPointerException      if any input is null.
	 * @throws IllegalArgumentException  if
	 *                                   <ul>
	 *                                       <li>m' is negative</li>
	 *                                       <li>m' is strictly greater than n</li>
	 *                                       <li>any v'<sub>i</sub>&notin; pTable</li>
	 *                                       <li>any v'<sub>i</sub>=v'<sub>k</sub>, i&ne;k</li>
	 *                                   </ul>
	 * @throws FailedValidationException if any actual voting option is not a valid xs:token.
	 */
	@SuppressWarnings("java:S117")
	GroupVector<PrimeGqElement, GqGroup> getEncodedVotingOptions(final PrimesMappingTable primesMappingTable,
			final ImmutableList<String> actualVotingOptions) {
		checkNotNull(primesMappingTable);
		checkNotNull(actualVotingOptions);

		// Context.
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTable = primesMappingTable.getPTable();

		// Input.
		final ImmutableList<String> v_prime_vector = actualVotingOptions.stream()
				.map(ActualVotingOptionsValidation::validate)
				.collect(toImmutableList());

		// Require.
		final int m_prime = v_prime_vector.size();
		final int n = pTable.size();
		checkArgument(0 <= m_prime, "The size of the actual voting options must be greater than or equal to zero. [m': %s]",
				m_prime); // Guaranteed to be true due to the fact a list size cannot be negative.
		checkArgument(m_prime <= n,
				"The size of the actual voting options must be smaller or equal to the size of the primes mapping table. [m': %s, n: %s]", m_prime,
				n);
		checkArgument(v_prime_vector.stream()
				.parallel()
				.allMatch(v_i_prime -> pTable.stream()
						.map(PrimesMappingTableEntry::actualVotingOption)
						.anyMatch(v_i_prime::equals)), "Each actual voting option must be part of the pTable.");
		checkArgument(hasNoDuplicates(v_prime_vector), "All actual voting options must be distinct.");

		// Operation.
		if (m_prime == 0) {
			final int m = n;

			return pTable.stream()
					.limit(m)
					.map(PrimesMappingTableEntry::encodedVotingOption)
					.collect(GroupVector.toGroupVector());
		} else {
			final int m = m_prime;

			return IntStream.range(0, m)
					.mapToObj(i -> primesMappingTable.getPrimesMappingTableEntry(v_prime_vector.get(i)).encodedVotingOption())
					.collect(GroupVector.toGroupVector());
		}
	}

}
