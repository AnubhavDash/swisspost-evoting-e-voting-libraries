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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("A PrimesMappingTableEntry")
class PrimesMappingTableEntryTest extends TestGroupSetup {

	private static final String actualVotingOption = "b9c57a40-a555-35e1-972c-a1a6b7e03381";
	private static final String semanticInformation = "NON_BLANK|Partei01|Partei01|Partei01|Partei01";
	private static final String correctnessInformation = "correctnessInformation";
	private static PrimeGqElement encodedVotingOption;

	@BeforeAll
	static void setUpAll() {
		encodedVotingOption = gqGroupGenerator.genSmallPrimeMember();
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
	@DisplayName("created with an empty actual voting option, throws a FailedValidationException.")
	void emptyActualVotingOption() {
		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				() -> new PrimesMappingTableEntry("", encodedVotingOption, semanticInformation, correctnessInformation));

		assertTrue(Throwables.getRootCause(failedValidationException).getMessage()
				.startsWith("The given string does not comply with the required format."));
	}

	@Test
	@DisplayName("created with a blank actual voting option, throws a FailedValidationException.")
	void blankActualVotingOption() {
		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				() -> new PrimesMappingTableEntry(" ", encodedVotingOption, semanticInformation, correctnessInformation));

		assertTrue(Throwables.getRootCause(failedValidationException).getMessage()
				.startsWith("The given string does not comply with the required format."));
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
		final String largeActualVotingOption = "8KU8zJ0OR0ZDgLTDopHrVRAg4c55w8gqdjHPYWx6kh8CIkRQNbF";

		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				() -> new PrimesMappingTableEntry(largeActualVotingOption, encodedVotingOption, semanticInformation, correctnessInformation));

		assertEquals(
				"The given string does not comply with the required format. [string: 8KU8zJ0OR0ZDgLTDopHrVRAg4c55w8gqdjHPYWx6kh8CIkRQNbF, format: ^[\\w\\-]{1,50}$].",
				Throwables.getRootCause(failedValidationException).getMessage());
	}

	@Test
	@DisplayName("created with a non-null values does not throw.")
	void withNonNullValuesDoesNotThrow() {
		assertDoesNotThrow(() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, semanticInformation, correctnessInformation));
	}

	@ParameterizedTest
	@DisplayName("Using invalid actualVotingOptions, throws a FailedValidationException.")
	@ValueSource(strings = { " a  b", "abc  ", "apéosidvnbq13458zœ¶@¼←“þ“ ¢@]œ“→”@µ€ĸ@{þ", "<ycx", " sfasdfa", "pk23]", "asdacà!32", " a p2o3m",
			"<xyz>" })
	void invalidXMLTokenForActualVotingOptions(final String actualVotingOption) {
		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, semanticInformation, correctnessInformation));

		assertEquals(String.format("The given string does not comply with the required format. [string: %s, format: ^[\\w\\-]{1,50}$].",
						actualVotingOption),
				Throwables.getRootCause(failedValidationException).getMessage());
	}

	@ParameterizedTest
	@DisplayName("Using valid actualVotingOptions.")
	@ValueSource(strings = { "aposidvnbq13458z", "ab", "vaner82", "xyz", "a_token", "another-token" })
	void validXMLTokenForActualVotingOptions(final String actualVotingOption) {
		assertDoesNotThrow(() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, semanticInformation, correctnessInformation));
	}

	@Test
	void invalidXMLTokenLengthForActualVotingOptions() {
		final String fiftyOne = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXY";
		final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
				() -> new PrimesMappingTableEntry(fiftyOne, encodedVotingOption, semanticInformation, correctnessInformation));

		assertEquals(
				"The given string does not comply with the required format. [string: abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXY, format: ^[\\w\\-]{1,50}$].",
				Throwables.getRootCause(failedValidationException).getMessage());
	}
}
