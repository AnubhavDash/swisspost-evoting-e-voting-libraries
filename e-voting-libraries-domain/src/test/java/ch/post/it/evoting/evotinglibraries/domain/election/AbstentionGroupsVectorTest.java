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

import java.math.BigInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

import tools.jackson.databind.json.JsonMapper;

@DisplayName("AbstentionGroupsVector")
class AbstentionGroupsVectorTest extends TestGroupSetup {

	private static final ZqGroup Z_2 = new ZqGroup(BigInteger.TWO);
	private static ZqGroupGenerator z2GroupGenerator;

	@BeforeAll
	static void setUpAll() {
		z2GroupGenerator = new ZqGroupGenerator(Z_2);
	}

	@Test
	@DisplayName("serialization produces same JSON as underlying values")
	void serialization() {
		final GroupVector<ZqElement, ZqGroup> value = z2GroupGenerator.genRandomZqElementVector(3);
		final AbstentionGroupsVector abstentionGroupsVector = new AbstentionGroupsVector(value);

		final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
		final String json = jsonMapper.writeValueAsString(abstentionGroupsVector);

		assertEquals(jsonMapper.writeValueAsString(value), json);
	}

	@Test
	@DisplayName("serialization round-trip preserves values")
	void serializationRoundTrip() {
		final GroupVector<ZqElement, ZqGroup> values = z2GroupGenerator.genRandomZqElementVector(3);
		final AbstentionGroupsVector abstentionGroupsVector = new AbstentionGroupsVector(values);

		final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
		final String json = jsonMapper.writeValueAsString(abstentionGroupsVector);

		final AbstentionGroupsVector deserialized = jsonMapper.readValue(json, AbstentionGroupsVector.class);

		assertEquals(abstentionGroupsVector, deserialized);
	}

	@Nested
	@DisplayName("constructed with")
	class ConstructorTest {

		private GroupVector<ZqElement, ZqGroup> values;

		@BeforeEach
		void setUp() {
			final int size = randomService.genRandomInteger(1, 11);
			values = z2GroupGenerator.genRandomZqElementVector(size);
		}

		@Test
		@DisplayName("valid parameters does not throw")
		void validParams() {
			assertDoesNotThrow(() -> new AbstentionGroupsVector(values));
		}

		@Test
		@DisplayName("null parameter throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> new AbstentionGroupsVector(null));
		}

		@Test
		@DisplayName("empty vector throws IllegalArgumentException")
		void emptyVector() {
			final GroupVector<ZqElement, ZqGroup> emptyVector = GroupVector.of();
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new AbstentionGroupsVector(emptyVector));
			assertEquals("The abstention groups vector must not be empty.", exception.getMessage());
		}

		@Test
		@DisplayName("vector with group of order different from 2 throws IllegalArgumentException")
		void wrongGroup() {
			final GroupVector<ZqElement, ZqGroup> wrongGroupVector = zqGroupGenerator.genRandomZqElementVector(3);
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new AbstentionGroupsVector(wrongGroupVector));
			assertEquals("The group of the abstention groups vector must be of order 2.", exception.getMessage());
		}
	}

}
