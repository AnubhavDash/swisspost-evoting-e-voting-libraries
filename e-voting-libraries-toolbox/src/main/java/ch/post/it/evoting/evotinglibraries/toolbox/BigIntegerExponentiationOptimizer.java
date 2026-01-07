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
package ch.post.it.evoting.evotinglibraries.toolbox;

import static com.google.common.base.Preconditions.checkNotNull;

import java.lang.management.ManagementFactory;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.BaseTSD;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinNT;
import com.sun.management.OperatingSystemMXBean;

import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizationsCacheKey;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizationsEvent;

public class BigIntegerExponentiationOptimizer {

	private static final Logger LOGGER = LoggerFactory.getLogger(BigIntegerExponentiationOptimizer.class);
	private final OperatingSystemMXBean osMXBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

	private final long minFreeMemoryToKeepForSystem;
	private final int minPercentFreeMemoryToKeepForSystem;

	private final Cache<BigIntegersOptimizationsCacheKey, CacheExpirationInfo> cache;

	private final Cache<BigIntegersOptimizationsCacheKey, AtomicLong> counter;

	public BigIntegerExponentiationOptimizer() {
		this(2_000_000_000L, 10, Duration.ofSeconds(120), Duration.ofSeconds(120), 20, Duration.ofSeconds(5));
	}

	public BigIntegerExponentiationOptimizer(final long minFreeMemoryToKeepForSystem, final int minPercentFreeMemoryToKeepForSystem,
			final Duration dynamicCacheDuration, final Duration purgerScheduler, final int requiredCalculationsToCache,
			final Duration requiredCalculationsToCacheTimeslotInSec) {

		this.minFreeMemoryToKeepForSystem = minFreeMemoryToKeepForSystem;
		this.minPercentFreeMemoryToKeepForSystem = minPercentFreeMemoryToKeepForSystem;

		this.cache = appendExpirationListener(CacheBuilder.newBuilder()
				.build());

		this.counter = CacheBuilder.newBuilder().expireAfterAccess(requiredCalculationsToCacheTimeslotInSec).build();

		subscribeToOptimizationsEvent(dynamicCacheDuration, requiredCalculationsToCache);

		startPurgerDaemon(purgerScheduler);
	}

	private void subscribeToOptimizationsEvent(final Duration dynamicCacheDuration, final int requiredCalculationsToCache) {
		BigIntegersOptimizations.subscribeBigIntegersOptimizationsEvent(this, event -> {
			if (event.type() == BigIntegersOptimizationsEvent.EventType.CACHE_REQUEST) {
				if (!event.hit() && incrementCounter(event.bigIntegersOptimizationsCacheKey()) == requiredCalculationsToCache) {
					if (hasEnoughMemoryToCache()) {
						cache.put(event.bigIntegersOptimizationsCacheKey(), new CacheExpirationInfo(dynamicCacheDuration, Instant.now()));
						LOGGER.debug("FixedBasedOptimization added. [cacheKey={}]", event.bigIntegersOptimizationsCacheKey());
					} else {
						counter.invalidate(event.bigIntegersOptimizationsCacheKey());
						LOGGER.info("Cannot add FixedBasedOptimization due to memory shortage. [cacheKey={}]",
								event.bigIntegersOptimizationsCacheKey());
					}
				} else if (event.hit()) {
					LOGGER.trace("Already in cache, just updating the last access time to avoid expiration");
					cache.getIfPresent(event.bigIntegersOptimizationsCacheKey());
				}
			} else if (event.type() == BigIntegersOptimizationsEvent.EventType.GQ_GROUP_CREATION) {
				//create a static cache that never expires
				final BigIntegersOptimizations.BlockWidth blockWidth = calculatePossibleBlockWidth(BigIntegersOptimizations.BlockWidth.STANDARD);
				BigIntegersOptimizations.prepareFixedBaseOptimizations(event.bigIntegersOptimizationsCacheKey().base(),
						event.bigIntegersOptimizationsCacheKey().modulus(), blockWidth);
				LOGGER.info("FixedBasedOptimization added for the GqGroup. [blockWidth={}]", blockWidth);
			}
		});
	}

	private BigIntegersOptimizations.BlockWidth calculatePossibleBlockWidth(final BigIntegersOptimizations.BlockWidth minimalBlockWidth) {
		checkNotNull(minimalBlockWidth);
		final long freeMemorySize = osMXBean.getFreeMemorySize();
		for (final BigIntegersOptimizations.BlockWidth blockWidth : Lists.reverse(
				Arrays.stream(BigIntegersOptimizations.BlockWidth.values()).toList())) {
			if (minimalBlockWidth.equals(blockWidth) || freeMemorySize > blockWidth.getMemoryUsage() + minFreeMemoryToKeepForSystem) {
				return blockWidth;
			}
		}
		throw new IllegalStateException("Cannot find block width for free memory");
	}

