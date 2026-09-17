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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

@DisplayName("A GetWriteInEncodedVotingOptionsAlgorithm calling getWriteInEncodedVotingOptions")
class GetWriteInEncodedVotingOptionsAlgorithmTest {
	// PrimesMappingTableGenerator#generate() javadoc: the default table has 6 candidates, then 3 blank, then 3 write-ins, then 3
	// abstentions, i.e. the 3 write-in entries are at indices 9 to 11 (inclusive) of the pTable.
	private static final int WRITE_IN_ENTRIES_START_INDEX = 9;
	private static final int WRITE_IN_ENTRIES_END_INDEX_EXCLUSIVE = 12;

	private static final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator();
	private static final GetWriteInEncodedVotingOptionsAlgorithm GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM = new GetWriteInEncodedVotingOptionsAlgorithm();

	private static PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setUp() {
		primesMappingTable = primesMappingTableGenerator.generate();
	}

	@Test
	@DisplayName("with any null input throws a NullPointerException.")
	void nullInputThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM.getWriteInEncodedVotingOptions(null))
		);
	}

	@Test
	@DisplayName("primes mapping table without any write-in entry returns an empty vector.")
	void noWriteInEntriesReturnsEmptyVector() {
		final int numberOfSelectableVotingOptions = 4;
		final int numberOfAllowedWriteInsPlusOne = 1;
		final PrimesMappingTable tableWithoutWriteIns = primesMappingTableGenerator.generate(numberOfSelectableVotingOptions,
				numberOfAllowedWriteInsPlusOne);

		final GroupVector<PrimeGqElement, GqGroup> writeInEncodedVotingOptions = GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM.getWriteInEncodedVotingOptions(
				tableWithoutWriteIns);

		assertTrue(writeInEncodedVotingOptions.isEmpty());
	}

	@Test
	@DisplayName("with valid inputs behaves as expected.")
	void happyPath() {

		final GroupVector<PrimeGqElement, GqGroup> writeInEncodedVotingOptions = GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM.getWriteInEncodedVotingOptions(
				primesMappingTable);

		assertEquals(3, writeInEncodedVotingOptions.size());
	}

	@Test
	@DisplayName("returns exactly the encoded voting options of the write-in entries (indices 9 to 11 of the default table), in table order.")
	void returnsExactlyTheWriteInEncodedVotingOptions() {
		final GroupVector<PrimeGqElement, GqGroup> expectedWriteInEncodedVotingOptions = primesMappingTable.pTable()
				.subVector(WRITE_IN_ENTRIES_START_INDEX, WRITE_IN_ENTRIES_END_INDEX_EXCLUSIVE).stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());

		final GroupVector<PrimeGqElement, GqGroup> writeInEncodedVotingOptions = GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM.getWriteInEncodedVotingOptions(
				primesMappingTable);

		assertEquals(expectedWriteInEncodedVotingOptions, writeInEncodedVotingOptions);
	}
}
