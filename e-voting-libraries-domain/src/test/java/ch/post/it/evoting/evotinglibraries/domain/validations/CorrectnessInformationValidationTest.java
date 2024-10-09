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

import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_CANDIDATE_PREFIX;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_DELIMITER;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformationUtils.CORRECTNESS_INFORMATION_LIST_PREFIX;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("CorrectnessInformationValidation calling")
class CorrectnessInformationValidationTest {

	@Test
	@DisplayName("validate with a null argument throws a NullPointerException")
	void validateWithNullArgumentThrows() {
		assertThrows(NullPointerException.class, () -> CorrectnessInformationValidation.validate(null));
	}

	@Test
	@DisplayName("validate without identification throws an IllegalArgumentException")
	void validateWithoutIdentificationThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> CorrectnessInformationValidation.validate("|"));
		final String expectedMessage = String.format(
				"The correctness information should be either one identification or one prefix and one identification concatenated using %s.",
				CORRECTNESS_INFORMATION_DELIMITER);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("validate with more than three identifications throws an IllegalArgumentException")
	void validateWithTooManyIdentificationsThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> CorrectnessInformationValidation.validate("L|3aa38c9e-6e93-3159-91e1-c3da90681572|3aa38c9e-6e93-3159-91e1-c3da90681572"));
		final String expectedMessage = String.format(
				"The correctness information should be either one identification or one prefix and one identification concatenated using %s.",
				CORRECTNESS_INFORMATION_DELIMITER);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("validate with invalid prefix throws an IllegalArgumentException")
	void validateWithInvalidPrefixThrows() {
		final String invalidPrefix = "M|3aa38c9e-6e93-3159-91e1-c3da90681572";
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> CorrectnessInformationValidation.validate(invalidPrefix));
		final String expectedMessage = String.format(
				"The correctness information must have either %s or %s as prefix. [prefix: %s]", CORRECTNESS_INFORMATION_CANDIDATE_PREFIX,
				CORRECTNESS_INFORMATION_LIST_PREFIX, "M");
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("validate with a non xs-token identification throws a FailedValidationException")
	void validateWithNonXsTokenThrows() {
		final String nonTokenCorrectnessInformation = "L|%";
		assertThrows(FailedValidationException.class,
				() -> CorrectnessInformationValidation.validate(nonTokenCorrectnessInformation));
	}

	@Test
	@DisplayName("validate with allowed number of identifications as xs tokens does not throw")
	void validateWithValidCorrecntessInformationDoesNotThrow() {
		assertDoesNotThrow(() -> CorrectnessInformationValidation.validate("3aa38c9e-6e93-3159-91e1-c3da90681572"));
		assertDoesNotThrow(() -> CorrectnessInformationValidation.validate("C|3aa38c9e-6e93-3159-91e1-c3da90681572"));
		assertDoesNotThrow(() -> CorrectnessInformationValidation.validate("L|3aa38c9e-6e93-3159-91e1-c3da90681572"));
	}
}
