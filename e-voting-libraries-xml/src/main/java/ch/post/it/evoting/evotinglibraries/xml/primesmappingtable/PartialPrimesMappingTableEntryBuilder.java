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
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getAnswerSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getBlankCandidatePositionSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getCandidateSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getListSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getWriteInPositionSemanticInformation;

import java.util.Comparator;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PartialPrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType.BallotQuestionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListDescriptionInformationType.ListDescriptionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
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

		// First sort the votes and election groups together by their positions.
		return Stream.concat(
						configuration.getContest().getVoteInformation().stream()
								.filter(voteInformation -> domainsOfInfluence.contains(voteInformation.getVote().getDomainOfInfluence()))
								.map(voteInformation -> new VoteElectionGroup(voteInformation,
										voteInformation.getVote().getVotePosition())),
						configuration.getContest().getElectionGroupBallot().stream()
								.filter(electionGroupBallot -> domainsOfInfluence.contains(electionGroupBallot.getDomainOfInfluence()))
								.map(electionGroupBallot -> new VoteElectionGroup(electionGroupBallot,
										electionGroupBallot.getElectionGroupPosition()))
				)
				.sorted(Comparator.comparingInt(VoteElectionGroup::position))
				// Map each vote or election group to entries.
				.flatMap(voteElectionGroup -> {
					if (voteElectionGroup.voteOrElectionGroup() instanceof final VoteInformationType voteInformationType) {
						return createVoteEntries(voteInformationType.getVote());
					} else {
						return createElectionGroupEntries((ElectionGroupBallotType) voteElectionGroup.voteOrElectionGroup());
					}
				})
				.collect(toImmutableList());
	}

	private static Stream<PartialPrimesMappingTableEntry> createVoteEntries(final VoteType voteType) {
		return voteType.getBallot().stream()
				.sorted(Comparator.comparingInt(BallotType::getBallotPosition))
				.flatMap(ballot -> {
					if (ballot.getStandardBallot() != null) {
						final StandardBallotType standardBallot = ballot.getStandardBallot();
						return createStandardBallotEntries(standardBallot);
					} else {
						final VariantBallotType variantBallot = ballot.getVariantBallot();
						return createVariantBallotEntries(variantBallot);
					}
				});
	}

	private static Stream<PartialPrimesMappingTableEntry> createElectionGroupEntries(final ElectionGroupBallotType electionGroupBallotType) {
		return electionGroupBallotType.getElectionInformation().stream()
				.sorted(Comparator.comparingInt(e -> e.getElection().getElectionPosition()))
				.flatMap(electionInformation -> {
					// For election, first lists, then candidates, then empty positions and then write-in candidates.
					if (electionInformation.getList().isEmpty()) {
						return Streams.concat(
								// For election without lists, sort by candidate positions.
								createCandidatesEntries(electionInformation, true),
								createEmptyPositionsEntries(electionInformation),
								createWriteInPositionsEntries(electionInformation)
						);
					} else {
						return Streams.concat(
								createListsEntries(electionInformation),
								createEmptyListEntries(electionInformation),
								// For election with list, position is null so do not sort.
								createCandidatesEntries(electionInformation, false),
								createEmptyPositionsEntries(electionInformation),
								createWriteInPositionsEntries(electionInformation)
						);
					}
				});
	}

	private static Stream<PartialPrimesMappingTableEntry> createStandardBallotEntries(final StandardBallotType standardBallotType) {
		final StandardBallotTypeAdapter standardBallot = new StandardBallotTypeAdapter(standardBallotType);
		final String questionIdentifier = standardBallot.getQuestionIdentification();
		final ImmutableList<BallotQuestionInfo> ballotQuestionInfo = standardBallot.getBallotQuestionInfo();

		return standardBallot.getAnswer().stream()
				.map(answer -> {
					final SemanticInformation semanticInformation = getAnswerSemanticInformation(answer.isBlankAnswer(), ballotQuestionInfo,
							BallotQuestionInfo::getBallotQuestion, answer.getAnswerInfo(), AnswerInformationType::getAnswer);

					final ActualVotingOption actualVotingOption = getAnswerActualVotingOption(questionIdentifier, answer.getAnswerIdentification());

					final CorrectnessInformation correctnessInformation = getAnswerCorrectnessInformation(questionIdentifier);

					return new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation);
				});
	}

	private static Stream<PartialPrimesMappingTableEntry> createVariantBallotEntries(final VariantBallotType variantBallot) {
		return Stream.concat(
						variantBallot.getStandardQuestion().stream().map(StandardQuestionTypeAdapter::new),
						variantBallot.getTieBreakQuestion().stream().map(TieBreakQuestionTypeAdapter::new)
				)
				.sorted(Comparator.comparingInt(QuestionType::getQuestionPosition))
				.flatMap(question -> {
					final String questionIdentifier = question.getQuestionIdentification();
					final ImmutableList<BallotQuestionInfo> ballotQuestionInfo = question.getBallotQuestionInfo();

					return question.getAnswer().stream()
							.map(answer -> {
								final ActualVotingOption actualVotingOption = getAnswerActualVotingOption(questionIdentifier,
										answer.getAnswerIdentification());

								final SemanticInformation semanticInformation = getAnswerSemanticInformation(answer.isBlankAnswer(),
										ballotQuestionInfo,
										BallotQuestionInfo::getBallotQuestion, answer.getAnswerInfo(), AnswerInformationType::getAnswer);

								final CorrectnessInformation correctnessInformation = getAnswerCorrectnessInformation(questionIdentifier);

								return new PartialPrimesMappingTableEntry(actualVotingOption, semanticInformation, correctnessInformation);
							});
				});
	}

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
							candidate.getDateOfBirth() != null ? candidate.getDateOfBirth().toXMLFormat() : candidate.getYearOfBirth().toXMLFormat());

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
