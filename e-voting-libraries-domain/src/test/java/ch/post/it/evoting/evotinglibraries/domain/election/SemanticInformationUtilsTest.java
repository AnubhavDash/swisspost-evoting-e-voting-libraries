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

import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getAnswerSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getCandidateSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getEmptyPositionSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getListSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformationUtils.getWriteInPositionSemanticInformation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

class SemanticInformationUtilsTest {

	private final static ImmutableList<String> DESCRIPTION_INFO = ImmutableList.of(
			"(DE)Description",
			"(FR)Description",
			"(IT)Description",
			"(RM)Description"
	);

	@Nested
	class GetListInformationTest {
		@Test
		void getListInformationWithNullInputs() {
			assertThrows(NullPointerException.class, () -> getListSemanticInformation(false, (ImmutableList<String>) null, String::toUpperCase));
			assertThrows(NullPointerException.class, () -> getListSemanticInformation(false, DESCRIPTION_INFO, null));
		}

		@Test
		void getNonBlankListInformationWithValidInput() {
			final String result = getListSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase);

			assertEquals("NON_BLANK|(DE)DESCRIPTION|(FR)DESCRIPTION|(IT)DESCRIPTION|(RM)DESCRIPTION", result);
		}

		@Test
		void getBlankListInformationWithValidInput() {
			final String result = getListSemanticInformation(true, DESCRIPTION_INFO, String::toUpperCase);

			assertEquals("BLANK|(DE)DESCRIPTION|(FR)DESCRIPTION|(IT)DESCRIPTION|(RM)DESCRIPTION", result);
		}
	}

	@Nested
	class GetCandidateInformationTest {
		@Test
		void getCandidateInformationWithNullInputs() {
			assertThrows(NullPointerException.class, () -> getCandidateSemanticInformation(null, "John", "JJ", "1965-02-02"));
			assertThrows(NullPointerException.class, () -> getCandidateSemanticInformation("First", null, "JJ", "1965-02-02"));
			assertThrows(NullPointerException.class, () -> getCandidateSemanticInformation("First", "John", null, "1965-02-02"));
			assertThrows(NullPointerException.class, () -> getCandidateSemanticInformation("First", "John", "JJ", null));
		}

		@Test
		void getCandidateInformationWithValidInput() {
			final String result = getCandidateSemanticInformation("First", "John", "JJ", "1965-02-02");

			assertEquals("NON_BLANK|First|John|JJ|1965-02-02", result);
		}
	}

	@Nested
	class GetBlankCandidatePositionInformationTest {
		@Test
		void getBlankCandidatePositionInformationWithNegativePosition() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> getEmptyPositionSemanticInformation(-1));

			assertEquals("The empty position number must be positive.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		void getBlankCandidatePositionInformationWithValidInput() {
			final String result = getEmptyPositionSemanticInformation(1);

			assertEquals("BLANK|EMPTY_CANDIDATE_POSITION-1", result);
		}
	}

	@Nested
	class GetWriteInPositionInformationTest {
		@Test
		void getWriteInPositionInformationWithNegativePosition() {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> getWriteInPositionSemanticInformation(-1));

			assertEquals("The write-in position number must be positive.", Throwables.getRootCause(exception).getMessage());
		}

		@Test
		void getWriteInPositionInformationWithValidInput() {
			final String result = getWriteInPositionSemanticInformation(1);

			assertEquals("WRITE_IN|WRITE_IN_POSITION-1", result);
		}
	}

	@Nested
	class GetAnswerInformationTest {
		@Test
		void getAnswerInformationWithNullInput() {
			assertThrows(NullPointerException.class,
					() -> getAnswerSemanticInformation(false, (ImmutableList<String>) null, String::toUpperCase, DESCRIPTION_INFO,
							String::toLowerCase));
			assertThrows(NullPointerException.class,
					() -> getAnswerSemanticInformation(false, DESCRIPTION_INFO, null, DESCRIPTION_INFO, String::toLowerCase));
			assertThrows(NullPointerException.class,
					() -> getAnswerSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase, (ImmutableList<String>) null,
							String::toLowerCase));
			assertThrows(NullPointerException.class,
					() -> getAnswerSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO, null));
		}

		@Test
		void getNonBlankAnswerInformationWithValidInput() {
			final String result = getAnswerSemanticInformation(false, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO, String::toLowerCase);

			assertEquals(
					"NON_BLANK|(DE)DESCRIPTION|(FR)DESCRIPTION|(IT)DESCRIPTION|(RM)DESCRIPTION|(de)description|(fr)description|(it)description|(rm)description",
					result);
		}

		@Test
		void getBlankAnswerInformationWithValidInput() {
			final String result = getAnswerSemanticInformation(true, DESCRIPTION_INFO, String::toUpperCase, DESCRIPTION_INFO, String::toLowerCase);

			assertEquals(
					"BLANK|(DE)DESCRIPTION|(FR)DESCRIPTION|(IT)DESCRIPTION|(RM)DESCRIPTION|(de)description|(fr)description|(it)description|(rm)description",
					result);
		}
	}
}
