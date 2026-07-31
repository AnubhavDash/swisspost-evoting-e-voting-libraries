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
package ch.post.it.evoting.evotinglibraries.toolbox;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.lang.management.ManagementFactory;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sun.management.OperatingSystemMXBean;

import ch.post.it.evoting.cryptoprimitives.internal.math.BigIntegersOptimizationsEventPublisher;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizationsCacheKey;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizationsEvent;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

public class BigIntegerExponentiationOptimizer {

	private static final Logger LOGGER = LoggerFactory.getLogger(BigIntegerExponentiationOptimizer.class);

	private final OperatingSystemMXBean osMXBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
	private final long minFreeMemoryToKeepForSystem;
	private final int minPercentFreeMemoryToKeepForSystem;
	private final BigIntegersOptimizations.BlockWidth gqGroupBlockWidth;

	public BigIntegerExponentiationOptimizer(final BigIntegersOptimizations.BlockWidth gqGroupBlockWidth) {
		this.minFreeMemoryToKeepForSystem = 2_000_000_000L;
		this.minPercentFreeMemoryToKeepForSystem = 10;
		this.gqGroupBlockWidth = gqGroupBlockWidth;

		subscribeToOptimizationsEvent();
	}

	/**
	 * Processes the given operation with the fixed-base optimizations for the given base. The optimizations are released at the end.
	 *
	 * @param operation  the operation to process. Must be non-null.
	 * @param base       the base for which the fixed-base optimizations should be prepared, put in cache and cleaned. Must be non-null.
	 * @param modulus    the modulus for the given base. Must be non-null.
	 * @param blockWidth the block width to use for the fixed-base optimizations. Must be non-null.
	 * @param <T>        the operation result type.
	 * @return the operation result.
	 * @throws NullPointerException if any parameter is {@code null}.
	 */
	public <T> T processWithOptimization(final Supplier<T> operation, final GqElement base, final GqGroup modulus,
			final BigIntegersOptimizations.BlockWidth blockWidth) {

		checkNotNull(operation);
		checkNotNull(base);
		checkNotNull(modulus);
		checkNotNull(blockWidth);

		return processWithOptimization(operation, List.of(base), modulus, blockWidth);
	}

	/**
	 * Processes the given operation with the fixed-base optimizations for the given bases. The optimizations are released at the end.
	 *
	 * @param operation  the operation to process. Must be non-null.
	 * @param bases      the bases for which the fixed-base optimizations should be prepared, put in cache and cleaned. Must be non-null and
	 *                   non-empty.
	 * @param modulus    the modulus for the given bases. Must be non-null.
	 * @param blockWidth the block width to use for the fixed-base optimizations. Must be non-null.
	 * @param <T>        the operation result type.
	 * @return the operation result.
	 * @throws NullPointerException     if any parameter is {@code null}.
	 * @throws IllegalArgumentException if {@code bases} is empty.
	 */
	public <T> T processWithOptimization(final Supplier<T> operation, final Collection<GqElement> bases, final GqGroup modulus,
			final BigIntegersOptimizations.BlockWidth blockWidth) {

		checkNotNull(operation);
		checkNotNull(bases);
		checkNotNull(modulus);
		checkNotNull(blockWidth);
		checkArgument(!bases.isEmpty(), "The bases to optimize must not be empty.");

		if (addOptimization(bases, modulus, blockWidth)) {
			try {
				return operation.get();
			} finally {
				removeOptimization(bases, modulus);
			}
		} else {
			return operation.get();
		}
	}

	/**
	 * Prepares and puts in cache the fixed-base optimizations for the given base.
	 *
	 * @param base       the base for which the fixed-base optimizations should be prepared. Must be non-null.
	 * @param modulus    the modulus for the given base. Must be non-null.
	 * @param blockWidth the block width to use for the fixed-base optimizations. Must be non-null.
	 * @return {@code true} if the fixed-base optimization was added, {@code false} otherwise.
	 */
	public boolean addOptimization(final GqElement base, final GqGroup modulus, final BigIntegersOptimizations.BlockWidth blockWidth) {
		checkNotNull(base);
		checkNotNull(modulus);
		checkNotNull(blockWidth);

		return addOptimization(List.of(base), modulus, blockWidth);
	}

