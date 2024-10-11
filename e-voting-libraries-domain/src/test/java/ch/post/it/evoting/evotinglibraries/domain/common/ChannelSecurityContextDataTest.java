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
package ch.post.it.evoting.evotinglibraries.domain.common;

import static ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData.NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("ChannelSecurityContextData calling")
class ChannelSecurityContextDataTest {

	@Nested
	@DisplayName("electionEventContext")
	class ElectionEventContext {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.electionEventContext(null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.electionEventContext(invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.electionEventContext(electionEventId));

			assertNotNull(hashable);
		}

	}

	@Test
	@DisplayName("cantonConfig returns expected value")
	void cantonConfig() {
		assertEquals("configuration", ChannelSecurityContextData.cantonConfig().toHashableForm());
	}

	@Nested
	@DisplayName("controlComponentPublicKeys")
	class ControlComponentPublicKeys {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static final int nodeId = 1;
		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentPublicKeys(nodeId, null));
		}

		@DisplayName("with an invalid node id throws.")
		@Test
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentPublicKeys(-1, electionEventId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentPublicKeys(nodeId, invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentPublicKeys(nodeId, electionEventId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentVerificationData")
	class SetupComponentVerificationData {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentVerificationData(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentVerificationData(electionEventId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationData(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationData(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentVerificationData(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentCodeShares")
	class ControlComponentCodeShares {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static final int nodeId = 1;
		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentCodeShares(nodeId, null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentCodeShares(nodeId, electionEventId, null));
		}

		@DisplayName("with an invalid node id throws.")
		@Test
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentCodeShares(-1, electionEventId, verificationCardSetId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentCodeShares(nodeId, invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid ballot box id throws.")
		@Test
		void invalidBallotBoxId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentCodeShares(nodeId, electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentCodeShares(nodeId, electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentLVCCAllowList")
	class SetupComponentLVCCAllowList {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentLVCCAllowList(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentLVCCAllowList(electionEventId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentLVCCAllowList(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentLVCCAllowList(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentLVCCAllowList(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Test
	@DisplayName("setupComponentEvotingPrint returns expected value")
	void setupComponentEvotingPrint() {
		assertEquals("evoting print", ChannelSecurityContextData.setupComponentEvotingPrint().toHashableForm());
	}

	@Nested
	@DisplayName("setupComponentCMTable")
	class SetupComponentCMTable {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentCMTable(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentCMTable(electionEventId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentCMTable(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentCMTable(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentCMTable(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentVerificationCardKeystores")
	class SetupComponentVerificationCardKeystores {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(electionEventId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentVoterAuthenticationData")
	class SetupComponentVoterAuthenticationData {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(electionEventId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentPublicKeys")
	class SetupComponentPublicKeys {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentPublicKeys(null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentPublicKeys(invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentPublicKeys(electionEventId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentTallyData")
	class SetupComponentTallyData {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentTallyData(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentTallyData(electionEventId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentTallyData(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentTallyData(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentTallyData(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentElectoralBoardHashes")
	class SetupComponentElectoralBoardHashes {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentElectoralBoardHashes(null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentElectoralBoardHashes(invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentElectoralBoardHashes(electionEventId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("votingServerEncryptedVote")
	class VotingServerEncryptedVote {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, verificationCardSetId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(invalidElectionEventId, verificationCardSetId, verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, invalidVerificationCardSetId, verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card id throws.")
		@Test
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, verificationCardSetId, invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentPartialDecrypt")
	class ControlComponentPartialDecrypt {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static int nodeId = 1;
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(nodeId, null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(nodeId, electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(nodeId, electionEventId, verificationCardSetId, null));
		}

		@DisplayName("with an invalid node id throws.")
		@Test
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(-1, electionEventId, verificationCardSetId, verificationCardId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(nodeId, invalidElectionEventId, verificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(nodeId, electionEventId, invalidVerificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card id throws.")
		@Test
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(nodeId, electionEventId, verificationCardSetId,
							invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(nodeId, electionEventId, verificationCardSetId,
							verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentLCCShare")
	class ControlComponentLCCShare {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static int nodeId = 1;
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentLCCShare(nodeId, null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentLCCShare(nodeId, electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentLCCShare(nodeId, electionEventId, verificationCardSetId, null));
		}

		@DisplayName("with an invalid node id throws.")
		@Test
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentLCCShare(-1, electionEventId, verificationCardSetId, verificationCardId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentLCCShare(nodeId, invalidElectionEventId, verificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentLCCShare(nodeId, electionEventId, invalidVerificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card id throws.")
		@Test
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentLCCShare(nodeId, electionEventId, verificationCardSetId,
							invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentLCCShare(nodeId, electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("votingServerConfirm")
	class VotingServerConfirm {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.votingServerConfirm(electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(electionEventId, verificationCardSetId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(invalidElectionEventId, verificationCardSetId, verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(electionEventId, invalidVerificationCardSetId, verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card id throws.")
		@Test
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(electionEventId, verificationCardSetId, invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.votingServerConfirm(electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponenthlVCC")
	class ControlComponenthlVCC {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static int nodeId = 1;
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCC(nodeId, null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCC(nodeId, electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCC(nodeId, electionEventId, verificationCardSetId, null));
		}

		@DisplayName("with an invalid node id throws.")
		@Test
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCC(-1, electionEventId, verificationCardSetId, verificationCardId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCC(nodeId, invalidElectionEventId, verificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCC(nodeId, electionEventId, invalidVerificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card id throws.")
		@Test
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCC(nodeId, electionEventId, verificationCardSetId,
							invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponenthlVCC(nodeId, electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentlVCCShare")
	class ControlComponentlVCCShare {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static int nodeId = 1;
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
			verificationCardId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(nodeId, null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(nodeId, electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(nodeId, electionEventId, verificationCardSetId, null));
		}

		@DisplayName("with an invalid node id throws.")
		@Test
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(-1, electionEventId, verificationCardSetId, verificationCardId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(nodeId, invalidElectionEventId, verificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card set id throws.")
		@Test
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(nodeId, electionEventId, invalidVerificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid verification card id throws.")
		@Test
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(nodeId, electionEventId, verificationCardSetId,
							invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentlVCCShare(nodeId, electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentVoteHash")
	class ControlComponentVoteHash {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static final int nodeId = 1;
		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentVotesHash(nodeId, null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentVotesHash(nodeId, electionEventId, null));
		}

		@DisplayName("with an invalid node id throws.")
		@Test
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentVotesHash(-1, electionEventId, ballotBoxId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentVotesHash(nodeId, invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid ballot box id throws.")
		@Test
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentVotesHash(nodeId, electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentVotesHash(nodeId, electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentBallotBox")
	class ControlComponentBallotBox {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static final int nodeId = 1;
		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentBallotBox(nodeId, null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentBallotBox(nodeId, electionEventId, null));
		}

		@DisplayName("with an invalid node id throws.")
		@Test
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentBallotBox(-1, electionEventId, ballotBoxId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentBallotBox(nodeId, invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid ballot box id throws.")
		@Test
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentBallotBox(nodeId, electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentBallotBox(nodeId, electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentShuffle")
	class ControlComponentShuffle {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static final int nodeId = 1;
		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentShuffle(nodeId, null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentShuffle(nodeId, electionEventId, null));
		}

		@DisplayName("with an invalid node id throws.")
		@Test
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentShuffle(-1, electionEventId, ballotBoxId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentShuffle(nodeId, invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid ballot box id throws.")
		@Test
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentShuffle(nodeId, electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentShuffle(nodeId, electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("tallyComponentShuffle")
	class TallyComponentShuffle {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.tallyComponentShuffle(null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.tallyComponentShuffle(electionEventId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.tallyComponentShuffle(invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid ballot box id throws.")
		@Test
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.tallyComponentShuffle(electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.tallyComponentShuffle(electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("tallyComponentVotes")
	class TallyComponentVotes {

		private static final Random random = RandomFactory.createRandom();
		private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
			ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		}

		@DisplayName("with null values throws.")
		@Test
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.tallyComponentVotes(null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.tallyComponentVotes(electionEventId, null));
		}

		@DisplayName("with an invalid election event id throws.")
		@Test
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.tallyComponentVotes(invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with an invalid ballot box id throws.")
		@Test
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.tallyComponentVotes(electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0123456789abcdefABCDEF]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@DisplayName("with valid inputs does not throw.")
		@Test
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.tallyComponentVotes(electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Test
	@DisplayName("tallyComponentEch0222 returns expected value")
	void tallyComponentEch0222() {
		assertEquals("eCH 0222", ChannelSecurityContextData.tallyComponentEch0222().toHashableForm());
	}
}
