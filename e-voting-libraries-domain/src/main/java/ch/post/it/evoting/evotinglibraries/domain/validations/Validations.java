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

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.regex.Pattern;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;

public final class Validations {

	private static final String BASE16_ALPHABET = "0-9A-F";
	private static final String UUID_REGEX = String.format("^[%s]{%d}$", BASE16_ALPHABET, ID_LENGTH);
	private static final Pattern UUID_PATTERN = Pattern.compile(UUID_REGEX);
	private static final String BLANK_ALPHABET =
			"\\u0009-\\u000D\\u001C-\\u0020\\u00A0\\u1680\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F\\u3000\\uFEFF";
	private static final Pattern BLANK_PATTERN = Pattern.compile(String.format("[%s]*", BLANK_ALPHABET));

	private Validations() {
		// Intentionally left blank.
	}

	/**
	 * Checks the input has no duplicates.
	 *
	 * @param toValidate the {@link GroupVector} to validate. Must be non-null.
	 * @return true if the input does not have duplicates, false otherwise.
	 * @throws NullPointerException if the {@link GroupVector} is null.
	 */
	public static boolean hasNoDuplicates(final GroupVector<?, ?> toValidate) {
		checkNotNull(toValidate);

		return hasNoDuplicatedElement(toValidate);
	}

	/**
	 * Checks the input has no duplicates.
	 *
	 * @param toValidate the {@link ImmutableList} to validate. Must be non-null.
	 * @return true if the input does not have duplicates, false otherwise.
	 * @throws NullPointerException if the {@link ImmutableList} is null.
	 */
	public static boolean hasNoDuplicates(final ImmutableList<?> toValidate) {
		checkNotNull(toValidate);

		return hasNoDuplicatedElement(toValidate.asList());
	}

	private static boolean hasNoDuplicatedElement(final Collection<?> toValidate) {
		return new HashSet<>(toValidate).size() == toValidate.size();
	}

	/**
	 * Validates that the input string is in Base16 alphabet ({@value BASE16_ALPHABET}) and has length
	 * {@value ch.post.it.evoting.evotinglibraries.domain.common.Constants#ID_LENGTH}.
	 * <p>
	 * The validation requires uppercase input and does not follow RFC-4122.
	 * </p>
	 *
	 * @param toValidate the string to validate. Must be non-null.
	 * @return the validated input string.
	 * @throws NullPointerException      if the string is null.
	 * @throws FailedValidationException if the string validation fails.
	 */
	public static String validateUUID(final String toValidate) {
		checkNotNull(toValidate);
		return validateInAlphabet(toValidate, UUID_PATTERN);
	}

	/**
	 * Validates that the input string is a valid Base64 encoded string following <a
	 * href="https://www.rfc-editor.org/rfc/inline-errata/rfc4648.html">RFC-4648</a>.
	 * <ul>
	 * <li>The Base64 alphabet includes A-Z, a-z, 0-9, +, and /.</li>
	 * <li>The input must be padded with = characters if necessary to make the total length of the Base64 encoded string a multiple of 4.</li>
	 * <li>The length of the Base64 encoded string must be a multiple of 4 characters.</li>
	 * </ul>
	 *
	 * @param toValidate the string to validate. Must be non-null.
	 * @return the validated input string.
	 * @throws NullPointerException      if the string is null.
	 * @throws FailedValidationException if the string validation fails.
	 */
	public static String validateBase64Encoded(final String toValidate) {
		checkNotNull(toValidate);

		try {
			BaseEncodingFactory.createBase64().base64Decode(toValidate);
		} catch (final IllegalArgumentException _) {
			throw new FailedValidationException(
					String.format("The given string is not a valid Base64 encoded string. [string: %s].", toValidate));
		}
		return toValidate;
	}

