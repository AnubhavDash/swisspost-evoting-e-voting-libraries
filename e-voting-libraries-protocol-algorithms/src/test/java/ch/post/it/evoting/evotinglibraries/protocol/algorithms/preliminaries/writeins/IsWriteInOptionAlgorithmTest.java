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

import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.fromValue;
import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.internal.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;

@SuppressWarnings("java:S117")
// To facilitate reading with the specifications, we deliberately use the same names for the local variables on which we perform checks.
@DisplayName("IsWriteInOptionAlgorithm calling isWriteInOption with")
class IsWriteInOptionAlgorithmTest {

	private static final IsWriteInOptionAlgorithm algorithm = new IsWriteInOptionAlgorithm();
	private static final Random random = new Random();

	private GroupVector<PrimeGqElement, GqGroup> encodedWriteInVotingOptions;
	private PrimeGqElement encodedVotingOption;

	@BeforeEach
	void setUp() {
		final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
		final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = getSmallPrimeGroupMembers(gqGroup, 20);
		encodedWriteInVotingOptions = smallPrimeGroupMembers.subVector(0, 10);
		encodedVotingOption = smallPrimeGroupMembers.get(random.nextInt(smallPrimeGroupMembers.size()));
	}

	@DisplayName("null parameters throws a NullPointerException")
	@Test
	void isWriteInOptionWithNullParameters() {
		assertThrows(NullPointerException.class, () -> algorithm.isWriteInOption(encodedWriteInVotingOptions, null));
		assertThrows(NullPointerException.class, () -> algorithm.isWriteInOption(null, encodedVotingOption));
	}

	@DisplayName("encodedVotingOption of different group throws an IllegalArgumentException")
	@Test
	void isWriteInOptionWithEncodedVotingOptionOfDifferentGroup() {
		final GqGroup differentGqGroup = GroupTestData.getGqGroup();
		final PrimeGqElement differentGroupEncodedVotingOption = getSmallPrimeGroupMembers(differentGqGroup, 1).getFirst();
		assertThrows(IllegalArgumentException.class, () -> algorithm.isWriteInOption(encodedWriteInVotingOptions, differentGroupEncodedVotingOption));
	}

	private static Stream<Arguments> jsonFileArgumentProvider() throws IOException {
		final InputStream inputStream = IsWriteInOptionAlgorithmTest.class.getResourceAsStream(
				"/isWriteInOption/is-write-in-option.json");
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
				final BigInteger[] pWTildeValues = input.get("p_w_tilde", BigInteger[].class);
				final GroupVector<PrimeGqElement, GqGroup> encodedWriteInVotingOptions = Arrays.stream(pWTildeValues)
						.map(pWTilde_i -> fromValue(pWTilde_i.intValueExact(), gqGroup))
						.collect(toGroupVector());
				final BigInteger pITildeValue = input.get("p_i_tilde", BigInteger.class);
				final PrimeGqElement encodedVotingOption = fromValue(pITildeValue.intValueExact(), gqGroup);

				// Output.
				final JsonData output = testParameters.getOutput();
				final boolean s = output.get("output", Boolean.class);

				return Arguments.of(encodedWriteInVotingOptions, encodedVotingOption, s, testParameters.getDescription());
			}
		});
	}

	@DisplayName("real values returns expected result")
	@ParameterizedTest
	@MethodSource("jsonFileArgumentProvider")
	void realValues(final GroupVector<PrimeGqElement, GqGroup> encodedWriteInVotingOptions, final PrimeGqElement encodedVotingOption,
			final boolean expected, final String description) {
		final Boolean result = assertDoesNotThrow(() -> algorithm.isWriteInOption(encodedWriteInVotingOptions, encodedVotingOption));
		assertEquals(expected, result, "assertion failed for: %s".formatted(description));
	}
}
