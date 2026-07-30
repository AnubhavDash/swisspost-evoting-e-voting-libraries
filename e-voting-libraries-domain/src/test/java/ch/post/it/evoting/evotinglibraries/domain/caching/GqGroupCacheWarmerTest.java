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
package ch.post.it.evoting.evotinglibraries.domain.caching;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache.GqGroupCacheKey;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@DisplayName("GqGroupCacheWarmer")
class GqGroupCacheWarmerTest extends TestGroupSetup {

	private static final GqGroupCache cache = GqGroupCache.getInstance();
	private static final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();

	private static GqGroupCacheKey gqGroupKey;
	private static GqGroupCacheKey otherGqGroupKey;

	@BeforeAll
	static void setUpAll() {
		final JsonNode gqGroupNode = jsonMapper.readTree(jsonMapper.writeValueAsBytes(gqGroup));
		final JsonNode otherGqGroupNode = jsonMapper.readTree(jsonMapper.writeValueAsBytes(otherGqGroup));
		gqGroupKey = cache.deriveCacheKey(gqGroupNode);
		otherGqGroupKey = cache.deriveCacheKey(otherGqGroupNode);
	}

	@Nested
	@DisplayName("constructor with")
	class ConstructorTest {

		@Test
		@DisplayName("null supplier throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> new GqGroupCacheWarmer(null));
		}

		@Test
		@DisplayName("valid supplier does not throw")
		void validSupplier() {
			assertDoesNotThrow(() -> new GqGroupCacheWarmer(() -> ImmutableList.of(gqGroup)));
		}
	}

	@Nested
	@DisplayName("static warmUpCaches with")
	class WarmUpCachesStaticTest {

		@Test
		@DisplayName("null group throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> GqGroupCacheWarmer.warmUpCaches(null, true, false));
		}

		@Test
		@DisplayName("both flags disabled does not throw")
		void bothDisabled() {
			assertDoesNotThrow(() -> GqGroupCacheWarmer.warmUpCaches(gqGroup, false, false));
		}

		@Test
		@DisplayName("deserialization enabled populates cache")
		void deserializationOnly() {
			GqGroupCacheWarmer.warmUpCaches(gqGroup, true, false);

			final Optional<GqGroup> result = cache.get(gqGroupKey);
			assertTrue(result.isPresent());
		}

		@Test
		@DisplayName("both flags enabled does not throw")
		void bothEnabled() {
			assertDoesNotThrow(() -> GqGroupCacheWarmer.warmUpCaches(gqGroup, true, true));
		}
	}

	@Nested
	@DisplayName("instance warmUpCaches with")
	class WarmUpCachesInstanceTest {

		@Test
		@DisplayName("empty supplier does not throw")
		void emptySupplier() {
			final GqGroupCacheWarmer warmer = new GqGroupCacheWarmer(ImmutableList::of);
			assertDoesNotThrow(() -> warmer.warmUpCaches(true, true));
		}

		@Test
		@DisplayName("supplier with groups populates deserialization cache")
		void supplierWithGroups() {
			final GqGroupCacheWarmer warmer = new GqGroupCacheWarmer(() -> ImmutableList.of(gqGroup, otherGqGroup));

			warmer.warmUpCaches(true, false);

			assertTrue(cache.get(gqGroupKey).isPresent());
			assertTrue(cache.get(otherGqGroupKey).isPresent());
		}

		@Test
		@DisplayName("both flags disabled does not throw")
		void bothDisabled() {
			final GqGroupCacheWarmer warmer = new GqGroupCacheWarmer(() -> ImmutableList.of(gqGroup));
			assertDoesNotThrow(() -> warmer.warmUpCaches(false, false));
		}
	}
}
