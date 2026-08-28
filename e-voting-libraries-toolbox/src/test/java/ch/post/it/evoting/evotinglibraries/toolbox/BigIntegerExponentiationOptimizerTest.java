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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.lang.management.ManagementFactory;
import java.math.BigInteger;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.sun.management.OperatingSystemMXBean;

import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizations.BlockWidth;
import ch.post.it.evoting.cryptoprimitives.math.BigIntegersOptimizationsCacheKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

@DisplayName("BigIntegerExponentiationOptimizer")
class BigIntegerExponentiationOptimizerTest {

	private static final BlockWidth BLOCK_WIDTH = BlockWidth.STANDARD;
	private static final long ENOUGH_FREE_MEMORY = 100_000_000_000L;
	private static final long INSUFFICIENT_FREE_MEMORY = 1_000_000_000L;
	private static final long LOW_RATIO_FREE_MEMORY = 5_000_000_000L;
	private static final long TOTAL_MEMORY = 200_000_000_000L;
	private static final String OPERATION_RESULT = "result";

	private static GqGroup gqGroup;
	private static GqElement baseTwo;
	private static GqElement baseFour;

	private Set<BigIntegersOptimizationsCacheKey> nativeCache;
	private OperatingSystemMXBean osBean;
	private MockedStatic<ManagementFactory> managementFactoryMock;
	private MockedStatic<BigIntegersOptimizations> optimizationsMock;

	private BigIntegerExponentiationOptimizer optimizer;

	@BeforeAll
	static void setUpAll() {
		gqGroup = new GqGroup(BigInteger.valueOf(23), BigInteger.valueOf(11), BigInteger.valueOf(2));
		baseTwo = GqElement.GqElementFactory.fromValue(BigInteger.valueOf(2), gqGroup);
		baseFour = GqElement.GqElementFactory.fromValue(BigInteger.valueOf(4), gqGroup);
	}

	@BeforeEach
	void setUp() {
		nativeCache = new HashSet<>();

		osBean = mock(OperatingSystemMXBean.class);
		when(osBean.getFreeMemorySize()).thenReturn(ENOUGH_FREE_MEMORY);
		when(osBean.getTotalMemorySize()).thenReturn(TOTAL_MEMORY);

		managementFactoryMock = mockStatic(ManagementFactory.class, CALLS_REAL_METHODS);
		managementFactoryMock.when(ManagementFactory::getOperatingSystemMXBean).thenReturn(osBean);

		optimizationsMock = mockStatic(BigIntegersOptimizations.class);
		optimizationsMock.when(() -> BigIntegersOptimizations.existsFixedBaseOptimizations(any()))
				.thenAnswer(invocation -> nativeCache.contains(invocation.getArgument(0)));
		optimizationsMock.when(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(any(), any()))
				.thenAnswer(invocation -> {
					nativeCache.add(invocation.getArgument(0));
					return null;
				});
		optimizationsMock.when(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(any()))
				.thenAnswer(invocation -> {
					nativeCache.remove(invocation.getArgument(0));
					return null;
				});

		optimizer = new BigIntegerExponentiationOptimizer(BLOCK_WIDTH);
	}

	@AfterEach
	void tearDown() {
		optimizationsMock.close();
		managementFactoryMock.close();
	}

	private static BigIntegersOptimizationsCacheKey keyOf(final GqElement base) {
		return new BigIntegersOptimizationsCacheKey(base.getValue(), gqGroup.getP());
	}

