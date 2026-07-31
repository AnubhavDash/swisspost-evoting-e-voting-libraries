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
package ch.post.it.evoting.evotinglibraries.xml.primesmappingtable;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getAbstentionPositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getAnswerActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getBlankCandidatePositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getCandidateActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getListActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getWriteInPositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getAnswerCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getBlankCandidatePositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getCandidateCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getListCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getWriteInPositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getAbstentionPositionSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getAnswerSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getBlankCandidatePositionSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getCandidateSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getListSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getWriteInPositionSemanticInformation;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PartialPrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AbstentionPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType.BallotQuestionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListDescriptionInformationType.ListDescriptionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupVoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;

public class PartialPrimesMappingTableEntryBuilder {

	private PartialPrimesMappingTableEntryBuilder() {
		// static usage only.
	}

	public static ImmutableList<PartialPrimesMappingTableEntry> create(final Configuration configuration,
			final ImmutableList<String> domainsOfInfluence) {

		record VoteElectionGroup(Object voteOrElectionGroup, int position) {
		}

		final Map<String, AbstentionGroup> abstentionGroups = buildAbstentionGroups(configuration, domainsOfInfluence);

		// First sort the votes and election groups together by their positions.
		return Stream.concat(
						configuration.getContest().getVoteInformation().stream()
								.filter(voteInformation -> domainsOfInfluence.contains(voteInformation.getVote().getDomainOfInfluence()))
								.map(voteInformation -> new VoteElectionGroup(voteInformation,
										voteInformation.getVote().getVotePosition())),
						configuration.getContest().getElectionGroup().stream()
								.filter(electionGroup -> domainsOfInfluence.contains(electionGroup.getDomainOfInfluence()))
								.map(electionGroup -> new VoteElectionGroup(electionGroup,
										electionGroup.getElectionGroupPosition()))
				)
				.sorted(Comparator.comparingInt(VoteElectionGroup::position))
				// Map each vote or election group to entries.
				.flatMap(voteElectionGroup -> {
					if (voteElectionGroup.voteOrElectionGroup() instanceof final VoteInformationType voteInformationType) {
						return createVoteEntries(voteInformationType.getVote(), abstentionGroups);
					} else {
						return createElectionGroupEntries((ElectionGroupType) voteElectionGroup.voteOrElectionGroup(), abstentionGroups);
					}
				})
				.collect(toImmutableList());
	}

	static Map<String, AbstentionGroup> buildAbstentionGroups(final Configuration configuration, final ImmutableList<String> domainsOfInfluence) {
		final Map<String, AbstentionGroup> abstentionGroups = new HashMap<>();
		final PresentationGroupsType presentationGroups = configuration.getContest().getPresentationGroups();

		final Map<String, Integer> relativePresentationGroupPositions =
				buildRelativePresentationGroupPositions(configuration, presentationGroups, domainsOfInfluence);

		final Map<String, AbstentionGroup> voteMaps = presentationGroups.getPresentationGroup().stream()
				.filter(PresentationGroupType::isAbstentionAllowed)
				.filter(presentationGroupType -> Objects.nonNull(presentationGroupType.getVotes()))
				// Keep only presentation groups for which voters have the right to participate in this vote.
				.filter(presentationGroupType -> relativePresentationGroupPositions.containsKey(
						presentationGroupType.getPresentationGroupIdentification()))
				.flatMap(presentationGroupType ->
						presentationGroupType.getVotes().getVote().stream()
								.map(vote -> {
									final List<AbstentionPositionType> abstentionPositions =
											vote.getAbstentionPositions().getAbstentionPosition().stream()
													.sorted(Comparator.comparingInt(AbstentionPositionType::getPosition))
													.toList();
									final Deque<AbstentionPositionType> arrayDeque = new ArrayDeque<>(abstentionPositions);
									final AbstentionGroup abstentionGroup = new AbstentionGroup(
											presentationGroupType.getPresentationGroupIdentification(),
											relativePresentationGroupPositions.get(presentationGroupType.getPresentationGroupIdentification()),
											arrayDeque);

									return Map.entry(vote.getVoteIdentification(), abstentionGroup);
								}))
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

		final Map<String, AbstentionGroup> electionMaps = presentationGroups.getPresentationGroup().stream()
				.filter(PresentationGroupType::isAbstentionAllowed)
				.filter(presentationGroupType -> Objects.nonNull(presentationGroupType.getElectionGroups()))
				// Keep only presentation groups for which voters have the right to participate in this election group.
				.filter(presentationGroupType -> relativePresentationGroupPositions.containsKey(
						presentationGroupType.getPresentationGroupIdentification()))
				.flatMap(presentationGroupType ->
						presentationGroupType.getElectionGroups().getElectionGroup().stream()
								.flatMap(electionGroup -> electionGroup.getElections().stream())
								.flatMap(elections -> elections.getElection().stream())
								.map(election -> {
									final List<AbstentionPositionType> abstentionPositions =
											election.getAbstentionPositions().getAbstentionPosition().stream()
													.sorted(Comparator.comparingInt(AbstentionPositionType::getPosition))
													.toList();
									final Deque<AbstentionPositionType> arrayDeque = new ArrayDeque<>(abstentionPositions);
									final AbstentionGroup abstentionGroup = new AbstentionGroup(
											presentationGroupType.getPresentationGroupIdentification(),
											relativePresentationGroupPositions.get(presentationGroupType.getPresentationGroupIdentification()),
											arrayDeque);

									return Map.entry(election.getElectionIdentification(), abstentionGroup);
								}))
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

		abstentionGroups.putAll(voteMaps);
		abstentionGroups.putAll(electionMaps);

		return abstentionGroups;
	}