	/**
	 * Prepares and puts in cache the fixed-base optimizations for the given bases. Bases which are already optimized are skipped. The memory check is
	 * performed once for the whole batch: either the fixed-base optimizations are prepared for all the not yet optimized bases, or for none of them.
	 *
	 * @param bases      the bases for which the fixed-base optimizations should be prepared. Must be non-null and non-empty.
	 * @param modulus    the modulus for the given bases. Must be non-null.
	 * @param blockWidth the block width to use for the fixed-base optimizations. Must be non-null.
	 * @return {@code true} if the fixed-base optimization was added, {@code false} otherwise.
	 * @throws NullPointerException     if any parameter is {@code null}.
	 * @throws IllegalArgumentException if {@code bases} is empty.
	 */
	public boolean addOptimization(final Collection<GqElement> bases, final GqGroup modulus, final BigIntegersOptimizations.BlockWidth blockWidth) {
		checkNotNull(bases);
		checkNotNull(modulus);
		checkNotNull(blockWidth);
		checkArgument(!bases.isEmpty(), "The bases to optimize must not be empty.");

		final List<GqElement> basesToOptimize = bases.stream()
				.distinct()
				.filter(base -> !isOptimized(base, modulus))
				.toList();

		if (basesToOptimize.isEmpty()) {
			return true;
		}

		if (!hasEnoughMemoryToCache()) {
			LOGGER.debug("Cannot add fixed-base optimizations due to memory shortage. [basesCount: {}]", basesToOptimize.size());
			return false;
		}

		basesToOptimize.forEach(base -> {
			final BigIntegersOptimizationsCacheKey cacheKey = new BigIntegersOptimizationsCacheKey(base.getValue(), modulus.getP());
			BigIntegersOptimizations.prepareFixedBaseOptimizations(cacheKey, blockWidth);
			LOGGER.debug("Fixed-base optimizations added. [cacheKey: {}, blockWidth: {}]", cacheKey, blockWidth);
		});

		return true;
	}

	/**
	 * Removes from cache the fixed-base optimizations for the given base.
	 *
	 * @param base    the base for which the fixed-base optimizations should be removed. Must be non-null.
	 * @param modulus the modulus for the given base. Must be non-null.
	 * @throws NullPointerException if any parameter is {@code null}.
	 */
	public void removeOptimization(final GqElement base, final GqGroup modulus) {
		checkNotNull(base);
		checkNotNull(modulus);

		removeOptimization(List.of(base), modulus);
	}

	/**
	 * Removes from cache the fixed-base optimizations for the given bases.
	 *
	 * @param bases   the bases for which the fixed-base optimizations should be removed. Must be non-null and non-empty.
	 * @param modulus the modulus for the given bases. Must be non-null.
	 * @throws NullPointerException     if any parameter is {@code null}.
	 * @throws IllegalArgumentException if {@code bases} is empty.
	 */
	public void removeOptimization(final Collection<GqElement> bases, final GqGroup modulus) {
		checkNotNull(bases);
		checkNotNull(modulus);
		checkArgument(!bases.isEmpty(), "The bases to release must not be empty.");

		bases.stream()
				.distinct()
				.forEach(base -> {
					final BigIntegersOptimizationsCacheKey cacheKey = new BigIntegersOptimizationsCacheKey(base.getValue(), modulus.getP());
					BigIntegersOptimizations.releaseFixedBaseOptimizations(cacheKey);
					LOGGER.debug("Fixed-base optimizations released. [cacheKey: {}]", cacheKey);
				});
	}

	/**
	 * Checks if the fixed-base optimizations for the given base exist.
	 *
	 * @param base    the base for which the fixed-base optimizations should be checked. Must be non-null.
	 * @param modulus the modulus for the given base. Must be non-null.
	 * @return {@code true} if the fixed-base optimizations for the given base exist, {@code false} otherwise.
	 * @throws NullPointerException if any parameter is {@code null}.
	 */
	public boolean isOptimized(final GqElement base, final GqGroup modulus) {
		checkNotNull(base);
		checkNotNull(modulus);

		final BigIntegersOptimizationsCacheKey cacheKey = new BigIntegersOptimizationsCacheKey(base.getValue(), modulus.getP());

		return BigIntegersOptimizations.existsFixedBaseOptimizations(cacheKey);
	}

	/**
	 * Subscribes to the {@link BigIntegersOptimizationsEventPublisher} to listen for {@link BigIntegersOptimizationsEvent}.
	 * <ul>
	 *     <li>If the event type is a {@link BigIntegersOptimizationsEvent.EventType#GQ_GROUP_CREATION} then prepares fixed-base optimizations for the GqGroup.</li>
	 *     <li>If the event type is a {@link BigIntegersOptimizationsEvent.EventType#CACHE_REQUEST} then does nothing.</li>
	 * </ul>
	 */
	private void subscribeToOptimizationsEvent() {
		BigIntegersOptimizations.subscribeBigIntegersOptimizationsEvent(this, event -> {
			if (event.type() == BigIntegersOptimizationsEvent.EventType.GQ_GROUP_CREATION) {
				if (hasEnoughMemoryToCache()) {
					BigIntegersOptimizations.prepareFixedBaseOptimizations(event.bigIntegersOptimizationsCacheKey(), gqGroupBlockWidth);
					LOGGER.info("Fixed-base optimizations added for the GqGroup. [blockWidth: {}]", gqGroupBlockWidth);
				} else {
					LOGGER.warn("Cannot add fixed-base optimizations for the GqGroup due to memory shortage.");
				}
			}
		});
	}

	private boolean hasEnoughMemoryToCache() {
		final long freeMemorySize = osMXBean.getFreeMemorySize();
		final long totalMemorySize = osMXBean.getTotalMemorySize();

		return freeMemorySize > minFreeMemoryToKeepForSystem && (100 * freeMemorySize / totalMemorySize) > minPercentFreeMemoryToKeepForSystem;
	}
}
