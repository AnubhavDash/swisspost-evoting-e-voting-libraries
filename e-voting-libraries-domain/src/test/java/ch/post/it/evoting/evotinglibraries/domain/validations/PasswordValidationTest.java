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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

@DisplayName("PasswordValidation")
class PasswordValidationTest {

	@Test
	@DisplayName("a null password throws a NullPointerException.")
	void nullPasswordThrowsNullPointerException() {
		assertThrows(NullPointerException.class, () -> PasswordValidation.validate(null, "testPassword"));
	}

	@Test
	@DisplayName("a password with small size throws an IllegalArgumentException.")
	void smallSizePasswordThrowsIllegalArgumentException() {
		final char[] smallSizePW = "Password1_small".toCharArray();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> PasswordValidation.validate(smallSizePW, "tooSmallPassword"));
		assertTrue(Throwables.getRootCause(exception).getMessage().contains("The tooSmallPassword password must be at least of size "));
	}

	@Test
	@DisplayName("a password with no upper case letter throws an IllegalArgumentException.")
	void noUpperCasePasswordThrowsIllegalArgumentException() {
		final char[] noUpperCasePW = "password_eb1_nouppercase".toCharArray();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> PasswordValidation.validate(noUpperCasePW, "noUppercasePassword"));
		assertEquals("The noUppercasePassword password must contain at least one upper case letter.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a password with no lower case letter throws an IllegalArgumentException.")
	void noLowerCasePasswordThrowsIllegalArgumentException() {
		final char[] noLowerCasePW = "PASSWORD_EB1_NOLOWERCASE".toCharArray();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> PasswordValidation.validate(noLowerCasePW, "noLowercasePassword"));
		assertEquals("The noLowercasePassword password must contain at least one lower case letter.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a password with no special characters throws an IllegalArgumentException.")
	void noSpecialCharacterPasswordThrowsIllegalArgumentException() {
		final char[] noSpecialCharPW = "PasswordEB1NoSpecialChar".toCharArray();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> PasswordValidation.validate(noSpecialCharPW, "noSpecialCharacterPassword"));
		assertEquals("The noSpecialCharacterPassword password must contain at least one special character.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a password with no digits throws an IllegalArgumentException.")
	void noDigitPasswordThrowsIllegalArgumentException() {
		final char[] noDigitPW = "Password_ElectoralBoard_NoDigit".toCharArray();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> PasswordValidation.validate(noDigitPW, "noDigitPassword"));
		assertEquals("The noDigitPassword password must contain at least one digit.", Throwables.getRootCause(exception).getMessage());
	}
}