	/**
	 * Computes, for each presentation group in scope for the given domains of influence, a position that is relative to that restricted set of
	 * presentation groups, instead of the global position of the presentation group within the whole configuration.
	 * <p>
	 * A presentation group is considered in scope if it contains at least one vote or election group whose domain of influence is amongst
	 * {@code domainsOfInfluence}. In-scope presentation groups are sorted by their global position and re-numbered starting at 1, so that domains of
	 * influence the verification card set has no rights for do not introduce gaps in the resulting positions.
	 *
	 * @param configuration      the configuration holding the votes and election groups used to resolve domains of influence.
	 * @param presentationGroups the presentation groups to compute relative positions for.
	 * @param domainsOfInfluence the domains of influence of the verification card set.
	 * @return a map from presentation group identification to its position relative to the in-scope presentation groups.
	 */
	private static Map<String, Integer> buildRelativePresentationGroupPositions(final Configuration configuration,
			final PresentationGroupsType presentationGroups, final ImmutableList<String> domainsOfInfluence) {

		final Map<String, String> voteDomainsOfInfluence = configuration.getContest().getVoteInformation().stream()
				.collect(Collectors.toMap(voteInformation -> voteInformation.getVote().getVoteIdentification(),
						voteInformation -> voteInformation.getVote().getDomainOfInfluence()));

		final Map<String, String> electionGroupDomainsOfInfluence = configuration.getContest().getElectionGroup().stream()
				.collect(Collectors.toMap(ElectionGroupType::getElectionGroupIdentification, ElectionGroupType::getDomainOfInfluence));

		final List<PresentationGroupType> inScopePresentationGroups = presentationGroups.getPresentationGroup().stream()
				.filter(presentationGroupType -> isPresentationGroupInScope(presentationGroupType, domainsOfInfluence,
						voteDomainsOfInfluence, electionGroupDomainsOfInfluence))
				.sorted(Comparator.comparingInt(PresentationGroupType::getPosition))
				.toList();

		return IntStream.range(0, inScopePresentationGroups.size())
				.boxed()
				.collect(Collectors.toMap(index -> inScopePresentationGroups.get(index).getPresentationGroupIdentification(), index -> index + 1));
	}

