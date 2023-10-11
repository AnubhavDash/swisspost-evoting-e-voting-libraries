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

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.WRITE_IN_SEMANTIC_PREFIX;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;

/**
 * Implements the GetWriteInEncodedVotingOptions algorithm.
 */
public class GetWriteInEncodedVotingOptionsAlgorithm {

	/**
	 * @param primesMappingTable pTable=((v<sub>0</sub>, p&#771;<sub>0</sub>, &#963;<sub>0</sub>, &#964;<sub>0</sub>),...,(v<sub>n-1</sub>,
	 *                           p&#771;<sub>n-1</sub>, &#963;<sub>n-1</sub>, &#964;<sub>n-1</sub>)), the primes mapping table. Must be non-null.
	 * @return &#40;p&#771;<sub>w,0</sub>, ..., p&#771;<sub>w,&delta;&#771;-2</sub>&#41;, the list of encoded voting options that correspond to
	 * write-in voting options.
	 * @throws NullPointerException if the input is null.
	 */
	public GroupVector<PrimeGqElement, GqGroup> getWriteInEncodedVotingOptions(final PrimesMappingTable primesMappingTable) {
		checkNotNull(primesMappingTable);

		// Input
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTable = primesMappingTable.getPTable();

		// Operation
		return pTable.stream()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(WRITE_IN_SEMANTIC_PREFIX))
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());
	}

}