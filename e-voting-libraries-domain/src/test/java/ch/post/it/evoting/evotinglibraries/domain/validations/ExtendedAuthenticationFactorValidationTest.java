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

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BIRTH_DATE;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BIRTH_YEAR;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.EXTENDED_AUTHENTICATION_FACTORS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.ExtendedAuthenticationFactorValidation.validate;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ExtendedAuthenticationFactorValidation calling validate with")
class ExtendedAuthenticationFactorValidationTest {

	private final String extendedAuthenticationFactor = "1973";
	private final int extendedAuthenticationFactorLength = EXTENDED_AUTHENTICATION_FACTORS.get(BIRTH_YEAR).length();

	@DisplayName("a null extended authentication factor string throws a NullPointerException.")
	@Test
	void nullStringThrows() {
		assertThrows(NullPointerException.class, () -> validate(null, extendedAuthenticationFactorLength));
	}

	@DisplayName("an unsupported extended authentication factor length an IllegalArgumentException.")
	@Test
	void unsupportedLengthThrows() {
		assertThrows(IllegalArgumentException.class, () -> validate(extendedAuthenticationFactor, 0));
	}

	@DisplayName("an invalid extended authentication factor throws a FailedValidationException.")
	@Test
	void invalidStringThrows() {
		final Integer length = EXTENDED_AUTHENTICATION_FACTORS.get(BIRTH_DATE).length();

		assertThrows(FailedValidationException.class, () -> validate(extendedAuthenticationFactor, length));
	}

	@DisplayName("a valid extended authentication factor does not throw.")
	@Test
	void validStringDoesNotThrow() {
		final String validatedExtendedAuthenticationFactor = assertDoesNotThrow(
				() -> validate(extendedAuthenticationFactor, extendedAuthenticationFactorLength));
		assertEquals(extendedAuthenticationFactor, validatedExtendedAuthenticationFactor);
	}
}
