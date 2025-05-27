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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;

class DecodeWriteInsContextTest {

	private GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions;
	private int numberOfSelections;
	private int numberOfWriteInsPlusOne;

	@BeforeEach
	void setup() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
		writeInVotingOptions = GroupVector.of(gqGroupGenerator.genSmallPrimeMember(), gqGroupGenerator.genSmallPrimeMember());
		numberOfSelections = 30;
		numberOfWriteInsPlusOne = 3;
	}

	@Test
	@DisplayName("encodedWriteInVotingOptions is null throws a NullPointerException")
	void writeInVotingOptionsNullThrows() {
		assertThrows(NullPointerException.class, () -> new DecodeWriteInsContext(null, numberOfSelections, numberOfWriteInsPlusOne));
	}

	@Test
	@DisplayName("numberOfSelections too small throws an IllegalArgumentException")
	void numberOfSelectionsTooSmallThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new DecodeWriteInsContext(writeInVotingOptions, 0, numberOfWriteInsPlusOne));
		assertEquals("The number of selections must be strictly positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("numberOfSelections too big throws an IllegalArgumentException")
	void numberOfSelectionsTooBigThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new DecodeWriteInsContext(writeInVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1, numberOfWriteInsPlusOne));
		final String expected = String.format(
				"The number of selections must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("numberOfWriteInsPlusOne too small throws an IllegalArgumentException")
	void numberOfWriteInsTooSmallThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new DecodeWriteInsContext(writeInVotingOptions, numberOfSelections, 0));
		assertEquals("The number of write-ins + 1 must be strictly positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("numberOfWriteInsPlusOne too big throws an IllegalArgumentException")
	void numberOfWriteInsTooBigThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new DecodeWriteInsContext(writeInVotingOptions, numberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2));
		final String expected = String.format(
				"The number of write-ins + 1 must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("numberOfWriteInsPlusOne - 1 bigger than numberOfSelections throws an IllegalArgumentException")
	void numberOfWriteInsBiggerThanNumberOfSelectionsThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new DecodeWriteInsContext(writeInVotingOptions, numberOfWriteInsPlusOne - 2, numberOfWriteInsPlusOne));
		final String expected = String.format(
				"delta - 1 must be smaller or equal to psi. [delta: %s, psi: %s]",
				numberOfWriteInsPlusOne, numberOfWriteInsPlusOne - 2);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("encodedWriteInVotingOptions size and numberOfWriteInsPlusOne - 1 different throws an IllegalArgumentException")
	void writeInVotingOptionsSizeAndNumberOfWriteInsDifferentThrows() {
		final GroupVector<PrimeGqElement, GqGroup> differentSizeWriteInVotingOptions = GroupVector.of();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new DecodeWriteInsContext(differentSizeWriteInVotingOptions, numberOfSelections, numberOfWriteInsPlusOne));
		final String expected = String.format(
				"The number of encoded write-in voting options must be equal to the number of write-ins. [p_w_tilde_size: %s, delta - 1: %s]", 0,
				numberOfWriteInsPlusOne - 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}
}
