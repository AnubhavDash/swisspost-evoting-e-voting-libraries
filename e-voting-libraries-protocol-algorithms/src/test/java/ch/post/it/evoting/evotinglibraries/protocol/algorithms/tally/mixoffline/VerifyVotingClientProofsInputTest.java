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

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;

class VerifyVotingClientProofsInputTest {

	private static final SecureRandom SRAND = new SecureRandom();
	private static final int PSI_SUP = MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
	private static final int PSI = SRAND.nextInt(2, PSI_SUP + 1);
	private static final int DELTA = 1;
	private static final int DELTA_MAX = 2;
	private static final int N_C = 2;
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private final Random rand = RandomFactory.createRandom();
	private final GqGroup gqGroup = GroupTestData.getGqGroup();
	private final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
	private final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup));
	private final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
			zqGroupGenerator.genRandomZqElementMember());
	private final PlaintextEqualityProof plaintextEqualityProof = new PlaintextEqualityProof(zqGroupGenerator.genRandomZqElementMember(),
			zqGroupGenerator.genRandomZqElementVector(2));
	private final ContextIds contextIds1 = new ContextIds(
			rand.genRandomString(ID_LENGTH, base16Alphabet),
			rand.genRandomString(ID_LENGTH, base16Alphabet),
			rand.genRandomString(ID_LENGTH, base16Alphabet));
	private final ContextIds contextIds2 = new ContextIds(
			contextIds1.electionEventId(),
			rand.genRandomString(ID_LENGTH, base16Alphabet),
			rand.genRandomString(ID_LENGTH, base16Alphabet));
	private final ImmutableList<EncryptedVerifiableVote> encryptedVerifiableVotes = ImmutableList.of(
			new EncryptedVerifiableVote(contextIds1, elGamalGenerator.genRandomCiphertext(DELTA), elGamalGenerator.genRandomCiphertext(1),
					elGamalGenerator.genRandomCiphertext(PSI), exponentiationProof, plaintextEqualityProof),
			new EncryptedVerifiableVote(contextIds2, elGamalGenerator.genRandomCiphertext(DELTA), elGamalGenerator.genRandomCiphertext(1),
					elGamalGenerator.genRandomCiphertext(PSI), exponentiationProof, plaintextEqualityProof));
	private final Map<String, ElGamalMultiRecipientPublicKey> verificationCardPublicKeys = new HashMap<>();

	@BeforeEach
	void setUp() {
		verificationCardPublicKeys.put(contextIds1.verificationCardId(),
				new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(N_C)));
		verificationCardPublicKeys.put(contextIds2.verificationCardId(),
				new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(N_C)));
	}

	@Test
	@DisplayName("Valid parameters do not throw")
	void validParametersTest() {
		final VerifyVotingClientProofsInput input = assertDoesNotThrow(
				() -> new VerifyVotingClientProofsInput(encryptedVerifiableVotes, verificationCardPublicKeys));

		assertEquals(input.getVerificationCardPublicKeys(), verificationCardPublicKeys);
	}

	@Nested
	@DisplayName("Throws NullPointerException when")
	class NullArgumentTest {

		@Test
		@DisplayName("all arguments are null")
		void constructWithoutArguments() {
			final NullPointerException ex = assertThrows(NullPointerException.class,
					() -> new VerifyVotingClientProofsInput(null, null));

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("encryptedVerifiableVotes is null")
		void constructWithNullEncryptedVerifiableVotes() {
			final NullPointerException ex = assertThrows(NullPointerException.class,
					() -> new VerifyVotingClientProofsInput(null, verificationCardPublicKeys));

			assertNull(ex.getMessage());
		}

		@Test
		@DisplayName("verificationCardPublicKeys is null")
		void constructWithNullVerificationCardPublicKeys() {
			final NullPointerException ex = assertThrows(NullPointerException.class,
					() -> new VerifyVotingClientProofsInput(encryptedVerifiableVotes, null));

			assertNull(ex.getMessage());
		}
	}

	@Nested
	@DisplayName("Throws IllegalArgumentException when")
	class EmptyListsArgumentTest {

		@Test
		@DisplayName("encryptedVerifiableVotes is empty")
		void constructWithEmptyEncryptedVerifiableVotes() {
			final ImmutableList<EncryptedVerifiableVote> emptyEncryptedVerifiableVotes = ImmutableList.emptyList();
			final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
					() -> new VerifyVotingClientProofsInput(emptyEncryptedVerifiableVotes, verificationCardPublicKeys));

			assertEquals("The list of encrypted verifiable votes must not be empty.", ex.getMessage());
		}

		@Test
		@DisplayName("verificationCardPublicKeys is empty")
		void constructWithEmptyVerificationCardPublicKeys() {
			final Map<String, ElGamalMultiRecipientPublicKey> emptyVerificationCardPublicKeys = Map.of();
			final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
					() -> new VerifyVotingClientProofsInput(encryptedVerifiableVotes, emptyVerificationCardPublicKeys));

			assertEquals("The map of verification card public keys must not be empty.", ex.getMessage());
		}

		@Test
		@DisplayName("N_E < N_C")
		void constructWithDifferentSizeVerificationCardPublicKeys() {
			final Map<String, ElGamalMultiRecipientPublicKey> verificationCardPublicKeysM1 = new HashMap<>();
			verificationCardPublicKeysM1.put(contextIds1.verificationCardId(),
					new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(DELTA_MAX)));

			final IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
					() -> new VerifyVotingClientProofsInput(encryptedVerifiableVotes, verificationCardPublicKeysM1));

			assertEquals(String.format("N_E should be greater or equal to N_C. [N_E: %s, N_C: %s]", verificationCardPublicKeysM1.size(), N_C),
					ex.getMessage());
		}
	}
}
