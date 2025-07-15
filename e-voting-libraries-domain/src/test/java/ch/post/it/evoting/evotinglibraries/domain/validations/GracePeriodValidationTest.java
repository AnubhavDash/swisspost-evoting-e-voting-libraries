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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("GracePeriodValidation calling")
class GracePeriodValidationTest {

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	@Test
	@DisplayName("validate with a grace period smaller than the minimum grace period throws an IllegalArgumentException")
	void validateWithTooSmallGracePeriodThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> GracePeriodValidation.validate(-1));
		assertEquals("The grace period must be in the range [0, 3600]. [gracePeriod: -1]", exception.getMessage());
	}

	@Test
	@DisplayName("validate with a grace period greater than the maximum grace period throws an IllegalArgumentException")
	void validateWithTooGreatGracePeriodThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> GracePeriodValidation.validate(3601));
		assertEquals("The grace period must be in the range [0, 3600]. [gracePeriod: 3601]", exception.getMessage());
	}

	@Test
	@DisplayName("validate with a grace period within bounds returns grace period")
	void validateWithValidGracePeriodReturns() {
		final int gracePeriod = SECURE_RANDOM.nextInt(0, 3601);
		final int validatedGracePeriod = assertDoesNotThrow(() -> GracePeriodValidation.validate(gracePeriod));
		assertEquals(gracePeriod, validatedGracePeriod);
	}
}
