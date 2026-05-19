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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;

@DisplayName("A PrimesMappingTableEntry created with")
class PrimesMappingTableEntryTest extends TestGroupSetup {

	private static ActualVotingOption actualVotingOption;
	private static PrimeGqElement encodedVotingOption;
	private static SemanticInformation semanticInformation;
	private static CorrectnessInformation correctnessInformation;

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
	@DisplayName("a null actual voting option, throws a NullPointerException.")
	void nullActualVotingOption() {
		assertThrows(NullPointerException.class,
				() -> new PrimesMappingTableEntry(null, encodedVotingOption, semanticInformation, correctnessInformation));
	}

	@Test
	@DisplayName("a null encoded voting option, throws a NullPointerException.")
	void nullEncodedVotingOption() {
		assertThrows(NullPointerException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, null, semanticInformation, correctnessInformation));
	}

	@Test
	@DisplayName("a null semantic information, throws a NullPointerException.")
	void nullSemantic() {
		assertThrows(NullPointerException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, null, correctnessInformation));
	}

	@Test
	@DisplayName("a null correctness information, throws a NullPointerException.")
	void nullCorrectnessInformation() {
		assertThrows(NullPointerException.class,
				() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, semanticInformation, null));
	}

	@Test
	@DisplayName("non-null values does not throw.")
	void withNonNullValuesDoesNotThrow() {
		assertDoesNotThrow(() -> new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption, semanticInformation, correctnessInformation));
	}
}
