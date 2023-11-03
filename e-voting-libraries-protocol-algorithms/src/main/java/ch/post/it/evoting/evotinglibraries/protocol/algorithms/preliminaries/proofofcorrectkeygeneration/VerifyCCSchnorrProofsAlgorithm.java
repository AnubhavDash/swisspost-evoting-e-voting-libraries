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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration;

import static ch.post.it.evoting.cryptoprimitives.utils.Conversions.integerToString;
import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ZeroKnowledgeProof;

/**
 * Implements the VerifyCCSchnorrProofs algorithm.
 */
public class VerifyCCSchnorrProofsAlgorithm {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyCCSchnorrProofsAlgorithm.class);

	private final ZeroKnowledgeProof zeroKnowledgeProof;

	public VerifyCCSchnorrProofsAlgorithm(final ZeroKnowledgeProof zeroKnowledgeProof) {
		this.zeroKnowledgeProof = zeroKnowledgeProof;
	}

	/**
	 * Verifies the Control Component Schnorr Proofs.
	 *
	 * @param context the {@link VerifyCCSchnorrProofsContext}. Must be non-null.
	 * @param input   the {@link VerifyCCSchnorrProofsInput}. Must be non-null.
	 * @return true if all the proofs are valid, false otherwise.
	 * @throws NullPointerException     if any parameter is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                       <li>the context and input do not have the same encryption group.</li>
	 *                                       <li>the number of the CC public keys and Schnorr proofs is not as expected.</li>
	 *                                       <li>the size of the CC public keys and Schnorr proofs is not as expected.</li>
	 *                                  </ul>
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyCCSchnorrProofs(final VerifyCCSchnorrProofsContext context, final VerifyCCSchnorrProofsInput input) {
		checkNotNull(context);
		checkNotNull(input);

		// Cross-group check.
		checkArgument(context.encryptionGroup().equals(input.ccPublicKeys().getGroup()),
				"The context and input must have the same encryption group.");

		// Context.
		final String ee = context.electionEventId();
		final int N_V = context.numberOfComponentsToVerify();
		final int N_pk = context.numberOfElementsOfPublicKey();

		// Input.
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> pk_CC = input.ccPublicKeys();
		final GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> pi_pkCC = input.ccSchnorrProofs();
		final String i_aux = input.additionalInformation();

		// Cross-checks.
		checkArgument(pk_CC.size() == N_V,
				"The number of CC public keys and Schnorr proofs is not as expected. [expected: %s, actual: %s]", N_V,
				pk_CC.size());
		checkArgument(pk_CC.getElementSize() == N_pk,
				"The size of the CC public keys and Schnorr proofs is not as expected. [expected: %s, actual: %s]", N_pk,
				pk_CC.getElementSize());

		// Operation.
		return IntStream.range(0, N_V)
				// The specification uses 1 indexing, but we are bound to 0 indexing. The loop is equivalent to [1, N_V]
				.parallel()
				.mapToObj(j -> {
					final List<String> i_aux_CC = new ArrayList<>(List.of(ee, i_aux));
					if (N_V == NODE_IDS.size()) {
						i_aux_CC.add(integerToString(j + 1)); // Due to zero indexing
					}
					return IntStream.range(0, N_pk)
							.parallel()
							.mapToObj(i -> {
								final SchnorrProof pi_pkCC_j_i = pi_pkCC.get(j).get(i);
								final GqElement pk_CC_j_i = pk_CC.get(j).get(i);
								final boolean verifSchnorrCC_j_i = zeroKnowledgeProof.verifySchnorrProof(pi_pkCC_j_i, pk_CC_j_i, i_aux_CC);
								if (!verifSchnorrCC_j_i) {
									LOGGER.error("The CC Schnorr proofs of knowledge are invalid. [j: {}, i: {}, i_aux_CC: {}]", j + 1, i,
											i_aux_CC); // Due to zero indexing
								}
								return verifSchnorrCC_j_i;
							});
				})
				.flatMap(Function.identity())
				.reduce(Boolean::logicalAnd)
				.orElse(Boolean.FALSE);
	}
}
