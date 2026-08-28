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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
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
	private final Map<BigIntegersOptimizationsCacheKey, Integer> optimizationReferenceCounts = new ConcurrentHashMap<>();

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
	 * Adds a reference to the fixed-base optimizations for the given bases, atomically for the whole batch: either every base is retained, or none
	 * is. The first reference to a base prepares its native table; further references to the same base (including from concurrent callers) reuse it.
	 * The memory check, the reference count update and the native preparation of each base are performed atomically per cache key, so a native table
	 * is never prepared without enough free memory.
	 * <p>
	 * If a base cannot be prepared because of a memory shortage, every reference already added by this call is released again and the method returns
	 * {@code false}. When it returns {@code true} the caller holds a reference to every base and must release them with exactly one matching
	 * {@link #removeOptimization(Collection, GqGroup)} call for the same bases; when it returns {@code false} the caller holds no reference and must
	 * not release anything.
	 *
	 * @param bases      the bases for which the fixed-base optimizations should be prepared. Must be non-null and non-empty.
	 * @param modulus    the modulus for the given bases. Must be non-null.
	 * @param blockWidth the block width to use for the fixed-base optimizations. Must be non-null.
	 * @return {@code true} if the references were added for every base; {@code false} if a required optimization could not be prepared because of a
	 * memory shortage, in which case no reference is left added.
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
				.toList();

		final List<GqElement> retainedBases = new ArrayList<>();
		for (final GqElement base : basesToOptimize) {
			if (!retainOptimization(base, modulus, blockWidth)) {
				// A base could not be prepared. Roll back every reference already added by this call, so that the call leaves nothing behind and its
				// caller never has to release bases it does not own.
				retainedBases.forEach(retainedBase -> releaseOptimization(retainedBase, modulus));
				LOGGER.debug("Cannot add fixed-base optimizations. [basesCount: {}]", basesToOptimize.size());
				return false;
			}
			retainedBases.add(base);
		}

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
	 * Removes a reference to the fixed-base optimizations for the given bases. The native table of a base is released only once its last reference is
	 * removed. Bases that this optimizer does not track (never added, or prepared externally) are left untouched.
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
				.forEach(base -> releaseOptimization(base, modulus));
	}

	/**
	 * Increments the reference count for the given base and prepares its fixed-base optimizations if this optimizer holds the first reference to it.
	 * <p>
	 * The memory check, the reference count update and the underlying native preparation are performed atomically per cache key, so that concurrent
	 * callers sharing the same base prepare the native table exactly once, only observe it once it is ready, and never prepare it without enough free
	 * memory, even if its native table was released by its last holder just before this retention.
	 *
	 * @param base       the base to retain. Must be non-null.
	 * @param modulus    the modulus for the given base. Must be non-null.
	 * @param blockWidth the block width to use for the fixed-base optimizations. Must be non-null.
	 * @return {@code true} if the base is optimized for this caller, either because this optimizer prepared or reused its native table, or because
	 * the table is owned externally; {@code false} if a new native table had to be prepared but could not be because of a memory shortage.
	 */
	private boolean retainOptimization(final GqElement base, final GqGroup modulus,
			final BigIntegersOptimizations.BlockWidth blockWidth) {

		final AtomicBoolean retained = new AtomicBoolean(true);

		optimizationReferenceCounts.compute(cacheKey(base, modulus), (key, referenceCount) -> {
			if (referenceCount == null) {
				// Key is not present in map.

				if (BigIntegersOptimizations.existsFixedBaseOptimizations(key)) {
					// The optimization already exists but was prepared outside of this optimizer. This optimizer must not take ownership of them,
					// otherwise it would later release optimizations it did not prepare.
					return null;
				}

				if (!hasEnoughMemoryToCache()) {
					retained.set(false);
					LOGGER.debug("Cannot add fixed-base optimizations due to memory shortage. [cacheKey: {}, blockWidth: {}]", key, blockWidth);
					return null;
				}

				BigIntegersOptimizations.prepareFixedBaseOptimizations(key, blockWidth);
				LOGGER.debug("Fixed-base optimizations added. [cacheKey: {}, blockWidth: {}]", key, blockWidth);
				return 1;

			} else {
				// Key is already present in map. Increment the reference counter.
				return referenceCount + 1;
			}
		});

		return retained.get();
	}

	/**
	 * Decrements the reference count for the given base and releases its fixed-base optimizations once this optimizer holds no more reference to it.
	 * <p>
	 * The reference count update and the underlying native release are performed atomically per cache key, so that the native table is released
	 * exactly once and only after the last holder is gone. Bases that this optimizer does not track (never added, or owned externally) are left
	 * untouched.
	 *
	 * @param base    the base to release. Must be non-null.
	 * @param modulus the modulus for the given base. Must be non-null.
	 */
	private void releaseOptimization(final GqElement base, final GqGroup modulus) {
		optimizationReferenceCounts.computeIfPresent(cacheKey(base, modulus), (key, referenceCount) -> {
			if (referenceCount == 1) {
				BigIntegersOptimizations.releaseFixedBaseOptimizations(key);
				LOGGER.debug("Fixed-base optimizations released. [cacheKey: {}]", key);
				return null;
			}
			return referenceCount - 1;
		});
	}

	private static BigIntegersOptimizationsCacheKey cacheKey(final GqElement base, final GqGroup modulus) {
		return new BigIntegersOptimizationsCacheKey(base.getValue(), modulus.getP());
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

		return BigIntegersOptimizations.existsFixedBaseOptimizations(cacheKey(base, modulus));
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
