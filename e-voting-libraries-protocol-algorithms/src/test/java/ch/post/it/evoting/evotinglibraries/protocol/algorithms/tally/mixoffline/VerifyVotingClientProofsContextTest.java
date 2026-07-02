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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
@SuppressWarnings("java:S116")
class VerifyVotingClientProofsContextTest {

	private final GqGroup encryptionGroup = GroupTestData.getLargeGqGroup();
	private final GqGroup differentGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
	private final GqGroupGenerator differentGqGroupGenerator = new GqGroupGenerator(differentGroup);
	private final int psi_max = 30;
	private final int delta_max = 2;

	private String electionEventId;
	private String verificationCardSetId;
	private PrimesMappingTable pTable;
	private int numberOfEligibleVoters;
	private ElectoralModelContext electoralModelContext;
	private ElGamalMultiRecipientPublicKey electionPublicKey;
	private ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;

	@BeforeEach
	void setup() {
		final SecureRandom srand = new SecureRandom();
		final int selectableVotingOptions = srand.nextInt(1, 30);
		final int allowedWriteIns = srand.nextInt(2, 10);

		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		electionEventId = uuidGenerator.generate();
		verificationCardSetId = uuidGenerator.generate();

		final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(encryptionGroup);
		pTable = primesMappingTableGenerator.generate(selectableVotingOptions, allowedWriteIns);

		numberOfEligibleVoters = 10;

		electoralModelContext = ElectionEventContextPayloadGenerator.generateElectoralModelContext();

		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(encryptionGroup);
		electionPublicKey = new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(delta_max));
		choiceReturnCodesEncryptionPublicKey = new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(psi_max));
	}

	@Test
	@DisplayName("Valid parameters do not throw")
	void validParametersTest() {

		final VerifyVotingClientProofsContext context = assertDoesNotThrow(() -> new VerifyVotingClientProofsContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setPrimesMappingTable(pTable)
				.setNumberOfEligibleVoters(numberOfEligibleVoters)
				.setElectoralModelContext(electoralModelContext)
				.setElectionPublicKey(electionPublicKey)
				.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey)
				.build());

		assertEquals(context.getElectionEventId(), electionEventId);
		assertEquals(context.getVerificationCardSetId(), verificationCardSetId);
		assertEquals(context.getPrimesMappingTable(), pTable);
		assertEquals(context.getNumberOfEligibleVoters(), numberOfEligibleVoters);
		assertEquals(context.getElectoralModelContext(), electoralModelContext);
		assertEquals(context.getElectionPublicKey(), electionPublicKey);
		assertEquals(context.getChoiceReturnCodesEncryptionPublicKey(), choiceReturnCodesEncryptionPublicKey);
	}

	@Nested
	@DisplayName("Throws NullPointerException when")
	class NullArgumentTest {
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
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("electionEventId is null")
		void constructWithoutElectionEventId() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("verificationCardSetId is null")
		void constructWithoutVerificationCardSetId() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);

			assertThrows(NullPointerException.class, builder::build);
		}

		@Test
		@DisplayName("pTable is null")
		void constructWithoutPrimesMappingTable() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("N_E is null")
		void constructWithoutNumberOfEligibleVoters() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);

			final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, builder::build);

			assertEquals("The number of eligible voters must be strictly positive.", ex.getMessage());
		}

		@Test
		@DisplayName("Lambda is null")
		void constructWithoutElectoralModelContext() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("ELpk is null")
		void constructWithoutElectionPublicKey() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("pkCCR is null")
		void constructWithoutChoiceReturnCodesEncryptionPublicKey() {
			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey);

			final NullPointerException ex = assertThrows(NullPointerException.class, builder::build);

			assertNull(ex.getMessage());
		}
	}

	@Nested
	@DisplayName("Throws IllegalArgumentException when")
	class InvalidArgumentTest {
		@Test
		@DisplayName("electionEventId is invalid UUID")
		void invalidElectionEventIdTest() {
			final String invalidElectionEventId = electionEventId + "X";

			final VerifyVotingClientProofsContext.Builder builder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(invalidElectionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);

			final FailedValidationException ex = assertThrows(FailedValidationException.class, builder::build);

			final String expectedMessage =
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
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
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);

			final FailedValidationException ex = assertThrows(FailedValidationException.class, builder::build);

			final String expectedMessage =
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId);

			assertEquals(expectedMessage, ex.getMessage());

		}

		@Test
		@DisplayName("encryptionGroup different from primesMappingTable entries' group")
		void incompatibleEncryptionAndPrimesMappingTableGroups() {
			final VerifyVotingClientProofsContext.Builder invalidBuilder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(differentGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, invalidBuilder::build);
			assertEquals(
					String.format("The primes mapping table's entries must belong to the encryption group. [encryptionGroup: %s]", differentGroup),
					exception.getMessage());
		}

		@Test
		@DisplayName("encryptionGroup different from ELpk group")
		void incompatibleEncryptionAndElectionPublicKeyGroups() {
			final ElGamalMultiRecipientPublicKey differentGroupELpk = new ElGamalMultiRecipientPublicKey(
					differentGqGroupGenerator.genRandomGqElementVector(delta_max));
			final VerifyVotingClientProofsContext.Builder invalidBuilder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(differentGroupELpk)
					.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, invalidBuilder::build);
			assertEquals(
					String.format("The election public key must belong to the encryption group. [encryptionGroup: %s]", encryptionGroup),
					exception.getMessage());
		}

		@Test
		@DisplayName("encryptionGroup different from pkCCR group")
		void incompatibleEncryptionAndChoiceReturnCodesEncryptionPublicKeyGroups() {
			final ElGamalMultiRecipientPublicKey differentGroupPkCCR = new ElGamalMultiRecipientPublicKey(
					differentGqGroupGenerator.genRandomGqElementVector(psi_max));
			final VerifyVotingClientProofsContext.Builder invalidBuilder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(encryptionGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable)
					.setNumberOfEligibleVoters(numberOfEligibleVoters)
					.setElectoralModelContext(electoralModelContext)
					.setElectionPublicKey(electionPublicKey)
					.setChoiceReturnCodesEncryptionPublicKey(differentGroupPkCCR);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, invalidBuilder::build);
			assertEquals(
					String.format("The Choice Return Codes encryption public key must belong to the encryption group. [encryptionGroup: %s]",
							encryptionGroup),
					exception.getMessage());
		}
	}
}
