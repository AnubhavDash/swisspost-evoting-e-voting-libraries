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
package ch.post.it.evoting.evotinglibraries.xml;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AbstentionPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AbstentionPositionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationObjectType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CountingCircleType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.DomainOfInfluenceType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EligibilityType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListUnionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupVoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupVotesType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.RegisterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.WriteInPositionType;

public class ConfigurationIdentifierValidator {

	private ConfigurationIdentifierValidator() {
		//Intentionally left blank.
	}

	/**
	 * The identifiers of the configuration XML must be globally unique, with exactly 5 exceptions:
	 * <ol>
	 *     <li>{@code electionGroupIdentification}/{@code electionIdentification}: an election group that contains exactly one election is allowed to
	 *     reuse its {@code electionGroupIdentification} as the {@code electionIdentification} of that single election.</li>
	 *     <li>{@code candidateIdentification}: the same explicit candidate is allowed to appear with the same {@code candidateIdentification} in both the
	 *     primary and the secondary election of an election group.</li>
	 *     <li>{@code candidateListIdentification}: a candidate accumulated several times on the same list is allowed to share the same
	 *     {@code candidateListIdentification} across its positions on that list.</li>
	 *     <li>{@code domainOfInfluenceIdentification}: the same domain of influence is allowed to appear with the same {@code domainOfInfluenceIdentification} in different authorizations.</li>
	 *     <li>{@code countingCircleIdentification}: the same counting circle is allowed to appear with the same {@code countingCircleIdentification} in all authorizations.</li>
	 * </ol>
	 * <p>
	 * All other identifiers of the {@link Configuration} must be strictly globally unique. Some of these are already partially enforced by the XSD uniqueness
	 * constraints ({@value ch.post.it.evoting.evotinglibraries.xml.XsdConstants#CANTON_CONFIG_XSD}).
	 *
	 * @param configuration the configuration XML to validate. Must be non-null.
	 * @throws IllegalArgumentException if the identifiers are not unique, taking into account the exceptions.
	 */
	public static void validateUniqueIdentifiers(final Configuration configuration) {
		checkNotNull(configuration);

		final Set<String> seen = new HashSet<>();
		final List<String> duplicateIdentifiers = getIdentifiers(configuration)
				.filter(identifier -> !seen.add(identifier))
				.distinct()
				.toList();
		checkArgument(duplicateIdentifiers.isEmpty(), """
						The Configuration contains invalid duplicate identifiers.
						The identifiers of the Configuration must be globally unique. These are the only exceptions:
						\t1. electionGroupIdentification/electionIdentification: election groups that contain exactly one election.
						\t2. candidateIdentification: same explicit candidates in primary/secondary elections.
						\t3. candidateListIdentification: accumulated candidates in a same list.
						\t4. domainOfInfluenceIdentification: same domain of influence in different authorizations.
						\t5. countingCircleIdentification: same counting circle in authorizations.
						The duplicate identifiers are:  %s.
						""",
				duplicateIdentifiers);
	}

	/**
	 * @return all identifiers of the configuration XML that must be globally unique. The duplicate identifiers for the exceptions are removed from
	 * the resulting {@link Stream}.
	 */
	private static Stream<String> getIdentifiers(final Configuration configuration) {
		return Stream.of(
				getContestIdentifiers(configuration.getContest()),
				getAuthorizationsIdentifiers(configuration.getAuthorizations()),
				getRegisterIdentifiers(configuration.getRegister())
		).flatMap(Function.identity());
	}

	private static Stream<String> getContestIdentifiers(final ContestType contestType) {
		return Stream.of(
				Stream.of(contestType.getContestIdentification()),
				Stream.of(contestType.getElectoralBoard().getElectoralBoardIdentification()),
				getElectionGroupIdentifiers(contestType.getElectionGroup()),
				getVoteInformationIdentifiers(contestType.getVoteInformation()),
				getPresentationGroupIdentifiers(contestType.getPresentationGroups().getPresentationGroup())
		).flatMap(Function.identity());
	}

