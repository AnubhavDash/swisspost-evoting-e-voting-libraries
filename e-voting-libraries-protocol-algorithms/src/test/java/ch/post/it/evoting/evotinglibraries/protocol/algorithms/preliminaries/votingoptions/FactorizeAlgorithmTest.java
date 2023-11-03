/*
 * (c) Copyright 2023 Swiss Post Ltd.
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
	}

	@Test
	@DisplayName("valid parameters works as expected")
	void factorizeTest() {
		final GroupVector<PrimeGqElement, GqGroup> factors = factorizeAlgorithm.factorize(x, encodingPrimes, psi);
		assertEquals(psi, factors.size());

		final GroupVector<PrimeGqElement, GqGroup> expectedFactors = Stream.of(3, 7)
				.map(value -> PrimeGqElement.PrimeGqElementFactory.fromValue(value, gqGroup))
				.collect(GroupVector.toGroupVector());
		assertEquals(expectedFactors, factors);
	}

	@Test
	@DisplayName("any null parameters throws NullPointerException")
	void factorizeNullParams() {
		assertThrows(NullPointerException.class, () -> factorizeAlgorithm.factorize(null, encodingPrimes, psi));
		assertThrows(NullPointerException.class, () -> factorizeAlgorithm.factorize(x, null, psi));
	}

	@Test
	@DisplayName("empty encoding primes throws IllegalArgumentException")
	void factorizeEmptyEncodingPrimes() {
		final GroupVector<PrimeGqElement, GqGroup> emptyList = GroupVector.from(Collections.emptyList());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> factorizeAlgorithm.factorize(x, emptyList, psi));
		assertEquals("The encoding primes must not be empty.", exception.getMessage());
	}

	@Test
	@DisplayName("invalid psi throws IllegalArgumentException")
	void factorizeInvalidPsi() {
		final IllegalArgumentException illegalArgumentException1 = assertThrows(IllegalArgumentException.class,
				() -> factorizeAlgorithm.factorize(x, encodingPrimes, 0));
		assertEquals("Psi must be within the bounds [1, 120].", illegalArgumentException1.getMessage());

		final IllegalArgumentException illegalArgumentException2 = assertThrows(IllegalArgumentException.class,
				() -> factorizeAlgorithm.factorize(x, encodingPrimes, 121));
		assertEquals("Psi must be within the bounds [1, 120].", illegalArgumentException2.getMessage());
	}

	@Test
	@DisplayName("encoding primes containing duplicates throws IllegalArgumentException")
	void factorizeEncodingPrimesWithDuplicate() {
		final List<PrimeGqElement> listInvalidEncodingPrimes = new ArrayList<>(encodingPrimes);
		listInvalidEncodingPrimes.add(encodingPrimes.get(0));
		final GroupVector<PrimeGqElement, GqGroup> invalidEncodingPrimes = GroupVector.from(listInvalidEncodingPrimes);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> factorizeAlgorithm.factorize(x, invalidEncodingPrimes, psi));
		assertEquals("The encoding primes must not contain duplicates.", exception.getMessage());
	}

	@Test
	@DisplayName("x and encoding primes from different groups throws IllegalArgumentException")
	void factorizeXEncodingPrimesDiffGroup() {
		final GqGroup otherGqGroup = new GqGroup(BigInteger.valueOf(23), BigInteger.valueOf(11), BigInteger.valueOf(2));
		final GqElement otherX = GqElementFactory.fromValue(BigInteger.valueOf(4), otherGqGroup);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> factorizeAlgorithm.factorize(otherX, encodingPrimes, psi));
		assertEquals("The element x and the encoding primes must be part of the same group.", exception.getMessage());
	}

	@Test
	@DisplayName("factorization not possible with given encoding primes throws IllegalArgumentException")
	void factorizeImpossibleFactorization() {
		final GqElement invalidX = GqElementFactory.fromValue(BigInteger.valueOf(9), gqGroup);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> factorizeAlgorithm.factorize(invalidX, encodingPrimes, psi));
		final String expectedMessage = String.format(
				"The message x could not be factorized using the provided encoding primes. [x: %s, p_tilde: %s]",
				invalidX, encodingPrimes);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("factorization not matching psi throws IllegalArgumentException")
	void factorizeInvalidFactorization() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> factorizeAlgorithm.factorize(x, encodingPrimes, 3));
		final String errorMessage = String
				.format("The actual number of prime factors does not match the expected number of factors psi. [expected: %d, found: %d]", 3, psi);
		assertEquals(errorMessage, exception.getMessage());
	}
}
