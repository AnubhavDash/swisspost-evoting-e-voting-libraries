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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.LatinAlphabet;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;

@SuppressWarnings("java:S117")
@DisplayName("IntegerToWriteInAlgorithm calling integerToWriteIn with")
class IntegerToWriteInAlgorithmTest extends TestGroupSetup {

	private static final IntegerToWriteInAlgorithm algorithm = new IntegerToWriteInAlgorithm();
	private static final Alphabet A_latin = LatinAlphabet.getInstance();
	private static final BigInteger a = BigInteger.valueOf(A_latin.size());

	@Test
	@DisplayName("null encoding throws NullPointerException")
	void nullParams() {
		assertThrows(NullPointerException.class, () -> algorithm.integerToWriteIn(null));
	}

	private static Stream<Arguments> invalidEncodingsProvider() {
		return Stream.of(
				Arguments.of(BigInteger.ZERO),
				Arguments.of(BigInteger.valueOf(-1))
		);
	}

	@ParameterizedTest(name = "x={0}")
	@MethodSource("invalidEncodingsProvider")
	@DisplayName("invalid encoding throws IllegalArgumentException with expected message")
	void invalidEncodingThrows(final BigInteger invalidEncoding) {
		final String expectedMessage = "The encoding value x must be strictly greater than zero.";
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> algorithm.integerToWriteIn(invalidEncoding));
		assertEquals(expectedMessage, exception.getMessage());
	}

	private static Stream<Arguments> deterministicBoundaryProvider() {
		return Stream.of(
				Arguments.of(BigInteger.ONE, A_latin.get(1)),
				Arguments.of(a.subtract(BigInteger.ONE), A_latin.get(a.intValueExact() - 1)),
				Arguments.of(a, "%s%s".formatted(A_latin.get(1), A_latin.get(0))),
				Arguments.of(a.add(BigInteger.ONE), "%s%s".formatted(A_latin.get(1), A_latin.get(1))),
				Arguments.of(a.pow(2).subtract(BigInteger.ONE), "%s%s".formatted(A_latin.get(a.intValueExact() - 1), A_latin.get(a.intValueExact() - 1))),
				Arguments.of(a.pow(2), "%s%s%s".formatted(A_latin.get(1), A_latin.get(0), A_latin.get(0))),
				Arguments.of(a.pow(2).add(BigInteger.ONE), "%s%s%s".formatted(A_latin.get(1), A_latin.get(0), A_latin.get(1)))
		);
	}

	@ParameterizedTest(name = "x={0} -> write-in={1}")
	@MethodSource("deterministicBoundaryProvider")
	@DisplayName("deterministic alphabet boundaries return expected write-ins")
	void specificEncodingsReturnsExpectedWriteIns(final BigInteger x, final String expectedWriteIn) {
		final String writeIn = algorithm.integerToWriteIn(x);
		assertEquals(expectedWriteIn, writeIn);
	}

	@RepeatedTest(100)
	@DisplayName("encoding then decoding returns initial write-in")
	void roundTripReturnsInitialWriteIn() {
		final GqGroup largeGqGroup = GroupTestData.getLargeGqGroup();
		final int size = randomService.genRandomInteger(400);
		final String expected = A_latin.get(randomService.genRandomInteger(A_latin.size() - 1) + 1) + randomService.genRandomString(size, A_latin);
		final BigInteger encoding = writeInToInteger(largeGqGroup, expected).getValue();
		final String actual = algorithm.integerToWriteIn(encoding);

		assertEquals(expected, actual);
	}

	private static Stream<Arguments> exhaustiveAlphabetProvider() {
		return IntStream.range(1, a.intValueExact())
				.mapToObj(rank -> Arguments.of(BigInteger.valueOf(rank), A_latin.get(rank)));
	}

	@ParameterizedTest(name = "rank={0}")
	@MethodSource("exhaustiveAlphabetProvider")
	@DisplayName("every rank in [1,a) maps to corresponding Latin alphabet symbol")
	void exhaustiveAlphabetMapping(final BigInteger rank, final String expectedCharacter) {
		assertEquals(expectedCharacter, algorithm.integerToWriteIn(rank));
	}

	@RepeatedTest(100)
	@DisplayName("random values satisfies invariants")
	void randomValuesDoNotThrow() {
		final BigInteger encoding = BigInteger.valueOf(randomService.genRandomInteger(Integer.MAX_VALUE) + 1);
		final String result = assertDoesNotThrow(() -> algorithm.integerToWriteIn(encoding));

		assertFalse(result.isEmpty());
		result.codePoints().forEach(c -> assertTrue(A_latin.contains(c)));
		assertNotEquals(0, A_latin.indexOf(result.substring(0, 1)));
	}

	@Test
	@DisplayName("very large 4096-bit integer satisfies invariants and has expected length")
	void veryLargeIntegerSatisfiesInvariants() {
		// 2^4096 - 1: a 4096-bit integer with all bits set
		final BigInteger largeEncoding = BigInteger.TWO.pow(4096).subtract(BigInteger.ONE);

		final String result = assertDoesNotThrow(() -> algorithm.integerToWriteIn(largeEncoding));

		assertFalse(result.isEmpty());
		result.codePoints().forEach(c -> assertTrue(A_latin.contains(c)));
		assertNotEquals(0, A_latin.indexOf(result.substring(0, 1)));
	}

	@RepeatedTest(100)
	@DisplayName("repeated calls returns the same value")
	void repeatedCallsReturnsTheSameValue() {
		final BigInteger encoding = BigInteger.valueOf(randomService.genRandomInteger(Integer.MAX_VALUE) + 1);
		final String expected = assertDoesNotThrow(() -> algorithm.integerToWriteIn(encoding));
		final String result = assertDoesNotThrow(() -> algorithm.integerToWriteIn(encoding));

		assertEquals(expected, result);
	}

	protected static ZqElement writeInToInteger(final GqGroup encryptionGroup, final String writeIn) {
		// Context.
		final GqGroup p_q_g = checkNotNull(encryptionGroup);

		// Input.
		final String s = checkNotNull(writeIn);

		// Require.
		final Alphabet A_latin = LatinAlphabet.getInstance();
		final BigInteger a = BigInteger.valueOf(A_latin.size());
		final BigInteger s_length = BigInteger.valueOf(s.length());
		checkArgument(a.pow(s_length.intValue()).compareTo(p_q_g.getQ()) < 0, "The exponential form of a to s_length must be smaller than q.");
		checkArgument(s_length.intValue() > 0, "The character string length must be greater than 0.");
		checkArgument(!s.startsWith(A_latin.get(0)), "The character string must not start with rank 0 character. [rank 0 character: %s]",
				A_latin.get(0));

		// Operation.
		BigInteger x = BigInteger.ZERO;
		for (int i = 0; i < s.length(); i++) {
			final char c = s.charAt(i);
			final BigInteger b = BigInteger.valueOf(A_latin.indexOf(String.valueOf(c)));
			x = x.multiply(a).add(b);
		}

		return ZqElement.create(x, ZqGroup.sameOrderAs(p_q_g));
	}
}
