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

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Validation of a password.
 */
public class PasswordValidation {

	private static final int MIN_LENGTH = 24;
	private static final int MAX_LENGTH = 64;

	private PasswordValidation() {
		// Intentionally left blank.
	}

	/**
	 * Validates the password. <br/> A password is valid if:
	 * <ul>
	 *     <li>the size of the password is equal to or greater than {@value MIN_LENGTH};</li>
	 *     <li>the size of the password is equal to or smaller than {@value MAX_LENGTH};</li>
	 *     <li>the password contains at least one upper case letter;</li>
	 *     <li>the password contains at least one lower case letter;</li>
	 *     <li>the password contains at least one special character;</li>
	 *     <li>the password contains at least one digit.</li>
	 * </ul>
	 *
	 * @param password           the password. Must be non-null.
	 * @param passwordIdentifier a string identifying the password to be validated for log purposes. Must be not null.
	 * @throws NullPointerException     if the password or the passwordIdentifier is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the size of the password is strictly smaller than {@value MIN_LENGTH}.</li>
	 *                                      <li>the size of the password is strictly greater than {@value MAX_LENGTH}.</li>
	 *                                      <li>the password does not contain at least one upper case letter.</li>
	 *                                      <li>the password does not contain at least one lower case letter.</li>
	 *                                      <li>the password does not contain at least one special character.</li>
	 *                                      <li>the password does not contain at least one digit.</li>
	 *                                  </ul>
	 */
	public static void validate(final char[] password, final String passwordIdentifier) {
		checkNotNull(passwordIdentifier);
		checkNotNull(password, String.format("The %s password must be not null.", passwordIdentifier));

		checkArgument(password.length >= MIN_LENGTH, "The %s password must be at least of size %s.", passwordIdentifier, MIN_LENGTH);
		checkArgument(password.length <= MAX_LENGTH, "The %s password must be at most of size %s.", passwordIdentifier, MAX_LENGTH);
		checkArgument(CharBuffer.wrap(password).chars().anyMatch(c -> Character.isAlphabetic(c) && Character.isUpperCase(c)),
				"The %s password must contain at least one upper case letter.", passwordIdentifier);
		checkArgument(CharBuffer.wrap(password).chars().anyMatch(c -> Character.isAlphabetic(c) && Character.isLowerCase(c)),
				"The %s password must contain at least one lower case letter.", passwordIdentifier);
		checkArgument(CharBuffer.wrap(password).chars().anyMatch(c -> String.valueOf((char) c).matches("[^A-Za-z0-9]")),
				"The %s password must contain at least one special character.", passwordIdentifier);
		checkArgument(CharBuffer.wrap(password).chars().anyMatch(Character::isDigit), "The %s password must contain at least one digit.",
				passwordIdentifier);
	}

	/**
	 * Encodes the password to UTF-8 and then validates it. <br/> A password is valid if:
	 * <ul>
	 *     <li>the size of the password is equal to or greater than {@value MIN_LENGTH};</li>
	 *     <li>the size of the password is equal to or smaller than {@value MAX_LENGTH};</li>
	 *     <li>the password contains at least one upper case letter;</li>
	 *     <li>the password contains at least one lower case letter;</li>
	 *     <li>the password contains at least one special character;</li>
	 *     <li>the password contains at least one digit.</li>
	 * </ul>
	 *
	 * @param password           the password. Must be non-null.
	 * @param passwordIdentifier a string identifying the password to be validated for log purposes. Must be not null.
	 * @param charset            the charset in which the password is encoded. Must be non-null.
	 * @return the given password encoded in UTF-8.
	 * @throws NullPointerException     if the password, the passwordIdentifier or the charset is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the size of the password is strictly smaller than {@value MIN_LENGTH}.</li>
	 *                                      <li>the size of the password is strictly greater than {@value MAX_LENGTH}.</li>
	 *                                      <li>the password does not contain at least one upper case letter.</li>
	 *                                      <li>the password does not contain at least one lower case letter.</li>
	 *                                      <li>the password does not contain at least one special character.</li>
	 *                                      <li>the password does not contain at least one digit.</li>
	 *                                  </ul>
	 */
	public static char[] validate(final char[] password, final String passwordIdentifier, final Charset charset) {
		checkNotNull(passwordIdentifier);
		checkNotNull(password, String.format("The %s password must be not null.", passwordIdentifier));
		checkNotNull(charset);

		final CharBuffer passwordUTF8CharBuffer = StandardCharsets.UTF_8.decode(charset.encode(CharBuffer.wrap(password)));
		final char[] passwordUTF8 = Arrays.copyOf(passwordUTF8CharBuffer.array(), passwordUTF8CharBuffer.length());

		PasswordValidation.validate(passwordUTF8, passwordIdentifier);

		return passwordUTF8;
	}
}