	/**
	 * Determines whether a presentation group is in scope for the given domains of influence, i.e. whether it contains at least one vote or election
	 * group whose domain of influence is amongst {@code domainsOfInfluence}.
	 *
	 * @param presentationGroupType           the presentation group to check.
	 * @param domainsOfInfluence              the domains of influence of the verification card set.
	 * @param voteDomainsOfInfluence          a map from vote identification to its domain of influence.
	 * @param electionGroupDomainsOfInfluence a map from election group identification to its domain of influence.
	 * @return {@code true} if the presentation group contains at least one vote or election group within {@code domainsOfInfluence}, {@code false}
	 * otherwise.
	 */
	private static boolean isPresentationGroupInScope(final PresentationGroupType presentationGroupType,
			final ImmutableList<String> domainsOfInfluence, final Map<String, String> voteDomainsOfInfluence,
			final Map<String, String> electionGroupDomainsOfInfluence) {

		final boolean hasVoteInScope =
				Stream.ofNullable(presentationGroupType.getVotes())
						.flatMap(vote -> vote.getVote().stream())
						.map(PresentationGroupVoteType::getVoteIdentification)
						.anyMatch(voteIdentification -> domainsOfInfluence.contains(voteDomainsOfInfluence.get(voteIdentification)));

		final boolean hasElectionGroupInScope =
				Stream.ofNullable(presentationGroupType.getElectionGroups())
						.flatMap(electionGroup -> electionGroup.getElectionGroup().stream())
						.map(PresentationGroupElectionGroupType::getElectionGroupIdentification)
						.anyMatch(electionGroupIdentification ->
								domainsOfInfluence.contains(electionGroupDomainsOfInfluence.get(electionGroupIdentification)));

		return hasVoteInScope || hasElectionGroupInScope;
	}

	private static Stream<PartialPrimesMappingTableEntry> createVoteEntries(final VoteType voteType,
			final Map<String, AbstentionGroup> abstentionGroups) {

		final String voteIdentification = voteType.getVoteIdentification();

		return voteType.getBallot().stream()
				.sorted(Comparator.comparingInt(BallotType::getBallotPosition))
				.flatMap(ballot -> {
					if (Objects.nonNull(ballot.getStandardBallot())) {
						final StandardBallotType standardBallot = ballot.getStandardBallot();
						return createStandardBallotEntries(voteIdentification, standardBallot, abstentionGroups);
					} else {
						final VariantBallotType variantBallot = ballot.getVariantBallot();
						return createVariantBallotEntries(voteIdentification, variantBallot, abstentionGroups);
					}
				});
	}

	private static Stream<PartialPrimesMappingTableEntry> createElectionGroupEntries(final ElectionGroupType electionGroupType,
			final Map<String, AbstentionGroup> abstentionGroups) {

		return electionGroupType.getElectionInformation().stream()
				.sorted(Comparator.comparingInt(e -> e.getElection().getElectionPosition()))
				.flatMap(electionInformation -> {
					final ElectionType election = electionInformation.getElection();
					final String electionIdentification = election.getElectionIdentification();
					final int numberOfMandates = election.getNumberOfMandates();

					// For election, first lists, then candidates, then empty positions and then write-in candidates.
					if (electionInformation.getList().isEmpty()) {
						return Streams.concat(
								// For election without lists, sort by candidate positions.
								createCandidatesEntries(electionInformation, true),
								createEmptyPositionsEntries(electionInformation),
								createWriteInPositionsEntries(electionInformation),
								createAbstentionPositionEntries(electionIdentification, getCandidateCorrectnessInformation(electionIdentification),
										numberOfMandates, abstentionGroups)
						);
					} else {
						return Streams.concat(
								createListsEntries(electionInformation),
								createEmptyListEntries(electionInformation),
								createAbstentionPositionEntry(electionIdentification, getListCorrectnessInformation(electionIdentification),
										abstentionGroups),
								// For election with list, position is null so do not sort.
								createCandidatesEntries(electionInformation, false),
								createEmptyPositionsEntries(electionInformation),
								createWriteInPositionsEntries(electionInformation),
								createAbstentionPositionEntries(electionIdentification, getCandidateCorrectnessInformation(electionIdentification),
										numberOfMandates, abstentionGroups)
						);
					}
				});
	}

	private static Stream<PartialPrimesMappingTableEntry> createStandardBallotEntries(final String voteIdentification,
			final StandardBallotType standardBallotType, final Map<String, AbstentionGroup> abstentionGroups) {

		final StandardBallotTypeAdapter standardBallot = new StandardBallotTypeAdapter(standardBallotType);
		final String questionIdentifier = standardBallot.getQuestionIdentification();
		final ImmutableList<BallotQuestionInfo> ballotQuestionInfo = standardBallot.getBallotQuestionInfo();

		final Stream<PartialPrimesMappingTableEntry> answerEntries = standardBallot.getAnswer().stream()
				.map(answer -> {
					final SemanticInformation semanticInformation = getAnswerSemanticInformation(answer.isBlankAnswer(), ballotQuestionInfo,
							BallotQuestionInfo::getBallotQuestion, answer.getAnswerInfo(), AnswerInformationType::getAnswer);

					final ActualVotingOption actualVotingOption = getAnswerActualVotingOption(questionIdentifier, answer.getAnswerIdentification());

					final CorrectnessInformation correctnessInformation = getAnswerCorrectnessInformation(questionIdentifier);

					return new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation);
				});

