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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SemanticInformationValidation calling")
class SemanticInformationValidationTest {

	@Test
	@DisplayName("validate with a null argument throws a NullPointerException")
	void validateWithNullArgumentThrows() {
		assertThrows(NullPointerException.class, () -> SemanticInformationValidation.validate(null));
	}

	@Test
	@DisplayName("validate blank throws an IllegalArgumentException")
	void validateBlankThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> SemanticInformationValidation.validate(" "));
		assertEquals("String to validate must not be blank.", exception.getMessage());
	}

	@Test
	@DisplayName("validate invalid UTF8 throws an FailedValidationException")
	void validateInvalidUCSThrows() {
		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> SemanticInformationValidation.validate("invalidUTF8\uDFFF"));
		assertEquals("The string does not correspond to a valid sequence of UTF-8 encoding.", exception.getMessage());
	}

	@Test
	@DisplayName("validate without valid prefix throws an IllegalArgumentException")
	void validateWithoutValidPrefixThrows() {
		final String invalidPrefixSemanticInformation = "NON__BLANK|First|Jack|JJ|1956-02-02";
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> SemanticInformationValidation.validate(invalidPrefixSemanticInformation));
		assertEquals(String.format("The semantic information prefix is not valid. [semanticInformation: %s]", invalidPrefixSemanticInformation),
				exception.getMessage());
	}
}
