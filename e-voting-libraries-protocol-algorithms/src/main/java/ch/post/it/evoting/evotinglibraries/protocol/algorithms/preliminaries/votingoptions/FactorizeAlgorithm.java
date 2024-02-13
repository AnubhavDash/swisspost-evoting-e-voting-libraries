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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.math.BigInteger;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

/**
 * Implements the Factorize algorithm.
 */
public class FactorizeAlgorithm {

	/**
	 * Factorizes a group element {@code x} into its prime factors. Factorizing the element is efficient since the primes are small and the set of
	 * primes is known (as p&#771;).
	 * <p>
	 * The element and encoding primes must be part of the same group.
	 *
	 * @param context            the {@link FactorizeContext}. Must be non-null.
	 * @param elementToFactorize the element to factorize. Must be non-null.
	 * @return a group vector of size &psi; containing the prime factors, picked from p&#771;, of message {@code x}.
	 */
	@SuppressWarnings("java:S117")
	public GroupVector<PrimeGqElement, GqGroup> factorize(final FactorizeContext context, final GqElement elementToFactorize) {
		checkNotNull(context);
		checkNotNull(elementToFactorize);

		// Cross-group checks.
		checkArgument(context.encryptionGroup().equals(elementToFactorize.getGroup()), "The context and input must have the same encryption group.");

		// Context.
		final GqGroup p_q_g = context.encryptionGroup();
		final GroupVector<PrimeGqElement, GqGroup> p_tilde = context.encodedVotingOptions();
		final int psi = context.numberOfSelections();

		// Input.
		final GqElement x = elementToFactorize;

		// Operation.
		final GroupVector<PrimeGqElement, GqGroup> p_hat = p_tilde.stream()
				.parallel()
				// p_k_tilde | x
				.filter(p_k_tilde -> x.getValue().remainder(p_k_tilde.getValue()).equals(BigInteger.ZERO))
				.collect(GroupVector.toGroupVector());

		final int i = p_hat.size();
		checkState(i == psi, "The actual number of prime factors does not match the expected number of factors psi. [i: %s, psi: %s]",
				i, psi);
		final GqElement product = p_hat.stream().reduce(p_q_g.getIdentity(), GqElement::multiply, GqElement::multiply);
		checkState(product.equals(x), "The message x could not be factorized using the provided encoding primes. [x: %s, p_tilde: %s]", x,
				p_tilde);

		return p_hat;
	}

}
