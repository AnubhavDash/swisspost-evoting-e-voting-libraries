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

import static ch.post.it.evoting.evotinglibraries.domain.validations.SemanticInformationValidation.validate;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Utility to create the semantic information of the different elements of the electoral model.
 */
public class SemanticInformationUtils {

	private static final String SEMANTIC_INFORMATION_DELIMITER = "|";
	private static final String WRITE_IN_POSITION_FORMAT = "WRITE_IN_POSITION-%d";
	private static final String EMPTY_POSITION_FORMAT = "EMPTY_CANDIDATE_POSITION-%d";

	private SemanticInformationUtils() {
		// Intentionally left blank.
	}

	/**
	 * Creates the semantic information of a list.
	 *
	 * @param isEmpty             true if the list is the empty list, false otherwise.
	 * @param listDescriptionInfo the list of {@code ListDescriptionInfo}. Must not be null.
	 * @param getListDescription  the function that returns the list description given a {@code ListDescriptionInfo}. Must not be null.
	 * @param <T>                 the class representing a {@code ListDescriptionInfo}.
	 * @return <ul>
	 * <li>if the list is the empty list: BLANK|list description</li>
	 * <li>otherwise: NON_BLANK|list description</li>
	 * </ul>
	 */
	public static <T> String getListSemanticInformation(final boolean isEmpty, final List<T> listDescriptionInfo,
			final Function<T, String> getListDescription) {
		checkNotNull(listDescriptionInfo);
		checkNotNull(getListDescription);

		final List<T> listDescriptionInfoCopy = listDescriptionInfo.stream()
				.map(Preconditions::checkNotNull)
				.toList();

		final VotingOptionType votingOptionType = isEmpty ? VotingOptionType.BLANK : VotingOptionType.NON_BLANK;

		return validate(join(votingOptionType, getDescription(listDescriptionInfoCopy, getListDescription)));
	}

	/**
	 * Creates the semantic information of a candidate.
	 *
	 * @param familyName  the candidate family name. Must be a valid non blank UTF8 string.
	 * @param firstName   the candidate first name. Must be a valid non blank UTF8 string.
	 * @param callName    the candidate call name. Must be a valid non blank UTF8 string.
	 * @param dateOfBirth the candidate date of birth. Must be a valid non blank UTF8 string.
	 * @return NON_BLANK|familyName|firstName|callName|dateOfBirth
	 */
	public static String getCandidateSemanticInformation(final String familyName, final String firstName, final String callName,
			final String dateOfBirth) {
		validateNonBlankUCS(familyName);
		validateNonBlankUCS(firstName);
		validateNonBlankUCS(callName);
		validateNonBlankUCS(dateOfBirth);

		return validate(join(VotingOptionType.NON_BLANK, familyName, firstName, callName, dateOfBirth));
	}

	/**
	 * Creates the semantic information of an empty position.
	 *
	 * @param positionNumber the empty position number. Must be positive.
	 * @return BLANK|EMPTY_CANDIDATE_POSITION-positionNumber
	 */
	public static String getEmptyPositionSemanticInformation(final int positionNumber) {
		checkArgument(positionNumber >= 0, "The empty position number must be positive.");

		return validate(join(VotingOptionType.BLANK, String.format(EMPTY_POSITION_FORMAT, positionNumber)));
	}

	/**
	 * Creates the semantic information of a write-in position.
	 *
	 * @param positionNumber the write-in position number. Must be positive.
	 * @return WRITE_IN|WRITE_IN_POSITION-positionNumber
	 */
	public static String getWriteInPositionSemanticInformation(final int positionNumber) {
		checkArgument(positionNumber >= 0, "The write-in position number must be positive.");

		return validate(join(VotingOptionType.WRITE_IN, String.format(WRITE_IN_POSITION_FORMAT, positionNumber)));
	}

	/**
	 * Creates the semantic information of an answer.
	 *
	 * @param isBlank            true if the answer is blank, false otherwise.
	 * @param ballotQuestionInfo the list of {@code BallotQuestionInfo}. Must not be null.
	 * @param getBallotQuestion  the function that returns the question description given a {@code BallotQuestionInfo}. Must not be null.
	 * @param answerInfo         the list of {@code AnswerInfo}. Must not be null.
	 * @param getAnswer          the function that returns the answer description given an {@code AnswerInfo}. Must not be null.
	 * @param <S>                the class representing a {@code BallotQuestionInfo}.
	 * @param <T>                the class representing an {@code AnswerInfo}.
	 * @return <ul>
	 * <li>if the answer is blank: BLANK|question description|answer description</li>
	 * <li>if the answer is non-blank: NON_BLANK|question description|answer description</li>
	 * </ul>
	 */
	public static <S, T> String getAnswerSemanticInformation(final Boolean isBlank, final List<S> ballotQuestionInfo,
			final Function<S, String> getBallotQuestion, final List<T> answerInfo, final Function<T, String> getAnswer) {
		checkNotNull(ballotQuestionInfo);
		checkNotNull(getBallotQuestion);
		checkNotNull(answerInfo);
		checkNotNull(getAnswer);

		final List<S> ballotQuestionInfoCopy = ballotQuestionInfo.stream()
				.map(Preconditions::checkNotNull)
				.toList();

		final List<T> answerInfoCopy = answerInfo.stream()
				.map(Preconditions::checkNotNull)
				.toList();

		final VotingOptionType votingOptionType = Boolean.TRUE.equals(isBlank) ? VotingOptionType.BLANK : VotingOptionType.NON_BLANK;

		return validate(join(votingOptionType, getDescription(ballotQuestionInfoCopy, getBallotQuestion), getDescription(answerInfoCopy, getAnswer)));
	}

	private static String join(final VotingOptionType votingOptionType, final String... additionalInformation) {
		final ArrayList<String> params = new ArrayList<>();
		params.add(votingOptionType.name());
		Collections.addAll(params, additionalInformation);

		return String.join(SEMANTIC_INFORMATION_DELIMITER, params);
	}

	private static <T> String getDescription(final List<T> descriptionInfo, final Function<T, String> getDescription) {
		return descriptionInfo.stream()
				.map(getDescription)
				.map(Validations::validateNonBlankUCS)
				.collect(Collectors.joining(SEMANTIC_INFORMATION_DELIMITER));
	}
}
