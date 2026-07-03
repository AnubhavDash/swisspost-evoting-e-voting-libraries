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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.Mixnet;
import ch.post.it.evoting.cryptoprimitives.mixnet.MixnetFactory;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProofFactory;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;

/**
 * Tests of VerifyMixDecOfflineAlgorithm.
 */
@DisplayName("VerifyMixDecOnline with")
class VerifyMixDecOfflineAlgorithmTest extends TestGroupSetup {

	private static final int N = 2;

	private final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private final VerifyMixDecHelper verifyMixDecOnlineHelper = new VerifyMixDecHelper(gqGroup);
	private VerifyMixDecOfflineAlgorithm verifyMixDecOfflineAlgorithm;
	private VerifyMixDecOfflineContext context;
	private VerifyMixDecInput input;
	private int l;

	@BeforeEach
	void setup() {
		final ElGamal elGamal = ElGamalFactory.createElGamal();
		final Mixnet mixnet = MixnetFactory.createMixnet();
		final ZeroKnowledgeProof zeroKnowledgeProof = ZeroKnowledgeProofFactory.createZeroKnowledgeProof();
		verifyMixDecOfflineAlgorithm = new VerifyMixDecOfflineAlgorithm(elGamal, mixnet, zeroKnowledgeProof);

		final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();
		final String electionEventId = uuidGenerator.generate();
		final String ballotBoxId = uuidGenerator.generate();

		final SecureRandom secureRandom = new SecureRandom();
		l = secureRandom.nextInt(5) + 1;

		final SetupComponentPublicKeys setupComponentPublicKeys = verifyMixDecOnlineHelper.createSetupComponentPublicKeys(l);
		final ElGamalMultiRecipientPublicKey electionPublicKey = setupComponentPublicKeys.electionPublicKey();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = setupComponentPublicKeys.combinedControlComponentPublicKeys()
				.stream()
				.map(ControlComponentPublicKeys::ccmjElectionPublicKey)
				.collect(GroupVector.toGroupVector());
		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = setupComponentPublicKeys.electoralBoardPublicKey();
		context = new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, l, electionPublicKey, ccmElectionPublicKeys,
				electoralBoardPublicKey);

		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l);
		final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts, verifyMixDecOnlineHelper.createShuffleArgument(N, l));
		final DecryptionProof decryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l));
		final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
		input = new VerifyMixDecInput(initialCiphertexts,
				ImmutableList.of(verifiableShuffle, verifiableShuffle, verifiableShuffle, verifiableShuffle),
				ImmutableList.of(verifiableDecryptions, verifiableDecryptions, verifiableDecryptions, verifiableDecryptions)
		);
	}

	@Test
	@DisplayName("null parameters throws a NullPointerException")
	void verifyMixDecOnlineWithNullParametersThrows() {
		assertThrows(NullPointerException.class, () -> verifyMixDecOfflineAlgorithm.verifyMixDecOffline(null, input));
		assertThrows(NullPointerException.class, () -> verifyMixDecOfflineAlgorithm.verifyMixDecOffline(context, null));
	}

	@Test
	@DisplayName("initial ciphertexts not having same number of allowed write-ins + 1 elements throws an IllegalArgumentException")
	void verifyMixDecOfflineWithBadNumberOfInitialCiphertextsThrows() {
		final VerifyMixDecInput tooLongInitialCiphertextsInput = spy(input);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> tooLongInitialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N,
				context.numberOfWriteInsPlusOne() + 1);
		doReturn(tooLongInitialCiphertexts).when(tooLongInitialCiphertextsInput).initialCiphertexts();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyMixDecOfflineAlgorithm.verifyMixDecOffline(context, tooLongInitialCiphertextsInput));
		assertEquals("The votes must have exactly the number of allowed write-ins + 1 elements.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different group in context and input throws an IllegalArgumentException")
	void verifyMixDecOfflineWithDifferentGroupThrows() {
		final VerifyMixDecOfflineContext otherGroupContext = spy(context);
		final GqGroup otherGroup = GroupTestData.getDifferentGqGroup(gqGroup);
		doReturn(otherGroup).when(otherGroupContext).encryptionGroup();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyMixDecOfflineAlgorithm.verifyMixDecOffline(otherGroupContext, input));
		assertEquals("The context and input must have the same encryption group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("initial ciphertexts greater than election public key throws IllegalArgumentException")
	void intialCiphertextGreaterElectionPublicKeyThrows() {
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> tooLongInitialCiphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = elGamalGenerator.genRandomCiphertextVector(N, l + 1);
		final VerifiableShuffle tooLongVerifiableShuffle = new VerifiableShuffle(ciphertexts,
				verifyMixDecOnlineHelper.createShuffleArgument(N, l + 1));
		final DecryptionProof tooLongDecryptionProof = new DecryptionProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(l + 1));
		final VerifiableDecryptions tooLongVerifiableDecryptions = new VerifiableDecryptions(ciphertexts,
				GroupVector.of(tooLongDecryptionProof, tooLongDecryptionProof));
		final ImmutableList<VerifiableShuffle> tooLongPrecedingVerifiableVotes = ImmutableList.of(tooLongVerifiableShuffle,
				tooLongVerifiableShuffle, tooLongVerifiableShuffle, tooLongVerifiableShuffle);
		final ImmutableList<VerifiableDecryptions> tooLongDecryptedVotes = ImmutableList.of(tooLongVerifiableDecryptions,
				tooLongVerifiableDecryptions, tooLongVerifiableDecryptions, tooLongVerifiableDecryptions);
		final VerifyMixDecInput inputTooLongCiphertext = new VerifyMixDecInput(tooLongInitialCiphertexts, tooLongPrecedingVerifiableVotes,
				tooLongDecryptedVotes);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyMixDecOfflineAlgorithm.verifyMixDecOffline(context, inputTooLongCiphertext));
		assertEquals("The votes must have exactly the number of allowed write-ins + 1 elements.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("wrong number of shuffles throws IllegalArgumentException")
	void verifyMixDecOfflineWithWrongNumberOfShufflesThrows() {
		final VerifyMixDecInput wrongRoundInput = spy(input);
		doReturn(ImmutableList.of(input.precedingVerifiableShuffledVotes().get(0)))
				.when(wrongRoundInput).precedingVerifiableShuffledVotes();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyMixDecOfflineAlgorithm.verifyMixDecOffline(context, wrongRoundInput));
		assertEquals(
				String.format("There must be exactly the expected number of preceding shuffled votes. [expected: %s, actual: %s]",
						ControlComponentNode.numberOfIds(), 1),
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("wrong number of decryptions throws IllegalArgumentException")
	void verifyMixDecOfflineWithWrongNumberOfDecryptionsThrows() {
		final VerifyMixDecInput wrongRoundInput = spy(input);
		doReturn(ImmutableList.of(input.precedingVerifiableDecryptedVotes().get(0)))
				.when(wrongRoundInput).precedingVerifiableDecryptedVotes();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> verifyMixDecOfflineAlgorithm.verifyMixDecOffline(context, wrongRoundInput));
		assertEquals(
				String.format("There must be exactly the expected number of preceding verifiable decrypted votes. [expected: %s, actual: %s]",
						ControlComponentNode.numberOfIds(), 1),
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("with valid parameters does not throw")
	void verifyMixDecOfflineValidParametersDoesNotThrow() {
		final GqGroup largeGqGroup = GroupTestData.getLargeGqGroup();
		final ElGamalGenerator largeElGamalGenerator = new ElGamalGenerator(largeGqGroup);
		final ZqGroupGenerator largeZqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(largeGqGroup));
		final VerifyMixDecHelper largeVerifyMixDecHelper = new VerifyMixDecHelper(largeGqGroup);
		final int numberOfWriteInsPlusOne = context.numberOfWriteInsPlusOne();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> initialCiphertexts = largeElGamalGenerator.genRandomCiphertextVector(N,
				numberOfWriteInsPlusOne);
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> ciphertexts = largeElGamalGenerator.genRandomCiphertextVector(N,
				numberOfWriteInsPlusOne);
		final VerifiableShuffle verifiableShuffle = new VerifiableShuffle(ciphertexts,
				largeVerifyMixDecHelper.createShuffleArgument(N, numberOfWriteInsPlusOne));
		final DecryptionProof decryptionProof = new DecryptionProof(largeZqGroupGenerator.genRandomZqElementMember(),
				largeZqGroupGenerator.genRandomZqElementVector(numberOfWriteInsPlusOne));
		final VerifiableDecryptions verifiableDecryptions = new VerifiableDecryptions(ciphertexts, GroupVector.of(decryptionProof, decryptionProof));
		final SetupComponentPublicKeys setupComponentPublicKeys = largeVerifyMixDecHelper.createSetupComponentPublicKeys(numberOfWriteInsPlusOne);
		final ElGamalMultiRecipientPublicKey electionPublicKey = setupComponentPublicKeys.electionPublicKey();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys = setupComponentPublicKeys.combinedControlComponentPublicKeys()
				.stream()
				.map(ControlComponentPublicKeys::ccmjElectionPublicKey)
				.collect(GroupVector.toGroupVector());
		final ElGamalMultiRecipientPublicKey electoralBoardPublicKey = setupComponentPublicKeys.electoralBoardPublicKey();
		context = new VerifyMixDecOfflineContext(largeGqGroup, context.electionEventId(), context.ballotBoxId(),
				context.numberOfWriteInsPlusOne(), electionPublicKey, ccmElectionPublicKeys, electoralBoardPublicKey);
		input = new VerifyMixDecInput(initialCiphertexts,
				ImmutableList.of(verifiableShuffle, verifiableShuffle, verifiableShuffle, verifiableShuffle),
				ImmutableList.of(verifiableDecryptions, verifiableDecryptions, verifiableDecryptions, verifiableDecryptions)
		);

		assertDoesNotThrow(() -> verifyMixDecOfflineAlgorithm.verifyMixDecOffline(context, input));
	}
}
