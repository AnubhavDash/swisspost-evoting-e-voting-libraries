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

import static ch.post.it.evoting.evotinglibraries.domain.validations.StartVotingKeyValidation.validate;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.UsabilityBase32Alphabet;
import ch.post.it.evoting.evotinglibraries.domain.common.Constants;

@DisplayName(" A StartVotingKeyValidation calling validate with")
class StartVotingKeyValidationTest {

	@DisplayName("a null input string throws a NullPointerException.")
	@Test
	void nullStringThrows() {
		assertThrows(NullPointerException.class, () -> validate(null));
	}

	@DisplayName("an input string without the expected length throws a FailedValidationException.")
	@Test
	void invalidLengthStringThrows() {
		final String invalidString = "invalidString";
		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class, () -> validate(invalidString));

		assertEquals(String.format("The given string has not the expected Start Voting Key length. [string: %s].", invalidString),
				Throwables.getRootCause(failedValidationException).getMessage());
	}

	@DisplayName("an input string not in the SVK alphabet throws a FailedValidationException.")
	@Test
	void invalidStringThrows() {
		final String invalidString = "krugs42jonaueygtmuztekr3";
		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class, () -> validate(invalidString));

		assertEquals(String.format("The given string is not part of the Usability Base32 Alphabet. [string: %s].", invalidString),
				Throwables.getRootCause(failedValidationException).getMessage());
	}

	@DisplayName("a valid input string does not throw.")
	@Test
	void validStringDoesNotThrow() {
		final String validString = RandomFactory.createRandom().genRandomString(Constants.SVK_LENGTH, UsabilityBase32Alphabet.getInstance());
		assertDoesNotThrow(() -> validate(validString));
	}

}