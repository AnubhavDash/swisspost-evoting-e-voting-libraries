/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel;

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;

/**
 * Implements the GetPsi algorithm.
 */
final class GetPsiAlgorithm {

	private final GetBlankCorrectnessInformationAlgorithm getBlankCorrectnessInformationAlgorithm;

	GetPsiAlgorithm(final GetBlankCorrectnessInformationAlgorithm getBlankCorrectnessInformationAlgorithm) {
		this.getBlankCorrectnessInformationAlgorithm = getBlankCorrectnessInformationAlgorithm;
	}

	/**
	 * @param primesMappingTable pTable=((v<sub>0</sub>, p&#771;<sub>0</sub>, &#963;<sub>0</sub>, &#964;<sub>0</sub>),...,(v<sub>n-1</sub>,
	 *                           p&#771;<sub>n-1</sub>, &#963;<sub>n-1</sub>, &#964;<sub>n-1</sub>)), the primes mapping table. Must be non-null.
	 * @return &psi;, the number of selectable voting options.
	 * @throws NullPointerException if the input is null.
	 */
	@SuppressWarnings("java:S117")
	int getPsi(final PrimesMappingTable primesMappingTable) {

		// Context.
		final PrimesMappingTable pTable = checkNotNull(primesMappingTable);

		// Operation.
		final ImmutableList<CorrectnessInformation> tau_hat_vector = getBlankCorrectnessInformationAlgorithm.getBlankCorrectnessInformation(pTable);

		return tau_hat_vector.size();
	}
}
