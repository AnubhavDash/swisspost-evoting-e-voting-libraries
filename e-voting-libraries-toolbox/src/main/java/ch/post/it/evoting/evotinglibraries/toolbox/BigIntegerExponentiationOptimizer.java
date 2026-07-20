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

import static com.google.common.base.Preconditions.checkNotNull;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.BaseTSD;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinNT;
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
		startPurgerDaemon(Duration.ofSeconds(14400));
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
	 */
	public <T> T processWithOptimization(final Supplier<T> operation, final GqElement base, final GqGroup modulus, final
	BigIntegersOptimizations.BlockWidth blockWidth) {
		checkNotNull(operation);
		checkNotNull(base);
		checkNotNull(modulus);
		checkNotNull(blockWidth);

		if (addOptimization(base, modulus, blockWidth)) {
			try {
				return operation.get();
			} finally {
				removeOptimization(base, modulus);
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
	 */
	public boolean addOptimization(final GqElement base, final GqGroup modulus, final BigIntegersOptimizations.BlockWidth blockWidth) {
		checkNotNull(base);
		checkNotNull(modulus);
		checkNotNull(blockWidth);

		if (isOptimized(base, modulus)) {
			return true;
		}

		final BigIntegersOptimizationsCacheKey cacheKey = new BigIntegersOptimizationsCacheKey(base.getValue(), modulus.getP());
		if (hasEnoughMemoryToCache()) {
			BigIntegersOptimizations.prepareFixedBaseOptimizations(cacheKey, blockWidth);
			LOGGER.debug("Fixed-base optimizations added. [cacheKey: {}, blockWidth: {}]", cacheKey, blockWidth);
			return true;
		} else {
			LOGGER.debug("Cannot add fixed-base optimizations due to memory shortage. [cacheKey: {}]", cacheKey);
			return false;
		}
	}

	/**
	 * Removes from cache the fixed-base optimizations for the given base and releases the memory.
	 *
	 * @param base    the base for which the fixed-base optimizations should be removed. Must be non-null.
	 * @param modulus the modulus for the given base. Must be non-null.
	 */
	public void removeOptimization(final GqElement base, final GqGroup modulus) {
		checkNotNull(base);
		checkNotNull(modulus);
		final BigIntegersOptimizationsCacheKey cacheKey = new BigIntegersOptimizationsCacheKey(base.getValue(), modulus.getP());
		BigIntegersOptimizations.releaseFixedBaseOptimizations(cacheKey);
		LOGGER.debug("Fixed-base optimizations released. [cacheKey: {}]", cacheKey);

		releaseMemory();
	}

	/**
	 * Checks if the fixed-base optimizations for the given base exist.
	 *
	 * @param base    the base for which the fixed-base optimizations should be checked. Must be non-null.
	 * @param modulus the modulus for the given base. Must be non-null.
	 * @return true if the fixed-base optimizations for the given base exist, false otherwise.
	 */
	public boolean isOptimized(final GqElement base, final GqGroup modulus) {
		checkNotNull(base);
		checkNotNull(modulus);
		final BigIntegersOptimizationsCacheKey cacheKey = new BigIntegersOptimizationsCacheKey(base.getValue(), modulus.getP());
		return BigIntegersOptimizations.existsFixedBaseOptimizations(cacheKey);
	}

	/**
	 * Calculates the possible number of cache keys that can be stored in cache based on the desired block width and the available memory.
	 *
	 * @param blockWidth the block width to use for the fixed-base optimizations. Must be non-null.
	 * @return the possible number of cache keys that can be stored in cache, 0 if not enough free memory available for cache.
	 */
	public long calculatePossibleNumberOfCacheKeys(final BigIntegersOptimizations.BlockWidth blockWidth) {
		final long freeMemorySize = osMXBean.getFreeMemorySize();
		return Math.floorDiv(freeMemorySize, blockWidth.getMemoryUsage());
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

	private void startPurgerDaemon(final Duration purgerScheduler) {
		Thread.startVirtualThread(() -> {
			boolean active = true;
			while (active) {
				try {
					Thread.sleep(purgerScheduler);

					releaseMemory();

					final long freeMemorySize = osMXBean.getFreeMemorySize();
					final long totalMemorySize = osMXBean.getTotalMemorySize();
					LOGGER.debug("Memory status [%OSUsed: {}]", 100 * (totalMemorySize - freeMemorySize) / totalMemorySize);
				} catch (final InterruptedException _) {
					LOGGER.warn("The cleanup scheduled task does not run anymore.");
					active = false;
					Thread.currentThread().interrupt();
				}
			}
		});
	}

	@SuppressWarnings("java:S1215") // Allow usage of explicit garbage collector
	private void releaseMemory() {
		LOGGER.debug("Force to release the memory.");
		System.gc();
		if (Platform.isWindows()) {
			final WinNT.HANDLE handle = Win32Kernel.INSTANCE.GetCurrentProcess();
			if (!Win32Kernel.INSTANCE.SetProcessWorkingSetSize(handle, new BaseTSD.SIZE_T(-1L), new BaseTSD.SIZE_T(-1L))) {
				LOGGER.warn("Unable to set process working set size to -1!. [Kernel32ErrorCode: {}]", Win32Kernel.INSTANCE.GetLastError());
			}
		} else if (Platform.isLinux()) {
			CLibrary.INSTANCE.malloc_trim(0);
		}
	}

	@SuppressWarnings("java:S100") // Allow the usage of short names for interfaces mapping native libraries
	private interface Win32Kernel extends Kernel32 {
		Win32Kernel INSTANCE = Native.load("kernel32", Win32Kernel.class);

		HANDLE GetCurrentProcess();

		boolean SetProcessWorkingSetSize(HANDLE hProcess, SIZE_T min, SIZE_T max);

		int GetLastError();
	}

	@SuppressWarnings("java:S100") // Allow the usage of short names for interfaces mapping native libraries
	private interface CLibrary extends com.sun.jna.Library {
		CLibrary INSTANCE = Native.load("c", CLibrary.class);

		int malloc_trim(long pad);
	}
}
