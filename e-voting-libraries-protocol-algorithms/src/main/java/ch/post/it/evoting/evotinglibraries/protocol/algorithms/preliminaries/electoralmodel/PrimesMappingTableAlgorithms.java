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

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation;

/**
 * This final class holds the Primes Mapping Table algorithms. This class exists solely as an implementation simplification.
 * <p>
 * Each method has exactly one call to the respective algorithm. All validations are delegated to the called algorithm.
 * </p>
 */
public final class PrimesMappingTableAlgorithms {

	private final GetEncodedVotingOptionsAlgorithm getEncodedVotingOptionsAlgorithm;
	private final GetActualVotingOptionsAlgorithm getActualVotingOptionsAlgorithm;
	private final GetSemanticInformationAlgorithm getSemanticInformationAlgorithm;
	private final GetCorrectnessInformationAlgorithm getCorrectnessInformationAlgorithm;
	private final GetBlankActualVotingOptionsAlgorithm getBlankActualVotingOptionsAlgorithm;
	private final GetBlankCorrectnessInformationAlgorithm getBlankCorrectnessInformationAlgorithm;
	private final GetWriteInEncodedVotingOptionsAlgorithm getWriteInEncodedVotingOptionsAlgorithm;
	private final GetPresentationGroupAlgorithm getPresentationGroupAlgorithm;
	private final GetAbstentionActualVotingOptionsAlgorithm getAbstentionActualVotingOptionsAlgorithm;
	private final GetPsiAlgorithm getPsiAlgorithm;
	private final GetDeltaAlgorithm getDeltaAlgorithm;

	public PrimesMappingTableAlgorithms() {
		this.getEncodedVotingOptionsAlgorithm = new GetEncodedVotingOptionsAlgorithm();
		this.getActualVotingOptionsAlgorithm = new GetActualVotingOptionsAlgorithm();
		this.getSemanticInformationAlgorithm = new GetSemanticInformationAlgorithm();
		this.getCorrectnessInformationAlgorithm = new GetCorrectnessInformationAlgorithm();
		this.getBlankActualVotingOptionsAlgorithm = new GetBlankActualVotingOptionsAlgorithm();
		this.getBlankCorrectnessInformationAlgorithm = new GetBlankCorrectnessInformationAlgorithm(getBlankActualVotingOptionsAlgorithm,
				getCorrectnessInformationAlgorithm);
		this.getWriteInEncodedVotingOptionsAlgorithm = new GetWriteInEncodedVotingOptionsAlgorithm();
		this.getPresentationGroupAlgorithm = new GetPresentationGroupAlgorithm();
		this.getAbstentionActualVotingOptionsAlgorithm = new GetAbstentionActualVotingOptionsAlgorithm(getPresentationGroupAlgorithm);
		this.getPsiAlgorithm = new GetPsiAlgorithm(getBlankCorrectnessInformationAlgorithm);
		this.getDeltaAlgorithm = new GetDeltaAlgorithm(getWriteInEncodedVotingOptionsAlgorithm);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetEncodedVotingOptionsAlgorithm#getEncodedVotingOptions(PrimesMappingTable, ImmutableList)
	 */
	public GroupVector<PrimeGqElement, GqGroup> getEncodedVotingOptions(final PrimesMappingTable primesMappingTable,
			final ImmutableList<ActualVotingOption> actualVotingOptions) {
		return getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(primesMappingTable, actualVotingOptions);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetActualVotingOptionsAlgorithm#getActualVotingOptions(PrimesMappingTable, GroupVector)
	 */
	public ImmutableList<ActualVotingOption> getActualVotingOptions(final PrimesMappingTable primesMappingTable,
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		return getActualVotingOptionsAlgorithm.getActualVotingOptions(primesMappingTable, encodedVotingOptions);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetSemanticInformationAlgorithm#getSemanticInformation(PrimesMappingTable)
	 */
	public ImmutableList<SemanticInformation> getSemanticInformation(final PrimesMappingTable primesMappingTable) {
		return getSemanticInformationAlgorithm.getSemanticInformation(primesMappingTable);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetCorrectnessInformationAlgorithm#getCorrectnessInformation(PrimesMappingTable, ImmutableList)
	 */
	public ImmutableList<CorrectnessInformation> getCorrectnessInformation(final PrimesMappingTable primesMappingTable,
			final ImmutableList<ActualVotingOption> actualVotingOptions) {
		return getCorrectnessInformationAlgorithm.getCorrectnessInformation(primesMappingTable, actualVotingOptions);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetBlankActualVotingOptionsAlgorithm#getBlankActualVotingOptions(PrimesMappingTable)
	 */
	public ImmutableList<ActualVotingOption> getBlankActualVotingOptions(final PrimesMappingTable primesMappingTable) {
		return getBlankActualVotingOptionsAlgorithm.getBlankActualVotingOptions(primesMappingTable);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetBlankCorrectnessInformationAlgorithm#getBlankCorrectnessInformation(PrimesMappingTable)
	 */
	public ImmutableList<CorrectnessInformation> getBlankCorrectnessInformation(final PrimesMappingTable primesMappingTable) {
		return getBlankCorrectnessInformationAlgorithm.getBlankCorrectnessInformation(primesMappingTable);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetWriteInEncodedVotingOptionsAlgorithm#getWriteInEncodedVotingOptions(PrimesMappingTable)
	 */
	public GroupVector<PrimeGqElement, GqGroup> getWriteInEncodedVotingOptions(final PrimesMappingTable primesMappingTable) {
		return getWriteInEncodedVotingOptionsAlgorithm.getWriteInEncodedVotingOptions(primesMappingTable);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetPresentationGroupAlgorithm#getPresentationGroup(PrimesMappingTable, ActualVotingOption)
	 */
	public int getPresentationGroup(final PrimesMappingTable primesMappingTable, final ActualVotingOption actualVotingOption) {
		return getPresentationGroupAlgorithm.getPresentationGroup(primesMappingTable, actualVotingOption);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetAbstentionActualVotingOptionsAlgorithm#getAbstentionActualVotingOptions(PrimesMappingTable, int)
	 */
	public ImmutableList<ActualVotingOption> getAbstentionActualVotingOptions(final PrimesMappingTable primesMappingTable,
			final int presentationGroup) {
		return getAbstentionActualVotingOptionsAlgorithm.getAbstentionActualVotingOptions(primesMappingTable, presentationGroup);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetPsiAlgorithm#getPsi(PrimesMappingTable)
	 */
	public int getPsi(final PrimesMappingTable primesMappingTable) {
		return getPsiAlgorithm.getPsi(primesMappingTable);
	}

	/**
	 * All validations are delegated to the called method.
	 *
	 * @see GetDeltaAlgorithm#getDelta(PrimesMappingTable)
	 */
	public int getDelta(final PrimesMappingTable primesMappingTable) {
		return getDeltaAlgorithm.getDelta(primesMappingTable);
	}
}
