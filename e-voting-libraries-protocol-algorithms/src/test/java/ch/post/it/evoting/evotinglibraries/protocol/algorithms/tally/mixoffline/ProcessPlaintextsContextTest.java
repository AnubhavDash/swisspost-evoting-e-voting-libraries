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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

/**
 * Tests of ProcessPlaintextsContext.
 */
@DisplayName("ProcessPlaintextsContext with")
class ProcessPlaintextsContextTest {

	private static final SecureRandom secureRandom = new SecureRandom();
	private static final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
	private static final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);
	private PrimesMappingTable primesMappingTable;

	@BeforeEach
	void setup() {
		final int numberOfAllowedWriteInsPlusOne = secureRandom.nextInt(5) + 1;
		final int numberOfSelectableVotingOptions = secureRandom.nextInt(MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS) + 1;
		primesMappingTable = primesMappingTableGenerator.generate(numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne);
	}

	@Test
	@DisplayName("null parameters throws NullPointerException")
	void processPlaintextsContextWithNullParametersThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> new ProcessPlaintextsContext(null, primesMappingTable)),
				() -> assertThrows(NullPointerException.class, () -> new ProcessPlaintextsContext(gqGroup, null))
		);
	}

	@Test
	@DisplayName("inputs from different groups throws an IllegalArgumentException")
	void processPlaintextsContextWithInputsOfDifferentGroupsThrows() {
		final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(gqGroup);
		final PrimesMappingTableGenerator otherGroupPrimesMappingTableGenerator = new PrimesMappingTableGenerator(otherGqGroup);
		final PrimesMappingTable primesMappingTableFromOtherGroup = otherGroupPrimesMappingTableGenerator.generate(1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ProcessPlaintextsContext(gqGroup, primesMappingTableFromOtherGroup));

		assertEquals("The primes mapping table's entries must belong to the encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}
}
