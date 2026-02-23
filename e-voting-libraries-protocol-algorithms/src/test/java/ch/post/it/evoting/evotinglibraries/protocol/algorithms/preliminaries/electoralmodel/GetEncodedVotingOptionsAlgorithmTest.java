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
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("A GetEncodedVotingOptionsAlgorithm calling getEncodedVotingOptions")
class GetEncodedVotingOptionsAlgorithmTest {

	private static int desiredNumberOfPrimes;
	private static PrimesMappingTable primesMappingTable;
	private static ImmutableList<String> actualVotingOptions;
	private static ImmutableList<String> biggerActualVotingOptions;
	private static GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions;
	private static GetEncodedVotingOptionsAlgorithm getEncodedVotingOptionsAlgorithm;

	@BeforeAll
	static void setUp() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);
		desiredNumberOfPrimes = 3;
		primesMappingTable = primesMappingTableGenerator.generate(desiredNumberOfPrimes);
		encodedVotingOptions = primesMappingTable.pTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());
		actualVotingOptions = primesMappingTable.pTable().stream()
				.map(PrimesMappingTableEntry::actualVotingOption)
				.collect(ImmutableList.toImmutableList());
		biggerActualVotingOptions = IntStream.range(0, actualVotingOptions.size() + 1)
				.mapToObj(i -> i < actualVotingOptions.size() ? actualVotingOptions.get(i) : "other-id-of-election|other-id-of-candidate|0")
				.collect(ImmutableList.toImmutableList());

		getEncodedVotingOptionsAlgorithm = new GetEncodedVotingOptionsAlgorithm();

	}

	@DisplayName("with any null input throws a NullPointerException.")
	@Test
	void nullInputThrows() {
		assertAll(() -> assertThrows(NullPointerException.class,
						() -> getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(null, actualVotingOptions)),
				() -> assertThrows(NullPointerException.class,
						() -> getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, null)));

	}

	@DisplayName("with bigger size of actual voting options throws an IllegalArgumentException.")
	@Test
	void biggerSizeOfActualVotingOptionsThrows() {
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, biggerActualVotingOptions));

		final String expected = String.format(
				"The size of the actual voting options must be smaller or equal to the size of the primes mapping table. [m': %s, n: %s]",
				biggerActualVotingOptions.size(),
				primesMappingTable.getNumberOfVotingOptions());
		assertEquals(expected, Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@DisplayName("with invalid xs:token actual voting options throws a FailedValidationException.")
	@Test
	void invalidXsTokenActualVotingOptionsThrows() {
		final ImmutableList<String> actualVotingOptionsNotValid = ImmutableList.of(
				"invalid|xstoken!",
				"0557a370-3a7e-1722-a8f9-7dd643d7f33|57a30570-1722-3a7e-a8f9-7dd643d7f33",
				"0557a370-3a7e-1722-a8f9-7dd643d7f33|b9c57a40-a555-35e1-972c-a1a6b7e03381"
		);

		assertThrows(FailedValidationException.class,
				() -> getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, actualVotingOptionsNotValid));
	}

	@DisplayName("with actual voting options not subset of pTable throws an IllegalArgumentException.")
	@Test
	void actualVotingOptionsNotSubsetOfPTableThrows() {
		final ImmutableList<String> actualVotingOptionsNotSubset = ImmutableList.of(
				actualVotingOptions.get(0),
				actualVotingOptions.get(1),
				"other-actual-voting-option|not-in-pTable"
		);

		final IllegalArgumentException illegalArgumentException1 = assertThrows(IllegalArgumentException.class,
				() -> getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, actualVotingOptionsNotSubset));

		assertEquals("Each actual voting option must be part of the pTable.", Throwables.getRootCause(illegalArgumentException1).getMessage());

		final ImmutableList<String> actualVotingOptionsNotSubset2 = ImmutableList.of(
				actualVotingOptions.get(0),
				actualVotingOptions.get(1),
				actualVotingOptions.get(1)
		);

		final IllegalArgumentException illegalArgumentException2 = assertThrows(IllegalArgumentException.class,
				() -> getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, actualVotingOptionsNotSubset2));

		assertEquals("All actual voting options must be distinct.", Throwables.getRootCause(illegalArgumentException2).getMessage());
	}

	@DisplayName("with empty encoded voting options returns all actual voting options.")
	@Test
	void emptyEncodedVotingOptions() {
		final GroupVector<PrimeGqElement, GqGroup> getEncodedVotingOptions =
				getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, ImmutableList.emptyList());

		assertEquals(encodedVotingOptions, getEncodedVotingOptions);
	}

	@DisplayName("with valid inputs behaves as expected.")
	@Test
	void happyPath() {
		final int upperBound = desiredNumberOfPrimes - 1;
		final GroupVector<PrimeGqElement, GqGroup> getEncodedVotingOptions =
				getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, actualVotingOptions.subList(0, upperBound));

		assertEquals(encodedVotingOptions.subVector(0, upperBound), getEncodedVotingOptions);
	}

}
