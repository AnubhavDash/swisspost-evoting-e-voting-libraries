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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Constructing a VerificationCardSetContext with")
class VerificationCardSetContextTest {

	private static final int UUID_LENGTH = 32;
	private static final Random random = RandomFactory.createRandom();
	private static final List<String> ciSelections = Collections.singletonList("correctnessInformation");
	private static final GqGroup gqGroup = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(2));
	private static String verificationCardSetAlias;
	private static String verificationCardSetDescription;
	private static String ballotBoxId;
	private static LocalDateTime ballotBoxStartTime;
	private static LocalDateTime ballotBoxFinishTime;
	private static boolean testBallotBox;
	private static int numberOfVotingCards;
	private static int gracePeriod;
	private static GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions;
	private static PrimesMappingTable primesMappingTable;
	private static String verificationCardSetId;

	@BeforeAll
	static void setupAll() {
		verificationCardSetId = random.genRandomBase16String(UUID_LENGTH);
		verificationCardSetAlias = random.genRandomBase16String(UUID_LENGTH);
		verificationCardSetDescription = random.genRandomBase16String(UUID_LENGTH);
		ballotBoxId = random.genRandomBase16String(UUID_LENGTH);
		ballotBoxStartTime = LocalDateTime.now();
		ballotBoxFinishTime = ballotBoxStartTime.plusYears(5);
		testBallotBox = Math.random() < 0.5;
		numberOfVotingCards = 10;
		gracePeriod = 900;
		final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup,
				2);
		primesMappingTable = PrimesMappingTable.from(
				List.of(new PrimesMappingTableEntry("b9c57a40-a555-35e1-972c-a1a6b7e03382", smallPrimeGroupMembers.get(0), "NON_BLANK|Partei01|Partei01|Partei01|Partei01",
								"correctnessInformation"),
						new PrimesMappingTableEntry("b9c57a40-a555-35e1-972c-a1a6b7e03381", smallPrimeGroupMembers.get(1), "NON_BLANK|Partei02|Partei02|Partei02|Partei02",
								"correctnessInformation2")
				));

		listOfWriteInOptions = Stream.of(3, 7)
				.map(value -> PrimeGqElement.PrimeGqElementFactory.fromValue(value, gqGroup))
				.collect(GroupVector.toGroupVector());
	}

	@Test
	@DisplayName("happy path")
	void happyPath() {
		final VerificationCardSetContext verificationCardSetContext = assertDoesNotThrow(
				() -> new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(ciSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)
						.build());

		assertAll(
				() -> assertEquals(primesMappingTable.size(), verificationCardSetContext.getNumberOfVotingOptions()),
				() -> assertEquals(ciSelections.size(), verificationCardSetContext.getNumberOfSelections()),
				() -> assertEquals(listOfWriteInOptions.size(), verificationCardSetContext.getNumberOfWriteIns()),
				() -> assertEquals(8, verificationCardSetContext.toHashableForm().size())
		);
	}

	@ParameterizedTest
	@MethodSource("getNullArguments")
	@DisplayName("null arguments throws a NullPointerException")
	void nullArgumentsThrows(final String verificationCardSetId, final String verificationCardSetAlias, final String verificationCardSetDescription,
			final String ballotBoxId, final LocalDateTime ballotBoxStartTime, final LocalDateTime ballotBoxFinishTime,
			final PrimesMappingTable primesMappingTable, final List<String> ciSelections,
			final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions) {
		assertThrows(NullPointerException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(ciSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)::build
		);
	}

	private static Stream<Arguments> getNullArguments() {
		return Stream.of(
				Arguments.of(null, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime, ballotBoxFinishTime,
						primesMappingTable, ciSelections, listOfWriteInOptions),
				Arguments.of(verificationCardSetId, null, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime, ballotBoxFinishTime,
						primesMappingTable, ciSelections, listOfWriteInOptions),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, null, ballotBoxId, ballotBoxStartTime, ballotBoxFinishTime,
						primesMappingTable, ciSelections, listOfWriteInOptions),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, null, ballotBoxStartTime,
						ballotBoxFinishTime, primesMappingTable, ciSelections, listOfWriteInOptions),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, null, ballotBoxFinishTime,
						primesMappingTable, ciSelections, listOfWriteInOptions),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime, null,
						primesMappingTable, ciSelections, listOfWriteInOptions),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime,
						ballotBoxFinishTime, null, ciSelections, listOfWriteInOptions),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime,
						ballotBoxFinishTime, primesMappingTable, ciSelections, null)
		);
	}

	@ParameterizedTest
	@MethodSource("getInvalidIdentifiersArguments")
	@DisplayName("invalid identifiers throws a FailedValidationException")
	void invalidIdentifiersThrows(final String verificationCardSetId, final String ballotBoxId) {
		assertThrows(FailedValidationException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(ciSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)::build);
	}

	private static Stream<Arguments> getInvalidIdentifiersArguments() {
		return Stream.of(
				Arguments.of(verificationCardSetId.substring(1) + ".", ballotBoxId),
				Arguments.of(verificationCardSetId, ballotBoxId.substring(1) + "_")
		);
	}

	@ParameterizedTest
	@MethodSource("getBlankArguments")
	@DisplayName("blank value throws an IllegalArgumentException")
	void blankValueThrows(final String verificationCardSetAlias, final String verificationCardSetDescription) {
		assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(ciSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)::build);
	}

	private static Stream<Arguments> getBlankArguments() {
		return Stream.of(
				Arguments.of(" \t", verificationCardSetDescription),
				Arguments.of("\t", verificationCardSetDescription),
				Arguments.of(" ", verificationCardSetDescription),
				Arguments.of(verificationCardSetAlias, " \t"),
				Arguments.of(verificationCardSetAlias, "\t"),
				Arguments.of(verificationCardSetAlias, " ")
		);
	}

	@ParameterizedTest
	@MethodSource("getNonUTF8Arguments")
	@DisplayName("Non UTF-8 value throws a FailedValidationException")
	void nonUtf8ValueThrows(final String verificationCardSetAlias, final String verificationCardSetDescription) {
		assertThrows(FailedValidationException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(ciSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)::build);
	}

	private static Stream<Arguments> getNonUTF8Arguments() {
		return Stream.of(
				Arguments.of("\uDFFF", verificationCardSetDescription),
				Arguments.of(verificationCardSetAlias, "\uDFFF")
		);
	}

	@Test
	@DisplayName("ballot box start time after ballot box finish time throws an IllegalArgumentException")
	void startTimeAfterFinishTimeThrows() {
		final LocalDateTime tooLateBallotBoxStartTime = ballotBoxFinishTime.plusNanos(1);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(tooLateBallotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(ciSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)::build);
		assertEquals("The ballot box start time must not be after the ballot box finish time.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("zero voting cards throws an IllegalArgumentException")
	void zeroVotingCardsThrows() {
		final int zeroNumberOfVotingCards = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(zeroNumberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(ciSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)::build);
		assertEquals("The number of voting cards must be strictly positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("negative grace period throws an IllegalArgumentException")
	void negativeGracePeriodThrows() {
		final int negativeGracePeriod = -1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(negativeGracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(ciSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)::build);
		assertEquals("The grace period must be positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("empty ciSelections throws an IllegalArgumentException")
	void emptyCiSelectionsThrows() {
		final List<String> emptyCiSelections = List.of();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(emptyCiSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)::build);
		assertEquals("The ci selections must not be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("too large ciSelections throws an IllegalArgumentException")
	void tooLargeCiSelectionsThrows() {
		final List<String> tooLargeCiSelections = List.of("ciSelections", "ciSelections");
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(tooLargeCiSelections)
						.setListOfWriteInOptions(listOfWriteInOptions)::build);
		assertTrue(Throwables.getRootCause(exception).getMessage()
				.startsWith("The size of ci selections must be strictly smaller than the size of the primes mapping table."));
	}

	@Test
	@DisplayName("ciSelections value not part of the primeMappingTable throws an IllegalArgumentException")
	void ciSelectionsValueNotPartOfPrimesMappingTableThrows() {
		final List<String> notInPrimesMappingTable = List.of("ciSelection");
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfVotingCards(numberOfVotingCards)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setCiSelections(notInPrimesMappingTable)
						.setListOfWriteInOptions(listOfWriteInOptions)::build);
		assertEquals("Each ci selection must be part of the primes mapping table.", Throwables.getRootCause(exception).getMessage());
	}
}
