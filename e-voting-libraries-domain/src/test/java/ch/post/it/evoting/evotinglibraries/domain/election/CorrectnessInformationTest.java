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

import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.CORRECTNESS_INFORMATION_CANDIDATE_PREFIX;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.CORRECTNESS_INFORMATION_DELIMITER;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.CORRECTNESS_INFORMATION_LIST_PREFIX;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getAnswerCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getBlankCandidatePositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getCandidateCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getListCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getWriteInPositionCorrectnessInformation;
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

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Creating correctness information")
class CorrectnessInformationTest {

	@Nested
	@DisplayName("from constructor with")
	class ConstructorTest {
		@Test
		@DisplayName("a null argument throws a NullPointerException")
		void correctnessInformationWithNullArgumentThrows() {
			assertThrows(NullPointerException.class, () -> new CorrectnessInformation(null));
		}

		@ParameterizedTest
		@MethodSource("provideInvalidNumberOfIdentifications")
		@DisplayName("invalid number of identifications throws an IllegalArgumentException")
		void correctnessInformationWithInvalidNumberOfIdentificationsThrows(final String invalidCorrectnessInformation) {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new CorrectnessInformation(invalidCorrectnessInformation));
			final String expectedMessage = String.format(
					"The correctness information should be either one identification or one prefix and one identification concatenated using %s.",
					CORRECTNESS_INFORMATION_DELIMITER);
			assertEquals(expectedMessage, exception.getMessage());
		}

		@ParameterizedTest
		@MethodSource("provideInvalidPrefix")
		@DisplayName("invalid prefix throws an IllegalArgumentException")
		void correctnessInformationWithInvalidPrefixThrows(final String prefix, final String invalidCorrectnessInformation) {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new CorrectnessInformation(invalidCorrectnessInformation));
			final String expectedMessage = String.format(
					"The correctness information must have either %s or %s as prefix. [prefix: %s]", CORRECTNESS_INFORMATION_LIST_PREFIX,
					CORRECTNESS_INFORMATION_CANDIDATE_PREFIX, prefix);
			assertEquals(expectedMessage, exception.getMessage());
		}

		@Test
		@DisplayName("a non xs:token identification throws a FailedValidationException")
		void correctnessInformationWithNonXsTokenThrows() {
			final String nonTokenCorrectnessInformation = CORRECTNESS_INFORMATION_LIST_PREFIX + "|%";
			assertThrows(FailedValidationException.class, () -> new CorrectnessInformation(nonTokenCorrectnessInformation));
		}

		@ParameterizedTest
		@MethodSource("provideBlankIdentification")
		@DisplayName("a blank identification throws a FailedValidationException")
		void correctnessInformationWithBlankIdentificationThrows(final String blankIdentification) {
			assertThrows(FailedValidationException.class, () -> new CorrectnessInformation(blankIdentification));
		}

		@Test
		@DisplayName("allowed number of identifications as xs:tokens does not throw")
		void correctnessInformationHappyPath() {
			assertDoesNotThrow(() -> new CorrectnessInformation("3aa38c9e-6e93-3159-91e1-c3da90681572"));
			assertDoesNotThrow(() -> new CorrectnessInformation(CORRECTNESS_INFORMATION_LIST_PREFIX + "|3aa38c9e-6e93-3159-91e1-c3da90681572"));
			assertDoesNotThrow(() -> new CorrectnessInformation(CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + "|3aa38c9e-6e93-3159-91e1-c3da90681572"));
		}

		private static Stream<Arguments> provideBlankIdentification() {
			return Stream.of(
					Arguments.of(CORRECTNESS_INFORMATION_LIST_PREFIX + CORRECTNESS_INFORMATION_DELIMITER),
					Arguments.of(CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + CORRECTNESS_INFORMATION_DELIMITER),
					Arguments.of("")
			);
		}

		private static Stream<Arguments> provideInvalidNumberOfIdentifications() {
			return Stream.of(
					Arguments.of("||"),
					Arguments.of(CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + "||"),
					Arguments.of(
							CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + "|3aa38c9e-6e93-3159-91e1-c3da90681572|3aa38c9e-6e93-3159-91e1-c3da90681572")
			);
		}

		private static Stream<Arguments> provideInvalidPrefix() {
			return Stream.of(
					Arguments.of("", "|3aa38c9e-6e93-3159-91e1-c3da90681572"),
					Arguments.of("M", "M|3aa38c9e-6e93-3159-91e1-c3da90681572"),
					Arguments.of("l", "l|3aa38c9e-6e93-3159-91e1-c3da90681572"),
					Arguments.of("LC", "LC|3aa38c9e-6e93-3159-91e1-c3da90681572")
			);
		}
	}

	@Nested
	@DisplayName("for an answer with")
	class AnswerCorrectnessInformation {

		private String questionIdentifier;

		@BeforeEach
		void setUp() {
			questionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getAnswerCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final CorrectnessInformation correctnessInformation = getAnswerCorrectnessInformation(questionIdentifier);

			assertEquals(questionIdentifier, correctnessInformation.value());
		}

	}

	@Nested
	@DisplayName("for a list with")
	class ListCorrectnessInformation {

		private String electionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getListCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final CorrectnessInformation correctnessInformation = getListCorrectnessInformation(electionIdentifier);

			final String expected = CORRECTNESS_INFORMATION_LIST_PREFIX + CORRECTNESS_INFORMATION_DELIMITER + electionIdentifier;

			assertEquals(expected, correctnessInformation.value());
		}

	}

	@Nested
	@DisplayName("for a candidate with")
	class CandidateCorrectnessInformation {

		private String electionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getCandidateCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final CorrectnessInformation correctnessInformation = getCandidateCorrectnessInformation(electionIdentifier);

			final String expected = CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + CORRECTNESS_INFORMATION_DELIMITER + electionIdentifier;

			assertEquals(expected, correctnessInformation.value());
		}

	}

	@Nested
	@DisplayName("for an empty position with")
	class BlankCandidatePositionCorrectnessInformation {

		private String electionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getBlankCandidatePositionCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final CorrectnessInformation correctnessInformation = getBlankCandidatePositionCorrectnessInformation(electionIdentifier);

			final String expected = CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + CORRECTNESS_INFORMATION_DELIMITER + electionIdentifier;

			assertEquals(expected, correctnessInformation.value());
		}

	}

	@Nested
	@DisplayName("for a write-in position with")
	class WriteInPositionCorrectnessInformation {

		private String electionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getWriteInPositionCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final CorrectnessInformation correctnessInformation = getWriteInPositionCorrectnessInformation(electionIdentifier);

			final String expected = CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + CORRECTNESS_INFORMATION_DELIMITER + electionIdentifier;

			assertEquals(expected, correctnessInformation.value());
		}

	}

}
