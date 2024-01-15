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

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.FactorizeAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.DecodeWriteInsAlgorithm;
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
	 * @return (L<sub>votes</sub>, L<sub>decodedVotes</sub>, L<sub>writeIns</sub>) - the list of all selected encoded voting options, the list of all
	 * selected decoded voting options and the list of all decoded write-in votes as a {@link ProcessPlaintextsOutput}.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the plaintext votes group or the primes mapping table group or the write-in voting options group
	 *                                      are not equal to the encryption group.</li>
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
		checkArgument(context.encryptionGroup().equals(plaintextVotes.getGroup()),
				"The group of the plaintext votes must be equal to the encryption group.");

		// Context.
		final GqGroup group = context.encryptionGroup();
		final String ee = context.electionEventId();
		final String bb = context.ballotBoxId();
		final PrimesMappingTable pTable = context.primesMappingTable();
		final int psi = primesMappingTableAlgorithms.getPsi(pTable);
		final int delta_hat = primesMappingTableAlgorithms.getDeltaHat(pTable);

		// Input.
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> m = plaintextVotes;

		// Cross-check.
		checkArgument(m.getElementSize() == delta_hat,
				"The number of elements in the decrypted votes must be equal to the number of allowed write-ins plus one. [m_i_size: %s, delta_hat: %s]",
				m.getElementSize(), delta_hat);

		// Require.
		final int N_c_hat = m.size();
		checkArgument(N_c_hat >= 2, "There must be at least two mixed votes. [N_c_hat: %s]", N_c_hat);

		// Operation.
		// L_votes <- (), L_decodedVotes <- () and L_writeIns <- ()
		record Selected(GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions, List<String> decodedVotingOptions,
						List<String> decodedWriteInVotes) {
		}

		final ElGamalMultiRecipientMessage one_vector = elGamal.ones(group, delta_hat);

		final GroupVector<PrimeGqElement, GqGroup> p_tilde = primesMappingTableAlgorithms.getEncodedVotingOptions(pTable, List.of());

		final List<String> tau_hat = primesMappingTableAlgorithms.getBlankCorrectnessInformation(pTable);

		final GroupVector<PrimeGqElement, GqGroup> p_w_tilde = primesMappingTableAlgorithms.getWriteInEncodedVotingOptions(pTable);

		final List<Selected> selectedVotingOptionsList = m.stream()
				.filter(m_i -> !m_i.equals(one_vector))
				.parallel()
				.map(m_i -> {
					final GqElement phi_i_0 = m_i.get(0);
					final GroupVector<PrimeGqElement, GqGroup> p_k_hat = factorizeAlgorithm.factorize(phi_i_0, p_tilde, psi);

					final List<String> v_k_hat = primesMappingTableAlgorithms.getActualVotingOptions(pTable, p_k_hat);

					final List<String> tau_prime = primesMappingTableAlgorithms.getCorrectnessInformation(pTable, v_k_hat);

					if (!tau_hat.equals(tau_prime)) {
						throw new IllegalStateException(
								String.format(
										"A decrypted vote contains an invalid combination of voting options. [ee: %s, bb: %s, tau_hat: %s, tau_prime: %s]",
										ee, bb, tau_hat, tau_prime));
					}

					final GroupVector<GqElement, GqGroup> w_k = m_i.getElements().subVector(1, delta_hat);

					final List<String> s_k_hat = decodeWriteInsAlgorithm.decodeWriteIns(new DecodeWriteInsInput.Builder()
							.setWriteInVotingOptions(p_w_tilde)
							.setSelectedEncodedVotingOptions(p_k_hat)
							.setEncodedWriteIns(w_k)
							.build());

					return new Selected(p_k_hat, v_k_hat, s_k_hat);
				}).toList();

		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> L_votes = selectedVotingOptionsList.stream()
				.map(Selected::encodedVotingOptions)
				.collect(GroupVector.toGroupVector());

		final List<List<String>> L_decodedVotes = selectedVotingOptionsList.stream()
				.map(Selected::decodedVotingOptions)
				.toList();

		final List<List<String>> L_writeIns = selectedVotingOptionsList.stream()
				.map(Selected::decodedWriteInVotes)
				.toList();

		return new ProcessPlaintextsOutput.Builder()
				.setSelectedEncodedVotingOptions(L_votes)
				.setSelectedDecodedVotingOptions(L_decodedVotes)
				.setSelectedDecodedWriteInVotes(L_writeIns)
				.build();
	}
}
