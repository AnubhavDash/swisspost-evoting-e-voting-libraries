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

import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonValue;
import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Represents an actual voting option v<sub>i</sub>, defined as the concatenation of multiple identifiers as follows:
 * <ul>
 *     <li>Answer: question identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} answer identifier</li>
 *     <li>Lists: election identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} list identifier</li>
 *     <li>Candidates: election identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} candidate identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} candidate accumulation</li>
 *     <li>Blank candidate position: election identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} blank candidate position identifier</li>
 *     <li>Write-in position: election identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} write-in position identifier</li>
 *     <li>Abstention position: presentation group identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} abstention position identifier</li>
 * </ul>
 * All identifiers must be valid xml xs:token strings. The candidate accumulation must be a non-negative integer converted to a string.
 */
public record ActualVotingOption(@JsonValue
								 String value) implements HashableString {

	static final String ACTUAL_VOTING_OPTION_DELIMITER = "|";
	private static final String ACTUAL_VOTING_OPTION_SPLIT_REGEX = "\\" + ACTUAL_VOTING_OPTION_DELIMITER;

	/**
	 * @throws NullPointerException      if the actual voting option is null.
	 * @throws IllegalArgumentException  if
	 *                                   <ul>
	 *                                       <li>the actual voting option is not a combination of either 2 or 3 strings using the delimiter
	 *                                       {@value ActualVotingOption#ACTUAL_VOTING_OPTION_DELIMITER}.</li>
	 *                                       <li>the candidate accumulation is a negative integer converted to a string</li>
	 *                                   </ul>
	 * @throws FailedValidationException if the combined strings are not valid xml xs:token strings.
	 * @throws NumberFormatException     if the candidate accumulation is not an integer converted to a String.
	 */
	public ActualVotingOption {
		checkNotNull(value);

		final String[] identifications = value.split(ACTUAL_VOTING_OPTION_SPLIT_REGEX, -1);
		checkArgument(identifications.length == 2 || identifications.length == 3,
				"The actual voting option should be either two or three identifications concatenated using %s.",
				ACTUAL_VOTING_OPTION_DELIMITER);
		Arrays.stream(identifications).forEach(Validations::validateXsToken);
		if (identifications.length == 3) {
			final int candidateAccumulation = Integer.parseInt(identifications[2]);
			checkArgument(candidateAccumulation >= 0, "The candidate accumulation must be a non-negative integer converted to a string.");
		}
	}

	/**
	 * @return the first identifier of the actual voting option. By construction an actual voting option has always at least two identifiers.
	 */
	public String getFirstIdentifier() {
		return value.split(ACTUAL_VOTING_OPTION_SPLIT_REGEX, -1)[0];
	}

	/**
	 * @return the second identifier of the actual voting option. By construction an actual voting option has always at least two identifiers.
	 */
	public String getSecondIdentifier() {
		return value.split(ACTUAL_VOTING_OPTION_SPLIT_REGEX, -1)[1];
	}

	/**
	 * Creates the actual voting option of an answer.
	 *
	 * @param questionIdentifier the question identifier. Must be non-null.
	 * @param answerIdentifier   the answer identifier. Must be non-null.
	 * @return question identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} answer identifier
	 * @throws NullPointerException if any parameter is null.
	 */
	public static ActualVotingOption getAnswerActualVotingOption(final String questionIdentifier, final String answerIdentifier) {
		return join(questionIdentifier, answerIdentifier);
	}

	/**
	 * Creates the actual voting option of a list.
	 *
	 * @param electionIdentifier the election identifier. Must be non-null.
	 * @param listIdentifier     the list identifier. Must be non-null.
	 * @return election identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} list identifier
	 * @throws NullPointerException if any parameter is null.
	 */
	public static ActualVotingOption getListActualVotingOption(final String electionIdentifier, final String listIdentifier) {
		return join(electionIdentifier, listIdentifier);
	}

	/**
	 * Creates the actual voting option of a candidate.
	 *
	 * @param electionIdentifier    the election identifier. Must be non-null.
	 * @param candidateIdentifier   the candidate identifier. Must be non-null.
	 * @param candidateAccumulation the candidate accumulation. Must be non-negative.
	 * @return election identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} candidate identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} candidate
	 * accumulation
	 * @throws NullPointerException if any parameter is null.
	 */
	public static ActualVotingOption getCandidateActualVotingOption(final String electionIdentifier, final String candidateIdentifier,
			final int candidateAccumulation) {
		checkArgument(candidateAccumulation >= 0, "The candidate accumulation must be a non-negative integer.");

		return join(electionIdentifier, candidateIdentifier, integerToString(candidateAccumulation));
	}

	/**
	 * Creates the actual voting option of a blank candidate position.
	 *
	 * @param electionIdentifier               the election identifier. Must be non-null.
	 * @param blankCandidatePositionIdentifier the blank candidate position identifier. Must be non-null.
	 * @return election identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} blank candidate position identifier
	 * @throws NullPointerException if any parameter is null.
	 */
	public static ActualVotingOption getBlankCandidatePositionActualVotingOption(final String electionIdentifier,
			final String blankCandidatePositionIdentifier) {
		return join(electionIdentifier, blankCandidatePositionIdentifier);
	}

	/**
	 * Creates the actual voting option of a write-in position.
	 *
	 * @param electionIdentifier        the election identifier. Must be non-null.
	 * @param writeInPositionIdentifier the write-in position identifier. Must be non-null.
	 * @return election identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} write-in position identifier
	 * @throws NullPointerException if any parameter is null.
	 */
	public static ActualVotingOption getWriteInPositionActualVotingOption(final String electionIdentifier, final String writeInPositionIdentifier) {
		return join(electionIdentifier, writeInPositionIdentifier);
	}

	/**
	 * Creates the actual voting option of an abstention position.
	 *
	 * @param presentationGroupIdentifier  the presentation group identifier. Must be non-null.
	 * @param abstentionPositionIdentifier the abstention position identifier. Must be non-null.
	 * @return presentation group identifier {@value ACTUAL_VOTING_OPTION_DELIMITER} abstention position identifier
	 * @throws NullPointerException if any parameter is null.
	 */
	public static ActualVotingOption getAbstentionPositionActualVotingOption(final String presentationGroupIdentifier,
			final String abstentionPositionIdentifier) {
		return join(presentationGroupIdentifier, abstentionPositionIdentifier);
	}

	private static ActualVotingOption join(final String... elements) {
		Arrays.stream(checkNotNull(elements)).forEach(Preconditions::checkNotNull);
		return new ActualVotingOption(String.join(ACTUAL_VOTING_OPTION_DELIMITER, elements));
	}

	@Override
	public String toHashableForm() {
		return value;
	}
}
