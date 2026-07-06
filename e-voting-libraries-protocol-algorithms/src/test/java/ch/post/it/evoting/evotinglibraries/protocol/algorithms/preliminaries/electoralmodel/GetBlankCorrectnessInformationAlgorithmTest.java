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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

@DisplayName("A GetBlankCorrectnessInformationAlgorithm calling getBlankCorrectnessInformation")
class GetBlankCorrectnessInformationAlgorithmTest {

	private static final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator();
	private static final GetBlankCorrectnessInformationAlgorithm getBlankCorrectnessInformationAlgorithm = new GetBlankCorrectnessInformationAlgorithm(
			new GetBlankActualVotingOptionsAlgorithm(), new GetCorrectnessInformationAlgorithm());

	private static PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setUp() {
		primesMappingTable = primesMappingTableGenerator.generate();
	}

	@Test
	@DisplayName("with any null input throws a NullPointerException.")
	void nullInputThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> getBlankCorrectnessInformationAlgorithm.getBlankCorrectnessInformation(null))
		);
	}

	@Test
	@DisplayName("with valid inputs behaves as expected.")
	void happyPath() {
		final ImmutableList<CorrectnessInformation> blankCorrectnessInformation = getBlankCorrectnessInformationAlgorithm.getBlankCorrectnessInformation(
				primesMappingTable);
		assertEquals(7, blankCorrectnessInformation.size());
	}

}
