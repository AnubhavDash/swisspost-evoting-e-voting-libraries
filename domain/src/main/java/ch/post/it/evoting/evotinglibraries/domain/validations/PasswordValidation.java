/*
 * (c) Copyright 2023 Swiss Post Ltd.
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
	 * @param password the password. Must be non-null.
	 * @throws NullPointerException     if the password is null.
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
	public static void validate(final char[] password) {
		checkNotNull(password);
		checkArgument(password.length >= MIN_LENGTH, "The password must be at least of size %s.", MIN_LENGTH);
		checkArgument(password.length <= MAX_LENGTH, "The password must be at most of size %s.", MAX_LENGTH);
		checkArgument(CharBuffer.wrap(password).chars().anyMatch(c -> Character.isAlphabetic(c) && Character.isUpperCase(c)),
				"The password must contain at least one upper case letter.");
		checkArgument(CharBuffer.wrap(password).chars().anyMatch(c -> Character.isAlphabetic(c) && Character.isLowerCase(c)),
				"The password must contain at least one lower case letter.");
		checkArgument(CharBuffer.wrap(password).chars().anyMatch(c -> String.valueOf((char) c).matches("[^A-Za-z0-9]")),
				"The password must contain at least one special character.");
		checkArgument(CharBuffer.wrap(password).chars().anyMatch(Character::isDigit), "The password must contain at least one digit.");
	}
}
