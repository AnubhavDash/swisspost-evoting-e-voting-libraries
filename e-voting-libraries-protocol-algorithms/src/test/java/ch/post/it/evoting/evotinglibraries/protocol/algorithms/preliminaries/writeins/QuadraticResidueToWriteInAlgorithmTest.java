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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.math.BigInteger;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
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
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;

@SuppressWarnings("java:S117")
@DisplayName("QuadraticResidueToWriteInAlgorithm calling quadraticResidueToWriteIn with")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class QuadraticResidueToWriteInAlgorithmTest extends TestGroupSetup {

	private static final GqGroup G_ELEVEN = new GqGroup(BigInteger.valueOf(23), BigInteger.valueOf(11), BigInteger.valueOf(2));

	private static QuadraticResidueToWriteInAlgorithm quadraticResidueToWriteInAlgorithm;
	private static IntegerToWriteInAlgorithm integerToWriteInAlgorithm;

	@BeforeAll
	static void setUp() {
		integerToWriteInAlgorithm = new IntegerToWriteInAlgorithm();
		quadraticResidueToWriteInAlgorithm = new QuadraticResidueToWriteInAlgorithm(integerToWriteInAlgorithm);
	}

	@Test
	@DisplayName("null input throw NullPointerException")
	void nullParams() {
		assertThrows(NullPointerException.class, () -> quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(null));
	}

	@Test
	@DisplayName("x in [1,q] satisfies output equals IntegerToWriteIn(x) in small group")
	void xInOneToQReturnsSameResultAsIntegerToWriteIn() {
		final BigInteger p = gqGroup.getP();
		final BigInteger q = gqGroup.getQ();

		for (BigInteger x = BigInteger.ONE; x.compareTo(q) <= 0; x = x.add(BigInteger.ONE)) {
			final BigInteger y = x.pow(2).mod(p);
			final GqElement element = GqElement.GqElementFactory.fromValue(y, gqGroup);
			final String expected = integerToWriteInAlgorithm.integerToWriteIn(x);
			final String actual = quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(element);
			assertEquals(expected, actual, String.format("output mismatch for x=%s", x));
		}
	}

	@ParameterizedTest()
	@MethodSource("cycleArgumentProvider")
	@DisplayName("cycle gives initial value")
	void cycle(final GqGroup group, final String expected) {
		final GqElement y = writeInToQuadraticResidue(group, expected);
		final String actual = quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(y);

		assertEquals(expected, actual);
	}

	@ParameterizedTest()
	@MethodSource("jsonFileArgumentProvider")
	@DisplayName("with real values gives expected result")
	void realValuesGivesExpectedResults(final GqElement y, final String expected, final String description) {
		final String actual = quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(y);

		assertEquals(expected, actual, String.format("assertion failed for: %s", description));
	}

	@Test
	@DisplayName("computed square root above q subtracts p before converting to write-in")
	void quadraticResidueToWriteInWhenSquareRootAboveQSubtractsP() {
		final GqElement quadraticResidue = GqElement.GqElementFactory.fromValue(BigInteger.valueOf(6), G_ELEVEN);
		final BigInteger p = G_ELEVEN.getP();
		final BigInteger sqrt = quadraticResidue.getValue().modPow(p.add(BigInteger.ONE).divide(BigInteger.valueOf(4)), p);
		final BigInteger eleven = BigInteger.valueOf(11);

		// Ensure square-root of quadratic residue is strictly greater than q before proceeding
		assertTrue(sqrt.compareTo(G_ELEVEN.getQ()) > 0);
		assertEquals(eleven, p.subtract(sqrt));

		final String expected = integerToWriteInAlgorithm.integerToWriteIn(eleven);
		final String actual = quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(quadraticResidue);

		assertEquals(expected, actual);
	}

	@Test
	@DisplayName("computed square root equal to q does not subtract p")
	void quadraticResidueToWriteInWhenSquareRootEqualsQDoesNotSubtractP() {
		final GqGroup groupP59 = GroupTestData.getGroupP59();
		final GqElement quadraticResidue = GqElement.GqElementFactory.fromValue(BigInteger.valueOf(15), groupP59);
		final BigInteger p = groupP59.getP();
		final BigInteger q = groupP59.getQ();
		final BigInteger sqrt = quadraticResidue.getValue().modPow(p.add(BigInteger.ONE).divide(BigInteger.valueOf(4)), p);

		// Ensure square-root of quadratic residue is strictly greater than q before proceeding
		assertEquals(q, sqrt);

		final String expected = integerToWriteInAlgorithm.integerToWriteIn(q);
		final String actual = quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(quadraticResidue);

		assertEquals(expected, actual);
	}

	@RepeatedTest(100)
	@DisplayName("random r in [1,q] satisfies output equals IntegerToWriteIn(r)")
	void repeatedArbitraryGroupValueReturnsExpectedWriteIn() {
		final BigInteger p = gqGroup.getP();
		final BigInteger q = gqGroup.getQ();
		final BigInteger r = BigInteger.valueOf(randomService.genRandomInteger(q.intValue()) + 1);
		final BigInteger y = r.pow(2).mod(p);
		final GqElement element = GqElement.GqElementFactory.fromValue(y, gqGroup);

		final String expected = integerToWriteInAlgorithm.integerToWriteIn(r);
		final String actual = quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(element);

		assertEquals(expected, actual);
	}

	@ParameterizedTest(name = "{3}")
	@MethodSource("goldenVectorArgumentProvider")
	@DisplayName("with known small group gives expected write-in")
	void goldenVectorsGiveExpectedWriteIn(final GqGroup group, final BigInteger y, final String expected, final String description) {
		final GqElement element = GqElement.GqElementFactory.fromValue(y, group);
		final String actual = quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(element);
		assertEquals(expected, actual, description);
	}

	private Stream<Arguments> jsonFileArgumentProvider() {
		final InputStream inputStream = QuadraticResidueToWriteInAlgorithmTest.class.getResourceAsStream("/quadratic-residue-to-write-in.json");
		final ImmutableList<TestParameters> parametersList = ImmutableList.of(
				DomainJsonMapper.getNewInstance().readValue(inputStream, TestParameters[].class));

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

	private static Stream<Arguments> goldenVectorArgumentProvider() {
		// g_11: safe-prime group p=23, q=11, g=2 — all write-ins are single characters (q=11 < a=141)
		final GqGroup g_11 = new GqGroup(BigInteger.valueOf(23), BigInteger.valueOf(11), BigInteger.valueOf(2));
		// g_173: safe-prime group p=347, q=173, g=4 — q=173 > a=141, so roots in [142,173] yield two-char write-ins
		final GqGroup g_173 = new GqGroup(BigInteger.valueOf(347), BigInteger.valueOf(173), BigInteger.valueOf(4));

		return Stream.of(
				// g_11: all 11 elements (x ∈ [1,11])
				Arguments.of(g_11, BigInteger.valueOf(1), " ", "g_11 x=1"),
				Arguments.of(g_11, BigInteger.valueOf(4), "'", "g_11 x=2"),
				Arguments.of(g_11, BigInteger.valueOf(9), "(", "g_11 x=3"),
				Arguments.of(g_11, BigInteger.valueOf(16), ")", "g_11 x=4"),
				Arguments.of(g_11, BigInteger.valueOf(2), ",", "g_11 x=5"),
				Arguments.of(g_11, BigInteger.valueOf(13), "-", "g_11 x=6"),
				Arguments.of(g_11, BigInteger.valueOf(3), ".", "g_11 x=7"),
				Arguments.of(g_11, BigInteger.valueOf(18), "/", "g_11 x=8"),
				Arguments.of(g_11, BigInteger.valueOf(12), "0", "g_11 x=9"),
				Arguments.of(g_11, BigInteger.valueOf(8), "1", "g_11 x=10"),
				Arguments.of(g_11, BigInteger.valueOf(6), "2", "g_11 x=11"),
				// g_173: all 173 elements (x ∈ [1,173])
				Arguments.of(g_173, BigInteger.valueOf(1), " ", "g_173 x=1"),
				Arguments.of(g_173, BigInteger.valueOf(4), "'", "g_173 x=2"),
				Arguments.of(g_173, BigInteger.valueOf(9), "(", "g_173 x=3"),
				Arguments.of(g_173, BigInteger.valueOf(16), ")", "g_173 x=4"),
				Arguments.of(g_173, BigInteger.valueOf(25), ",", "g_173 x=5"),
				Arguments.of(g_173, BigInteger.valueOf(36), "-", "g_173 x=6"),
				Arguments.of(g_173, BigInteger.valueOf(49), ".", "g_173 x=7"),
				Arguments.of(g_173, BigInteger.valueOf(64), "/", "g_173 x=8"),
				Arguments.of(g_173, BigInteger.valueOf(81), "0", "g_173 x=9"),
				Arguments.of(g_173, BigInteger.valueOf(100), "1", "g_173 x=10"),
				Arguments.of(g_173, BigInteger.valueOf(121), "2", "g_173 x=11"),
				Arguments.of(g_173, BigInteger.valueOf(144), "3", "g_173 x=12"),
				Arguments.of(g_173, BigInteger.valueOf(169), "4", "g_173 x=13"),
				Arguments.of(g_173, BigInteger.valueOf(196), "5", "g_173 x=14"),
				Arguments.of(g_173, BigInteger.valueOf(225), "6", "g_173 x=15"),
				Arguments.of(g_173, BigInteger.valueOf(256), "7", "g_173 x=16"),
				Arguments.of(g_173, BigInteger.valueOf(289), "8", "g_173 x=17"),
				Arguments.of(g_173, BigInteger.valueOf(324), "9", "g_173 x=18"),
				Arguments.of(g_173, BigInteger.valueOf(14), "A", "g_173 x=19"),
				Arguments.of(g_173, BigInteger.valueOf(53), "B", "g_173 x=20"),
				Arguments.of(g_173, BigInteger.valueOf(94), "C", "g_173 x=21"),
				Arguments.of(g_173, BigInteger.valueOf(137), "D", "g_173 x=22"),
				Arguments.of(g_173, BigInteger.valueOf(182), "E", "g_173 x=23"),
				Arguments.of(g_173, BigInteger.valueOf(229), "F", "g_173 x=24"),
				Arguments.of(g_173, BigInteger.valueOf(278), "G", "g_173 x=25"),
				Arguments.of(g_173, BigInteger.valueOf(329), "H", "g_173 x=26"),
				Arguments.of(g_173, BigInteger.valueOf(35), "I", "g_173 x=27"),
				Arguments.of(g_173, BigInteger.valueOf(90), "J", "g_173 x=28"),
				Arguments.of(g_173, BigInteger.valueOf(147), "K", "g_173 x=29"),
				Arguments.of(g_173, BigInteger.valueOf(206), "L", "g_173 x=30"),
				Arguments.of(g_173, BigInteger.valueOf(267), "M", "g_173 x=31"),
				Arguments.of(g_173, BigInteger.valueOf(330), "N", "g_173 x=32"),
				Arguments.of(g_173, BigInteger.valueOf(48), "O", "g_173 x=33"),
				Arguments.of(g_173, BigInteger.valueOf(115), "P", "g_173 x=34"),
				Arguments.of(g_173, BigInteger.valueOf(184), "Q", "g_173 x=35"),
				Arguments.of(g_173, BigInteger.valueOf(255), "R", "g_173 x=36"),
				Arguments.of(g_173, BigInteger.valueOf(328), "S", "g_173 x=37"),
				Arguments.of(g_173, BigInteger.valueOf(56), "T", "g_173 x=38"),
				Arguments.of(g_173, BigInteger.valueOf(133), "U", "g_173 x=39"),
				Arguments.of(g_173, BigInteger.valueOf(212), "V", "g_173 x=40"),
				Arguments.of(g_173, BigInteger.valueOf(293), "W", "g_173 x=41"),
				Arguments.of(g_173, BigInteger.valueOf(29), "X", "g_173 x=42"),
				Arguments.of(g_173, BigInteger.valueOf(114), "Y", "g_173 x=43"),
				Arguments.of(g_173, BigInteger.valueOf(201), "Z", "g_173 x=44"),
				Arguments.of(g_173, BigInteger.valueOf(290), "a", "g_173 x=45"),
				Arguments.of(g_173, BigInteger.valueOf(34), "b", "g_173 x=46"),
				Arguments.of(g_173, BigInteger.valueOf(127), "c", "g_173 x=47"),
				Arguments.of(g_173, BigInteger.valueOf(222), "d", "g_173 x=48"),
				Arguments.of(g_173, BigInteger.valueOf(319), "e", "g_173 x=49"),
				Arguments.of(g_173, BigInteger.valueOf(71), "f", "g_173 x=50"),
				Arguments.of(g_173, BigInteger.valueOf(172), "g", "g_173 x=51"),
				Arguments.of(g_173, BigInteger.valueOf(275), "h", "g_173 x=52"),
				Arguments.of(g_173, BigInteger.valueOf(33), "i", "g_173 x=53"),
				Arguments.of(g_173, BigInteger.valueOf(140), "j", "g_173 x=54"),
				Arguments.of(g_173, BigInteger.valueOf(249), "k", "g_173 x=55"),
				Arguments.of(g_173, BigInteger.valueOf(13), "l", "g_173 x=56"),
				Arguments.of(g_173, BigInteger.valueOf(126), "m", "g_173 x=57"),
				Arguments.of(g_173, BigInteger.valueOf(241), "n", "g_173 x=58"),
				Arguments.of(g_173, BigInteger.valueOf(11), "o", "g_173 x=59"),
				Arguments.of(g_173, BigInteger.valueOf(130), "p", "g_173 x=60"),
				Arguments.of(g_173, BigInteger.valueOf(251), "q", "g_173 x=61"),
				Arguments.of(g_173, BigInteger.valueOf(27), "r", "g_173 x=62"),
				Arguments.of(g_173, BigInteger.valueOf(152), "s", "g_173 x=63"),
				Arguments.of(g_173, BigInteger.valueOf(279), "t", "g_173 x=64"),
				Arguments.of(g_173, BigInteger.valueOf(61), "u", "g_173 x=65"),
				Arguments.of(g_173, BigInteger.valueOf(192), "v", "g_173 x=66"),
				Arguments.of(g_173, BigInteger.valueOf(325), "w", "g_173 x=67"),
				Arguments.of(g_173, BigInteger.valueOf(113), "x", "g_173 x=68"),
				Arguments.of(g_173, BigInteger.valueOf(250), "y", "g_173 x=69"),
				Arguments.of(g_173, BigInteger.valueOf(42), "z", "g_173 x=70"),
				Arguments.of(g_173, BigInteger.valueOf(183), "\u00A2", "g_173 x=71"),
				Arguments.of(g_173, BigInteger.valueOf(326), "\u0160", "g_173 x=72"),
				Arguments.of(g_173, BigInteger.valueOf(124), "\u0161", "g_173 x=73"),
				Arguments.of(g_173, BigInteger.valueOf(271), "\u017D", "g_173 x=74"),
				Arguments.of(g_173, BigInteger.valueOf(73), "\u017E", "g_173 x=75"),
				Arguments.of(g_173, BigInteger.valueOf(224), "\u0152", "g_173 x=76"),
				Arguments.of(g_173, BigInteger.valueOf(30), "\u0153", "g_173 x=77"),
				Arguments.of(g_173, BigInteger.valueOf(185), "\u0178", "g_173 x=78"),
				Arguments.of(g_173, BigInteger.valueOf(342), "\u00C0", "g_173 x=79"),
				Arguments.of(g_173, BigInteger.valueOf(154), "\u00C1", "g_173 x=80"),
				Arguments.of(g_173, BigInteger.valueOf(315), "\u00C2", "g_173 x=81"),
				Arguments.of(g_173, BigInteger.valueOf(131), "\u00C3", "g_173 x=82"),
				Arguments.of(g_173, BigInteger.valueOf(296), "\u00C4", "g_173 x=83"),
				Arguments.of(g_173, BigInteger.valueOf(116), "\u00C5", "g_173 x=84"),
				Arguments.of(g_173, BigInteger.valueOf(285), "\u00C6", "g_173 x=85"),
				Arguments.of(g_173, BigInteger.valueOf(109), "\u00C7", "g_173 x=86"),
				Arguments.of(g_173, BigInteger.valueOf(282), "\u00C8", "g_173 x=87"),
				Arguments.of(g_173, BigInteger.valueOf(110), "\u00C9", "g_173 x=88"),
				Arguments.of(g_173, BigInteger.valueOf(287), "\u00CA", "g_173 x=89"),
				Arguments.of(g_173, BigInteger.valueOf(119), "\u00CB", "g_173 x=90"),
				Arguments.of(g_173, BigInteger.valueOf(300), "\u00CC", "g_173 x=91"),
				Arguments.of(g_173, BigInteger.valueOf(136), "\u00CD", "g_173 x=92"),
				Arguments.of(g_173, BigInteger.valueOf(321), "\u00CE", "g_173 x=93"),
				Arguments.of(g_173, BigInteger.valueOf(161), "\u00CF", "g_173 x=94"),
				Arguments.of(g_173, BigInteger.valueOf(3), "\u00D0", "g_173 x=95"),
				Arguments.of(g_173, BigInteger.valueOf(194), "\u00D1", "g_173 x=96"),
				Arguments.of(g_173, BigInteger.valueOf(40), "\u00D2", "g_173 x=97"),
				Arguments.of(g_173, BigInteger.valueOf(235), "\u00D3", "g_173 x=98"),
				Arguments.of(g_173, BigInteger.valueOf(85), "\u00D4", "g_173 x=99"),
				Arguments.of(g_173, BigInteger.valueOf(284), "\u00D5", "g_173 x=100"),
				Arguments.of(g_173, BigInteger.valueOf(138), "\u00D6", "g_173 x=101"),
				Arguments.of(g_173, BigInteger.valueOf(341), "\u00D8", "g_173 x=102"),
				Arguments.of(g_173, BigInteger.valueOf(199), "\u00D9", "g_173 x=103"),
				Arguments.of(g_173, BigInteger.valueOf(59), "\u00DA", "g_173 x=104"),
				Arguments.of(g_173, BigInteger.valueOf(268), "\u00DB", "g_173 x=105"),
				Arguments.of(g_173, BigInteger.valueOf(132), "\u00DC", "g_173 x=106"),
				Arguments.of(g_173, BigInteger.valueOf(345), "\u00DD", "g_173 x=107"),
				Arguments.of(g_173, BigInteger.valueOf(213), "\u00DE", "g_173 x=108"),
				Arguments.of(g_173, BigInteger.valueOf(83), "\u00DF", "g_173 x=109"),
				Arguments.of(g_173, BigInteger.valueOf(302), "\u00E0", "g_173 x=110"),
				Arguments.of(g_173, BigInteger.valueOf(176), "\u00E1", "g_173 x=111"),
				Arguments.of(g_173, BigInteger.valueOf(52), "\u00E2", "g_173 x=112"),
				Arguments.of(g_173, BigInteger.valueOf(277), "\u00E3", "g_173 x=113"),
				Arguments.of(g_173, BigInteger.valueOf(157), "\u00E4", "g_173 x=114"),
				Arguments.of(g_173, BigInteger.valueOf(39), "\u00E5", "g_173 x=115"),
				Arguments.of(g_173, BigInteger.valueOf(270), "\u00E6", "g_173 x=116"),
				Arguments.of(g_173, BigInteger.valueOf(156), "\u00E7", "g_173 x=117"),
				Arguments.of(g_173, BigInteger.valueOf(44), "\u00E8", "g_173 x=118"),
				Arguments.of(g_173, BigInteger.valueOf(281), "\u00E9", "g_173 x=119"),
				Arguments.of(g_173, BigInteger.valueOf(173), "\u00EA", "g_173 x=120"),
				Arguments.of(g_173, BigInteger.valueOf(67), "\u00EB", "g_173 x=121"),
				Arguments.of(g_173, BigInteger.valueOf(310), "\u00EC", "g_173 x=122"),
				Arguments.of(g_173, BigInteger.valueOf(208), "\u00ED", "g_173 x=123"),
				Arguments.of(g_173, BigInteger.valueOf(108), "\u00EE", "g_173 x=124"),
				Arguments.of(g_173, BigInteger.valueOf(10), "\u00EF", "g_173 x=125"),
				Arguments.of(g_173, BigInteger.valueOf(261), "\u00F0", "g_173 x=126"),
				Arguments.of(g_173, BigInteger.valueOf(167), "\u00F1", "g_173 x=127"),
				Arguments.of(g_173, BigInteger.valueOf(75), "\u00F2", "g_173 x=128"),
				Arguments.of(g_173, BigInteger.valueOf(332), "\u00F3", "g_173 x=129"),
				Arguments.of(g_173, BigInteger.valueOf(244), "\u00F4", "g_173 x=130"),
				Arguments.of(g_173, BigInteger.valueOf(158), "\u00F5", "g_173 x=131"),
				Arguments.of(g_173, BigInteger.valueOf(74), "\u00F6", "g_173 x=132"),
				Arguments.of(g_173, BigInteger.valueOf(339), "\u00F8", "g_173 x=133"),
				Arguments.of(g_173, BigInteger.valueOf(259), "\u00F9", "g_173 x=134"),
				Arguments.of(g_173, BigInteger.valueOf(181), "\u00FA", "g_173 x=135"),
				Arguments.of(g_173, BigInteger.valueOf(105), "\u00FB", "g_173 x=136"),
				Arguments.of(g_173, BigInteger.valueOf(31), "\u00FC", "g_173 x=137"),
				Arguments.of(g_173, BigInteger.valueOf(306), "\u00FD", "g_173 x=138"),
				Arguments.of(g_173, BigInteger.valueOf(236), "\u00FE", "g_173 x=139"),
				Arguments.of(g_173, BigInteger.valueOf(168), "\u00FF", "g_173 x=140"),
				Arguments.of(g_173, BigInteger.valueOf(102), " #", "g_173 x=141"),
				Arguments.of(g_173, BigInteger.valueOf(38), "  ", "g_173 x=142"),
				Arguments.of(g_173, BigInteger.valueOf(323), " '", "g_173 x=143"),
				Arguments.of(g_173, BigInteger.valueOf(263), " (", "g_173 x=144"),
				Arguments.of(g_173, BigInteger.valueOf(205), " )", "g_173 x=145"),
				Arguments.of(g_173, BigInteger.valueOf(149), " ,", "g_173 x=146"),
				Arguments.of(g_173, BigInteger.valueOf(95), " -", "g_173 x=147"),
				Arguments.of(g_173, BigInteger.valueOf(43), " .", "g_173 x=148"),
				Arguments.of(g_173, BigInteger.valueOf(340), " /", "g_173 x=149"),
				Arguments.of(g_173, BigInteger.valueOf(292), " 0", "g_173 x=150"),
				Arguments.of(g_173, BigInteger.valueOf(246), " 1", "g_173 x=151"),
				Arguments.of(g_173, BigInteger.valueOf(202), " 2", "g_173 x=152"),
				Arguments.of(g_173, BigInteger.valueOf(160), " 3", "g_173 x=153"),
				Arguments.of(g_173, BigInteger.valueOf(120), " 4", "g_173 x=154"),
				Arguments.of(g_173, BigInteger.valueOf(82), " 5", "g_173 x=155"),
				Arguments.of(g_173, BigInteger.valueOf(46), " 6", "g_173 x=156"),
				Arguments.of(g_173, BigInteger.valueOf(12), " 7", "g_173 x=157"),
				Arguments.of(g_173, BigInteger.valueOf(327), " 8", "g_173 x=158"),
				Arguments.of(g_173, BigInteger.valueOf(297), " 9", "g_173 x=159"),
				Arguments.of(g_173, BigInteger.valueOf(269), " A", "g_173 x=160"),
				Arguments.of(g_173, BigInteger.valueOf(243), " B", "g_173 x=161"),
				Arguments.of(g_173, BigInteger.valueOf(219), " C", "g_173 x=162"),
				Arguments.of(g_173, BigInteger.valueOf(197), " D", "g_173 x=163"),
				Arguments.of(g_173, BigInteger.valueOf(177), " E", "g_173 x=164"),
				Arguments.of(g_173, BigInteger.valueOf(159), " F", "g_173 x=165"),
				Arguments.of(g_173, BigInteger.valueOf(143), " G", "g_173 x=166"),
				Arguments.of(g_173, BigInteger.valueOf(129), " H", "g_173 x=167"),
				Arguments.of(g_173, BigInteger.valueOf(117), " I", "g_173 x=168"),
				Arguments.of(g_173, BigInteger.valueOf(107), " J", "g_173 x=169"),
				Arguments.of(g_173, BigInteger.valueOf(99), " K", "g_173 x=170"),
				Arguments.of(g_173, BigInteger.valueOf(93), " L", "g_173 x=171"),
				Arguments.of(g_173, BigInteger.valueOf(89), " M", "g_173 x=172"),
				Arguments.of(g_173, BigInteger.valueOf(87), " N", "g_173 x=173")
		);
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
