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
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.NumberOfSelectionsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;

/**
 * Implements the ProcessInvalidEncoding algorithm.
 */
public class ProcessInvalidEncodingAlgorithm {

	private static final Logger LOGGER = LoggerFactory.getLogger(ProcessInvalidEncodingAlgorithm.class);

	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;

	public ProcessInvalidEncodingAlgorithm(final PrimesMappingTableAlgorithms primesMappingTableAlgorithms) {
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
	}

	/**
	 * Treats the invalid encoding of abstention voting options.
	 * <ul>
	 *     <li>If all &psi;<sub>j</sub> abstention voting options are selected for a given election, the ballot is classified as an abstention.</li>
	 *     <li>Otherwise, any selected abstention voting options are treated as blank voting options.</li>
	 * </ul>
	 *
	 * @param context                     the context as a {@link ProcessContext}. Must be non-null.
	 * @param selectedActualVotingOptions v&#770;<sub>k</sub>, the selected actual voting options. Must be non-null.
	 * @return v&#770;'<sub>k</sub>, the processed actual voting options.
	 */
	@SuppressWarnings("java:S117")
	public ImmutableList<ActualVotingOption> processInvalidEncoding(final ProcessContext context,
			final ImmutableList<ActualVotingOption> selectedActualVotingOptions) {
		checkNotNull(context);

		// Context.
		final PrimesMappingTable pTable = context.primesMappingTable();
		final int psi = primesMappingTableAlgorithms.getPsi(pTable);
		final NumberOfSelectionsVector psi_vector = context.numberOfSelectionsVector();
		final PresentationGroupsVector pg = context.presentationGroupsVector();
		final int eta = pg.values().getLast() + 1;

		// Input.
		final ImmutableList<ActualVotingOption> v_k_hat = checkNotNull(selectedActualVotingOptions);

		// Cross-checks.
		checkArgument(v_k_hat.size() == psi, "There must be psi selected actual voting options.");

		// Require.
		checkArgument(v_k_hat.stream()
				.allMatch(v_hat_k_i -> pTable.pTable().stream()
						.map(PrimesMappingTableEntry::actualVotingOption)
						.anyMatch(v_hat_k_i::equals)), "Each selected actual voting option must be part of the pTable.");
		checkArgument(hasNoDuplicates(v_k_hat), "All selected actual voting options must be distinct.");

		// Operation.
		final List<ActualVotingOption> v_k_hat_prime = new ArrayList<>(v_k_hat.asList());

		final ImmutableList<ActualVotingOption> v_b = primesMappingTableAlgorithms.getBlankActualVotingOptions(pTable);

		for (int i = 0; i < eta; i++) {
			final Indices pg_idx = indices(i, pg, psi_vector);

			final ImmutableList<ActualVotingOption> v_a = primesMappingTableAlgorithms.getAbstentionActualVotingOptions(pTable, i);

			final ImmutableList<ActualVotingOption> v_k_i_hat_prime = ImmutableList.from(v_k_hat_prime.subList(pg_idx.start(), pg_idx.end()));

			// I <- v_a ∩ v_k_i_hat_prime
			final ImmutableList<ActualVotingOption> I = v_a.stream()
					.filter(v_k_i_hat_prime::contains)
					.collect(toImmutableList());

			if (!I.isEmpty() && !I.equals(v_a)) {
				LOGGER.warn("The selected actual voting options contain abstentions, but not all of them are.");
				for (int j = pg_idx.start(); j < pg_idx.end(); j++) {
					if (I.contains(v_k_hat_prime.get(j))) {
						v_k_hat_prime.set(j, v_b.get(j));
						LOGGER.warn("Replaced abstention with blank voting option. [position: {}]", j);
					}
				}
			}
		}

		// Output.
		return ImmutableList.from(v_k_hat_prime);
	}

	private record Indices(int start, int end) {
	}

	/**
	 * Returns the start index &Psi;<sub>i</sub> (inclusive) and end index &Psi;<sub>i+1</sub> (exclusive) of presentation group {@code index} within
	 * the flat short Choice Return Codes list.
	 * <ul>
	 *   <li>startIndex = &sum;<sub>j : pg[j] &lt; index</sub> psi[j]</li>
	 *   <li>endIndex   = &sum;<sub>j : pg[j] &le; index</sub> psi[j]</li>
	 * </ul>
	 *
	 * @param index                    i, the presentation group for which to find the indices. Must be non-negative.
	 * @param presentationGroupsVector pg, the presentation groups vector. Must be non-null.
	 * @param numberOfSelectionsVector &psi;, the number of selections vector. Must be non-null.
	 */
	private Indices indices(final int index, final PresentationGroupsVector presentationGroupsVector,
			final NumberOfSelectionsVector numberOfSelectionsVector) {
		checkArgument(index >= 0, "The group index must be non-negative.");
		final ImmutableList<Integer> pg = checkNotNull(presentationGroupsVector).values();
		final ImmutableList<Integer> psi = checkNotNull(numberOfSelectionsVector).values();

		final int i = index;
		final int t = pg.size();

		final int Psi_i = IntStream.range(0, t)
				.filter(j -> pg.get(j) < i)
				.map(psi::get)
				.sum();
		final int Psi_i_plus_one = IntStream.range(0, t)
				.filter(j -> pg.get(j) <= i)
				.map(psi::get)
				.sum();
		return new Indices(Psi_i, Psi_i_plus_one);
	}
}
