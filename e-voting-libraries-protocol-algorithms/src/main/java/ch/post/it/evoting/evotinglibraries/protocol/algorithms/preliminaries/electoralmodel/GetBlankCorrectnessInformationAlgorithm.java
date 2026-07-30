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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel;

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;

/**
 * Implements the GetBlankCorrectnessInformation algorithm.
 */
final class GetBlankCorrectnessInformationAlgorithm {

	private final GetBlankActualVotingOptionsAlgorithm getBlankActualVotingOptionsAlgorithm;
	private final GetCorrectnessInformationAlgorithm getCorrectnessInformationAlgorithm;

	public GetBlankCorrectnessInformationAlgorithm(
			final GetBlankActualVotingOptionsAlgorithm getBlankActualVotingOptionsAlgorithm,
			final GetCorrectnessInformationAlgorithm getCorrectnessInformationAlgorithm) {
		this.getBlankActualVotingOptionsAlgorithm = getBlankActualVotingOptionsAlgorithm;
		this.getCorrectnessInformationAlgorithm = getCorrectnessInformationAlgorithm;
	}

	/**
	 * @param primesMappingTable pTable=((v<sub>0</sub>, p&#771;<sub>0</sub>, &#963;<sub>0</sub>, &#964;<sub>0</sub>),...,(v<sub>n-1</sub>,
	 *                           p&#771;<sub>n-1</sub>, &#963;<sub>n-1</sub>, &#964;<sub>n-1</sub>)), the primes mapping table. Must be non-null.
	 * @return &#40;&#964;&#770;<sub>0</sub>, ..., &#964;&#770;<sub>&psi;-1</sub>&#41;, the list of correctness information corresponding to the blank
	 * voting options.
	 * @throws NullPointerException if the input is null.
	 */
	@SuppressWarnings("java:S117")
	ImmutableList<CorrectnessInformation> getBlankCorrectnessInformation(final PrimesMappingTable primesMappingTable) {

		// Context.
		final PrimesMappingTable pTable = checkNotNull(primesMappingTable);

		// Operation.
		final ImmutableList<ActualVotingOption> v_b = getBlankActualVotingOptionsAlgorithm.getBlankActualVotingOptions(primesMappingTable);
		return getCorrectnessInformationAlgorithm.getCorrectnessInformation(pTable, v_b);
	}

}
