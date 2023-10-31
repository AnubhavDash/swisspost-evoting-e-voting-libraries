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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class VerifyVotingClientProofsContextTest {

	private final int MIN_SElECTABLE_VOTING_OPTIONS = 1;

	private final Random rand = RandomFactory.createRandom();
	private final SecureRandom srand = new SecureRandom();

	private GqGroup encryptionGroup;
	private String electionEventId;
	private String verificationCardSetId;
	private PrimesMappingTable pTable;

	@BeforeEach
	void setup() {
		encryptionGroup = GroupTestData.getGqGroup();
		electionEventId = rand.genRandomBase16String(ID_LENGTH);
		verificationCardSetId = rand.genRandomBase16String(ID_LENGTH);
		pTable = PrimesMappingTableUtils.genPrimesMappingTable(encryptionGroup, 1);
	}

	@Test
	@DisplayName("Valid parameters do not throw")
	void validParametersTest() {
		final int selectableVotingOptions = srand.nextInt(MIN_SElECTABLE_VOTING_OPTIONS, MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
		final int allowedWriteIns = srand.nextInt(1, Integer.MAX_VALUE);

		final VerifyVotingClientProofsContext context = assertDoesNotThrow(() -> new VerifyVotingClientProofsContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setNumberOfSelectableVotingOptions(selectableVotingOptions)
				.setNumberOfAllowedWriteInsPlusOne(allowedWriteIns)
				.setPrimesMappingTable(pTable)
				.build());

		assertEquals(context.getElectionEventId(), electionEventId, "Context electionEventId no equal");
		assertEquals(context.getNumberOfSelectableVotingOptions(), selectableVotingOptions, "Context numberOfSelectableVotingOptions no equal");
		assertEquals(context.getNumberOfAllowedWriteInsPlusOne(), allowedWriteIns, "Context numberOfAllowedWriteInsPlusOne no equal");
	}

	@Nested
	@DisplayName("Throws NullPointerException when")
	class NullArgumentTest {
		private final int selectableVotingOptions = srand.nextInt(MIN_SElECTABLE_VOTING_OPTIONS, MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
		private final int allowedWriteIns = srand.nextInt(1, Integer.MAX_VALUE);

		@Test
		@DisplayName("all arguments are null")
		void constructWithNullArguments() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder();

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("encryptionGroup is null")
		void constructWithoutEncryptionGroup() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setNumberOfSelectableVotingOptions(selectableVotingOptions)
					.setNumberOfAllowedWriteInsPlusOne(allowedWriteIns)
					.setPrimesMappingTable(pTable);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("electionEventId is null")
		void constructWithoutElectionEventId() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setVerificationCardSetId(verificationCardSetId)
					.setNumberOfSelectableVotingOptions(selectableVotingOptions)
					.setNumberOfAllowedWriteInsPlusOne(allowedWriteIns)
					.setPrimesMappingTable(pTable);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("verificationCardSetId is null")
		void constructWithoutVerificationCardSetId() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setNumberOfSelectableVotingOptions(selectableVotingOptions)
					.setNumberOfAllowedWriteInsPlusOne(allowedWriteIns)
					.setPrimesMappingTable(pTable);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("pTable is null")
		void constructWithoutPrimesMappingTable() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setNumberOfSelectableVotingOptions(selectableVotingOptions)
					.setNumberOfAllowedWriteInsPlusOne(allowedWriteIns);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}
	}

	@Nested
	@DisplayName("Throws IllegalArgumentException when")
	class InvalidArgumentTest {
		private final int numberOfSelectableVotingOptions = srand.nextInt(MIN_SElECTABLE_VOTING_OPTIONS,
				MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
		private final int numberOfAllowedWriteInsPlusOne = srand.nextInt(1, Integer.MAX_VALUE);

		@Test
		@DisplayName("electionEventId is invalid UUID")
		void invalidElectionEventIdTest() {
			final String invalidElectionEventId = electionEventId + "X";

			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(invalidElectionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setNumberOfSelectableVotingOptions(numberOfSelectableVotingOptions)
					.setNumberOfAllowedWriteInsPlusOne(numberOfAllowedWriteInsPlusOne)
					.setPrimesMappingTable(pTable);

			final FailedValidationException ex = assertThrows(FailedValidationException.class, builder::build);

			final String expectedMessage =
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId);

			assertEquals(expectedMessage, ex.getMessage());

		}

		@Test
		@DisplayName("verificationCardSetId is invalid UUID")
		void invalidVerificationCardSetIdTest() {
			final String invalidVerificationCardSetId = verificationCardSetId + "X";

			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(invalidVerificationCardSetId)
					.setNumberOfSelectableVotingOptions(numberOfSelectableVotingOptions)
					.setNumberOfAllowedWriteInsPlusOne(numberOfAllowedWriteInsPlusOne)
					.setPrimesMappingTable(pTable);

			final FailedValidationException ex = assertThrows(FailedValidationException.class, builder::build);

			final String expectedMessage =
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId);

			assertEquals(expectedMessage, ex.getMessage());

		}

		@Test
		@DisplayName("numberOfSelectableVotingOptions is not between [0, 120]")
		void invalidNumberOfSelectableVotingOptionsTest() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setNumberOfAllowedWriteInsPlusOne(numberOfAllowedWriteInsPlusOne)
					.setPrimesMappingTable(pTable);

			assertAll(
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfSelectableVotingOptions(
								MIN_SElECTABLE_VOTING_OPTIONS - 1);
						final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, invalidBuilder::build);

						assertEquals(String.format("The number of selectable voting options should be greater or equal to one. [psi: %s]",
								MIN_SElECTABLE_VOTING_OPTIONS - 1), ex.getMessage());
					},
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfSelectableVotingOptions(
								MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1);
						final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, invalidBuilder::build);

						assertEquals(String.format("The number of selectable voting options should be smaller or equal to %s. [psi: %s]",
								MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS, MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS + 1), ex.getMessage());
					}
			);
		}

		@Test
		@DisplayName("numberOfAllowedWriteInsPlusOne < 1")
		void invalidNumberOfAllowedWriteInsPlusOneTest() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setNumberOfSelectableVotingOptions(numberOfSelectableVotingOptions)
					.setPrimesMappingTable(pTable);

			assertAll(
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfAllowedWriteInsPlusOne(-1);
						final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, invalidBuilder::build);

						assertEquals(
								String.format("The number of allowed write ins plus one must be a strictly positive number. [delta_hat: %s]", -1),
								ex.getMessage());
					},
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfAllowedWriteInsPlusOne(0);
						final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, invalidBuilder::build);

						assertEquals(String.format("The number of allowed write ins plus one must be a strictly positive number. [delta_hat: %s]", 0),
								ex.getMessage());
					},
					() -> {
						final VerifyVotingClientProofsContext.Builder invalidBuilder = builder.setNumberOfAllowedWriteInsPlusOne(1);
						assertDoesNotThrow(invalidBuilder::build);
					}
			);
		}

		@Test
		@DisplayName("encryptionGroup different from primesMappingTable entries' group")
		void incompatibleEncryptionAndPrimesMappingTableGroups() {
			final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
			final VerifyVotingClientProofsContext.Builder invalidBuilder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(differentGqGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setNumberOfSelectableVotingOptions(numberOfSelectableVotingOptions)
					.setNumberOfAllowedWriteInsPlusOne(numberOfAllowedWriteInsPlusOne)
					.setPrimesMappingTable(pTable);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, invalidBuilder::build);
			assertEquals(
					String.format("The primes mapping table's entries must belong to the encryption group. [encryptionGroup: %s]", differentGqGroup),
					exception.getMessage());
		}
	}
}
