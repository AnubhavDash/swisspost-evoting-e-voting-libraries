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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.utils.Validations;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;

@DisplayName("A VerifyMixDecInput built with")
class VerifyMixDecInputTest extends TestGroupSetup {

	private static final int N = 2;
	private static final int l = 1;

	private final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private final VerifyMixDecHelper verifyMixDecOnlineHelper = new VerifyMixDecHelper(gqGroup);

	private GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts;
	private VerifiableShuffle verifiableShuffle;
	private VerifiableDecryptions verifiableDecryptions;

	@BeforeEach
	void setUp() {
		initialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		verifiableShuffle = new VerifiableShuffle(ciphertexts, verifyMixDecOnlineHelper.createShuffleArgument(N, l));
		final DecryptionProof decryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
	}

	@Test
	@DisplayName("valid parameters does not throw")
	void validParams() {
		final VerifyMixDecInput verifyMixDecInput = new VerifyMixDecInput(initialCiphertexts,
				Collections.singletonList(verifiableShuffle), Collections.singletonList(verifiableDecryptions)
		);

		final List<GqGroup> gqGroups = Arrays.asList(initialCiphertexts.getGroup(),
				verifyMixDecInput.precedingVerifiableShuffledVotes().get(0).shuffleArgument().getGroup(),
				verifyMixDecInput.precedingVerifiableDecryptedVotes().get(0).getGroup());
		assertTrue(Validations.allEqual(gqGroups.stream(), Function.identity()));
	}

	@Test
	@DisplayName("any null param throws NullPointerException")
	void nullParamsThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		assertAll(
				() -> assertThrows(NullPointerException.class, () -> new VerifyMixDecInput(null, precedingVerifiableShuffledVotes,
						precedingVerifiableDecryptedVotes)),
				() -> assertThrows(NullPointerException.class, () -> new VerifyMixDecInput(initialCiphertexts, null,
						precedingVerifiableDecryptedVotes)),
				() -> assertThrows(NullPointerException.class, () -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes,
						null))
		);
	}

	@Test
	@DisplayName("shuffles and decryptions not having the same size throws IllegalArgumentException")
	void differentSizeShufflesDecryptions() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The verifiable shuffles and verifiable decryptions lists must have the same size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("shuffles containing null throws IllegalArgumentException")
	void shuffleContainingNullThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(null);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The verifiable shuffles must not contain any null.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("decryptions containing null throws IllegalArgumentException")
	void decryptionsContainingNullThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(null);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The verifiable decryptions must not contain any null.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("shuffles not having the same group throws IllegalArgumentException")
	void differentGroupShufflesThrows() {
		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = otherElGamalGenerator.genRandomCiphertextVector(N, l);
		final VerifyMixDecHelper otherVerifyMixDecOnlineHelper = new VerifyMixDecHelper(otherGqGroup);

		final VerifiableShuffle otherVerifiableShuffle = new VerifiableShuffle(otherCiphertexts,
				otherVerifyMixDecOnlineHelper.createShuffleArgument(N, l));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, otherVerifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The verifiable shuffles must all have the same group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("shuffles ciphertexts not having the same element size throws IllegalArgumentException")
	void differentElementSizeShufflesCiphertextsThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);
		final VerifiableShuffle otherVerifiableShuffle = new VerifiableShuffle(otherCiphertexts,
				verifyMixDecOnlineHelper.createShuffleArgument(N, l + 1));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, otherVerifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The verifiable shuffles ciphertexts must all have the same element size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("shuffles ciphertexts not having the same size throws IllegalArgumentException")
	void differentSizeShufflesCiphertextsThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(N + 1, l);
		final VerifiableShuffle otherVerifiableShuffle = new VerifiableShuffle(otherCiphertexts,
				verifyMixDecOnlineHelper.createShuffleArgument(N + 1, l));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, otherVerifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, verifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The verifiable shuffles ciphertexts vectors must all have the same size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("decryptions not having the same group throws IllegalArgumentException")
	void differentGroupDecryptionsThrows() {
		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = otherElGamalGenerator.genRandomCiphertextVector(N, l);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(otherZqGroupGenerator.genRandomZqElementMember(),
				otherZqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts, GroupVector.of(otherDecryptionProof,
				otherDecryptionProof));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The verifiable decryptions must all have the same group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("decryptions proofs not having the same element size throws IllegalArgumentException")
	void differentElementSizeDecryptionsProofsThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l + 1));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts, GroupVector.of(otherDecryptionProof,
				otherDecryptionProof));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The verifiable decryptions must all have the same element size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("decryptions not having the same size throws IllegalArgumentException")
	void differentSizeDecryptionsThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(1, l);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts, GroupVector.of(otherDecryptionProof));

		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Arrays.asList(verifiableShuffle, verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Arrays.asList(verifiableDecryptions, otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The verifiable decryptions proofs must all have the same size.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and shuffled ciphertexts not having the same size throws IllegalArgumentException")
	void initialShuffledCiphertextsDifferentSizeThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherInitialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N + 1, l);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(otherInitialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The initial ciphertexts vector and verifiable shuffles ciphertexts vector must have the same size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and shuffled ciphertexts not having the same element size throws IllegalArgumentException")
	void initialShuffledCiphertextsDifferentElementSizeThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherInitialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(otherInitialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The initial ciphertexts and verifiable shuffles ciphertexts must have the same element size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and shuffled ciphertexts not having the same element size throws IllegalArgumentException")
	void initialDecryptionsCiphertextsDifferentSizeThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(1, l);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts,
				GroupVector.of(otherDecryptionProof));
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The initial ciphertexts vector and verifiable decryptions ciphertexts vector must have the same size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and decryptions ciphertexts not having the same element size throws IllegalArgumentException")
	void initialDecryptionsCiphertextsDifferentElementSizeThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l + 1));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts,
				GroupVector.of(otherDecryptionProof, otherDecryptionProof));
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The initial ciphertexts and verifiable decryptions ciphertexts must have the same element size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and shuffled ciphertexts not having the same group throws IllegalArgumentException")
	void initialShuffledCiphertextsDifferentGroupThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(verifiableDecryptions);

		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherInitialCiphertexts = otherElGamalGenerator.genRandomCiphertextVector(N, l);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(otherInitialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The initial ciphertexts and verifiable shuffles must have the same group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial and decrypted ciphertexts not having the same group throws IllegalArgumentException")
	void initialDecryptedCiphertextsDifferentGroupThrows() {
		final List<VerifiableShuffle> precedingVerifiableShuffledVotes = Collections.singletonList(verifiableShuffle);

		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> otherCiphertexts = otherElGamalGenerator.genRandomCiphertextVector(N, l);

		final DecryptionProof otherDecryptionProof = new DecryptionProof(otherZqGroupGenerator.genRandomZqElementMember(),
				otherZqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions otherVerifiableDecryptions = new VerifiableDecryptions(otherCiphertexts,
				GroupVector.of(otherDecryptionProof, otherDecryptionProof));
		final List<VerifiableDecryptions> precedingVerifiableDecryptedVotes = Collections.singletonList(otherVerifiableDecryptions);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecInput(initialCiphertexts, precedingVerifiableShuffledVotes, precedingVerifiableDecryptedVotes
				));
		assertEquals("The initial ciphertexts and verifiable decryptions must have the same group.", Throwables.getRootCause(exception).getMessage());
	}
}
