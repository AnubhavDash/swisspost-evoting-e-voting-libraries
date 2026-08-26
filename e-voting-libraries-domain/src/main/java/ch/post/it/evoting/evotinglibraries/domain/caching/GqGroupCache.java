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

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Singleton lookup cache holding the different {@link GqGroup}s.
 */
// Intentional singleton design.
@SuppressWarnings("java:S6548")
public class GqGroupCache {

	private static final Logger LOGGER = LoggerFactory.getLogger(GqGroupCache.class);

	private static final GqGroupCache INSTANCE = new GqGroupCache();
	private static final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
	private static final Map<GqGroupCacheKey, GqGroup> GQ_GROUPS = new ConcurrentHashMap<>();

	private GqGroupCache() {
		// Intentionally left blank.
	}

	public static GqGroupCache getInstance() {
		return INSTANCE;
	}

	/**
	 * Puts a new {@link GqGroup} in the cache if not already present.
	 * <p>
	 * This method must not be called from user-controlled source.
	 *
	 * @param key   the key for which to add a {@code GqGroup}. Must be non-null.
	 * @param value the {@code GqGroup} to add. Must be non-null.
	 * @throws NullPointerException if any parameter is {@code null}.
	 */
	public void put(final GqGroupCacheKey key, final GqGroup value) {
		checkNotNull(key);
		checkNotNull(value);

		GQ_GROUPS.putIfAbsent(key, value);
	}

	/**
	 * Puts a new {@link GqGroup} in the cache if not already present. The cache key is derived internally from the {@code GqGroup}.
	 * <p>
	 * This method must not be called from user-controlled source.
	 *
	 * @param gqGroup the {@code GqGroup} to add. Must be non-null.
	 * @throws NullPointerException if {@code GqGroup} is {@code null}.
	 */
	public void putGqGroup(final GqGroup gqGroup) {
		checkNotNull(gqGroup);

		final JsonNode encryptionGroupNode = jsonMapper.readTree(jsonMapper.writeValueAsBytes(gqGroup));
		final GqGroupCache.GqGroupCacheKey gqGroupCacheKey = deriveCacheKey(encryptionGroupNode);

		put(gqGroupCacheKey, gqGroup);
	}

	/**
	 * Gets an {@link Optional} containing the {@link GqGroup} if the given {@code key} is in the cache, otherwise returns {@link Optional#empty()}
	 *
	 * @param key the key for which to get the Gq group.
	 * @return either an optional containing the Gq group or an empty optional.
	 * @throws NullPointerException if {@code key} is {@code null}.
	 */
	public Optional<GqGroup> get(final GqGroupCacheKey key) {
		checkNotNull(key);

		return Optional.ofNullable(GQ_GROUPS.get(key));
	}

	/**
	 * Gets a {@link GqGroup} from the cache. This method is typically meant to be used from a Jackson deserializer in order to avoid the
	 * {@code GqGroup} instantiation when deserializing payloads.
	 * <p>
	 * This method doesn't add a new {@code GqGroup} to the cache if it is not present.
	 *
	 * @param context     the deserialization context. Must be non-null.
	 * @param gqGroupNode the JSON node containing the {@code GqGroup}. Must be non-null.
	 * @return either the {@code GqGroup} from the cache or a new one deserialized here.
	 * @throws NullPointerException if any parameter is {@code null}.
	 */
	public GqGroup getGqGroupFromContext(final DeserializationContext context, final JsonNode gqGroupNode) {
		checkNotNull(context);
		checkNotNull(gqGroupNode);

		final GqGroupCacheKey key = deriveCacheKey(gqGroupNode);

		final GqGroup gqGroup = GQ_GROUPS.get(key);

		if (gqGroup != null) {
			return gqGroup;
		} else {
			LOGGER.info("GqGroup not in cache. Instantiating a new one.");
			return context.readTreeAsValue(gqGroupNode, GqGroup.class);
		}
	}

	/**
	 * Gets the number of {@link GqGroup} currently in the cache.
	 *
	 * @return the number of {@code GqGroup} in the cache.
	 */
	public int size() {
		return GQ_GROUPS.size();
	}

	/**
	 * Creates a cache key from a {@link GqGroup} JSON node.
	 *
	 * @param gqGroupNode the JSON node containing the {@code GqGroup}. Must be non-null.
	 * @return the cache key.
	 * @throws NullPointerException if {@code gqGroupNode} is {@code null}.
	 */
	public GqGroupCacheKey deriveCacheKey(final JsonNode gqGroupNode) {
		checkNotNull(gqGroupNode);

		final String p = gqGroupNode.get("p").asString();
		final String q = gqGroupNode.get("q").asString();
		final String g = gqGroupNode.get("g").asString();

		return new GqGroupCacheKey(p, q, g);
	}

	/**
	 * Record holding the serialized form of p,q and g of a {@link GqGroup}.
	 *
	 * @param p the serialized form of p. Must be non-null.
	 * @param q the serialized form of q. Must be non-null.
	 * @param g the serialized form of g. Must be non-null.
	 */
	public record GqGroupCacheKey(String p, String q, String g) {

		/**
		 * @throws NullPointerException if any parameter is {@code null}.
		 */
		public GqGroupCacheKey {
			checkNotNull(p);
			checkNotNull(q);
			checkNotNull(g);
		}
	}

}
