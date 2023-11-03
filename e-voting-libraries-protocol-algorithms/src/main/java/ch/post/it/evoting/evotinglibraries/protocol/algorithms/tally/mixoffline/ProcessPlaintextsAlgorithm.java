/*
 * (c) Copyright 2023 Swiss Post Ltd.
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
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetActualVotingOptionsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetDeltaHatAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetEncodedVotingOptionsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetPsiAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetWriteInEncodedVotingOptionsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.DecodeWriteInsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.DecodeWriteInsAlgorithmInput;

/**
 * Implements the ProcessPlaintexts algorithm.
 */
public final class ProcessPlaintextsAlgorithm {

	private final ElGamal elGamal;
	private final FactorizeAlgorithm factorizeAlgorithm;
	private final DecodeWriteInsAlgorithm decodeWriteInsAlgorithm;
	private final GetEncodedVotingOptionsAlgorithm getEncodedVotingOptionsAlgorithm;
	private final GetActualVotingOptionsAlgorithm getActualVotingOptionsAlgorithm;
	private final GetWriteInEncodedVotingOptionsAlgorithm getWriteInEncodedVotingOptionsAlgorithm;
	private final GetPsiAlgorithm getPsiAlgorithm;
	private final GetDeltaHatAlgorithm getDeltaHatAlgorithm;

	public ProcessPlaintextsAlgorithm(
			final ElGamal elGamal,
			final FactorizeAlgorithm factorizeAlgorithm,
			final DecodeWriteInsAlgorithm decodeWriteInsAlgorithm,
			final GetEncodedVotingOptionsAlgorithm getEncodedVotingOptionsAlgorithm,
			final GetActualVotingOptionsAlgorithm getActualVotingOptionsAlgorithm,
			final GetWriteInEncodedVotingOptionsAlgorithm getWriteInEncodedVotingOptionsAlgorithm,
			final GetPsiAlgorithm getPsiAlgorithm,
			final GetDeltaHatAlgorithm getDeltaHatAlgorithm) {
		this.elGamal = elGamal;
		this.factorizeAlgorithm = factorizeAlgorithm;
		this.decodeWriteInsAlgorithm = decodeWriteInsAlgorithm;
		this.getEncodedVotingOptionsAlgorithm = getEncodedVotingOptionsAlgorithm;
		this.getActualVotingOptionsAlgorithm = getActualVotingOptionsAlgorithm;
		this.getWriteInEncodedVotingOptionsAlgorithm = getWriteInEncodedVotingOptionsAlgorithm;
		this.getPsiAlgorithm = getPsiAlgorithm;
		this.getDeltaHatAlgorithm = getDeltaHatAlgorithm;
	}

	/**
	 * Factorizes each plaintext vote to retrieve the voter's encoded voting options, decodes them to the actual voting options, and decodes the
	 * write-in fields (if present).
	 *
	 * @param encryptionGroup    (p,q,g), the encryption group of the election. Must be non-null.
	 * @param primesMappingTable pTable, the primes mapping table. Must be non-null.
	 * @param plaintextVotes     m, the list of plaintext votes. Must be non-null.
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
	public ProcessPlaintextsOutput processPlaintexts(final GqGroup encryptionGroup, final PrimesMappingTable primesMappingTable,
			final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes) {
		checkNotNull(encryptionGroup);
		checkNotNull(primesMappingTable);
		checkNotNull(plaintextVotes);

		// Cross-group check.
		checkArgument(primesMappingTable.getEncryptionGroup().equals(encryptionGroup),
				"The primes mapping table's entries must belong to the encryption group.");
		checkArgument(encryptionGroup.equals(plaintextVotes.getGroup()),
				"The group of the plaintext votes must be equal to the encryption group.");

		// Context.
		final GqGroup group = encryptionGroup;
		final PrimesMappingTable pTable = primesMappingTable;

		// Input.
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> m = plaintextVotes;
		final int psi = getPsiAlgorithm.getPsi(pTable);
		final int delta_hat = getDeltaHatAlgorithm.getDeltaHat(pTable);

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

		final GroupVector<PrimeGqElement, GqGroup> p_w_tilde = getWriteInEncodedVotingOptionsAlgorithm.getWriteInEncodedVotingOptions(pTable);

		final List<Selected> selectedVotingOptionsList = m.stream()
				.filter(m_i -> !m_i.equals(one_vector))
				.parallel()
				.map(m_i -> {
					final GqElement phi_i_0 = m_i.get(0);
					final GroupVector<PrimeGqElement, GqGroup> p_k_hat = factorizeAlgorithm.factorize(phi_i_0,
							getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(pTable, List.of()), psi);

					final List<String> v_k_hat = getActualVotingOptionsAlgorithm.getActualVotingOptions(pTable, p_k_hat);

					final GroupVector<GqElement, GqGroup> w_k = m_i.getElements().subVector(1, delta_hat);

					final List<String> s_k_hat = decodeWriteInsAlgorithm.decodeWriteIns(new DecodeWriteInsAlgorithmInput.Builder()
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
