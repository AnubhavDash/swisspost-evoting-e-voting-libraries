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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache.GqGroupCacheKey;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@DisplayName("GqGroupCache")
class GqGroupCacheTest extends TestGroupSetup {

	private static final GqGroupCache cache = GqGroupCache.getInstance();
	private static final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();

	private static JsonNode gqGroupNode;
	private static JsonNode otherGqGroupNode;
	private static GqGroupCacheKey gqGroupKey;
	private static GqGroupCacheKey otherGqGroupKey;

	@BeforeAll
	static void setUpAll() {
		gqGroupNode = jsonMapper.readTree(jsonMapper.writeValueAsBytes(gqGroup));
		otherGqGroupNode = jsonMapper.readTree(jsonMapper.writeValueAsBytes(otherGqGroup));
		gqGroupKey = cache.deriveCacheKey(gqGroupNode);
		otherGqGroupKey = cache.deriveCacheKey(otherGqGroupNode);
	}

	@Test
	@DisplayName("size returns number of cached groups")
	void sizeReturnsNumberOfCachedGroups() {
		int sizeBefore = cache.size();

		final boolean present = cache.get(gqGroupKey).isPresent();
		final boolean otherPresent = cache.get(otherGqGroupKey).isPresent();

		cache.putGqGroup(gqGroup);
		if (!present) {
			assertEquals(cache.size(), sizeBefore + 1);
			sizeBefore = cache.size();
		} else {
			assertEquals(cache.size(), sizeBefore);
		}

		cache.putGqGroup(otherGqGroup);
		if (!otherPresent) {
			assertEquals(cache.size(), sizeBefore + 1);
		} else {
			assertEquals(cache.size(), sizeBefore);
		}

		assertEquals(2, cache.size());
	}

