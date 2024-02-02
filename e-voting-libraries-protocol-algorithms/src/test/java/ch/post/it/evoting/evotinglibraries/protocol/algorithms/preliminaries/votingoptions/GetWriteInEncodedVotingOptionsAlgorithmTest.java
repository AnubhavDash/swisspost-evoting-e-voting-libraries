/*
 * (c) Copyright 2024 Swiss Post Ltd.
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

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils;

@DisplayName("A GetWriteInEncodedVotingOptionsAlgorithm calling getWriteInEncodedVotingOptions")
class GetWriteInEncodedVotingOptionsAlgorithmTest {
	private static final GqGroup GQ_GROUP = GroupTestData.getLargeGqGroup();
	private static final GetWriteInEncodedVotingOptionsAlgorithm GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM = new GetWriteInEncodedVotingOptionsAlgorithm();

	private static PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setUp() {
		primesMappingTable = PrimesMappingTableUtils.genPrimesMappingTable(GQ_GROUP);
	}

	@DisplayName("with any null input throws a NullPointerException.")
	@Test
	void nullInputThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM.getWriteInEncodedVotingOptions(null))
		);
	}

	@DisplayName("with valid inputs behaves as expected.")
	@Test
	void happyPath() {

		final GroupVector<PrimeGqElement, GqGroup> writeInEncodedVotingOptions = GET_WRITE_IN_ENCODED_VOTING_OPTIONS_ALGORITHM.getWriteInEncodedVotingOptions(
				primesMappingTable);

		assertEquals(3, writeInEncodedVotingOptions.size());
	}
}