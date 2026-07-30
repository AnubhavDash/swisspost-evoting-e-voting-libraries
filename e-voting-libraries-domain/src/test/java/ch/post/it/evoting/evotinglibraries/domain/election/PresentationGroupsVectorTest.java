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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.internal.math.TestRandomService;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

import tools.jackson.databind.json.JsonMapper;

@DisplayName("PresentationGroupsVector")
class PresentationGroupsVectorTest {

	private static final TestRandomService randomService = new TestRandomService();

	private ImmutableList<Integer> values;

	@BeforeEach
	void setUp() {
		final int size = randomService.genRandomInteger(4, 11);
		values = Stream.concat(
						Stream.generate(() -> 0).limit(size - 3),
						Stream.generate(() -> 1).limit(3))
				.collect(toImmutableList());
	}

	@Test
	@DisplayName("serialization round-trip preserves values")
	void serializationRoundTrip() {
		final PresentationGroupsVector presentationGroupsVector = new PresentationGroupsVector(values);

		final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
		final String json = jsonMapper.writeValueAsString(presentationGroupsVector);

		final PresentationGroupsVector deserialized = jsonMapper.readValue(json, PresentationGroupsVector.class);

		assertEquals(presentationGroupsVector, deserialized);
	}

	@Nested
	@DisplayName("constructed with")
	class ConstructorTest {

		@Test
		@DisplayName("valid parameters does not throw")
		void validParams() {
			assertDoesNotThrow(() -> new PresentationGroupsVector(values));
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> new PresentationGroupsVector(null));
		}

		@Test
		@DisplayName("empty vector throws IllegalArgumentException")
		void emptyVector() {
			final ImmutableList<Integer> emptyVector = ImmutableList.emptyList();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new PresentationGroupsVector(emptyVector));
			assertEquals("The presentation groups vector must not be empty.", exception.getMessage());
		}

		@Test
		@DisplayName("negative values throws IllegalArgumentException")
		void negativeValue() {
			final ImmutableList<Integer> invalidValue = ImmutableList.of(0, -1, 3);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new PresentationGroupsVector(invalidValue));
			assertEquals("The first presentation group must be equal to zero.", exception.getMessage());
		}

		@Test
		@DisplayName("first element not zero throws IllegalArgumentException")
		void firstElementNotZero() {
			final ImmutableList<Integer> invalidValue = ImmutableList.of(1, 2, 3);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new PresentationGroupsVector(invalidValue));
			assertEquals("The first presentation group must be equal to zero.", exception.getMessage());
		}

		@Test
		@DisplayName("vector skipping a values throws IllegalArgumentException")
		void vectorSkipsValue() {
			final ImmutableList<Integer> invalidValue = ImmutableList.of(0, 1, 4);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new PresentationGroupsVector(invalidValue));
			assertEquals("The difference between two consecutive presentation group values must not be greater than 1.", exception.getMessage());
		}

		@Test
		@DisplayName("unsorted values is sorted in ascending order")
		void valueIsSorted() {
			final ImmutableList<Integer> unsorted = ImmutableList.of(2, 1, 2, 0, 1);
			final ImmutableList<Integer> expected = unsorted.stream()
					.sorted()
					.collect(toImmutableList());

			final PresentationGroupsVector presentationGroupsVector = new PresentationGroupsVector(unsorted);

			assertEquals(expected, presentationGroupsVector.values());
		}
	}

}
