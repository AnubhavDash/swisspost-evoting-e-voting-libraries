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
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;

public final class PresentationGroupsFilter {

	private PresentationGroupsFilter() {
		// Intentionally left blank.
	}

	/**
	 * Filters and re-indexes the given presentation groups and the contained popular votes texts and elections texts by the provided domains of
	 * influence.
	 * <p>
	 * {@link PresentationGroup}s with no eligible popular vote or election are filtered out completely.
	 * <p>
	 * Example: given
	 * <pre>
	 * pg_1 (position 1): election e_1 (doi_1, position 1)
	 * pg_2 (position 2): vote pv_1 (doi_2, position 2), election e_2 (doi_3, position 3), vote pv_2 (doi_3, position 4)
	 * </pre>
	 * invoking this method with {@code domainsOfInfluence = [doi_3]} returns
	 * <pre>
	 * pg_2 (position 1): election e_2 (position 1), vote pv_2 (position 2)
	 * </pre>
	 *
	 * @param presentationGroups presentation groups of the election event. Must be non-null.
	 * @param domainsOfInfluence the verification card set's domains of influence. Must be non-null.
	 * @return the filtered and re-indexed presentation groups.
	 */
	public static ImmutableList<PresentationGroup> filterAndReindexByDomainOfInfluence(final ImmutableList<PresentationGroup> presentationGroups,
			final ImmutableList<String> domainsOfInfluence) {

		checkNotNull(presentationGroups);
		checkNotNull(domainsOfInfluence);

		final List<PresentationGroup> reindexedPresentationGroups = new ArrayList<>();

		// Filter out presentation groups with no eligible popular votes or elections.
		final ImmutableList<InScopePresentationGroup> inScopePresentationGroups = presentationGroups.stream()
				.map(presentationGroup -> {
					final ImmutableList<PositionedText> positionedTexts = filterTexts(presentationGroup, domainsOfInfluence);
					return new InScopePresentationGroup(presentationGroup, positionedTexts);
				})
				.filter(inScopePresentationGroup -> !inScopePresentationGroup.positionedTexts().isEmpty())
				.sorted(Comparator.comparingInt(inScopePresentationGroup -> inScopePresentationGroup.presentationGroup().position()))
				.collect(toImmutableList());

		int textPosition = 1;
		int presentationGroupPosition = 1;

		// Re-index the popular votes and elections.
		for (final InScopePresentationGroup inScopePresentationGroup : inScopePresentationGroups) {
			final PresentationGroup presentationGroup = inScopePresentationGroup.presentationGroup();

			final List<VoteTexts> reindexedVotesTexts = new ArrayList<>();
			final List<ElectionTexts> reindexedElectionsTexts = new ArrayList<>();

			for (final PositionedText positionedText : inScopePresentationGroup.positionedTexts()) {
				if (positionedText.voteOrElectionTexts() instanceof final VoteTexts voteTexts) {
					reindexedVotesTexts.add(new VoteTexts(voteTexts.voteIdentification(), voteTexts.domainOfInfluence(), textPosition,
							voteTexts.voteDescription(), voteTexts.ballots(), voteTexts.abstentionPositions()));
				} else {
					final ElectionTexts electionTexts = (ElectionTexts) positionedText.voteOrElectionTexts();
					reindexedElectionsTexts.add(new ElectionTexts(electionTexts.electionGroupIdentification(), electionTexts.domainOfInfluence(),
							textPosition, electionTexts.electionsInformation()));
				}
				textPosition++;
			}

			// Re-index the presentation group
			reindexedPresentationGroups.add(new PresentationGroup(
					presentationGroup.presentationGroupIdentification(),
					presentationGroup.presentationGroupDescriptions(),
					presentationGroupPosition,
					presentationGroup.abstentionAllowed(),
					reindexedVotesTexts.stream().collect(toImmutableList()),
					reindexedElectionsTexts.stream().collect(toImmutableList())));

			presentationGroupPosition++;
		}

		return ImmutableList.from(reindexedPresentationGroups);
	}

	/**
	 * The votes texts and elections texts of a presentation group that are within the given domains of influence.
	 */
	private static ImmutableList<PositionedText> filterTexts(final PresentationGroup presentationGroup,
			final ImmutableList<String> domainsOfInfluence) {

		return Stream.concat(
						presentationGroup.votesTexts().stream()
								.map(voteTexts -> new PositionedText(voteTexts.votePosition(), voteTexts.domainOfInfluence(), voteTexts)),
						presentationGroup.electionsTexts().stream()
								.map(electionTexts -> new PositionedText(electionTexts.electionGroupPosition(),
										electionTexts.domainOfInfluence(), electionTexts)))
				.filter(positionedText -> domainsOfInfluence.contains(positionedText.domainOfInfluence()))
				.sorted(Comparator.comparingInt(PositionedText::position))
				.collect(toImmutableList());
	}

	private record InScopePresentationGroup(PresentationGroup presentationGroup, ImmutableList<PositionedText> positionedTexts) {
	}

	/**
	 * A votes texts or elections texts, tagged with its original, global position and domain of influence.
	 */
	private record PositionedText(int position, String domainOfInfluence, Object voteOrElectionTexts) {
	}

}
