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

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.internal.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.LatinAlphabet;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;

/**
 * Tests of QuadraticResidueToWriteInAlgorithm.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("quadraticResidueToWriteIn with")
class QuadraticResidueToWriteInAlgorithmTest extends TestGroupSetup {

	private QuadraticResidueToWriteInAlgorithm quadraticResidueToWriteInAlgorithm;

	@BeforeAll
	void setUp() {
		final IntegerToWriteInAlgorithm integerToWriteInAlgorithm = new IntegerToWriteInAlgorithm();
		quadraticResidueToWriteInAlgorithm = new QuadraticResidueToWriteInAlgorithm(integerToWriteInAlgorithm);
	}

	@Test
	@DisplayName("null input throw NullPointerException")
	void verifyQrToWriteInWithNullValues() {
		assertThrows(NullPointerException.class, () -> quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(null));
	}

	@Test
	@DisplayName("all elements in small Gq group does not throw")
	void verifyQuadraticResidueToWriteInDoesNotThrowForAllElementsInSmallGqGroup() {
		final GqGroup smallGroup = new GqGroup(BigInteger.valueOf(23), BigInteger.valueOf(11), BigInteger.valueOf(2));
		final BigInteger p = smallGroup.getP();
		final BigInteger g = smallGroup.getGenerator().getValue();
		final BigInteger q = smallGroup.getQ();

		// Iterate over all Gq members: g^i mod p for i in 0..q-1
		for (BigInteger i = BigInteger.ZERO; i.compareTo(q) < 0; i = i.add(BigInteger.ONE)) {
			final BigInteger value = g.modPow(i, p);
			final GqElement element = GqElement.GqElementFactory.fromValue(value, smallGroup);
			assertDoesNotThrow(() -> quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(element),
					String.format("quadraticResidueToWriteIn threw for element = %s", value));
		}
	}

	@ParameterizedTest()
	@MethodSource("cycleArgumentProvider")
	@DisplayName("cycle gives initial value")
	void cycle(final GqGroup p_q_g, final String expected) {
		final GqElement y = writeInToQuadraticResidue(p_q_g, expected);
		final String actual = quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(y);

		assertEquals(expected, actual);
	}

	@ParameterizedTest()
	@MethodSource("jsonFileArgumentProvider")
	@DisplayName("with real values gives expected result")
	void verifyQrToWriteInWithRealValues(final GqElement y, final String expected, final String description) {
		final String actual = quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(y);

		assertEquals(expected, actual, String.format("assertion failed for: %s", description));
	}

	private Stream<Arguments> jsonFileArgumentProvider() throws IOException {
		final InputStream inputStream = QuadraticResidueToWriteInAlgorithmTest.class.getResourceAsStream(
				"/quadraticResidueToWriteIn/quadratic-residue-to-write-in.json");
		final ImmutableList<TestParameters> parametersList = ImmutableList.of(
				DomainObjectMapper.getNewInstance().readValue(inputStream, TestParameters[].class));

		return parametersList.stream().parallel().map(testParameters -> {
			try (final MockedStatic<SecurityLevelConfig> mockedSecurityLevel = Mockito.mockStatic(SecurityLevelConfig.class)) {
				mockedSecurityLevel.when(SecurityLevelConfig::getSystemSecurityLevel).thenReturn(testParameters.getSecurityLevel());

				// Context.
				final JsonData context = testParameters.getContext();
				final BigInteger p = context.get("p", BigInteger.class);
				final BigInteger q = context.get("q", BigInteger.class);
				final BigInteger g = context.get("g", BigInteger.class);
				final GqGroup gqGroup = new GqGroup(p, q, g);

				// Input.
				final JsonData input = testParameters.getInput();
				final GqElement y = GqElement.GqElementFactory.fromValue(input.get("y", BigInteger.class), gqGroup);

				// Output.
				final JsonData output = testParameters.getOutput();
				final String s = output.get("output", String.class);

				return Arguments.of(y, s, testParameters.getDescription());
			}
		});
	}

	private static Stream<Arguments> cycleArgumentProvider() {
		final GqGroup p_q_g = GroupTestData.getLargeGqGroup();
		return Stream.of(
				Arguments.of(p_q_g, "A"),
				Arguments.of(p_q_g, "094781"),
				Arguments.of(p_q_g, "273#banana"),
				Arguments.of(p_q_g, "965#Homer Simpson"),
				Arguments.of(p_q_g,
						"383#Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut ")
		);
	}

	private static GqElement writeInToQuadraticResidue(final GqGroup encryptionGroup, final String writeIn) {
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
		final ZqElement x = IntegerToWriteInAlgorithmTest.writeInToInteger(encryptionGroup, s);

		return GqElement.GqElementFactory.fromSquareRoot(x.getValue(), p_q_g);
	}

}
