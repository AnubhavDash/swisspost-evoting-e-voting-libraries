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

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.VotingOptionType;

/**
 * Implements the GetPresentationGroup algorithm.
 */
final class GetPresentationGroupAlgorithm {

	/**
	 * @param primesMappingTable pTable=((v<sub>0</sub>, p&#771;<sub>0</sub>, &#963;<sub>0</sub>, &#964;<sub>0</sub>),...,(v<sub>n-1</sub>,
	 *                           p&#771;<sub>n-1</sub>, &#963;<sub>n-1</sub>, &#964;<sub>n-1</sub>)), the primes mapping table. Must be non-null.
	 * @param actualVotingOption v'<sub>i</sub>, the actual voting option. Must be non-null.
	 * @return pg, the presentation group if the voting option is an abstention, -1 otherwise.
	 * @throws NullPointerException if any input is null.
	 */
	@SuppressWarnings("java:S117")
	int getPresentationGroup(final PrimesMappingTable primesMappingTable, final ActualVotingOption actualVotingOption) {
		checkNotNull(primesMappingTable);
		checkNotNull(actualVotingOption);

		// Context.
		final PrimesMappingTable pTable = primesMappingTable;

		// Input.
		final ActualVotingOption v_i_prime = actualVotingOption;

		// Operation.
		final SemanticInformation sigma_i_prime = pTable.getPrimesMappingTableEntry(v_i_prime).semanticInformation();

		if (!sigma_i_prime.startsWith(VotingOptionType.ABSTENTION)) {
			return -1;
		} else {
			return sigma_i_prime.getPresentationGroupPositionNumber();
		}
	}
}