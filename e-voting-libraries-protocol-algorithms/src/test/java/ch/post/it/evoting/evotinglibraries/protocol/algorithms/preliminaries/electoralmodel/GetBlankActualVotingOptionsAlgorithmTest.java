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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.VotingOptionType;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

@DisplayName("A GetBlankActualVotingOptionsAlgorithm calling getBlankActualVotingOptions")
class GetBlankActualVotingOptionsAlgorithmTest {

	private static final PrimesMappingTable primesMappingTable = new PrimesMappingTableGenerator().generate();
	private static final GetBlankActualVotingOptionsAlgorithm getBlankActualVotingOptionsAlgorithm = new GetBlankActualVotingOptionsAlgorithm();

	@Test
	@DisplayName("with null primesMappingTable throws a NullPointerException.")
	void nullInputThrows() {
		assertThrows(NullPointerException.class, () -> getBlankActualVotingOptionsAlgorithm.getBlankActualVotingOptions(null));
	}

	@Test
	@DisplayName("with valid inputs returns only blank actual voting options.")
	void happyPath() {
		final ImmutableList<ActualVotingOption> result = getBlankActualVotingOptionsAlgorithm.getBlankActualVotingOptions(primesMappingTable);

		// The generator creates 3 blank candidate positions + 4 blank answers = 7 blank entries.
		assertEquals(7, result.size());

		// Verify all returned options are indeed blank options in the pTable.
		for (final ActualVotingOption actualVotingOption : result) {
			final PrimesMappingTableEntry entry = primesMappingTable.getPrimesMappingTableEntry(actualVotingOption);
			assertTrue(entry.semanticInformation().startsWith(VotingOptionType.BLANK));
		}
	}
}
