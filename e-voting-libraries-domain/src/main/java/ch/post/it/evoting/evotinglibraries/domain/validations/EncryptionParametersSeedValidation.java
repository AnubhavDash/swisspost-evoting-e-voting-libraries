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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.regex.Pattern;

public class EncryptionParametersSeedValidation {

	private static final Pattern prefixPattern = Pattern.compile("^[A-Z]{2}$");
	private static final Pattern suffixPattern = Pattern.compile("^(?:TT|TP|PP)(0[1-9]|[1-9]\\d)$");

	private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("uuuuMMdd")
			.withResolverStyle(ResolverStyle.STRICT)
			.localizedBy(Locale.ENGLISH);

	private EncryptionParametersSeedValidation() {
		// Intentionally left blank.
	}

	/**
	 * Validates that the provided seed matches the following format (CT_YYYYMMDD_XYnm):
	 * <ul>
	 *     <li>prefix CT: any combination of two capital characters (A-Z).</li>
	 *     <li>date YYYYMMDD: a valid election event date.</li>
	 *     <li>suffix XYnm: TT or TP or PP followed by a sequence number (nm) between 01 and 99.</li>
	 * </ul>
	 *
	 * @param seed the seed to validate.
	 * @return the validated seed.
	 * @throws NullPointerException      if {@code seed} is null.
	 * @throws FailedValidationException if {@code seed} doesn't comply with the format.
	 */
	public static String validateSeed(final String seed) {
		checkNotNull(seed);

		if (seed.length() != 16) {
			throw new FailedValidationException(String.format("The seed doesn't comply with the required format. [seed: %s]", seed));
		}

		final String prefix = seed.substring(0, 2);
		final String date = seed.substring(3, 11);
		final String suffix = seed.substring(12);

		final boolean validDelimiter = seed.charAt(2) == '_' && seed.charAt(11) == '_';

		boolean isValidDate;
		try {
			LocalDate.parse(date, dateTimeFormatter);
			isValidDate = true;
		} catch (final DateTimeParseException e) {
			isValidDate = false;
		}

		if (!prefixPattern.matcher(prefix).matches() || !validDelimiter || !isValidDate || !suffixPattern.matcher(suffix).matches()) {
			throw new FailedValidationException(String.format("The seed doesn't comply with the required format. [seed: %s]", seed));
		}

		return seed;
	}

}
