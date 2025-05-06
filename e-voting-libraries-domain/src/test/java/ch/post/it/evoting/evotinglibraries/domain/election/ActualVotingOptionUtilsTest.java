/*
 * (c) Copyright 2025 Swiss Post Ltd.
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

import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.ACTUAL_VOTING_OPTION_DELIMITER;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getAnswerActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getCandidateActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getEmptyPositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getListActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.getWriteInPositionActualVotingOption;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;

@DisplayName("Creating actual voting option")
class ActualVotingOptionUtilsTest {

	@Nested
	@DisplayName("for an answer with")
	class AnswerActualVotingOption {

		private String answerIdentifier;
		private String questionIdentifier;

		@BeforeEach
		void setUp() {
			answerIdentifier = UUID.randomUUID().toString();
			questionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrows() {
			assertThrows(NullPointerException.class, () -> getAnswerActualVotingOption(null, answerIdentifier));
			assertThrows(NullPointerException.class, () -> getAnswerActualVotingOption(questionIdentifier, null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String actualVotingOption = getAnswerActualVotingOption(questionIdentifier, answerIdentifier);

			final String expected = questionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + answerIdentifier;

			assertEquals(expected, actualVotingOption);
		}

	}

	@Nested
	@DisplayName("for a list with")
	class ListActualVotingOption {

		private String electionIdentifier;
		private String listIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
			listIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrows() {
			assertThrows(NullPointerException.class, () -> getListActualVotingOption(null, listIdentifier));
			assertThrows(NullPointerException.class, () -> getListActualVotingOption(electionIdentifier, null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String actualVotingOption = getListActualVotingOption(electionIdentifier, listIdentifier);

			final String expected = electionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + listIdentifier;

			assertEquals(expected, actualVotingOption);
		}

	}

	@Nested
	@DisplayName("for a candidate with")
	class CandidateActualVotingOption {

		private static final Random RANDOM = RandomFactory.createRandom();

		private String electionIdentifier;
		private String candidateIdentifier;
		private int candidateAccumulation;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
			candidateIdentifier = UUID.randomUUID().toString();
			candidateAccumulation = RANDOM.genRandomInteger(10);
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrows() {
			assertThrows(NullPointerException.class, () -> getCandidateActualVotingOption(null, candidateIdentifier, candidateAccumulation));
			assertThrows(NullPointerException.class, () -> getCandidateActualVotingOption(electionIdentifier, null, candidateAccumulation));
			assertThrows(IllegalArgumentException.class, () -> getCandidateActualVotingOption(electionIdentifier, candidateIdentifier, -1));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String actualVotingOption = getCandidateActualVotingOption(electionIdentifier, candidateIdentifier,
					candidateAccumulation);

			final String expected = electionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + candidateIdentifier + ACTUAL_VOTING_OPTION_DELIMITER
					+ candidateAccumulation;

			assertEquals(expected, actualVotingOption);
		}

	}

	@Nested
	@DisplayName("for an empty position with")
	class EmptyPositionActualVotingOption {

		private String electionIdentifier;
		private String emptyPositionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
			emptyPositionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrows() {
			assertThrows(NullPointerException.class, () -> getEmptyPositionActualVotingOption(null, emptyPositionIdentifier));
			assertThrows(NullPointerException.class, () -> getEmptyPositionActualVotingOption(electionIdentifier, null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String actualVotingOption = getEmptyPositionActualVotingOption(electionIdentifier, emptyPositionIdentifier);

			final String expected = electionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + emptyPositionIdentifier;

			assertEquals(expected, actualVotingOption);
		}

	}

	@Nested
	@DisplayName("for a write-in position with")
	class WriteInPositionActualVotingOption {

		private String electionIdentifier;
		private String writeInPositionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
			writeInPositionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrows() {
			assertThrows(NullPointerException.class, () -> getWriteInPositionActualVotingOption(null, writeInPositionIdentifier));
			assertThrows(NullPointerException.class, () -> getWriteInPositionActualVotingOption(electionIdentifier, null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String actualVotingOption = getWriteInPositionActualVotingOption(electionIdentifier, writeInPositionIdentifier);

			final String expected = electionIdentifier + ACTUAL_VOTING_OPTION_DELIMITER + writeInPositionIdentifier;

			assertEquals(expected, actualVotingOption);
		}

	}

}