		return Stream.concat(
				answerEntries,
				createAbstentionPositionEntry(voteIdentification, getAnswerCorrectnessInformation(questionIdentifier), abstentionGroups)
		);
	}

	private static Stream<PartialPrimesMappingTableEntry> createVariantBallotEntries(final String voteIdentification,
			final VariantBallotType variantBallot, final Map<String, AbstentionGroup> abstentionGroups) {

		return Stream.concat(
						variantBallot.getStandardQuestion().stream().map(StandardQuestionTypeAdapter::new),
						variantBallot.getTieBreakQuestion().stream().map(TieBreakQuestionTypeAdapter::new)
				)
				.sorted(Comparator.comparingInt(QuestionType::getQuestionPosition))
				.flatMap(question -> {
					final String questionIdentifier = question.getQuestionIdentification();
					final ImmutableList<BallotQuestionInfo> ballotQuestionInfo = question.getBallotQuestionInfo();

					final Stream<PartialPrimesMappingTableEntry> answerEntries = question.getAnswer().stream()
							.map(answer -> {
								final ActualVotingOption actualVotingOption = getAnswerActualVotingOption(questionIdentifier,
										answer.getAnswerIdentification());

								final SemanticInformation semanticInformation = getAnswerSemanticInformation(answer.isBlankAnswer(),
										ballotQuestionInfo, BallotQuestionInfo::getBallotQuestion, answer.getAnswerInfo(),
										AnswerInformationType::getAnswer);

								final CorrectnessInformation correctnessInformation = getAnswerCorrectnessInformation(questionIdentifier);

								return new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation);
							});

					return Stream.concat(answerEntries,
							createAbstentionPositionEntry(voteIdentification, getAnswerCorrectnessInformation(questionIdentifier), abstentionGroups));
				});
	}

	private static Stream<PartialPrimesMappingTableEntry> createAbstentionPositionEntry(final String identification,
			final CorrectnessInformation correctnessInformation, final Map<String, AbstentionGroup> abstentionGroups) {

		return createAbstentionPositionEntries(identification, correctnessInformation, 1, abstentionGroups);
	}

	private static Stream<PartialPrimesMappingTableEntry> createAbstentionPositionEntries(final String identification,
			final CorrectnessInformation correctnessInformation, final int numberOfPositions, final Map<String, AbstentionGroup> abstentionGroups) {

		return Optional.ofNullable(abstentionGroups.get(identification))
				.map(abstentionGroup -> {
					final String presentationGroupIdentification = abstentionGroup.presentationGroupIdentification();
					final int presentationGroupPosition = abstentionGroup.presentationGroupPosition();

					return IntStream.range(0, numberOfPositions)
							.mapToObj(_ -> {
								final AbstentionPositionType abstentionPositionType = abstentionGroup.abstentionPositions().pop();
								final String abstentionPositionIdentification = abstentionPositionType.getAbstentionPositionIdentification();
								final int abstentionPosition = abstentionPositionType.getPosition();

								final SemanticInformation semanticInformation =
										getAbstentionPositionSemanticInformation(presentationGroupPosition, abstentionPosition);

								final ActualVotingOption actualVotingOption =
										getAbstentionPositionActualVotingOption(presentationGroupIdentification, abstentionPositionIdentification);

								return new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation);
							});

				})
				.orElseGet(Stream::empty);
	}

	record AbstentionGroup(String presentationGroupIdentification, int presentationGroupPosition,
	                       Deque<AbstentionPositionType> abstentionPositions) {}

	private static Stream<PartialPrimesMappingTableEntry> createCandidatesEntries(final ElectionInformationType electionInformation,
			final boolean sortCandidates) {

		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();
		final int candidateAccumulation = election.getCandidateAccumulation().intValueExact();

		final Stream<CandidateType> candidates;
		if (sortCandidates) {
			candidates = electionInformation.getCandidate().stream()
					.sorted(Comparator.comparingInt(CandidateType::getPosition));
		} else {
			candidates = electionInformation.getCandidate().stream();
		}

		return candidates
				.flatMap(candidate -> {
					final String candidateIdentifier = candidate.getCandidateIdentification();

					final SemanticInformation semanticInformation = getCandidateSemanticInformation(candidate.getFamilyName(),
							candidate.getCallName(),
							Objects.nonNull(candidate.getDateOfBirth()) ?
									candidate.getDateOfBirth().toXMLFormat() :
									candidate.getYearOfBirth().toXMLFormat());

					final CorrectnessInformation correctnessInformation = getCandidateCorrectnessInformation(electionIdentifier);

					return IntStream.range(0, candidateAccumulation)
							.mapToObj(i -> {
								final ActualVotingOption actualVotingOption = getCandidateActualVotingOption(electionIdentifier, candidateIdentifier,
										i);

								return new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation);
							});
				});
	}

	private static Stream<PartialPrimesMappingTableEntry> createListsEntries(final ElectionInformationType electionInformation) {
		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();

		return electionInformation.getList().stream()
				.sorted(Comparator.comparingInt(ListType::getListOrderOfPrecedence))
				.map(list -> {
					final ActualVotingOption actualVotingOption = getListActualVotingOption(electionIdentifier, list.getListIdentification());

					final ImmutableList<ListDescriptionInfo> listDescriptionInfo = list.getListDescription().getListDescriptionInfo().stream()
							.sorted(Comparator.comparing(ListDescriptionInfo::getLanguage))
							.collect(toImmutableList());
					final SemanticInformation semanticInformation = getListSemanticInformation(false, listDescriptionInfo,
							ListDescriptionInfo::getListDescription);

					final CorrectnessInformation correctnessInformation = getListCorrectnessInformation(electionIdentifier);

					return new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation);
				});
	}

	private static Stream<PartialPrimesMappingTableEntry> createEmptyListEntries(final ElectionInformationType electionInformation) {
		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();
		final EmptyListType emptyList = electionInformation.getEmptyList();

		final ActualVotingOption actualVotingOption = getListActualVotingOption(electionIdentifier, emptyList.getListIdentification());

		final ImmutableList<ListDescriptionInfo> listDescriptionInfo = emptyList.getListDescription().getListDescriptionInfo().stream()
				.sorted(Comparator.comparing(ListDescriptionInfo::getLanguage))
				.collect(toImmutableList());
		final SemanticInformation semanticInformation = getListSemanticInformation(true, listDescriptionInfo,
				ListDescriptionInfo::getListDescription);

		final CorrectnessInformation correctnessInformation = getListCorrectnessInformation(electionIdentifier);

		return Stream.of(new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation));
	}

	private static Stream<PartialPrimesMappingTableEntry> createEmptyPositionsEntries(final ElectionInformationType electionInformation) {
		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();
		final EmptyListType emptyList = electionInformation.getEmptyList();

		return emptyList.getEmptyPosition().stream()
				.map(emptyPosition -> {
					final ActualVotingOption actualVotingOption = getBlankCandidatePositionActualVotingOption(electionIdentifier,
							emptyPosition.getEmptyPositionIdentification());

					final SemanticInformation semanticInformation = getBlankCandidatePositionSemanticInformation(emptyPosition.getPositionOnList());

					final CorrectnessInformation correctnessInformation = getBlankCandidatePositionCorrectnessInformation(electionIdentifier);

					return new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation);
				});
	}

	private static Stream<PartialPrimesMappingTableEntry> createWriteInPositionsEntries(final ElectionInformationType electionInformation) {
		final ElectionType election = electionInformation.getElection();
		final String electionIdentifier = election.getElectionIdentification();

		return electionInformation.getWriteInPosition().stream()
				.map(writeInPosition -> {
					final ActualVotingOption actualVotingOption = getWriteInPositionActualVotingOption(electionIdentifier,
							writeInPosition.getWriteInPositionIdentification());

					final SemanticInformation semanticInformation = getWriteInPositionSemanticInformation(writeInPosition.getPosition());

					final CorrectnessInformation correctnessInformation = getWriteInPositionCorrectnessInformation(electionIdentifier);

					return new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation);
				});
	}

}
