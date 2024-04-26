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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;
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
import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.BallotGenerator;

@DisplayName("A ballot")
class BallotTest {

	private static final String RESOURCES_FOLDER_NAME = "BallotTest";
	private static final String BALLOT_JSON = "ballot.json";
	private static final String BALLOT2_JSON = "ballot2.json";
	private static final String BALLOT3_JSON = "ballot3.json";
	private static final String BALLOT4_JSON = "ballot4.json";

	private static List<ElectionOption> electionOptions;
	private static List<ElectionOption> electionOptions2;

	private final Random random = RandomFactory.createRandom();
	private final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private final BallotGenerator ballotGenerator = new BallotGenerator();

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
	@DisplayName("getActualVotingOptions and getSemanticInformation return the same order of voting options.")
	void getActualVotingCorrectMappingSemanticInformationTest() {
		final Ballot ballot = ballotGenerator.generate();
		final List<String> expected = ballot.getSemanticInformation();

		final List<String> actual = new ArrayList<>();
		ballot.getActualVotingOptions()
				.forEach(actualVotingOption -> ballot.contests()
						.forEach(contest -> contest.attributes().stream()
								.filter(attribute -> attribute.getAlias().equals(actualVotingOption))
								.findFirst()
								.ifPresent(actualVotingOptionAttribute -> actual.add(contest.options().stream()
										.filter(option -> option.getAttribute().equals(actualVotingOptionAttribute.getId()))
										.map(ElectionOption::getSemantics)
										.collect(MoreCollectors.onlyElement())))
						)
				);

		assertEquals(expected, actual);
	}

	@Test
	@DisplayName("built from a valid ballot json file, calling getActualVotingOptions returns the expected actual voting options.")
	void getActualVotingOptionsReturnsExpectedTest() throws IOException {

		final Ballot ballot = getBallotFromResourceName(BALLOT_JSON);
		final List<String> expected = List.of(
				"806f52e6-9d49-4906-b2a8-7c89dfdf53e2|3aa38c9e-6e93-3159-91e1-c3da90681572",
				"806f52e6-9d49-4906-b2a8-7c89dfdf53e2|16ac94e3-0c72-3570-9df9-050ebb18a9cc",
				"806f52e6-9d49-4906-b2a8-7c89dfdf53e2|fbed7bf6-a7ed-3812-bb0c-22e449aa4f96",
				"16f99be5-0ce6-4a81-ae8b-1817ceecaebc|d7a1b387-a90c-31ca-bfc2-ad038a1d9816",
				"16f99be5-0ce6-4a81-ae8b-1817ceecaebc|e9da718b-469e-35d4-8d7d-d6329621e755",
				"16f99be5-0ce6-4a81-ae8b-1817ceecaebc|ecdbcc43-396a-348f-a671-919abfff4e12",
				"b173aebb-7b2c-476a-97fa-c81d640e498a|d0f886b7-03a8-3d8a-9e7d-4c9bfa02ddc6",
				"b173aebb-7b2c-476a-97fa-c81d640e498a|562a2034-f9a8-3783-abf5-624ec5ac08be",
				"b173aebb-7b2c-476a-97fa-c81d640e498a|004e5a94-c242-3ba4-837b-131b5698eaa7",
				"1129f74b-1e49-4636-9731-84dba618bec6|65113930-4472-3aac-9cfd-162f501c78f5",
				"1129f74b-1e49-4636-9731-84dba618bec6|b4277282-00aa-3ccb-bdf2-4703ba2724e4",
				"1129f74b-1e49-4636-9731-84dba618bec6|e6467637-1921-3c4f-b669-88ba2f73a193");

		assertEquals(expected, ballot.getActualVotingOptions());
	}

	@Test
	@DisplayName("built from a valid ballot json file, calling getSemanticInformation returns the expected semantic information.")
	void getSemanticInformationReturnsExpectedTest() throws IOException {

		final Ballot ballot = getBallotFromResourceName(BALLOT_JSON);
		final List<String> expected = List.of(
				"NON_BLANK|Wollen Sie den ersten Vorschlag annehmen?|YES",
				"NON_BLANK|Wollen Sie den ersten Vorschlag annehmen?|NO",
				"BLANK|Wollen Sie den ersten Vorschlag annehmen?|EMPTY",
				"NON_BLANK|Wollen Sie den Vorschlag annehmen?|YES",
				"NON_BLANK|Wollen Sie den Vorschlag annehmen?|NO",
				"BLANK|Wollen Sie den Vorschlag annehmen?|EMPTY",
				"NON_BLANK|Wollen Sie den Gegenvorschlag annehmen?|YES",
				"NON_BLANK|Wollen Sie den Gegenvorschlag annehmen?|NO",
				"BLANK|Wollen Sie den Gegenvorschlag annehmen?|EMPTY",
				"NON_BLANK|Bei Gleichstand: Wollen Sie den Vorschlag oder den Gegenvorschlag annehmen?|Initiative",
				"NON_BLANK|Bei Gleichstand: Wollen Sie den Vorschlag oder den Gegenvorschlag annehmen?|Gegenentwurf",
				"BLANK|Bei Gleichstand: Wollen Sie den Vorschlag oder den Gegenvorschlag annehmen?|Leer");

		assertEquals(expected, ballot.getSemanticInformation());
	}

