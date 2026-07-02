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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.NumberOfSelectionsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

/**
 * Tests of ProcessContext.
 */
@DisplayName("ProcessContext with")
class ProcessContextTest {

	private static final SecureRandom secureRandom = new SecureRandom();
	private static final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
	private static final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);
	private PrimesMappingTable primesMappingTable;
	private NumberOfSelectionsVector numberOfSelectionsVector;
	private PresentationGroupsVector presentationGroupsVector;

	@BeforeEach
	void setup() {
		final int numberOfAllowedWriteInsPlusOne = secureRandom.nextInt(5) + 1;
		final int numberOfSelectableVotingOptions = secureRandom.nextInt(MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS) + 1;
		primesMappingTable = primesMappingTableGenerator.generate(numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne);
		numberOfSelectionsVector = new NumberOfSelectionsVector(ImmutableList.of(1, 1));
		presentationGroupsVector = new PresentationGroupsVector(ImmutableList.of(0, 1));
	}

	@Test
	@DisplayName("null parameters throws NullPointerException")
	void processContextWithNullParametersThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class, () -> new ProcessContext(null, primesMappingTable, numberOfSelectionsVector, presentationGroupsVector)),
				() -> assertThrows(NullPointerException.class, () -> new ProcessContext(gqGroup, null, numberOfSelectionsVector, presentationGroupsVector)),
				() -> assertThrows(NullPointerException.class, () -> new ProcessContext(gqGroup, primesMappingTable, null, presentationGroupsVector)),
				() -> assertThrows(NullPointerException.class, () -> new ProcessContext(gqGroup, primesMappingTable, numberOfSelectionsVector, null))
		);
	}

	@Test
	@DisplayName("inputs from different groups throws an IllegalArgumentException")
	void processContextWithInputsOfDifferentGroupsThrows() {
		final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(gqGroup);
		final PrimesMappingTableGenerator otherGroupPrimesMappingTableGenerator = new PrimesMappingTableGenerator(otherGqGroup);
		final PrimesMappingTable primesMappingTableFromOtherGroup = otherGroupPrimesMappingTableGenerator.generate(1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ProcessContext(gqGroup, primesMappingTableFromOtherGroup, numberOfSelectionsVector, presentationGroupsVector));

		assertEquals("The primes mapping table's entries must belong to the encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("mismatched sizes between numberOfSelectionsVector and presentationGroupsVector throws IllegalArgumentException")
	void processContextWithMismatchedSizesThrows() {
		final NumberOfSelectionsVector mismatchedNsv = new NumberOfSelectionsVector(ImmutableList.of(1, 1, 1));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ProcessContext(gqGroup, primesMappingTable, mismatchedNsv, presentationGroupsVector));

		final String expected = String.format(
				"The size of the number of selections vector and the size of the presentation groups vector must be equal. [numberOfSelectionsVectorSize: %s, presentationGroupsVectorSize: %s]",
				mismatchedNsv.size(), presentationGroupsVector.size());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}
}
