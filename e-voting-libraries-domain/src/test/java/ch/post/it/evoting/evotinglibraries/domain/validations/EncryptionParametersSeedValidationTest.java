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

@DisplayName("EncryptionParametersSeedValidation calling validate with")
class EncryptionParametersSeedValidationTest {

	private final SecureRandom secureRandom = new SecureRandom();

	private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("uuuuMMdd")
			.withResolverStyle(ResolverStyle.STRICT)
			.localizedBy(Locale.ENGLISH);

	private final String[] tuples = new String[] { "TT", "TP", "PP" };

	@Test
	@DisplayName("null seed throws NullPointerException")
	void nullSeedThrows() {
		assertThrows(NullPointerException.class, () -> EncryptionParametersSeedValidation.validateSeed(null));
	}

	@ParameterizedTest
	@ValueSource(strings = { "aZ_20231117_PP01", "NE_20239930_PP01", "NE_20230230_PP01", "NE_20231117_PT00", "NE_20231117_PP234", "NE_2023117_PP01",
			"NE_20231117_PT01", "N_202301117_PT011", "NE-20230117_TT01", "12_20231117_TT01" })
	@DisplayName("invalid seed throws FailedValidationException")
	void invalidSeedThrows(final String seed) {
		final FailedValidationException exception = assertThrows(FailedValidationException.class,
				() -> EncryptionParametersSeedValidation.validateSeed(seed));

		final String errorMessage = String.format("The seed doesn't comply with the required format. [seed: %s]", seed);
		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@RepeatedTest(100)
	@DisplayName("valid seed does not throw")
	void validSeedDoesNotThrow() {
		final String randomSeed = genRandomSeed();

		final String validatedSeed = assertDoesNotThrow(() -> EncryptionParametersSeedValidation.validateSeed(randomSeed));

		assertEquals(randomSeed, validatedSeed);
	}

	private String genRandomSeed() {
		// Random two characters string from A(65) to Z(90).
		final String randomPrefix = secureRandom.ints(2, 65, 91)
				.collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
				.toString();

		final String randomDate = genRandomDate();

		final String randomTuple = tuples[secureRandom.nextInt(3)];

		final int randomInt = secureRandom.nextInt(1, 100);
		final String randomSequence = randomInt < 10 ? "0" + randomInt : String.valueOf(randomInt);

		return randomPrefix + "_" + randomDate + "_" + randomTuple + randomSequence;
	}

	private String genRandomDate() {
		final long startEpochDay = LocalDate.EPOCH.toEpochDay();
		final long endEpochDay = LocalDate.now().toEpochDay();
		final long randomDay = secureRandom.nextLong(startEpochDay, endEpochDay);

		return LocalDate.ofEpochDay(randomDay).format(dateTimeFormatter);
	}

}
