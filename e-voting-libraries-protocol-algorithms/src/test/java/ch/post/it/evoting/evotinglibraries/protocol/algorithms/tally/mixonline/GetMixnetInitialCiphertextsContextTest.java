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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixonline;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;

@DisplayName("A GetMixnetInitialCiphertextsContext built with")
class GetMixnetInitialCiphertextsContextTest {

	private ElGamalGenerator elGamalGenerator;
	private GqGroup encryptionGroup;
	private int numberOfWriteInsPlusOne;
	private int numberOfEligibleVoters;
	private ElGamalMultiRecipientPublicKey electionPublicKey;

	@BeforeEach
	void setUp() {
		encryptionGroup = GroupTestData.getGqGroup();
		numberOfWriteInsPlusOne = 3;
		numberOfEligibleVoters = 40;
		elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		electionPublicKey = elGamalGenerator.genRandomPublicKey(numberOfWriteInsPlusOne);
	}

	@Test
	@DisplayName("null parameters throws NullPointerException.")
	void nullParametersThrows() {
		assertThrows(NullPointerException.class,
				() -> new GetMixnetInitialCiphertextsContext(null, numberOfEligibleVoters, numberOfWriteInsPlusOne, electionPublicKey));
		assertThrows(NullPointerException.class,
				() -> new GetMixnetInitialCiphertextsContext(encryptionGroup, numberOfEligibleVoters, numberOfWriteInsPlusOne, null));
	}

	@Test
	@DisplayName("too small number of eligible voters throws IllegalArgumentException.")
	void tooSmallNumberOfEligibleVotersThrows() {
		final int tooSmallNumberOfEligibleVoters = 0;

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsContext(encryptionGroup, tooSmallNumberOfEligibleVoters, numberOfWriteInsPlusOne,
						electionPublicKey));
		assertEquals("The number of eligible voters must be strictly positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("too small number of write-ins + 1 throws IllegalArgumentException.")
	void tooSmallNumberOfWriteInsPlusOneThrows() {
		final int tooSmallNumberOfWriteInsPlusOne = 0;

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsContext(encryptionGroup, numberOfEligibleVoters, tooSmallNumberOfWriteInsPlusOne,
						electionPublicKey));
		assertEquals("The number of write-ins + 1 must be strictly positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("too big number of write-ins + 1 throws IllegalArgumentException.")
	void tooBigNumberOfWriteInsPlusOneThrows() {
		final int tooBigNumberOfWriteInsPlusOne = MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 2;

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsContext(encryptionGroup, numberOfEligibleVoters, tooBigNumberOfWriteInsPlusOne,
						electionPublicKey));
		final String expected = String.format(
				"The number of write-ins + 1 must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				tooBigNumberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("election public key with different group throws IllegalArgumentException.")
	void differentGroupElectionPublicKeyThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsContext(differentGqGroup, numberOfEligibleVoters, numberOfWriteInsPlusOne,
						electionPublicKey));
		assertEquals("The election public key's group must be equal to the encryption group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("strictly greater number of write-ins + 1 than number of election public key elements throws IllegalArgumentException.")
	void strictlyGreaterNumberOfWriteInsPlusOneThrows() {
		final int moreNumberOfWriteInsPlusOne = electionPublicKey.size() + 1;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsContext(encryptionGroup, 40, moreNumberOfWriteInsPlusOne, electionPublicKey));

		final String expected = String.format(
				"The election public key must have at least as many elements as the number of write-ins + 1. [delta: %s, delta_max: %s]",
				moreNumberOfWriteInsPlusOne, electionPublicKey.size());
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("getMixnetInitialCiphertexts with number of write-ins plus one greater than election public key length throws an IllegalArgumentException")
	void tooSmallElectionPublicKey() {
		final ElGamalMultiRecipientPublicKey tooShortEpk = elGamalGenerator.genRandomPublicKey(numberOfWriteInsPlusOne - 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsContext(encryptionGroup, 40, numberOfWriteInsPlusOne, tooShortEpk));

		final String expected = String.format(
				"The election public key must have at least as many elements as the number of write-ins + 1. [delta: %s, delta_max: %s]",
				numberOfWriteInsPlusOne, numberOfWriteInsPlusOne - 1);
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("valid parameters does not throw.")
	void ValidParametersDoesNotThrow() {
		final GetMixnetInitialCiphertextsContext result = assertDoesNotThrow(
				() -> new GetMixnetInitialCiphertextsContext(encryptionGroup, numberOfEligibleVoters, numberOfWriteInsPlusOne,
						electionPublicKey));

		assertEquals(encryptionGroup, result.encryptionGroup());
		assertEquals(numberOfWriteInsPlusOne, result.numberOfWriteInsPlusOne());
		assertEquals(numberOfEligibleVoters, result.numberOfEligibleVoters());
		assertEquals(electionPublicKey, result.electionPublicKey());
	}

}