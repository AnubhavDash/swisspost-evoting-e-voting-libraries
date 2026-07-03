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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static java.util.function.Predicate.not;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.AuxiliaryInformation;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.mixnet.Mixnet;
import ch.post.it.evoting.cryptoprimitives.mixnet.ShuffleArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.utils.VerificationResult;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * Implements the VerifyMixDecOffline algorithm.
 */
public class VerifyMixDecOfflineAlgorithm {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyMixDecOfflineAlgorithm.class);

	private final ElGamal elGamal;
	private final Mixnet mixnet;
	private final ZeroKnowledgeProof zeroKnowledgeProof;

	public VerifyMixDecOfflineAlgorithm(final ElGamal elGamal, final Mixnet mixnet, final ZeroKnowledgeProof zeroKnowledgeProof) {
		this.elGamal = elGamal;
		this.mixnet = mixnet;
		this.zeroKnowledgeProof = zeroKnowledgeProof;
	}

	/**
	 * Verifies the shuffle and decryption proofs of the online control components.
	 *
	 * @param context the context of the verification. Must be non-null.
	 * @param input   the input to be verified. Must be non-null.
	 * @return {@code true} if the input proofs verify, {@code false} otherwise.
	 * @throws NullPointerException     if {@code context} or {@code input} is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>The {@code context} and the {@code input} have different groups.</li>
	 *                                      <li>The number preceding shuffled votes is not exactly {@link ControlComponentNode#numberOfIds()}.</li>
	 *                                      <li>The number preceding shuffle proofs is not exactly {@link ControlComponentNode#numberOfIds()}.</li>
	 *                                      <li>The number preceding verifiable decrypted votes is not exactly {@link ControlComponentNode#numberOfIds()}.</li>
	 *                                      <li>The initial ciphertexts' element size does not match the number of allowed write-ins + 1.</li>
	 *                                      <li>There are less than two votes.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyMixDecOffline(final VerifyMixDecOfflineContext context, final VerifyMixDecInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Cross-group check.
		checkArgument(context.encryptionGroup().equals(input.initialCiphertexts().getGroup()),
				"The context and input must have the same encryption group.");

		// Context.
		final String ee = context.electionEventId();
		final String bb = context.ballotBoxId();
		final int delta = context.numberOfWriteInsPlusOne();
		final ElGamalMultiRecipientPublicKey EL_pk = context.electionPublicKey();
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> EL_pk_vector = context.ccmElectionPublicKeys();
		final ElGamalMultiRecipientPublicKey EB_pk = context.electoralBoardPublicKey();

		// Input.
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_init_1 = input.initialCiphertexts();
		final GroupVector<GroupVector<ElGamalMultiRecipientCiphertext, GqGroup>, GqGroup> c_mix = input.precedingVerifiableShuffledVotes().stream()
				.map(VerifiableShuffle::shuffledCiphertexts)
				.collect(GroupVector.toGroupVector());
		final GroupVector<ShuffleArgument, GqGroup> pi_mix = input.precedingVerifiableShuffledVotes().stream()
				.map(VerifiableShuffle::shuffleArgument)
				.collect(GroupVector.toGroupVector());
		final ImmutableList<VerifiableDecryptions> c_dec_pi_dec = input.precedingVerifiableDecryptedVotes();

		// Size checks.
		checkArgument(c_mix.size() == ControlComponentNode.numberOfIds(),
				"There must be exactly the expected number of preceding shuffled votes. [expected: %s, actual: %s]",
				ControlComponentNode.numberOfIds(),
				c_mix.size());
		checkArgument(pi_mix.size() == ControlComponentNode.numberOfIds(),
				"There must be exactly the expected number of preceding shuffle proofs. [expected: %s, actual: %s]",
				ControlComponentNode.numberOfIds(),
				pi_mix.size());
		checkArgument(c_dec_pi_dec.size() == ControlComponentNode.numberOfIds(),
				"There must be exactly the expected number of preceding verifiable decrypted votes. [expected: %s, actual: %s]",
				ControlComponentNode.numberOfIds(), c_dec_pi_dec.size());

		// Cross-check.
		checkArgument(c_init_1.getElementSize() == delta, "The votes must have exactly the number of allowed write-ins + 1 elements.");

		// Require.
		final int N_c_hat = c_init_1.size();
		checkArgument(N_c_hat >= 2, "There must be at least two mixed votes. [N_c_hat: %s]", N_c_hat);

		// Operation.
		final VerificationResult shuffleVerif_1 = mixnet.verifyShuffle(c_init_1, c_mix.get(0), pi_mix.get(0), EL_pk);
		final AuxiliaryInformation i_aux_1 = AuxiliaryInformation.of(ee, bb, "MixDecOnline", integerToString(1));
		final VerificationResult decryptVerif_1 = zeroKnowledgeProof.verifyDecryptions(c_mix.get(0), EL_pk_vector.get(0), c_dec_pi_dec.get(0),
				i_aux_1);

		// The specification uses 1 indexing, but we are bound to 0 indexing
		record Verifs(VerificationResult shuffleVerif, VerificationResult decryptVerif) {
		}
		final ImmutableList<Verifs> verifs = IntStream.rangeClosed(1, 3).parallel().mapToObj(j -> {
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> publicKeysToCombine = Streams.concat(
					IntStream.range(j, 4).mapToObj(EL_pk_vector::get), Stream.of(EB_pk)).collect(GroupVector.toGroupVector());
			final ElGamalMultiRecipientPublicKey EL_pk_bar = elGamal.combinePublicKeys(publicKeysToCombine);

			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_dec_j_minus_1 = c_dec_pi_dec.get(j - 1).getCiphertexts();
			final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> c_mix_j = c_mix.get(j);
			final ShuffleArgument pi_mix_j = pi_mix.get(j);
			final VerificationResult shuffleVerif_j = mixnet.verifyShuffle(c_dec_j_minus_1, c_mix_j, pi_mix_j, EL_pk_bar);

			final AuxiliaryInformation i_aux_j = AuxiliaryInformation.of(ee, bb, "MixDecOnline", integerToString(j + 1)); // 0-indexing

			final ElGamalMultiRecipientPublicKey EL_pk_j = EL_pk_vector.get(j);
			final VerifiableDecryptions c_dec_j_pi_dec_j = c_dec_pi_dec.get(j);
			final VerificationResult decryptVerif_j = zeroKnowledgeProof.verifyDecryptions(c_mix_j, EL_pk_j, c_dec_j_pi_dec_j, i_aux_j);

			return new Verifs(shuffleVerif_j, decryptVerif_j);
		}).collect(toImmutableList());

		final ImmutableList<VerificationResult> shuffleVerifs = Stream.concat(
						Stream.of(shuffleVerif_1),
						verifs.stream().map(Verifs::shuffleVerif))
				.collect(toImmutableList());

		final ImmutableList<VerificationResult> decryptVerifs = Stream.concat(
						Stream.of(decryptVerif_1),
						verifs.stream().map(Verifs::decryptVerif))
				.collect(toImmutableList());

		if (decryptVerifs.stream().allMatch(VerificationResult::isVerified) && shuffleVerifs.stream().allMatch(VerificationResult::isVerified)) {
			return true;
		} else {
			decryptVerifs.stream()
					.filter(not(VerificationResult::isVerified))
					.forEach(verificationResult -> LOGGER.error(verificationResult.getErrorMessages().get(0)));
			return false;
		}
	}
}