	private static Stream<String> getElectionGroupIdentifiers(final List<ElectionGroupType> electionGroup) {
		return electionGroup.stream()
				.flatMap(electionGroupType -> Stream.of(
						Stream.of(electionGroupType.getElectionGroupIdentification()),
						getElectionIdentifiers(electionGroupType),
						getCandidateIdentifiers(electionGroupType.getElectionInformation()),
						getElectionInformationIdentifiers(electionGroupType.getElectionInformation())
				)).flatMap(Function.identity());
	}

	/**
	 * Ignore duplicate identifier {@code electionIdentification} of any election group that has exactly one election where the
	 * {@code electionIdentification} equals the {@code electionGroupIdentification}.
	 */
	private static Stream<String> getElectionIdentifiers(final ElectionGroupType electionGroupType) {
		final List<ElectionInformationType> electionInformation = electionGroupType.getElectionInformation();
		final boolean singleElection = electionInformation.size() == 1;

		return electionInformation.stream()
				.map(ElectionInformationType::getElection)
				.map(ElectionType::getElectionIdentification)
				.filter(electionIdentification ->
						!(singleElection && electionIdentification.equals(electionGroupType.getElectionGroupIdentification())));
	}

	/**
	 * Ignore duplicate identifier {@code candidateIdentification} of any candidate that appears once in the primary and once in the secondary
	 * election of an election group. A candidate repeated within a single election of the group is not ignored and is still reported as a duplicate.
	 */
	private static Stream<String> getCandidateIdentifiers(final List<ElectionInformationType> electionInformation) {
		if (electionInformation.size() == 1) {
			return electionInformation.stream()
					.map(ElectionInformationType::getCandidate)
					.flatMap(List::stream)
					.map(CandidateType::getCandidateIdentification);
		}

		final List<String> candidateIdentifications = electionInformation.getFirst().getCandidate().stream()
				.map(CandidateType::getCandidateIdentification)
				.toList();

		final List<String> explicitCandidateIdentifications = electionInformation.getFirst().getCandidate().stream()
				.filter(candidate -> candidate.getEligibility() == EligibilityType.EXPLICIT)
				.map(CandidateType::getCandidateIdentification)
				.toList();

		final Stream<String> otherElectionsCandidateIdentifications = electionInformation.subList(1, electionInformation.size()).stream()
				.map(electionInformationType -> {
					final List<String> modifiedCandidateIdentifications = new ArrayList<>(electionInformationType.getCandidate().stream()
							.map(CandidateType::getCandidateIdentification)
							.toList());

					explicitCandidateIdentifications.stream().distinct().forEach(modifiedCandidateIdentifications::remove);

					return modifiedCandidateIdentifications;
				}).flatMap(List::stream);

		return Stream.of(candidateIdentifications.stream(), otherElectionsCandidateIdentifications).flatMap(Function.identity());
	}

	private static Stream<String> getElectionInformationIdentifiers(final List<ElectionInformationType> electionInformation) {
		return electionInformation.stream()
				.flatMap(electionInformationType -> Stream.of(
						getListIdentifiers(electionInformationType.getList(), electionInformationType.getElection().getCandidateAccumulation()),
						Stream.of(electionInformationType.getEmptyList().getListIdentification()),
						electionInformationType.getEmptyList().getEmptyPosition().stream().map(EmptyPositionType::getEmptyPositionIdentification),
						electionInformationType.getWriteInPosition().stream().map(WriteInPositionType::getWriteInPositionIdentification),
						electionInformationType.getListUnion().stream().map(ListUnionType::getListUnionIdentification)
				)).flatMap(Function.identity());
	}

	private static Stream<String> getListIdentifiers(final List<ListType> list, final BigInteger candidateAccumulation) {
		return list.stream()
				.flatMap(listType -> Stream.of(
						Stream.of(listType.getListIdentification()),
						getCandidateListIdentifications(listType.getCandidatePosition(), candidateAccumulation)
				)).flatMap(Function.identity());
	}

