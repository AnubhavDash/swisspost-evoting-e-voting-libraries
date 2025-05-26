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

import static ch.post.it.evoting.evotinglibraries.domain.validations.CorrectnessInformationValidation.validate;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Utility to create the correctness information of the different elements of the electoral model.
 */
public class CorrectnessInformationUtils {

	public static final String CORRECTNESS_INFORMATION_DELIMITER = "|";
	public static final String CORRECTNESS_INFORMATION_LIST_PREFIX = "L";
	public static final String CORRECTNESS_INFORMATION_CANDIDATE_PREFIX = "C";
	public static final String CORRECTNESS_INFORMATION_SPLIT_REGEX = "\\" + CORRECTNESS_INFORMATION_DELIMITER;

	private CorrectnessInformationUtils() {
		// Intentionally left blank.
	}

	/**
	 * Creates the correctness information of an answer.
	 *
	 * @param questionIdentifier the question identifier. Must be non-null.
	 * @return questionIdentifier
	 * @throws NullPointerException if {@code electionIdentifier} is null.
	 */
	public static String getAnswerCorrectnessInformation(final String questionIdentifier) {
		checkNotNull(questionIdentifier);

		return validate(questionIdentifier);
	}

	/**
	 * Creates the correctness information of a list.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @return L|electionIdentifier
	 * @throws NullPointerException if {@code electionIdentifier} is null.
	 */
	public static String getListCorrectnessInformation(final String electionIdentifier) {
		checkNotNull(electionIdentifier);

		return validate(join(CORRECTNESS_INFORMATION_LIST_PREFIX, electionIdentifier));
	}

	/**
	 * Creates the correctness information of a candidate.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @return C|electionIdentifier
	 * @throws NullPointerException if {@code electionIdentifier} is null.
	 */
	public static String getCandidateCorrectnessInformation(final String electionIdentifier) {
		checkNotNull(electionIdentifier);

		return validate(join(CORRECTNESS_INFORMATION_CANDIDATE_PREFIX, electionIdentifier));
	}

	/**
	 * Creates the correctness information of an empty position.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @return C|electionIdentifier
	 * @throws NullPointerException if {@code electionIdentifier} is null.
	 */
	public static String getEmptyPositionCorrectnessInformation(final String electionIdentifier) {
		checkNotNull(electionIdentifier);

		return validate(join(CORRECTNESS_INFORMATION_CANDIDATE_PREFIX, electionIdentifier));
	}

	/**
	 * Creates the correctness information of a write-in position.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @return C|electionIdentifier
	 * @throws NullPointerException if {@code electionIdentifier} is null.
	 */
	public static String getWriteInPositionCorrectnessInformation(final String electionIdentifier) {
		checkNotNull(electionIdentifier);

		return validate(join(CORRECTNESS_INFORMATION_CANDIDATE_PREFIX, electionIdentifier));
	}

	private static String join(final String prefix, final String electionIdentifier) {
		return String.join(CORRECTNESS_INFORMATION_DELIMITER, prefix, electionIdentifier);
	}

}
