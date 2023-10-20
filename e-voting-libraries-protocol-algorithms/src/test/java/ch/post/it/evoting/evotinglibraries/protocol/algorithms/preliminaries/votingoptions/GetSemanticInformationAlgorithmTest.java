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

/**
 * Tests of GetSemanticInformationAlgorithm.
 */
@DisplayName("A GetSemanticInformationAlgorithm calling getSemanticInformation")
class GetSemanticInformationAlgorithmTest {

	private static final List<String> actualVotingOptions = List.of(
			"0557a370-3a7e-1722-a8f9-7dd643d7f33|57a30570-1722-3a7e-a8f9-7dd643d7f33",
			"b9c57a40-a555-35e1-972c-a1a6b7e03381",
			"1-3");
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
	private static GetSemanticInformationAlgorithm getSemanticInformationAlgorithm;
	private static GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions;
	private static PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setUp() {
		getSemanticInformationAlgorithm = new GetSemanticInformationAlgorithm();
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
		assertThrows(NullPointerException.class, () -> getSemanticInformationAlgorithm.getSemanticInformation(null));
	}

	@DisplayName("with valid inputs behaves as expected.")
	@Test
	void happyPath() {
		final List<String> getSemanticInformation =
				getSemanticInformationAlgorithm.getSemanticInformation(primesMappingTable);

		assertEquals(semanticInformation, getSemanticInformation);
	}

}