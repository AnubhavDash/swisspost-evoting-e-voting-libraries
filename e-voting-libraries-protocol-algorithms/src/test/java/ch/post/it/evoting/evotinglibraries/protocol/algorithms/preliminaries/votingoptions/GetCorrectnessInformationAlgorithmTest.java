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

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;

@DisplayName("A GetCorrectnessInformationAlgorithm calling getCorrectnessInformation")
class GetCorrectnessInformationAlgorithmTest {

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private static final String SEMANTIC_INFORMATION = "BLANK|EMPTY_CANDIDATE_POSITION-1";
	private static final List<String> actualVotingOptions = List.of(
			"actualVotingOption0",
			"actualVotingOption1",
			"actualVotingOption2",
			"actualVotingOption3",
			"actualVotingOption4",
			"actualVotingOption5",
			"actualVotingOption6");
	private static final List<String> correctnessInformation = List.of(
			"CorrectnessInformation0",
			"CorrectnessInformation1",
			"CorrectnessInformation2",
			"CorrectnessInformation3",
			"CorrectnessInformation4",
			"CorrectnessInformation5",
			"CorrectnessInformation6");
	private static final GqGroup GQ_GROUP = GroupTestData.getGroupP59();
	private static final int DESIRED_NUMBER_OF_PRIMES = actualVotingOptions.size();
	private static final GroupVector<PrimeGqElement, GqGroup> ENCODED_VOTING_OPTIONS = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(
			GQ_GROUP, DESIRED_NUMBER_OF_PRIMES);
	private static final GetCorrectnessInformationAlgorithm getCorrectnessInformationAlgorithm = new GetCorrectnessInformationAlgorithm();

	private static PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setUp() {

		final List<PrimesMappingTableEntry> primesMappingTableEntries = IntStream.range(0, DESIRED_NUMBER_OF_PRIMES)
				.mapToObj(i -> new PrimesMappingTableEntry(actualVotingOptions.get(i), ENCODED_VOTING_OPTIONS.get(i), SEMANTIC_INFORMATION,
						correctnessInformation.get(i)))
				.toList();

		primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);
	}

	@DisplayName("with any null input throws a NullPointerException.")
	@Test
	void nullInputThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> getCorrectnessInformationAlgorithm.getCorrectnessInformation(null, actualVotingOptions)),
				() -> assertThrows(NullPointerException.class,
						() -> getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, null))
		);
	}

	@DisplayName("with any list of invalid actual voting option input throws an IllegalArgumentException.")
	@Test
	void invalidInputThrows() {
		final List<String> otherActualVotingOptions = List.of("otherActualVotingOption");

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, otherActualVotingOptions));

		assertEquals("Each actual voting option must be part of the pTable.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@DisplayName("with any list of duplicated actual voting option input throws an IllegalArgumentException.")
	@Test
	void invalidDuplicatedActualVotingOptionsInputThrows() {
		final List<String> duplicatedActualVotingOptions = List.of("actualVotingOption0", "actualVotingOption0");

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, duplicatedActualVotingOptions));

		assertEquals("Each actual voting option must be distinct.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@DisplayName("with valid inputs behaves as expected.")
	@Test
	void happyPath() {

		final List<Integer> indexes = IntStream.range(0, actualVotingOptions.size())
				.mapToObj(i -> SECURE_RANDOM.nextInt(0, actualVotingOptions.size()))
				.distinct()
				.toList();

		final List<String> actualVotingOptionsInput = indexes.stream().map(actualVotingOptions::get).toList();
		final List<String> correctnessInformationOutput = indexes.stream().map(correctnessInformation::get).toList();

		// validates m_prime <> 0
		assertEquals(correctnessInformationOutput,
				getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, actualVotingOptionsInput));

		// validates m_prime == 0
		assertEquals(correctnessInformation, getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, List.of()));
	}

}