	@SuppressWarnings("java:S1215") // Allow usage of explicit garbage collector
	private void startPurgerDaemon(final Duration purgerScheduler) {
		Thread.startVirtualThread(() -> {
			boolean active = true;
			while (active) {
				try {
					Thread.sleep(purgerScheduler);

					//cleanup
					cache.cleanUp();
					counter.cleanUp();
					final long cacheSize = cache.size();
					LOGGER.debug("Force to release the memory");
					System.gc();
					releaseMemory();

					final long freeMemorySize = osMXBean.getFreeMemorySize();
					final long totalMemorySize = osMXBean.getTotalMemorySize();
					LOGGER.info("Memory status [%OSUsed: {}, cacheSize: {}]", 100 * (totalMemorySize - freeMemorySize) / totalMemorySize, cacheSize);
				} catch (final InterruptedException _) {
					LOGGER.warn("The cleanup scheduled task does not run anymore.");
					active = false;
					Thread.currentThread().interrupt();
				}
			}
		});
	}

	public void putInCache(final BigIntegersOptimizationsCacheKey cacheKey, final Duration unregisterAfterNonUsed,
			final BigIntegersOptimizations.BlockWidth minimalBlockWidth) {
		try {
			cache.invalidate(cacheKey);
			cache.get(cacheKey, () -> {
				final BigIntegersOptimizations.BlockWidth blockWidth = calculatePossibleBlockWidth(minimalBlockWidth);
				BigIntegersOptimizations.prepareFixedBaseOptimizations(cacheKey.base(), cacheKey.modulus(), blockWidth);
				LOGGER.info("FixedBasedOptimization added. [cacheKey={}, blockWidth={}]", cacheKey, blockWidth);
				return new CacheExpirationInfo(unregisterAfterNonUsed, Instant.now());
			});
		} catch (final ExecutionException e) {
			throw new IllegalStateException("Unable fill the cache", e);
		}
	}

	public void removeFromCache(final BigIntegersOptimizationsCacheKey cacheKey) {
		cache.invalidate(cacheKey);
	}

	public void removeAllFromCache() {
		cache.invalidateAll();
	}

	private long incrementCounter(final BigIntegersOptimizationsCacheKey key) {
		try {
			return counter.get(key, () -> new AtomicLong(0)).incrementAndGet();
		} catch (final ExecutionException e) {
			throw new IllegalArgumentException(e);
		}
	}

	private boolean hasEnoughMemoryToCache() {
		final long freeMemorySize = osMXBean.getFreeMemorySize();
		final long totalMemorySize = osMXBean.getTotalMemorySize();

		return freeMemorySize > minFreeMemoryToKeepForSystem && (100 * freeMemorySize / totalMemorySize) > minPercentFreeMemoryToKeepForSystem;
	}

	@SuppressWarnings("unchecked")
	private Cache<BigIntegersOptimizationsCacheKey, CacheExpirationInfo> appendExpirationListener(
			final Cache<BigIntegersOptimizationsCacheKey, CacheExpirationInfo> original) {
		return (Cache<BigIntegersOptimizationsCacheKey, CacheExpirationInfo>) Proxy.newProxyInstance(Cache.class.getClassLoader(),
				new Class[] { Cache.class },
				(proxy, method, args) -> {
					switch (method.getName()) {
					case "get", "getIfPresent": {
						final BigIntegersOptimizationsCacheKey cacheKey = (BigIntegersOptimizationsCacheKey) args[0];
						final CacheExpirationInfo cacheExpirationInfo = (CacheExpirationInfo) method.invoke(original, cacheKey);
						if (cacheExpirationInfo != null) {
							original.put(cacheKey, new CacheExpirationInfo(cacheExpirationInfo.unregisterAfterNonUsed, Instant.now()));
							LOGGER.trace("Expiration time updated");
						}
						return cacheExpirationInfo;
					}
					case "put": {
						final BigIntegersOptimizationsCacheKey cacheKey = (BigIntegersOptimizationsCacheKey) args[0];
						BigIntegersOptimizations.prepareFixedBaseOptimizations(cacheKey.base(), cacheKey.modulus());
						LOGGER.debug("Adding cache. [key: {}]", cacheKey);
						return method.invoke(original, args);
					}
					case "invalidate": {
						final BigIntegersOptimizationsCacheKey cacheKey = (BigIntegersOptimizationsCacheKey) args[0];
						BigIntegersOptimizations.releaseFixedBaseOperations(cacheKey);
						LOGGER.debug("Removing cache. [key {}]", cacheKey);
						return method.invoke(original, args);
					}
					case "cleanUp": {
						original.asMap().entrySet().stream()
								.filter(e -> e.getValue().lastAccess().plus(e.getValue().unregisterAfterNonUsed()).isBefore(Instant.now()))
								.forEach(e -> {
									BigIntegersOptimizations.releaseFixedBaseOperations(e.getKey());
									original.invalidate(e.getKey());
									LOGGER.trace("Cache expired. [key: {}]", e.getKey());
								});
						return method.invoke(original, args);
					}
					default:
						return method.invoke(original, args);
					}
				});
	}

	private record CacheExpirationInfo(Duration unregisterAfterNonUsed, Instant lastAccess) {
	}

	private void releaseMemory() {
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
