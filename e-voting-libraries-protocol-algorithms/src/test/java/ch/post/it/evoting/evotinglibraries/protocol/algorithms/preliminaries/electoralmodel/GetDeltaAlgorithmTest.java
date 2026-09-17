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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

@DisplayName("A GetDeltaAlgorithm calling getDelta")
class GetDeltaAlgorithmTest {
	private static final PrimesMappingTable PRIMES_MAPPING_TABLE = new PrimesMappingTableGenerator().generate();

	private static final GetWriteInEncodedVotingOptionsAlgorithm GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM = new GetWriteInEncodedVotingOptionsAlgorithm();
	private static final GetDeltaAlgorithm GET_DELTA_ALGORITHM = new GetDeltaAlgorithm(GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM);

	@Test
	@DisplayName("with any null input throws a NullPointerException.")
	void nullInputThrows() {
		assertThrows(NullPointerException.class, () -> GET_DELTA_ALGORITHM.getDelta(null));
	}

	@Test
	@DisplayName("with valid inputs behaves as expected.")
	void happyPath() {

		final int delta = GET_DELTA_ALGORITHM.getDelta(PRIMES_MAPPING_TABLE);

		assertEquals(4, delta);
	}

	@ParameterizedTest(name = "with {0} allowed write-ins plus one, delta equals {0}")
	@DisplayName("returns the number of allowed write-ins plus one, including the boundary of zero write-ins.")
	@ValueSource(ints = { 1, 5 })
	void returnsNumberOfAllowedWriteInsPlusOne(final int numberOfAllowedWriteInsPlusOne) {
		final int numberOfSelectableVotingOptions = 4;
		final PrimesMappingTable primesMappingTable = new PrimesMappingTableGenerator().generate(numberOfSelectableVotingOptions,
				numberOfAllowedWriteInsPlusOne);

		final int delta = GET_DELTA_ALGORITHM.getDelta(primesMappingTable);

		assertEquals(numberOfAllowedWriteInsPlusOne, delta);
	}
}