	/**
	 * Validates that the input string is a valid non-blank UTF8 string.
	 * <p>
	 * A string is blank if it is empty or if it contains only characters of the blank alphabet ({@value BLANK_ALPHABET}). This alphabet is the union of
	 * the characters considered as whitespace by Java and by ECMAScript, so that this validation gives the same result as the one of the voting
	 * client.
	 * </p>
	 *
	 * @param toValidate the string to validate. Must be non-null.
	 * @return the validated input string.
	 * @throws NullPointerException      if the string is null.
	 * @throws FailedValidationException if the string is blank or is not a valid UTF-8 string.
	 */
	public static String validateNonBlankUCS(final String toValidate) {
		checkNotNull(toValidate);
		if (BLANK_PATTERN.matcher(toValidate).matches()) {
			throw new FailedValidationException("String to validate must not be blank.");
		}

		final CharsetEncoder encoder = StandardCharsets.UTF_8.newEncoder();

		try {
			// Check that s is a valid UTF-8 string
			final ByteBuffer buffer = encoder.encode(CharBuffer.wrap(toValidate));

			final byte[] result = new byte[buffer.remaining()];
			buffer.get(result);

			return toValidate;
		} catch (final CharacterCodingException _) {
			throw new FailedValidationException("The string does not correspond to a valid sequence of UTF-8 encoding.");
		}
	}

	/**
	 * Validates that the input string is a valid non blank UTF8 string starting with a given prefix.
	 *
	 * @param toValidate the string to validate. Must be non-null.
	 * @param prefix     the prefix the string must start with. Must be non-null
	 * @return the validated input string.
	 * @throws NullPointerException      if the string or the prefix is null.
	 * @throws FailedValidationException if the string is blank, is not a valid UTF-8 string or does not start with the prefix.
	 */
	public static String validateNonBlankUCSWithPrefix(final String toValidate, final String prefix) {
		validateNonBlankUCS(toValidate);
		checkNotNull(prefix);
		if (!toValidate.startsWith(prefix)) {
			throw new FailedValidationException(
					String.format("The default title has the wrong prefix. [toValidate: %s, expectedPrefix: %s]", toValidate, prefix));
		}
		return toValidate;
	}

	/**
	 * Validates that the input string is a xml <a href="https://www.w3.org/TR/xmlschema-2/#token">xs:token</a> of at most
	 * {@value Constants#MAXIMUM_XS_TOKEN_LENGTH} characters.
	 * <p>
	 * If whitespace normalization is needed, it must be done before the validation.
	 * </p>
	 *
	 * @param toValidate the string to validate. Must be non-null.
	 * @throws NullPointerException      if the string is null.
	 * @throws FailedValidationException if the string validation fails.
	 */
	public static String validateXsToken(final String toValidate) {
		checkNotNull(toValidate);
		final Pattern validXmlTokenPattern = Pattern.compile(
				String.format("^[\\w-]{1,%s}$", Constants.MAXIMUM_XS_TOKEN_LENGTH));

		return validateInAlphabet(toValidate, validXmlTokenPattern);
	}

	private static String validateInAlphabet(final String toValidate, final Pattern pattern) {
		checkNotNull(toValidate);
		checkNotNull(pattern);

		if (!pattern.matcher(toValidate).matches()) {
			throw new FailedValidationException(
					String.format("The given string does not comply with the required format. [string: %s, format: %s].", toValidate,
							pattern.pattern()));
		}
		return toValidate;
	}

	/**
	 * Validates that the input string is in Base16 alphabet ({@value BASE16_ALPHABET}) and is at least the expected length.
	 * <p>
	 * The validation requires uppercase input and does not follow RFC-4122.
	 * </p>
	 *
	 * @param toValidate        the string to validate. Must be non-null.
	 * @param minExpectedLength the expected minimum length of the string to validate. Must be strictly positive.
	 * @return the validated input string.
	 * @throws NullPointerException      if the string is null.
	 * @throws FailedValidationException if the string validation fails.
	 */
	public static String validatePartialUUID(final String toValidate, final int minExpectedLength) {
		checkNotNull(toValidate);
		checkArgument(minExpectedLength > 0, "The length must be strictly positive. [length: %s]", minExpectedLength);

		final String regex = String.format("^[%s]{%d,%d}$", BASE16_ALPHABET, minExpectedLength, ID_LENGTH);

		return validateInAlphabet(toValidate, Pattern.compile(regex));
	}

