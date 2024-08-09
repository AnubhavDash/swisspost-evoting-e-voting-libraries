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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.FactorizeAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.FactorizeContext;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.DecodeWriteInsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.DecodeWriteInsContext;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.DecodeWriteInsInput;

/**
 * Implements the ProcessPlaintexts algorithm.
 */
public final class ProcessPlaintextsAlgorithm {

	private final ElGamal elGamal;
	private final FactorizeAlgorithm factorizeAlgorithm;
	private final DecodeWriteInsAlgorithm decodeWriteInsAlgorithm;
	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;

	public ProcessPlaintextsAlgorithm(
			final ElGamal elGamal,
			final FactorizeAlgorithm factorizeAlgorithm,
			final DecodeWriteInsAlgorithm decodeWriteInsAlgorithm,
			final PrimesMappingTableAlgorithms primesMappingTableAlgorithms) {
		this.elGamal = elGamal;
		this.factorizeAlgorithm = factorizeAlgorithm;
		this.decodeWriteInsAlgorithm = decodeWriteInsAlgorithm;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
	}

	/**
	 * Factorizes each plaintext vote to retrieve the voter's encoded voting options, decodes them to the actual voting options, and decodes the
	 * write-in fields (if present).
	 *
	 * @param context        the context as a {@link ProcessPlaintextsContext}. Must be non-null.
	 * @param plaintextVotes m, the list of plaintext votes. Must be non-null.
	 * @return &#40;L <sub>votes</sub>, L<sub>decodedVotes</sub>, L <sub>writeIns</sub>) - the list of all selected encoded voting options, the list
	 * of all selected decoded voting options and the list of all decoded write-in votes as a {@link ProcessPlaintextsOutput}.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalStateException    if a plaintext vote contains an invalid combination of voting options.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the plaintext votes group is not equal to the context's encryption group.</li>
	 *                                      <li>the number of elements in the decrypted votes is not equal to the number of allowed write-ins + 1.</li>
	 *                                      <li>there are one or zero votes.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public ProcessPlaintextsOutput processPlaintexts(final ProcessPlaintextsContext context,
			final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes) {
		checkNotNull(context);
		checkNotNull(plaintextVotes);

		// Cross-group check.
		checkArgument(context.encryptionGroup().equals(plaintextVotes.getGroup()), "The context and input must have the same encryption group.");

		// Context.
		final GqGroup p_q_g = context.encryptionGroup();
		final PrimesMappingTable pTable = context.primesMappingTable();
		final int psi = primesMappingTableAlgorithms.getPsi(pTable);
		final int delta = primesMappingTableAlgorithms.getDelta(pTable);
		final GroupVector<PrimeGqElement, GqGroup> p_tilde = primesMappingTableAlgorithms.getEncodedVotingOptions(pTable, ImmutableList.emptyList());
		final GroupVector<PrimeGqElement, GqGroup> p_w_tilde = primesMappingTableAlgorithms.getWriteInEncodedVotingOptions(pTable);

		// Input.
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> m = plaintextVotes;

		// Cross-check.
		checkArgument(m.getElementSize() == delta,
				"The number of elements in the decrypted votes must be equal to the number of allowed write-ins plus one. [m_i_size: %s, delta: %s]",
				m.getElementSize(), delta);

		// Require.
		final int N_c_hat = m.size();
		checkArgument(N_c_hat >= 2, "There must be at least two mixed votes. [N_c_hat: %s]", N_c_hat);

		// Operation.
		// L_votes <- (), L_decodedVotes <- () and L_writeIns <- ()
		record Selected(GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions, ImmutableList<String> decodedVotingOptions,
						ImmutableList<String> decodedWriteInVotes) {
		}

		final ElGamalMultiRecipientMessage one_vector = elGamal.ones(p_q_g, delta);

		final ImmutableList<String> tau_hat = primesMappingTableAlgorithms.getBlankCorrectnessInformation(pTable);

		final ImmutableList<Selected> selectedVotingOptionsList = m.stream().filter(m_i -> !m_i.equals(one_vector)).parallel().map(m_i -> {
			final GqElement phi_i_0 = m_i.get(0);
			final GroupVector<PrimeGqElement, GqGroup> p_k_hat = factorizeAlgorithm.factorize(new FactorizeContext(p_q_g, p_tilde, psi), phi_i_0);

			final ImmutableList<String> v_k_hat = primesMappingTableAlgorithms.getActualVotingOptions(pTable, p_k_hat);

			final ImmutableList<String> tau_prime = primesMappingTableAlgorithms.getCorrectnessInformation(pTable, v_k_hat);

			checkState(tau_hat.equals(tau_prime), "A decrypted vote contains an invalid combination of voting options. [tau_hat: %s, tau_prime: %s]",
					tau_hat, tau_prime);

			final GroupVector<GqElement, GqGroup> w_k = m_i.getElements().subVector(1, delta);

			final ImmutableList<String> s_k_hat = decodeWriteInsAlgorithm.decodeWriteIns(new DecodeWriteInsContext(p_w_tilde, psi, delta),
					new DecodeWriteInsInput(p_k_hat, w_k));

			return new Selected(p_k_hat, v_k_hat, s_k_hat);
		}).collect(toImmutableList());

		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> L_votes = selectedVotingOptionsList.stream()
				.map(Selected::encodedVotingOptions).collect(GroupVector.toGroupVector());

		final ImmutableList<ImmutableList<String>> L_decodedVotes = selectedVotingOptionsList.stream().map(Selected::decodedVotingOptions)
				.collect(toImmutableList());

		final ImmutableList<ImmutableList<String>> L_writeIns = selectedVotingOptionsList.stream().map(Selected::decodedWriteInVotes)
				.collect(toImmutableList());

		return new ProcessPlaintextsOutput.Builder().setSelectedEncodedVotingOptions(L_votes).setSelectedDecodedVotingOptions(L_decodedVotes)
				.setSelectedDecodedWriteInVotes(L_writeIns).build();
	}
}
