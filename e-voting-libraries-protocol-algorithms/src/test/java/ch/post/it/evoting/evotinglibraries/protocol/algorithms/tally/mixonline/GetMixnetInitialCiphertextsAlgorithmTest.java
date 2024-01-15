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

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import java.math.BigInteger;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;

/**
 * Tests of GetMixnetInitialCiphertextsAlgorithm.
 */
@DisplayName("A GetMixnetInitialCiphertextsAlgorithm calling")
class GetMixnetInitialCiphertextsAlgorithmTest extends TestGroupSetup {

	private static final Random RANDOM_SERVICE = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private static GetMixnetInitialCiphertextsAlgorithm getMixnetInitialCiphertextsAlgorithm;
	private static ElGamal elGamal;

	private final Map<String, ElGamalMultiRecipientCiphertext> listOfConfirmedVotes = new LinkedHashMap<>();

	private int numberOfWriteInsPlusOne;
	private ElGamalMultiRecipientPublicKey electionPublicKey;
	private EncryptedVerifiableVote encryptedVerifiableVote1;
	private EncryptedVerifiableVote encryptedVerifiableVote2;
	private EncryptedVerifiableVote encryptedVerifiableVote3;
	private GetMixnetInitialCiphertextsContext getMixnetInitialCiphertextsContext;
	private GetMixnetInitialCiphertextsInput getMixnetInitialCiphertextsInput;

	@BeforeAll
	static void setupAll() {
		elGamal = ElGamalFactory.createElGamal();
		getMixnetInitialCiphertextsAlgorithm = new GetMixnetInitialCiphertextsAlgorithm(HashFactory.createHash(), BaseEncodingFactory.createBase64(),
				elGamal);
	}

