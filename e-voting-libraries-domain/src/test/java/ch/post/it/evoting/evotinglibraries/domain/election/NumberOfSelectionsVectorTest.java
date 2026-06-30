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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

import tools.jackson.databind.json.JsonMapper;

@DisplayName("NumberOfSelectionsVector")
class NumberOfSelectionsVectorTest extends TestGroupSetup {

	@Test
	@DisplayName("serialization round-trip preserves values")
	void serializationRoundTrip() {
		final ImmutableList<Integer> value = ImmutableList.of(3, 1, 2);
		final NumberOfSelectionsVector numberOfSelectionsVector = new NumberOfSelectionsVector(value);

		final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
		final String json = jsonMapper.writeValueAsString(numberOfSelectionsVector);
		final NumberOfSelectionsVector deserialized = jsonMapper.readValue(json, NumberOfSelectionsVector.class);

		assertEquals(numberOfSelectionsVector, deserialized);
	}

	@Nested
	@DisplayName("constructed with")
	class ConstructorTest {

		private ImmutableList<Integer> value;

		@BeforeEach
		void setUp() {
			final int size = randomService.genRandomInteger(1, 11);
			value = IntStream.range(0, size)
					.mapToObj(i -> randomService.genRandomInteger(1, 101))
					.collect(ImmutableList.toImmutableList());
		}

		@Test
		@DisplayName("valid parameters does not throw")
		void validParams() {
			assertDoesNotThrow(() -> new NumberOfSelectionsVector(value));
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> new NumberOfSelectionsVector(null));
		}

		@Test
		@DisplayName("empty list throws IllegalArgumentException")
		void emptyList() {
			final ImmutableList<Integer> emptyList = ImmutableList.of();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new NumberOfSelectionsVector(emptyList));
			assertEquals("The number of selections vector must not be empty.", exception.getMessage());
		}

		@DisplayName("non positive values")
		@ParameterizedTest(name = "values {0} throws IllegalArgumentException")
		@ValueSource(ints = { 0, -1 })
		void nonPositiveValues(final int nonPositiveValue) {
			final ImmutableList<Integer> invalidList = ImmutableList.of(1, nonPositiveValue, 2);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new NumberOfSelectionsVector(invalidList));
			assertEquals(
					"The number of selections must be strictly greater than zero and smaller than or equal to the maximum supported number of selections. [psi_sup: 150]",
					exception.getMessage());
		}

		@Test
		@DisplayName("values exceeding maximum supported number of selections throws IllegalArgumentException")
		void exceedingMaximum() {
			final ImmutableList<Integer> invalidList = ImmutableList.of(1, 151, 2);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new NumberOfSelectionsVector(invalidList));
			assertEquals(
					"The number of selections must be strictly greater than zero and smaller than or equal to the maximum supported number of selections. [psi_sup: 150]",
					exception.getMessage());
		}
	}
}
