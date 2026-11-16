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

import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.ABSTENTION_POSITION;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.EMPTY_CANDIDATE_POSITION;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.PRESENTATION_GROUP_POSITION;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.SEMANTIC_INFORMATION_DELIMITER;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.WRITE_IN_POSITION;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getAbstentionPositionSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getAnswerSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getBlankCandidatePositionSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getCandidateSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getListSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getWriteInPositionSemanticInformation;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Semantic information")
class SemanticInformationTest {

	private static final ImmutableList<String> DESCRIPTION_INFO = ImmutableList.of(
			"(DE)Description",
			"(FR)Description",
			"(IT)Description",
			"(RM)Description"
	);

	@Nested
	@DisplayName("from constructor with")
	class ConstructorTest {
		@Test
		@DisplayName("a null argument throws a NullPointerException")
		void semanticInformationWithNullArgumentThrows() {
			assertThrows(NullPointerException.class, () -> new SemanticInformation(null));
		}

		@Test
		@DisplayName("empty argument throws a FailedValidationException")
		void semanticInformationWithEmptyArgumentThrows() {
			final FailedValidationException exception = assertThrows(FailedValidationException.class, () -> new SemanticInformation(""));
			assertEquals("String to validate must not be blank.", exception.getMessage());
		}

		@Test
		@DisplayName("blank argument throws a FailedValidationException")
		void semanticInformationWithBlankArgumentThrows() {
			final FailedValidationException exception = assertThrows(FailedValidationException.class, () -> new SemanticInformation(" "));
			assertEquals("String to validate must not be blank.", exception.getMessage());
		}

		@Test
		@DisplayName("trailing spaces argument throws a FailedValidationException")
		void semanticInformationWithTrailingSpacesArgumentThrows() {
			final FailedValidationException singleTrailingDelimiterException = assertThrows(FailedValidationException.class,
					() -> new SemanticInformation("BLANK|b|"));
			assertEquals("String to validate must not be blank.", singleTrailingDelimiterException.getMessage());

			final FailedValidationException doubleTrailingDelimiterException = assertThrows(FailedValidationException.class,
					() -> new SemanticInformation("BLANK|b||"));
			assertEquals("String to validate must not be blank.", doubleTrailingDelimiterException.getMessage());
		}

		@Test
		@DisplayName("leading spaces argument throws an IllegalArgumentException")
		void semanticInformationWithLeadingSpacesArgumentThrows() {
			final String leadingSpacesSemanticInformation = "|BLANK|b";
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SemanticInformation(leadingSpacesSemanticInformation));
			assertEquals("The semantic information prefix is not valid. [semanticInformation: %s]".formatted(leadingSpacesSemanticInformation),
					exception.getMessage());
		}

		@Test
		@DisplayName("invalid UTF8 throws a FailedValidationException")
		void semanticInformationWithInvalidUCSThrows() {
			final FailedValidationException exception = assertThrows(FailedValidationException.class,
					() -> new SemanticInformation("invalidUTF8\uDFFF"));
			assertEquals("The string does not correspond to a valid sequence of UTF-8 encoding.", exception.getMessage());
		}

