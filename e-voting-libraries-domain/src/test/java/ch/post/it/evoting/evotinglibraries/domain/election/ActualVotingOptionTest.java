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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.ACTUAL_VOTING_OPTION_DELIMITER;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getAbstentionPositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getAnswerActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getBlankCandidatePositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getCandidateActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getListActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getWriteInPositionActualVotingOption;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Actual voting option")
class ActualVotingOptionTest {

	@Nested
	@DisplayName("from constructor with")
	class ConstructorTest {
		@Test
		@DisplayName("a null value throws a NullPointerException")
		void actualVotingOptionWithNullArgumentThrows() {
			assertThrows(NullPointerException.class, () -> new ActualVotingOption(null));
		}

		@ParameterizedTest
		@MethodSource("provideInvalidNumberOfIdentifications")
		@DisplayName("invalid number of identifications throws an IllegalArgumentException")
		void actualVotingOptionWithInvalidNumberOfIdentificationsThrows(final String invalidActualVotingOption) {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ActualVotingOption(invalidActualVotingOption));
			final String expectedMessage = String.format(
					"The actual voting option should be either two or three identifications concatenated using %s.",
					ACTUAL_VOTING_OPTION_DELIMITER);
			assertEquals(expectedMessage, exception.getMessage());
		}

		@Test
		@DisplayName("non-integer candidate accumulation throws a NumberFormatException")
		void actualVotingOptionWithNonIntegerCandidateAccumulationThrows() {
			assertThrows(NumberFormatException.class, () -> new ActualVotingOption("a|b|c"));
		}

