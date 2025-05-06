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

import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_CANDIDATE_PREFIX;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_DELIMITER;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_LIST_PREFIX;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getAnswerCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getCandidateCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getEmptyPositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getListCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.getWriteInPositionCorrectnessInformation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Creating correctness information")
class CorrectnessInformationUtilsTest {

	@Nested
	@DisplayName("for an answer with")
	class AnswerCorrectnessInformation {

		private String questionIdentifier;

		@BeforeEach
		void setUp() {
			questionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getAnswerCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String correctnessInformation = getAnswerCorrectnessInformation(questionIdentifier);

			assertEquals(questionIdentifier, correctnessInformation);
		}

	}

	@Nested
	@DisplayName("for a list with")
	class ListCorrectnessInformation {

		private String electionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getListCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String correctnessInformation = getListCorrectnessInformation(electionIdentifier);

			final String expected = CORRECTNESS_INFORMATION_LIST_PREFIX + CORRECTNESS_INFORMATION_DELIMITER + electionIdentifier;

			assertEquals(expected, correctnessInformation);
		}

	}

	@Nested
	@DisplayName("for a candidate with")
	class CandidateCorrectnessInformation {

		private String electionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getCandidateCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String correctnessInformation = getCandidateCorrectnessInformation(electionIdentifier);

			final String expected = CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + CORRECTNESS_INFORMATION_DELIMITER + electionIdentifier;

			assertEquals(expected, correctnessInformation);
		}

	}

	@Nested
	@DisplayName("for an empty position with")
	class EmptyPositionCorrectnessInformation {

		private String electionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getEmptyPositionCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String correctnessInformation = getEmptyPositionCorrectnessInformation(electionIdentifier);

			final String expected = CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + CORRECTNESS_INFORMATION_DELIMITER + electionIdentifier;

			assertEquals(expected, correctnessInformation);
		}

	}

	@Nested
	@DisplayName("for a write-in position with")
	class WriteInPositionCorrectnessInformation {

		private String electionIdentifier;

		@BeforeEach
		void setUp() {
			electionIdentifier = UUID.randomUUID().toString();
		}

		@Test
		@DisplayName("invalid parameters throws")
		void invalidParametersThrow() {
			assertThrows(NullPointerException.class, () -> getWriteInPositionCorrectnessInformation(null));
		}

		@Test
		@DisplayName("valid parameters returns expected value")
		void validParametersReturnsExpectedValue() {
			final String correctnessInformation = getWriteInPositionCorrectnessInformation(electionIdentifier);

			final String expected = CORRECTNESS_INFORMATION_CANDIDATE_PREFIX + CORRECTNESS_INFORMATION_DELIMITER + electionIdentifier;

			assertEquals(expected, correctnessInformation);
		}

	}

}
