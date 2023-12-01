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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils.genPrimesMappingTable;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Tests of ProcessPlaintextsContext.
 */
@DisplayName("ProcessPlaintextsContext with")
class ProcessPlaintextsContextTest {

	private static final SecureRandom secureRandom = new SecureRandom();
	private static final Random random = RandomFactory.createRandom();
	private static final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private static final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private PrimesMappingTable primesMappingTable;

	@BeforeEach
	void setup() {
		final int numberOfAllowedWriteInsPlusOne = secureRandom.nextInt(5) + 1;
		final int numberOfSelectableVotingOptions = secureRandom.nextInt(120) + 1;
		primesMappingTable = genPrimesMappingTable(gqGroup, numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne);
	}

	@Test
	@DisplayName("null parameters throws NullPointerException")
	void processPlaintextsContextWithNullParametersThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> new ProcessPlaintextsContext(null, electionEventId, ballotBoxId, primesMappingTable)),
				() -> assertThrows(NullPointerException.class, () ->
						new ProcessPlaintextsContext(gqGroup, null, ballotBoxId, primesMappingTable)),
				() -> assertThrows(NullPointerException.class,
						() -> new ProcessPlaintextsContext(gqGroup, electionEventId, null, primesMappingTable)),
				() -> assertThrows(NullPointerException.class, () -> new ProcessPlaintextsContext(gqGroup, electionEventId, ballotBoxId, null))
		);
	}

	@Test
	@DisplayName("invalid UUID throws FailedValidationException")
	void processPlaintextsContextWithInvalidUUIDThrows() {
		assertAll(
				() -> assertThrows(FailedValidationException.class,
						() -> new ProcessPlaintextsContext(gqGroup, "invalid UUID", ballotBoxId, primesMappingTable)),
				() -> assertThrows(FailedValidationException.class, () ->
						new ProcessPlaintextsContext(gqGroup, electionEventId, "invalid UUID", primesMappingTable))
		);
	}

	@Test
	@DisplayName("inputs from different groups throws an IllegalArgumentException")
	void processPlaintextsContextWithInputsOfDifferentGroupsThrows() {
		final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(gqGroup);
		final PrimesMappingTable primesMappingTableFromOtherGroup = genPrimesMappingTable(otherGqGroup, 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ProcessPlaintextsContext(gqGroup, electionEventId, ballotBoxId, primesMappingTableFromOtherGroup));

		assertEquals("The primes mapping table's entries must belong to the encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}
}
