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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.EXTENDED_AUTHENTICATION_FACTORS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.evotinglibraries.domain.common.ExtendedAuthenticationFactor;

public class ExtendedAuthenticationFactorValidation {

	private ExtendedAuthenticationFactorValidation() {
		// Intentionally left blank.
	}

	/**
	 * Validates the provided extended authentication factor using the provided extended authentication factor length.
	 *
	 * @param extendedAuthenticationFactor       the extended authentication factor. Must be non-null and be a sequence of
	 *                                           {@code extendedAuthenticationFactorLength} digits.
	 * @param extendedAuthenticationFactorLength the extended authentication factor length. Must be part of the supported
	 *                                           {@code EXTENDED_AUTHENTICATION_FACTORS}.
	 * @return the validated extendedAuthenticationFactor.
	 * @throws NullPointerException      if the extended authentication factor is null.
	 * @throws IllegalArgumentException  if the extended authentication factor length is not part of the supported
	 *                                   {@code EXTENDED_AUTHENTICATION_FACTORS}.
	 * @throws FailedValidationException if the extended authentication factor is not a sequence of {@code extendedAuthenticationFactorLength}
	 *                                   digits.
	 */
	public static String validate(final String extendedAuthenticationFactor,
			final int extendedAuthenticationFactorLength) {
		checkNotNull(extendedAuthenticationFactor);
		checkArgument(EXTENDED_AUTHENTICATION_FACTORS.values().stream()
						.map(ExtendedAuthenticationFactor::length)
						.anyMatch(length -> length.equals(extendedAuthenticationFactorLength)),
				"Unsupported extended authentication factor length provided. [length: %s]", extendedAuthenticationFactorLength);

		if (extendedAuthenticationFactorLength == EXTENDED_AUTHENTICATION_FACTORS.get("eGovToken").length()) {
			if (!extendedAuthenticationFactor.matches(EXTENDED_AUTHENTICATION_FACTORS.get("eGovToken").regex())) {
				throw new FailedValidationException("The extended authentication factor must be an alphanumeric string of correct size.");
			}
		} else {
			if (!extendedAuthenticationFactor.matches(String.format("^\\d{%s}$", extendedAuthenticationFactorLength))) {
				throw new FailedValidationException("The extended authentication factor must be a digit of correct size.");
			}
		}

		return extendedAuthenticationFactor;
	}
}
