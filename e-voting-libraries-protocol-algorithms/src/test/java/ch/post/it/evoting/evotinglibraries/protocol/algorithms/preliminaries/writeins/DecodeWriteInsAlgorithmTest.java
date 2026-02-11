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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.internal.securitylevel.SecurityLevelConfig;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;

@SuppressWarnings("java:S117")
// To facilitate reading with the specifications, we deliberately use the same names for the local variables on which we perform checks.
class DecodeWriteInsAlgorithmTest {

	private static DecodeWriteInsContext context;
	private static DecodeWriteInsInput input;
	private static DecodeWriteInsAlgorithm decodeWriteInsAlgorithm;

	@BeforeAll
	static void setupAll() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = GroupVector.of(PrimeGqElementFactory.fromValue(17, gqGroup));
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(
				PrimeGqElementFactory.fromValue(17, gqGroup), PrimeGqElementFactory.fromValue(41, gqGroup));
		final GroupVector<GqElement, GqGroup> encodedWriteIns = GroupVector.of(GqElementFactory.fromValue(BigInteger.valueOf(17), gqGroup));
		context = new DecodeWriteInsContext(writeInVotingOptions, selectedEncodedVotingOptions.size(), encodedWriteIns.size() + 1);
		input = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

		final IsWriteInOptionAlgorithm isWriteInOptionAlgorithm = new IsWriteInOptionAlgorithm();
		final IntegerToWriteInAlgorithm integerToWriteInAlgorithm = new IntegerToWriteInAlgorithm();
		final QuadraticResidueToWriteInAlgorithm quadraticResidueToWriteInAlgorithm = new QuadraticResidueToWriteInAlgorithm(
				integerToWriteInAlgorithm);
		decodeWriteInsAlgorithm = new DecodeWriteInsAlgorithm(isWriteInOptionAlgorithm, quadraticResidueToWriteInAlgorithm);
	}

	@Test
	void decodeWriteInsWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> decodeWriteInsAlgorithm.decodeWriteIns(null, input));
		assertThrows(NullPointerException.class, () -> decodeWriteInsAlgorithm.decodeWriteIns(context, null));
	}

	@Test
	void decodeWriteInsWithSelectedEncodedVotingOptionsIncorrectSizeThrows() {
		final GqGroup group = input.selectedEncodedVotingOptions().getGroup();
		final PrimeGqElement additionalSelectedEncodedVotingOption = PrimeGqElementFactory.fromValue(19, group);
		final DecodeWriteInsInput badSizeInput = new DecodeWriteInsInput(
				input.selectedEncodedVotingOptions().append(additionalSelectedEncodedVotingOption), input.encodedWriteIns());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> decodeWriteInsAlgorithm.decodeWriteIns(context, badSizeInput));
		assertEquals("The number of selected encoded voting options must be equal to the number of selections. [p_hat_size: %s, psi: %s]".formatted(
				badSizeInput.selectedEncodedVotingOptions().size(), context.numberOfSelections()), exception.getMessage());
	}

	@Test
	void decodeWriteInsWithEncodedWriteInsIncorrectSizeThrows() {
		final GqGroup group = input.selectedEncodedVotingOptions().getGroup();
		final PrimeGqElement additionalEncodedWriteIn = PrimeGqElementFactory.fromValue(19, group);
		final DecodeWriteInsInput badSizeInput = new DecodeWriteInsInput(input.selectedEncodedVotingOptions(),
				input.encodedWriteIns().append(additionalEncodedWriteIn));
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> decodeWriteInsAlgorithm.decodeWriteIns(context, badSizeInput));
		assertEquals("The number of encoded write-ins must be equal to the number of write-ins. [w_size: %s, delta - 1: %s]".formatted(
				badSizeInput.encodedWriteIns().size(), context.numberOfWriteInsPlusOne() - 1), exception.getMessage());
	}

	@Test
	void decodeWriteInsWithDifferentGroupsThrows() {
		final GqGroup differentGroup = new GqGroup(BigInteger.valueOf(23), BigInteger.valueOf(11), BigInteger.TWO);
		final GroupVector<PrimeGqElement, GqGroup> differentGroupWriteInVotingOptions = GroupVector.of(
				PrimeGqElementFactory.fromValue(3, differentGroup));
		final DecodeWriteInsContext differentGroupContext = new DecodeWriteInsContext(differentGroupWriteInVotingOptions,
				context.numberOfSelections(), context.numberOfWriteInsPlusOne());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> decodeWriteInsAlgorithm.decodeWriteIns(differentGroupContext, input));
		assertEquals("The context and input must have the same encryption group.", exception.getMessage());
	}

	@Test
	void decodeWriteInsWithEmptyWriteInVotingOptions() {
		final DecodeWriteInsContext emptyWriteInsContext = new DecodeWriteInsContext(GroupVector.empty(), context.numberOfSelections(), 1);
		final DecodeWriteInsInput emptyWriteInsInput = new DecodeWriteInsInput(input.selectedEncodedVotingOptions(), GroupVector.empty());
		assertDoesNotThrow(() -> decodeWriteInsAlgorithm.decodeWriteIns(emptyWriteInsContext, emptyWriteInsInput));
	}

	@Test
	void decodeWriteInsWithValidArgumentDoesNotThrow() {
		assertDoesNotThrow(() -> decodeWriteInsAlgorithm.decodeWriteIns(context, input));
	}

	/**
	 * <p>Election: 2 seats, write-ins allowed, 2 predefined candidates. Primes of G<sub>29</sub> = {5, 7, 17, 19, 29, 41, 53}</p>
	 *
	 * <ul>
	 * 	<li>Candidate1 = p<sub>1</sub> = 5</li>
	 * 	<li>Candidate2 = p<sub>2</sub> = 7</li>
	 * 	<li>WriteIn1 = p<sub>3</sub> = 17</li>
	 * 	<li>WriteIn2 = p<sub>4</sub> = 19</li>
	 * </ul>
	 *
	 * <p>Scenario: Pick Candidate1 and Candidate2, manipulate vote to add encoded write-ins. Since no write-in position was selected, we expect the
	 * algorithm to ignore the contents of the write-in fields and to return an empty list.</p>
	 *
	 * <h4>CreateVote</h4>
	 * &rho; = p<sub>1</sub> * p<sub>2</sub> = 5 * 7 = 35<br>
	 * w<sub>0</sub> = 41 (only need to be in G<sub>29</sub>)<br>
	 * w<sub>1</sub> = 53 (only need to be in G<sub>29</sub>)<br>
	 * <h4>ProcessPlainTexts</h4>
	 * m<sub>i</sub> = (&rho;, w<sub>0</sub>, w<sub>1</sub>) = (35, 41, 53)<br>
	 * DecodeWriteIns((5, 7), (41, 53))<br>
	 */
	@Test
	void decodeWriteInsIgnoresDummy() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();

		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = GroupVector.of(
				PrimeGqElementFactory.fromValue(17, gqGroup),
				PrimeGqElementFactory.fromValue(19, gqGroup)
		);
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(
				PrimeGqElementFactory.fromValue(5, gqGroup),
				PrimeGqElementFactory.fromValue(7, gqGroup)
		);
		final DecodeWriteInsContext decodeWriteInsContext = new DecodeWriteInsContext(writeInVotingOptions, 2, 3);

		final GroupVector<GqElement, GqGroup> encodedWriteIns = GroupVector.of(
				GqElementFactory.fromValue(BigInteger.valueOf(41), gqGroup),
				GqElementFactory.fromValue(BigInteger.valueOf(53), gqGroup)
		);
		final DecodeWriteInsInput decodeWriteInsInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

		final ImmutableList<String> decodedWriteIns = decodeWriteInsAlgorithm.decodeWriteIns(decodeWriteInsContext, decodeWriteInsInput);

		assertTrue(decodedWriteIns.isEmpty());
	}

	@Test
	void encodeWriteInsThenDecodeWriteInsReturnsInitialValues() {
		final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
		final int numberOfAllowedWriteInsPlusOne = 3;
		final ImmutableList<String> writeIns = ImmutableList.of(
				"Write-in 1",
				"Write-in 2"
		);
		final GroupVector<GqElement, GqGroup> encodedWriteIns = encodeWriteIns(gqGroup, numberOfAllowedWriteInsPlusOne, writeIns);

		final int numberOfSelections = 3;
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = getSmallPrimeGroupMembers(gqGroup, numberOfSelections);
		final GroupVector<PrimeGqElement, GqGroup> encodedWriteInVotingOptions = selectedEncodedVotingOptions.subVector(0, 2);
		final DecodeWriteInsContext decodeWriteInsContext = new DecodeWriteInsContext(encodedWriteInVotingOptions, numberOfSelections,
				numberOfAllowedWriteInsPlusOne);
		final DecodeWriteInsInput decodeWriteInsInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);
		final ImmutableList<String> decodedWriteIns = decodeWriteInsAlgorithm.decodeWriteIns(decodeWriteInsContext, decodeWriteInsInput);
		assertEquals(writeIns, decodedWriteIns);
	}

	private static Stream<Arguments> jsonFileArgumentProvider() throws IOException {
		final InputStream inputStream = DecodeWriteInsAlgorithmTest.class.getResourceAsStream(
				"/decodeWriteIns/decode-write-ins.json");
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
				final BigInteger[] pWTildeValues = context.get("p_w_tilde", BigInteger[].class);
				final GroupVector<PrimeGqElement, GqGroup> encodedWriteInVotingOptions = Arrays.stream(pWTildeValues)
						.map(pWTildeValue -> PrimeGqElementFactory.fromValue(pWTildeValue.intValueExact(), gqGroup))
						.collect(toGroupVector());
				final int numberOfSelections = context.get("psi", Integer.class);
				final int numberOfWriteInsPlusOne = context.get("delta", Integer.class);

				final DecodeWriteInsContext decodeWriteInsContext = new DecodeWriteInsContext(encodedWriteInVotingOptions, numberOfSelections,
						numberOfWriteInsPlusOne);

				// Input.
				final JsonData input = testParameters.getInput();
				final BigInteger[] pHatValues = input.get("p_hat", BigInteger[].class);
				final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = Arrays.stream(pHatValues)
						.map(pWHatValue -> PrimeGqElementFactory.fromValue(pWHatValue.intValueExact(), gqGroup))
						.collect(toGroupVector());
				final BigInteger[] wValues = input.get("w", BigInteger[].class);
				final GroupVector<GqElement, GqGroup> encodedWriteIns = Arrays.stream(wValues)
						.map(wValue -> GqElementFactory.fromValue(wValue, gqGroup))
						.collect(toGroupVector());

				final DecodeWriteInsInput decodeWriteInsInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

				// Output.
				final JsonData output = testParameters.getOutput();
				final ImmutableList<String> decodedWriteIns = Arrays.stream(output.get("s_hat", String[].class))
						.collect(toImmutableList());

				return Arguments.of(decodeWriteInsContext, decodeWriteInsInput, decodedWriteIns, testParameters.getDescription());
			}
		});
	}

	@ParameterizedTest
	@MethodSource("jsonFileArgumentProvider")
	void decodeWriteInsWithRealValues(final DecodeWriteInsContext context, final DecodeWriteInsInput input, final ImmutableList<String> expected,
			final String description) {
		final ImmutableList<String> decodedWriteIns = assertDoesNotThrow(() -> decodeWriteInsAlgorithm.decodeWriteIns(context, input));
		assertEquals(expected, decodedWriteIns, "assertion failed for: %s".formatted(description));
	}

	private GroupVector<GqElement, GqGroup> encodeWriteIns(final GqGroup encryptionGroup, final int numberOfAllowedWriteInsPlusOne,
			final ImmutableList<String> selectedWriteIns) {
		// Context.
		final GqGroup p_q_g = encryptionGroup;
		final int delta = numberOfAllowedWriteInsPlusOne;

		// Input.
		final ImmutableList<String> s_hat = selectedWriteIns;
		final int k = s_hat.size();

		// Operation.
		final List<GqElement> w = new ArrayList<>();
		for (int i = 0; i < k; i++) {
			w.add(i, writeInToQuadraticResidue(p_q_g, s_hat.get(i)));
		}

		final GqElement writeInDummyValue = GqElementFactory.fromValue(BigInteger.ONE, p_q_g);
		for (int i = k; i < delta - 1; i++) {
			w.add(i, writeInDummyValue);
		}

		return GroupVector.from(w);
	}

	private static GqElement writeInToQuadraticResidue(final GqGroup encryptionGroup, final String writeIn) {
		// Context.
		final GqGroup p_q_g = encryptionGroup;

		// Input.
		final String s = writeIn;

		// Operation.
		final ZqElement x = IntegerToWriteInAlgorithmTest.writeInToInteger(encryptionGroup, s);

		return GqElementFactory.fromSquareRoot(x.getValue(), p_q_g);
	}
}