	/**
	 * Validates that the start date is before the end date.
	 *
	 * @param dateFrom the start date. Must be non-null.
	 * @param dateTo   the end date. Must be non-null.
	 * @throws NullPointerException      if any of the dates is null.
	 * @throws FailedValidationException if the start date is not before the end date.
	 */
	public static void validateDateFromDateTo(final LocalDateTime dateFrom, final LocalDateTime dateTo) {
		checkNotNull(dateFrom);
		checkNotNull(dateTo);
		if (!dateFrom.isBefore(dateTo)) {
			throw new FailedValidationException(
					String.format("The start date must be before the end date. [dateFrom: %s, dateTo:%s]", dateFrom, dateTo));
		}
	}

	/**
	 * Validates that the language map contains the expected number of languages and that the values are valid non blank UTF8 string.
	 *
	 * @param toValidate the language map to validate. Must be non-null.
	 * @throws NullPointerException      if the language map is null.
	 * @throws FailedValidationException if the language map does not contain all languages or if a value validation fails.
	 */
	public static void validateLanguageMap(final ImmutableMap<Language, String> toValidate) {
		checkNotNull(toValidate);
		if (Language.values().length != toValidate.size()) {
			throw new FailedValidationException("The language map must contain all languages.");
		}

		toValidate.forEach((language, text) -> validateNonBlankUCS(text));
	}

	/**
	 * Validates that the type of election is 1 proportional or 2 majoritarian.
	 *
	 * @param toValidate the type of election to validate.
	 * @throws FailedValidationException if the type of election is neither 1 nor 2.
	 */
	public static void validateTypeOfElection(final int toValidate) {
		if (toValidate != 1 && toValidate != 2) {
			throw new FailedValidationException("The type of election must be either 1 or 2.");
		}
	}

	/**
	 * Validates that the type of list union is 1 or 2.
	 *
	 * @param toValidate the type of list union to validate.
	 * @throws FailedValidationException if the type of list union is neither 1 nor 2.
	 */
	public static void validateTypeOfListUnion(final int toValidate) {
		if (toValidate != 1 && toValidate != 2) {
			throw new FailedValidationException("The type of list union must be either 1 or 2.");
		}
	}

	/**
	 * Validates that the short choice return code is a string of digits of size {@link Constants#SHORT_CHOICE_RETURN_CODE_LENGTH}
	 *
	 * @param toValidate the short choice return code to validate.
	 */
	public static String validateShortChoiceReturnCode(final String toValidate) {
		return validateReturnCode(toValidate, Constants.SHORT_CHOICE_RETURN_CODE_LENGTH);
	}

	/**
	 * Validates that the short vote cast return code is a string of digits of size {@link Constants#SHORT_VOTE_CAST_RETURN_CODE_LENGTH}
	 *
	 * @param toValidate the short vote cast return code to validate.
	 */
	public static String validateShortVoteCastReturnCode(final String toValidate) {
		return validateReturnCode(toValidate, Constants.SHORT_VOTE_CAST_RETURN_CODE_LENGTH);
	}

	/**
	 * Validates that the abstention choice return code is a string of digits of size {@link Constants#ABSTENTION_CHOICE_RETURN_CODE_LENGTH}
	 *
	 * @param toValidate the abstention choice return code to validate.
	 */
	public static String validateAbstentionChoiceReturnCode(final String toValidate) {
		return validateReturnCode(toValidate, Constants.ABSTENTION_CHOICE_RETURN_CODE_LENGTH);
	}

	private static String validateReturnCode(final String toValidate, final int size) {
		checkNotNull(toValidate);

		final Pattern returnCodePattern = Pattern.compile(String.format("^[0-9]{%s}$", size));

		return validateInAlphabet(toValidate, returnCodePattern);
	}
}
