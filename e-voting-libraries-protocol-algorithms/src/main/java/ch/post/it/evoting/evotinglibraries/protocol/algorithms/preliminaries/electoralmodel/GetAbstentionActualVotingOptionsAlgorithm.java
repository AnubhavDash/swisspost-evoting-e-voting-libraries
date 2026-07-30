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
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;

/**
 * Implements the GetAbstentionActualVotingOptions algorithm.
 */
final class GetAbstentionActualVotingOptionsAlgorithm {

	private final GetPresentationGroupAlgorithm getPresentationGroupAlgorithm;

	GetAbstentionActualVotingOptionsAlgorithm(final GetPresentationGroupAlgorithm getPresentationGroupAlgorithm) {
		this.getPresentationGroupAlgorithm = getPresentationGroupAlgorithm;
	}

	/**
	 * @param primesMappingTable pTable=((v<sub>0</sub>, p&#771;<sub>0</sub>, &#963;<sub>0</sub>, &#964;<sub>0</sub>),...,(v<sub>n-1</sub>,
	 *                           p&#771;<sub>n-1</sub>, &#963;<sub>n-1</sub>, &#964;<sub>n-1</sub>)), the primes mapping table. Must be non-null.
	 * @param presentationGroup  pg, the presentation group. Must be positive.
	 * @return (v<sub>a,0</sub>, ..., v<sub>a,k-1</sub>), the list of abstention actual voting options.
	 * @throws NullPointerException     if the primesMappingTable is null.
	 * @throws IllegalArgumentException if the presentation group is negative.
	 */
	@SuppressWarnings("java:S117")
	ImmutableList<ActualVotingOption> getAbstentionActualVotingOptions(final PrimesMappingTable primesMappingTable, final int presentationGroup) {

		// Context.
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTable = checkNotNull(primesMappingTable).pTable();

		// Input.
		final int pg = presentationGroup;
		checkArgument(pg >= 0, "The presentation group must be positive. [presentationGroup: %s]", pg);

		// Operation.
		return pTable.stream()
				.filter(primesMappingTableEntry ->
						// The PrimesMappingTable is constructed from the Configuration object, in which presentation group positions start at 1,
						// while the presentation groups are 0-indexed.
						getPresentationGroupAlgorithm.getPresentationGroup(primesMappingTable, primesMappingTableEntry.actualVotingOption()) - 1 == pg
				)
				.map(PrimesMappingTableEntry::actualVotingOption)
				.collect(toImmutableList());
	}
}
