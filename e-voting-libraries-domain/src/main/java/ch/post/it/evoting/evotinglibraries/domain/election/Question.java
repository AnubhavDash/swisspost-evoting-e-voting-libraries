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

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Preconditions;

import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Question(
		String id,
		Integer max,
		Integer min,
		Integer accumulation,
		boolean writeIn,
		List<String> blankAttributes,
		List<String> writeInAttributes,
		String attribute,
		List<List<String>> fusions,
		String questionNumber,
		boolean variantBallot,
		String ballotIdentification,
		String electionGroupIdentification,
		PrimarySecondaryType primarySecondaryType,
		List<String> implicitlyEligibleCandidateIdentifications,
		List<String> implicitlyDiscreetCandidateIdentifications) {

	@JsonIgnore
	public static final int QUESTION_MAX_VALUE_LOWER_BOUND = 1;
	@JsonIgnore
	public static final int QUESTION_MAX_VALUE_UPPER_BOUND = 120;
	@JsonIgnore
	public static final int QUESTION_NUMBER_MAX_LENGTH = 15;

	public Question {
		validateUUID(id);
		checkNotNull(max);
		checkNotNull(min);
		checkNotNull(accumulation);
		blankAttributes = checkNotNull(blankAttributes).stream().map(Validations::validateUUID).toList();
		writeInAttributes = checkNotNull(writeInAttributes).stream().map(Validations::validateUUID).toList();
		validateUUID(attribute);
		fusions = checkNotNull(fusions).stream().map(Preconditions::checkNotNull).map(List::copyOf).toList();
		validateXsToken(questionNumber);
		validateXsToken(ballotIdentification);
		electionGroupIdentification = checkNotNull(electionGroupIdentification).isEmpty() ? "" : validateXsToken(electionGroupIdentification);
		checkNotNull(primarySecondaryType);
		implicitlyEligibleCandidateIdentifications = checkNotNull(implicitlyEligibleCandidateIdentifications).stream()
				.map(Validations::validateUUID)
				.toList();
		implicitlyDiscreetCandidateIdentifications = checkNotNull(implicitlyDiscreetCandidateIdentifications).stream()
				.map(Validations::validateUUID)
				.toList();

		checkArgument(min.compareTo(0) == 0 || min.compareTo(1) == 0, "The min must be either 0 or 1. [min: %s, questionId: %s]", min, id);
		checkArgument(max.compareTo(QUESTION_MAX_VALUE_LOWER_BOUND) >= 0 && max.compareTo(QUESTION_MAX_VALUE_UPPER_BOUND) <= 0,
				"The max must be in the range [%s, %s]. [max: %s, questionId: %s]", QUESTION_MAX_VALUE_LOWER_BOUND, QUESTION_MAX_VALUE_UPPER_BOUND,
				max,
				id);
		checkArgument(min.compareTo(max) <= 0, "The min must be smaller or equal to the max. [min: %s, max: %s, questionId: %s]", min, max, id);

		checkArgument(accumulation.compareTo(0) > 0 && accumulation.compareTo(4) < 0,
				"The accumulation must be either 1, 2 or 3. [accumulation: %s, questionId: %s]", accumulation, id);

		checkArgument(hasNoDuplicates(blankAttributes), "The blank attributes must be unique. [questionId: %s]", id);
		checkArgument(!blankAttributes.isEmpty(), "There must be at least one blank attribute. [questionId: %s]", id);

		checkArgument(hasNoDuplicates(writeInAttributes), "The write-in attributes must be unique. [questionId: %s]", id);
		final boolean atLeastOneWriteInAttribute = !writeInAttributes.isEmpty();
		checkArgument(writeIn == atLeastOneWriteInAttribute,
				"If write-ins are allowed there must be at least one write-in attribute, otherwise there must be none. [writeIn: %s, writeInAttributes: %s, questionId: %s]",
				writeIn, writeInAttributes, id);

		checkArgument(questionNumber.length() <= QUESTION_NUMBER_MAX_LENGTH,
				"The question number must contain at most %s characters. [questionId: %s]", QUESTION_NUMBER_MAX_LENGTH, id);

		checkArgument(PrimarySecondaryType.SECONDARY.equals(primarySecondaryType) || implicitlyEligibleCandidateIdentifications.isEmpty(),
				"For non secondary questions, the list of implicitly eligible candidates must be empty.");
		checkArgument(PrimarySecondaryType.SECONDARY.equals(primarySecondaryType) || implicitlyDiscreetCandidateIdentifications.isEmpty(),
				"For non secondary questions, the list of implicitly discreet candidates must be empty.");

		final List<String> implicitlyEligibleCandidates = List.copyOf(implicitlyEligibleCandidateIdentifications);
		checkArgument(implicitlyDiscreetCandidateIdentifications.stream().noneMatch(implicitlyEligibleCandidates::contains),
				"A candidate cannot be both implicitly eligible and implicitly discreet.");
	}

	@JsonGetter("max")
	public String getMax() {
		return String.valueOf(max);
	}

	@JsonGetter("min")
	public String getMin() {
		return String.valueOf(min);
	}

	@JsonGetter("accumulation")
	public String getAccumulation() {
		return String.valueOf(accumulation);
	}

	@Override
	public List<List<String>> fusions() {
		return fusions.stream().map(List::copyOf).toList();
	}
}
