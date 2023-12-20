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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.evotinglibraries.domain.election.ElectionAttributesAliasConstants.ALIAS_JOIN_DELIMITER;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants;

@DisplayName("A PrimesMappingTable")
class PrimesMappingTableTest {

	private static final GqGroup GQ_GROUP = GroupTestData.getGroupP59();
	private static final int DESIRED_NUMBER_OF_PRIMES = 3;
	private static final String BLANK_SEMANTIC_INFORMATION = "BLANK|First|John|John|1975-02-02";
	private static final String SEMANTIC_INFORMATION = "NON_BLANK|First|John|John|1975-02-02";
	private static final String CORRECTNESS_INFORMATION = "correctnessInformation1";
	private static final String CORRECTNESS_INFORMATION2 = "correctnessInformation2";
	private static final String CORRECTNESS_INFORMATION3 = "correctnessInformation3";

	private static List<PrimesMappingTableEntry> primesMappingTableEntries;
	private static GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers;
	private static List<String> actualVotingOptions;

	@BeforeAll
	static void setUpAll() {
		actualVotingOptions = IntStream.range(0, DESIRED_NUMBER_OF_PRIMES)
				.mapToObj(i -> "nrw_test|1d48f2f5-08a3-4d1f-be5e-80cfb6ed76e4|" + i)
				.toList();
		smallPrimeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(GQ_GROUP, DESIRED_NUMBER_OF_PRIMES + 1);
		primesMappingTableEntries = List.of(
				new PrimesMappingTableEntry(actualVotingOptions.get(0), smallPrimeGroupMembers.get(0), SEMANTIC_INFORMATION, CORRECTNESS_INFORMATION),
				new PrimesMappingTableEntry(actualVotingOptions.get(1), smallPrimeGroupMembers.get(1), SEMANTIC_INFORMATION,
						CORRECTNESS_INFORMATION2),
				new PrimesMappingTableEntry(actualVotingOptions.get(2), smallPrimeGroupMembers.get(2), BLANK_SEMANTIC_INFORMATION,
						CORRECTNESS_INFORMATION3)
		);
	}

	@Test
	@DisplayName("from a null entry, throws a NullPointerException.")
	void addNullEntryThrows() {
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTable = GroupVector.of();
		assertAll(
				() -> assertThrows(NullPointerException.class, () -> PrimesMappingTable.from(null)),
				() -> assertThrows(NullPointerException.class, () -> new PrimesMappingTable(null, pTable)),
				() -> assertThrows(NullPointerException.class, () -> new PrimesMappingTable(GQ_GROUP, null))
		);
	}

	@Test
	@DisplayName("from an empty entry, throws an IllegalArgumentException.")
	void addEmptyEntryThrows() {
		final List<PrimesMappingTableEntry> emptyList = List.of();
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> PrimesMappingTable.from(emptyList));

		assertEquals("The vector of primes mapping table entries cannot be empty.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("with an encryption group different than the one of the entries, throws an IllegalArgumentException.")
	void newPrimesMappingTableDifferentGroupsThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(GQ_GROUP);
		final GroupVector<PrimesMappingTableEntry, GqGroup> pTable = GroupVector.from(primesMappingTableEntries);

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new PrimesMappingTable(differentGqGroup, pTable));

		assertEquals("The primes mapping table encryption group must be equal to the group of the primes mapping table entries.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from a non-null entry, behaves as expected.")
	void addBehavesAsExpected() {
		assertEquals(DESIRED_NUMBER_OF_PRIMES, PrimesMappingTable.from(primesMappingTableEntries).size());
	}

