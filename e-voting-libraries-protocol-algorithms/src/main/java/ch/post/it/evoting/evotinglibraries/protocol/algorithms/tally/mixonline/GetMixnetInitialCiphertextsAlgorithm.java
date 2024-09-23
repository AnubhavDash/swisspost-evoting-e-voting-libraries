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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;

/**
 * Implements the GetMixnetInitialCiphertexts algorithm.
 */
public class GetMixnetInitialCiphertextsAlgorithm {

	private final Hash hash;
	private final Base64 base64;
	private final ElGamal elGamal;

	public GetMixnetInitialCiphertextsAlgorithm(final Hash hash, final Base64 base64, final ElGamal elGamal) {
		this.hash = hash;
		this.base64 = base64;
		this.elGamal = elGamal;
	}

	/**
	 * Retrieves the mix net's initial ciphertexts from the confirmed, encrypted votes. The algorithm adds two trivial encryptions if there are less
	 * than two confirmed votes in the ballot box.
	 *
	 * @param context the {@link GetMixnetInitialCiphertextsContext}. Must be non-null.
	 * @param input   the {@link GetMixnetInitialCiphertextsInput}. Must be non-null.
	 * @return the mix net initial ciphertexts.
	 * @throws NullPointerException     if any parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the {@code context} and the {@code input} have different groups.</li>
	 *                                      <li>the encrypted vote size is not equal to &delta;.</li>
	 *                                      <li>the number of confirmed votes is larger than the number of eligible voters.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public GetMixnetInitialCiphertextsOutput getMixnetInitialCiphertexts(final GetMixnetInitialCiphertextsContext context,
			final GetMixnetInitialCiphertextsInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Cross-group check.
		checkArgument(input.encryptedConfirmedVotes().isEmpty() ||
						new ArrayList<>(input.encryptedConfirmedVotes().values()).get(0).getGroup().equals(context.encryptionGroup()),
				"The context and input must have the same encryption group.");

		// Context.
		final GqGroup p_q_g = context.encryptionGroup();
		final int N_E = context.numberOfEligibleVoters();
		final int delta = context.numberOfWriteInsPlusOne();
		final ElGamalMultiRecipientPublicKey EL_pk = context.electionPublicKey();

		// Input.
		final ImmutableMap<String, ElGamalMultiRecipientCiphertext> vcMap_j = input.encryptedConfirmedVotes();

		// Cross-check.
		checkArgument(vcMap_j.isEmpty() || new ArrayList<>(vcMap_j.values()).get(0).size() == delta,
				"The ciphertexts must be of size number of write-ins + 1.");

		// Require.
		final int N_C = vcMap_j.size();
		checkArgument(N_E >= N_C,
				"The number of eligible voters must be greater or equal to the number of confirmed votes. [N_E: %s, N_C: %s]", N_E, N_C);

		// Operation.
		final Map<String, ElGamalMultiRecipientCiphertext> vcMap_j_ordered = order(vcMap_j);

		ImmutableList<ElGamalMultiRecipientCiphertext> c_init_j = vcMap_j_ordered.values().stream().collect(toImmutableList());

		if (N_C < 2) {
			final ElGamalMultiRecipientMessage one_vector = elGamal.ones(p_q_g, delta);
			final ZqElement one = ZqElement.create(1, ZqGroup.sameOrderAs(p_q_g));
			final ElGamalMultiRecipientCiphertext E_trivial = elGamal.getCiphertext(one_vector, one, EL_pk);

			c_init_j = c_init_j.append(E_trivial, E_trivial);
		}

		final String hvc_j = base64.base64Encode(hash.recursiveHash(
				vcMap_j_ordered.entrySet()
						.stream()
						.map(entry -> {
							final String vc = entry.getKey();
							final ElGamalMultiRecipientCiphertext E1 = entry.getValue();
							return HashableList.from(ImmutableList.of(HashableString.from(vc), E1));
						})
						.collect(HashableList.toHashableList())));

		// Output.
		return new GetMixnetInitialCiphertextsOutput(hvc_j, GroupVector.from(c_init_j));
	}

	/**
	 * The TreeMap orders the votes by natural order its keys. Natural order corresponds to a lexicographic order in case of strings.
	 */
	@VisibleForTesting
	protected Map<String, ElGamalMultiRecipientCiphertext> order(final ImmutableMap<String, ElGamalMultiRecipientCiphertext> listOfConfirmedVotes) {
		return new TreeMap<>(listOfConfirmedVotes.elements());
	}

}
