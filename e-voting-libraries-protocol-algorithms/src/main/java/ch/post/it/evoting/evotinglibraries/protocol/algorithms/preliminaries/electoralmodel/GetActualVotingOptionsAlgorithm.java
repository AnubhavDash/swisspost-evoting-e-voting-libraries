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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.IntStream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;

/**
 * Implements the GetActualVotingOptions algorithm.
 */
final class GetActualVotingOptionsAlgorithm {

	/**
	 * @param primesMappingTable   pTable=((v<sub>0</sub>, p&#771;<sub>0</sub>, &#963;<sub>0</sub>, &#964;<sub>0</sub>),...,(v<sub>n-1</sub>,
	 *                             p&#771;<sub>n-1</sub>, &#963;<sub>n-1</sub>, &#964;<sub>n-1</sub>)), the primes mapping table. Must be non-null.
	 * @param encodedVotingOptions (p&#771;'<sub>0</sub>, ..., p&#771;'<sub>m'-1</sub>), the encoded voting options. Must be non-null and a subset of
	 *                             the pTable's encoded voting options. All encoded voting options must be distinct.
	 * @return &#40;v'<sub>0</sub>, ..., v'<sub>m-1</sub>&#41;, the list of actual voting options.
	 * @throws NullPointerException     if any input is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the context and input have different groups</li>
	 *                                      <li>m' is negative</li>
	 *                                      <li>m' is strictly greater than n</li>
	 *                                      <li>any v'<sub>i</sub> &notin; pTable</li>
	 *                                      <li>any v'<sub>i</sub> = v'<sub>k</sub>, i&ne;k</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	ImmutableList<ActualVotingOption> getActualVotingOptions(final PrimesMappingTable primesMappingTable,
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		checkNotNull(primesMappingTable);
		checkNotNull(encodedVotingOptions);

		// Cross-group check.
		checkArgument(encodedVotingOptions.isEmpty() || primesMappingTable.getEncryptionGroup().equals(encodedVotingOptions.getGroup()),
				"The context and input must have the same encryption group.");

		// Context.
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTable = primesMappingTable.pTable();

		// Input.
		final GroupVector<PrimeGqElement, GqGroup> p_tilde_prime_vector = encodedVotingOptions;

		// Require.
		final int m_prime = p_tilde_prime_vector.size();
		final int n = pTable.size();
		checkArgument(0 <= m_prime, "The size of the encoded voting options must be greater than or equal to zero. [m': %s]",
				m_prime); // Guaranteed to be true due to the fact a list size cannot be negative.
		checkArgument(m_prime <= n,
				"The size of the encoded voting options must be smaller or equal to the size of the primes mapping table. [m': %s, n: %s]", m_prime,
				n);
		checkArgument(p_tilde_prime_vector.stream()
				.parallel()
				.allMatch(p_i_tilde_prime -> pTable.stream()
						.map(PrimesMappingTableEntry::encodedVotingOption)
						.anyMatch(p_i_tilde_prime::equals)), "Each encoded voting option must be part of the pTable.");
		checkArgument(hasNoDuplicates(p_tilde_prime_vector), "All encoded voting options must be distinct.");

		// Operation.
		if (m_prime == 0) {
			final int m = n;

			return pTable.stream()
					.limit(m)
					.map(PrimesMappingTableEntry::actualVotingOption)
					.collect(toImmutableList());
		} else {
			final int m = m_prime;

			return IntStream.range(0, m)
					.mapToObj(i -> primesMappingTable.getPrimesMappingTableEntry(p_tilde_prime_vector.get(i)).actualVotingOption())
					.collect(toImmutableList());
		}
	}

}
