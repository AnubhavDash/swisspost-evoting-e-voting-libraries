/*
 * (c) Copyright 2025 Swiss Post Ltd.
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

import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.NoSuchElementException;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

@DisplayName("A PrimesMappingTable")
class PrimesMappingTableTest {

	private static final int DESIRED_NUMBER_OF_PRIMES = 3;

	private static ImmutableList<PrimesMappingTableEntry> primesMappingTableEntries;
	private static GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers;
	private static GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions;
	private static ImmutableList<ActualVotingOption> actualVotingOptions;

	@BeforeAll
	static void setUpAll() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		smallPrimeGroupMembers = getSmallPrimeGroupMembers(gqGroup, DESIRED_NUMBER_OF_PRIMES + 1);

		final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);
		encodedVotingOptions = smallPrimeGroupMembers.subVector(0, DESIRED_NUMBER_OF_PRIMES);
		primesMappingTableEntries = primesMappingTableGenerator.generate(encodedVotingOptions)
				.pTable()
				.stream()
				.collect(ImmutableList.toImmutableList());
		actualVotingOptions = primesMappingTableEntries.stream()
				.map(PrimesMappingTableEntry::actualVotingOption)
				.collect(ImmutableList.toImmutableList());
	}

	@Test
	@DisplayName("from a null entry, throws a NullPointerException.")
	void fromNullEntryThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class, () -> PrimesMappingTable.from(null)),
				() -> assertThrows(NullPointerException.class, () -> new PrimesMappingTable(null))
		);
	}

	@Test
	@DisplayName("from an empty entry, throws an IllegalArgumentException.")
	void fromEmptyEntryThrows() {
		final ImmutableList<PrimesMappingTableEntry> emptyList = ImmutableList.emptyList();
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> PrimesMappingTable.from(emptyList));

		assertEquals("The vector of primes mapping table entries cannot be empty.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from a non-null entry, behaves as expected.")
	void fromBehavesAsExpected() {
		assertEquals(DESIRED_NUMBER_OF_PRIMES, PrimesMappingTable.from(primesMappingTableEntries).getNumberOfVotingOptions());
	}

	@Test
	@DisplayName("from entries containing duplicated actual voting options, throws an IllegalArgumentException.")
	void fromAlreadyExistingActualVotingOptionEntryThrows() {
		final ImmutableList<PrimesMappingTableEntry> duplicatedPrimesMappingTableEntries = ImmutableList.of(primesMappingTableEntries.getFirst(),
				new PrimesMappingTableEntry(actualVotingOptions.getFirst(), encodedVotingOptions.getLast(),
						primesMappingTableEntries.getLast().semanticInformation(), primesMappingTableEntries.getLast().correctnessInformation()));

		final IllegalArgumentException illegalArgumentException =
				assertThrows(IllegalArgumentException.class, () -> PrimesMappingTable.from(duplicatedPrimesMappingTableEntries));

		assertEquals("The primes mapping table entries contain duplicated actual voting options.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from entries containing duplicated encoded voting options, throws an IllegalArgumentException.")
	void fromAlreadyExistingEncodedVotingOptionEntryThrows() {
		final ImmutableList<PrimesMappingTableEntry> duplicatedPrimesMappingTableEntries = ImmutableList.of(primesMappingTableEntries.getFirst(),
				new PrimesMappingTableEntry(primesMappingTableEntries.getLast().actualVotingOption(), encodedVotingOptions.getFirst(),
						primesMappingTableEntries.getLast().semanticInformation(), primesMappingTableEntries.getLast().correctnessInformation()));

		final IllegalArgumentException illegalArgumentException =
				assertThrows(IllegalArgumentException.class, () -> PrimesMappingTable.from(duplicatedPrimesMappingTableEntries));

		assertEquals("The primes mapping table entries contain duplicated encoded voting options.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from entries not containing blank voting option, throws an IllegalArgumentException.")
	void fromNoBlankVotingOptionEntryThrows() {

		final ImmutableList<PrimesMappingTableEntry> noBlankVotingOptionPrimesMappingTableEntries = IntStream.range(0, DESIRED_NUMBER_OF_PRIMES)
				.mapToObj(i -> new PrimesMappingTableEntry(
						primesMappingTableEntries.get(i).actualVotingOption(),
						encodedVotingOptions.get(i),
						new SemanticInformation(String.format("NON_BLANK|Candidate %d", i)),
						primesMappingTableEntries.get(i).correctnessInformation()
				))
				.collect(ImmutableList.toImmutableList());

		final IllegalArgumentException illegalArgumentException =
				assertThrows(IllegalArgumentException.class, () -> PrimesMappingTable.from(noBlankVotingOptionPrimesMappingTableEntries));

		assertEquals("The primes mapping table entries must contain at least one blank voting option.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("from too many entries, throws an IllegalArgumentException.")
	void fromWithTooManyThrows() {

		final GroupVector<PrimesMappingTableEntry, GqGroup> entries = IntStream.range(0, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS
						+ 1)
				.mapToObj(i -> new PrimesMappingTableEntry(
						new ActualVotingOption(actualVotingOptions.getFirst().value() + "i"),
						primesMappingTableEntries.getFirst().encodedVotingOption(),
						primesMappingTableEntries.getFirst().semanticInformation(),
						primesMappingTableEntries.getFirst().correctnessInformation())
				)
				.collect(GroupVector.toGroupVector());

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, () -> new PrimesMappingTable(entries));

		assertEquals(String.format("The primes mapping table cannot have more than n_sup elements. [n_sup: %s]",
				MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS), Throwables.getRootCause(illegalArgumentException).getMessage());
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

		final PrimeGqElement encodedVotingOptionNotInPTable = smallPrimeGroupMembers.get(DESIRED_NUMBER_OF_PRIMES);

		assertThrows(NoSuchElementException.class, () -> primesMappingTable.getPrimesMappingTableEntry(encodedVotingOptionNotInPTable));
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with a valid input behaves as expected.")
	void getPrimesMappingTableEntryHappyPath() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);
		final PrimeGqElement encodedVotingOption = encodedVotingOptions.getFirst();
		final ActualVotingOption actualVotingOption = actualVotingOptions.getFirst();

		final PrimesMappingTableEntry primesMappingTableEntry =
				assertDoesNotThrow(() -> primesMappingTable.getPrimesMappingTableEntry(encodedVotingOption));

		assertEquals(encodedVotingOption, primesMappingTableEntry.encodedVotingOption());
		assertEquals(actualVotingOption, primesMappingTableEntry.actualVotingOption());
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with null input throws a NullPointerException.")
	void getPrimesMappingTableEntryForNullActualVotingOptionInputThrows() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);

		assertThrows(NullPointerException.class, () -> primesMappingTable.getPrimesMappingTableEntry((ActualVotingOption) null));
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with an invalid input throws a NoSuchElementException.")
	void getPrimesMappingTableEntryInvalidActualVotingOptionInputThrows() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);

		final ActualVotingOption actualVotingOptionNotInPTable = new ActualVotingOption("avo|id");

		assertThrows(NoSuchElementException.class, () -> primesMappingTable.getPrimesMappingTableEntry(actualVotingOptionNotInPTable));
	}

	@Test
	@DisplayName("from valid entries, calling getPrimesMappingTableEntry with a valid input behaves as expected.")
	void getPrimesMappingTableEntryForActualVotingOptionHappyPath() {

		final PrimesMappingTable primesMappingTable = PrimesMappingTable.from(primesMappingTableEntries);

		final ActualVotingOption actualVotingOption = actualVotingOptions.getFirst();

		final PrimesMappingTableEntry primesMappingTableEntry =
				assertDoesNotThrow(() -> primesMappingTable.getPrimesMappingTableEntry(actualVotingOption));

		assertEquals(actualVotingOption, primesMappingTableEntry.actualVotingOption());
	}
}
