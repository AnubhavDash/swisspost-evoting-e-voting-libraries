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

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContextPayloadUtils.genVerificationCardSetContext;
import static ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContextPayloadUtils.genVerificationCardSetContextWithIds;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class ElectionEventContextTest {
	private static final Random RANDOM = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private String electionEventId;
	private String electionEventAlias;
	private String electionEventDescription;
	private List<VerificationCardSetContext> verificationCardSetContexts;
	private LocalDateTime startTime;
	private LocalDateTime finishTime;
	private int maximumNumberOfVotingOptions;
	private int maximumNumberOfSelections;
	private int maximumNumberOfWriteInsPlusOne;

	@BeforeEach
	void setup() {
		electionEventId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
		electionEventAlias = electionEventId + "_alias";
		electionEventDescription = electionEventId + "_description";
		startTime = LocalDateTime.now();
		finishTime = startTime.plusYears(2);
		verificationCardSetContexts = List.of(genVerificationCardSetContext());
		maximumNumberOfVotingOptions = 30;
		maximumNumberOfSelections = 3;
		maximumNumberOfWriteInsPlusOne = 1;
	}

	@Test
	@DisplayName("with null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(null, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, null, electionEventDescription, verificationCardSetContexts, startTime, finishTime,
						maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, null, verificationCardSetContexts, startTime, finishTime,
						maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, null, startTime, finishTime,
						maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, null,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						null, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
	}

	@Test
	@DisplayName("with invalid election event id throws a FailedValidationException")
	void constructWithInvalidElectionEventIdThrows() {
		final String nonUuid = "non UUID!";
		assertThrows(FailedValidationException.class,
				() -> new ElectionEventContext(nonUuid, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
	}

	@Test
	@DisplayName("with blank election event alias or description throws a IllegalArgumentException")
	void constructWithBlankAliasOrDescriptionThrows() {
		final String blank = " \t";
		assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, blank, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
		assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, blank, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
	}

	@Test
	@DisplayName("with non UTF-8 election event alias or description throws a FailedValidationException")
	void constructWithNonUtf8AliasOrDescriptionThrows() {
		final String nonUtf8 = "UTF-8 until here: \uDFFF";
		assertThrows(FailedValidationException.class,
				() -> new ElectionEventContext(electionEventId, nonUtf8, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
		assertThrows(FailedValidationException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, nonUtf8, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
	}

	@Test
	@DisplayName("with negative maximum number of voting options throws a IllegalArgumentException")
	void constructWithNegativeMaximumNumberOfVotingOptionsThrows() {
		final int negativeMaximumNumberOfVotingOptions = -2;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, negativeMaximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));

		final String expected = String.format(
				"The maximum number of voting options must be greater than zero and smaller or equal to the maximum supported number of voting options. [n_max: %s, n_sup: %s]",
				negativeMaximumNumberOfVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with too big maximum number of voting options throws a IllegalArgumentException")
	void constructWithTooBigMaximumNumberOfVotingOptionsThrows() {
		final int tooBigMaximumNumberOfVotingOptions = MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS + 1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, tooBigMaximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));

		final String expected = String.format(
				"The maximum number of voting options must be greater than zero and smaller or equal to the maximum supported number of voting options. [n_max: %s, n_sup: %s]",
				tooBigMaximumNumberOfVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with negative maximum number of selections throws a IllegalArgumentException")
	void constructWithNegativeMaximumNumberOfSelectionsThrows() {
		final int negativeMaximumNumberOfSelections = -2;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, negativeMaximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));

		final String expected = String.format(
				"The maximum number of selections must be greater than zero and smaller or equal to the maximum supported number of selections. [psi_max: %s, psi_sup: %s]",
				negativeMaximumNumberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with too big maximum number of selections throws a IllegalArgumentException")
	void constructWithTooBigMaximumNumberOfSelectionsThrows() {
		final int tooBigMaximumNumberOfSelections = MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, tooBigMaximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));

		final String expected = String.format(
				"The maximum number of selections must be greater than zero and smaller or equal to the maximum supported number of selections. [psi_max: %s, psi_sup: %s]",
				tooBigMaximumNumberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with negative maximum number of write-ins + 1 throws a IllegalArgumentException")
	void constructWithNegativeMaximumNumberOfWriteInsPlusOneThrows() {
		final int negativeMaximumNumberOfWriteInsPlusOne = -2;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, negativeMaximumNumberOfWriteInsPlusOne));

		final String expected = String.format(
				"The maximum number of write-ins + 1 must be strictly greater than zero and smaller or equal to the maximum supported number of write-ins + 1. [delta_max: %s, delta_sup: %s]",
				negativeMaximumNumberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with null maximum number of write-ins + 1 throws a IllegalArgumentException")
	void constructWithNullMaximumNumberOfWriteInsPlusOneThrows() {
		final int nullMaximumNumberOfWriteInsPlusOne = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, nullMaximumNumberOfWriteInsPlusOne));

		final String expected = String.format(
				"The maximum number of write-ins + 1 must be strictly greater than zero and smaller or equal to the maximum supported number of write-ins + 1. [delta_max: %s, delta_sup: %s]",
				nullMaximumNumberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with too big maximum number of write-ins + 1 throws a IllegalArgumentException")
	void constructWithTooBigMaximumNumberOfWriteInsPlusOneThrows() {
		final int tooBigMaximumNumberOfWriteInsPlusOne = MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, tooBigMaximumNumberOfWriteInsPlusOne));

		final String expected = String.format(
				"The maximum number of write-ins + 1 must be strictly greater than zero and smaller or equal to the maximum supported number of write-ins + 1. [delta_max: %s, delta_sup: %s]",
				tooBigMaximumNumberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Nested
	@DisplayName("with verification card set contexts")
	class VerificationCardSetContextsValidationTest {
		@Test
		@DisplayName("being empty throws an IllegalArgumentException")
		void constructWithEmptyVerificationCardSetContextsThrows() {
			final List<VerificationCardSetContext> emptyContexts = List.of();
			final IllegalArgumentException emptyIllegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, emptyContexts, startTime,
							finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
			assertEquals("VerificationCardSetContexts cannot be empty.", emptyIllegalArgumentException.getMessage());
		}

		@Test
		@DisplayName("containing duplicate ballot box ids throws an IllegalArgumentException")
		void constructWithDuplicateBallotBoxIdsThrows() {
			final ArrayList<VerificationCardSetContext> duplicateBallotBoxIds = new ArrayList<>();
			final VerificationCardSetContext verificationCardSetContextOne = verificationCardSetContexts.get(0);
			final String verificationCardSetId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
			final String ballotBoxId = verificationCardSetContextOne.getBallotBoxId();
			final VerificationCardSetContext verificationCardSetContextTwo = genVerificationCardSetContextWithIds(verificationCardSetId, ballotBoxId);
			duplicateBallotBoxIds.add(verificationCardSetContextOne);
			duplicateBallotBoxIds.add(verificationCardSetContextTwo);
			final IllegalArgumentException duplicateVerificationCardSetIdsIllegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, duplicateBallotBoxIds,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
			assertEquals("VerificationCardSetContexts cannot contain duplicate BallotBoxIds.",
					duplicateVerificationCardSetIdsIllegalArgumentException.getMessage());
		}

		@Test
		@DisplayName("containing duplicate verification card set ids throws an IllegalArgumentException")
		void constructWithDuplicateVerificationCardSetIdsThrows() {
			final ArrayList<VerificationCardSetContext> duplicateVerificationCardSetIds = new ArrayList<>();
			final VerificationCardSetContext verificationCardSetContextOne = verificationCardSetContexts.get(0);
			final String verificationCardSetId = verificationCardSetContextOne.getVerificationCardSetId();
			final String ballotBoxId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
			final VerificationCardSetContext verificationCardSetContextTwo = genVerificationCardSetContextWithIds(verificationCardSetId, ballotBoxId);
			duplicateVerificationCardSetIds.add(verificationCardSetContextOne);
			duplicateVerificationCardSetIds.add(verificationCardSetContextTwo);
			final IllegalArgumentException duplicateVerificationCardSetIdsIllegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, duplicateVerificationCardSetIds,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
			assertEquals("VerificationCardSetContexts cannot contain duplicate VerificationCardSetIds.",
					duplicateVerificationCardSetIdsIllegalArgumentException.getMessage());
		}

		@Test
		@DisplayName("containing duplicate verification card set aliases throws an IllegalArgumentException")
		void constructWithDuplicateVerificationCardSetAliasesThrows() {
			final ArrayList<VerificationCardSetContext> duplicateVerificationCardSetAliases = new ArrayList<>();
			final VerificationCardSetContext verificationCardSetContextOne = verificationCardSetContexts.get(0);
			final String verificationCardSetAlias = verificationCardSetContextOne.getVerificationCardSetAlias();
			final VerificationCardSetContext verificationCardSetContextTwo = ElectionEventContextPayloadUtils.genVerificationCardSetContextWithAlias(
					verificationCardSetAlias);
			duplicateVerificationCardSetAliases.add(verificationCardSetContextOne);
			duplicateVerificationCardSetAliases.add(verificationCardSetContextTwo);
			final IllegalArgumentException duplicateVerificationCardSetIdsIllegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, duplicateVerificationCardSetAliases,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
			assertEquals("VerificationCardSetContexts cannot contain duplicate VerificationCardSetAliases.",
					duplicateVerificationCardSetIdsIllegalArgumentException.getMessage());
		}

		@Test
		@DisplayName("with ballot box start time not between election event start and finish time throws an IllegalArgumentException")
		void constructWithTooEarlyBallotBoxStartTimeThrows() {
			final String verificationCardSetId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
			final String verificationCardSetAlias = verificationCardSetId + "_alias";
			final String verificationCardSetDescription = verificationCardSetId + "_description";
			final String ballotBoxId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
			final LocalDateTime ballotBoxStartTime = startTime.minusSeconds(1);
			final LocalDateTime ballotBoxFinishTime = finishTime.minusSeconds(1);
			final boolean testBallotBox = Math.random() < 0.5;
			final int numberVotingCards = 10;
			final int gracePeriod = 900;

			final GqGroup gqGroup = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(2));
			final PrimesMappingTable primesMappingTable = PrimesMappingTableUtils.genPrimesMappingTable(gqGroup, 2);

			final VerificationCardSetContext verificationCardSetContext = new VerificationCardSetContext.Builder()
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardSetAlias(verificationCardSetAlias)
					.setVerificationCardSetDescription(verificationCardSetDescription)
					.setBallotBoxId(ballotBoxId)
					.setBallotBoxStartTime(ballotBoxStartTime)
					.setBallotBoxFinishTime(ballotBoxFinishTime)
					.setTestBallotBox(testBallotBox)
					.setNumberOfVotingCards(numberVotingCards)
					.setGracePeriod(gracePeriod)
					.setPrimesMappingTable(primesMappingTable)
					.build();

			final List<VerificationCardSetContext> tooEarlyBallotBoxStartTime = List.of(verificationCardSetContext);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, tooEarlyBallotBoxStartTime,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
			assertEquals("The ballot box start times must be between the election event start and finish times.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("with ballot box finish time not between election event start and finish time throws an IllegalArgumentException")
		void constructWithTooLateBallotBoxFinishTimeThrows() {
			final String verificationCardSetId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
			final String verificationCardSetAlias = verificationCardSetId + "_alias";
			final String verificationCardSetDescription = verificationCardSetId + "_description";
			final String ballotBoxId = RANDOM.genRandomString(ID_LENGTH, base16Alphabet);
			final LocalDateTime ballotBoxStartTime = startTime.plusSeconds(1);
			final LocalDateTime ballotBoxFinishTime = finishTime.plusSeconds(1);
			final boolean testBallotBox = Math.random() < 0.5;
			final int numberVotingCards = 10;
			final int gracePeriod = 900;
			final GqGroup gqGroup = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(2));
			final PrimesMappingTable primesMappingTable = PrimesMappingTableUtils.genPrimesMappingTable(gqGroup, 2);

			final VerificationCardSetContext verificationCardSetContext = new VerificationCardSetContext.Builder()
					.setVerificationCardSetId(verificationCardSetId)
					.setVerificationCardSetAlias(verificationCardSetAlias)
					.setVerificationCardSetDescription(verificationCardSetDescription)
					.setBallotBoxId(ballotBoxId)
					.setBallotBoxStartTime(ballotBoxStartTime)
					.setBallotBoxFinishTime(ballotBoxFinishTime)
					.setTestBallotBox(testBallotBox)
					.setNumberOfVotingCards(numberVotingCards)
					.setGracePeriod(gracePeriod)
					.setPrimesMappingTable(primesMappingTable)
					.build();

			final List<VerificationCardSetContext> tooLateBallotBoxFinishTime = List.of(verificationCardSetContext);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, tooLateBallotBoxFinishTime,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
			assertEquals("The ballot box finish times must be between the election event start and finish times.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("with primes mapping tables having different encryption groups throws an IllegalArgumentException")
		void constructWithDifferentEncryptionGroupsThrows() {
			final GqGroup gqGroup1 = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(2));
			final PrimesMappingTable primesMappingTable = PrimesMappingTableUtils.genPrimesMappingTable(gqGroup1, 2);
			final VerificationCardSetContext verificationCardSetContext1 = genVerificationCardSetContext(primesMappingTable);

			final GqGroup gqGroup2 = new GqGroup(BigInteger.valueOf(59), BigInteger.valueOf(29), BigInteger.valueOf(3));
			final PrimesMappingTable primesMappingTable2 = PrimesMappingTableUtils.genPrimesMappingTable(gqGroup2, 2);
			final VerificationCardSetContext verificationCardSetContext2 = genVerificationCardSetContext(primesMappingTable2);

			final List<VerificationCardSetContext> differentEncryptionGroups = List.of(verificationCardSetContext1, verificationCardSetContext2);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, differentEncryptionGroups,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
			assertEquals("The primes mapping tables of all verification card set contexts must have the same encryption group.",
					Throwables.getRootCause(exception).getMessage());
		}
	}
}