	/**
	 * Ignore duplicate identifier {@code candidateListIdentification} of candidate positions on the same list if the election allows accumulation and
	 * the positions represent the same candidate. The candidate positions sharing a {@code candidateListIdentification} within an election that does
	 * not allow accumulation are not ignored and are still reported as a duplicate.
	 */
	private static Stream<String> getCandidateListIdentifications(final List<CandidatePositionType> candidatePositions,
			final BigInteger candidateAccumulation) {
		return candidateAccumulation.compareTo(BigInteger.ONE) > 0 ?
				candidatePositions.stream()
						.collect(Collectors.groupingBy(CandidatePositionType::getCandidateListIdentification))
						.values()
						.stream()
						.flatMap(candidatePositionsWithSameListIdentification ->
								candidatePositionsWithSameListIdentification.stream()
										// Only ignore duplicates if the same candidate list identification corresponds to the same candidate.
										.collect(Collectors.groupingBy(CandidatePositionType::getCandidateIdentification))
										.values()
										.stream()
										.map(List::getFirst)
										.map(CandidatePositionType::getCandidateListIdentification)
						)
				: candidatePositions.stream().map(CandidatePositionType::getCandidateListIdentification);
	}

	private static Stream<String> getVoteInformationIdentifiers(final List<VoteInformationType> voteInformation) {
		return voteInformation.stream()
				.flatMap(voteInformationType -> Stream.of(
						Stream.of(voteInformationType.getVote().getVoteIdentification()),
						getBallotIdentifiers(voteInformationType.getVote().getBallot())
				)).flatMap(Function.identity());
	}

	private static Stream<String> getBallotIdentifiers(final List<BallotType> ballot) {
		return ballot.stream()
				.flatMap(ballotType -> Stream.of(
						Stream.of(ballotType.getBallotIdentification()),
						getStandardBallotIdentifiers(ballotType.getStandardBallot()),
						getVariantBallotIdentifiers(ballotType.getVariantBallot())
				)).flatMap(Function.identity());
	}

	private static Stream<String> getStandardBallotIdentifiers(final StandardBallotType standardBallotType) {
		return standardBallotType == null ? Stream.of() :
				Stream.concat(
						Stream.of(standardBallotType.getQuestionIdentification()),
						standardBallotType.getAnswer().stream().map(StandardAnswerType::getAnswerIdentification)
				);
	}

	private static Stream<String> getVariantBallotIdentifiers(final VariantBallotType variantBallotType) {
		return variantBallotType == null ? Stream.of() :
				Stream.concat(
						getStandardQuestionIdentifiers(variantBallotType.getStandardQuestion()),
						getTieBreakQuestionIdentifiers(variantBallotType.getTieBreakQuestion())
				);
	}

	private static Stream<String> getStandardQuestionIdentifiers(final List<StandardQuestionType> standardQuestion) {
		return standardQuestion.stream()
				.flatMap(standardQuestionType -> Stream.of(
						Stream.of(standardQuestionType.getQuestionIdentification()),
						standardQuestionType.getAnswer().stream().map(StandardAnswerType::getAnswerIdentification)
				)).flatMap(Function.identity());
	}

	private static Stream<String> getTieBreakQuestionIdentifiers(final List<TieBreakQuestionType> tieBreakQuestion) {
		return tieBreakQuestion.stream()
				.flatMap(tieBreakQuestionType -> Stream.of(
						Stream.of(tieBreakQuestionType.getQuestionIdentification()),
						tieBreakQuestionType.getAnswer().stream().map(TiebreakAnswerType::getAnswerIdentification)
				)).flatMap(Function.identity());
	}

