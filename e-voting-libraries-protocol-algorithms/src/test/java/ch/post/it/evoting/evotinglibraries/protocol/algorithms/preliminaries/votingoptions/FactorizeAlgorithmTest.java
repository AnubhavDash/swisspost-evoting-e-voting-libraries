/*
 * (c) Copyright 2024 Swiss Post Ltd.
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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions;

import static ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

@DisplayName("Factorize with")
class FactorizeAlgorithmTest {

	private static FactorizeAlgorithm factorizeAlgorithm;
	private static FactorizeContext factorizeContext;
	private static GqGroup gqGroup;
	private static GroupVector<PrimeGqElement, GqGroup> encodingPrimes;
	private static GqElement x;
	private static int psi;

	@BeforeAll
	public static void setUpAll() {
		factorizeAlgorithm = new FactorizeAlgorithm();
		// Set up a GqGroup and valid primes encoding the voting options.
		gqGroup = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(2));
		encodingPrimes = Stream.of(3, 7, 17, 37)
				.map(value -> PrimeGqElement.PrimeGqElementFactory.fromValue(value, gqGroup))
				.collect(GroupVector.toGroupVector());

		// Create a message x to be factorized.
		x = GqElementFactory.fromValue(BigInteger.valueOf(21), gqGroup);

		// Expected number of factors for message x (3 * 7 = 21).
		psi = 2;

		factorizeContext = new FactorizeContext(gqGroup, encodingPrimes, psi);
	}

	@Test
	@DisplayName("valid parameters works as expected")
	void factorizeTest() {
		final GroupVector<PrimeGqElement, GqGroup> factors = factorizeAlgorithm.factorize(factorizeContext, x);
		assertEquals(psi, factors.size());

		final GroupVector<PrimeGqElement, GqGroup> expectedFactors = Stream.of(3, 7)
				.map(value -> PrimeGqElement.PrimeGqElementFactory.fromValue(value, gqGroup))
				.collect(GroupVector.toGroupVector());
		assertEquals(expectedFactors, factors);
	}

	@Test
	@DisplayName("any null parameters throws NullPointerException")
	void factorizeNullParams() {
		assertThrows(NullPointerException.class, () -> factorizeAlgorithm.factorize(null, x));
		assertThrows(NullPointerException.class, () -> factorizeAlgorithm.factorize(factorizeContext, null));
	}

	@Test
	@DisplayName("empty encoding primes throws IllegalArgumentException")
	void factorizeEmptyEncodingPrimes() {
		final GroupVector<PrimeGqElement, GqGroup> emptyEncodingPrimes = GroupVector.from(Collections.emptyList());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new FactorizeContext(gqGroup, emptyEncodingPrimes, psi));
		assertEquals("There must be at least one encoded voting option.", exception.getMessage());
	}

	@Test
	@DisplayName("invalid psi throws IllegalArgumentException")
	void factorizeInvalidPsi() {
		final IllegalArgumentException illegalArgumentException1 = assertThrows(IllegalArgumentException.class,
				() -> new FactorizeContext(gqGroup, encodingPrimes, 0));
		assertEquals("The number of selections must be strictly positive.", illegalArgumentException1.getMessage());

		final IllegalArgumentException illegalArgumentException2 = assertThrows(IllegalArgumentException.class,
				() -> new FactorizeContext(gqGroup, encodingPrimes, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1));
		final String expected = String.format(
				"The number of selections must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, illegalArgumentException2.getMessage());
	}

	@Test
	@DisplayName("encoding primes containing duplicates throws IllegalArgumentException")
	void factorizeEncodingPrimesWithDuplicate() {
		final List<PrimeGqElement> listInvalidEncodingPrimes = new ArrayList<>(encodingPrimes);
		listInvalidEncodingPrimes.add(encodingPrimes.get(0));
		final GroupVector<PrimeGqElement, GqGroup> invalidEncodingPrimes = GroupVector.from(listInvalidEncodingPrimes);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new FactorizeContext(gqGroup, invalidEncodingPrimes, psi));
		assertEquals("The encoded voting options must not contain duplicates.", exception.getMessage());
	}

	@Test
	@DisplayName("x and encoding primes from different groups throws IllegalArgumentException")
	void factorizeXEncodingPrimesDiffGroup() {
		final GqGroup otherGqGroup = new GqGroup(BigInteger.valueOf(23), BigInteger.valueOf(11), BigInteger.valueOf(2));
		final GqElement otherX = GqElementFactory.fromValue(BigInteger.valueOf(4), otherGqGroup);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> factorizeAlgorithm.factorize(factorizeContext, otherX));
		assertEquals("The context and input must have the same encryption group.", exception.getMessage());
	}

	@Test
	@DisplayName("factorization not possible with given encoding primes throws IllegalArgumentException")
	void factorizeImpossibleFactorization() {
		final GqElement invalidX = GqElementFactory.fromValue(BigInteger.valueOf(9), gqGroup);

		final FactorizeContext contextWithSmallSelection = new FactorizeContext(gqGroup, encodingPrimes, 1);
		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> factorizeAlgorithm.factorize(contextWithSmallSelection, invalidX));
		final String expectedMessage = String.format(
				"The message x could not be factorized using the provided encoding primes. [x: %s, p_tilde: %s]",
				invalidX, encodingPrimes);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("factorization not matching psi throws IllegalArgumentException")
	void factorizeInvalidFactorization() {
		final FactorizeContext psiNotMatchingContext = new FactorizeContext(gqGroup, encodingPrimes, 3);
		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> factorizeAlgorithm.factorize(psiNotMatchingContext, x));
		final String errorMessage = String
				.format("The actual number of prime factors does not match the expected number of factors psi. [i: %s, psi: %s]", psi, 3);
		assertEquals(errorMessage, exception.getMessage());
	}
}
