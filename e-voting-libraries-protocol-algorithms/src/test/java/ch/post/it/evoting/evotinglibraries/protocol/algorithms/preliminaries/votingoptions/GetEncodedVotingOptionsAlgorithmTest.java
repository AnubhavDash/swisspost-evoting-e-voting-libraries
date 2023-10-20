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

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("A GetEncodedVotingOptionsAlgorithm calling getEncodedVotingOptions")
class GetEncodedVotingOptionsAlgorithmTest {

	private static final List<String> actualVotingOptions = List.of(
			"0557a370-3a7e-1722-a8f9-7dd643d7f33|57a30570-1722-3a7e-a8f9-7dd643d7f33",
			"b9c57a40-a555-35e1-972c-a1a6b7e03381",
			"1-3");
	private static final List<String> biggerActualVotingOptions = List.of(
			"0557a370-3a7e-1722-a8f9-7dd643d7f33|57a30570-1722-3a7e-a8f9-7dd643d7f33",
			"b9c57a40-a555-35e1-972c-a1a6b7e03381",
			"1-3",
			"1-4");
	private static final List<String> semanticInformation = List.of(
			"NON_BLANK|First|John|John|1975-02-02",
			"BLANK|99|99|99|99",
			"BLANK|EMPTY_CANDIDATE_POSITION-1");

	private static final List<String> correctnessInformation = List.of(
			"CorrectnessInformation1",
			"CorrectnessInformation2",
			"CorrectnessInformation3");

	private static final GqGroup gqGroup = GroupTestData.getGroupP59();
	private static final int desiredNumberOfPrimes = 3;
	private static GetEncodedVotingOptionsAlgorithm getEncodedVotingOptionsAlgorithm;
	private static GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions;
	private static PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setUp() {

		getEncodedVotingOptionsAlgorithm = new GetEncodedVotingOptionsAlgorithm();
		encodedVotingOptions = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, desiredNumberOfPrimes);

		final List<PrimesMappingTableEntry> primesMappingTableEntries = IntStream.range(0, desiredNumberOfPrimes)
				.mapToObj(i -> new PrimesMappingTableEntry(actualVotingOptions.get(i), encodedVotingOptions.get(i), semanticInformation.get(i),
						correctnessInformation.get(i)))
				.toList();

		primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);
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

		assertEquals("Each actual voting option must be part of the pTable.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@DisplayName("with invalid xs:token actual voting options throws an FailedValidationException.")
	@Test
	void invalidXsTokenActualVotingOptionsThrows() {
		final List<String> actualVotingOptionsNotValid = List.of(
				"invalid|xstoken!",
				"0557a370-3a7e-1722-a8f9-7dd643d7f33|57a30570-1722-3a7e-a8f9-7dd643d7f33",
				"b9c57a40-a555-35e1-972c-a1a6b7e03381"
		);

		assertThrows(FailedValidationException.class,
				() -> getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, actualVotingOptionsNotValid));
	}

	@DisplayName("with actual voting options not subset of pTable throws an IllegalArgumentException.")
	@Test
	void actualVotingOptionsNotSubsetOfPTableThrows() {
		final List<String> actualVotingOptionsNotSubset = List.of(
				actualVotingOptions.get(0),
				actualVotingOptions.get(1),
				"not-in-pTable"
		);

		final IllegalArgumentException illegalArgumentException1 = assertThrows(IllegalArgumentException.class,
				() -> getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, actualVotingOptionsNotSubset));

		assertEquals("Each actual voting option must be part of the pTable.", Throwables.getRootCause(illegalArgumentException1).getMessage());

		final List<String> actualVotingOptionsNotSubset2 = List.of(
				actualVotingOptions.get(0),
				actualVotingOptions.get(1),
				actualVotingOptions.get(1)
		);

		final IllegalArgumentException illegalArgumentException2 = assertThrows(IllegalArgumentException.class,
				() -> getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, actualVotingOptionsNotSubset2));

		assertEquals("Each actual voting option must be distinct.", Throwables.getRootCause(illegalArgumentException2).getMessage());
	}

	@DisplayName("with empty encoded voting options returns all actual voting options.")
	@Test
	void emptyEncodedVotingOptions() {
		final GroupVector<PrimeGqElement, GqGroup> getEncodedVotingOptions =
				getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, List.of());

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
