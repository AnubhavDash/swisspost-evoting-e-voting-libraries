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

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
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

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;

@DisplayName("A ballot")
class BallotTest {

	private static final String RESOURCES_FOLDER_NAME = "BallotTest";
	private static final String BALLOT_JSON = "ballot.json";
	private static final String BALLOT2_JSON = "ballot2.json";
	private static final String BALLOT3_JSON = "ballot3.json";
	private static final String BALLOT4_JSON = "ballot4.json";

	private static List<ElectionOption> electionOptions;
	private static List<ElectionOption> electionOptions2;

	@BeforeAll
	static void setUpAll() throws IOException {

		electionOptions = getBallotFromResourceName(BALLOT_JSON).getOrderedElectionOptions();
		electionOptions2 = getBallotFromResourceName(BALLOT2_JSON).getOrderedElectionOptions();
	}

	@Test
	@DisplayName("built from a ballot json file containing more fields than expected, does not throw any exception.")
	void canBeCreatedFromAJsonContainingMoreFieldsThanExpectedTest() {
		final Ballot ballot = assertDoesNotThrow(() -> getBallotFromResourceName(BALLOT3_JSON));
		assertNotNull(ballot);
	}

	@ParameterizedTest(name = "built from {0} and given index {2}, expected representation value {3}.")
	@MethodSource("getElectionOptionsTestSource")
	@DisplayName("built from a valid ballot json file, calling getOrderedElectionOptions returns the expected representation value.")
	void getElectionOptionsReturnsExpectedTest(final String ignoredBallotName, final List<ElectionOption> electionOptions, final int index,
			final String expectedRepresentation) {
		assertEquals(expectedRepresentation, electionOptions.get(index).getRepresentation());
	}

	@Test
	@DisplayName("built from a malformed ballot json file, calling getOrderedElectionOptions throws a ValueInstantiationException.")
	void getOrderedElectionOptionsThrowsIllegalArgumentExceptionTest() {
		final ValueInstantiationException exception = assertThrows(ValueInstantiationException.class,
				() -> getBallotFromResourceName(BALLOT4_JSON));

		assertEquals("The template must be either options or listsAndCandidates. [template: template, contestId: DB09901E9069AC2EA9D209083107B014]",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("built from a valid ballot json file, calling getEncodedVotingOptions returns the expected encoded voting options.")
	void getEncodedVotingOptionsReturnsExpectedTest() throws IOException {

		final Ballot ballot = getBallotFromResourceName(BALLOT_JSON);
		final List<Integer> expected = Arrays.asList(7, 13, 19, 31, 37, 41, 59, 61, 71, 73, 79, 89);

		assertEquals(expected, ballot.getEncodedVotingOptions());
	}

	@Test
	@DisplayName("built from a valid ballot json file, calling getActualVotingOptions returns the expected actual voting options.")
	void getActualVotingOptionsReturnsExpectedTest() throws IOException {

		final Ballot ballot = getBallotFromResourceName(BALLOT_JSON);
		final List<String> expected = List.of(
				"ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572",
				"ch_test|16ac94e3-0c72-3570-9df9-050ebb18a9cc",
				"ch_test|fbed7bf6-a7ed-3812-bb0c-22e449aa4f96",
				"ch_test|d7a1b387-a90c-31ca-bfc2-ad038a1d9816",
				"ch_test|e9da718b-469e-35d4-8d7d-d6329621e755",
				"ch_test|ecdbcc43-396a-348f-a671-919abfff4e12",
				"ch_test|d0f886b7-03a8-3d8a-9e7d-4c9bfa02ddc6",
				"ch_test|562a2034-f9a8-3783-abf5-624ec5ac08be",
				"ch_test|004e5a94-c242-3ba4-837b-131b5698eaa7",
				"ch_test|65113930-4472-3aac-9cfd-162f501c78f5",
				"ch_test|b4277282-00aa-3ccb-bdf2-4703ba2724e4",
				"ch_test|e6467637-1921-3c4f-b669-88ba2f73a193");

		assertEquals(expected, ballot.getActualVotingOptions());
	}

	@Test
	@DisplayName("calling getAttributeAlias throws Exception upon missing element and upon multiple matching elements.")
	void getActualVotingOptionThrows() {
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();

		final String attribute1 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);
		final String attribute2 = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);

		final List<ElectionAttributes> attributes = List.of(
				new ElectionAttributes(attribute1, "ignored", Collections.emptyList(), true),
				new ElectionAttributes(attribute1, "ignored", Collections.emptyList(), true));

		// Multiple matching elements.
		assertThrows(IllegalArgumentException.class, () -> Ballot.getAttributeAlias(attribute1, attributes));

		// No matching element.
		assertThrows(NoSuchElementException.class, () -> Ballot.getAttributeAlias(attribute2, attributes));
	}

	private static Ballot getBallotFromResourceName(final String resourceName) throws IOException {
		return new ObjectMapper().readValue(
				CombinedCorrectnessInformationTest.class.getClassLoader().getResource(RESOURCES_FOLDER_NAME + File.separator + resourceName),
				Ballot.class);
	}

	private static Stream<Arguments> getElectionOptionsTestSource() {
		return Stream.of(Arguments.of(BALLOT_JSON, electionOptions, 0, "7"), Arguments.of(BALLOT_JSON, electionOptions, 1, "13"),
				Arguments.of(BALLOT_JSON, electionOptions, 2, "19"), Arguments.of(BALLOT_JSON, electionOptions, 3, "31"),
				Arguments.of(BALLOT_JSON, electionOptions, 4, "37"), Arguments.of(BALLOT_JSON, electionOptions, 5, "41"),

				Arguments.of(BALLOT2_JSON, electionOptions2, 0, "647"), Arguments.of(BALLOT2_JSON, electionOptions2, 1, "653"),
				Arguments.of(BALLOT2_JSON, electionOptions2, 24, "419"), Arguments.of(BALLOT2_JSON, electionOptions2, 25, "421")

		);
	}
}