	@Test
	@DisplayName("from entries containing duplicated actual voting options, throws an IllegalArgumentException.")
	void addAlreadyExistingActualVotingOptionEntryThrows() {

		final List<PrimesMappingTableEntry> duplicatedPrimesMappingTableEntries = List.of(primesMappingTableEntries.get(0),
				new PrimesMappingTableEntry(actualVotingOptions.get(0), smallPrimeGroupMembers.get(1), SEMANTIC_INFORMATION,
						CORRECTNESS_INFORMATION));

		final IllegalArgumentException illegalArgumentException =
				assertThrows(IllegalArgumentException.class, () -> PrimesMappingTable.from(duplicatedPrimesMappingTableEntries));

		assertEquals("The primes mapping table entries contain duplicated actual voting options.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from entries containing duplicated encoded voting options, throws an IllegalArgumentException.")
	void addAlreadyExistingEncodedVotingOptionEntryThrows() {

		final List<PrimesMappingTableEntry> duplicatedPrimesMappingTableEntries = List.of(primesMappingTableEntries.get(0),
				new PrimesMappingTableEntry(actualVotingOptions.get(1), smallPrimeGroupMembers.get(0), SEMANTIC_INFORMATION,
						CORRECTNESS_INFORMATION));

		final IllegalArgumentException illegalArgumentException =
				assertThrows(IllegalArgumentException.class, () -> PrimesMappingTable.from(duplicatedPrimesMappingTableEntries));

		assertEquals("The primes mapping table entries contain duplicated encoded voting options.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from entries not containing blank voting option, throws an IllegalArgumentException.")
	void noBlankVotingOptionEntryThrows() {

		final List<PrimesMappingTableEntry> noBlankVotingOptionPrimesMappingTableEntries = primesMappingTableEntries.subList(0, 2);

		final IllegalArgumentException illegalArgumentException =
				assertThrows(IllegalArgumentException.class, () -> PrimesMappingTable.from(noBlankVotingOptionPrimesMappingTableEntries));

		assertEquals("The primes mapping table entries must contain at least one blank voting option.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from too many entries, throws an IllegalArgumentException.")
	void fromWithTooManyThrows() {

		final GroupVector<PrimesMappingTableEntry, GqGroup> entries = IntStream.range(0, VotingOptionsConstants.MAXIMUM_NUMBER_OF_VOTING_OPTIONS + 1)
				.mapToObj(i -> new PrimesMappingTableEntry(actualVotingOptions.get(0) + "i", smallPrimeGroupMembers.get(0), SEMANTIC_INFORMATION,
						CORRECTNESS_INFORMATION))
				.collect(GroupVector.toGroupVector());

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new PrimesMappingTable(GQ_GROUP, entries));

		assertEquals(String.format("The primes mapping table cannot have more than omega elements. [omega: %s]",
				VotingOptionsConstants.MAXIMUM_NUMBER_OF_VOTING_OPTIONS), Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with null input throws a NullPointerException.")
	void getPrimesMappingTableEntryNullInputThrows() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);

		assertThrows(NullPointerException.class, () -> primesMappingTable.getPrimesMappingTableEntry((PrimeGqElement) null));
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with an invalid input throws a NoSuchElementException.")
	void getPrimesMappingTableEntryInvalidInputThrows() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);
		final PrimeGqElement encodedVotingOption = smallPrimeGroupMembers.get(DESIRED_NUMBER_OF_PRIMES);

		assertThrows(NoSuchElementException.class, () -> primesMappingTable.getPrimesMappingTableEntry(encodedVotingOption));
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with a valid input behaves as expected.")
	void getPrimesMappingTableEntryHappyPath() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);
		final PrimeGqElement encodedVotingOption = smallPrimeGroupMembers.get(0);
		final String actualVotingOption = actualVotingOptions.get(0);

		final PrimesMappingTableEntry primesMappingTableEntry =
				assertDoesNotThrow(() -> primesMappingTable.getPrimesMappingTableEntry(encodedVotingOption));

		assertEquals(encodedVotingOption, primesMappingTableEntry.encodedVotingOption());
		assertEquals(actualVotingOption, primesMappingTableEntry.actualVotingOption());
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with null input throws a NullPointerException.")
	void getPrimesMappingTableEntryForNullActualVotingOptionInputThrows() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);

		assertThrows(NullPointerException.class, () -> primesMappingTable.getPrimesMappingTableEntry((String) null));
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with an invalid input throws a IllegalArgumentException.")
	void getPrimesMappingTableEntryInvalidActualVotingOptionFormatInputThrows() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> primesMappingTable.getPrimesMappingTableEntry("one|two|three|four"));

		assertEquals(String.format("The actual voting option should be either one, two or three identifications concatenated using %s.",
				ALIAS_JOIN_DELIMITER), Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with an invalid input throws a NoSuchElementException.")
	void getPrimesMappingTableEntryInvalidActualVotingOptionInputThrows() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);

		assertThrows(NoSuchElementException.class, () -> primesMappingTable.getPrimesMappingTableEntry("avo"));
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with a valid input behaves as expected.")
	void getPrimesMappingTableEntryForActualVotingOptionHappyPath() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);

		final String actualVotingOption = actualVotingOptions.get(0);

		final PrimesMappingTableEntry primesMappingTableEntry =
				assertDoesNotThrow(() -> primesMappingTable.getPrimesMappingTableEntry(actualVotingOption));

		assertEquals(actualVotingOption, primesMappingTableEntry.actualVotingOption());
	}

	@Test
	@DisplayName("from valid entries, calling getCiVotingOptions behaves as expected.")
	void getCiVotingOptionsHappyPath() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);

		final List<String> ciVotingOptions = assertDoesNotThrow(primesMappingTable::getCiVotingOptions);
		assertEquals(List.of(CORRECTNESS_INFORMATION, CORRECTNESS_INFORMATION2, CORRECTNESS_INFORMATION3), ciVotingOptions);
	}
}
