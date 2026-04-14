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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;

/**
 * Tests of ProcessPlaintextsOutput.
 */
@DisplayName("A ProcessPlaintextsOutput built with")
class ProcessPlaintextsOutputTest {

	private static final int DESIRED_NUMBER_OF_PRIMES = 3;
	private static final GqGroup gqGroup = GroupTestData.getGroupP59();
	private static final ImmutableList<ImmutableList<ActualVotingOption>> listOfDecodedVotes = ImmutableList.of(
			ImmutableList.of(
					new ActualVotingOption("ch_test|57a30570-1722-3a7e-a8f9-7dd643d7f33"),
					new ActualVotingOption("majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0"),
					new ActualVotingOption("majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1")),
			ImmutableList.of(
					new ActualVotingOption("ch_test|8814c2b6-8c73-38e8-99e6-830bffdf32c6"),
					new ActualVotingOption("majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0"),
					new ActualVotingOption("majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1")));
	private static final ImmutableList<ImmutableList<String>> listOfDecodedWriteIns = ImmutableList.of(
			ImmutableList.emptyList(),
			ImmutableList.emptyList()
	);
	private static GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> listOfDecryptedVotes;
	private static ProcessPlaintextsOutput.Builder builder;

	@BeforeAll
	static void setUp() {
		listOfDecryptedVotes = GroupVector.from(
				GroupVector.of(
						PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, DESIRED_NUMBER_OF_PRIMES),
						PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, DESIRED_NUMBER_OF_PRIMES)));
		builder = new ProcessPlaintextsOutput.Builder()
				.setListOfDecryptedVotes(listOfDecryptedVotes)
				.setListOfDecodedVotes(listOfDecodedVotes)
				.setListOfDecodedWriteIns(listOfDecodedWriteIns);
	}

	@Test
	@DisplayName("any null input throws a NullPointerException.")
	void nullInputThrows() {
		final ProcessPlaintextsOutput.Builder nullSelectedEncodedVotingOptions = builder.setListOfDecryptedVotes(null);
		assertThrows(NullPointerException.class, nullSelectedEncodedVotingOptions::build);

		final ProcessPlaintextsOutput.Builder nullSelectedDecodedVotingOptions = builder.setListOfDecodedVotes(null);
		assertThrows(NullPointerException.class, nullSelectedDecodedVotingOptions::build);

		final ProcessPlaintextsOutput.Builder nullSelectedDecodedWriteInVotes = builder.setListOfDecodedWriteIns(null);
		assertThrows(NullPointerException.class, nullSelectedDecodedWriteInVotes::build);
	}

	@Test
	@DisplayName("inputs of different sizes throws an IllegalArgumentException.")
	void differentSizesInputThrows() {
		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> smallerListOfDecryptedVotes = GroupVector.of(
				listOfDecryptedVotes.getFirst());
		final ProcessPlaintextsOutput.Builder smallerSelectedEncodedVotingOptions = builder.setListOfDecryptedVotes(smallerListOfDecryptedVotes);
		final IllegalArgumentException illegalArgumentException1 = assertThrows(IllegalArgumentException.class,
				smallerSelectedEncodedVotingOptions::build);

		assertEquals(String.format(
				"The size of the list of decrypted votes and the size of the list of decoded votes must be equal. [L_votes_size: %s, L_decodedVotes_size: %s]",
				smallerListOfDecryptedVotes.size(), listOfDecodedVotes.size()), Throwables.getRootCause(illegalArgumentException1).getMessage());

		final ImmutableList<ImmutableList<ActualVotingOption>> smallerListOfDecodedVotes = ImmutableList.of(listOfDecodedVotes.get(0));
		final ProcessPlaintextsOutput.Builder smallerSelectedDecodedVotingOptions = builder.setListOfDecodedVotes(smallerListOfDecodedVotes)
				.setListOfDecryptedVotes(listOfDecryptedVotes);
		final IllegalArgumentException illegalArgumentException2 = assertThrows(IllegalArgumentException.class,
				smallerSelectedDecodedVotingOptions::build);

		assertEquals(String.format(
				"The size of the list of decrypted votes and the size of the list of decoded votes must be equal. [L_votes_size: %s, L_decodedVotes_size: %s]",
				listOfDecryptedVotes.size(), smallerListOfDecodedVotes.size()), Throwables.getRootCause(illegalArgumentException2).getMessage());
	}

	@Test
	@DisplayName("inputs with elements of different sizes throws an IllegalArgumentException.")
	void differentElementSizesInputThrows() {
		final ImmutableList<ImmutableList<ActualVotingOption>> differentElementSizesListOfDecodedVotes = ImmutableList.of(
				listOfDecodedVotes.get(0),
				listOfDecodedVotes.get(1).subList(0, 1));
		final ProcessPlaintextsOutput.Builder differentElementSizesSelectedDecodedVotingOptions = builder.setListOfDecodedVotes(
				differentElementSizesListOfDecodedVotes);
		final IllegalArgumentException illegalArgumentException2 = assertThrows(IllegalArgumentException.class,
				differentElementSizesSelectedDecodedVotingOptions::build);

		assertEquals("All decoded votes must have the same size.", Throwables.getRootCause(illegalArgumentException2).getMessage());
	}

	@Test
	@DisplayName("inputs having different elements sizes throws an IllegalArgumentException.")
	void differentElementSizesInputsThrows() {
		final ImmutableList<ImmutableList<ActualVotingOption>> differentElementSizesLisOfDecodedVotes = ImmutableList.of(
				listOfDecodedVotes.get(0).subList(0, 1),
				listOfDecodedVotes.get(1).subList(0, 1));
		final ProcessPlaintextsOutput.Builder differentElementSizesDecodedVotingOptions = builder.setListOfDecodedVotes(
				differentElementSizesLisOfDecodedVotes);
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				differentElementSizesDecodedVotingOptions::build);

		final int encodedVotesSize = listOfDecryptedVotes.getElementSize();
		final int decodedVotesSize = differentElementSizesLisOfDecodedVotes.get(0).size();

		assertEquals(String.format(
				"The size of the elements of the list of decrypted votes must be equal to the size of the list of decoded votes. [decryptedVotesSize: %s, decodedVotesSize: %s]",
				encodedVotesSize, decodedVotesSize), Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("valid inputs behaves as expected.")
	void happyPath() {
		final ProcessPlaintextsOutput processPlaintextsOutput = assertDoesNotThrow(builder::build);

		assertEquals(listOfDecryptedVotes, processPlaintextsOutput.getListOfDecryptedVotes());
		assertEquals(listOfDecodedVotes, processPlaintextsOutput.getListOfDecodedVotes());
		assertEquals(listOfDecodedWriteIns, processPlaintextsOutput.getListOfDecodedWriteIns());
	}
}
