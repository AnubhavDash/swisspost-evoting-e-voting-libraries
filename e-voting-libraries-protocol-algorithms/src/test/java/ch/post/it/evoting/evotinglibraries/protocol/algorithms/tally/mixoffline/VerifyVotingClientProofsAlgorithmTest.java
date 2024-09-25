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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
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
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetHashContextAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;

/**
 * Tests of VerifyVotingClientProofsAlgorithm.
 */
class VerifyVotingClientProofsAlgorithmTest {

	private static final SecureRandom SRAND = new SecureRandom();
	private static final int PSI_SUP = MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
	private static final int PSI = SRAND.nextInt(2, PSI_SUP + 1);
	private static final int DELTA = 1;
	private static final int DELTA_MAX = 2;
	private static final int N_C = 2;
	private final Random random = RandomFactory.createRandom();
	private final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
	private final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
	private final ZqGroupGenerator zqGroupGenerator = new ZqGroupGenerator(ZqGroup.sameOrderAs(gqGroup));
	private final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);
	private final ZeroKnowledgeProof mockZeroKnowledgeProof = mock(ZeroKnowledgeProof.class);
	private VerifyVotingClientProofsContext verifyVotingClientProofsContext;
	private VerifyVotingClientProofsInput verifyVotingClientProofsInput;
	private VerifyVotingClientProofsAlgorithm verifyVotingClientProofsAlgorithm;

	@BeforeEach
	void setup() {
		final PrimesMappingTable primesMappingTable = primesMappingTableGenerator.generate(PSI, DELTA);

		final ContextIds contextIds1 = new ContextIds(
				random.genRandomString(ID_LENGTH, base16Alphabet),
				random.genRandomString(ID_LENGTH, base16Alphabet),
				random.genRandomString(ID_LENGTH, base16Alphabet)
		);
		final ContextIds contextIds2 = new ContextIds(
				contextIds1.electionEventId(),
				random.genRandomString(ID_LENGTH, base16Alphabet),
				random.genRandomString(ID_LENGTH, base16Alphabet)
		);
		final ElGamalMultiRecipientPublicKey electionPublicKey = new ElGamalMultiRecipientPublicKey(
				gqGroupGenerator.genRandomGqElementVector(DELTA_MAX));
		final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey = new ElGamalMultiRecipientPublicKey(
				gqGroupGenerator.genRandomGqElementVector(PSI_SUP));
		verifyVotingClientProofsContext = new VerifyVotingClientProofsContext.Builder()
				.setEncryptionGroup(gqGroup)
				.setElectionEventId(contextIds1.electionEventId())
				.setVerificationCardSetId(contextIds1.verificationCardSetId())
				.setPrimesMappingTable(primesMappingTable)
				.setNumberOfEligibleVoters(2)
				.setElectionPublicKey(electionPublicKey)
				.setChoiceReturnCodesEncryptionPublicKey(choiceReturnCodesEncryptionPublicKey)
				.build();
		final ExponentiationProof exponentiationProof = new ExponentiationProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementMember());
		final PlaintextEqualityProof plaintextEqualityProof = new PlaintextEqualityProof(zqGroupGenerator.genRandomZqElementMember(),
				zqGroupGenerator.genRandomZqElementVector(2));

		final ImmutableList<EncryptedVerifiableVote> encryptedVerifiableVotes = ImmutableList.of(
				new EncryptedVerifiableVote(contextIds1, elGamalGenerator.genRandomCiphertext(DELTA), elGamalGenerator.genRandomCiphertext(1),
						elGamalGenerator.genRandomCiphertext(PSI), exponentiationProof, plaintextEqualityProof),
				new EncryptedVerifiableVote(contextIds2, elGamalGenerator.genRandomCiphertext(DELTA), elGamalGenerator.genRandomCiphertext(1),
						elGamalGenerator.genRandomCiphertext(PSI), exponentiationProof, plaintextEqualityProof));
		final Map<String, ElGamalMultiRecipientPublicKey> verificationCardPublicKeys = new HashMap<>();
		verificationCardPublicKeys.put(contextIds1.verificationCardId(),
				new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(N_C)));
		verificationCardPublicKeys.put(contextIds2.verificationCardId(),
				new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(N_C)));

		verifyVotingClientProofsInput = new VerifyVotingClientProofsInput(encryptedVerifiableVotes, verificationCardPublicKeys);

		final PrimesMappingTableAlgorithms primesMappingTableAlgorithms = new PrimesMappingTableAlgorithms();
		verifyVotingClientProofsAlgorithm = new VerifyVotingClientProofsAlgorithm(mockZeroKnowledgeProof, new GetHashContextAlgorithm(
				BaseEncodingFactory.createBase64(), HashFactory.createHash(), primesMappingTableAlgorithms), primesMappingTableAlgorithms);
	}

	@Test
	void nullArguments() {
		final VerifyVotingClientProofsContext context = null;
		final VerifyVotingClientProofsInput input = null;

		assertThrows(NullPointerException.class, () -> verifyVotingClientProofsAlgorithm.verifyVotingClientProofs(context, input));
	}

	@Test
	void successfulProofsReturnsTrue() {
		when(mockZeroKnowledgeProof.verifyExponentiation(any(), any(), any(), any())).thenReturn(true);
		when(mockZeroKnowledgeProof.verifyPlaintextEquality(any(), any(), any(), any(), any(), any())).thenReturn(true);
		assertTrue(verifyVotingClientProofsAlgorithm.verifyVotingClientProofs(verifyVotingClientProofsContext, verifyVotingClientProofsInput));
	}

	@Test
	void oneWrongProofReturnsFalse() {
		when(mockZeroKnowledgeProof.verifyExponentiation(any(), any(), any(), any())).thenReturn(false);
		when(mockZeroKnowledgeProof.verifyPlaintextEquality(any(), any(), any(), any(), any(), any())).thenReturn(true);
		assertFalse(verifyVotingClientProofsAlgorithm.verifyVotingClientProofs(verifyVotingClientProofsContext, verifyVotingClientProofsInput));

		when(mockZeroKnowledgeProof.verifyExponentiation(any(), any(), any(), any())).thenReturn(true);
		when(mockZeroKnowledgeProof.verifyPlaintextEquality(any(), any(), any(), any(), any(), any())).thenReturn(false);
		assertFalse(verifyVotingClientProofsAlgorithm.verifyVotingClientProofs(verifyVotingClientProofsContext, verifyVotingClientProofsInput));
	}

	@Test
	void wrongProofsReturnsFalse() {
		when(mockZeroKnowledgeProof.verifyExponentiation(any(), any(), any(), any())).thenReturn(false);
		when(mockZeroKnowledgeProof.verifyPlaintextEquality(any(), any(), any(), any(), any(), any())).thenReturn(false);
		assertFalse(verifyVotingClientProofsAlgorithm.verifyVotingClientProofs(verifyVotingClientProofsContext, verifyVotingClientProofsInput));
	}
}
