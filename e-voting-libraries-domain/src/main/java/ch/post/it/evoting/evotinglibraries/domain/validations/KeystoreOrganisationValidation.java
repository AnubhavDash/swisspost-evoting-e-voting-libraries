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

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.regex.Pattern;

public class KeystoreOrganisationValidation {

	private static final int LENGTH = 19;
	private static final String PREFIX = "DT";
	private static final Pattern PREFIX_PATTERN = Pattern.compile(PREFIX);

	private KeystoreOrganisationValidation() {
		// Intentionally left blank.
	}

	/**
	 * Validates that the provided keystore organisation matches the following format (DT_CT_YYYYMMDD_XYnm):
	 * <ul>
	 *     <li>prefix: the letters DT.</li>
	 *     <li>content: a valid seed as defined by {@link EncryptionParametersSeedValidation#validateSeed}.</li>
	 * </ul>
	 *
	 * @param keystoreOrganisation the keystore organisation to validate.
	 * @return the validated keystore organisation.
	 * @throws NullPointerException      if {@code keystoreOrganisation} is null.
	 * @throws FailedValidationException if {@code keystoreOrganisation} doesn't comply with the format.
	 */
	public static String validate(final String keystoreOrganisation) {
		checkNotNull(keystoreOrganisation);

		if (keystoreOrganisation.length() != LENGTH) {
			throw new FailedValidationException(
					String.format("The keystore organisation doesn't have the required length. [keystoreOrganisation: %s, requiredLength: %s]",
							keystoreOrganisation, LENGTH));
		}

		final String prefix = keystoreOrganisation.substring(0, 2);
		final boolean validDelimiter = keystoreOrganisation.charAt(2) == '_';

		if (!PREFIX_PATTERN.matcher(prefix).matches() || !validDelimiter) {
			throw new FailedValidationException(
					String.format("The keystore organisation doesn't have the required prefix. [keystoreOrganisation: %s, requiredPrefix: %s]",
							keystoreOrganisation, PREFIX));
		}

		final String content = keystoreOrganisation.substring(3);
		try {
			validateSeed(content);
		} catch (final FailedValidationException e) {
			throw new FailedValidationException(
					String.format("The keystore organisation doesn't comply with the required format. [keystoreOrganisation: %s]",
							keystoreOrganisation));
		}

		return keystoreOrganisation;
	}

}
