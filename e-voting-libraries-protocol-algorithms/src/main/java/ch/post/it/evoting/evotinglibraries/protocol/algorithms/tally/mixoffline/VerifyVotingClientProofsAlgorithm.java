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

import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.AuxiliaryInformation;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.agreementalgorithms.GetHashContextAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;

/**
 * Implements the VerifyVotingClientProofs algorithm.
 */
public class VerifyVotingClientProofsAlgorithm {

	private final ZeroKnowledgeProof zeroKnowledgeProof;
	private final GetHashContextAlgorithm getHashContextAlgorithm;
	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;

	public VerifyVotingClientProofsAlgorithm(final ZeroKnowledgeProof zeroKnowledgeProof, final GetHashContextAlgorithm getHashContextAlgorithm,
			final PrimesMappingTableAlgorithms primesMappingTableAlgorithms) {
		this.zeroKnowledgeProof = zeroKnowledgeProof;
		this.getHashContextAlgorithm = getHashContextAlgorithm;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
	}

	/**
	 * Verifies the voting client proofs.
	 *
	 * @param context the {@link VerifyVotingClientProofsContext}. Must be non-null.
	 * @param input   the {@link VerifyVotingClientProofsInput}. Must be non-null.
	 * @return true if the proofs are valid, false otherwise.
	 * @throws NullPointerException     if the context or input are null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the {@code context} and the {@code input} have different groups.</li>
	 *                                      <li>one of the encrypted partial Choice Return Codes' size is not equal to &psi;.</li>
	 *                                      <li>one of the encrypted confirmed vote's size is not equal to &delta;.</li>
	 *                                      <li>the size of the KMap differs from the number of eligible voters.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyVotingClientProofs(final VerifyVotingClientProofsContext context, final VerifyVotingClientProofsInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Cross-group check.
		checkArgument(context.getEncryptionGroup().equals(input.getEncryptedConfirmedVotes().getGroup()),
				"The context and the input must have the same group.");

		// Context.
		final GqGroup p_q_g = context.getEncryptionGroup();
		final GqElement g = p_q_g.getGenerator();
		final String ee = context.getElectionEventId();
		final String vcs = context.getVerificationCardSetId();
		final PrimesMappingTable pTable = context.getPrimesMappingTable();
		final int psi = primesMappingTableAlgorithms.getPsi(pTable);
		final int delta = primesMappingTableAlgorithms.getDelta(pTable);
		final int N_E = context.getNumberOfEligibleVoters();
		final ElectoralModelContext Lambda = context.getElectoralModelContext();
		final ElGamalMultiRecipientPublicKey EL_pk = context.getElectionPublicKey();
		final ElGamalMultiRecipientPublicKey pk_CCR = context.getChoiceReturnCodesEncryptionPublicKey();

		// Input.
		final ImmutableList<String> vc_1 = input.getConfirmedVerificationCardIds();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> E1_1 = input.getEncryptedConfirmedVotes();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> E1_1_tilde = input.getExponentiatedEncryptedVotes();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> E2_1 = input.getEncryptedPartialChoiceReturnCodes();
		final ImmutableList<ExponentiationProof> pi_Exp_1 = input.getExponentiationProofs();
		final ImmutableList<PlaintextEqualityProof> pi_EqEnc_1 = input.getPlaintextEqualityProofs();
		final ImmutableMap<String, ElGamalMultiRecipientPublicKey> KMap = input.getVerificationCardPublicKeys();

		// Cross-checks.
		checkArgument(E2_1.getFirst().size() == psi, "The size of each encrypted, partial Choice Return Code should be equal to psi. [psi: %s]", psi);
		checkArgument(E1_1.getFirst().size() == delta, "The size of each encrypted, confirmed vote should be equal to delta. [delta: %s]",
				delta);
		checkArgument(KMap.size() == N_E, "The size of the KMap should be equal to the number of eligible voters. [KMap_size: %s, N_E: %s]",
				KMap.size(), N_E);

		// Require.
		// N_E >= N_C >= 1 is ensured by the input builder.
		// Distinctness of all verification card IDs is ensured by the input builder.

		// Operation.
		final GqElement identity = p_q_g.getIdentity();
		final GqElement pk_CCR_tilde = pk_CCR.stream().sequential().limit(psi).reduce(identity, GqElement::multiply);

		record ClientVerifs(boolean verifyExp, boolean verifyEqEnc) {
		}

		final int N_C = vc_1.size();
		final ImmutableList<ClientVerifs> clientVerifs = IntStream.range(0, N_C).parallel()
				.mapToObj(i -> {
					final String vc_1_i = vc_1.get(i);
					final GqElement K_id = KMap.get(vc_1_i).getKeyElements().get(0);

					final ElGamalMultiRecipientCiphertext E1_1_i = E1_1.get(i);

					final ElGamalMultiRecipientCiphertext E1_1_i_tilde = E1_1_tilde.get(i);

					final ElGamalMultiRecipientCiphertext E2_1_i = E2_1.get(i);
					final GqElement gamma_2 = E2_1_i.getGamma();
					final ElGamalMultiRecipientCiphertext E2_i_tilde = ElGamalMultiRecipientCiphertext.create(gamma_2,
							GroupVector.of(E2_1_i.getPhis().stream().limit(psi).reduce(identity, GqElement::multiply)));

					final AuxiliaryInformation i_aux = AuxiliaryInformation.from(Streams.concat(
							Stream.of("CreateVote", vc_1_i, getHashContextAlgorithm.getHashContext(p_q_g, ee, vcs, pTable, Lambda, EL_pk, pk_CCR)),
							Stream.of(integerToString(E1_1_i.getGamma().getValue())),
							E1_1_i.getPhis().stream().map(Phi_1_i -> integerToString(Phi_1_i.getValue())),
							Stream.of(integerToString(gamma_2.getValue())),
							E2_1_i.getPhis().stream().map(Phi_2_i -> integerToString(Phi_2_i.getValue()))
					).collect(toImmutableList()));

					final GqElement gamma_1 = E1_1_i.getGamma();
					final GqElement Phi_1_0 = E1_1_i.get(0);
					final GroupVector<GqElement, GqGroup> bases = GroupVector.of(g, gamma_1, Phi_1_0);

					final GqElement gamma_1_k_id = E1_1_i_tilde.getGamma();
					final GqElement Phi_1_0_k_id = E1_1_i_tilde.get(0);
					final GroupVector<GqElement, GqGroup> exponentiations = GroupVector.of(K_id, gamma_1_k_id, Phi_1_0_k_id);

					final ExponentiationProof pi_Exp_1_i = pi_Exp_1.get(i);
					final boolean verifyExp = zeroKnowledgeProof.verifyExponentiation(bases, exponentiations, pi_Exp_1_i, i_aux);

					final GqElement EL_pk_0 = EL_pk.get(0);
					final PlaintextEqualityProof pi_EqEnc_1_i = pi_EqEnc_1.get(i);
					final boolean verifyEqEnc = zeroKnowledgeProof.verifyPlaintextEquality(E1_1_i_tilde, E2_i_tilde, EL_pk_0, pk_CCR_tilde,
							pi_EqEnc_1_i, i_aux);

					return new ClientVerifs(verifyExp, verifyEqEnc);
				}).collect(toImmutableList());

		return clientVerifs.stream().parallel().allMatch(verifications -> verifications.verifyExp && verifications.verifyEqEnc);
	}

}
