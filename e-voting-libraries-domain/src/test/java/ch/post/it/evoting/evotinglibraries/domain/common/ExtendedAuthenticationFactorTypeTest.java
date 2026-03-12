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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

import tools.jackson.databind.json.JsonMapper;

@DisplayName("ExtendedAuthenticationFactorType")
class ExtendedAuthenticationFactorTypeTest {

	@Test
	void cycle() {
		final ExtendedAuthenticationFactorType type = ExtendedAuthenticationFactorType.BIRTH_DATE;
		final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
		final String json = jsonMapper.writeValueAsString(type);
		final ExtendedAuthenticationFactorType extendedAuthenticationFactorType = jsonMapper.readValue(json, ExtendedAuthenticationFactorType.class);
		assertEquals(type, extendedAuthenticationFactorType);
	}

	@Nested
	@DisplayName("from")
	class From {

		@Test
		@DisplayName("null name throws NullPointerException.")
		void nullName() {
			assertThrows(NullPointerException.class, () -> ExtendedAuthenticationFactorType.from(null));
		}

		@Test
		@DisplayName("invalid name throws IllegalArgumentException.")
		void invalidName() {
			assertThrows(IllegalArgumentException.class, () -> ExtendedAuthenticationFactorType.from("invalid"));
		}

		@Nested
		@DisplayName("valid names")
		class ValidNames {

			@Test
			@DisplayName("birthDate returns BIRTH_DATE.")
			void birthDate() {
				assertEquals(ExtendedAuthenticationFactorType.BIRTH_DATE, ExtendedAuthenticationFactorType.from("birthDate"));
			}

			@Test
			@DisplayName("birthYear returns BIRTH_YEAR.")
			void birthYear() {
				assertEquals(ExtendedAuthenticationFactorType.BIRTH_YEAR, ExtendedAuthenticationFactorType.from("birthYear"));
			}

			@Test
			@DisplayName("eGovToken returns E_GOV_TOKEN.")
			void eGovToken() {
				assertEquals(ExtendedAuthenticationFactorType.E_GOV_TOKEN, ExtendedAuthenticationFactorType.from("eGovToken"));
			}
		}
	}

	@Nested
	@DisplayName("matches")
	class Matches {

		@Test
		@DisplayName("null value throws NullPointerException.")
		void nullValue() {
			assertThrows(NullPointerException.class, () -> ExtendedAuthenticationFactorType.BIRTH_DATE.matches(null));
		}

		@ParameterizedTest(name = "{0}.matches(\"{1}\") should return {2}")
		@MethodSource("matchesTestCases")
		void matchesPattern(final ExtendedAuthenticationFactorType type, final String value, final boolean expected) {
			assertEquals(expected, type.matches(value));
		}

		static Stream<Arguments> matchesTestCases() {
			return Stream.of(
					// BIRTH_DATE valid cases.
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_DATE, "1990-01-15", true),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_DATE, "2000-12-31", true),
					// BIRTH_DATE invalid cases.
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_DATE, "19900115", false),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_DATE, "199-00-115", false),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_DATE, "1990/01/15", false),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_DATE, "1990-01", false),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_DATE, "1990", false),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_DATE, "", false),

					// BIRTH_YEAR valid cases.
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_YEAR, "1990", true),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_YEAR, "2000", true),
					// BIRTH_YEAR invalid cases.
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_YEAR, "1990-01-15", false),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_YEAR, "990", false),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_YEAR, "19900", false),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_YEAR, "199a", false),
					Arguments.of(ExtendedAuthenticationFactorType.BIRTH_YEAR, "", false),

					// E_GOV_TOKEN valid cases.
					Arguments.of(ExtendedAuthenticationFactorType.E_GOV_TOKEN, "abcdefghij1234567890ABCDEFGHIJ12", true),
					Arguments.of(ExtendedAuthenticationFactorType.E_GOV_TOKEN, "12345678901234567890123456789012", true),
					Arguments.of(ExtendedAuthenticationFactorType.E_GOV_TOKEN, "abcdefghijklmnopqrstuvwxyzABCDEF", true),
					Arguments.of(ExtendedAuthenticationFactorType.E_GOV_TOKEN, "abcdefghijklmnopqrstuvwxyzabcdef", true),
					// E_GOV_TOKEN invalid cases.
					Arguments.of(ExtendedAuthenticationFactorType.E_GOV_TOKEN, "abcdefghij1234567890ABCDEFGHIJ1", false),
					Arguments.of(ExtendedAuthenticationFactorType.E_GOV_TOKEN, "abcdefghij1234567890ABCDEFGHIJ123", false),
					Arguments.of(ExtendedAuthenticationFactorType.E_GOV_TOKEN, "abcdefghij1234567890ABCDEFGHI-12", false),
					Arguments.of(ExtendedAuthenticationFactorType.E_GOV_TOKEN, "", false)
			);
		}
	}

}
