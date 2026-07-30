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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins;

import static ch.post.it.evoting.cryptoprimitives.utils.Strings.truncate;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_WRITE_IN_OPTION_LENGTH;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

/**
 * Implements the DecodeWriteIns algorithm.
 */
public class DecodeWriteInsAlgorithm {
	private final IsWriteInOptionAlgorithm isWriteInOptionAlgorithm;
	private final QuadraticResidueToWriteInAlgorithm quadraticResidueToWriteInAlgorithm;

	/**
	 * Instantiates a DecodeWriteInsAlgorithm object.
	 *
	 * @param isWriteInOptionAlgorithm           the algorithm for deciding whether an option is a write-in.
	 * @param quadraticResidueToWriteInAlgorithm the algorithm for transforming a quadratic residue to a write-in.
	 */
	public DecodeWriteInsAlgorithm(final IsWriteInOptionAlgorithm isWriteInOptionAlgorithm,
			final QuadraticResidueToWriteInAlgorithm quadraticResidueToWriteInAlgorithm) {
		this.isWriteInOptionAlgorithm = isWriteInOptionAlgorithm;
		this.quadraticResidueToWriteInAlgorithm = quadraticResidueToWriteInAlgorithm;
	}

	/**
	 * @param context the {@link DecodeWriteInsContext}. Must be non-null.
	 * @param input   the {@link DecodeWriteInsInput}. Must be non-null.
	 * @return s&#770;, the vector of decoded write-ins.
	 * @throws NullPointerException if the input is null.
	 */
	@SuppressWarnings("java:S117")
	public ImmutableList<String> decodeWriteIns(final DecodeWriteInsContext context, final DecodeWriteInsInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Cross-group check.
		checkArgument(context.encodedWriteInVotingOptions().isEmpty() || context.encodedWriteInVotingOptions().getGroup()
						.equals(input.selectedEncodedVotingOptions().getGroup()),
				"The context and input must have the same encryption group.");

		// Context.
		final GroupVector<PrimeGqElement, GqGroup> p_w_tilde = context.encodedWriteInVotingOptions();
		final int psi = context.numberOfSelections();
		final int delta = context.numberOfWriteInsPlusOne();

		// Input.
		final GroupVector<PrimeGqElement, GqGroup> p_hat = input.selectedEncodedVotingOptions();
		final GroupVector<GqElement, GqGroup> w = input.encodedWriteIns();

		// Cross-checks.
		checkArgument(p_hat.size() == psi,
				"The number of selected encoded voting options must be equal to the number of selections. [p_hat_size: %s, psi: %s]", p_hat.size(),
				psi);
		checkArgument(w.size() == delta - 1,
				"The number of encoded write-ins must be equal to the number of write-ins. [w_size: %s, delta - 1: %s]", w.size(),
				delta - 1);

		// Operation.
		final List<String> s_hat = new ArrayList<>();
		if (delta == 1) {
			return ImmutableList.from(s_hat);
		}
		int k = 0;
		final int l_w = MAXIMUM_WRITE_IN_OPTION_LENGTH;
		for (int i = 0; i < psi; i++) {
			final PrimeGqElement p_i_hat = p_hat.get(i);
			if (isWriteInOptionAlgorithm.isWriteInOption(p_w_tilde, p_i_hat)) {
				final String s_k_hat = truncate(quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(w.get(k)), l_w);
				s_hat.add(s_k_hat);
				k++;
			}
		}

		return ImmutableList.from(s_hat);
	}
}
