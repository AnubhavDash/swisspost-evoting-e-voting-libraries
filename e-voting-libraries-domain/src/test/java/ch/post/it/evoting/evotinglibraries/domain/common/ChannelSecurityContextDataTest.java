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
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("ChannelSecurityContextData calling")
class ChannelSecurityContextDataTest {

	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@Test
	@DisplayName("cantonConfig returns expected value")
	void cantonConfig() {
		assertEquals("configuration", ChannelSecurityContextData.cantonConfig().toHashableForm());
	}

	@Test
	@DisplayName("setupComponentEvotingPrint returns expected value")
	void setupComponentEvotingPrint() {
		assertEquals("evoting print", ChannelSecurityContextData.setupComponentEvotingPrint().toHashableForm());
	}

	@Test
	@DisplayName("tallyComponentEch0222 returns expected value")
	void tallyComponentEch0222() {
		assertEquals("eCH 0222", ChannelSecurityContextData.tallyComponentEch0222().toHashableForm());
	}

	@Nested
	@DisplayName("electionEventContext with")
	class ElectionEventContext {

		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.electionEventContext(null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.electionEventContext(invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.electionEventContext(electionEventId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentPublicKeys with")
	class ControlComponentPublicKeys {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentPublicKeys(NODE_ID, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentPublicKeys(-1, electionEventId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentPublicKeys(NODE_ID, invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentPublicKeys(NODE_ID, electionEventId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentVerificationData with")
	class SetupComponentVerificationData {

		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentVerificationData(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentVerificationData(electionEventId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationData(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationData(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentVerificationData(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentCodeShares with")
	class ControlComponentCodeShares {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentCodeShares(NODE_ID, null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentCodeShares(NODE_ID, electionEventId, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentCodeShares(-1, electionEventId, verificationCardSetId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentCodeShares(NODE_ID, invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid ballot box id throws.")
		void invalidBallotBoxId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentCodeShares(NODE_ID, electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentCodeShares(NODE_ID, electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentLVCCAllowList with")
	class SetupComponentLVCCAllowList {

		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentLVCCAllowList(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentLVCCAllowList(electionEventId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentLVCCAllowList(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentLVCCAllowList(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentLVCCAllowList(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentCMTable with")
	class SetupComponentCMTable {

		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentCMTable(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentCMTable(electionEventId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentCMTable(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentCMTable(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentCMTable(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentVerificationCardKeystores with")
	class SetupComponentVerificationCardKeystores {

		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(electionEventId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentVerificationCardKeystores(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentVoterAuthenticationData with")
	class SetupComponentVoterAuthenticationData {

		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(electionEventId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentVoterAuthenticationData(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentPublicKeys with")
	class SetupComponentPublicKeys {

		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentPublicKeys(null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentPublicKeys(invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentPublicKeys(electionEventId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentTallyData with")
	class SetupComponentTallyData {

		private static String electionEventId;
		private static String verificationCardSetId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentTallyData(null, verificationCardSetId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentTallyData(electionEventId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentTallyData(invalidElectionEventId, verificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentTallyData(electionEventId, invalidVerificationCardSetId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentTallyData(electionEventId, verificationCardSetId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("setupComponentElectoralBoardHashes with")
	class SetupComponentElectoralBoardHashes {

		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.setupComponentElectoralBoardHashes(null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.setupComponentElectoralBoardHashes(invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.setupComponentElectoralBoardHashes(electionEventId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("votingServerEncryptedVote with")
	class VotingServerEncryptedVote {

		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			verificationCardId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, verificationCardSetId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(invalidElectionEventId, verificationCardSetId, verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, invalidVerificationCardSetId, verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card id throws.")
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, verificationCardSetId, invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.votingServerEncryptedVote(electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentPartialDecrypt with")
	class ControlComponentPartialDecrypt {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			verificationCardId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(NODE_ID, null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(NODE_ID, electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(NODE_ID, electionEventId, verificationCardSetId, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(-1, electionEventId, verificationCardSetId, verificationCardId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(NODE_ID, invalidElectionEventId, verificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(NODE_ID, electionEventId, invalidVerificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card id throws.")
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(NODE_ID, electionEventId, verificationCardSetId,
							invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentPartialDecrypt(NODE_ID, electionEventId, verificationCardSetId,
							verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentLCCShare with")
	class ControlComponentLCCShare {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			verificationCardId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentlCCShare(NODE_ID, null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentlCCShare(NODE_ID, electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentlCCShare(NODE_ID, electionEventId, verificationCardSetId, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentlCCShare(-1, electionEventId, verificationCardSetId, verificationCardId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentlCCShare(NODE_ID, invalidElectionEventId, verificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentlCCShare(NODE_ID, electionEventId, invalidVerificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card id throws.")
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentlCCShare(NODE_ID, electionEventId, verificationCardSetId,
							invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentlCCShare(NODE_ID, electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("votingServerConfirm with")
	class VotingServerConfirm {

		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			verificationCardId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.votingServerConfirm(electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(electionEventId, verificationCardSetId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(invalidElectionEventId, verificationCardSetId, verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(electionEventId, invalidVerificationCardSetId, verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card id throws.")
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.votingServerConfirm(electionEventId, verificationCardSetId, invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.votingServerConfirm(electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponenthlVCC with")
	class ControlComponenthlVCC {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			verificationCardId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCCShare(NODE_ID, null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCCShare(NODE_ID, electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCCShare(NODE_ID, electionEventId, verificationCardSetId, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCCShare(-1, electionEventId, verificationCardSetId, verificationCardId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCCShare(NODE_ID, invalidElectionEventId, verificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCCShare(NODE_ID, electionEventId, invalidVerificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card id throws.")
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponenthlVCCShare(NODE_ID, electionEventId, verificationCardSetId,
							invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponenthlVCCShare(NODE_ID, electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentlVCCShare with")
	class ControlComponentlVCCShare {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;
		private static String verificationCardSetId;
		private static String verificationCardId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			verificationCardSetId = uuidGenerator.generate();
			verificationCardId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(NODE_ID, null, verificationCardSetId, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(NODE_ID, electionEventId, null, verificationCardId));
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(NODE_ID, electionEventId, verificationCardSetId, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(-1, electionEventId, verificationCardSetId, verificationCardId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(NODE_ID, invalidElectionEventId, verificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card set id throws.")
		void invalidVerificationCardSetId() {
			final String invalidVerificationCardSetId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(NODE_ID, electionEventId, invalidVerificationCardSetId,
							verificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardSetId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid verification card id throws.")
		void invalidVerificationCardId() {
			final String invalidVerificationCardId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentlVCCShare(NODE_ID, electionEventId, verificationCardSetId,
							invalidVerificationCardId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidVerificationCardId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentlVCCShare(NODE_ID, electionEventId, verificationCardSetId, verificationCardId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentVoteHash with")
	class ControlComponentVoteHash {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentVotesHash(NODE_ID, null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentVotesHash(NODE_ID, electionEventId, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentVotesHash(-1, electionEventId, ballotBoxId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentVotesHash(NODE_ID, invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid ballot box id throws.")
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentVotesHash(NODE_ID, electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentVotesHash(NODE_ID, electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentBallotBox with")
	class ControlComponentBallotBox {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentBallotBox(NODE_ID, null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentBallotBox(NODE_ID, electionEventId, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentBallotBox(-1, electionEventId, ballotBoxId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentBallotBox(NODE_ID, invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid ballot box id throws.")
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentBallotBox(NODE_ID, electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentBallotBox(NODE_ID, electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentShuffle with")
	class ControlComponentShuffle {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentShuffle(NODE_ID, null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentShuffle(NODE_ID, electionEventId, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentShuffle(-1, electionEventId, ballotBoxId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentShuffle(NODE_ID, invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid ballot box id throws.")
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentShuffle(NODE_ID, electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentShuffle(NODE_ID, electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("tallyComponentShuffle with")
	class TallyComponentShuffle {

		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.tallyComponentShuffle(null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.tallyComponentShuffle(electionEventId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.tallyComponentShuffle(invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid ballot box id throws.")
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.tallyComponentShuffle(electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.tallyComponentShuffle(electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("tallyComponentVotes with")
	class TallyComponentVotes {

		private static String electionEventId;
		private static String ballotBoxId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
			ballotBoxId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.tallyComponentVotes(null, ballotBoxId));
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.tallyComponentVotes(electionEventId, null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.tallyComponentVotes(invalidElectionEventId, ballotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("an invalid ballot box id throws.")
		void invalidBallotBoxId() {
			final String invalidBallotBoxId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.tallyComponentVotes(electionEventId, invalidBallotBoxId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidBallotBoxId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.tallyComponentVotes(electionEventId, ballotBoxId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentExtractedElectionEvent with")
	class controlComponentExtractedElectionEvent {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.controlComponentExtractedElectionEvent(NODE_ID, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentExtractedElectionEvent(-1, electionEventId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentExtractedElectionEvent(NODE_ID, invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentExtractedElectionEvent(NODE_ID, electionEventId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("controlComponentExtractedConfirmedVerificationCards with")
	class controlComponentExtractedConfirmedVerificationCards {

		private static final int NODE_ID = ControlComponentNode.ONE.id();
		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class,
					() -> ChannelSecurityContextData.controlComponentExtractedConfirmedVerificationCards(NODE_ID, null));
		}

		@Test
		@DisplayName("an invalid node id throws.")
		void invalidNodeId() {
			final int invalidNodeId = -1;

			final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
					() -> ChannelSecurityContextData.controlComponentExtractedConfirmedVerificationCards(-1, electionEventId));

			assertEquals(String.format(NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, invalidNodeId),
					Throwables.getRootCause(illegalArgumentException).getMessage());
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.controlComponentExtractedConfirmedVerificationCards(NODE_ID, invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.controlComponentExtractedConfirmedVerificationCards(NODE_ID, electionEventId));

			assertNotNull(hashable);
		}

	}

	@Nested
	@DisplayName("disputeResolverConfirmedVotes with")
	class disputeResolverConfirmedVotes {

		private static String electionEventId;

		@BeforeEach
		void setUp() {
			electionEventId = uuidGenerator.generate();
		}

		@Test
		@DisplayName("null values throws.")
		void nullValues() {
			assertThrows(NullPointerException.class, () -> ChannelSecurityContextData.disputeResolverConfirmedVotes(null));
		}

		@Test
		@DisplayName("an invalid election event id throws.")
		void invalidElectionEventId() {
			final String invalidElectionEventId = "invalid";

			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> ChannelSecurityContextData.disputeResolverConfirmedVotes(invalidElectionEventId));

			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: ^[0-9A-F]{32}$].",
							invalidElectionEventId), Throwables.getRootCause(failedValidationException).getMessage());
		}

		@Test
		@DisplayName("valid inputs does not throw.")
		void happyPath() {
			final Hashable hashable = assertDoesNotThrow(
					() -> ChannelSecurityContextData.disputeResolverConfirmedVotes(electionEventId));

			assertNotNull(hashable);
		}

	}
}
