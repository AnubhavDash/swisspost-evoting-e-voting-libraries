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
package ch.post.it.evoting.evotinglibraries.domain.mapper;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;

class DomainObjectMapperTest {
	private final ObjectMapper mapper = DomainObjectMapper.getNewInstance();

	@Nested
	class ImmutableByteArrayTest {
		private final ImmutableByteArray byteArray = ImmutableByteArray.of((byte) 0x01, (byte) 0x02, (byte) 0x03);
		private final String serializedByteArray = """
				[1,2,3]
				""";

		@Test
		void testSerialize() {
			assertDoesNotThrow(() -> mapper.writeValueAsString(byteArray));
		}

		@Test
		void testDeserialize() {
			assertDoesNotThrow(() -> mapper.readValue(serializedByteArray, ImmutableByteArray.class));
		}

		@Test
		void testCycle() throws JsonProcessingException {
			final String serialized = mapper.writeValueAsString(byteArray);
			assertEquals(byteArray, mapper.readValue(serialized, ImmutableByteArray.class));
			assertArrayEquals(byteArray.elements(), mapper.readValue(serialized, byte[].class));
		}
	}

	@Nested
	class ImmutableListTest {
		private final ImmutableList<String> list = ImmutableList.of("a", "b", "c");
		private final String serializedList = """
				["a","b","c"]
				""";

		@Test
		void testSerialize() {
			assertDoesNotThrow(() -> mapper.writeValueAsString(list));
		}

		@Test
		void testDeserialize() {
			assertDoesNotThrow(() -> mapper.readValue(serializedList, ImmutableList.class));
		}

		@Test
		void testCycle() throws JsonProcessingException {
			final String serialized = mapper.writeValueAsString(list);
			assertEquals(list, mapper.readValue(serialized, ImmutableList.class));
			assertEquals(list.asList(), mapper.readValue(serialized, List.class));
		}
	}

	@Nested
	class ImmutableMapTest {
		private final ImmutableMap<String, Integer> map = ImmutableMap.of("one", 1, "two", 2);
		private final String serializedMap = """
				{"one":1,"two":2}
				""";

		@Test
		void testSerialize() {
			assertDoesNotThrow(() -> mapper.writeValueAsString(map));
		}

		@Test
		void testDeserialize() {
			assertDoesNotThrow(() -> mapper.readValue(serializedMap, ImmutableMap.class));
		}

		@Test
		void testCycle() throws JsonProcessingException {
			final String serialized = mapper.writeValueAsString(map);
			assertEquals(map, mapper.readValue(serialized, ImmutableMap.class));
			assertEquals(map.asMap(), mapper.readValue(serialized, Map.class));
		}
	}

	@Nested
	class ImmutableSetTest {
		private final ImmutableSet<String> set = ImmutableSet.of("a", "b", "c");
		private final String serializedSet = """
				["a","b","c"]
				""";

		@Test
		void testSerialize() {
			assertDoesNotThrow(() -> mapper.writeValueAsString(set));
		}

		@Test
		void testDeserialize() {
			assertDoesNotThrow(() -> mapper.readValue(serializedSet, ImmutableSet.class));
		}

		@Test
		void testCycle() throws JsonProcessingException {
			final String serialized = mapper.writeValueAsString(set);
			assertEquals(set, mapper.readValue(serialized, ImmutableSet.class));
			assertEquals(set.asSet(), mapper.readValue(serialized, Set.class));
		}
	}

}
