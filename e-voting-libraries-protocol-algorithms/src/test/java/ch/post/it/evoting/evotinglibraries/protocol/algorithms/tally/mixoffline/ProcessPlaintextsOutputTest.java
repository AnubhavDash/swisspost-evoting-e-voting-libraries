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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Tests of ProcessPlaintextsOutput.
 */
@DisplayName("A ProcessPlaintextsOutput built with")
class ProcessPlaintextsOutputTest {

	private static final GqGroup gqGroup = GroupTestData.getGroupP59();
	private static final int desiredNumberOfPrimes = 3;
	private static final ImmutableList<ImmutableList<String>> L_decodedVotes = ImmutableList.of(
			ImmutableList.of(
					"ch_test|57a30570-1722-3a7e-a8f9-7dd643d7f33",
					"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0",
					"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1"),
			ImmutableList.of(
					"ch_test|8814c2b6-8c73-38e8-99e6-830bffdf32c6",
					"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0",
					"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1"));
	private static final ImmutableList<ImmutableList<String>> L_writeIns = ImmutableList.of(
			ImmutableList.emptyList(),
			ImmutableList.emptyList()
	);
	private static GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> L_votes;
	private static ProcessPlaintextsOutput.Builder builder;

	@BeforeAll
	static void setUp() {
		L_votes = GroupVector.from(
				GroupVector.of(
						PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, desiredNumberOfPrimes),
						PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, desiredNumberOfPrimes)));
		builder = new ProcessPlaintextsOutput.Builder()
				.setSelectedEncodedVotingOptions(L_votes)
				.setSelectedDecodedVotingOptions(L_decodedVotes)
				.setSelectedDecodedWriteInVotes(L_writeIns);
	}

	@Test
	@DisplayName("any null input throws a NullPointerException.")
	void nullInputThrows() {
		final ProcessPlaintextsOutput.Builder nullSelectedEncodedVotingOptions = builder.setSelectedEncodedVotingOptions(null);
		assertThrows(NullPointerException.class, nullSelectedEncodedVotingOptions::build);

		final ProcessPlaintextsOutput.Builder nullSelectedDecodedVotingOptions = builder.setSelectedDecodedVotingOptions(null);
		assertThrows(NullPointerException.class, nullSelectedDecodedVotingOptions::build);

		final ProcessPlaintextsOutput.Builder nullSelectedDecodedWriteInVotes = builder.setSelectedDecodedWriteInVotes(null);
		assertThrows(NullPointerException.class, nullSelectedDecodedWriteInVotes::build);
	}

	@Test
	@DisplayName("inputs of different sizes throws an IllegalArgumentException.")
	void differentSizesInputThrows() {
		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> smallerL_votes = GroupVector.of(L_votes.get(0));
		final ProcessPlaintextsOutput.Builder smallerSelectedEncodedVotingOptions = builder.setSelectedEncodedVotingOptions(smallerL_votes);
		final IllegalArgumentException illegalArgumentException1 = assertThrows(IllegalArgumentException.class,
				smallerSelectedEncodedVotingOptions::build);

		assertEquals(String.format(
				"The size of the list of all selected encoded voting options and the size of the list of all selected decoded voting options must be equal. [L_votes_size: %s, L_decodedVotes_size: %s]",
				smallerL_votes.size(), L_decodedVotes.size()), Throwables.getRootCause(illegalArgumentException1).getMessage());

		final ImmutableList<ImmutableList<String>> smallerL_decodedVotes = ImmutableList.of(L_decodedVotes.get(0));
		final ProcessPlaintextsOutput.Builder smallerSelectedDecodedVotingOptions = builder.setSelectedDecodedVotingOptions(smallerL_decodedVotes)
				.setSelectedEncodedVotingOptions(L_votes);
		final IllegalArgumentException illegalArgumentException2 = assertThrows(IllegalArgumentException.class,
				smallerSelectedDecodedVotingOptions::build);

		assertEquals(String.format(
				"The size of the list of all selected encoded voting options and the size of the list of all selected decoded voting options must be equal. [L_votes_size: %s, L_decodedVotes_size: %s]",
				L_votes.size(), smallerL_decodedVotes.size()), Throwables.getRootCause(illegalArgumentException2).getMessage());
	}

	@Test
	@DisplayName("inputs with elements of different sizes throws an IllegalArgumentException.")
	void differentElementSizesInputThrows() {
		final ImmutableList<ImmutableList<String>> differentElementSizesL_decodedVotes = ImmutableList.of(
				L_decodedVotes.get(0),
				L_decodedVotes.get(1).subList(0, 1));
		final ProcessPlaintextsOutput.Builder differentElementSizesSelectedDecodedVotingOptions = builder.setSelectedDecodedVotingOptions(
				differentElementSizesL_decodedVotes);
		final IllegalArgumentException illegalArgumentException2 = assertThrows(IllegalArgumentException.class,
				differentElementSizesSelectedDecodedVotingOptions::build);

		assertEquals("All selected decoded voting options must have the same size.", Throwables.getRootCause(illegalArgumentException2).getMessage());
	}

	@Test
	@DisplayName("inputs having different elements sizes throws an IllegalArgumentException.")
	void differentElementSizesInputsThrows() {
		final ImmutableList<ImmutableList<String>> differentElementSizesL_decodedVotes = ImmutableList.of(
				L_decodedVotes.get(0).subList(0, 1),
				L_decodedVotes.get(1).subList(0, 1));
		final ProcessPlaintextsOutput.Builder differentElementSizesDecodedVotingOptions = builder.setSelectedDecodedVotingOptions(
				differentElementSizesL_decodedVotes);
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				differentElementSizesDecodedVotingOptions::build);

		final int encodedVotesSize = L_votes.getElementSize();
		final int decodedVotesSize = differentElementSizesL_decodedVotes.get(0).size();

		assertEquals(String.format(
				"The size of the elements of the list of all selected encoded voting options must be equal to the size of the list of all selected decoded voting options. [encodedVotesSize: %s, decodedVotesSize: %s]",
				encodedVotesSize, decodedVotesSize), Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("valid inputs behaves as expected.")
	void happyPath() {
		final ProcessPlaintextsOutput ProcessPlaintextsOutput = assertDoesNotThrow(builder::build);

		assertEquals(L_votes, ProcessPlaintextsOutput.getSelectedEncodedVotingOptions());
		assertEquals(L_decodedVotes, ProcessPlaintextsOutput.getSelectedDecodedVotingOptions());
		assertEquals(L_writeIns, ProcessPlaintextsOutput.getSelectedDecodedWriteInVotes());
	}

	@Test
	@DisplayName("larger than authorized decoded voting options throws a FailedValidationException.")
	void largerThanAuthorizeDecodedVotingOptionsInputThrows() {
		final ImmutableList<ImmutableList<String>> invalidDecodedVotingOptions = ImmutableList.of(
				ImmutableList.of(
						"ch_test|8KU8zJ0OR0ZDgLTDopHrVRAg4c55w8gqdjHPYWx6kh8CIkRQNbF",
						"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0",
						"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1"),
				ImmutableList.of(
						"ch_test|8814c2b6-8c73-38e8-99e6-830bffdf32c6",
						"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0",
						"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1"));
		final ProcessPlaintextsOutput.Builder invalidSelectedDecodedVotingOptions = builder.setSelectedDecodedVotingOptions(
				invalidDecodedVotingOptions);
		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				invalidSelectedDecodedVotingOptions::build);

		assertTrue(Throwables.getRootCause(failedValidationException).getMessage()
				.startsWith("The given string does not comply with the required format."));
	}

	@ParameterizedTest(name = "inputs with {0} decoded voting options throws a IllegalArgumentException.")
	@MethodSource("provideInvalidDecodedVotingOptions")
	void invalidDecodedVotingOptionsSizesInputsThrows(final String usecase, final ImmutableList<ImmutableList<String>> invalidDecodedVotingOptions) {
		final ProcessPlaintextsOutput.Builder invalidSelectedDecodedVotingOptions = builder.setSelectedDecodedVotingOptions(
				invalidDecodedVotingOptions);
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				invalidSelectedDecodedVotingOptions::build);

		assertTrue(Throwables.getRootCause(illegalArgumentException).getMessage()
				.startsWith("The actual voting option should be either two or three identifications concatenated using"));
	}

	private static Stream<Arguments> provideInvalidDecodedVotingOptions() {
		return Stream.of(
				Arguments.of("empty",
						ImmutableList.of(
								ImmutableList.of(
										"|",
										"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0",
										"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1"),
								ImmutableList.of(
										"ch_test|8814c2b6-8c73-38e8-99e6-830bffdf32c6",
										"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0",
										"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1"))),
				Arguments.of("blank id in",
						ImmutableList.of(
								ImmutableList.of(
										" ",
										"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0",
										"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1"),
								ImmutableList.of(
										"ch_test|8814c2b6-8c73-38e8-99e6-830bffdf32c6",
										"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|0",
										"majorz_test|b9c57a40-a555-35e1-972c-a1a6b7e03381|1")))
		);
	}

}