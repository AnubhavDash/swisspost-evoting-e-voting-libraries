/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

@DisplayName("A GetCorrectnessInformationAlgorithm calling getCorrectnessInformation")
class GetCorrectnessInformationAlgorithmTest {

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private static PrimesMappingTable primesMappingTable;
	private static ImmutableList<ActualVotingOption> actualVotingOptions;
	private static ImmutableList<CorrectnessInformation> correctnessInformation;
	private static GetCorrectnessInformationAlgorithm getCorrectnessInformationAlgorithm;

	@BeforeAll
	static void setUp() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);

		final int pTableSize = 7;
		primesMappingTable = primesMappingTableGenerator.generate(pTableSize);
		actualVotingOptions = primesMappingTable.pTable().stream()
				.map(PrimesMappingTableEntry::actualVotingOption)
				.collect(ImmutableList.toImmutableList());
		correctnessInformation = primesMappingTable.pTable().stream()
				.map(PrimesMappingTableEntry::correctnessInformation)
				.collect(ImmutableList.toImmutableList());

		getCorrectnessInformationAlgorithm = new GetCorrectnessInformationAlgorithm();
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
		final ImmutableList<ActualVotingOption> otherActualVotingOptions = ImmutableList.of(
				new ActualVotingOption("otherActualVotingOption|otherId"));

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, otherActualVotingOptions));

		assertEquals("Each actual voting option must be part of the pTable.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@DisplayName("with any list of duplicated actual voting option input throws an IllegalArgumentException.")
	@Test
	void invalidDuplicatedActualVotingOptionsInputThrows() {
		final ImmutableList<ActualVotingOption> duplicatedActualVotingOptions = ImmutableList.of(actualVotingOptions.get(0),
				actualVotingOptions.get(0));

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, duplicatedActualVotingOptions));

		assertEquals("All actual voting options must be distinct.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@DisplayName("with valid inputs behaves as expected.")
	@Test
	void happyPath() {

		final ImmutableList<Integer> indexes = IntStream.range(0, actualVotingOptions.size())
				.mapToObj(i -> SECURE_RANDOM.nextInt(0, actualVotingOptions.size()))
				.distinct()
				.collect(toImmutableList());

		final ImmutableList<ActualVotingOption> actualVotingOptionsInput = indexes.stream()
				.map(actualVotingOptions::get)
				.collect(toImmutableList());
		final ImmutableList<CorrectnessInformation> correctnessInformationOutput = indexes.stream()
				.map(correctnessInformation::get)
				.collect(toImmutableList());

		// validates m_prime <> 0
		assertEquals(correctnessInformationOutput,
				getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, actualVotingOptionsInput));

		// validates m_prime == 0
		assertEquals(correctnessInformation,
				getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, ImmutableList.emptyList()));
	}

}
