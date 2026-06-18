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

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

/**
 * Tests of GetSemanticInformationAlgorithm.
 */
@DisplayName("A GetSemanticInformationAlgorithm calling getSemanticInformation")
class GetSemanticInformationAlgorithmTest {

	private static final ImmutableList<SemanticInformation> semanticInformation = ImmutableList.of(
			new SemanticInformation("NON_BLANK|First|John|John|1975-02-02"),
			new SemanticInformation("BLANK|99|99|99|99"),
			new SemanticInformation("BLANK|EMPTY_CANDIDATE_POSITION-1"));

	private static final GqGroup gqGroup = GroupTestData.getGroupP59();
	private static final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);
	private static GetSemanticInformationAlgorithm getSemanticInformationAlgorithm;
	private static PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setUp() {
		getSemanticInformationAlgorithm = new GetSemanticInformationAlgorithm();

		primesMappingTable = primesMappingTableGenerator.generate(semanticInformation);
	}

	@DisplayName("with any null input throws a NullPointerException.")
	@Test
	void nullInputThrows() {
		assertThrows(NullPointerException.class, () -> getSemanticInformationAlgorithm.getSemanticInformation(null));
	}

	@DisplayName("with valid inputs behaves as expected.")
	@Test
	void happyPath() {
		final ImmutableList<SemanticInformation> getSemanticInformation =
				getSemanticInformationAlgorithm.getSemanticInformation(primesMappingTable);

		assertEquals(semanticInformation, getSemanticInformation);
	}

}