	@Nested
	@DisplayName("put with")
	class PutTest {

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> cache.put(null, gqGroup));
			assertThrows(NullPointerException.class, () -> cache.put(gqGroupKey, null));
		}

		@Test
		@DisplayName("valid parameters stores and retrieves group")
		void validParams() {
			cache.put(gqGroupKey, gqGroup);

			final Optional<GqGroup> result = cache.get(gqGroupKey);
			assertTrue(result.isPresent());
			assertSame(gqGroup, result.get());
		}

		@Test
		@DisplayName("second put with same key does not overwrite")
		void putIfAbsent() {
			cache.put(gqGroupKey, gqGroup);
			cache.put(gqGroupKey, otherGqGroup);

			final Optional<GqGroup> result = cache.get(gqGroupKey);
			assertTrue(result.isPresent());
			assertSame(gqGroup, result.get());
		}
	}

	@Nested
	@DisplayName("putGqGroup with")
	class PutGqGroupTest {

		@Test
		@DisplayName("null group throws NullPointerException")
		void nullParam() {
			assertThrows(NullPointerException.class, () -> cache.putGqGroup(null));
		}

		@Test
		@DisplayName("valid group stores and can be retrieved via derived key")
		void validGroup() {
			cache.putGqGroup(gqGroup);

			final Optional<GqGroup> result = cache.get(gqGroupKey);
			assertTrue(result.isPresent());
			assertEquals(gqGroup, result.get());
		}
	}

	@Nested
	@DisplayName("get with")
	class GetTest {

		@Test
		@DisplayName("null key throws NullPointerException")
		void nullParam() {
			assertThrows(NullPointerException.class, () -> cache.get(null));
		}

		@Test
		@DisplayName("present key returns Optional with value")
		void presentKey() {
			cache.put(gqGroupKey, gqGroup);

			final Optional<GqGroup> result = cache.get(gqGroupKey);
			assertTrue(result.isPresent());
		}

		@Test
		@DisplayName("absent key returns empty Optional")
		void absentKey() {
			final GqGroupCacheKey key = new GqGroupCacheKey("absent_p", "absent_q", "absent_g");
			final Optional<GqGroup> result = cache.get(key);
			assertTrue(result.isEmpty());
		}
	}

	@Nested
	@DisplayName("getGqGroupFromContext with")
	class GetGqGroupFromContextTest {

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			final DeserializationContext context = mock(DeserializationContext.class);
			assertThrows(NullPointerException.class, () -> cache.getGqGroupFromContext(null, gqGroupNode));
			assertThrows(NullPointerException.class, () -> cache.getGqGroupFromContext(context, null));
		}

		@Test
		@DisplayName("group in cache returns cached instance")
		void groupInCache() {
			cache.putGqGroup(gqGroup);
			final DeserializationContext context = mock(DeserializationContext.class);

			final GqGroup result = cache.getGqGroupFromContext(context, gqGroupNode);
			assertSame(gqGroup, result);
		}

		@Test
		@DisplayName("group not in cache falls back to deserialization")
		void groupNotInCache() {
			final DeserializationContext context = mock(DeserializationContext.class);
			when(context.readTreeAsValue(otherGqGroupNode, GqGroup.class)).thenReturn(otherGqGroup);

			final GqGroup result = cache.getGqGroupFromContext(context, otherGqGroupNode);
			assertEquals(otherGqGroup, result);
		}
	}

	@Nested
	@DisplayName("deriveCacheKey with")
	class DeriveCacheKeyTest {

		@Test
		@DisplayName("null node throws NullPointerException")
		void nullParam() {
			assertThrows(NullPointerException.class, () -> cache.deriveCacheKey(null));
		}

		@Test
		@DisplayName("valid node extracts p, q, g correctly")
		void validNode() {
			final GqGroupCacheKey key = cache.deriveCacheKey(gqGroupNode);

			assertEquals(gqGroupNode.get("p").asString(), key.p());
			assertEquals(gqGroupNode.get("q").asString(), key.q());
			assertEquals(gqGroupNode.get("g").asString(), key.g());
		}

		@Test
		@DisplayName("same group always produces same key")
		void deterministic() {
			final GqGroupCacheKey key1 = cache.deriveCacheKey(gqGroupNode);
			assertEquals(gqGroupKey, key1);
		}

		@Test
		@DisplayName("different groups produce different keys")
		void differentGroups() {
			final GqGroupCacheKey key1 = cache.deriveCacheKey(gqGroupNode);
			final GqGroupCacheKey key2 = cache.deriveCacheKey(otherGqGroupNode);
			assertNotEquals(key1, key2);
		}
	}

	@Nested
	@DisplayName("GqGroupCacheKey with")
	class GqGroupCacheKeyTest {

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> new GqGroupCacheKey(null, "q", "g"));
			assertThrows(NullPointerException.class, () -> new GqGroupCacheKey("p", null, "g"));
			assertThrows(NullPointerException.class, () -> new GqGroupCacheKey("p", "q", null));
		}

		@Test
		@DisplayName("equal values produce equal keys")
		void equality() {
			final GqGroupCacheKey key1 = new GqGroupCacheKey("p", "q", "g");
			final GqGroupCacheKey key2 = new GqGroupCacheKey("p", "q", "g");

			assertEquals(key1, key2);
			assertEquals(key1.hashCode(), key2.hashCode());
		}
	}

	@Nested
	@DisplayName("concurrency")
	class ConcurrencyTest {

		@Test
		@DisplayName("concurrent putGqGroup calls do not throw")
		void concurrentPut() throws InterruptedException {
			final int threadCount = 10;
			final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
			final CountDownLatch latch = new CountDownLatch(threadCount);
			final AtomicInteger failures = new AtomicInteger(0);

			for (int i = 0; i < threadCount; i++) {
				executor.submit(() -> {
					try {
						cache.putGqGroup(gqGroup);
						cache.putGqGroup(otherGqGroup);
					} catch (final Exception _) {
						failures.incrementAndGet();
					} finally {
						latch.countDown();
					}
				});
			}

			assertTrue(latch.await(10, TimeUnit.SECONDS));
			executor.shutdown();
			assertEquals(0, failures.get());
		}
	}
}
