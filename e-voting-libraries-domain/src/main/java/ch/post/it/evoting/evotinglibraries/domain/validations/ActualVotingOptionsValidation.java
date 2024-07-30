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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.ACTUAL_VOTING_OPTION_DELIMITER;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.ACTUAL_VOTING_OPTION_SPLIT_REGEX;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;

public class ActualVotingOptionsValidation {

	private ActualVotingOptionsValidation() {
		// Intentionally left blank.
	}

	public static String validate(final String actualVotingOption) {
		checkNotNull(actualVotingOption);

		final String[] identifications = actualVotingOption.split(ACTUAL_VOTING_OPTION_SPLIT_REGEX);
		checkArgument(identifications.length == 1 || identifications.length == 2 || identifications.length == 3,
				"The actual voting option should be either one, two or three identifications concatenated using %s.",
				ACTUAL_VOTING_OPTION_DELIMITER);
		Arrays.stream(identifications).forEach(Validations::validateXsToken);

		return actualVotingOption;
	}
}
