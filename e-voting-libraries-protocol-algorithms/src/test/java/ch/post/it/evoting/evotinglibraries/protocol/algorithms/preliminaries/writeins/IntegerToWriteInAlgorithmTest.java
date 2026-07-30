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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.internal.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.LatinAlphabet;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;

/**
 * Tests of IntegerToWriteInAlgorithm.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("integerToWriteIn with")
class IntegerToWriteInAlgorithmTest extends TestGroupSetup {

	private IntegerToWriteInAlgorithm integerToWriteInAlgorithm;
	private BigInteger x;

	@BeforeAll
	void setUp() {
		integerToWriteInAlgorithm = new IntegerToWriteInAlgorithm();

		x = BigInteger.TWO;
	}

	@Test
	@DisplayName("null input throws NullPointerException")
	void verifyIntegerToWriteInWithNullValues() {
		assertThrows(NullPointerException.class, () -> integerToWriteInAlgorithm.integerToWriteIn(null));
	}

	@Test
	@DisplayName("invalid x throws IllegalArgumentException")
	void verifyIntegerToWriteInWithInvalidX() {
		final BigInteger invalidX = BigInteger.ZERO;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> integerToWriteInAlgorithm.integerToWriteIn(invalidX));
		assertEquals("The encoding value x must be strictly greater than zero.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid values gives expected output")
	void verifyIntegerToWriteInWithValidValues() {
		final String expected = "'"; // ' (U+0027) -> 002
		final String actual = integerToWriteInAlgorithm.integerToWriteIn(x);

		assertEquals(expected, actual);
	}

	@Test
	@DisplayName("all x in [1,q]")
	void verifyIntegerToWriteInDoesNotThrowForXInZeroQ() {
		final GqGroup smallGroup = new GqGroup(BigInteger.valueOf(23), BigInteger.valueOf(11), BigInteger.valueOf(2));
		final BigInteger q = smallGroup.getQ();

		for (BigInteger i = BigInteger.ONE; i.compareTo(q) <= 0; i = i.add(BigInteger.ONE)) {
			final BigInteger xi = i;
			assertDoesNotThrow(() -> integerToWriteInAlgorithm.integerToWriteIn(xi),
					String.format("integerToWriteIn threw for x = %s", xi));
		}
	}

	@ParameterizedTest()
	@MethodSource("cycleArgumentProvider")
	@DisplayName("cycle gives initial value")
	void cycle(final GqGroup gqGroup, final String expected) {
		final BigInteger encoding = writeInToInteger(gqGroup, expected).getValue();
		final String actual = integerToWriteInAlgorithm.integerToWriteIn(encoding);

		assertEquals(expected, actual);
	}

	@ParameterizedTest()
	@MethodSource("jsonFileArgumentProvider")
	@DisplayName("real values gives expected result")
	void verifyIntegerToWriteInWithRealValues(final BigInteger x, final String expected, final String description) {
		final String actual = integerToWriteInAlgorithm.integerToWriteIn(x);

		assertEquals(expected, actual, String.format("assertion failed for: %s", description));
	}

	private Stream<Arguments> jsonFileArgumentProvider() throws IOException {
		final InputStream inputStream = IntegerToWriteInAlgorithmTest.class.getResourceAsStream(
				"/integerToWriteIn/integer-to-write-in.json");
		final ImmutableList<TestParameters> parametersList = ImmutableList.of(
				DomainObjectMapper.getNewInstance().readValue(inputStream, TestParameters[].class));

		return parametersList.stream().parallel().map(testParameters -> {
			try (final MockedStatic<SecurityLevelConfig> mockedSecurityLevel = Mockito.mockStatic(SecurityLevelConfig.class)) {
				mockedSecurityLevel.when(SecurityLevelConfig::getSystemSecurityLevel).thenReturn(testParameters.getSecurityLevel());

				// Input.
				final JsonData input = testParameters.getInput();
				final BigInteger encoding = input.get("x", BigInteger.class);

				// Output.
				final JsonData output = testParameters.getOutput();
				final String s = output.get("output", String.class);

				return Arguments.of(encoding, s, testParameters.getDescription());
			}
		});
	}

	private static Stream<Arguments> cycleArgumentProvider() {
		final GqGroup group = GroupTestData.getLargeGqGroup();
		return Stream.of(
				Arguments.of(group, "A"),
				Arguments.of(group, "094781"),
				Arguments.of(group, "273#banana"),
				Arguments.of(group, "965#Homer Simpson"),
				Arguments.of(group,
						"383#Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut ")
		);
	}

	@SuppressWarnings("java:S117")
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
