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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

class VerifyVotingClientProofsContextTest {

	private final Random rand = RandomFactory.createRandom();
	private final SecureRandom srand = new SecureRandom();

	private GqGroup encryptionGroup;
	private String electionEventId;
	private String verificationCardSetId;
	private PrimesMappingTable pTable;

	@BeforeEach
	void setup() {
		final int selectableVotingOptions = srand.nextInt(1, 30);
		final int allowedWriteIns = srand.nextInt(2, 10);
		encryptionGroup = GroupTestData.getLargeGqGroup();
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();

		electionEventId = rand.genRandomString(ID_LENGTH, base16Alphabet);
		verificationCardSetId = rand.genRandomString(ID_LENGTH, base16Alphabet);
		pTable = PrimesMappingTableUtils.genPrimesMappingTable(encryptionGroup, selectableVotingOptions, allowedWriteIns);
	}

	@Test
	@DisplayName("Valid parameters do not throw")
	void validParametersTest() {

		final VerifyVotingClientProofsContext context = assertDoesNotThrow(() -> new VerifyVotingClientProofsContext.Builder()
				.setEncryptionGroup(encryptionGroup)
				.setElectionEventId(electionEventId)
				.setVerificationCardSetId(verificationCardSetId)
				.setPrimesMappingTable(pTable)
				.build());

		assertEquals(context.getElectionEventId(), electionEventId);
		assertEquals(context.getVerificationCardSetId(), verificationCardSetId);
		assertEquals(context.getPrimesMappingTable(), pTable);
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
					.setVerificationCardSetId(verificationCardSetId);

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
					.setPrimesMappingTable(pTable);

			final FailedValidationException ex = assertThrows(FailedValidationException.class, builder::build);

			final String expectedMessage =
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId);

			assertEquals(expectedMessage, ex.getMessage());

		}

		@Test
		@DisplayName("encryptionGroup different from primesMappingTable entries' group")
		void incompatibleEncryptionAndPrimesMappingTableGroups() {
			final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
			final VerifyVotingClientProofsContext.Builder invalidBuilder = new VerifyVotingClientProofsContext.Builder()
					.setEncryptionGroup(differentGqGroup)
					.setElectionEventId(electionEventId)
					.setVerificationCardSetId(verificationCardSetId)
					.setPrimesMappingTable(pTable);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, invalidBuilder::build);
			assertEquals(
					String.format("The primes mapping table's entries must belong to the encryption group. [encryptionGroup: %s]", differentGqGroup),
					exception.getMessage());
		}
	}
}