		@Test
		@DisplayName("a negative candidate accumulation throws an IllegalArgumentException")
		void actualVotingOptionWithNegativeCandidateAccumulationThrows() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ActualVotingOption("a|b|-1"));
			final String expectedMessage = "The candidate accumulation must be a non-negative integer converted to a string.";
			assertEquals(expectedMessage, exception.getMessage());
		}

		@ParameterizedTest
		@MethodSource("provideInvalidXsTokenIdentifications")
		@DisplayName("a non xs:token identification throws a FailedValidationException")
		void actualVotingOptionWithNonXsTokenThrows(final String invalidActualVotingOption) {
			assertThrows(FailedValidationException.class, () -> new ActualVotingOption(invalidActualVotingOption));
		}

		@ParameterizedTest
		@MethodSource("provideMalformedStructure")
		@DisplayName("a malformed structure throws a FailedValidationException")
		void actualVotingOptionWithMalformedStructureThrows(final String invalidActualVotingOption) {
			assertThrows(FailedValidationException.class, () -> new ActualVotingOption(invalidActualVotingOption));
		}

		@Test
		@DisplayName("allowed number of identifications as xs:tokens does not throw")
		void actualVotingOptionHappyPath() {
			assertDoesNotThrow(() -> new ActualVotingOption("ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572"));
			assertDoesNotThrow(() -> new ActualVotingOption("ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572|0"));
			assertDoesNotThrow(() -> new ActualVotingOption("ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572|1"));
		}

		private static Stream<Arguments> provideInvalidNumberOfIdentifications() {
			return Stream.of(Arguments.of(""), Arguments.of(" "), Arguments.of("a"), Arguments.of("a|b|c|d"), Arguments.of("a|b||"));
		}

		private static Stream<Arguments> provideInvalidXsTokenIdentifications() {
			return Stream.of(
					Arguments.of("8KU8zJ0OR0ZDgLTDopHrVRAg4c55w8gqdjHPYWx6kh8CIkRQNbF|0"),
					Arguments.of("ap|éosidvnbq13458zœ¶@¼←“þ“ ¢@]œ“→”@µ€ĸ@{þ"),
					Arguments.of("ch_test|abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXY")
			);
		}

		private static Stream<Arguments> provideMalformedStructure() {
			return Stream.of(Arguments.of("|"), Arguments.of("|a|b"), Arguments.of("a|"), Arguments.of("a||b"), Arguments.of("a|b|"));
		}
	}

	@Nested
	@DisplayName("get identifier number")
	class GetIdentifierTest {

		private String firstIdentifier;
		private String secondIdentifier;
		private ActualVotingOption actualVotingOption;

		@BeforeEach
		void setUp() {
			firstIdentifier = UUID.randomUUID().toString();
			secondIdentifier = UUID.randomUUID().toString();
			actualVotingOption = new ActualVotingOption(firstIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + secondIdentifier);
		}

		@Test
		@DisplayName("1 returns expected value")
		void getFirstIdentifierReturnsExpectedValue() {
			assertEquals(firstIdentifier, actualVotingOption.getFirstIdentifier());
		}

		@Test
		@DisplayName("2 returns expected value")
		void getSecondIdentifierReturnsExpectedValue() {
			assertEquals(secondIdentifier, actualVotingOption.getSecondIdentifier());
		}

	}

	@Nested
	@DisplayName("for an answer with")
	class GetAnswerActualVotingOptionTest {

		private String answerIdentifier;
		private String questionIdentifier;

		@BeforeEach
		void setUp() {
			answerIdentifier = UUID.randomUUID().toString();
			questionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("null parameters throws")
		void nullParametersThrows() {
			assertThrows(NullPointerException.class, () -> getAnswerActualVotingOption(null, answerIdentifier));
			assertThrows(NullPointerException.class, () -> getAnswerActualVotingOption(questionIdentifier, null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final ActualVotingOption actualVotingOption = getAnswerActualVotingOption(questionIdentifier, answerIdentifier);

			final ActualVotingOption expected = new ActualVotingOption(questionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + answerIdentifier);

			assertEquals(expected, actualVotingOption);
		}

	}

	@Nested
	@DisplayName("for a list with")
	class GetListActualVotingOptionTest {

		private String electionIdentifier;
		private String listIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
			listIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrows() {
			assertThrows(NullPointerException.class, () -> getListActualVotingOption(null, listIdentifier));
			assertThrows(NullPointerException.class, () -> getListActualVotingOption(electionIdentifier, null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final ActualVotingOption actualVotingOption = getListActualVotingOption(electionIdentifier, listIdentifier);

			final ActualVotingOption expected = new ActualVotingOption(electionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + listIdentifier);

			assertEquals(expected, actualVotingOption);
		}

	}

	@Nested
	@DisplayName("for a candidate with")
	class GetCandidateActualVotingOptionList {

		private static final Random RANDOM = RandomFactory.createRandom();

		private String electionIdentifier;
		private String candidateIdentifier;
		private int candidateAccumulation;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
			candidateIdentifier = UUID.randomUUID().toString();
			candidateAccumulation = RANDOM.genRandomInteger(10);
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrows() {
			assertThrows(NullPointerException.class, () -> getCandidateActualVotingOption(null, candidateIdentifier, candidateAccumulation));
			assertThrows(NullPointerException.class, () -> getCandidateActualVotingOption(electionIdentifier, null, candidateAccumulation));
			assertThrows(IllegalArgumentException.class, () -> getCandidateActualVotingOption(electionIdentifier, candidateIdentifier, -1));
		}

		@Test
		@DisplayName("a negative candidate accumulation throws an IllegalArgumentException")
		void negativeCandidateAccumulationThrows() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> getCandidateActualVotingOption(electionIdentifier, candidateIdentifier, -2));
			final String expectedMessage = "The candidate accumulation must be a non-negative integer.";
			assertEquals(expectedMessage, exception.getMessage());
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final ActualVotingOption actualVotingOption = getCandidateActualVotingOption(electionIdentifier, candidateIdentifier,
					candidateAccumulation);

			final ActualVotingOption expected = new ActualVotingOption(
					electionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + candidateIdentifier + ACTUAL_VOTING_OPTION_DELIMITER
							+ candidateAccumulation);

			assertEquals(expected, actualVotingOption);
		}

	}

	@Nested
	@DisplayName("for a blank candidate position with")
	class GetBlankCandidatePositionActualVotingOptionTest {

		private String electionIdentifier;
		private String blankCandidatePositionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
			blankCandidatePositionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrows() {
			assertThrows(NullPointerException.class, () -> getBlankCandidatePositionActualVotingOption(null, blankCandidatePositionIdentifier));
			assertThrows(NullPointerException.class, () -> getBlankCandidatePositionActualVotingOption(electionIdentifier, null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final ActualVotingOption actualVotingOption = getBlankCandidatePositionActualVotingOption(electionIdentifier,
					blankCandidatePositionIdentifier);

			final ActualVotingOption expected = new ActualVotingOption(
					electionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + blankCandidatePositionIdentifier);

			assertEquals(expected, actualVotingOption);
		}

	}

	@Nested
	@DisplayName("for a write-in position with")
	class GetWriteInPositionActualVotingOptionTest {

		private String electionIdentifier;
		private String writeInPositionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
			writeInPositionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrows() {
			assertThrows(NullPointerException.class, () -> getWriteInPositionActualVotingOption(null, writeInPositionIdentifier));
			assertThrows(NullPointerException.class, () -> getWriteInPositionActualVotingOption(electionIdentifier, null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final ActualVotingOption actualVotingOption = getWriteInPositionActualVotingOption(electionIdentifier, writeInPositionIdentifier);

			final ActualVotingOption expected = new ActualVotingOption(
					electionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + writeInPositionIdentifier);

			assertEquals(expected, actualVotingOption);
		}
	}

	@Nested
	@DisplayName("for an abstention position with")
	class GetAbstentionPositionActualVotingOptionTest {

		private String presentationGroupIdentifier;
		private String abstentionPositionIdentifier;

		@BeforeEach
		void setUp() {
			presentationGroupIdentifier = UUID.randomUUID().toString();
			abstentionPositionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("null parameters throws")
		void nullParametersThrows() {
			assertThrows(NullPointerException.class, () -> getAbstentionPositionActualVotingOption(null, abstentionPositionIdentifier));
			assertThrows(NullPointerException.class, () -> getAbstentionPositionActualVotingOption(presentationGroupIdentifier, null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final ActualVotingOption actualVotingOption = getAbstentionPositionActualVotingOption(presentationGroupIdentifier,
					abstentionPositionIdentifier);

			final ActualVotingOption expected = new ActualVotingOption(
					presentationGroupIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + abstentionPositionIdentifier);

			assertEquals(expected, actualVotingOption);
		}
	}

}
