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

import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.ACTUAL_VOTING_OPTION_DELIMITER;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ActualVotingOptionsValidation calling")
class ActualVotingOptionsValidationTest {

	@Test
	@DisplayName("validate with a null argument throws a NullPointerException")
	void validateWithNullArgumentThrows() {
		assertThrows(NullPointerException.class, () -> ActualVotingOptionsValidation.validate(null));
	}

	@Test
	@DisplayName("validate with empty string throws a IllegalArgumentException")
	void validateWithEmptyStringThrows() {
		assertThrows(IllegalArgumentException.class, () -> ActualVotingOptionsValidation.validate(""));
	}

	@Test
	@DisplayName("validate without identification throws an IllegalArgumentException")
	void validateWithoutIdentificationThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> ActualVotingOptionsValidation.validate("|"));
		final String expectedMessage = String.format(
				"The actual voting option should be either two or three identifications concatenated using %s.",
				ACTUAL_VOTING_OPTION_DELIMITER);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("validate with more than three identifications throws an IllegalArgumentException")
	void validateWithTooManyIdentificationsThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> ActualVotingOptionsValidation.validate("a|b|c|d"));
		final String expectedMessage = String.format(
				"The actual voting option should be either two or three identifications concatenated using %s.",
				ACTUAL_VOTING_OPTION_DELIMITER);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("validate with a non xs-token identification throws a FailedValidationException")
	void validateWithNonXsTokenThrows() {
		final String nonTokenActualVotingOption = "a|b|%";
		assertThrows(FailedValidationException.class,
				() -> ActualVotingOptionsValidation.validate(nonTokenActualVotingOption));
	}

	@Test
	@DisplayName("validate with allowed number of identifications as xs tokens does not throw")
	void validateWithValidActualVotingOptionsDoesNotThrow() {
		assertDoesNotThrow(() -> ActualVotingOptionsValidation.validate("ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572"));
		assertDoesNotThrow(() -> ActualVotingOptionsValidation.validate("ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572|1"));
	}
}
