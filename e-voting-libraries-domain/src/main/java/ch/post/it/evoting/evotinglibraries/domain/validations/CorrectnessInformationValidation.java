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

import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_CANDIDATE_PREFIX;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_DELIMITER;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_LIST_PREFIX;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_SPLIT_REGEX;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;

public class CorrectnessInformationValidation {

	private CorrectnessInformationValidation() {
		// Intentionally left blank.
	}

	public static String validate(final String correctnessInformation) {
		checkNotNull(correctnessInformation);

		final String[] identifications = correctnessInformation.split(CORRECTNESS_INFORMATION_SPLIT_REGEX);

		checkArgument(identifications.length == 1 || identifications.length == 2,
				"The correctness information should be either one identification or one prefix and one identification concatenated using %s.",
				CORRECTNESS_INFORMATION_DELIMITER);
		if (identifications.length == 2) {
			final String prefix = identifications[0];
			checkArgument(prefix.equals(CORRECTNESS_INFORMATION_CANDIDATE_PREFIX) || prefix.equals(CORRECTNESS_INFORMATION_LIST_PREFIX),
					"The correctness information must have either %s or %s as prefix. [prefix: %s]", CORRECTNESS_INFORMATION_CANDIDATE_PREFIX,
					CORRECTNESS_INFORMATION_LIST_PREFIX, prefix);
		}
		Arrays.stream(identifications).forEach(Validations::validateXsToken);

		return correctnessInformation;
	}
}