	@Test
	@DisplayName("built from a valid ballot json file, calling getCorrectnessInformation returns the expected correctness information.")
	void getCorrectnessInformationReturnsExpectedTest() throws IOException {

		final Ballot ballot = getBallotFromResourceName(BALLOT_JSON);
		final List<String> expected = List.of(
				"806f52e6-9d49-4906-b2a8-7c89dfdf53e2",
				"806f52e6-9d49-4906-b2a8-7c89dfdf53e2",
				"806f52e6-9d49-4906-b2a8-7c89dfdf53e2",
				"16f99be5-0ce6-4a81-ae8b-1817ceecaebc",
				"16f99be5-0ce6-4a81-ae8b-1817ceecaebc",
				"16f99be5-0ce6-4a81-ae8b-1817ceecaebc",
				"b173aebb-7b2c-476a-97fa-c81d640e498a",
				"b173aebb-7b2c-476a-97fa-c81d640e498a",
				"b173aebb-7b2c-476a-97fa-c81d640e498a",
				"1129f74b-1e49-4636-9731-84dba618bec6",
				"1129f74b-1e49-4636-9731-84dba618bec6",
				"1129f74b-1e49-4636-9731-84dba618bec6");

		assertEquals(expected, ballot.getCorrectnessInformation());
	}

	@Test
	@DisplayName("built from a listAndCandidates ballot, calling getActualVotingOptions returns the expected actual voting options.")
	void getActualVotingOptionsListAndCandidatesReturnsExpectedTest() {

		final Ballot ballot = ballotGenerator.generate();
		final List<String> expected = List.of(
				"majorz_test|9bfe1f69-6d35-4966-b281-a5dc39655e3a|0",
				"majorz_test|b5c605ec-9398-41d9-b934-006c548381c3|0",
				"majorz_test|1cde3adc-d3b8-3077-95b4-21ac2958a8fe",
				"majorz_test|f71ffce9-78c9-3621-895b-aebcc0849ad1",
				// lists
				"nrw_test|244ab111-a5d4-4090-bed3-79f850a27fa1",
				"nrw_test|50504845-5222-4e70-8d34-f812fce04009",
				"nrw_test|9ef97382-006e-4e3d-b079-1b7e53da339b",
				"nrw_test|97e7687a-9ce7-4724-91bb-17396344b50c",
				"nrw_test|99",
				// candidates
				"nrw_test|8cc68a36-df81-4381-aaff-83544ffe6e6c|0",
				"nrw_test|d396ab8f-3c5f-4a88-81bc-494dba014287|0",
				"nrw_test|d113bd2d-10aa-4519-89e9-ad7b49eafa76|0",
				"nrw_test|1da9fbd3-07a5-4d9e-b3c1-2342a07684f2|0",
				"nrw_test|f74aacda-e4f1-493e-95b8-0984f0f18d89|0",
				"nrw_test|ed9f8446-fb14-4927-b5ec-b4db51cb77b1|0",
				"nrw_test|6eb5e01e-755a-4794-9781-b76a32e7175c|0",
				"nrw_test|1d48f2f5-08a3-4d1f-be5e-80cfb6ed76e4|0",
				"nrw_test|93d09b22-5b53-46cd-97c3-ae9cb122eab0|0",
				"nrw_test|8ed07d87-b81d-4dc8-aaeb-0d5d29a1c2dd|0",
				"nrw_test|8c12fee2-619f-47e1-82dd-cd4314c95807|0",
				"nrw_test|f5074d62-71f3-4a0e-9fb5-82cb03d4751e|0",
				"nrw_test|e5b16bd6-815b-4e02-8e9e-04064a19b6d0|0",
				"nrw_test|3a89019a-87ba-45b6-ac92-501ace75d05f|0",
				"nrw_test|cdd0f070-a3a2-4a89-b525-fa19825d1305|0",
				"nrw_test|1eb4e5e4-d2fc-4cdf-bbc4-2f84439b9870|0",
				"nrw_test|9b175406-327d-42a2-9979-fcefb95e7620|0",
				"nrw_test|04998ee9-33ce-4aae-beec-5fa4159e1ec0|0",
				"nrw_test|25d225ee-2a75-49ac-b8f5-18a1be37f574|0",
				"nrw_test|ff671047-7e0f-4198-974f-0041a55f1c70|0",
				"nrw_test|4ea3eb45-4872-3418-81d9-1e928937fc1b",
				"nrw_test|d2838d83-b21e-3758-b3db-428094b8c39f",
				"nrw_test|c2275508-2e7e-33e7-8fb8-4aaa48979288",
				"nrw_test|0e08a1c6-62d3-3e54-8642-6792536ba039",
				"nrw_test|899e6604-8374-370d-961c-e1537d2f7d53",
				"nrw_test|1a6ea144-5fe6-376a-a659-aa8d72bb2ad8"
		);

		assertEquals(expected, ballot.getActualVotingOptions());
	}

