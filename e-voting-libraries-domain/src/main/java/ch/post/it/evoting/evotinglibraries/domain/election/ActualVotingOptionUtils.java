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

import static ch.post.it.evoting.evotinglibraries.domain.validations.ActualVotingOptionsValidation.validate;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Utility to create the actual voting options of the different elements of the electoral model.
 */
@SuppressWarnings("JavaExistingMethodCanBeUsed")
public class ActualVotingOptionUtils {

	public static final String ACTUAL_VOTING_OPTION_DELIMITER = "|";
	public static final String ACTUAL_VOTING_OPTION_SPLIT_REGEX = "\\" + ACTUAL_VOTING_OPTION_DELIMITER;

	private ActualVotingOptionUtils() {
		// Intentionally left blank.
	}

	/**
	 * Creates the actual voting option of an answer.
	 *
	 * @param questionIdentifier the question identifier. Must be non-null.
	 * @param answerIdentifier   the answer identifier. Must be non-null.
	 * @return questionIdentifier|answerIdentifier
	 * @throws NullPointerException if any parameter is null.
	 */
	public static String getAnswerActualVotingOption(final String questionIdentifier, final String answerIdentifier) {
		checkNotNull(questionIdentifier);
		checkNotNull(answerIdentifier);

		return validate(join(questionIdentifier, answerIdentifier));
	}

	/**
	 * Creates the actual voting option of a list.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @param listIdentifier     the list identifier. Must be non-null.
	 * @return electionIdentifier|listIdentifier
	 * @throws NullPointerException if any parameter is null.
	 */
	public static String getListActualVotingOption(final String electionIdentifier, final String listIdentifier) {
		checkNotNull(electionIdentifier);
		checkNotNull(listIdentifier);

		return validate(join(electionIdentifier, listIdentifier));
	}

	/**
	 * Creates the actual voting option of a candidate.
	 *
	 * @param electionIdentifier    the election identifier. Must be non-null.
	 * @param candidateIdentifier   the candidate identifier. Must be non-null.
	 * @param candidateAccumulation the candidate accumulation. Must be non-null.
	 * @return electionIdentifier|candidateIdentifier|candidateAccumulation
	 * @throws NullPointerException if any parameter is null.
	 */
	public static String getCandidateActualVotingOption(final String electionIdentifier, final String candidateIdentifier,
			final int candidateAccumulation) {

		checkNotNull(electionIdentifier);
		checkNotNull(candidateIdentifier);
		checkArgument(candidateAccumulation >= 0);

		return validate(join(electionIdentifier, candidateIdentifier, String.valueOf(candidateAccumulation)));
	}

	/**
	 * Creates the actual voting option of an empty position.
	 *
	 * @param electionIdentifier      the election identifier. Must be non-null.
	 * @param emptyPositionIdentifier the empty position identifier. Must be non-null.
	 * @return electionIdentifier|emptyPositionIdentifier
	 * @throws NullPointerException if any parameter is null.
	 */
	public static String getEmptyPositionActualVotingOption(final String electionIdentifier, final String emptyPositionIdentifier) {
		checkNotNull(electionIdentifier);
		checkNotNull(emptyPositionIdentifier);

		return validate(join(electionIdentifier, emptyPositionIdentifier));
	}

	/**
	 * Creates the actual voting option of a write-in position.
	 *
	 * @param electionIdentifier        the election identifier. Must be non-null.
	 * @param writeInPositionIdentifier the write-in position identifier. Must be non-null.
	 * @return electionIdentifier|writeInPositionIdentifier
	 * @throws NullPointerException if any parameter is null.
	 */
	public static String getWriteInPositionActualVotingOption(final String electionIdentifier, final String writeInPositionIdentifier) {
		checkNotNull(electionIdentifier);
		checkNotNull(writeInPositionIdentifier);

		return validate(join(electionIdentifier, writeInPositionIdentifier));
	}

	private static String join(final String... elements) {
		return String.join(ACTUAL_VOTING_OPTION_DELIMITER, elements);
	}

}