		@Test
		@DisplayName("no concatenation of strings throws an IllegalArgumentException")
		void semanticInformationWithoutConcatenationThrows() {
			final String noConcatenationSemanticInformation = "description (de, fr, it, rm)";
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SemanticInformation(noConcatenationSemanticInformation));
			assertEquals(
					String.format("The semantic information should be at least 2 strings concatenated using %s.", SEMANTIC_INFORMATION_DELIMITER),
					exception.getMessage());
		}

		@Test
		@DisplayName("invalid prefix throws an IllegalArgumentException")
		void semanticInformationWithInvalidPrefixThrows() {
			final String invalidPrefixSemanticInformation = "NON_BLANKFirst|Jack|JJ|1956-02-02";
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SemanticInformation(invalidPrefixSemanticInformation));
			final String expected = String.format("The semantic information prefix is not valid. [semanticInformation: %s]",
					invalidPrefixSemanticInformation);
			assertEquals(expected, exception.getMessage());
		}

		@Test
		@DisplayName("invalid format throws an IllegalArgumentException")
		void semanticInformationWithInvalidFormatThrows() {
			final String invalidFormatSemanticInformation = String.format("%s%s%s%d", VotingOptionType.NON_BLANK.name(),
					SEMANTIC_INFORMATION_DELIMITER, WRITE_IN_POSITION, 1);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SemanticInformation(invalidFormatSemanticInformation));
			final String expected = String.format(
					"The semantic information does not conform to any of the expected formats. [semanticInformation: %s]",
					invalidFormatSemanticInformation);
			assertEquals(expected, exception.getMessage());
		}

		@ParameterizedTest
		@MethodSource("provideInvalidPositionSemanticInformation")
		@DisplayName("invalid format for blank candidate or write-in position throws an IllegalArgumentException")
		void semanticInformationPositionWithInvalidFormatThrows(final String positionType, final VotingOptionType prefix, final String constant,
				final String invalidFormatSemanticInformation) {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new SemanticInformation(invalidFormatSemanticInformation));
			final String expected = String.format(
					"The semantic information of a %s position should be in the format %s%s%s[position number].",
					positionType, prefix, SEMANTIC_INFORMATION_DELIMITER, constant);
			assertEquals(expected, exception.getMessage());
		}

		@Test
		@DisplayName("non-blank UTF8 string and valid prefix does not throw")
		void semanticInformationHappyPath() {
			assertDoesNotThrow(() -> new SemanticInformation(
					String.format("%s|DE: description|FR: description|IT: description|RM: description", VotingOptionType.NON_BLANK.name())));
			assertDoesNotThrow(() -> new SemanticInformation(
					String.format("%s|DE: description|FR: description|IT: description|RM: description", VotingOptionType.BLANK.name())));
			assertDoesNotThrow(() -> new SemanticInformation(
					String.format("%s|%s0", VotingOptionType.WRITE_IN.name(), WRITE_IN_POSITION)));
			assertDoesNotThrow(() -> new SemanticInformation(
					String.format("%s|%s1|%s1", VotingOptionType.ABSTENTION.name(), PRESENTATION_GROUP_POSITION, ABSTENTION_POSITION)));
		}

		private static Stream<Arguments> provideInvalidPositionSemanticInformation() {
			return Stream.of(
					Arguments.of("blank candidate", VotingOptionType.BLANK, EMPTY_CANDIDATE_POSITION,
							String.format("%s%s blank position %d", VotingOptionType.BLANK.name(), SEMANTIC_INFORMATION_DELIMITER, 1)),
					Arguments.of("blank candidate", VotingOptionType.BLANK, EMPTY_CANDIDATE_POSITION,
							String.format("%s%s%s%d blank", VotingOptionType.BLANK.name(), SEMANTIC_INFORMATION_DELIMITER, EMPTY_CANDIDATE_POSITION,
									1)),
					Arguments.of("blank candidate", VotingOptionType.BLANK, EMPTY_CANDIDATE_POSITION,
							String.format("%s%s%s-%d", VotingOptionType.BLANK.name(), SEMANTIC_INFORMATION_DELIMITER, EMPTY_CANDIDATE_POSITION, 1)),
					Arguments.of("blank candidate", VotingOptionType.BLANK, EMPTY_CANDIDATE_POSITION,
							String.format("%s%s%s%d", VotingOptionType.BLANK.name(), SEMANTIC_INFORMATION_DELIMITER, WRITE_IN_POSITION, 1)),
					Arguments.of("write-in", VotingOptionType.WRITE_IN, WRITE_IN_POSITION,
							String.format("%s%s write-in position %d", VotingOptionType.WRITE_IN.name(), SEMANTIC_INFORMATION_DELIMITER, 1)),
					Arguments.of("write-in", VotingOptionType.WRITE_IN, WRITE_IN_POSITION,
							String.format("%s%s%s%d write-in", VotingOptionType.WRITE_IN.name(), SEMANTIC_INFORMATION_DELIMITER, WRITE_IN_POSITION,
									1)),
					Arguments.of("write-in", VotingOptionType.WRITE_IN, WRITE_IN_POSITION,
							String.format("%s%s%s-%d", VotingOptionType.WRITE_IN.name(), SEMANTIC_INFORMATION_DELIMITER, WRITE_IN_POSITION, 1)),
					Arguments.of("write-in", VotingOptionType.WRITE_IN, WRITE_IN_POSITION,
							String.format("%s%s%s%d", VotingOptionType.WRITE_IN.name(), SEMANTIC_INFORMATION_DELIMITER, EMPTY_CANDIDATE_POSITION, 1))
			);
		}
	}

	@Nested
	@DisplayName("starts with")
	class StartsWithTest {

		private static SemanticInformation nonBlankList;
		private static SemanticInformation blankList;
		private static SemanticInformation nonBlankCandidate;
		private static SemanticInformation blankCandidatePosition;
		private static SemanticInformation writeInPosition;
		private static SemanticInformation nonBlankAnswer;
		private static SemanticInformation blankAnswer;
		private static SemanticInformation abstentionPosition;

		@BeforeAll
		static void setUpAll() {
			nonBlankList = getListSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase);
			blankList = getListSemanticInformation(true, DESCRIPTION_INFO, String::toUpperCase);
			nonBlankCandidate = getCandidateSemanticInformation("Jane", "Doe", "1967.06.09");
			blankCandidatePosition = getBlankCandidatePositionSemanticInformation(1);
			writeInPosition = getWriteInPositionSemanticInformation(2);
			nonBlankAnswer = getAnswerSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO, String::toLowerCase);
			blankAnswer = getAnswerSemanticInformation(true, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO, String::toLowerCase);
			abstentionPosition = getAbstentionPositionSemanticInformation(1, 1);
		}

		@ParameterizedTest
		@MethodSource("provideTrueInput")
		@DisplayName("with correct prefix returns true")
		void startsWithCorrectPrefixReturnsTrue(final VotingOptionType prefix, final SemanticInformation semanticInformation) {
			assertTrue(semanticInformation.startsWith(prefix));
		}

		@ParameterizedTest
		@MethodSource("provideFalseInput")
		@DisplayName("with wrong prefix returns false")
		void startsWithWringPrefixReturnsFalse(final VotingOptionType prefix, final SemanticInformation semanticInformation) {
			assertFalse(semanticInformation.startsWith(prefix));
		}

		private static Stream<Arguments> provideTrueInput() {
			return Stream.of(
					Arguments.of(VotingOptionType.NON_BLANK, nonBlankAnswer),
					Arguments.of(VotingOptionType.NON_BLANK, nonBlankList),
					Arguments.of(VotingOptionType.NON_BLANK, nonBlankCandidate),
					Arguments.of(VotingOptionType.BLANK, blankAnswer),
					Arguments.of(VotingOptionType.BLANK, blankList),
					Arguments.of(VotingOptionType.BLANK, blankCandidatePosition),
					Arguments.of(VotingOptionType.WRITE_IN, writeInPosition),
					Arguments.of(VotingOptionType.ABSTENTION, abstentionPosition)
			);
		}

		private static Stream<Arguments> provideFalseInput() {
			return Stream.of(
					Arguments.of(VotingOptionType.NON_BLANK, blankAnswer),
					Arguments.of(VotingOptionType.NON_BLANK, blankList),
					Arguments.of(VotingOptionType.NON_BLANK, blankCandidatePosition),
					Arguments.of(VotingOptionType.NON_BLANK, writeInPosition),
					Arguments.of(VotingOptionType.NON_BLANK, abstentionPosition),
					Arguments.of(VotingOptionType.BLANK, nonBlankAnswer),
					Arguments.of(VotingOptionType.BLANK, nonBlankList),
					Arguments.of(VotingOptionType.BLANK, nonBlankCandidate),
					Arguments.of(VotingOptionType.BLANK, writeInPosition),
					Arguments.of(VotingOptionType.BLANK, abstentionPosition),
					Arguments.of(VotingOptionType.WRITE_IN, nonBlankAnswer),
					Arguments.of(VotingOptionType.WRITE_IN, blankAnswer),
					Arguments.of(VotingOptionType.WRITE_IN, nonBlankList),
					Arguments.of(VotingOptionType.WRITE_IN, blankList),
					Arguments.of(VotingOptionType.WRITE_IN, nonBlankCandidate),
					Arguments.of(VotingOptionType.WRITE_IN, blankCandidatePosition),
					Arguments.of(VotingOptionType.WRITE_IN, abstentionPosition),
					Arguments.of(VotingOptionType.ABSTENTION, nonBlankAnswer),
					Arguments.of(VotingOptionType.ABSTENTION, blankAnswer),
					Arguments.of(VotingOptionType.ABSTENTION, nonBlankList),
					Arguments.of(VotingOptionType.ABSTENTION, blankList),
					Arguments.of(VotingOptionType.ABSTENTION, nonBlankCandidate),
					Arguments.of(VotingOptionType.ABSTENTION, blankCandidatePosition),
					Arguments.of(VotingOptionType.ABSTENTION, writeInPosition)
			);
		}
	}

	@Nested
	@DisplayName("for answer with")
	class GetAnswerInformationTest {

		@Test
		@DisplayName("null inputs throws a NullPointerException")
		void getAnswerInformationWithNullInput() {
			assertThrows(NullPointerException.class,
					() -> getAnswerSemanticInformation(false, (ImmutableList<String>) null, String::toUpperCase, DESCRIPTION_INFO,
							String::toLowerCase));
			assertThrows(NullPointerException.class,
					() -> getAnswerSemanticInformation(false, DESCRIPTION_INFO, null, DESCRIPTION_INFO, String::toLowerCase));
			assertThrows(NullPointerException.class,
					() -> getAnswerSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase, (ImmutableList<String>) null,
							String::toLowerCase));
			assertThrows(NullPointerException.class,
					() -> getAnswerSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO, null));
		}

		@Test
		@DisplayName("valid input for non-blank answer does not throw")
		void getNonBlankAnswerInformationWithValidInput() {
			final SemanticInformation result = getAnswerSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO,
					String::toLowerCase);

			assertEquals(
					"NON_BLANK|(DE)DESCRIPTION|(FR)DESCRIPTION|(IT)DESCRIPTION|(RM)DESCRIPTION|(de)description|(fr)description|(it)description|(rm)description",
					result.value());
		}

		@Test
		@DisplayName("valid input for blank answer does not throw")
		void getBlankAnswerInformationWithValidInput() {
			final SemanticInformation result = getAnswerSemanticInformation(true, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO,
					String::toLowerCase);

			assertEquals(
					"BLANK|(DE)DESCRIPTION|(FR)DESCRIPTION|(IT)DESCRIPTION|(RM)DESCRIPTION|(de)description|(fr)description|(it)description|(rm)description",
					result.value());
		}
	}

	@Nested
	@DisplayName("for a list with")
	class GetListInformationTest {

		@Test
		@DisplayName("null inputs throws a NullPointerException")
		void getListInformationWithNullInputs() {
			assertThrows(NullPointerException.class, () -> getListSemanticInformation(false, (ImmutableList<String>) null, String::toUpperCase));
			assertThrows(NullPointerException.class, () -> getListSemanticInformation(false, DESCRIPTION_INFO, null));
		}

		@Test
		@DisplayName("valid input for non-empty list does not throw")
		void getNonBlankListInformationWithValidInput() {
			final SemanticInformation result = getListSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase);

			assertEquals("NON_BLANK|(DE)DESCRIPTION|(FR)DESCRIPTION|(IT)DESCRIPTION|(RM)DESCRIPTION", result.value());
		}

		@Test
		@DisplayName("valid input for empty list does not throw")
		void getBlankListInformationWithValidInput() {
			final SemanticInformation result = getListSemanticInformation(true, DESCRIPTION_INFO, String::toUpperCase);

			assertEquals("BLANK|(DE)DESCRIPTION|(FR)DESCRIPTION|(IT)DESCRIPTION|(RM)DESCRIPTION", result.value());
		}
	}

	@Nested
	@DisplayName("for a candidate with")
	class GetCandidateInformationTest {

		private String familyName;
		private String callName;
		private String dateYearOfBirth;

		@BeforeEach
		void setUp() {
			familyName = "Doe";
			callName = "Jane";
			dateYearOfBirth = "1965-02-02";
		}

		@Test
		@DisplayName("null inputs throws a NullPointerException")
		void getCandidateInformationWithNullInputs() {
			assertThrows(NullPointerException.class, () -> getCandidateSemanticInformation(null, callName, dateYearOfBirth));
			assertThrows(NullPointerException.class, () -> getCandidateSemanticInformation(familyName, null, dateYearOfBirth));
			assertThrows(NullPointerException.class, () -> getCandidateSemanticInformation(familyName, callName, null));
		}

		@Test
		@DisplayName("valid input does not throw")
		void getCandidateInformationWithValidInput() {
			final SemanticInformation result = getCandidateSemanticInformation(familyName, callName, dateYearOfBirth);

			assertEquals("NON_BLANK|Doe|Jane|1965-02-02", result.value());
		}
	}

	@Nested
	@DisplayName("for a blank candidate position with")
	class GetBlankCandidatePositionInformationTest {

		@Test
		@DisplayName("negative candidate position throws an IllegalArgumentException")
		void getBlankCandidatePositionInformationWithNegativePosition() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> getBlankCandidatePositionSemanticInformation(-1));

			assertEquals("The blank candidate position number must be non-negative.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("valid input does not throw")
		void getBlankCandidatePositionInformationWithValidInput() {
			final SemanticInformation result = getBlankCandidatePositionSemanticInformation(1);

			assertEquals("BLANK|EMPTY_CANDIDATE_POSITION-1", result.value());
		}
	}

	@Nested
	@DisplayName("for a write-in position with")
	class GetWriteInPositionInformationTest {

		@Test
		@DisplayName("negative write-in position throws an IllegalArgumentException")
		void getWriteInPositionInformationWithNegativePosition() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> getWriteInPositionSemanticInformation(-1));

			assertEquals("The write-in position number must be non-negative.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("valid input does not throw")
		void getWriteInPositionInformationWithValidInput() {
			final SemanticInformation result = getWriteInPositionSemanticInformation(1);

			assertEquals("WRITE_IN|WRITE_IN_POSITION-1", result.value());
		}
	}

	@Nested
	@DisplayName("for an abstention position with")
	class GetAbstentionPositionInformationTest {

		private int presentationGroupPosition;
		private int abstentionPosition;

		@BeforeEach
		void setUp() {
			presentationGroupPosition = 1;
			abstentionPosition = 1;
		}

		@Test
		@DisplayName("negative presentation group position throws an IllegalArgumentException")
		void getAbstentionPositionInformationWithNegativePresentationGroupPosition() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> getAbstentionPositionSemanticInformation(-1, abstentionPosition));

			assertEquals("The presentation group position number must be non-negative.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("negative abstention position throws an IllegalArgumentException")
		void getAbstentionPositionInformationWithNegativeAbstentionPosition() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> getAbstentionPositionSemanticInformation(presentationGroupPosition, -1));

			assertEquals("The abstention position number must be non-negative.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("valid input does not throw")
		void getAbstentionPositionInformationWithValidInput() {
			final SemanticInformation result = getAbstentionPositionSemanticInformation(presentationGroupPosition, abstentionPosition);

			assertEquals("ABSTENTION|PRESENTATION_GROUP_POSITION-1|ABSTENTION_POSITION-1", result.value());
		}
	}

	@Nested
	@DisplayName("getting the presentation group position number with")
	class GetPresentationGroupPositionNumberTest {

		@Test
		@DisplayName("an abstention semantic information returns the presentation group position number")
		void abstentionSemanticInformationReturnsPresentationGroupPositionNumber() {
			final SemanticInformation abstentionPosition = getAbstentionPositionSemanticInformation(3, 1);

			assertEquals(3, abstentionPosition.getPresentationGroupPositionNumber());
		}

		@ParameterizedTest
		@MethodSource("provideNonAbstentionSemanticInformation")
		@DisplayName("a non-abstention semantic information returns -1")
		void nonAbstentionSemanticInformationReturnsMinusOne(final SemanticInformation semanticInformation) {
			assertEquals(-1, semanticInformation.getPresentationGroupPositionNumber());
		}

		private static Stream<Arguments> provideNonAbstentionSemanticInformation() {
			return Stream.of(
					Arguments.of(getAnswerSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO, String::toLowerCase)),
					Arguments.of(getAnswerSemanticInformation(true, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO, String::toLowerCase)),
					Arguments.of(getListSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase)),
					Arguments.of(getListSemanticInformation(true, DESCRIPTION_INFO, String::toUpperCase)),
					Arguments.of(getCandidateSemanticInformation("Jane", "Doe", "1967.06.09")),
					Arguments.of(getBlankCandidatePositionSemanticInformation(1)),
					Arguments.of(getWriteInPositionSemanticInformation(2))
			);
		}
	}

}
