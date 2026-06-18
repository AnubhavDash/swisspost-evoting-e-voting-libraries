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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonValue;

import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Represents a voting option's correctness information &#964;<sub>i</sub>, defined as follows:
 * <ul>
 *     <li>Answer: question identifier</li>
 *     <li>List: {@value CORRECTNESS_INFORMATION_LIST_PREFIX} {@value CORRECTNESS_INFORMATION_DELIMITER} election identifier</li>
 *     <li>Candidate: {@value CORRECTNESS_INFORMATION_CANDIDATE_PREFIX} {@value CORRECTNESS_INFORMATION_DELIMITER} election identifier</li>
 * </ul>
 * All identifiers must be valid xml xs:token strings.
 */
public record CorrectnessInformation(@JsonValue
									 String value) implements HashableString {

	static final String CORRECTNESS_INFORMATION_DELIMITER = "|";
	static final String CORRECTNESS_INFORMATION_LIST_PREFIX = "L";
	static final String CORRECTNESS_INFORMATION_CANDIDATE_PREFIX = "C";
	private static final String CORRECTNESS_INFORMATION_SPLIT_REGEX = "\\" + CORRECTNESS_INFORMATION_DELIMITER;

	/**
	 * @throws NullPointerException      if the correctness information is null.
	 * @throws IllegalArgumentException  if the correctness information is a combination of more than two strings, or it has an invalid prefix.
	 * @throws FailedValidationException if the combined strings are not valid xml xs:token strings.
	 */
	public CorrectnessInformation {
		checkNotNull(value);

		final String[] identifications = value.split(CORRECTNESS_INFORMATION_SPLIT_REGEX, -1);

		checkArgument(identifications.length == 1 || identifications.length == 2,
				"The correctness information should be either one identification or one prefix and one identification concatenated using %s.",
				CORRECTNESS_INFORMATION_DELIMITER);
		if (identifications.length == 2) {
			final String prefix = identifications[0];
			checkArgument(prefix.equals(CORRECTNESS_INFORMATION_LIST_PREFIX) || prefix.equals(CORRECTNESS_INFORMATION_CANDIDATE_PREFIX),
					"The correctness information must have either %s or %s as prefix. [prefix: %s]", CORRECTNESS_INFORMATION_LIST_PREFIX,
					CORRECTNESS_INFORMATION_CANDIDATE_PREFIX, prefix);
		}
		Arrays.stream(identifications).forEach(Validations::validateXsToken);
	}

	/**
	 * Creates the correctness information of an answer.
	 *
	 * @param questionIdentifier the question identifier. Must be non-null.
	 * @return question identifier
	 * @throws NullPointerException if {@code questionIdentifier} is null.
	 */
	public static CorrectnessInformation getAnswerCorrectnessInformation(final String questionIdentifier) {
		checkNotNull(questionIdentifier);

		return new CorrectnessInformation(questionIdentifier);
	}

	/**
	 * Creates the correctness information of a list.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @return {@value CORRECTNESS_INFORMATION_LIST_PREFIX} {@value CORRECTNESS_INFORMATION_DELIMITER} election identifier
	 * @throws NullPointerException if {@code electionIdentifier} is null.
	 */
	public static CorrectnessInformation getListCorrectnessInformation(final String electionIdentifier) {
		checkNotNull(electionIdentifier);

		return join(CORRECTNESS_INFORMATION_LIST_PREFIX, electionIdentifier);
	}

	/**
	 * Creates the correctness information of a candidate.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @return {@value CORRECTNESS_INFORMATION_CANDIDATE_PREFIX} {@value CORRECTNESS_INFORMATION_DELIMITER} election identifier
	 * @throws NullPointerException if {@code electionIdentifier} is null.
	 */
	public static CorrectnessInformation getCandidateCorrectnessInformation(final String electionIdentifier) {
		checkNotNull(electionIdentifier);

		return join(CORRECTNESS_INFORMATION_CANDIDATE_PREFIX, electionIdentifier);
	}

	/**
	 * Creates the correctness information of a blank candidate position.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @return {@value CORRECTNESS_INFORMATION_CANDIDATE_PREFIX} {@value CORRECTNESS_INFORMATION_DELIMITER} election identifier
	 * @throws NullPointerException if {@code electionIdentifier} is null.
	 */
	public static CorrectnessInformation getBlankCandidatePositionCorrectnessInformation(final String electionIdentifier) {
		return getCandidateCorrectnessInformation(electionIdentifier);
	}

	/**
	 * Creates the correctness information of a write-in position.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @return {@value CORRECTNESS_INFORMATION_CANDIDATE_PREFIX} {@value CORRECTNESS_INFORMATION_DELIMITER} election identifier
	 * @throws NullPointerException if {@code electionIdentifier} is null.
	 */
	public static CorrectnessInformation getWriteInPositionCorrectnessInformation(final String electionIdentifier) {
		return getCandidateCorrectnessInformation(electionIdentifier);
	}

	private static CorrectnessInformation join(final String prefix, final String electionIdentifier) {
		return new CorrectnessInformation(String.join(CORRECTNESS_INFORMATION_DELIMITER, prefix, electionIdentifier));
	}

	@Override
	public String toHashableForm() {
		return value;
	}
}
