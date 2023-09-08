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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import com.google.common.base.Throwables;

@DisplayName("A combined correctness information")
class CombinedCorrectnessInformationTest {

	private static final String BALLOT_JSON = "ballot.json";
	private static final String BALLOT_2_JSON = "ballot2.json";
	private static final String BALLOT_3_JSON = "ballot3.json";
	private static final String BALLOT_4_JSON = "ballot4.json";
	private static final String RESOURCES_FOLDER_NAME = "CombinedCorrectnessInformationTest";

	private static Ballot ballot;
	private static Ballot ballot2;
	private static Ballot ballot3;
	private static Ballot ballot4;

	private static CombinedCorrectnessInformation combinedCorrectnessInformation;
	private static CombinedCorrectnessInformation combinedCorrectnessInformation2;
	private static CombinedCorrectnessInformation combinedCorrectnessInformation3;
	private static CombinedCorrectnessInformation combinedCorrectnessInformation4;

	@BeforeAll
	static void setUpAll() throws IOException {
		ballot = getBallotFromResourceName(BALLOT_JSON);
		ballot3 = getBallotFromResourceName(BALLOT_3_JSON);
		ballot2 = getBallotFromResourceName(BALLOT_2_JSON);
		ballot4 = getBallotFromResourceName(BALLOT_4_JSON);

		combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);
		combinedCorrectnessInformation2 = new CombinedCorrectnessInformation(ballot2);
		combinedCorrectnessInformation3 = new CombinedCorrectnessInformation(ballot3);
		combinedCorrectnessInformation4 = new CombinedCorrectnessInformation(ballot4);
	}

	private static Stream<Arguments> getTotalNumberOfSelectionsTestSource() {
		return Stream.of(Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 4),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 8),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 11),
				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 1));
	}

	private static Stream<Arguments> getTotalNumberOfVotingOptionsTestSource() {
		return Stream.of(Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 12),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 55),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 63),
				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 4));
	}

	private static Stream<Arguments> getCorrectnessIdForSelectionIndexTestSource() {
		return Stream.of(Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 0, "0C3F73757364EEC96162742EB4A2EF52"),
				Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 1, "13FF67B942164535EAB1FB8B9244FA2C"),

				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 0, "25D0AE96715E7AD22DF29C9F517438FB"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 1, "F3B3619F59C38E00FFEB64F2E9EA1C46"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 2, "F3B3619F59C38E00FFEB64F2E9EA1C46"),

				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 0, "0C3F73757364EEC96162742EB4A2EF52"),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 1, "13FF67B942164535EAB1FB8B9244FA2C"),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 7, "F3B3619F59C38E00FFEB64F2E9EA1C46"),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 8, "F3B3619F59C38E00FFEB64F2E9EA1C46"),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 9, "F3B3619F59C38E00FFEB64F2E9EA1C46"),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 10, "F3B3619F59C38E00FFEB64F2E9EA1C46"),

				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 0, "61A1A02280E6353CC1DB08A0F984130B")

		);
	}

	private static Stream<Arguments> getCorrectnessIdForSelectionIndexOutOfBoundInputTestSource() {
		return Stream.of(Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 13),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 40),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 11),
				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 6));
	}

	private static Stream<Arguments> getCorrectnessIdForVotingOptionIndexTestSource() {
		return Stream.of(Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 0, "0C3F73757364EEC96162742EB4A2EF52"),
				Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 1, "0C3F73757364EEC96162742EB4A2EF52"),
				Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 10, "DCA6CD90E15DEF7FDCB1C570955EB51F"),

				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 0, "25D0AE96715E7AD22DF29C9F517438FB"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 1, "25D0AE96715E7AD22DF29C9F517438FB"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 2, "25D0AE96715E7AD22DF29C9F517438FB"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 3, "25D0AE96715E7AD22DF29C9F517438FB"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 4, "25D0AE96715E7AD22DF29C9F517438FB"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 5, "F3B3619F59C38E00FFEB64F2E9EA1C46"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 6, "F3B3619F59C38E00FFEB64F2E9EA1C46"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 7, "F3B3619F59C38E00FFEB64F2E9EA1C46"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 8, "F3B3619F59C38E00FFEB64F2E9EA1C46"),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 9, "F3B3619F59C38E00FFEB64F2E9EA1C46"),

				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 0, "0C3F73757364EEC96162742EB4A2EF52"),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 1, "0C3F73757364EEC96162742EB4A2EF52"),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 7, "5DECCCF3225819A5BE83634C0D970A4E"),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 8, "5DECCCF3225819A5BE83634C0D970A4E"),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 9, "DCA6CD90E15DEF7FDCB1C570955EB51F"),

				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 0, "61A1A02280E6353CC1DB08A0F984130B"),
				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 2, "61A1A02280E6353CC1DB08A0F984130B"),
				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 3, "61A1A02280E6353CC1DB08A0F984130B")

		);
	}

	private static Stream<Arguments> getCorrectnessIdForVotingOptionIndexOutOfBoundInputTestSource() {
		return Stream.of(Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 432),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 55),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 124),
				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 25));
	}

	private static Stream<Arguments> combinedCorrectnessInformationFromJsonTestSource() {
		return Stream.of(
				Arguments.of("combinedCorrectnessInformation.json", 0, "0C3F73757364EEC96162742EB4A2EF52", 1, "0C3F73757364EEC96162742EB4A2EF52", 4,
						12, Collections.emptyList(), 0),
				Arguments.of("combinedCorrectnessInformation2.json", 0, "25D0AE96715E7AD22DF29C9F517438FB", 1, "25D0AE96715E7AD22DF29C9F517438FB", 8,
						55, List.of(BigInteger.valueOf(683L)), 1),
				Arguments.of("combinedCorrectnessInformation3.json", 0, "0C3F73757364EEC96162742EB4A2EF52", 1, "0C3F73757364EEC96162742EB4A2EF52", 11,
						63, Collections.emptyList(), 0),
				Arguments.of("combinedCorrectnessInformation4.json", 0, "61A1A02280E6353CC1DB08A0F984130B", 1, "61A1A02280E6353CC1DB08A0F984130B", 1,
						4, List.of(BigInteger.valueOf(683L)), 1)

		);
	}

	private static Stream<Arguments> combinedCorrectnessInformationJsonMatchingTestSource() {
		return Stream.of(Arguments.of("ballot.json", ballot, "combinedCorrectnessInformation.json"),
				Arguments.of("ballot2.json", ballot2, "combinedCorrectnessInformation2.json"),
				Arguments.of("ballot3.json", ballot3, "combinedCorrectnessInformation3.json"),
				Arguments.of("ballot4.json", ballot4, "combinedCorrectnessInformation4.json")

		);
	}

	private static Ballot getBallotFromResourceName(final String resourceName) throws IOException {
		return new ObjectMapper().readValue(
				CombinedCorrectnessInformationTest.class.getClassLoader().getResource(RESOURCES_FOLDER_NAME + File.separator + resourceName),
				Ballot.class);
	}

	private static CombinedCorrectnessInformation getCombinedCorrectnessInformationFromJson(final String jsonFilename) throws IOException {
		return new ObjectMapper().readValue(
				CombinedCorrectnessInformationTest.class.getClassLoader().getResource(RESOURCES_FOLDER_NAME + File.separator + jsonFilename),
				CombinedCorrectnessInformation.class);
	}

	private static Stream<Arguments> getCorrectnessInformationSelectionsTestSource() {
		return Stream.of(Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 4),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 8),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 11),
				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 1));
	}

	private static Stream<Arguments> getCorrectnessInformationVotingOptionsTestSource() {
		return Stream.of(Arguments.of(BALLOT_JSON, combinedCorrectnessInformation, 12),
				Arguments.of(BALLOT_2_JSON, combinedCorrectnessInformation2, 55),
				Arguments.of(BALLOT_3_JSON, combinedCorrectnessInformation3, 63),
				Arguments.of(BALLOT_4_JSON, combinedCorrectnessInformation4, 4));
	}

	@ParameterizedTest(name = "built from {0} expected value {2}.")
	@MethodSource("getTotalNumberOfSelectionsTestSource")
	@DisplayName("built from a valid ballot, calling getTotalNumberOfSelections returns the expected result.")
	void getTotalNumberOfSelectionsTest(final String ignoredBallotName, final CombinedCorrectnessInformation combinedCorrectnessInformation,
			final int expectedTotalNumberOfSelections) {

		assertEquals(expectedTotalNumberOfSelections, combinedCorrectnessInformation.getTotalNumberOfSelections());
	}

	@ParameterizedTest(name = "built from {0} expected value {2}.")
	@MethodSource("getTotalNumberOfVotingOptionsTestSource")
	@DisplayName("built from a valid ballot, calling getTotalNumberOfVotingOptions returns the expected result.")
	void getTotalNumberOfVotingOptionsTest(final String ignoredBallotName, final CombinedCorrectnessInformation combinedCorrectnessInformation,
			final int expectedTotalNumberOfVotingOptions) {

		assertEquals(expectedTotalNumberOfVotingOptions, combinedCorrectnessInformation.getTotalNumberOfVotingOptions());
	}

	@ParameterizedTest(name = "built from {0} and given index {2}, expected value {3}.")
	@MethodSource("getCorrectnessIdForSelectionIndexTestSource")
	@DisplayName("built from a valid ballot, calling getCorrectnessIdForSelectionIndex with a valid index returns the expected result.")
	void getCorrectnessIdForSelectionIndexTest(final String ignoredBallotName, final CombinedCorrectnessInformation combinedCorrectnessInformation,
			final int index, final String expectedCorrectnessId) {

		assertEquals(expectedCorrectnessId, combinedCorrectnessInformation.getCorrectnessIdForSelectionIndex(index));
	}

	@Test
	@DisplayName("built from a valid ballot, calling getCorrectnessIdForSelectionIndex with a negative index throws an IllegalArgumentException.")
	void getCorrectnessIdForSelectionIndexNegativeInputTest() {
		final int index = -1;
		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);

		final IllegalArgumentException negativeIndexException = assertThrows(IllegalArgumentException.class,
				() -> combinedCorrectnessInformation.getCorrectnessIdForSelectionIndex(index));

		assertEquals("The provided index " + index + " is negative.", negativeIndexException.getMessage());
	}

	@ParameterizedTest(name = "built from {0} and given index {2}.")
	@MethodSource("getCorrectnessIdForSelectionIndexOutOfBoundInputTestSource")
	@DisplayName("built from a valid ballot, calling getCorrectnessIdForSelectionIndex with an out of bound index throws an IllegalArgumentException.")
	void getCorrectnessIdForSelectionIndexOutOfBoundInputTest(final String ignoredBallotName,
			final CombinedCorrectnessInformation combinedCorrectnessInformation, final int index) {

		final IllegalArgumentException outOfBoundIndexException = assertThrows(IllegalArgumentException.class,
				() -> combinedCorrectnessInformation.getCorrectnessIdForSelectionIndex(index));

		assertEquals("There are less correctnessIds than the provided index " + index + ".", outOfBoundIndexException.getMessage());
	}

	@ParameterizedTest(name = "built from {0} and given index {2}, expected value {3}.")
	@MethodSource("getCorrectnessIdForVotingOptionIndexTestSource")
	@DisplayName("built from a valid ballot, calling getCorrectnessIdForVotingOptionIndex with a valid index returns the expected result.")
	void getCorrectnessIdForVotingOptionIndexTest(final String ignoredBallotName, final CombinedCorrectnessInformation combinedCorrectnessInformation,
			final int index, final String expectedCorrectnessId) {
		assertEquals(expectedCorrectnessId, combinedCorrectnessInformation.getCorrectnessIdForVotingOptionIndex(index));
	}

	@Test
	@DisplayName("built from a valid ballot, calling getCorrectnessIdForVotingOptionIndex with a negative index throws an IllegalArgumentException.")
	void getCorrectnessIdForVotingOptionIndexNegativeInputTest() {
		final int index = -1;
		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);

		final IllegalArgumentException negativeIndexException = assertThrows(IllegalArgumentException.class,
				() -> combinedCorrectnessInformation.getCorrectnessIdForVotingOptionIndex(index));

		assertEquals("The provided index " + index + " is negative.", negativeIndexException.getMessage());
	}

	@ParameterizedTest(name = "built from {0} and given index {2}.")
	@MethodSource("getCorrectnessIdForVotingOptionIndexOutOfBoundInputTestSource")
	@DisplayName("built from a valid ballot, calling getCorrectnessIdForVotingOptionIndex with an out of bound index throws an IllegalArgumentException.")
	void getCorrectnessIdForVotingOptionIndexOutOfBoundInputTest(final String ignoredBallotName,
			final CombinedCorrectnessInformation combinedCorrectnessInformation, final int index) {

		final IllegalArgumentException outOfBoundIndexException = assertThrows(IllegalArgumentException.class,
				() -> combinedCorrectnessInformation.getCorrectnessIdForVotingOptionIndex(index));

		assertEquals("There are less voting options than the provided index " + index + ".", outOfBoundIndexException.getMessage());
	}

	@Test
	@DisplayName("built from a malformed ballot with an exceeded questions size throws.")
	void exceededQuestionsSizeIllegalArgumentExceptionTest() {
		final ValueInstantiationException exception = assertThrows(
				ValueInstantiationException.class, () -> getBallotFromResourceName("ballotExceededQuestionsSize.json"));

		assertTrue(Throwables.getRootCause(exception).getMessage().startsWith("The given string does not comply with the required format."));
	}

	@Test
	@DisplayName("built from a malformed ballot with an attribute without a related question, throws an IllegalArgumentException.")
	void attributeWithoutRelatedQuestionIllegalArgumentExceptionTest() throws IOException {
		final Ballot ballotNoCorrespondingAttributeQuestion = getBallotFromResourceName("ballotNoCorrespondingAttributeQuestion.json");

		final IllegalArgumentException illegalArgumentException = assertThrows(
				IllegalArgumentException.class, () -> new CombinedCorrectnessInformation(ballotNoCorrespondingAttributeQuestion));

		assertEquals(
				"No corresponding question to attribute found in contest. [contestId: CDDDBD2972361A41E7A1E7D7F575F1A3, attributeId: DCA6CD90E15DEF7FDCB1C570955EB51F].",
				illegalArgumentException.getMessage());
	}

	@Test
	@DisplayName("built from a malformed ballot with no contests, throws an IllegalArgumentException.")
	void noContestsIllegalArgumentExceptionTest() {
		final ValueInstantiationException exception = assertThrows(ValueInstantiationException.class,
				() -> getBallotFromResourceName("ballotNoContests.json"));

		assertEquals(NullPointerException.class, exception.getCause().getClass());
	}

	@Test
	@DisplayName("built from a malformed ballot with empty contests throws.")
	void emptyContestsIllegalArgumentExceptionTest() {
		final ValueInstantiationException exception = assertThrows(
				ValueInstantiationException.class, () -> getBallotFromResourceName("ballotEmptyContests.json"));

		assertEquals("The ballot must contain at least one contest. [ballotId: 54E39D5C5185C4A1D0AD62B09191D27A]",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("built from a malformed ballot with a contest with no questions, throws an IllegalArgumentException.")
	void noQuestionsIllegalArgumentExceptionTest() {
		final ValueInstantiationException exception = assertThrows(
				ValueInstantiationException.class, () -> getBallotFromResourceName("ballotContestNoQuestions.json"));

		assertEquals(NullPointerException.class, exception.getCause().getClass());
	}

	@Test
	@DisplayName("built from a malformed ballot with a contest with empty questions, throws an IllegalArgumentException.")
	void emptyQuestionsIllegalArgumentExceptionTest() {
		final ValueInstantiationException exception = assertThrows(ValueInstantiationException.class,
				() -> getBallotFromResourceName("ballotContestEmptyQuestions.json"));

		assertEquals(IllegalArgumentException.class, exception.getCause().getClass());
	}

	@Test
	@DisplayName("built from a valid ballot and mapped to a JSON string, does not throw an exception.")
	void combinedCorrectnessInformationToJsonTest() {

		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);

		assertDoesNotThrow(() -> new ObjectMapper().writeValueAsString(combinedCorrectnessInformation));
	}

	@ParameterizedTest(name = "built from {0}.")
	@MethodSource("combinedCorrectnessInformationJsonMatchingTestSource")
	@DisplayName("built from a valid ballot and mapped to a JSON string, matches the expected JSON string.")
	void combinedCorrectnessInformationJsonMatchingTest(final String ignoredBallotJsonFileName, final Ballot ballot,
			final String combinedCorrectnessInformationJsonFileName) throws IOException {

		final CombinedCorrectnessInformation combinedCorrectnessInformation = new CombinedCorrectnessInformation(ballot);
		final CombinedCorrectnessInformation combinedCorrectnessInformationRebuiltFromJSON = getCombinedCorrectnessInformationFromJson(
				combinedCorrectnessInformationJsonFileName);

		assertEquals(new ObjectMapper().writeValueAsString(combinedCorrectnessInformationRebuiltFromJSON),
				new ObjectMapper().writeValueAsString(combinedCorrectnessInformation));
	}

	@ParameterizedTest(name = "built from {0}.")
	@MethodSource("combinedCorrectnessInformationFromJsonTestSource")
	@DisplayName("built from a JSON string representation, returns the expected results upon methods calls.")
	void combinedCorrectnessInformationFromJsonTest(final String jsonFileName, final int selectionIndex,
			final String expectedCorrectnessIdForSelectionIndex, final int votingOptionIndex, final String expectedCorrectnessIdForVotingOptionIndex,
			final int expectedTotalNumberOfSelections, final int expectedTotalNumberOfVotingOptions,
			final List<BigInteger> expectedTotalListOfWriteInOptions, final int expectedTotalNumberOfWriteInOptions) throws IOException {

		final CombinedCorrectnessInformation combinedCorrectnessInformationRebuiltFromJSON = getCombinedCorrectnessInformationFromJson(jsonFileName);

		assertAll(() -> assertNotNull(combinedCorrectnessInformationRebuiltFromJSON),
				() -> assertNotNull(combinedCorrectnessInformationRebuiltFromJSON.getCorrectnessInformationList()),
				() -> assertEquals(expectedCorrectnessIdForSelectionIndex,
						combinedCorrectnessInformationRebuiltFromJSON.getCorrectnessIdForSelectionIndex(selectionIndex)),
				() -> assertEquals(expectedCorrectnessIdForVotingOptionIndex,
						combinedCorrectnessInformationRebuiltFromJSON.getCorrectnessIdForVotingOptionIndex(votingOptionIndex)),
				() -> assertEquals(expectedTotalNumberOfSelections, combinedCorrectnessInformationRebuiltFromJSON.getTotalNumberOfSelections()),
				() -> assertEquals(expectedTotalNumberOfVotingOptions,
						combinedCorrectnessInformationRebuiltFromJSON.getTotalNumberOfVotingOptions()),
				() -> assertEquals(expectedTotalListOfWriteInOptions, combinedCorrectnessInformationRebuiltFromJSON.getTotalListOfWriteInOptions()),
				() -> assertEquals(expectedTotalNumberOfWriteInOptions,
						combinedCorrectnessInformationRebuiltFromJSON.getTotalNumberOfWriteInOptions()));
	}

	@Test
	@DisplayName("built from a valid ballot, calling equals method returns the expected result.")
	void equalsTest() {
		assertAll(() -> assertEquals(combinedCorrectnessInformation, new CombinedCorrectnessInformation(ballot)),
				() -> assertEquals(combinedCorrectnessInformation, combinedCorrectnessInformation)
		);
	}

	@ParameterizedTest(name = "built from {0} expected value {2}.")
	@MethodSource("getCorrectnessInformationSelectionsTestSource")
	@DisplayName("built from a valid ballot, calling getCorrectnessInformationSelections returns the expected result.")
	void getCorrectnessInformationSelectionsTest(final String ignoredBallotName, final CombinedCorrectnessInformation combinedCorrectnessInformation,
			final int expectedNumberOfSelections) {

		assertEquals(expectedNumberOfSelections, combinedCorrectnessInformation.getCorrectnessInformationSelections().size());
	}

	@ParameterizedTest(name = "built from {0} expected value {2}.")
	@MethodSource("getCorrectnessInformationVotingOptionsTestSource")
	@DisplayName("built from a valid ballot, calling getCorrectnessInformationVotingOptions returns the expected result.")
	void getCorrectnessInformationVotingOptionsTest(final String ignoredBallotName,
			final CombinedCorrectnessInformation combinedCorrectnessInformation,
			final int expectedNumberOfVotingOptions) {

		assertEquals(expectedNumberOfVotingOptions, combinedCorrectnessInformation.getCorrectnessInformationVotingOptions().size());
	}
}
