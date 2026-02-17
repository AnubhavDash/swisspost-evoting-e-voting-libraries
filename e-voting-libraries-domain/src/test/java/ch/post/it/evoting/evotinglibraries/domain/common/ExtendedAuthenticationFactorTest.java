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
package ch.post.it.evoting.evotinglibraries.domain.common;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("ExtendedAuthenticationFactor")
class ExtendedAuthenticationFactorTest {

	@Nested
	@DisplayName("constructor with")
	class Constructor {

		@Test
		@DisplayName("null value throws NullPointerException.")
		void nullValue() {
			assertThrows(NullPointerException.class,
					() -> new ExtendedAuthenticationFactor(null, ExtendedAuthenticationFactorType.BIRTH_DATE));
		}

		@Test
		@DisplayName("null type throws NullPointerException.")
		void nullType() {
			assertThrows(NullPointerException.class, () -> new ExtendedAuthenticationFactor("1990-01-15", null));
		}

		@Test
		@DisplayName("value not matching type throws IllegalArgumentException.")
		void valueNotMatchingType() {
			assertThrows(IllegalArgumentException.class,
					() -> new ExtendedAuthenticationFactor("1990-01-15", ExtendedAuthenticationFactorType.BIRTH_YEAR));
		}

		@Nested
		@DisplayName("birth date format")
		class BirthDateFormat {

			@Test
			@DisplayName("valid birth date does not throw.")
			void validBirthDate() {
				final ExtendedAuthenticationFactor factor = assertDoesNotThrow(
						() -> new ExtendedAuthenticationFactor("1990-01-15", ExtendedAuthenticationFactorType.BIRTH_DATE));

				assertNotNull(factor);
				assertEquals("1990-01-15", factor.value());
				assertEquals(ExtendedAuthenticationFactorType.BIRTH_DATE, factor.type());
			}

			@Test
			@DisplayName("invalid birth date format throws.")
			void invalidBirthDateFormat() {
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("1990/01/15", ExtendedAuthenticationFactorType.BIRTH_DATE));
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("15-01-1990", ExtendedAuthenticationFactorType.BIRTH_DATE));
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("1990-1-15", ExtendedAuthenticationFactorType.BIRTH_DATE));
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("1990-01-1", ExtendedAuthenticationFactorType.BIRTH_DATE));
			}
		}

		@Nested
		@DisplayName("birth year format")
		class BirthYearFormat {

			@Test
			@DisplayName("valid birth year does not throw.")
			void validBirthYear() {
				final ExtendedAuthenticationFactor factor = assertDoesNotThrow(
						() -> new ExtendedAuthenticationFactor("1990", ExtendedAuthenticationFactorType.BIRTH_YEAR));

				assertNotNull(factor);
				assertEquals("1990", factor.value());
				assertEquals(ExtendedAuthenticationFactorType.BIRTH_YEAR, factor.type());
			}

			@Test
			@DisplayName("invalid birth year format throws.")
			void invalidBirthYearFormat() {
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("90", ExtendedAuthenticationFactorType.BIRTH_YEAR));
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("19900", ExtendedAuthenticationFactorType.BIRTH_YEAR));
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("year", ExtendedAuthenticationFactorType.BIRTH_YEAR));
			}
		}

		@Nested
		@DisplayName("e-gov token format")
		class EGovTokenFormat {

			@Test
			@DisplayName("valid alphanumeric 32-char token does not throw.")
			void validEGovToken() {
				final ExtendedAuthenticationFactor factor = assertDoesNotThrow(
						() -> new ExtendedAuthenticationFactor("abcdefghij1234567890ABCDEFGHIJ12",
								ExtendedAuthenticationFactorType.E_GOV_TOKEN));

				assertNotNull(factor);
				assertEquals("abcdefghij1234567890ABCDEFGHIJ12", factor.value());
				assertEquals(ExtendedAuthenticationFactorType.E_GOV_TOKEN, factor.type());
			}

			@Test
			@DisplayName("invalid e-gov token format throws.")
			void invalidEGovTokenFormat() {
				// Too short.
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("abcdef1234567890ABCDEF12345678",
								ExtendedAuthenticationFactorType.E_GOV_TOKEN));
				// Too long.
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("abcdefghij1234567890ABCDEFGHIJ1234",
								ExtendedAuthenticationFactorType.E_GOV_TOKEN));
				// Contains special characters.
				assertThrows(IllegalArgumentException.class,
						() -> new ExtendedAuthenticationFactor("abcdefghij1234567890ABCDEFGH!@#$",
								ExtendedAuthenticationFactorType.E_GOV_TOKEN));
			}
		}
	}

	@Nested
	@DisplayName("toHashableForm")
	class ToHashableForm {

		@Test
		@DisplayName("returns the value.")
		void returnsValue() {
			final String birthDate = "1990-01-15";
			final ExtendedAuthenticationFactor factor =
					new ExtendedAuthenticationFactor(birthDate, ExtendedAuthenticationFactorType.BIRTH_DATE);

			assertEquals(birthDate, factor.toHashableForm());
		}

		@Test
		@DisplayName("returns the value for birth year.")
		void returnsValueForBirthYear() {
			final String birthYear = "1990";
			final ExtendedAuthenticationFactor factor =
					new ExtendedAuthenticationFactor(birthYear, ExtendedAuthenticationFactorType.BIRTH_YEAR);

			assertEquals(birthYear, factor.toHashableForm());
		}

		@Test
		@DisplayName("returns the value for e-gov token.")
		void returnsValueForEGovToken() {
			final String eGovToken = "abcdefghij1234567890ABCDEFGHIJ12";
			final ExtendedAuthenticationFactor factor =
					new ExtendedAuthenticationFactor(eGovToken, ExtendedAuthenticationFactorType.E_GOV_TOKEN);

			assertEquals(eGovToken, factor.toHashableForm());
		}
	}

	@Nested
	@DisplayName("record accessors")
	class RecordAccessors {

		@Test
		@DisplayName("value returns the constructor argument.")
		void valueReturnsConstructorArgument() {
			final String value = "2000-12-31";
			final ExtendedAuthenticationFactor factor =
					new ExtendedAuthenticationFactor(value, ExtendedAuthenticationFactorType.BIRTH_DATE);

			assertEquals(value, factor.value());
		}

		@Test
		@DisplayName("type returns the constructor argument.")
		void typeReturnsConstructorArgument() {
			final ExtendedAuthenticationFactor factor =
					new ExtendedAuthenticationFactor("1990", ExtendedAuthenticationFactorType.BIRTH_YEAR);

			assertEquals(ExtendedAuthenticationFactorType.BIRTH_YEAR, factor.type());
		}
	}
}
