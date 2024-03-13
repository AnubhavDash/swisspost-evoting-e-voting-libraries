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
}
