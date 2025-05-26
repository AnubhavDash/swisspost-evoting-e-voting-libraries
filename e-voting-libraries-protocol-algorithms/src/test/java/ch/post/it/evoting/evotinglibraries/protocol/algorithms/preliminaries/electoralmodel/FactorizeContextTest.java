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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

@DisplayName("FactorizeContext with")
class FactorizeContextTest {
	private static int numberOfSelections;
	private static GqGroup encryptionGroup;
	private static GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions;

	@BeforeAll
	public static void setUp() {
		numberOfSelections = 46;
		encryptionGroup = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(2));
		encodedVotingOptions = Stream.of(3, 7, 17, 37)
				.map(value -> PrimeGqElement.PrimeGqElementFactory.fromValue(value, encryptionGroup))
				.collect(GroupVector.toGroupVector());
	}

	@Test
	@DisplayName("null parameters throws NullPointerException.")
	void nullParametersThrows() {
		assertThrows(NullPointerException.class, () -> new FactorizeContext(null, encodedVotingOptions, numberOfSelections));
		assertThrows(NullPointerException.class, () -> new FactorizeContext(encryptionGroup, null, numberOfSelections));
	}

	@Test
	@DisplayName("empty encodedVotingOptions throws IllegalArgumentException.")
	void emptyEncodedVotingOptionsThrows() {
		final GroupVector<PrimeGqElement, GqGroup> emptyEncodedVotingOptions = GroupVector.empty();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new FactorizeContext(encryptionGroup, emptyEncodedVotingOptions, numberOfSelections));
		final String expected = "There must be at least one encoded voting option.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("encodedVotingOptions containing duplicates throws IllegalArgumentException.")
	void encodedVotingOptionsWithDuplicatesThrows() {
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptionsWithDuplicates = Stream.of(3, 3, 17, 17)
				.map(value -> PrimeGqElement.PrimeGqElementFactory.fromValue(value, encryptionGroup))
				.collect(GroupVector.toGroupVector());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new FactorizeContext(encryptionGroup, encodedVotingOptionsWithDuplicates, numberOfSelections));
		final String expected = "The encoded voting options must not contain duplicates.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("encodedVotingOptions' group not same as the encryption group throws IllegalArgumentException.")
	void encodedVotingOptionsGroupNotEqualsToGqGroupThrows() {
		final GqGroup differentEncryptionGroup = new GqGroup(BigInteger.valueOf(47), BigInteger.valueOf(23), BigInteger.valueOf(3));
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new FactorizeContext(differentEncryptionGroup, encodedVotingOptions, numberOfSelections));
		final String expected = "The encoded voting options' group must be the same as the encryption group.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("numberOfSelections too small throws IllegalArgumentException.")
	void numberOfSelectionsTooSmallThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new FactorizeContext(encryptionGroup, encodedVotingOptions, 0));
		final String expected = "The number of selections must be strictly positive.";
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("numberOfSelections too big throws IllegalArgumentException.")
	void numberOfSelectionsTooBigThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new FactorizeContext(encryptionGroup, encodedVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1));
		final String expected = String.format(
				"The number of selections must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS + 1, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}
}