	@Nested
	@DisplayName("addOptimization with")
	class AddOptimizationTest {

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> optimizer.addOptimization((GqElement) null, gqGroup, BLOCK_WIDTH));
			assertThrows(NullPointerException.class, () -> optimizer.addOptimization((Collection<GqElement>) null, gqGroup, BLOCK_WIDTH));
			assertThrows(NullPointerException.class, () -> optimizer.addOptimization(baseTwo, null, BLOCK_WIDTH));
			assertThrows(NullPointerException.class, () -> optimizer.addOptimization(baseTwo, gqGroup, null));
		}

		@Test
		@DisplayName("empty bases throws IllegalArgumentException")
		void emptyBasesThrows() {
			final Collection<GqElement> noBases = List.of();

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> optimizer.addOptimization(noBases, gqGroup, BLOCK_WIDTH));

			assertEquals("The bases to optimize must not be empty.", exception.getMessage());
		}

		@Test
		@DisplayName("a base not yet cached prepares its native table once and returns true")
		void firstReferencePreparesNativeTableOnce() {
			final boolean added = optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			assertTrue(added);
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseTwo), BLOCK_WIDTH), times(1));
			assertTrue(optimizer.isOptimized(baseTwo, gqGroup));
		}

		@Test
		@DisplayName("duplicate bases prepare each distinct native table once")
		void distinctBasesArePreparedOncePerBase() {
			final boolean added = optimizer.addOptimization(List.of(baseTwo, baseTwo, baseFour), gqGroup, BLOCK_WIDTH);

			assertTrue(added);
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseTwo), BLOCK_WIDTH), times(1));
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseFour), BLOCK_WIDTH), times(1));
			assertTrue(optimizer.isOptimized(baseTwo, gqGroup));
			assertTrue(optimizer.isOptimized(baseFour, gqGroup));
		}

		@Test
		@DisplayName("an externally owned optimization is reused, not prepared again")
		void externallyOwnedOptimizationIsNotPrepared() {
			nativeCache.add(keyOf(baseTwo));

			final boolean added = optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			assertTrue(added);
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseTwo), BLOCK_WIDTH), never());
		}

		@Test
		@DisplayName("a memory shortage prevents preparation and returns false")
		void memoryShortageReturnsFalseAndDoesNotPrepare() {
			when(osBean.getFreeMemorySize()).thenReturn(INSUFFICIENT_FREE_MEMORY);

			final boolean added = optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			assertFalse(added);
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(any(), any()), never());
		}

		@Test
		@DisplayName("an already held base is reused and returns true even under memory shortage")
		void alreadyHeldBaseIsReusedDespiteMemoryShortage() {
			assertTrue(optimizer.addOptimization(baseTwo, gqGroup, BLOCK_WIDTH));

			when(osBean.getFreeMemorySize()).thenReturn(INSUFFICIENT_FREE_MEMORY);

			final boolean added = optimizer.addOptimization(baseTwo, gqGroup, BLOCK_WIDTH);

			assertTrue(added);
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseTwo), BLOCK_WIDTH), times(1));
		}

		@Test
		@DisplayName("a low free-memory ratio prevents preparation and returns false")
		void lowFreeMemoryRatioReturnsFalseAndDoesNotPrepare() {
			when(osBean.getFreeMemorySize()).thenReturn(LOW_RATIO_FREE_MEMORY);

			final boolean added = optimizer.addOptimization(baseTwo, gqGroup, BLOCK_WIDTH);

			assertFalse(added);
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(any(), any()), never());
		}

		@Test
		@DisplayName("a base seen as present then absent is not prepared without a memory check")
		void concurrentReleaseDoesNotBypassMemoryCheck() {
			when(osBean.getFreeMemorySize()).thenReturn(INSUFFICIENT_FREE_MEMORY);
			optimizationsMock.when(() -> BigIntegersOptimizations.existsFixedBaseOptimizations(keyOf(baseTwo)))
					.thenReturn(true, false);

			optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseTwo), BLOCK_WIDTH), never());
		}

		@Test
		@DisplayName("a memory shortage on any base rolls the whole batch back and returns false")
		void memoryShortageOnAnyBaseRollsBackTheWholeBatch() {
			when(osBean.getFreeMemorySize()).thenReturn(ENOUGH_FREE_MEMORY, INSUFFICIENT_FREE_MEMORY);

			final boolean added = optimizer.addOptimization(List.of(baseTwo, baseFour), gqGroup, BLOCK_WIDTH);

			assertFalse(added);
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseTwo), BLOCK_WIDTH), times(1));
			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseTwo)), times(1));
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseFour), BLOCK_WIDTH), never());
			assertFalse(optimizer.isOptimized(baseTwo, gqGroup));
			assertFalse(optimizer.isOptimized(baseFour, gqGroup));
		}

		@Test
		@DisplayName("a batch that fails for one base leaves a base concurrently held by another caller intact")
		void failedBatchLeavesConcurrentlyPreparedBaseIntact() {
			when(osBean.getFreeMemorySize()).thenReturn(ENOUGH_FREE_MEMORY, INSUFFICIENT_FREE_MEMORY);
			assertFalse(optimizer.addOptimization(List.of(baseTwo, baseFour), gqGroup, BLOCK_WIDTH));

			when(osBean.getFreeMemorySize()).thenReturn(ENOUGH_FREE_MEMORY);
			assertTrue(optimizer.addOptimization(baseFour, gqGroup, BLOCK_WIDTH));

			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseFour)), never());
			assertFalse(optimizer.isOptimized(baseTwo, gqGroup));
			assertTrue(optimizer.isOptimized(baseFour, gqGroup));
		}
	}

	@Nested
	@DisplayName("removeOptimization with")
	class RemoveOptimizationTest {

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> optimizer.removeOptimization((GqElement) null, gqGroup));
			assertThrows(NullPointerException.class, () -> optimizer.removeOptimization((Collection<GqElement>) null, gqGroup));
			assertThrows(NullPointerException.class, () -> optimizer.removeOptimization(baseTwo, null));
		}

		@Test
		@DisplayName("empty bases throws IllegalArgumentException")
		void emptyBasesThrows() {
			final Collection<GqElement> noBases = List.of();

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> optimizer.removeOptimization(noBases, gqGroup));

			assertEquals("The bases to release must not be empty.", exception.getMessage());
		}

		@Test
		@DisplayName("the last reference releases the native table")
		void releasesNativeTableWhenLastReferenceRemoved() {
			optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			optimizer.removeOptimization(List.of(baseTwo), gqGroup);

			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseTwo)), times(1));
			assertFalse(optimizer.isOptimized(baseTwo, gqGroup));
		}

		@Test
		@DisplayName("a base that was never added is left untouched")
		void untrackedBaseIsLeftUntouched() {
			optimizer.removeOptimization(List.of(baseTwo), gqGroup);

			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(any()), never());
		}

		@Test
		@DisplayName("releasing more times than added releases the native table only once")
		void extraReleaseIsNoOp() {
			optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			optimizer.removeOptimization(List.of(baseTwo), gqGroup);
			optimizer.removeOptimization(List.of(baseTwo), gqGroup);

			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseTwo)), times(1));
		}

		@Test
		@DisplayName("a shared native table is released only after its last holder is gone")
		void doesNotReleaseSharedTableUntilLastHolderRemoved() {
			// First holder (e.g. a ballot box) prepares the shared native table.
			optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);
			// Second holder (e.g. a concurrently decrypting ballot box) reuses the same native table.
			optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseTwo), BLOCK_WIDTH), times(1));

			// The first holder finishes: the table must not be released while the second holder still uses it.
			optimizer.removeOptimization(List.of(baseTwo), gqGroup);

			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseTwo)), never());
			assertTrue(optimizer.isOptimized(baseTwo, gqGroup));

			// The last holder finishes: only now is the native table released.
			optimizer.removeOptimization(List.of(baseTwo), gqGroup);

			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseTwo)), times(1));
			assertFalse(optimizer.isOptimized(baseTwo, gqGroup));
		}

		@Test
		@DisplayName("an externally owned optimization is never released")
		void externallyOwnedOptimizationIsNotReleased() {
			nativeCache.add(keyOf(baseTwo));
			optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			optimizer.removeOptimization(List.of(baseTwo), gqGroup);

			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseTwo)), never());
			assertTrue(optimizer.isOptimized(baseTwo, gqGroup));
		}
	}

	@Nested
	@DisplayName("processWithOptimization with")
	class ProcessWithOptimizationTest {

		private final Supplier<String> operation = () -> OPERATION_RESULT;

		@Test
		@DisplayName("empty bases throws IllegalArgumentException")
		void emptyBasesThrows() {
			final Collection<GqElement> noBases = List.of();

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> optimizer.processWithOptimization(operation, noBases, gqGroup, BLOCK_WIDTH));

			assertEquals("The bases to optimize must not be empty.", exception.getMessage());
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> optimizer.processWithOptimization(null, baseTwo, gqGroup, BLOCK_WIDTH));
			assertThrows(NullPointerException.class, () -> optimizer.processWithOptimization(operation, (GqElement) null, gqGroup, BLOCK_WIDTH));
			assertThrows(NullPointerException.class, () -> optimizer.processWithOptimization(operation, baseTwo, null, BLOCK_WIDTH));
			assertThrows(NullPointerException.class, () -> optimizer.processWithOptimization(operation, baseTwo, gqGroup, null));
		}

		@Test
		@DisplayName("valid parameters runs the operation, prepares and releases the optimization")
		void runsOperationAndReleasesOptimization() {
			final String result = optimizer.processWithOptimization(operation, baseTwo, gqGroup, BLOCK_WIDTH);

			assertEquals(OPERATION_RESULT, result);
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseTwo), BLOCK_WIDTH), times(1));
			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseTwo)), times(1));
			assertFalse(optimizer.isOptimized(baseTwo, gqGroup));
		}

		@Test
		@DisplayName("an operation that throws still releases the optimization")
		void releasesOptimizationWhenOperationThrows() {
			final Supplier<String> throwingOperation = () -> {
				throw new IllegalStateException("operation failed");
			};

			assertThrows(IllegalStateException.class, () -> optimizer.processWithOptimization(throwingOperation, baseTwo, gqGroup, BLOCK_WIDTH));

			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseTwo)), times(1));
			assertFalse(optimizer.isOptimized(baseTwo, gqGroup));
		}

		@Test
		@DisplayName("a memory shortage still runs the operation without any optimization")
		void runsWithoutOptimizationOnMemoryShortage() {
			when(osBean.getFreeMemorySize()).thenReturn(INSUFFICIENT_FREE_MEMORY);

			final String result = optimizer.processWithOptimization(operation, baseTwo, gqGroup, BLOCK_WIDTH);

			assertEquals(OPERATION_RESULT, result);
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(any(), any()), never());
			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(any()), never());
		}

		@Test
		@DisplayName("does not release a shared native table still used by a concurrent holder")
		void keepsSharedTableAliveForConcurrentHolder() {
			// A concurrent holder (e.g. another ballot box decrypting in parallel) already uses the shared native table.
			optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			final String result = optimizer.processWithOptimization(() -> {
				// The shared native table must remain available for the whole duration of the operation.
				assertTrue(optimizer.isOptimized(baseTwo, gqGroup));
				return OPERATION_RESULT;
			}, baseTwo, gqGroup, BLOCK_WIDTH);

			assertEquals(OPERATION_RESULT, result);
			// The table must be prepared only once and never released while the concurrent holder still uses it.
			optimizationsMock.verify(() -> BigIntegersOptimizations.prepareFixedBaseOptimizations(keyOf(baseTwo), BLOCK_WIDTH), times(1));
			optimizationsMock.verify(() -> BigIntegersOptimizations.releaseFixedBaseOptimizations(keyOf(baseTwo)), never());
			assertTrue(optimizer.isOptimized(baseTwo, gqGroup));
		}
	}

	@Nested
	@DisplayName("isOptimized with")
	class IsOptimizedTest {

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> optimizer.isOptimized(null, gqGroup));
			assertThrows(NullPointerException.class, () -> optimizer.isOptimized(baseTwo, null));
		}

		@Test
		@DisplayName("reflects the presence of the optimization in the native cache")
		void reflectsPresenceInNativeCache() {
			assertFalse(optimizer.isOptimized(baseTwo, gqGroup));

			optimizer.addOptimization(List.of(baseTwo), gqGroup, BLOCK_WIDTH);

			assertTrue(optimizer.isOptimized(baseTwo, gqGroup));
		}
	}
}
