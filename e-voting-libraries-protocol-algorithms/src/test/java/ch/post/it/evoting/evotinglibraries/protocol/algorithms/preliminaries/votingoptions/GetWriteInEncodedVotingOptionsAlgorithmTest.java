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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;

@DisplayName("A GetWriteInEncodedVotingOptionsAlgorithm calling getWriteInEncodedVotingOptions")
class GetWriteInEncodedVotingOptionsAlgorithmTest {

	private static final List<String> SEMANTIC_INFORMATION_LIST = List.of(
			"NON_BLANK|Partei02|Partei02|Partei02|Partei02",
			"WRITE_IN|WRITE_IN_POSITION-1",
			"NON_BLANK|First|John|John|1975-02-02",
			"WRITE_IN|WRITE_IN_POSITION-2",
			"NON_BLANK|Partei01|Partei01|Partei01|Partei01",
			"NON_BLANK|First|John|John|1975-02-02",
			"WRITE_IN|WRITE_IN_POSITION-3");
	private static final List<String> ACTUAL_VOTING_OPTIONS = List.of(
			"actualVotingOption0",
			"actualVotingOption1",
			"actualVotingOption2",
			"actualVotingOption3",
			"actualVotingOption4",
			"actualVotingOption5",
			"actualVotingOption6");
	private static final List<String> CORRECTNESS_INFORMATION = List.of(
			"CorrectnessInformation0",
			"CorrectnessInformation1",
			"CorrectnessInformation2",
			"CorrectnessInformation3",
			"CorrectnessInformation4",
			"CorrectnessInformation5",
			"CorrectnessInformation6");
	private static final GqGroup GQ_GROUP = GroupTestData.getGroupP59();
	private static final int DESIRED_NUMBER_OF_PRIMES = ACTUAL_VOTING_OPTIONS.size();
	private static final GroupVector<PrimeGqElement, GqGroup> ENCODED_VOTING_OPTIONS = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
			GQ_GROUP, DESIRED_NUMBER_OF_PRIMES);
	private static final GetWriteInEncodedVotingOptionsAlgorithm getWriteInEncodedVotingOptionsAlgorithm = new GetWriteInEncodedVotingOptionsAlgorithm();

	private static PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setUp() {

		final List<PrimesMappingTableEntry> primesMappingTableEntries = IntStream.range(0, DESIRED_NUMBER_OF_PRIMES)
				.mapToObj(i -> new PrimesMappingTableEntry(ACTUAL_VOTING_OPTIONS.get(i), ENCODED_VOTING_OPTIONS.get(i),
						SEMANTIC_INFORMATION_LIST.get(i),
						CORRECTNESS_INFORMATION.get(i)))
				.toList();

		primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);
	}

	@DisplayName("with any null input throws a NullPointerException.")
	@Test
	void nullInputThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> getWriteInEncodedVotingOptionsAlgorithm.getWriteInEncodedVotingOptions(null))
		);
	}

	@DisplayName("with valid inputs behaves as expected.")
	@Test
	void happyPath() {

		final GroupVector<PrimeGqElement, GqGroup> writeInEncodedVotingOptions = getWriteInEncodedVotingOptionsAlgorithm.getWriteInEncodedVotingOptions(
				primesMappingTable);

		assertEquals(3, writeInEncodedVotingOptions.size());
	}
}