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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_WRITE_IN_OPTION_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

@SuppressWarnings("java:S117")
@DisplayName("DecodeWriteInsAlgorithm calling decodeWriteIns with")
class DecodeWriteInsAlgorithmTest {

	private static final DecodeWriteInsAlgorithm decodeWriteInsAlgorithm = new DecodeWriteInsAlgorithm(
			new IsWriteInOptionAlgorithm(), new QuadraticResidueToWriteInAlgorithm(new IntegerToWriteInAlgorithm()));

	private DecodeWriteInsContext context;
	private DecodeWriteInsInput input;

	@BeforeEach
	void setUp() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = GroupVector.of(PrimeGqElementFactory.fromValue(17, gqGroup));
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(
				PrimeGqElementFactory.fromValue(17, gqGroup), PrimeGqElementFactory.fromValue(41, gqGroup));
		final GroupVector<GqElement, GqGroup> encodedWriteIns = GroupVector.of(GqElementFactory.fromValue(BigInteger.valueOf(17), gqGroup));
		context = new DecodeWriteInsContext(writeInVotingOptions, selectedEncodedVotingOptions.size(), encodedWriteIns.size() + 1);
		input = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);
	}

	@Test
	@DisplayName("null arguments throw NullPointerException")
	void decodeWriteInsWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> decodeWriteInsAlgorithm.decodeWriteIns(null, input));
		assertThrows(NullPointerException.class, () -> decodeWriteInsAlgorithm.decodeWriteIns(context, null));
	}

	@Test
	@DisplayName("selected encoded voting options of incorrect size throws IllegalArgumentException")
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
	@DisplayName("encoded write-ins of incorrect size throws IllegalArgumentException")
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
	@DisplayName("context and input with different encryption groups throws IllegalArgumentException")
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
	@DisplayName("no write-ins allowed returns empty list")
	void decodeWriteInsWithEmptyWriteInVotingOptions() {
		final DecodeWriteInsContext emptyWriteInsContext = new DecodeWriteInsContext(GroupVector.empty(), context.numberOfSelections(), 1);
		final DecodeWriteInsInput emptyWriteInsInput = new DecodeWriteInsInput(input.selectedEncodedVotingOptions(), GroupVector.empty());
		final ImmutableList<String> decodedWriteIns = assertDoesNotThrow(() -> decodeWriteInsAlgorithm.decodeWriteIns(emptyWriteInsContext, emptyWriteInsInput));
		assertTrue(decodedWriteIns.isEmpty());
	}

	@Test
	@DisplayName("one write-in selection decodes to a single write-in string")
	void decodeWriteInsWithOneWriteInSelectionDecodesOneWriteIn() {
		final ImmutableList<String> decodedWriteIns = assertDoesNotThrow(() -> decodeWriteInsAlgorithm.decodeWriteIns(context, input));
		assertEquals(1, decodedWriteIns.size());
	}

	@Test
	@DisplayName("minimum valid no write-ins returns an empty list")
	void decodeWriteInsWithMinimumNoWriteInsReturnsEmptyList() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = GroupVector.empty();
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(
				PrimeGqElementFactory.fromValue(5, gqGroup));
		final DecodeWriteInsContext minimumContext = new DecodeWriteInsContext(writeInVotingOptions, 1, 1);
		final DecodeWriteInsInput minimumInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, GroupVector.empty());

		final ImmutableList<String> decodedWriteIns = decodeWriteInsAlgorithm.decodeWriteIns(minimumContext, minimumInput);

		assertTrue(decodedWriteIns.isEmpty());
	}

	@Test
	@DisplayName("write-ins longer than the maximum length are truncated")
	void decodeWriteInsTruncatesLongWriteIns() {
		final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
		final String longWriteIn = "B".repeat(MAXIMUM_WRITE_IN_OPTION_LENGTH + 1);
		final String expectedWriteIn = longWriteIn.substring(0, MAXIMUM_WRITE_IN_OPTION_LENGTH);

		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = getSmallPrimeGroupMembers(gqGroup, 1);
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(writeInVotingOptions.getFirst());
		final GroupVector<GqElement, GqGroup> encodedWriteIns = encodeWriteIns(gqGroup, 2, ImmutableList.of(longWriteIn));
		final DecodeWriteInsContext truncationContext = new DecodeWriteInsContext(writeInVotingOptions, 1, 2);
		final DecodeWriteInsInput truncationInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

		final ImmutableList<String> decodedWriteIns = decodeWriteInsAlgorithm.decodeWriteIns(truncationContext, truncationInput);

		assertEquals(1, decodedWriteIns.size());
		assertEquals(expectedWriteIn, decodedWriteIns.get(0));
	}

	@Test
	@DisplayName("write-ins of maximum length are not truncated")
	void decodeWriteInsDoesNotTruncateMaxLengthWriteIns() {
		final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
		final String longWriteIn = "B".repeat(MAXIMUM_WRITE_IN_OPTION_LENGTH);

		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = getSmallPrimeGroupMembers(gqGroup, 1);
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(writeInVotingOptions.getFirst());
		final GroupVector<GqElement, GqGroup> encodedWriteIns = encodeWriteIns(gqGroup, 2, ImmutableList.of(longWriteIn));
		final DecodeWriteInsContext decodeWriteInsContext = new DecodeWriteInsContext(writeInVotingOptions, 1, 2);
		final DecodeWriteInsInput decodeWriteInsInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

		final ImmutableList<String> decodedWriteIns = decodeWriteInsAlgorithm.decodeWriteIns(decodeWriteInsContext, decodeWriteInsInput);

		assertEquals(1, decodedWriteIns.size());
		assertEquals(longWriteIn, decodedWriteIns.get(0));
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
	@DisplayName("no write-in option selected ignores encoded write-in fields and returns empty list")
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
	@DisplayName("encoding then decoding returns the initial write-in strings")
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

	@Test
	@DisplayName("mixed regular and write-in selections decodes only write-ins in selection order")
	void decodeWriteInsWithMixedSelectionsDecodesOnlyWriteIns() {
		final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
		final int numberOfAllowedWriteInsPlusOne = 3;
		final ImmutableList<String> writeIns = ImmutableList.of("Alice", "Bob");

		final GroupVector<PrimeGqElement, GqGroup> smallPrimeMembers = getSmallPrimeGroupMembers(gqGroup, 4);
		final GroupVector<PrimeGqElement, GqGroup> regularCandidates = smallPrimeMembers.subVector(0, 2);
		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = smallPrimeMembers.subVector(2, 4);

		// Mixed selection: regular, write-in, regular, write-in
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(
				regularCandidates.get(0),
				writeInVotingOptions.get(0),
				regularCandidates.get(1),
				writeInVotingOptions.get(1)
		);

		final GroupVector<GqElement, GqGroup> encodedWriteIns = encodeWriteIns(gqGroup, numberOfAllowedWriteInsPlusOne, writeIns);
		final DecodeWriteInsContext mixedContext = new DecodeWriteInsContext(writeInVotingOptions, selectedEncodedVotingOptions.size(),
				numberOfAllowedWriteInsPlusOne);
		final DecodeWriteInsInput mixedInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

		final ImmutableList<String> decodedWriteIns = decodeWriteInsAlgorithm.decodeWriteIns(mixedContext, mixedInput);

		assertEquals(writeIns, decodedWriteIns);
	}

	@Test
	@DisplayName("all selected options as write-ins decode every write-in in order")
	void decodeWriteInsWithAllWriteInSelectionsDecodesEveryWriteIn() {
		final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
		final int numberOfAllowedWriteInsPlusOne = 3;
		final ImmutableList<String> writeIns = ImmutableList.of("Alpha", "Beta");

		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = getSmallPrimeGroupMembers(gqGroup, 2);
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(
				writeInVotingOptions.get(0),
				writeInVotingOptions.get(1)
		);
		final GroupVector<GqElement, GqGroup> encodedWriteIns = encodeWriteIns(gqGroup, numberOfAllowedWriteInsPlusOne, writeIns);
		final DecodeWriteInsContext allWriteInsContext = new DecodeWriteInsContext(writeInVotingOptions, selectedEncodedVotingOptions.size(),
				numberOfAllowedWriteInsPlusOne);
		final DecodeWriteInsInput allWriteInsInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

		final ImmutableList<String> decodedWriteIns = decodeWriteInsAlgorithm.decodeWriteIns(allWriteInsContext, allWriteInsInput);

		assertEquals(writeIns, decodedWriteIns);
	}

	@Test
	@DisplayName("write-ins decode sequentially in the order they appear among selected options")
	void decodeWriteInsPreservesOrderOfSelectedWriteIns() {
		final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
		final int numberOfAllowedWriteInsPlusOne = 3;
		final ImmutableList<String> writeIns = ImmutableList.of("First", "Second");

		final GroupVector<PrimeGqElement, GqGroup> smallPrimeMembers = getSmallPrimeGroupMembers(gqGroup, 3);
		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = smallPrimeMembers.subVector(1, 3);

		// Selections in reversed write-in declaration order: second option first, then first option.
		// w[0] should decode to "First" (first encountered write-in in p_hat),
		// w[1] should decode to "Second" (second encountered write-in in p_hat).
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(
				writeInVotingOptions.get(1),
				writeInVotingOptions.get(0)
		);

		final GroupVector<GqElement, GqGroup> encodedWriteIns = encodeWriteIns(gqGroup, numberOfAllowedWriteInsPlusOne, writeIns);
		final DecodeWriteInsContext orderContext = new DecodeWriteInsContext(writeInVotingOptions, selectedEncodedVotingOptions.size(),
				numberOfAllowedWriteInsPlusOne);
		final DecodeWriteInsInput orderInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

		final ImmutableList<String> decodedWriteIns = decodeWriteInsAlgorithm.decodeWriteIns(orderContext, orderInput);

		assertEquals(writeIns, decodedWriteIns);
	}

	private static Stream<Arguments> jsonFileArgumentProvider() {
		final InputStream inputStream = DecodeWriteInsAlgorithmTest.class.getResourceAsStream("/decode-write-ins.json");
		final ImmutableList<TestParameters> parametersList = ImmutableList.of(
				DomainJsonMapper.getNewInstance().readValue(inputStream, TestParameters[].class));

		return parametersList.stream().map(testParameters -> {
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
	@DisplayName("real values return expected decoded write-ins")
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
