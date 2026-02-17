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

import static ch.post.it.evoting.evotinglibraries.domain.validations.TenantIdValidation.validateTenantId;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.google.common.base.Throwables;

@DisplayName("TenantIdValidation")
class TenantIdValidationTest {
  
    @ParameterizedTest
    @ValueSource(strings = {"ab", "ca", "zz", "aa"})
    @DisplayName("valid tenant IDs with exactly two lowercase letters should not throw")
    void validTenantIds(final String validTenantId) {
	    assertDoesNotThrow(() -> validateTenantId(validTenantId));
    }

	@Test
	@DisplayName("valid tenant ID should be returned unchanged")
	void validTenantIdReturned() {
		final String tenantId = "ab";
		assertEquals(tenantId, validateTenantId(tenantId));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"AB",       // uppercase letters
			"Ab",       // mixed case
			"aB",       // mixed case
			"a1",       // contains number
			"12",       // only numbers
			"a",        // too short - one letter
			"b ",      // contains space
			"-b",      // contains special character
			"",         // empty string
			"  ",       // two spaces (special case for multitenant admin, but should fail in normal validation)
			"b_",      // contains underscore
	})
	@DisplayName("invalid tenant IDs should throw FailedValidationException")
	void invalidTenantIds(final String invalidTenantId) {
		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> validateTenantId(invalidTenantId));
		assertEquals("The given tenant id does not comply with the required format. [tenant id: " + invalidTenantId + ", format: ^[a-z]{2}$].",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("null tenant ID should throw NullPointerException")
	void nullTenantId() {
		assertThrows(NullPointerException.class, () -> validateTenantId(null));
	}
}