	private static Stream<String> getPresentationGroupIdentifiers(final List<PresentationGroupType> presentationGroup) {
		return presentationGroup.stream()
				.flatMap(presentationGroupType -> Stream.of(
						Stream.of(presentationGroupType.getPresentationGroupIdentification()),
						getElectionGroupsAbstentionPositionIdentifiers(presentationGroupType.getElectionGroups()),
						getVotesAbstentionPositionIdentifiers(presentationGroupType.getVotes())
				)).flatMap(Function.identity());
	}

	private static Stream<String> getElectionGroupsAbstentionPositionIdentifiers(
			final PresentationGroupElectionGroupsType presentationGroupElectionGroupsType) {
		return presentationGroupElectionGroupsType == null ? Stream.of() :
				presentationGroupElectionGroupsType.getElectionGroup()
						.stream()
						.map(PresentationGroupElectionGroupType::getElections)
						.flatMap(List::stream)
						.map(PresentationGroupElectionsType::getElection)
						.flatMap(List::stream)
						.map(PresentationGroupElectionType::getAbstentionPositions)
						.flatMap(ConfigurationIdentifierValidator::getAbstentionPositionIdentifiers);
	}

	private static Stream<String> getVotesAbstentionPositionIdentifiers(final PresentationGroupVotesType presentationGroupVotesType) {
		return presentationGroupVotesType == null ? Stream.of() :
				presentationGroupVotesType.getVote().stream()
						.map(PresentationGroupVoteType::getAbstentionPositions)
						.flatMap(ConfigurationIdentifierValidator::getAbstentionPositionIdentifiers);
	}

	private static Stream<String> getAbstentionPositionIdentifiers(final AbstentionPositionsType abstentionPositionsType) {
		return abstentionPositionsType == null ? Stream.of() :
				abstentionPositionsType.getAbstentionPosition()
						.stream()
						.map(AbstentionPositionType::getAbstentionPositionIdentification);
	}

	private static Stream<String> getAuthorizationsIdentifiers(final AuthorizationsType authorizationsType) {
		return Stream.of(
				authorizationsType.getAuthorization().stream().map(AuthorizationType::getAuthorizationIdentification),
				getDomainOfInfluenceIdentifiers(authorizationsType),
				getCountingCircleIdentifiers(authorizationsType)
		).flatMap(Function.identity());
	}

	/**
	 * Ignore duplicate identifier {@code domainOfInfluenceIdentification} of authorization objects across different authorizations. The candidate
	 * authorization objects sharing a {@code domainOfInfluenceIdentification} within the same authorization are not ignored and are still reported as
	 * a duplicate.
	 */
	private static Stream<String> getDomainOfInfluenceIdentifiers(final AuthorizationsType authorizationsType) {
		final Set<String> seenAcrossAuthorizations = new HashSet<>();
		return authorizationsType.getAuthorization().stream()
				.flatMap(authorizationType -> {
					final Set<String> seenInAuthorization = new HashSet<>();
					return authorizationType.getAuthorizationObject().stream()
							.map(AuthorizationObjectType::getDomainOfInfluence)
							.map(DomainOfInfluenceType::getDomainOfInfluenceIdentification)
							.filter(domainOfInfluenceIdentification -> !seenInAuthorization.add(domainOfInfluenceIdentification)
									|| seenAcrossAuthorizations.add(domainOfInfluenceIdentification));
				});
	}

	/**
	 * Ignore duplicate identifier {@code countingCircleIdentification} of authorization objects on all authorizations.
	 */
	private static Stream<String> getCountingCircleIdentifiers(final AuthorizationsType authorizationsType) {
		return authorizationsType.getAuthorization().stream()
				.map(AuthorizationType::getAuthorizationObject)
				.flatMap(List::stream)
				.map(AuthorizationObjectType::getCountingCircle)
				.map(CountingCircleType::getCountingCircleIdentification)
				.distinct();
	}

	private static Stream<String> getRegisterIdentifiers(final RegisterType registerType) {
		return registerType.getVoter()
				.stream()
				.map(VoterType::getVoterIdentification);
	}
}
