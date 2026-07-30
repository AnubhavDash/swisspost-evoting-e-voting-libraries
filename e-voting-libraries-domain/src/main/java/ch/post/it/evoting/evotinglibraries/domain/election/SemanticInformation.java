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

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonValue;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Represents a voting option's semantic information &#963;<sub>i</sub>, defined as follows:
 * <ul>
 *     <li>Non-blank answer: {@link VotingOptionType#NON_BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} question (de, fr, it, rm) {@value SEMANTIC_INFORMATION_DELIMITER} answer (de, fr, it, rm)</li>
 *     <li>Blank answer: {@link VotingOptionType#BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} question (de, fr, it, rm) {@value SEMANTIC_INFORMATION_DELIMITER} answer (de, fr, it, rm)</li>
 *     <li>Non-blank list: {@link VotingOptionType#NON_BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} list description (de, fr, it, rm)</li>
 *     <li>Blank list: {@link VotingOptionType#BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} list description (de, fr, it, rm)</li>
 *     <li>Candidate: <{@link VotingOptionType#NON_BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} family name {@value SEMANTIC_INFORMATION_DELIMITER} call name {@value SEMANTIC_INFORMATION_DELIMITER} date/year of birth></li>
 *     <li>Blank candidate position: {@link VotingOptionType#BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} {@value EMPTY_CANDIDATE_POSITION}[position number]</li>
 *     <li>Write-in position: {@link VotingOptionType#WRITE_IN} {@value SEMANTIC_INFORMATION_DELIMITER} {@value WRITE_IN_POSITION}[position number]</li>
 *     <li>Abstention position: {@link VotingOptionType#ABSTENTION} {@value SEMANTIC_INFORMATION_DELIMITER} {@value PRESENTATION_GROUP_POSITION}[position number] {@value SEMANTIC_INFORMATION_DELIMITER} {@value ABSTENTION_POSITION}[position number]</li>
 * </ul>
 * The result of the concatenation must be a valid non-blank UTF8 string. The position number must be a non-negative integer converted to a string.
 */
public record SemanticInformation(@JsonValue
								  String value) implements HashableString {

	static final String SEMANTIC_INFORMATION_DELIMITER = "|";
	static final String EMPTY_CANDIDATE_POSITION = "EMPTY_CANDIDATE_POSITION-";
	static final String WRITE_IN_POSITION = "WRITE_IN_POSITION-";
	static final String PRESENTATION_GROUP_POSITION = "PRESENTATION_GROUP_POSITION-";
	static final String ABSTENTION_POSITION = "ABSTENTION_POSITION-";

	private static final String SEMANTIC_INFORMATION_SPLIT_REGEX = "\\" + SEMANTIC_INFORMATION_DELIMITER;
	private static final String POSITION_REGEX = "^%s\\d+$";
	private static final String EMPTY_CANDIDATE_POSITION_REGEX = String.format(POSITION_REGEX, EMPTY_CANDIDATE_POSITION);
	private static final String WRITE_IN_POSITION_REGEX = String.format(POSITION_REGEX, WRITE_IN_POSITION);
	private static final String PRESENTATION_GROUP_POSITION_REGEX = String.format(POSITION_REGEX, PRESENTATION_GROUP_POSITION);
	private static final String ABSTENTION_POSITION_REGEX = String.format(POSITION_REGEX, ABSTENTION_POSITION);

	/**
	 * @throws NullPointerException      if the semantic information is null.
	 * @throws FailedValidationException if the semantic information is not a valid non-blank UTF8 string.
	 * @throws IllegalArgumentException  if
	 *                                   <ul>
	 *                                       <li>the semantic information does not contain at least two strings concatenated using {@value SEMANTIC_INFORMATION_DELIMITER}.</li>
	 *                                       <li>the semantic information has an invalid prefix.</li>
	 *                                       <li>the semantic information does not conform to any of the expected formats.</li>
	 *                                       <li>the semantic information of a blank candidate position does not contain {@value EMPTY_CANDIDATE_POSITION} followed by a non-negative integer.</li>
	 *                                       <li>the semantic information of a write-in position does not contain {@value WRITE_IN_POSITION} followed by a non-negative integer.</li>
	 *                                   </ul>
	 */
	public SemanticInformation {
		validateNonBlankUCS(value);

		final String[] information = value.split(SEMANTIC_INFORMATION_SPLIT_REGEX, -1);
		checkArgument(information.length >= 2, "The semantic information should be at least 2 strings concatenated using %s.",
				SEMANTIC_INFORMATION_DELIMITER);
		final boolean isValidPrefix = Arrays.stream(VotingOptionType.values())
				.map(VotingOptionType::name)
				.anyMatch(information[0]::equals);
		checkArgument(isValidPrefix, "The semantic information prefix is not valid. [semanticInformation: %s]", value);
		Arrays.stream(information).forEach(Validations::validateNonBlankUCS);

		validateSemanticInformationFormat(value, information);
	}

	/**
	 * Checks if the semantic information starts with the given voting option type. By construction semantic information has a
	 * {@link VotingOptionType} prefix.
	 *
	 * @param votingOptionType the {@link VotingOptionType}. Must be non-null.
	 * @return true if it starts with the given voting option type, false otherwise.
	 */
	public boolean startsWith(final VotingOptionType votingOptionType) {
		checkNotNull(votingOptionType);
		return value.startsWith(votingOptionType.name());
	}

	/**
	 * @return the presentation group position number if the semantic information corresponds to an abstention position, -1 otherwise.
	 */
	public int getPresentationGroupPositionNumber() {
		final String[] information = value.split(SEMANTIC_INFORMATION_SPLIT_REGEX, -1);

		return information[1].matches(PRESENTATION_GROUP_POSITION_REGEX) ?
				Integer.parseInt(information[1].split(PRESENTATION_GROUP_POSITION, -1)[1]) :
				-1;
	}

	/**
	 * Creates the semantic information of an answer.
	 *
	 * @param isBlank            true if the answer is blank, false otherwise.
	 * @param ballotQuestionInfo the list of {@code BallotQuestionInfo}. Must be non-null.
	 * @param getBallotQuestion  the function that returns the question description given a {@code BallotQuestionInfo}. Must be non-null.
	 * @param answerInfo         the list of {@code AnswerInfo}. Must be non-null.
	 * @param getAnswer          the function that returns the answer description given an {@code AnswerInfo}. Must be non-null.
	 * @param <S>                the class representing a {@code BallotQuestionInfo}.
	 * @param <T>                the class representing an {@code AnswerInfo}.
	 * @return <ul>
	 * <li>if the answer is blank: {@link VotingOptionType#BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} question (de, fr, it, rm)
	 * {@value SEMANTIC_INFORMATION_DELIMITER} answer (de, fr, it, rm)</li>
	 * <li>if the answer is non-blank: {@link VotingOptionType#NON_BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} question (de, fr, it, rm)
	 * {@value SEMANTIC_INFORMATION_DELIMITER} answer (de, fr, it, rm)</li>
	 * </ul>
	 */
	public static <S, T> SemanticInformation getAnswerSemanticInformation(final boolean isBlank, final ImmutableList<S> ballotQuestionInfo,
			final Function<S, String> getBallotQuestion, final ImmutableList<T> answerInfo, final Function<T, String> getAnswer) {
		checkNotNull(ballotQuestionInfo);
		checkNotNull(getBallotQuestion);
		checkNotNull(answerInfo);
		checkNotNull(getAnswer);

		final VotingOptionType votingOptionType = isBlank ? VotingOptionType.BLANK : VotingOptionType.NON_BLANK;

		return join(votingOptionType, getDescription(ballotQuestionInfo, getBallotQuestion), getDescription(answerInfo, getAnswer));
	}

	/**
	 * Creates the semantic information of a list.
	 *
	 * @param isEmpty             true if the list is the empty list, false otherwise.
	 * @param listDescriptionInfo the list of {@code ListDescriptionInfo}. Must be non-null.
	 * @param getListDescription  the function that returns the list description given a {@code ListDescriptionInfo}. Must be non-null.
	 * @param <T>                 the class representing a {@code ListDescriptionInfo}.
	 * @return <ul>
	 * <li>if the list is non-blank: {@link VotingOptionType#NON_BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} list description (de, fr, it, rm)</li>
	 * <li>if the list is blank: {@link VotingOptionType#BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} list description (de, fr, it, rm)</li>
	 * </ul>
	 */
	public static <T> SemanticInformation getListSemanticInformation(final boolean isEmpty, final ImmutableList<T> listDescriptionInfo,
			final Function<T, String> getListDescription) {
		checkNotNull(listDescriptionInfo);
		checkNotNull(getListDescription);

		final VotingOptionType votingOptionType = isEmpty ? VotingOptionType.BLANK : VotingOptionType.NON_BLANK;

		return join(votingOptionType, getDescription(listDescriptionInfo, getListDescription));
	}

	/**
	 * Creates the semantic information of a candidate.
	 *
	 * @param familyName      the candidate family name. Must be a valid non blank UTF8 string.
	 * @param callName        the candidate call name. Must be a valid non blank UTF8 string.
	 * @param dateYearOfBirth the candidate date/year of birth. Must be a valid non blank UTF8 string.
	 * @return {@link VotingOptionType#NON_BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} family name {@value SEMANTIC_INFORMATION_DELIMITER} call
	 * name {@value SEMANTIC_INFORMATION_DELIMITER} date/year of birth
	 */
	public static SemanticInformation getCandidateSemanticInformation(final String familyName, final String callName,
			final String dateYearOfBirth) {
		validateNonBlankUCS(familyName);
		validateNonBlankUCS(callName);
		validateNonBlankUCS(dateYearOfBirth);

		return join(VotingOptionType.NON_BLANK, familyName, callName, dateYearOfBirth);
	}

	/**
	 * Creates the semantic information of a blank candidate position.
	 *
	 * @param positionNumber the empty position number. Must be non-negative.
	 * @return {@link VotingOptionType#BLANK} {@value SEMANTIC_INFORMATION_DELIMITER} {@value EMPTY_CANDIDATE_POSITION}[position number]
	 */
	public static SemanticInformation getBlankCandidatePositionSemanticInformation(final int positionNumber) {
		checkArgument(positionNumber >= 0, "The blank candidate position number must be non-negative.");

		return join(VotingOptionType.BLANK, EMPTY_CANDIDATE_POSITION + positionNumber);
	}

	/**
	 * Creates the semantic information of a write-in position.
	 *
	 * @param positionNumber the write-in position number. Must be non-negative.
	 * @return {@link VotingOptionType#WRITE_IN} {@value SEMANTIC_INFORMATION_DELIMITER} {@value WRITE_IN_POSITION}[position number]
	 */
	public static SemanticInformation getWriteInPositionSemanticInformation(final int positionNumber) {
		checkArgument(positionNumber >= 0, "The write-in position number must be non-negative.");

		return join(VotingOptionType.WRITE_IN, WRITE_IN_POSITION + positionNumber);
	}

	/**
	 * Creates the semantic information of an abstention position.
	 *
	 * @param presentationGroupPosition the presentation group position number. Must be non-negative.
	 * @param abstentionPosition        the abstention position number. Must be non-negative.
	 * @return {@link VotingOptionType#ABSTENTION} {@value SEMANTIC_INFORMATION_DELIMITER} {@value PRESENTATION_GROUP_POSITION}[position number]
	 * {@value SEMANTIC_INFORMATION_DELIMITER} {@value ABSTENTION_POSITION}[position number]
	 */
	public static SemanticInformation getAbstentionPositionSemanticInformation(final int presentationGroupPosition, final int abstentionPosition) {
		checkArgument(presentationGroupPosition >= 0, "The presentation group position number must be non-negative.");
		checkArgument(abstentionPosition >= 0, "The abstention position number must be non-negative.");

		return join(VotingOptionType.ABSTENTION, PRESENTATION_GROUP_POSITION + presentationGroupPosition, ABSTENTION_POSITION + abstentionPosition);
	}

	private static SemanticInformation join(final VotingOptionType votingOptionType, final String... additionalInformation) {
		final ArrayList<String> params = new ArrayList<>();
		params.add(votingOptionType.name());
		Collections.addAll(params, additionalInformation);

		return new SemanticInformation(String.join(SEMANTIC_INFORMATION_DELIMITER, params));
	}

	private static <T> String getDescription(final ImmutableList<T> descriptionInfo, final Function<T, String> getDescription) {
		return descriptionInfo.stream()
				.map(getDescription)
				.map(Validations::validateNonBlankUCS)
				.collect(Collectors.joining(SEMANTIC_INFORMATION_DELIMITER));
	}

	private void validateSemanticInformationFormat(final String value, final String[] information) {
		final VotingOptionType prefix = VotingOptionType.valueOf(information[0]);

		final int answerInformationLength = 9; // prefix + question (de, fr, it, rm) + answer (de, fr, it, rm)
		final boolean isNonBlankAnswer = prefix == VotingOptionType.NON_BLANK && information.length == answerInformationLength;
		final boolean isBlankAnswer = prefix == VotingOptionType.BLANK && information.length == answerInformationLength;

		final int listInformationLength = 5; // prefix + list description (de, fr, it, rm)
		final boolean isNonBlankList = prefix == VotingOptionType.NON_BLANK && information.length == listInformationLength;
		final boolean isBlankList = prefix == VotingOptionType.BLANK && information.length == listInformationLength;

		final int candidateInformationLength = 4; // prefix + family name + call name + date of birth
		final boolean isCandidate = prefix == VotingOptionType.NON_BLANK && information.length == candidateInformationLength;

		final int blankAndWriteInInformationLength = 2; // prefix + blank/write-in position number
		final boolean isBlankPosition = prefix == VotingOptionType.BLANK && information.length == blankAndWriteInInformationLength;
		final boolean isWriteInPosition = prefix == VotingOptionType.WRITE_IN && information.length == blankAndWriteInInformationLength;

		final int abstentionInformationLength = 3; // prefix + presentation group position + abstention position
		final boolean isAbstention = prefix == VotingOptionType.ABSTENTION && information.length == abstentionInformationLength;

		checkArgument(isNonBlankAnswer || isBlankAnswer || isNonBlankList || isBlankList || isCandidate || isBlankPosition || isWriteInPosition
						|| isAbstention,
				"The semantic information does not conform to any of the expected formats. [semanticInformation: %s]", value);

		if (isBlankPosition) {
			checkArgument(information[1].matches(EMPTY_CANDIDATE_POSITION_REGEX),
					"The semantic information of a blank candidate position should be in the format %s%s%s[position number].",
					VotingOptionType.BLANK, SEMANTIC_INFORMATION_DELIMITER, EMPTY_CANDIDATE_POSITION);
		}
		if (isWriteInPosition) {
			checkArgument(information[1].matches(WRITE_IN_POSITION_REGEX),
					"The semantic information of a write-in position should be in the format %s%s%s[position number].",
					VotingOptionType.WRITE_IN, SEMANTIC_INFORMATION_DELIMITER, WRITE_IN_POSITION);
		}
		if (isAbstention) {
			checkArgument(information[1].matches(PRESENTATION_GROUP_POSITION_REGEX) && information[2].matches(ABSTENTION_POSITION_REGEX),
					"The semantic information of an abstention position should be in the format %s%s%s[position number]%s%s[position number].",
					VotingOptionType.ABSTENTION, SEMANTIC_INFORMATION_DELIMITER, PRESENTATION_GROUP_POSITION, SEMANTIC_INFORMATION_DELIMITER,
					ABSTENTION_POSITION);
		}
	}

	@Override
	public String toHashableForm() {
		return value;
	}
}