	@BeforeEach
	void setup() {
		final String electionEventId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);
		numberOfWriteInsPlusOne = 2;
		final String verificationCardSetId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);

		// To be able to verify order.
		final String verificationCardId1 = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
		final ContextIds contextIds1 = new ContextIds(electionEventId, verificationCardSetId, verificationCardId1);
		final String verificationCardId2 = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
		final ContextIds contextIds2 = new ContextIds(electionEventId, verificationCardSetId, verificationCardId2);
		final String verificationCardId3 = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaab";
		final ContextIds contextIds3 = new ContextIds(electionEventId, verificationCardSetId, verificationCardId3);

		encryptedVerifiableVote1 = genEncryptedVerifiableVote(elGamalGenerator, contextIds1);
		encryptedVerifiableVote2 = genEncryptedVerifiableVote(elGamalGenerator, contextIds2);
		encryptedVerifiableVote3 = genEncryptedVerifiableVote(elGamalGenerator, contextIds3);

		listOfConfirmedVotes.put(encryptedVerifiableVote1.contextIds().verificationCardId(), encryptedVerifiableVote1.encryptedVote());
		listOfConfirmedVotes.put(encryptedVerifiableVote2.contextIds().verificationCardId(), encryptedVerifiableVote2.encryptedVote());
		listOfConfirmedVotes.put(encryptedVerifiableVote3.contextIds().verificationCardId(), encryptedVerifiableVote3.encryptedVote());

		electionPublicKey = elGamalGenerator.genRandomPublicKey(numberOfWriteInsPlusOne);

		getMixnetInitialCiphertextsContext = new GetMixnetInitialCiphertextsContext(gqGroup, numberOfWriteInsPlusOne);
		getMixnetInitialCiphertextsInput = new GetMixnetInitialCiphertextsInput(listOfConfirmedVotes, electionPublicKey);
	}

	@Test
	@DisplayName("getMixnetInitialCiphertexts with null arguments throws a NullPointerException")
	void nullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(getMixnetInitialCiphertextsContext, null));
		assertThrows(NullPointerException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(null, getMixnetInitialCiphertextsInput));
	}

	@Test
	@DisplayName("getMixnetInitialCiphertexts with different encryption group for context and input throws IllegalArgumentException")
	void differentEncryptionGroupThrows() {
		final GetMixnetInitialCiphertextsContext contextDifferentGroup = spy(getMixnetInitialCiphertextsContext);
		doReturn(otherGqGroup).when(contextDifferentGroup).encryptionGroup();

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(contextDifferentGroup, getMixnetInitialCiphertextsInput));
		assertEquals("The context and input must have the same encryption group.", exception.getMessage());
	}

	@Test
	@DisplayName("size of ciphertexts different than number of write-ins + 1 throws IllegalArgumentException.")
	void differentSizeOfCiphertextsThrows() {
		final ElGamalMultiRecipientCiphertext differentSizeEncryptedVote = elGamalGenerator.genRandomCiphertext(listOfConfirmedVotes.size() + 1);
		final Map<String, ElGamalMultiRecipientCiphertext> differentSizeVotes = new HashMap<>();
		differentSizeVotes.put(RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet), differentSizeEncryptedVote);
		final GetMixnetInitialCiphertextsInput differentSizeVotesInput = new GetMixnetInitialCiphertextsInput(differentSizeVotes, electionPublicKey);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(getMixnetInitialCiphertextsContext, differentSizeVotesInput));
		assertEquals("The ciphertexts must be of size number of allowed write-ins + 1.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("strictly greater number of write-ins + 1 than number of election public key elements throws IllegalArgumentException.")
	void strictlyGreaterNumberOfWriteInsPlusOneThrows() {
		final int moreNumberOfWriteInsPlusOne = electionPublicKey.size() + 1;
		final GetMixnetInitialCiphertextsContext moreNumberOfWriteInsPlusOneContext = new GetMixnetInitialCiphertextsContext(
				getMixnetInitialCiphertextsContext.encryptionGroup(), moreNumberOfWriteInsPlusOne);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(moreNumberOfWriteInsPlusOneContext,
						getMixnetInitialCiphertextsInput));
		assertEquals("The ciphertexts must be of size number of allowed write-ins + 1.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("getMixnetInitialCiphertexts with number of write-ins plus one greater than election public key length throws an IllegalArgumentException")
	void tooSmallElectionPublicKey() {
		final GetMixnetInitialCiphertextsContext context = new GetMixnetInitialCiphertextsContext(
				getMixnetInitialCiphertextsContext.encryptionGroup(), numberOfWriteInsPlusOne);
		final ElGamalMultiRecipientPublicKey tooShortEpk = elGamalGenerator.genRandomPublicKey(numberOfWriteInsPlusOne - 1);
		final GetMixnetInitialCiphertextsInput tooShortEpkInput = new GetMixnetInitialCiphertextsInput(listOfConfirmedVotes, tooShortEpk);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(context, tooShortEpkInput));
		assertEquals(String.format(
				"The election public key must have at least as many elements as the number of allowed write-ins + 1. [delta_hat: %s, delta: %s]",
				numberOfWriteInsPlusOne, numberOfWriteInsPlusOne - 1), exception.getMessage());
	}

	@Test
	@DisplayName("getMixnetInitialCiphertexts with one vote adds trivial votes")
	void oneVoteAddsTrivialVotes() {
		final Map<String, ElGamalMultiRecipientCiphertext> oneVote = Collections.singletonMap(
				encryptedVerifiableVote1.contextIds().verificationCardId(),
				encryptedVerifiableVote1.encryptedVote());
		final GetMixnetInitialCiphertextsInput oneVoteInput = new GetMixnetInitialCiphertextsInput(oneVote, electionPublicKey);
		final GetMixnetInitialCiphertextsOutput getMixnetInitialCiphertextsOutput = assertDoesNotThrow(
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(getMixnetInitialCiphertextsContext, oneVoteInput));
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = getMixnetInitialCiphertextsOutput.mixnetInitialCiphertexts();

		assertEquals(3, initialCiphertexts.size());

		final GqGroup group = electionPublicKey.getGroup();
		final ElGamalMultiRecipientMessage oneMessage = elGamal.ones(group, numberOfWriteInsPlusOne);
		final ZqElement oneExponent = ZqElement.create(1, ZqGroup.sameOrderAs(group));
		final ElGamalMultiRecipientCiphertext E_trivial = elGamal.getCiphertext(oneMessage, oneExponent, electionPublicKey);
		assertEquals(E_trivial, initialCiphertexts.get(1));
		assertEquals(E_trivial, initialCiphertexts.get(2));
	}

	@Test
	@DisplayName("two votes gets valid ciphertexts")
	void twoVotesGetsValidOutput() {
		final GetMixnetInitialCiphertextsOutput getMixnetInitialCiphertextsOutput = assertDoesNotThrow(
				() -> getMixnetInitialCiphertextsAlgorithm.getMixnetInitialCiphertexts(getMixnetInitialCiphertextsContext,
						getMixnetInitialCiphertextsInput));
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = getMixnetInitialCiphertextsOutput.mixnetInitialCiphertexts();

		assertEquals(3, initialCiphertexts.size());

		// Ensure ordering has been done.
		assertEquals(initialCiphertexts.get(0), encryptedVerifiableVote2.encryptedVote());
		assertEquals(initialCiphertexts.get(1), encryptedVerifiableVote3.encryptedVote());
		assertEquals(initialCiphertexts.get(2), encryptedVerifiableVote1.encryptedVote());
	}

	@Test
	@DisplayName("order correctly orders confirmed votes")
	void correctlyOrdersVotes() {
		final Map<String, ElGamalMultiRecipientCiphertext> votes = new LinkedHashMap<>();
		votes.put("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne));
		votes.put("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne));
		votes.put("11111111111111111111111111111111", elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne));
		votes.put("CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC", elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne));

		final Map<String, ElGamalMultiRecipientCiphertext> orderedVotes = getMixnetInitialCiphertextsAlgorithm.order(votes);

		final List<String> verificationCardIds = List.copyOf(orderedVotes.keySet());
		assertEquals("11111111111111111111111111111111", verificationCardIds.get(0));
		assertEquals("CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC", verificationCardIds.get(1));
		assertEquals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", verificationCardIds.get(2));
		assertEquals("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", verificationCardIds.get(3));
	}

	private EncryptedVerifiableVote genEncryptedVerifiableVote(final ElGamalGenerator elGamalGenerator, final ContextIds contextIds) {
		final ElGamalMultiRecipientCiphertext encryptedVote = elGamalGenerator.genRandomCiphertext(numberOfWriteInsPlusOne);
		final GqGroup encryptionGroup = encryptedVote.getGroup();
		final ZqGroup zqGroup = ZqGroup.sameOrderAs(encryptionGroup);
		final BigInteger exponentValue = RandomFactory.createRandom().genRandomInteger(encryptionGroup.getQ());
		final ZqElement exponent = ZqElement.create(exponentValue, zqGroup);
		final ElGamalMultiRecipientCiphertext exponentiatedEncryptedVote = encryptedVote.getCiphertextExponentiation(exponent);
		final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(zqGroup);
		final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final PlaintextEqualityProof plaintextEqualityProof = new PlaintextEqualityProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(2));
		final ElGamalMultiRecipientCiphertext encryptedPartialChoieReturnCodes = elGamalGenerator.genRandomCiphertext(1);
		return new EncryptedVerifiableVote(contextIds, encryptedVote, encryptedPartialChoieReturnCodes, exponentiatedEncryptedVote,
				exponentiationProof, plaintextEqualityProof);
	}
}