	@Test
	@DisplayName("built from a listAndCandidates ballot, calling getSemanticInformation returns the expected semantic information.")
	void getSemanticInformationListAndCandidatesReturnsExpectedTest() {

		final Ballot ballot = ballotGenerator.generate();
		final List<String> expected = List.of(
				"NON_BLANK|Rot|Doris|Doris|1961-11-29",
				"NON_BLANK|Gelb|Henry|Henry|1954-11-29",
				"BLANK|EMPTY_CANDIDATE_POSITION-1",
				"WRITE_IN|WRITE_IN_POSITION-1",
				// lists
				"NON_BLANK|Partei 01|Partei 01|Partei 01|Partei 01",
				"NON_BLANK|Partei 02|Partei 02|Partei 02|Partei 02",
				"NON_BLANK|Partei 03|Partei 03|Partei 03|Partei 03",
				"NON_BLANK|Partei 10|Partei 10|Partei 10|Partei 10",
				"BLANK|Wahlzettel ohne Parteibezeichnung|Wahlzettel ohne Parteibezeichnung|Wahlzettel ohne Parteibezeichnung|Wahlzettel ohne Parteibezeichnung",
				// candidates
				"NON_BLANK|Eins|Kandidat|Anton|1982-01-01",
				"NON_BLANK|Zwei|Kandidat|Beat|1952-01-01",
				"NON_BLANK|Drei|Kandidat|Christine|1965-01-01",
				"NON_BLANK|Vier|Kandidat|Dagmar|1968-01-01",
				"NON_BLANK|Fünf|Kandidat|Eberhard|1992-01-01",
				"NON_BLANK|Sechs|Kandidat|Franziska|1970-01-29",
				"NON_BLANK|Dreizehn|Kandidat|Maximilian|1964-01-01",
				"NON_BLANK|Vierzehn|Kandidat|Nina|1967-01-01",
				"NON_BLANK|Fünfzehn|Kandidat|Orhan|1963-01-01",
				"NON_BLANK|Sechszehn|Kandidat|Patrick|1977-01-01",
				"NON_BLANK|Siebzehn|Kandidat|Qadira|1970-01-01",
				"NON_BLANK|Achtzehn|Kandidat|Rolf|1968-01-01",
				"NON_BLANK|Neunzehn|Kandidat|Elena|1975-01-01",
				"NON_BLANK|Zwanzig|Kandidat|Friedrich|1964-01-01",
				"NON_BLANK|Einundzwanzig|Kandidat|Gerda|1960-01-01",
				"NON_BLANK|Zweiundzwanzig|Kandidat|Horst|1986-01-01",
				"NON_BLANK|Dreiundzwanzig|Kandidat|Ines|1957-01-01",
				"NON_BLANK|Vierundzwanzig|Kandidat|Jack|1984-01-01",
				"NON_BLANK|Fünfundzwanzig|Kandidat|Klara|1981-01-01",
				"NON_BLANK|Acht|Kandidat|Hilde|1984-01-01",
				"BLANK|EMPTY_CANDIDATE_POSITION-1",
				"BLANK|EMPTY_CANDIDATE_POSITION-2",
				"BLANK|EMPTY_CANDIDATE_POSITION-3",
				"BLANK|EMPTY_CANDIDATE_POSITION-4",
				"BLANK|EMPTY_CANDIDATE_POSITION-5",
				"BLANK|EMPTY_CANDIDATE_POSITION-6"
		);

		assertEquals(expected, ballot.getSemanticInformation());
	}

	@Test
	@DisplayName("built from a listAndCandidates ballot, calling getCorrectnessInformation returns the expected correctness information.")
	void getCorrectnessInformationListAndCandidatesReturnsExpectedTest() {

		final Ballot ballot = ballotGenerator.generate();
		final List<String> expected = new ArrayList<>();
		expected.addAll(IntStream.range(0, 4).mapToObj(i -> "C|majorz_test").toList());
		expected.addAll(IntStream.range(0, 5).mapToObj(i -> "L|nrw_test").toList());
		expected.addAll(IntStream.range(0, 26).mapToObj(i -> "C|nrw_test").toList());

		assertEquals(expected, ballot.getCorrectnessInformation());
	}

	@Test
	@DisplayName("calling getAttributeAlias throws Exception upon missing element and upon multiple matching elements.")
	void getActualVotingOptionThrows() {
		final String attribute1 = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String attribute2 = random.genRandomString(ID_LENGTH, base16Alphabet);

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
				BallotTest.class.getClassLoader().getResource(RESOURCES_FOLDER_NAME + File.separator + resourceName),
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
