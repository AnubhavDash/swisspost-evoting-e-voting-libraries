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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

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
	@DisplayName("a null password identifier throws a NullPointerException.")
	void nullPasswordIdentifierThrowsNullPointerException() {
		final char[] passwordCharArray = "password".toCharArray();
		assertThrows(NullPointerException.class, () -> PasswordValidation.validate(passwordCharArray, null));
	}

	@Test
	@DisplayName("a null charset throws a NullPointerException.")
	void nullCharsetThrowsNullPointerException() {
		final char[] passwordCharArray = "password".toCharArray();
		assertThrows(NullPointerException.class, () -> PasswordValidation.validate(passwordCharArray, "testPassword", null));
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
		assertEquals("The noUppercasePassword password must contain at least one upper case letter.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a password with no lower case letter throws an IllegalArgumentException.")
	void noLowerCasePasswordThrowsIllegalArgumentException() {
		final char[] noLowerCasePW = "PASSWORD_EB1_NOLOWERCASE".toCharArray();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> PasswordValidation.validate(noLowerCasePW, "noLowercasePassword"));
		assertEquals("The noLowercasePassword password must contain at least one lower case letter.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a password with no special characters throws an IllegalArgumentException.")
	void noSpecialCharacterPasswordThrowsIllegalArgumentException() {
		final char[] noSpecialCharPW = "PasswordEB1NoSpecialChar".toCharArray();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> PasswordValidation.validate(noSpecialCharPW, "noSpecialCharacterPassword"));
		assertEquals("The noSpecialCharacterPassword password must contain at least one special character.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a password with no digits throws an IllegalArgumentException.")
	void noDigitPasswordThrowsIllegalArgumentException() {
		final char[] noDigitPW = "Password_ElectoralBoard_NoDigit".toCharArray();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> PasswordValidation.validate(noDigitPW, "noDigitPassword"));
		assertEquals("The noDigitPassword password must contain at least one digit.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a valid password encoded in ISO-8859-1 returns the encoded password in UTF-8.")
	void validISO88591PasswordReturnsUTF8EncodedPassword() {
		final char[] ISO88591Password = "<kÃ\u0087ÃªeÃ¢JBÂ¦Ã°Ã²Ã\u0098OÃ\u009CÃ\u0090[ÃµÃ©dÃ¼9Ã§?Â¤Â¥,5Ã\u009A2Â¢`Â¼Â®}x7%Ã¤Ã\u009FÂ·Ã¾Ã¥Ã¸Ã\u0099ÂªÃ\u008BY>,}NMÃ¾f+Ã\u0083Ã¿(>Â¼Ã±Ã\u0088Ã¢Ã£".toCharArray();

		final char[] expected = "<kÇêeâJB¦ðòØOÜÐ[õédü9ç?¤¥,5Ú2¢`¼®}x7%äß·þåøÙªËY>,}NMþf+Ãÿ(>¼ñÈâã".toCharArray();
		assertArrayEquals(expected, PasswordValidation.validate(ISO88591Password, "ISO-8859-1Password", StandardCharsets.ISO_8859_1));
	}
}
