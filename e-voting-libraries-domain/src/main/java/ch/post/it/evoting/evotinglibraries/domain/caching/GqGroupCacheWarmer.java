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

import java.math.BigInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.internal.math.BigIntegersOptimizationsEventPublisher;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

public class GqGroupCacheWarmer {

	private static final Logger LOGGER = LoggerFactory.getLogger(GqGroupCacheWarmer.class);

	private final GqGroupSupplier gqGroupSupplier;

	public GqGroupCacheWarmer(final GqGroupSupplier gqGroupSupplier) {
		this.gqGroupSupplier = checkNotNull(gqGroupSupplier);
	}

	public static void warmUpCaches(final GqGroup gqGroup, final boolean deserializationCacheEnabled, final boolean vmgjCacheEnabled) {
		checkNotNull(gqGroup);

		if (!deserializationCacheEnabled && !vmgjCacheEnabled) {
			LOGGER.warn("Both deserialization cache and VMGJ cache are disabled. No cache warmup done.");
			return;
		}

		if (deserializationCacheEnabled) {
			// Put the Gq group in the deserialization cache.
			GqGroupCache.getInstance().putGqGroup(gqGroup);
			LOGGER.debug("Added new Gq group in deserialization cache. [Gq group: {}]", gqGroup);
		}

		if (vmgjCacheEnabled) {
			// Put the Gq group in the VMGJ fixed-base optimizations cache.
			final BigInteger g = gqGroup.getGenerator().getValue();
			final BigInteger p = gqGroup.getP();

			BigIntegersOptimizationsEventPublisher.INSTANCE.publishGqGroupCreationEvent(g, p);
			LOGGER.debug("Added new Gq group in VMGJ cache. [Gq group: {}]", gqGroup);
		}
	}

	/**
	 * Warms up the {@link GqGroupCache} for deserialization and the native VMGJ fixed-base optimization cache.
	 *
	 * @param deserializationCacheEnabled whether to warm up the deserialization cache.
	 * @param vmgjCacheEnabled            whether to warm up the VMGJ cache.
	 */
	public void warmUpCaches(final boolean deserializationCacheEnabled, final boolean vmgjCacheEnabled) {
		final ImmutableList<GqGroup> allGqGroups = gqGroupSupplier.getAllGqGroups();

		if (allGqGroups.isEmpty()) {
			LOGGER.info("No Gq group found in database. No cache warmup done.");
			return;
		}

		allGqGroups.forEach(gqGroup -> {
			warmUpCaches(gqGroup, deserializationCacheEnabled, vmgjCacheEnabled);
		});

		LOGGER.info("Created caches for Gq groups. [number of groups: {}]", allGqGroups.size());
	}

}
