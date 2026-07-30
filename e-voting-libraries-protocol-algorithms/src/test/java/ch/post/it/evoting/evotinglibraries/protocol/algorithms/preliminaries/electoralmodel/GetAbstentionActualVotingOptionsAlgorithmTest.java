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

@DisplayName("A GetAbstentionActualVotingOptionsAlgorithm calling getAbstentionActualVotingOptions")
class GetAbstentionActualVotingOptionsAlgorithmTest {

	private static final PrimesMappingTable primesMappingTable = new PrimesMappingTableGenerator().generate();
	private static final GetPresentationGroupAlgorithm getPresentationGroupAlgorithm = new GetPresentationGroupAlgorithm();
	private static final GetAbstentionActualVotingOptionsAlgorithm getAbstentionActualVotingOptionsAlgorithm =
			new GetAbstentionActualVotingOptionsAlgorithm(getPresentationGroupAlgorithm);

	@Test
	@DisplayName("with null primesMappingTable throws a NullPointerException.")
	void nullPrimesMappingTableThrows() {
		assertThrows(NullPointerException.class, () -> getAbstentionActualVotingOptionsAlgorithm.getAbstentionActualVotingOptions(null, 0));
	}

	@Test
	@DisplayName("with negative presentationGroup throws an IllegalArgumentException.")
	void negativePresentationGroupThrows() {
		assertThrows(IllegalArgumentException.class,
				() -> getAbstentionActualVotingOptionsAlgorithm.getAbstentionActualVotingOptions(primesMappingTable, -1));
	}

	@Test
	@DisplayName("with a presentation group having no abstentions returns an empty list.")
	void noPresentationGroupMatchReturnsEmpty() {
		final ImmutableList<ActualVotingOption> result =
				getAbstentionActualVotingOptionsAlgorithm.getAbstentionActualVotingOptions(primesMappingTable, 99);
		assertTrue(result.isEmpty());
	}

	@Test
	@DisplayName("with valid inputs returns the abstention actual voting options for the given presentation group.")
	void happyPath() {
		// The generator creates 3 abstention entries with presentation group position = 1, so pg index = 0.
		final ImmutableList<ActualVotingOption> result =
				getAbstentionActualVotingOptionsAlgorithm.getAbstentionActualVotingOptions(primesMappingTable, 0);

		assertEquals(3, result.size());

		// Verify all returned options are indeed abstention options in the pTable.
		for (final ActualVotingOption actualVotingOption : result) {
			final PrimesMappingTableEntry entry = primesMappingTable.getPrimesMappingTableEntry(actualVotingOption);
			assertTrue(entry.semanticInformation().startsWith(VotingOptionType.ABSTENTION));
		}
	}
}