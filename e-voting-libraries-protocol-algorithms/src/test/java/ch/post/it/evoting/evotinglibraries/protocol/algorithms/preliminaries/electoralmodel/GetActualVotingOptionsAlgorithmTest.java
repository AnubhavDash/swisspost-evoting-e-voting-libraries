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

import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

@DisplayName("A GetActualVotingOptionsAlgorithm calling getActualVotingOptions")
class GetActualVotingOptionsAlgorithmTest {

	private static int desiredNumberOfPrimes;
	private static PrimesMappingTable primesMappingTable;
	private static ImmutableList<ActualVotingOption> actualVotingOptions;
	private static GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions;
	private static GroupVector<PrimeGqElement, GqGroup> biggerEncodedVotingOptions;
	private static GetActualVotingOptionsAlgorithm getActualVotingOptionsAlgorithm;

	@BeforeAll
	static void setUp() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		desiredNumberOfPrimes = 3;
		biggerEncodedVotingOptions = getSmallPrimeGroupMembers(gqGroup, desiredNumberOfPrimes + 1);
		encodedVotingOptions = GroupVector.from(biggerEncodedVotingOptions.subVector(0, desiredNumberOfPrimes));

		final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);
		primesMappingTable = primesMappingTableGenerator.generate(encodedVotingOptions);
		actualVotingOptions = primesMappingTable.pTable().stream()
				.map(PrimesMappingTableEntry::actualVotingOption)
				.collect(ImmutableList.toImmutableList());

		getActualVotingOptionsAlgorithm = new GetActualVotingOptionsAlgorithm();
	}

	@DisplayName("with any null input throws a NullPointerException.")
	@Test
	void nullInputThrows() {
		assertAll(() -> assertThrows(NullPointerException.class,
						() -> getActualVotingOptionsAlgorithm.getActualVotingOptions(null, encodedVotingOptions)),
				() -> assertThrows(NullPointerException.class,
						() -> getActualVotingOptionsAlgorithm.getActualVotingOptions(primesMappingTable, null)));

	}

	@DisplayName("with bigger size of encoded voting options throws an IllegalArgumentException.")
	@Test
	void biggerSizeOfEncodedVotingOptionsThrows() {
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> getActualVotingOptionsAlgorithm.getActualVotingOptions(primesMappingTable, biggerEncodedVotingOptions));

		final String expected = String.format(
				"The size of the encoded voting options must be smaller or equal to the size of the primes mapping table. [m': %s, n: %s]",
				biggerEncodedVotingOptions.size(),
				primesMappingTable.getNumberOfVotingOptions());
		assertEquals(expected, Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@DisplayName("with other group encoded voting options throws an IllegalArgumentException.")
	@Test
	void otherGroupEncodedVotingOptionsThrows() {
		final PrimeGqElement seven = PrimeGqElement.PrimeGqElementFactory.fromValue(7, GroupTestData.getLargeGqGroup());
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptionsFromOtherGroup = IntStream.range(0, desiredNumberOfPrimes)
				.mapToObj(i -> seven)
				.collect(GroupVector.toGroupVector());

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> getActualVotingOptionsAlgorithm.getActualVotingOptions(primesMappingTable, encodedVotingOptionsFromOtherGroup));

		assertEquals("The context and input must have the same encryption group.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@DisplayName("with duplicated encoded voting options throws an IllegalArgumentException.")
	@Test
	void duplicatedEncodedVotingOptionsThrows() {
		final GroupVector<PrimeGqElement, GqGroup> smallerEncodedVotingOption = encodedVotingOptions.subVector(1, desiredNumberOfPrimes - 1);
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptionWithDuplication = smallerEncodedVotingOption.append(
				smallerEncodedVotingOption.get(0));

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> getActualVotingOptionsAlgorithm.getActualVotingOptions(primesMappingTable, encodedVotingOptionWithDuplication));

		assertEquals("All encoded voting options must be distinct.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@DisplayName("with encoded voting options not subset of pTable throws an IllegalArgumentException.")
	@Test
	void encodedVotingOptionsNotSubsetOfPTableThrows() {
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptionsNotSubset = GroupVector.of(
				encodedVotingOptions.get(0),
				encodedVotingOptions.get(1),
				biggerEncodedVotingOptions.get(desiredNumberOfPrimes)
		);

		final IllegalArgumentException illegalArgumentException1 = assertThrows(IllegalArgumentException.class,
				() -> getActualVotingOptionsAlgorithm.getActualVotingOptions(primesMappingTable, encodedVotingOptionsNotSubset));

		assertEquals("Each encoded voting option must be part of the pTable.", Throwables.getRootCause(illegalArgumentException1).getMessage());
	}

	@DisplayName("with empty encoded voting options returns all actual voting options.")
	@Test
	void emptyEncodedVotingOptions() {
		final ImmutableList<ActualVotingOption> getActualVotingOptions =
				getActualVotingOptionsAlgorithm.getActualVotingOptions(primesMappingTable, GroupVector.of());

		assertEquals(actualVotingOptions, getActualVotingOptions);
	}

	@DisplayName("with valid inputs behaves as expected.")
	@Test
	void happyPath() {
		final int upperBound = desiredNumberOfPrimes - 1;
		final ImmutableList<ActualVotingOption> getActualVotingOptions =
				getActualVotingOptionsAlgorithm.getActualVotingOptions(primesMappingTable, encodedVotingOptions.subVector(0, upperBound));

		assertEquals(actualVotingOptions.subList(0, upperBound), getActualVotingOptions);
	}

}
