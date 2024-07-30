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

import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class ElectionEventContextTest {
	private static final Random random = RandomFactory.createRandom();
	private static final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();
	private static final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private String electionEventId;
	private String electionEventAlias;
	private String electionEventDescription;
	private List<VerificationCardSetContext> verificationCardSetContexts;
	private LocalDateTime startTime;
	private LocalDateTime finishTime;
	private int maximumNumberOfVotingOptions;
	private int maximumNumberOfSelections;
	private int maximumNumberOfWriteInsPlusOne;
	private List<VoteTexts> votesTexts;
	private List<ElectionTexts> electionsTexts;
	private VerificationCardSetContext.Builder verificationCardSetContextBuilder;

	@BeforeEach
	void setup() {
		electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final ElectionEventContext electionEventContext = electionEventContextPayloadGenerator.generate().getElectionEventContext();
		electionEventId = electionEventContext.electionEventId();
		electionEventAlias = electionEventContext.electionEventAlias();
		electionEventDescription = electionEventContext.electionEventDescription();
		startTime = electionEventContext.startTime();
		finishTime = electionEventContext.finishTime();
		verificationCardSetContexts = electionEventContext.verificationCardSetContexts();
		maximumNumberOfVotingOptions = electionEventContext.maximumNumberOfVotingOptions();
		maximumNumberOfSelections = electionEventContext.maximumNumberOfSelections();
		maximumNumberOfWriteInsPlusOne = electionEventContext.maximumNumberOfWriteInsPlusOne();
		votesTexts = electionEventContext.votesTexts();
		electionsTexts = electionEventContext.electionsTexts();

		final VerificationCardSetContext verificationCardSetContextOne = verificationCardSetContexts.getFirst();
		verificationCardSetContextBuilder = new VerificationCardSetContext.Builder()
				.setVerificationCardSetId(random.genRandomString(ID_LENGTH, base16Alphabet))
				.setVerificationCardSetAlias(random.genRandomString(ID_LENGTH, base16Alphabet) + "_alias")
				.setVerificationCardSetDescription(random.genRandomString(ID_LENGTH, base16Alphabet) + "_description")
				.setBallotBoxId(random.genRandomString(ID_LENGTH, base16Alphabet))
				.setBallotBoxStartTime(verificationCardSetContextOne.getBallotBoxStartTime())
				.setBallotBoxFinishTime(verificationCardSetContextOne.getBallotBoxFinishTime())
				.setTestBallotBox(verificationCardSetContextOne.isTestBallotBox())
				.setNumberOfVotingCards(verificationCardSetContextOne.getNumberOfVotingCards())
				.setGracePeriod(verificationCardSetContextOne.getGracePeriod())
				.setPrimesMappingTable(verificationCardSetContextOne.getPrimesMappingTable())
				.setDomainsOfInfluence(verificationCardSetContextOne.getDomainsOfInfluence());
	}

	@Test
	@DisplayName("with null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(null, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, null, electionEventDescription, verificationCardSetContexts, startTime, finishTime,
						maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts, electionsTexts));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, null, verificationCardSetContexts, startTime, finishTime,
						maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts, electionsTexts));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, null, startTime, finishTime,
						maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts, electionsTexts));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, null,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						null, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts, electionsTexts));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, null, electionsTexts));
		assertThrows(NullPointerException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts, null));
	}

	@Test
	@DisplayName("with invalid election event id throws a FailedValidationException")
	void constructWithInvalidElectionEventIdThrows() {
		final String nonUuid = "non UUID!";
		assertThrows(FailedValidationException.class,
				() -> new ElectionEventContext(nonUuid, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));
	}

	@Test
	@DisplayName("with blank election event alias throws a FailedValidationException")
	void constructWithBlankAliasThrows() {
		final String blank = " \t";
		assertThrows(FailedValidationException.class,
				() -> new ElectionEventContext(electionEventId, blank, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));
	}

	@Test
	@DisplayName("with blank election event description throws an IllegalArgumentException")
	void constructWithBlankDescriptionThrows() {
		final String blank = " \t";
		assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, blank, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));
	}

	@Test
	@DisplayName("with non UTF-8 election event alias or description throws a FailedValidationException")
	void constructWithNonUtf8AliasOrDescriptionThrows() {
		final String nonUtf8 = "UTF-8 until here: \uDFFF";
		assertThrows(FailedValidationException.class,
				() -> new ElectionEventContext(electionEventId, nonUtf8, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));
		assertThrows(FailedValidationException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, nonUtf8, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));
	}

	@Test
	@DisplayName("with negative maximum number of voting options throws an IllegalArgumentException")
	void constructWithNegativeMaximumNumberOfVotingOptionsThrows() {
		final int negativeMaximumNumberOfVotingOptions = -2;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, negativeMaximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));

		final String expected = String.format(
				"The maximum number of voting options must be greater than zero and smaller or equal to the maximum supported number of voting options. [n_max: %s, n_sup: %s]",
				negativeMaximumNumberOfVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with too big maximum number of voting options throws an IllegalArgumentException")
	void constructWithTooBigMaximumNumberOfVotingOptionsThrows() {
		final int tooBigMaximumNumberOfVotingOptions = MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS + 1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, tooBigMaximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));

		final String expected = String.format(
				"The maximum number of voting options must be greater than zero and smaller or equal to the maximum supported number of voting options. [n_max: %s, n_sup: %s]",
				tooBigMaximumNumberOfVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with negative maximum number of selections throws an IllegalArgumentException")
	void constructWithNegativeMaximumNumberOfSelectionsThrows() {
		final int negativeMaximumNumberOfSelections = -2;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, negativeMaximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));

		final String expected = String.format(
				"The maximum number of selections must be greater than zero and smaller or equal to the maximum supported number of selections. [psi_max: %s, psi_sup: %s]",
				negativeMaximumNumberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with too big maximum number of selections throws an IllegalArgumentException")
	void constructWithTooBigMaximumNumberOfSelectionsThrows() {
		final int tooBigMaximumNumberOfSelections = MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, tooBigMaximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));

		final String expected = String.format(
				"The maximum number of selections must be greater than zero and smaller or equal to the maximum supported number of selections. [psi_max: %s, psi_sup: %s]",
				tooBigMaximumNumberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with negative maximum number of write-ins + 1 throws an IllegalArgumentException")
	void constructWithNegativeMaximumNumberOfWriteInsPlusOneThrows() {
		final int negativeMaximumNumberOfWriteInsPlusOne = -2;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, negativeMaximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));

		final String expected = String.format(
				"The maximum number of write-ins + 1 must be strictly greater than zero and smaller or equal to the maximum supported number of write-ins + 1. [delta_max: %s, delta_sup: %s]",
				negativeMaximumNumberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with null maximum number of write-ins + 1 throws an IllegalArgumentException")
	void constructWithNullMaximumNumberOfWriteInsPlusOneThrows() {
		final int nullMaximumNumberOfWriteInsPlusOne = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, nullMaximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));

		final String expected = String.format(
				"The maximum number of write-ins + 1 must be strictly greater than zero and smaller or equal to the maximum supported number of write-ins + 1. [delta_max: %s, delta_sup: %s]",
				nullMaximumNumberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with too big maximum number of write-ins + 1 throws an IllegalArgumentException")
	void constructWithTooBigMaximumNumberOfWriteInsPlusOneThrows() {
		final int tooBigMaximumNumberOfWriteInsPlusOne = MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, tooBigMaximumNumberOfWriteInsPlusOne, votesTexts,
						electionsTexts));

		final String expected = String.format(
				"The maximum number of write-ins + 1 must be strictly greater than zero and smaller or equal to the maximum supported number of write-ins + 1. [delta_max: %s, delta_sup: %s]",
				tooBigMaximumNumberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with empty texts throws an IllegalArgumentException")
	void constructWithEmptyVotesTextsThrows() {
		final List<VoteTexts> emptyVotesTexts = List.of();
		final List<ElectionTexts> emptyElectionsTexts = List.of();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts, startTime,
						finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, emptyVotesTexts,
						emptyElectionsTexts));
		assertEquals("There must be at least one vote texts or election texts.", exception.getMessage());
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
							finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, votesTexts,
							electionsTexts));
			assertEquals("VerificationCardSetContexts cannot be empty.", emptyIllegalArgumentException.getMessage());
		}

		@Test
		@DisplayName("containing duplicate ballot box ids throws an IllegalArgumentException")
		void constructWithDuplicateBallotBoxIdsThrows() {
			final ArrayList<VerificationCardSetContext> duplicateBallotBoxIds = new ArrayList<>();
			final VerificationCardSetContext verificationCardSetContextOne = verificationCardSetContexts.getFirst();
			final String duplicateBallotBoxId = verificationCardSetContextOne.getBallotBoxId();
			final VerificationCardSetContext verificationCardSetContextTwo = verificationCardSetContextBuilder
					.setBallotBoxId(duplicateBallotBoxId)
					.build();

			duplicateBallotBoxIds.add(verificationCardSetContextOne);
			duplicateBallotBoxIds.add(verificationCardSetContextTwo);

			final IllegalArgumentException duplicateVerificationCardSetIdsIllegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, duplicateBallotBoxIds,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne,
							votesTexts, electionsTexts));
			assertEquals("VerificationCardSetContexts cannot contain duplicate BallotBoxIds.",
					duplicateVerificationCardSetIdsIllegalArgumentException.getMessage());
		}

		@Test
		@DisplayName("containing duplicate verification card set ids throws an IllegalArgumentException")
		void constructWithDuplicateVerificationCardSetIdsThrows() {
			final ArrayList<VerificationCardSetContext> duplicateVerificationCardSetIds = new ArrayList<>();
			final VerificationCardSetContext verificationCardSetContextOne = verificationCardSetContexts.getFirst();
			final String duplicateVerificationCardSetId = verificationCardSetContextOne.getVerificationCardSetId();
			final VerificationCardSetContext verificationCardSetContextTwo = verificationCardSetContextBuilder
					.setVerificationCardSetId(duplicateVerificationCardSetId)
					.build();

			duplicateVerificationCardSetIds.add(verificationCardSetContextOne);
			duplicateVerificationCardSetIds.add(verificationCardSetContextTwo);

			final IllegalArgumentException duplicateVerificationCardSetIdsIllegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, duplicateVerificationCardSetIds,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne,
							votesTexts, electionsTexts));
			assertEquals("VerificationCardSetContexts cannot contain duplicate VerificationCardSetIds.",
					duplicateVerificationCardSetIdsIllegalArgumentException.getMessage());
		}

		@Test
		@DisplayName("containing duplicate verification card set aliases throws an IllegalArgumentException")
		void constructWithDuplicateVerificationCardSetAliasesThrows() {
			final ArrayList<VerificationCardSetContext> duplicateVerificationCardSetAliases = new ArrayList<>();
			final VerificationCardSetContext verificationCardSetContextOne = verificationCardSetContexts.getFirst();
			final String duplicateVerificationCardSetAlias = verificationCardSetContextOne.getVerificationCardSetAlias();
			final VerificationCardSetContext verificationCardSetContextTwo = verificationCardSetContextBuilder
					.setVerificationCardSetAlias(duplicateVerificationCardSetAlias)
					.build();

			duplicateVerificationCardSetAliases.add(verificationCardSetContextOne);
			duplicateVerificationCardSetAliases.add(verificationCardSetContextTwo);

			final IllegalArgumentException duplicateVerificationCardSetIdsIllegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, duplicateVerificationCardSetAliases,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne,
							votesTexts, electionsTexts));
			assertEquals("VerificationCardSetContexts cannot contain duplicate VerificationCardSetAliases.",
					duplicateVerificationCardSetIdsIllegalArgumentException.getMessage());
		}

		@Test
		@DisplayName("with ballot box start time not between election event start and finish time throws an IllegalArgumentException")
		void constructWithTooEarlyBallotBoxStartTimeThrows() {
			final LocalDateTime ballotBoxStartTime = startTime.minusSeconds(1);

			final VerificationCardSetContext verificationCardSetContext = verificationCardSetContextBuilder
					.setBallotBoxStartTime(ballotBoxStartTime)
					.build();

			final List<VerificationCardSetContext> tooEarlyBallotBoxStartTime = List.of(verificationCardSetContext);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, tooEarlyBallotBoxStartTime,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne,
							votesTexts, electionsTexts));
			assertEquals("The ballot box start times must be between the election event start and finish times.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("with ballot box finish time not between election event start and finish time throws an IllegalArgumentException")
		void constructWithTooLateBallotBoxFinishTimeThrows() {
			final LocalDateTime ballotBoxFinishTime = finishTime.plusSeconds(1);

			final VerificationCardSetContext verificationCardSetContext = verificationCardSetContextBuilder
					.setBallotBoxFinishTime(ballotBoxFinishTime)
					.build();

			final List<VerificationCardSetContext> tooLateBallotBoxFinishTime = List.of(verificationCardSetContext);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, tooLateBallotBoxFinishTime,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne,
							votesTexts, electionsTexts));
			assertEquals("The ballot box finish times must be between the election event start and finish times.",
					Throwables.getRootCause(exception).getMessage());
		}

		@Test
		@DisplayName("with primes mapping tables having different encryption groups throws an IllegalArgumentException")
		void constructWithDifferentEncryptionGroupsThrows() {
			final GqGroup gqGroup1 = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(2));
			final PrimesMappingTable primesMappingTable = new PrimesMappingTableGenerator(gqGroup1).generate(2);
			final VerificationCardSetContext verificationCardSetContext1 = verificationCardSetContextBuilder
					.setPrimesMappingTable(primesMappingTable)
					.build();

			final GqGroup gqGroup2 = new GqGroup(BigInteger.valueOf(59), BigInteger.valueOf(29), BigInteger.valueOf(3));
			final PrimesMappingTable primesMappingTable2 = new PrimesMappingTableGenerator(gqGroup2).generate(2);
			final VerificationCardSetContext verificationCardSetContext2 = verificationCardSetContextBuilder
					.setVerificationCardSetId(random.genRandomString(ID_LENGTH, base16Alphabet))
					.setVerificationCardSetAlias(random.genRandomString(ID_LENGTH, base16Alphabet) + "_alias")
					.setBallotBoxId(random.genRandomString(ID_LENGTH, base16Alphabet))
					.setPrimesMappingTable(primesMappingTable2)
					.build();

			final List<VerificationCardSetContext> differentEncryptionGroups = List.of(verificationCardSetContext1, verificationCardSetContext2);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, differentEncryptionGroups,
							startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne,
							votesTexts, electionsTexts));
			assertEquals("The primes mapping tables of all verification card set contexts must have the same encryption group.",
					Throwables.getRootCause(exception).getMessage());
		}
	}
}
