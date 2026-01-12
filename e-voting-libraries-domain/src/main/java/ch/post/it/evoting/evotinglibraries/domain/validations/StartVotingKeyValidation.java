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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.UsabilityBase32Alphabet;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;

public class StartVotingKeyValidation {

	private StartVotingKeyValidation() {
		// Intentionally left blank.
	}

	/**
	 * Validates that the input string is in {@link UsabilityBase32Alphabet} and has length
	 * {@value ch.post.it.evoting.evotinglibraries.domain.common.Constants#START_VOTING_KEY_LENGTH}.
	 *
	 * @param toValidate the string to validate. Must be non-null.
	 * @return the validated input string.
	 * @throws NullPointerException      if the input string is null.
	 * @throws FailedValidationException if the input string validation fails.
	 */
	public static String validate(final String toValidate) {
		checkNotNull(toValidate);

		final boolean hasSVKLength = toValidate.length() == Constants.START_VOTING_KEY_LENGTH;
		if (!hasSVKLength) {
			throw new FailedValidationException(
					String.format("The given string has not the expected Start Voting Key length. [string: %s].", toValidate));
		}

		final Alphabet usabilityBase32Alphabet = UsabilityBase32Alphabet.getInstance();
		final boolean isInAlphabet = toValidate.chars().allMatch(usabilityBase32Alphabet::contains);
		if (!isInAlphabet) {
			throw new FailedValidationException(
					String.format("The given string is not part of the Usability Base32 Alphabet. [string: %s].", toValidate));
		}

		return toValidate;
	}
}
