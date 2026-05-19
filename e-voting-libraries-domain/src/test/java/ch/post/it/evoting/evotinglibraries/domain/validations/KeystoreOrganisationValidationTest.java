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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.google.common.base.Throwables;

@DisplayName("KeystoreOrganisationValidation calling validate with")
class KeystoreOrganisationValidationTest {

	private final SecureRandom secureRandom = new SecureRandom();

	private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("uuuuMMdd")
			.withResolverStyle(ResolverStyle.STRICT)
			.localizedBy(Locale.ENGLISH);

	private final String[] tuples = new String[] { "TT", "TP", "PP" };

	@Test
	@DisplayName("null keystore organisation throws NullPointerException")
	void nullKeystoreOrganisationThrows() {
		assertThrows(NullPointerException.class, () -> KeystoreOrganisationValidation.validate(null));
	}

	@Test
	@DisplayName("invalid keystore organisation length throws FailedValidationException")
	void invalidKeystoreOrganisationLengthThrows() {
		final String keystoreOrganisation = "DT_NE_20231117_PP111";
		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> KeystoreOrganisationValidation.validate(keystoreOrganisation));

		final String errorMessage = String.format(
				"The keystore organisation doesn't have the required length. [keystoreOrganisation: %s, requiredLength: %s]",
				keystoreOrganisation, 19);
		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid keystore organisation prefix throws FailedValidationException")
	void invalidKeystoreOrganisationPrefixThrows() {
		final String keystoreOrganisation = "DD_NE_20231117_PP01";
		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> KeystoreOrganisationValidation.validate(keystoreOrganisation));

		final String errorMessage = String.format(
				"The keystore organisation doesn't have the required prefix. [keystoreOrganisation: %s, requiredPrefix: %s]",
				keystoreOrganisation, "DT");
		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@ParameterizedTest
	@ValueSource(strings = { "DT_aZ_20231117_PP01", "DT_NE_20239930_PP01", "DT_NE_20230230_PP01", "DT_NE_20231117_PT00",
			"DT_NE_20231171_PP01", "DT_NE_20231117_PT01", "DT_N_20231117_PT011", "DT_NE-20230117_TT01", "DT_12_20231117_TT01" })
	@DisplayName("invalid keystore organisation content throws FailedValidationException")
	void invalidKeystoreOrganisationContentThrows(final String keystoreOrganisation) {
		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> KeystoreOrganisationValidation.validate(keystoreOrganisation));

		final String errorMessage = String.format("The keystore organisation doesn't comply with the required format. [keystoreOrganisation: %s]",
				keystoreOrganisation);
		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@RepeatedTest(100)
	@DisplayName("valid keystore organisation does not throw")
	void validKeystoreOrganisationDoesNotThrow() {
		final String randomKeystoreOrganisation = genRandomKeystoreOrganisation();

		final String validatedKeystoreOrganisation = assertDoesNotThrow(() -> KeystoreOrganisationValidation.validate(randomKeystoreOrganisation));

		assertEquals(randomKeystoreOrganisation, validatedKeystoreOrganisation);
	}

	private String genRandomKeystoreOrganisation() {
		// Random two characters string from A(65) to Z(90).
		final String randomPrefix = secureRandom.ints(2, 65, 91)
				.collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
				.toString();

		final String randomDate = genRandomDate();

		final String randomTuple = tuples[secureRandom.nextInt(3)];

		final int randomInt = secureRandom.nextInt(1, 100);
		final String randomSequence = randomInt < 10 ? "0" + randomInt : String.valueOf(randomInt);

		return "DT_" + randomPrefix + "_" + randomDate + "_" + randomTuple + randomSequence;
	}

	private String genRandomDate() {
		final long startEpochDay = LocalDate.EPOCH.toEpochDay();
		final long endEpochDay = LocalDate.now().toEpochDay();
		final long randomDay = secureRandom.nextLong(startEpochDay, endEpochDay);

		return LocalDate.ofEpochDay(randomDay).format(dateTimeFormatter);
	}

}
