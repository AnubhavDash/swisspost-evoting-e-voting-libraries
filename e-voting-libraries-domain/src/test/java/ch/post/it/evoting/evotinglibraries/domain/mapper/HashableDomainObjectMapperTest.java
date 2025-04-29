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
package ch.post.it.evoting.evotinglibraries.domain.mapper;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigInteger;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

class HashableDomainObjectMapperTest {
	private final ObjectMapper mapper = HashableDomainObjectMapper.getNewInstance();

	@Nested
	class HashableBigIntegerTest {
		private final HashableBigInteger hashableBigInteger = HashableBigInteger.from(BigInteger.ONE);
		private final String serializedHashableBigInteger = "1";

		@Test
		void testSerialize() {
			final String serialized = assertDoesNotThrow(() -> mapper.writeValueAsString(hashableBigInteger));
			assertEquals("1", serialized);
		}

		@Test
		void testDeserialize() {
			final HashableBigInteger deserialized = assertDoesNotThrow(
					() -> mapper.readValue(serializedHashableBigInteger, HashableBigInteger.class));
			 assertEquals(hashableBigInteger.toHashableForm(), deserialized.toHashableForm());
		}

		@Test
		void testCycle() throws JsonProcessingException {
			final String serialized = mapper.writeValueAsString(hashableBigInteger);
			assertEquals(hashableBigInteger.toHashableForm(), mapper.readValue(serialized, HashableBigInteger.class).toHashableForm());
		}
	}

	@Nested
	class HashableStringTest {
		private final HashableString hashableString = HashableString.from("string");
		private final String serializedHashableString = "\"string\"";

		@Test
		void testSerialize() {
			final String serialized = assertDoesNotThrow(() -> mapper.writeValueAsString(hashableString));
			assertEquals(serializedHashableString, serialized);
		}

		@Test
		void testDeserialize() {
			final HashableString deserialized = assertDoesNotThrow(() -> mapper.readValue(serializedHashableString, HashableString.class));
			assertEquals(hashableString.toHashableForm(), deserialized.toHashableForm());
		}

		@Test
		void testCycle() throws JsonProcessingException {
			final String serialized = mapper.writeValueAsString(hashableString);
			assertEquals(hashableString.toHashableForm(), mapper.readValue(serialized, HashableString.class).toHashableForm());
		}
	}

	@Nested
	class HashableListTest {
		private final HashableList hashableList = HashableList.of(
				HashableList.of(
						HashableList.of(
								HashableList.of(
										HashableString.from("806f52e6-9d49-4906-b2a8-7c89dfdf53e2|fbed7bf6-a7ed-3812-bb0c-22e449aa4f96"),
										HashableBigInteger.from(BigInteger.valueOf(37)),
										HashableString.from(
												"BLANK|Wollen Sie den ersten «**Vorschlag**» annehmen?|Acceptez-vous la première «**proposition**» ?|accettate la prima «**proposta**» ?|acceptar l’emprima «**proposta**» ?|Leer|Blanc|Bianco|Vid"),
										HashableString.from("806f52e6-9d49-4906-b2a8-7c89dfdf53e2")
								)
						)
				)
		);

		private final String serializedHashableString = """
				[[[[\
				"806f52e6-9d49-4906-b2a8-7c89dfdf53e2|fbed7bf6-a7ed-3812-bb0c-22e449aa4f96",\
				37,\
				"BLANK|Wollen Sie den ersten «**Vorschlag**» annehmen?|Acceptez-vous la première «**proposition**» ?|accettate la prima «**proposta**» ?|acceptar l’emprima «**proposta**» ?|Leer|Blanc|Bianco|Vid",\
				"806f52e6-9d49-4906-b2a8-7c89dfdf53e2"\
				]]]]""";

		@Test
		void testSerialize() {
			final String serialized = assertDoesNotThrow(() -> mapper.writeValueAsString(hashableList));
			assertEquals(serializedHashableString, serialized);
		}

		@Test
		void testDeserialize() {
			final HashableList deserializedHashableList = assertDoesNotThrow(() -> mapper.readValue(serializedHashableString, HashableList.class));
			final ImmutableList<? extends Hashable> level1 = deserializedHashableList.toHashableForm();
			final ImmutableList<? extends Hashable> level2 = (ImmutableList<? extends Hashable>) level1.get(0).toHashableForm();
			final ImmutableList<? extends Hashable> level3 = (ImmutableList<? extends Hashable>) level2.get(0).toHashableForm();
			final ImmutableList<? extends Hashable> level4 = (ImmutableList<? extends Hashable>) level3.get(0).toHashableForm();
			assertEquals(1, level1.size());
			assertEquals(1, level2.size());
			assertEquals(1, level3.size());
			assertEquals(4, level4.size());
			assertEquals("806f52e6-9d49-4906-b2a8-7c89dfdf53e2|fbed7bf6-a7ed-3812-bb0c-22e449aa4f96", level4.get(0).toHashableForm());
			assertEquals(BigInteger.valueOf(37), level4.get(1).toHashableForm());
			assertEquals(
					"BLANK|Wollen Sie den ersten «**Vorschlag**» annehmen?|Acceptez-vous la première «**proposition**» ?|accettate la prima «**proposta**» ?|acceptar l’emprima «**proposta**» ?|Leer|Blanc|Bianco|Vid",
					level4.get(2).toHashableForm());
			assertEquals("806f52e6-9d49-4906-b2a8-7c89dfdf53e2", level4.get(3).toHashableForm());
		}
	}

}
