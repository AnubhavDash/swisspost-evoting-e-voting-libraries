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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.NumberOfSelectionsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;

@SuppressWarnings("java:S117")
@DisplayName("ProcessInvalidEncoding with")
class ProcessInvalidEncodingAlgorithmTest {

	private static PrimesMappingTableGenerator primesMappingTableGenerator;
	private static ProcessInvalidEncodingAlgorithm processInvalidEncodingAlgorithm;
	private PrimesMappingTable primesMappingTable;
	private ProcessContext context;
	private ImmutableList<ActualVotingOption> selectedActualVotingOptions;

	@BeforeAll
	static void setupAll() {
		primesMappingTableGenerator = new PrimesMappingTableGenerator();
		final PrimesMappingTableAlgorithms primesMappingTableAlgorithms = new PrimesMappingTableAlgorithms();
		processInvalidEncodingAlgorithm = new ProcessInvalidEncodingAlgorithm(primesMappingTableAlgorithms);
	}

	@BeforeEach
	void setup() {
		primesMappingTable = primesMappingTableGenerator.generate();
		final NumberOfSelectionsVector numberOfSelectionsVector = new NumberOfSelectionsVector(ImmutableList.of(3, 4));
		final PresentationGroupsVector presentationGroupsVector = new PresentationGroupsVector(ImmutableList.of(0, 1));
		context = new ProcessContext(primesMappingTable.getEncryptionGroup(), primesMappingTable, numberOfSelectionsVector, presentationGroupsVector);

		selectedActualVotingOptions = ImmutableList.of(
				primesMappingTable.pTable().getFirst().actualVotingOption(),// Presentation group 1 - Candidate
				primesMappingTable.pTable().get(7).actualVotingOption(), 	// Presentation group 1 - Blank position 2
				primesMappingTable.pTable().get(9).actualVotingOption(), 	// Presentation group 1 - Write-in position 1
				primesMappingTable.pTable().get(16).actualVotingOption(), 	// Presentation group 2 - Standard ballot - question 1 - NO answer
				primesMappingTable.pTable().get(20).actualVotingOption(), 	// Presentation group 2 - Variant ballot - standard question 1 - BLANK answer
				primesMappingTable.pTable().get(23).actualVotingOption(), 	// Presentation group 2 - Variant ballot - standard question 2 - BLANK answer
				primesMappingTable.pTable().get(24).actualVotingOption()	// Presentation group 2 - Variant ballot - tiebreak question 1 - YES answer
		);
	}

	@Test
	@DisplayName("null arguments throws NullPointerException")
	void nullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> processInvalidEncodingAlgorithm.processInvalidEncoding(null, selectedActualVotingOptions));
		assertThrows(NullPointerException.class, () -> processInvalidEncodingAlgorithm.processInvalidEncoding(context, null));
	}

	@Test
	@DisplayName("too many selected actual voting options throws IllegalArgumentException")
	void tooManySelectedActualVotingOptionsThrows() {
		final ImmutableList<ActualVotingOption> tooManySelectedActualVotingOptions = selectedActualVotingOptions.append(
				primesMappingTable.pTable().get(26).actualVotingOption());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processInvalidEncodingAlgorithm.processInvalidEncoding(context, tooManySelectedActualVotingOptions));

		final String expected = "There must be psi selected actual voting options.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("too few selected actual voting options throws IllegalArgumentException")
	void tooFewSelectedActualVotingOptionsThrows() {
		final ImmutableList<ActualVotingOption> tooManySelectedActualVotingOptions = selectedActualVotingOptions.subList(0, selectedActualVotingOptions.size()-1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processInvalidEncodingAlgorithm.processInvalidEncoding(context, tooManySelectedActualVotingOptions));

		final String expected = "There must be psi selected actual voting options.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("selected actual voting options not in primes mapping table throws IllegalArgumentException")
	void selectedActualVotingOptionsNotInPrimesMappingTableThrows() {
		final ImmutableList<ActualVotingOption> selectedActualVotingOptionsNotInPTable = selectedActualVotingOptions
				.subList(0, selectedActualVotingOptions.size() - 1)
				.append(new ActualVotingOption("election-not-in-ptable|candidate-id|1"));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processInvalidEncodingAlgorithm.processInvalidEncoding(context, selectedActualVotingOptionsNotInPTable));

		final String expected = "Each selected actual voting option must be part of the pTable.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("duplicated selected actual voting options throws IllegalArgumentException")
	void duplicatedSelectedActualVotingOptionsThrows() {
		final ImmutableList<ActualVotingOption> duplicatedSelectedActualVotingOptions = selectedActualVotingOptions
				.subList(0, selectedActualVotingOptions.size() - 1)
				.append(selectedActualVotingOptions.get(0));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processInvalidEncodingAlgorithm.processInvalidEncoding(context, duplicatedSelectedActualVotingOptions));

		final String expected = "All selected actual voting options must be distinct.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid encoding replaces abstention by blank options")
	void invalidEncodingReplacesAbstentionByBlankOptions() {
		final ImmutableList<ActualVotingOption> selectedActualVotingOptionsNotAllAbstention = ImmutableList.of(
				primesMappingTable.pTable().getFirst().actualVotingOption(),// Presentation group 1 - Candidate
				primesMappingTable.pTable().get(7).actualVotingOption(), 	// Presentation group 1 - Blank position 2
				primesMappingTable.pTable().get(14).actualVotingOption(), 	// Presentation group 1 - Abstention position 3 (invalid)
				primesMappingTable.pTable().get(16).actualVotingOption(), 	// Presentation group 2 - Standard ballot - question 1 - NO answer
				primesMappingTable.pTable().get(20).actualVotingOption(), 	// Presentation group 2 - Variant ballot - standard question 1 - BLANK answer
				primesMappingTable.pTable().get(23).actualVotingOption(), 	// Presentation group 2 - Variant ballot - standard question 2 - BLANK answer
				primesMappingTable.pTable().get(24).actualVotingOption()	// Presentation group 2 - Variant ballot - tiebreak question 1 - YES answer
		);

		final ImmutableList<ActualVotingOption> expectedActualVotingOptions = ImmutableList.of(
				primesMappingTable.pTable().getFirst().actualVotingOption(),// Presentation group 1 - Candidate
				primesMappingTable.pTable().get(7).actualVotingOption(), 	// Presentation group 1 - Blank position 2
				primesMappingTable.pTable().get(8).actualVotingOption(), 	// Presentation group 1 - Blank position 3 (modified)
				primesMappingTable.pTable().get(16).actualVotingOption(), 	// Presentation group 2 - Standard ballot - question 1 - NO answer
				primesMappingTable.pTable().get(20).actualVotingOption(), 	// Presentation group 2 - Variant ballot - standard question 1 - BLANK answer
				primesMappingTable.pTable().get(23).actualVotingOption(), 	// Presentation group 2 - Variant ballot - standard question 2 - BLANK answer
				primesMappingTable.pTable().get(24).actualVotingOption()	// Presentation group 2 - Variant ballot - tiebreak question 1 - YES answer
		);

		assertEquals(expectedActualVotingOptions,
				processInvalidEncodingAlgorithm.processInvalidEncoding(context, selectedActualVotingOptionsNotAllAbstention));
	}

	@Test
	@DisplayName("valid encoding returns the unmodified selected actual voting options")
	void validEncodingReturnsUnmodifiedSelectedActualVotingOptions() {
		assertEquals(selectedActualVotingOptions,
				processInvalidEncodingAlgorithm.processInvalidEncoding(context, selectedActualVotingOptions));
	}
}
