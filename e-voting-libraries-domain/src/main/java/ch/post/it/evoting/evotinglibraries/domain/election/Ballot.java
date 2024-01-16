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

import static ch.post.it.evoting.evotinglibraries.domain.election.BallotValidations.checkNotNullAndNotEmpty;
import static ch.post.it.evoting.evotinglibraries.domain.election.BallotValidations.checkQuestionsSizeOfListsAndCandidatesContest;
import static ch.post.it.evoting.evotinglibraries.domain.election.Contest.ELECTIONS_TEMPLATE;
import static ch.post.it.evoting.evotinglibraries.domain.election.Contest.VOTES_TEMPLATE;
import static ch.post.it.evoting.evotinglibraries.domain.election.ElectionAttributesAliasConstants.ALIAS_CANDIDATES;
import static ch.post.it.evoting.evotinglibraries.domain.election.ElectionAttributesAliasConstants.ALIAS_JOIN_DELIMITER;
import static ch.post.it.evoting.evotinglibraries.domain.election.ElectionAttributesAliasConstants.ALIAS_SPLIT_REGEX;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCSWithPrefix;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import com.google.common.collect.MoreCollectors;

/**
 * Encapsulates the information contained within a ballot.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Ballot(String id,
					 String defaultTitle,
					 String defaultDescription,
					 String alias,
					 String status,
					 Identifier electionEvent,
					 List<Contest> contests) {

	@JsonIgnore
	public static final String PREFIX = "ballot_";
	@JsonIgnore
	public static final int MINIMUM_NUMBER_OF_CONTESTS = 1;
	@JsonIgnore
	public static final int MAXIMUM_NUMBER_OF_CONTESTS = 50;
	@JsonIgnore
	public static final String CORRECTNESS_INFORMATION_LIST_PREFIX = "L";
	@JsonIgnore
	public static final String CORRECTNESS_INFORMATION_CANDIDATE_PREFIX = "C";

	public Ballot {
		validateUUID(id);
		validateNonBlankUCSWithPrefix(defaultTitle, PREFIX);
		validateNonBlankUCSWithPrefix(defaultDescription, PREFIX);
		validateXsToken(alias);
		validateXsToken(status);
		checkNotNull(electionEvent);
		checkNotNull(contests);
		contests.forEach(Preconditions::checkNotNull);

		checkArgument(!contests.isEmpty(), "The ballot must contain at least one contest. [ballotId: %s]", id);
		checkArgument(hasNoDuplicates(contests.stream().map(Contest::id).toList()),
				"The ballot must not contain any duplicate contest id. [ballotId: %s]", id);
		checkArgument(hasNoDuplicates(contests.stream().map(Contest::alias).toList()),
				"The ballot must not contain any duplicate contest alias. [ballotId: %s]", id);
		checkArgument(MINIMUM_NUMBER_OF_CONTESTS <= contests.size() && contests.size() <= MAXIMUM_NUMBER_OF_CONTESTS,
				"There must be at least %s contests and at most %s contests. [numberOfContests: %s, ballotId: %s]", MINIMUM_NUMBER_OF_CONTESTS,
				MAXIMUM_NUMBER_OF_CONTESTS, contests.size(), id);
	}

	/**
	 * Returns the actual voting options - the identifiers of the voting options - for this ballot. We order the identifiers of the voting options by
	 * two levels: First, by how the corresponding questions are displayed on the voter portal and second, by how the voting options appear in the
	 * {@link ElectionAttributes} object of each contest.
	 *
	 * @return the actual voting options.
	 * @throws IllegalArgumentException if the ballot contains an unsupported {@link Contest} template. Supported templates are
	 *                                  <ul>
	 *                                      <li>{@value Contest#ELECTIONS_TEMPLATE}</li>
	 *                                      <li>{@value Contest#VOTES_TEMPLATE}</li>
	 *                                  </ul>
	 */
	@JsonIgnore
	public List<String> getActualVotingOptions() {
		final Map<Contest, List<ElectionOption>> contestToOrderedElectionOptions = this.contests.stream()
				.collect(Collectors.toMap(Function.identity(), this::getOrderedElectionOptionsFromContest));

		return contests.stream()
				.flatMap(contest -> contestToOrderedElectionOptions.get(contest).stream()
						.map(electionOption -> getAttributeAlias(electionOption.getAttribute(), contest.attributes())))
				.toList();
	}

	/**
	 * Returns the semantic information for this ballot. We order the semantic information by two levels: First, by how the corresponding questions
	 * are displayed on the voter portal and second, by how the voting options appear in the {@link ElectionAttributes} object of each contest.
	 *
	 * @return the semantic information.
	 * @throws IllegalArgumentException if the ballot contains an unsupported {@link Contest} template. Supported templates are
	 *                                  <ul>
	 *                                      <li>{@value Contest#ELECTIONS_TEMPLATE}</li>
	 *                                      <li>{@value Contest#VOTES_TEMPLATE}</li>
	 *                                  </ul>
	 */
	@JsonIgnore
	public List<String> getSemanticInformation() {
		return getOrderedElectionOptions().stream()
				.map(ElectionOption::getSemantics)
				.toList();
	}

	/**
	 * Returns the correctness information for this ballot. We order the correctness information by two levels: First, by how the corresponding
	 * questions are displayed on the voter portal and second, by how the voting options appear in the {@link ElectionAttributes} object of each
	 * contest.
	 *
	 * @return the correctness information.
	 * @throws IllegalArgumentException if the ballot contains an unsupported {@link Contest} template. Supported templates are
	 *                                  <ul>
	 *                                      <li>{@value Contest#ELECTIONS_TEMPLATE}</li>
	 *                                      <li>{@value Contest#VOTES_TEMPLATE}</li>
	 *                                  </ul>
	 */
	@JsonIgnore
	public List<String> getCorrectnessInformation() {
		final Map<Contest, List<ElectionOption>> contestToOrderedElectionOptions = this.contests.stream()
				.collect(Collectors.toMap(Function.identity(), this::getOrderedElectionOptionsFromContest));

		return contests.stream()
				.flatMap(contest -> contestToOrderedElectionOptions.get(contest).stream()
						.map(electionOption -> getCorrectnessInformation(electionOption.getAttribute(), contest)))
				.toList();
	}

	/**
	 * Returns the ordered {@link ElectionOption}s for this ballot. We order the election options by two levels: First, by how the corresponding
	 * questions of each contest are displayed on the voter portal and second, by how the voting options appear in the {@link ElectionAttributes}
	 * object of each contest.
	 *
	 * @throws IllegalArgumentException if the ballot contains an unsupported {@link Contest} template. Supported templates are
	 *                                  <ul>
	 *                                      <li>{@value Contest#ELECTIONS_TEMPLATE}</li>
	 *                                      <li>{@value Contest#VOTES_TEMPLATE}</li>
	 *                                  </ul>
	 */
	@JsonIgnore
	public List<ElectionOption> getOrderedElectionOptions() {

		return this.contests.stream()
				.map(this::getOrderedElectionOptionsFromContest)
				.flatMap(Collection::stream)
				.toList();
	}

	/**
	 * Returns the attribute's alias (which corresponds to the identifier of the actual voting option) for a given attribute id
	 *
	 * @param attributeId        the attribute id.
	 * @param electionAttributes the attributes list to look into.
	 */
	@VisibleForTesting
	static String getAttributeAlias(final String attributeId, final List<ElectionAttributes> electionAttributes) {

		return electionAttributes.stream()
				.filter(electionAttribute -> attributeId.equals(electionAttribute.getId()))
				.map(ElectionAttributes::getAlias)
				.collect(MoreCollectors.onlyElement());
	}

	private List<ElectionOption> getOrderedElectionOptionsFromContest(final Contest contest) {
		final String contestId = contest.id();
		final String template = contest.template();
		final List<Question> questions = contest.questions();
		final List<ElectionAttributes> electionAttributes = contest.attributes();
		final List<ElectionOption> electionOptions = contest.options();

		checkNotNullAndNotEmpty(questions, "questions", contestId);
		checkNotNullAndNotEmpty(electionAttributes, "election attributes", contestId);
		checkNotNullAndNotEmpty(electionOptions, "election options", contestId);

		return switch (template) {
			case VOTES_TEMPLATE -> getOrderedElectionOptionsFromOptionsTemplateContest(electionAttributes, electionOptions);
			case ELECTIONS_TEMPLATE ->
					getOrderedElectionOptionsFromListsAndCandidatesTemplateContest(questions, electionAttributes, electionOptions, contestId);
			default -> throw new IllegalArgumentException(
					String.format("Contests with template \"%s\" are not supported. [contestId: %s]", template, contest.id()));
		};
	}

	private List<ElectionOption> getOrderedElectionOptionsFromOptionsTemplateContest(final List<ElectionAttributes> electionAttributes,
			final List<ElectionOption> electionOptions) {

		return electionAttributes.stream()
				.filter(ElectionAttributes::isCorrectness)
				.map(ElectionAttributes::getId)
				.map(correctnessId -> getOrderedElectionOptions(correctnessId, electionAttributes, electionOptions))
				.flatMap(Collection::stream)
				.toList();
	}

	private List<ElectionOption> getOrderedElectionOptionsFromListsAndCandidatesTemplateContest(final List<Question> questions,
			final List<ElectionAttributes> electionAttributes, final List<ElectionOption> electionOptions, final String contestId) {

		checkQuestionsSizeOfListsAndCandidatesContest(contestId, questions);

		if (Contest.isSwappingOfQuestionsNeeded(questions, electionAttributes)) {
			Collections.swap(questions, 0, 1);
		}

		return questions.stream()
				.map(Question::attribute)
				.map(correctnessId -> getOrderedElectionOptions(correctnessId, electionAttributes, electionOptions))
				.flatMap(Collection::stream)
				.toList();
	}

	/**
	 * Returns the ordered list of {@link ElectionOption}s given the {@code correctnessId}, the list of {@link ElectionAttributes} and the list of
	 * {@link ElectionOption}s of the {@link Contest}. We order the election options by their relative order in the {@link ElectionAttributes} list.
	 * The ordered list of {@link ElectionOption}s is computed as follows:
	 * <ul>
	 *     <li>List the related election attributes ids, ie list of election attributes ids whose field related contains the input value correctnessId.</li>
	 *     <li>List the options that have the corresponding election attributes id.</li>
	 * </ul>
	 *
	 * @param correctnessId      the correctness id to filter the related election attributes ids. Must be non-null.
	 * @param electionAttributes the list of {@link ElectionAttributes} of the {@link Contest}. Must be non-null.
	 * @param electionOptions    the list {@link ElectionOption} of the {@link Contest}. Must be non-null.
	 * @return the ordered list of {@link ElectionOption}s.
	 * @throws NullPointerException if any of the inputs is null.
	 */
	private static List<ElectionOption> getOrderedElectionOptions(final String correctnessId, final List<ElectionAttributes> electionAttributes,
			final List<ElectionOption> electionOptions) {
		checkNotNull(correctnessId);
		checkNotNull(electionAttributes);
		checkNotNull(electionOptions);

		return electionAttributes.stream()
				.filter(electionAttribute -> electionAttribute.getRelated() != null && electionAttribute.getRelated().contains(correctnessId))
				.map(ElectionAttributes::getId)
				.map(electionAttributesId -> electionOptions.stream()
						.filter(electionOption -> electionAttributesId.equals(electionOption.getAttribute()))
						.toList())
				.flatMap(Collection::stream)
				.toList();
	}

	/**
	 * @param attributeId the attribute id.
	 * @param contest     the {@link Contest}.
	 * @return the correctness information of the {@link ElectionAttributes} depending on the {@link Contest} template.
	 */
	private static String getCorrectnessInformation(final String attributeId, final Contest contest) {
		final ElectionAttributes attribute = contest.attributes().stream()
				.filter(electionAttribute -> attributeId.equals(electionAttribute.getId()))
				.collect(MoreCollectors.onlyElement());
		final String template = contest.template();

		return switch (template) {
			case VOTES_TEMPLATE -> getCorrectnessInformationOptions(attribute);
			case ELECTIONS_TEMPLATE -> getCorrectnessInformationListAndCandidates(contest.attributes(), attribute);
			default -> throw new IllegalArgumentException(
					String.format("Contests with template \"%s\" are not supported. [contestId: %s]", template, contest.id()));
		};
	}

	/**
	 * Returns the correctness information given an {@link ElectionAttributes} of a {@link Contest} with template {@value Contest#VOTES_TEMPLATE}. The
	 * correctness information of an answer of a referendum-style question is as follows:
	 * <ul>
	 *     <li>for every answer: question identifier</li>
	 * </ul>
	 * <p>The question identifier is extracted from the alias of the {@link ElectionAttributes}.</p>
	 *
	 * @param attribute the given {@link ElectionAttributes}. Must be non-null.
	 * @return the correctness information of an answer of a referendum-style question.
	 */
	private static String getCorrectnessInformationOptions(final ElectionAttributes attribute) {
		checkNotNull(attribute);

		final String questionIdentifier = attribute.getAlias().split(ALIAS_SPLIT_REGEX)[0];

		return questionIdentifier;
	}

	/**
	 * Returns the correctness information given an {@link ElectionAttributes} of a {@link Contest} with template {@value Contest#ELECTIONS_TEMPLATE}.
	 * The correctness information of a list, candidate, empty or write-in position in an election is as follows:
	 * <ul>
	 *     <li>for a candidate, empty or write-in position: C|election identifier</li>
	 *     <li>for a list: L|election identifier</li>
	 * </ul>
	 * <p>The election identifier is extracted from the alias of the {@link ElectionAttributes}.</p>
	 * <p>If the attribute id of the {@link ElectionAttributes} with alias {@value ElectionAttributesAliasConstants#ALIAS_CANDIDATES} is in the
	 * related list of the given attribute then it is a candidate, otherwise it is a list.</p>
	 *
	 * @param attributes the list of {@link ElectionAttributes} of the {@link Contest}. Must be non-null.
	 * @param attribute  the given {@link ElectionAttributes}. Must be non-null.
	 * @return the correctness information of a list, candidate, empty or write-in position in an election.
	 */
	private static String getCorrectnessInformationListAndCandidates(final List<ElectionAttributes> attributes, final ElectionAttributes attribute) {
		checkNotNull(attributes);
		checkNotNull(attribute);

		final String electionIdentifier = attribute.getAlias().split(ALIAS_SPLIT_REGEX)[0];

		final String candidatesAttributeId = attributes.stream()
				.parallel()
				.filter(electionAttribute -> ALIAS_CANDIDATES.equals(electionAttribute.getAlias()))
				.collect(MoreCollectors.onlyElement())
				.getId();
		final boolean isCandidateAttribute = attribute.getRelated().contains(candidatesAttributeId);
		final String prefix = isCandidateAttribute ? CORRECTNESS_INFORMATION_CANDIDATE_PREFIX : CORRECTNESS_INFORMATION_LIST_PREFIX;

		return String.join(ALIAS_JOIN_DELIMITER, prefix, electionIdentifier);
	}

}
