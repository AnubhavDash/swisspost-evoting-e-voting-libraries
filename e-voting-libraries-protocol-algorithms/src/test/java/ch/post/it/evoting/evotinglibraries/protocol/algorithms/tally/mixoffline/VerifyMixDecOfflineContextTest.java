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

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.ControlComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.election.SetupComponentPublicKeys;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Constructing a VerifyMixDecOfflineContext object with")
class VerifyMixDecOfflineContextTest extends TestGroupSetup {

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final Random RANDOM_SERVICE = RandomFactory.createRandom();
	private final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private final VerifyMixDecHelper verifyMixDecOnlineHelper = new VerifyMixDecHelper(gqGroup);

	private String electionEventId;
	private String ballotBoxId;
	private int numberOfAllowedWriteInsPlusOne;
	private ElGamalMultiRecipientPublicKey electionPublicKey;

	private GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> ccmElectionPublicKeys;
	private ElGamalMultiRecipientPublicKey electoralBoardPublicKey;

	@BeforeEach
	void setup() {
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();

		electionEventId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);
		ballotBoxId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);
		numberOfAllowedWriteInsPlusOne = RANDOM.nextInt(5) + 1;

		final SetupComponentPublicKeys setupComponentPublicKeys = verifyMixDecOnlineHelper.createSetupComponentPublicKeys(
				numberOfAllowedWriteInsPlusOne);
		electionPublicKey = setupComponentPublicKeys.electionPublicKey();
		ccmElectionPublicKeys = setupComponentPublicKeys.combinedControlComponentPublicKeys().stream()
				.map(ControlComponentPublicKeys::ccmjElectionPublicKey)
				.collect(GroupVector.toGroupVector());
		electoralBoardPublicKey = setupComponentPublicKeys.electoralBoardPublicKey();
	}

	@Test
	@DisplayName("null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> new VerifyMixDecOfflineContext(null, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, electionPublicKey,
								ccmElectionPublicKeys, electoralBoardPublicKey)),
				() -> assertThrows(NullPointerException.class,
						() -> new VerifyMixDecOfflineContext(gqGroup, null, ballotBoxId, numberOfAllowedWriteInsPlusOne, electionPublicKey,
								ccmElectionPublicKeys, electoralBoardPublicKey)),
				() -> assertThrows(NullPointerException.class,
						() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, null, numberOfAllowedWriteInsPlusOne, electionPublicKey,
								ccmElectionPublicKeys, electoralBoardPublicKey)),
				() -> assertThrows(NullPointerException.class,
						() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, null,
								ccmElectionPublicKeys, electoralBoardPublicKey)),
				() -> assertThrows(NullPointerException.class,
						() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne,
								electionPublicKey,
								null, electoralBoardPublicKey)),
				() -> assertThrows(NullPointerException.class,
						() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne,
								electionPublicKey,
								ccmElectionPublicKeys, null))
		);
	}

	@Test
	@DisplayName("too small number of allowed write-ins + 1 throws an IllegalArgumentException")
	void constructWithTooSmallNumberOfWriteInsPlusOneThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, 0, electionPublicKey,
						ccmElectionPublicKeys, electoralBoardPublicKey));
		assertEquals("The number of allowed write-ins + 1 must be strictly positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid UUIDs throws a FailedValidationExeption")
	void constructWithInvalidUUIDThrows() {
		final String badId = "bad ID";
		assertThrows(FailedValidationException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, badId, ballotBoxId, numberOfAllowedWriteInsPlusOne, electionPublicKey,
						ccmElectionPublicKeys, electoralBoardPublicKey));
		assertThrows(FailedValidationException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, badId, numberOfAllowedWriteInsPlusOne, electionPublicKey,
						ccmElectionPublicKeys, electoralBoardPublicKey));
	}

	@Test
	@DisplayName("election public key and electoral board public key not having the same size throws IllegalArgumentException")
	void electionElectoralBoardPublicKeyDifferentSizeThrows() {
		final ElGamalMultiRecipientPublicKey tooLongElectoralBoardPublicKey = elGamalGenerator.genRandomPublicKey(numberOfAllowedWriteInsPlusOne + 2);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, electionPublicKey,
						ccmElectionPublicKeys, tooLongElectoralBoardPublicKey));
		assertEquals("The election public key and the electoral board public key must have the same size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("election public key having more elements than the CCM election public keys throws IllegalArgumentException")
	void electionPublicKeyMoreElementsThanCCMElectionPublicKeysThrows() {
		final ElGamalMultiRecipientPublicKey tooLongElectionPublicKey = elGamalGenerator.genRandomPublicKey(numberOfAllowedWriteInsPlusOne + 2);
		final ElGamalMultiRecipientPublicKey tooLongElectoralBoardPublicKey = elGamalGenerator.genRandomPublicKey(numberOfAllowedWriteInsPlusOne + 2);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, tooLongElectionPublicKey,
						ccmElectionPublicKeys, tooLongElectoralBoardPublicKey));
		assertEquals("The election public key and the CCM election public keys must have the same size.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("number of CCM election public keys different 4 throws IllegalArgumentException")
	void ccmElectionPublicKeysBadVectorSizeThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> tooFewCcmElectionPublicKeys = Stream.generate(
						() -> elGamalGenerator.genRandomPublicKey(numberOfAllowedWriteInsPlusOne))
				.limit(3)
				.collect(GroupVector.toGroupVector());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, electionPublicKey,
						tooFewCcmElectionPublicKeys, electoralBoardPublicKey));
		assertEquals("There must be exactly 4 CCM election public keys.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("election public key not having the same group throws IllegalArgumentException")
	void electionPublicKeyDifferentGroupThrows() {
		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final ElGamalMultiRecipientPublicKey otherElectionPublicKey = otherElGamalGenerator.genRandomPublicKey(numberOfAllowedWriteInsPlusOne);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, otherElectionPublicKey,
						ccmElectionPublicKeys, electoralBoardPublicKey));
		assertEquals("The election public key's group must be equal to the encryption group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("CCM election public keys not having the same group throws IllegalArgumentException")
	void ccmElectionPublicKeysDifferentGroupThrows() {
		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherCcmElectionPublicKey = Stream.generate(
				() -> otherElGamalGenerator.genRandomPublicKey(numberOfAllowedWriteInsPlusOne)).limit(4).collect(GroupVector.toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, electionPublicKey,
						otherCcmElectionPublicKey, electoralBoardPublicKey));
		assertEquals("The CCM election public keys' group must be equal to the encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("electoral board public key not having the same group throws IllegalArgumentException")
	void electoralBoardPublicKeyDifferentGroupThrows() {
		final ElGamalGenerator otherElGamalGenerator = new ElGamalGenerator(otherGqGroup);
		final ElGamalMultiRecipientPublicKey otherElectoralBoardPublicKey = otherElGamalGenerator.genRandomPublicKey(numberOfAllowedWriteInsPlusOne);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, electionPublicKey,
						ccmElectionPublicKeys, otherElectoralBoardPublicKey));
		assertEquals("The electoral board public key's group must be equal to the encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("election public key not correctly constituted throws IllegalArgumentException")
	void electionPublicKeyIncorrectlyConstitutedThrows() {
		ElGamalMultiRecipientPublicKey differentElectionPublicKey;
		do {
			differentElectionPublicKey = elGamalGenerator.genRandomPublicKey(numberOfAllowedWriteInsPlusOne);
		} while (differentElectionPublicKey.equals(electionPublicKey));
		final ElGamalMultiRecipientPublicKey badElectionPublicKey = differentElectionPublicKey;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, badElectionPublicKey,
						ccmElectionPublicKeys, electoralBoardPublicKey));
		assertEquals("Multiplication of the ccmElectionPublicKeys times the electoralBoardPublicKey must equal the electionPublicKey.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid arguments does not throw")
	void constructWithValidArgumentsDoesNotThrow() {
		assertDoesNotThrow(
				() -> new VerifyMixDecOfflineContext(gqGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne, electionPublicKey,
						ccmElectionPublicKeys, electoralBoardPublicKey));
	}

}
