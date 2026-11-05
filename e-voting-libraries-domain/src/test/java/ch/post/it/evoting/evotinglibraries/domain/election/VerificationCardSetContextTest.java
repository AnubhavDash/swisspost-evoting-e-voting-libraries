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

import static ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext.VERIFICATION_CARD_SET_PREFIX;
import static ch.post.it.evoting.evotinglibraries.domain.validations.GracePeriodValidation.MAXIMUM_GRACE_PERIOD;
import static ch.post.it.evoting.evotinglibraries.domain.validations.GracePeriodValidation.MINIMUM_GRACE_PERIOD;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.GracePeriodValidation;

@DisplayName("Constructing a VerificationCardSetContext with")
class VerificationCardSetContextTest {

	private static final GqGroup gqGroup = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(2));
	private static final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);
	private static String verificationCardSetAlias;
	private static String verificationCardSetDescription;
	private static String ballotBoxId;
	private static LocalDateTime ballotBoxStartTime;
	private static LocalDateTime ballotBoxFinishTime;
	private static boolean testBallotBox;
	private static int numberOfEligibleVoters;
	private static int gracePeriod;
	private static PrimesMappingTable primesMappingTable;
	private static ElectoralModelContext electoralModelContext;
	private static String verificationCardSetId;

	@BeforeAll
	static void setupAll() {
		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		verificationCardSetId = uuidGenerator.generate();
		verificationCardSetAlias = VERIFICATION_CARD_SET_PREFIX + uuidGenerator.generate();
		verificationCardSetDescription = uuidGenerator.generate();
		ballotBoxId = uuidGenerator.generate();
		ballotBoxStartTime = LocalDateTimeUtils.now();
		ballotBoxFinishTime = ballotBoxStartTime.plusYears(5);
		testBallotBox = Math.random() < 0.5;
		numberOfEligibleVoters = 10;
		gracePeriod = 900;
		primesMappingTable = primesMappingTableGenerator.generate(2);
		electoralModelContext = ElectionEventContextPayloadGenerator.generateElectoralModelContext();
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
						.setNumberOfEligibleVoters(numberOfEligibleVoters)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)
						.build());

		assertAll(
				() -> assertEquals(primesMappingTable.getNumberOfVotingOptions(), verificationCardSetContext.getNumberOfVotingOptions()),
				() -> assertEquals(11, verificationCardSetContext.toHashableForm().size())
		);
	}

	@ParameterizedTest
	@MethodSource("getNullArguments")
	@DisplayName("null arguments throws a NullPointerException")
	void nullArgumentsThrows(final String verificationCardSetId, final String verificationCardSetAlias, final String verificationCardSetDescription,
			final String ballotBoxId, final LocalDateTime ballotBoxStartTime, final LocalDateTime ballotBoxFinishTime,
			final PrimesMappingTable primesMappingTable, final ElectoralModelContext electoralModelContext) {
		assertThrows(NullPointerException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfEligibleVoters(numberOfEligibleVoters)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)::build
		);
	}

	private static Stream<Arguments> getNullArguments() {
		return Stream.of(
				Arguments.of(null, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime, ballotBoxFinishTime,
						primesMappingTable, electoralModelContext),
				Arguments.of(verificationCardSetId, null, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime, ballotBoxFinishTime,
						primesMappingTable, electoralModelContext),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, null, ballotBoxId, ballotBoxStartTime, ballotBoxFinishTime,
						primesMappingTable, electoralModelContext),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, null, ballotBoxStartTime,
						ballotBoxFinishTime, primesMappingTable, electoralModelContext),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, null, ballotBoxFinishTime,
						primesMappingTable, electoralModelContext),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime, null,
						primesMappingTable, electoralModelContext),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime,
						ballotBoxFinishTime, null, electoralModelContext),
				Arguments.of(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime,
						ballotBoxFinishTime, primesMappingTable, null)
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
						.setNumberOfEligibleVoters(numberOfEligibleVoters)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)::build);
	}

	private static Stream<Arguments> getInvalidIdentifiersArguments() {
		return Stream.of(
				Arguments.of(verificationCardSetId.substring(1) + ".", ballotBoxId),
				Arguments.of(verificationCardSetId, ballotBoxId.substring(1) + "_")
		);
	}

	@ParameterizedTest
	@MethodSource("getBlankArguments")
	@DisplayName("blank verification card set description throws a FailedValidationException")
	void blankVerificationCardSetDescriptionThrows(final String verificationCardSetDescription) {
		assertThrows(FailedValidationException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfEligibleVoters(numberOfEligibleVoters)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)::build);
	}

	@ParameterizedTest
	@MethodSource("getBlankArguments")
	@DisplayName("blank verification card set alias throws an IllegalArgumentException")
	void blankVerificationCardSetAliasThrows(final String verificationCardSetAlias) {
		assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfEligibleVoters(numberOfEligibleVoters)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)::build);
	}

	private static Stream<Arguments> getBlankArguments() {
		return Stream.of(
				Arguments.of(" \t"),
				Arguments.of("\t"),
				Arguments.of(" ")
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
						.setNumberOfEligibleVoters(numberOfEligibleVoters)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)::build);
	}

	private static Stream<Arguments> getNonUTF8Arguments() {
		return Stream.of(
				Arguments.of(VERIFICATION_CARD_SET_PREFIX + "\uDFFF", verificationCardSetDescription),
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
						.setNumberOfEligibleVoters(numberOfEligibleVoters)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)::build);
		assertEquals("The ballot box start time must not be after the ballot box finish time.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("zero eligible voters throws an IllegalArgumentException")
	void zeroEligibleVotersThrows() {
		final int zeroEligibleVoters = 0;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfEligibleVoters(zeroEligibleVoters)
						.setGracePeriod(gracePeriod)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)::build);
		assertEquals("The number of eligible voters must be strictly positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("too small grace period throws an IllegalArgumentException")
	void tooSmallGracePeriodThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfEligibleVoters(numberOfEligibleVoters)
						.setGracePeriod(MINIMUM_GRACE_PERIOD - 1)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)::build);
		final String expected = String.format("The grace period must be in the range [%s, %s]. [gracePeriod: %s]", MINIMUM_GRACE_PERIOD,
				MAXIMUM_GRACE_PERIOD, MINIMUM_GRACE_PERIOD - 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("too big grace period throws an IllegalArgumentException")
	void tooBigGracePeriodThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				new VerificationCardSetContext.Builder()
						.setVerificationCardSetId(verificationCardSetId)
						.setVerificationCardSetAlias(verificationCardSetAlias)
						.setVerificationCardSetDescription(verificationCardSetDescription)
						.setBallotBoxId(ballotBoxId)
						.setBallotBoxStartTime(ballotBoxStartTime)
						.setBallotBoxFinishTime(ballotBoxFinishTime)
						.setTestBallotBox(testBallotBox)
						.setNumberOfEligibleVoters(numberOfEligibleVoters)
						.setGracePeriod(GracePeriodValidation.MAXIMUM_GRACE_PERIOD + 1)
						.setPrimesMappingTable(primesMappingTable)
						.setElectoralModelContext(electoralModelContext)::build);
		final String expected = String.format("The grace period must be in the range [%s, %s]. [gracePeriod: %s]", MINIMUM_GRACE_PERIOD,
				MAXIMUM_GRACE_PERIOD, MAXIMUM_GRACE_PERIOD + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}
}
