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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.ACTUAL_VOTING_OPTION_DELIMITER;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("A PrimesMappingTableEntry")
class PrimesMappingTableEntryTest extends TestGroupSetup {

	private static String actualVotingOption;
	private static PrimeGqElement encodedVotingOption;
	private static String semanticInformation;
	private static String correctnessInformation;

	@BeforeAll
	static void setUpAll() {
		final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);
		final PrimesMappingTableEntry primesMappingTableEntry = primesMappingTableGenerator.generate(1).pTable().getFirst();

		actualVotingOption = primesMappingTableEntry.actualVotingOption();
		encodedVotingOption = primesMappingTableEntry.encodedVotingOption();
		semanticInformation = primesMappingTableEntry.semanticInformation();
		correctnessInformation = primesMappingTableEntry.correctnessInformation();
	}

	@Test
	@DisplayName("created with a null actual voting option, throws a NullPointerException.")
	void nullActualVotingOption() {
		assertThrows(NullPointerException.class,
				() -> new PrimesMappingTableEntry(null, encodedVotingOption, semanticInformation, correctnessInformation));
	}

	@Test
	@DisplayName("created with a null encoded voting option, throws a NullPointerException.")
	void nullEncodedVotingOption() {
		assertThrows(NullPointerException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, null, semanticInformation, correctnessInformation));
	}

	@Test
	@DisplayName("created with a null semantic information, throws a NullPointerException.")
	void nullSemantic() {
		assertThrows(NullPointerException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, null, correctnessInformation));
	}

	@Test
	@DisplayName("created with a null correctness information, throws a NullPointerException.")
	void nullCorrectnessInformation() {
		assertThrows(NullPointerException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, semanticInformation, null));
	}

	@Test
	@DisplayName("created with an empty actual voting option, throws a IllegalArgumentException.")
	void emptyActualVotingOption() {
		final IllegalArgumentException failedValidationException = assertThrows(IllegalArgumentException.class,
				() -> new PrimesMappingTableEntry("", encodedVotingOption, semanticInformation, correctnessInformation));

		final String expectedMessage = String.format(
				"The actual voting option should be either two or three identifications concatenated using %s.",
				ACTUAL_VOTING_OPTION_DELIMITER);
		assertEquals(Throwables.getRootCause(failedValidationException).getMessage(), expectedMessage);
	}

	@Test
	@DisplayName("created with a blank actual voting option, throws a IllegalArgumentException.")
	void blankActualVotingOption() {
		final IllegalArgumentException failedValidationException = assertThrows(IllegalArgumentException.class,
				() -> new PrimesMappingTableEntry(" ", encodedVotingOption, semanticInformation, correctnessInformation));

		final String expectedMessage = String.format(
				"The actual voting option should be either two or three identifications concatenated using %s.",
				ACTUAL_VOTING_OPTION_DELIMITER);
		assertEquals(Throwables.getRootCause(failedValidationException).getMessage(), expectedMessage);
	}

	@Test
	@DisplayName("created with an empty semantic, throws an IllegalArgumentException.")
	void emptySemantic() {
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, "", correctnessInformation));

		assertEquals("String to validate must not be blank.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("created with a blank semantic, throws an IllegalArgumentException.")
	void blankSemantic() {
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, " ", correctnessInformation));

		assertEquals("String to validate must not be blank.", Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("created with a non valid xs:token correctness information, throws a FailedValidationException.")
	void nonXsTokenCorrectnessInformation() {
		assertThrows(FailedValidationException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, semanticInformation, "correctness information"));
	}

	@Test
	@DisplayName("created with an actual voting option too large, throws a FailedValidationException.")
	void largeActualVotingOption() {
		final String largeActualVotingOption = "8KU8zJ0OR0ZDgLTDopHrVRAg4c55w8gqdjHPYWx6kh8CIkRQNbF|0";

		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				() -> new PrimesMappingTableEntry(largeActualVotingOption, encodedVotingOption, semanticInformation, correctnessInformation));

		assertEquals(
				"The given string does not comply with the required format. [string: 8KU8zJ0OR0ZDgLTDopHrVRAg4c55w8gqdjHPYWx6kh8CIkRQNbF, format: ^[\\w-]{1,50}$].",
				Throwables.getRootCause(failedValidationException).getMessage());
	}

	@Test
	@DisplayName("created with a non-null values does not throw.")
	void withNonNullValuesDoesNotThrow() {
		assertDoesNotThrow(() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, semanticInformation, correctnessInformation));
	}

	@Test
	@DisplayName("Using invalid actualVotingOptions throws a FailedValidationException.")
	void invalidXMLTokenForActualVotingOptions() {
		final String invalidXsToken = "ap|éosidvnbq13458zœ¶@¼←“þ“ ¢@]œ“→”@µ€ĸ@{þ";
		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				() -> new PrimesMappingTableEntry(invalidXsToken, encodedVotingOption, semanticInformation, correctnessInformation));

		assertEquals(
				"The given string does not comply with the required format. [string: éosidvnbq13458zœ¶@¼←“þ“ ¢@]œ“→”@µ€ĸ@{þ, format: ^[\\w-]{1,50}$].",
				Throwables.getRootCause(failedValidationException).getMessage());
	}

	@Test
	@DisplayName("Using valid actualVotingOptions does not throw.")
	void validXMLTokenForActualVotingOptions() {
		final String validXsToken = "ch_test|aposidvnbq13458z";
		assertDoesNotThrow(() -> new PrimesMappingTableEntry(validXsToken, encodedVotingOption, semanticInformation, correctnessInformation));
	}

	@Test
	void invalidXMLTokenLengthForActualVotingOptions() {
		final String fiftyOne = "ch_test|abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXY";
		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				() -> new PrimesMappingTableEntry(fiftyOne, encodedVotingOption, semanticInformation, correctnessInformation));

		assertEquals(
				"The given string does not comply with the required format. [string: abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXY, format: ^[\\w-]{1,50}$].",
				Throwables.getRootCause(failedValidationException).getMessage());
	}
}
