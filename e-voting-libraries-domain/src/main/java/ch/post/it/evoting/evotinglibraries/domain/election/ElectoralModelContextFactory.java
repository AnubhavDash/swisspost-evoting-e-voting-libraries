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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsFilter.filterAndReindexByDomainOfInfluence;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Comparator;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Election;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VariantBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

public final class ElectoralModelContextFactory {

	private ElectoralModelContextFactory() {
		// Intentionally left blank.
	}

	/**
	 * Creates the {@link ElectoralModelContext} from the total {@code presentationGroups} filtered by the {@code domainsOfInfluence}.
	 *
	 * @param presentationGroups all presentation groups of the election event, in their original relative order. Must be non-null and non-empty.
	 * @param domainsOfInfluence the domains of influence to create the electoral model context for. Must be non-null, non-empty and each domain of
	 *                           influence must be a valid xs token.
	 * @return the electoral model context.
	 * @throws NullPointerException      if any parameter is null.
	 * @throws IllegalArgumentException  if {@code presentationGroups} and/or {@code domainsOfInfluence} is empty.
	 * @throws FailedValidationException if {@code domainsOfInfluence} contains invalid xs tokens.
	 */
	public static ElectoralModelContext create(final ImmutableList<PresentationGroup> presentationGroups,
			final ImmutableList<String> domainsOfInfluence) {

		checkNotNull(presentationGroups);
		checkArgument(!presentationGroups.isEmpty(), "The presentation groups must not be empty.");

		checkNotNull(domainsOfInfluence);
		checkArgument(!domainsOfInfluence.isEmpty(), "The domains of influence must not be empty.");
		domainsOfInfluence.stream().forEach(Validations::validateXsToken);

		final ImmutableList<PresentationGroup> filteredPresentationGroups = filterAndReindexByDomainOfInfluence(presentationGroups,
				domainsOfInfluence);

		// After filtering and re-indexing, the presentation groups form a contiguous sequence starting at 1.
		final ImmutableList<PositionedTexts> positionedTexts = IntStream.range(0, filteredPresentationGroups.size())
				.boxed()
				.flatMap(groupIndex -> {
					final PresentationGroup presentationGroup = filteredPresentationGroups.get(groupIndex);
					return Stream.concat(
							presentationGroup.votesTexts().stream()
									.map(voteTexts -> new PositionedTexts(groupIndex, voteTexts.votePosition(), voteTexts)),
							presentationGroup.electionsTexts().stream()
									.map(electionTexts -> new PositionedTexts(groupIndex, electionTexts.electionGroupPosition(), electionTexts)));

				})
				.sorted(Comparator.comparingInt(PositionedTexts::position))
				.collect(toImmutableList());

		final NumberOfSelectionsVector numberOfSelectionsVector = createNumberOfSelectionsVector(positionedTexts);

		final ImmutableList<Integer> values = positionedTexts.stream()
				.map(PositionedTexts::groupIndex)
				.collect(toImmutableList());
		final PresentationGroupsVector presentationGroupsVector = new PresentationGroupsVector(values);

		final ZqGroup zTwo = new ZqGroup(BigInteger.TWO);
		final AbstentionGroupsVector abstentionGroupsVector = new AbstentionGroupsVector(filteredPresentationGroups.stream()
				.map(presentationGroup -> ZqElement.create(presentationGroup.abstentionAllowed() ? BigInteger.ONE : BigInteger.ZERO, zTwo))
				.collect(toGroupVector()));

		return new ElectoralModelContext(numberOfSelectionsVector, domainsOfInfluence, presentationGroupsVector, abstentionGroupsVector);
	}

	private static NumberOfSelectionsVector createNumberOfSelectionsVector(final ImmutableList<PositionedTexts> voteElectionGroups) {
		return new NumberOfSelectionsVector(voteElectionGroups.stream()
				.map(texts -> {
					if (texts.voteOrElectionTexts() instanceof final VoteTexts voteTexts) {
						return voteTexts.ballots().stream()
								.mapToInt(ballot -> {
									if (ballot instanceof StandardBallot) {
										return 1;
									} else {
										final VariantBallot variantBallot = ((VariantBallot) ballot);
										return variantBallot.getStandardQuestions().size() + variantBallot.getTieBreakQuestions().size();
									}
								})
								.sum();
					} else {
						final ElectionTexts electionTexts = (ElectionTexts) texts.voteOrElectionTexts();
						return electionTexts.electionsInformation().stream()
								.mapToInt(electionInformation -> {
									final Election election = electionInformation.election();
									final boolean hasLists = !electionInformation.lists().isEmpty();
									return election.numberOfMandates() + (hasLists ? 1 : 0);
								})
								.sum();
					}
				}).collect(toImmutableList()));
	}

	private record PositionedTexts(int groupIndex, int position, Object voteOrElectionTexts) {}

}
