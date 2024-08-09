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
package ch.post.it.evoting.evotinglibraries.xml.mapper;

import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.ACTUAL_VOTING_OPTION_SPLIT_REGEX;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.MoreCollectors;
import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.ActualVotingOptionsValidation;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.WriteInCandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotBoxType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotVoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.CountingCircleType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.DomainOfInfluenceType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.Results;

/**
 * Maps to {@link Results}.
 */
public final class ResultDeliveryMapper {

	private static final Logger LOGGER = LoggerFactory.getLogger(ResultDeliveryMapper.class);

	private static final String UNDECODABLE_WRITE_IN = "UndecodableWriteIn";

	private ResultDeliveryMapper() {
		// static usage only.
	}

	/**
	 * Returns the tally component decrypt output.
	 *
	 * @param configuration                                    the configuration of the event.
	 * @param authorizationNameToTallyComponentVotesPayloadMap a map with the authorization name as key, and the related tally component votes payload
	 *                                                         as value.
	 * @return the results built with the inputs.
	 * @throws NullPointerException     if any input is null.
	 * @throws IllegalArgumentException if the input map contains a non-existing entry of the configuration of the event.
	 */
	public static Results toResults(final Configuration configuration,
			final Map<String, TallyComponentVotesPayload> authorizationNameToTallyComponentVotesPayloadMap) {

		checkNotNull(configuration);
		checkNotNull(authorizationNameToTallyComponentVotesPayloadMap);

		final List<String> allAuthorizationNames = configuration.getAuthorizations().getAuthorization().stream().parallel()
				.map(AuthorizationType::getAuthorizationName)
				.toList();

		checkArgument(authorizationNameToTallyComponentVotesPayloadMap.entrySet().stream().parallel()
						.allMatch(entry -> allAuthorizationNames.contains(entry.getKey())),
				"There must be an existing matching authorization in the configuration for each tally component votes payload.");

		final ContestType contest = configuration.getContest();
		final String contestIdentification = contest.getContestIdentification();
		final int castBallots = authorizationNameToTallyComponentVotesPayloadMap.values().stream()
				.parallel()
				.map(TallyComponentVotesPayload::getVotes)
				.mapToInt(List::size)
				.reduce(0, Math::addExact);

		record AuthorizationToTallyComponentVotesPayloadTuple(AuthorizationType authorizationType,
															  TallyComponentVotesPayload tallyComponentVotesPayload) {
		}

		final List<BallotBoxType> ballotBoxes = authorizationNameToTallyComponentVotesPayloadMap.entrySet().stream().parallel()
				.sorted(Map.Entry.comparingByKey())
				.map(entry -> new AuthorizationToTallyComponentVotesPayloadTuple(
						configuration.getAuthorizations().getAuthorization().stream().parallel()
								.filter(authorizationType -> authorizationType.getAuthorizationName().equals(entry.getKey()))
								.collect(MoreCollectors.onlyElement()), entry.getValue()))
				.map(authorizationToTallyComponentVotesPayloadTuple -> toBallotBoxType(
						authorizationToTallyComponentVotesPayloadTuple.authorizationType(), contest,
						authorizationToTallyComponentVotesPayloadTuple.tallyComponentVotesPayload()))
				.toList();

		final Results results = new Results();
		results.setContestIdentification(contestIdentification);
		results.getBallotsBox().addAll(ballotBoxes);
		results.setCastBallots(BigInteger.valueOf(castBallots));

		return results;
	}

	private static BallotBoxType toBallotBoxType(final AuthorizationType authorizationType, final ContestType contestType,
			final TallyComponentVotesPayload tallyComponentVotesPayload) {

		final String ballotBoxIdentification = authorizationType.getAuthorizationIdentification();

		final Map<String, List<String>> countingCircleIdToDomainOfInfluenceIdsMap = authorizationType.getAuthorizationObject().stream()
				.collect(Collectors.groupingBy(
						authorizationObjectType -> authorizationObjectType.getCountingCircle().getCountingCircleIdentification(),
						Collectors.mapping(
								authorizationObjectType -> authorizationObjectType.getDomainOfInfluence().getDomainOfInfluenceIdentification(),
								Collectors.toList())));

		final List<CountingCircleType> countingCircles = countingCircleIdToDomainOfInfluenceIdsMap.entrySet().stream()
				.map(entry -> {

					final String countingCircleIdentification = entry.getKey();
					final List<DomainOfInfluenceType> domainsOfInfluence = entry.getValue().stream()
							.map(domainOfInfluenceId -> {
								final DomainOfInfluenceType domainOfInfluenceType = new DomainOfInfluenceType();
								domainOfInfluenceType.setDomainOfInfluenceIdentification(domainOfInfluenceId);
								domainOfInfluenceType.getVote().addAll(getVoteTypes(domainOfInfluenceId, contestType));
								domainOfInfluenceType.getElectionGroup().addAll(getElectionGroupTypes(domainOfInfluenceId, contestType));
								return domainOfInfluenceType;
							}).toList();

					final CountingCircleType countingCircleType = new CountingCircleType();
					countingCircleType.setCountingCircleIdentification(countingCircleIdentification);
					countingCircleType.getDomainOfInfluence().addAll(domainsOfInfluence);
					return countingCircleType;
				}).toList();

		final BallotBoxType ballotBoxType = new BallotBoxType();
		ballotBoxType.setBallotBoxIdentification(ballotBoxIdentification);
		ballotBoxType.getCountingCircle().addAll(countingCircles);

		IntStream.range(0, tallyComponentVotesPayload.getActualSelectedVotingOptions().size())
				.forEach(i -> updateBallotTypeWithSelectedVotingOptions(
						contestType,
						ballotBoxType,
						tallyComponentVotesPayload.getActualSelectedVotingOptions().get(i),
						tallyComponentVotesPayload.getDecodedWriteInVotes().get(i)));

		return ballotBoxType;
	}

	private static List<ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.VoteType> getVoteTypes(final String domainOfInfluenceId,
			final ContestType contestType) {
		return contestType.getVoteInformation().stream().parallel()
				.map(VoteInformationType::getVote)
				.filter(voteType -> voteType.getDomainOfInfluence().equals(domainOfInfluenceId))
				.map(VoteType::getVoteIdentification)
				.map(voteId -> {
					final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.VoteType voteType = new ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.VoteType();
					voteType.setVoteIdentification(voteId);
					return voteType;
				}).toList();
	}

	private static List<ElectionGroupType> getElectionGroupTypes(final String domainOfInfluenceId, final ContestType contestType) {
		return contestType.getElectionGroupBallot().stream().parallel()
				.filter(electionGroupBallotType -> electionGroupBallotType.getDomainOfInfluence().equals(domainOfInfluenceId))
				.map(electionGroupBallotType -> new ElectionGroupType()
						.withElectionGroupIdentification(electionGroupBallotType.getElectionGroupIdentification()))
				.toList();
	}

	private static void updateBallotTypeWithSelectedVotingOptions(final ContestType contestType, final BallotBoxType ballotBoxType,
			final ImmutableList<String> listOfActualSelectedVotingOptionsPerVoter, final ImmutableList<String> listOfDecodedWriteInsPerVoter) {

		final Map<IdentificationIds, BallotVoteType> ballotVoteTypes = new HashMap<>();
		final Map<IdentificationIds, BallotElectionGroupType> ballotElectionGroupTypes = new HashMap<>();

		final List<String> domainOfInfluencesOfBallotBox = ballotBoxType.getCountingCircle().stream().parallel()
				.map(CountingCircleType::getDomainOfInfluence)
				.flatMap(Collection::stream)
				.map(DomainOfInfluenceType::getDomainOfInfluenceIdentification)
				.toList();

		int currentWriteInIndex = 0;
		for (final String actualSelectedVotingOption : listOfActualSelectedVotingOptionsPerVoter) {
			ActualVotingOptionsValidation.validate(actualSelectedVotingOption);
			final String[] identifications = actualSelectedVotingOption.split(ACTUAL_VOTING_OPTION_SPLIT_REGEX);

			final String generalIdentification = identifications[0];
			final String answerIdentification = identifications[1];
			final AnswerAdditionalInformation answerAdditionalInformation = getAnswerAdditionalInformation(contestType, domainOfInfluencesOfBallotBox,
					generalIdentification, answerIdentification);

			switch (answerAdditionalInformation.type) {
			case VOTE_IDENTIFICATION -> {
				BallotVoteType ballotVoteType = ballotVoteTypes.get(answerAdditionalInformation.identificationIds());
				if (ballotVoteType == null) {
					ballotVoteType = new BallotVoteType();
					ballotVoteTypes.put(answerAdditionalInformation.identificationIds(), ballotVoteType);
				}
				ballotVoteType.getChosenAnswerIdentification().add(answerIdentification);
			}
			case CANDIDATE_IDENTIFICATION -> {
				BallotElectionGroupType ballotElectionGroupType = ballotElectionGroupTypes.get(answerAdditionalInformation.identificationIds());
				final String electionIdentification = answerAdditionalInformation.additionalIdentifier();
				if (ballotElectionGroupType == null) {
					final BallotElectionType ballotElectionType = new BallotElectionType()
							.withElectionIdentification(electionIdentification)
							.withChosenCandidateIdentification(answerIdentification);
					ballotElectionGroupType = new BallotElectionGroupType()
							.withBallotElection(ballotElectionType);

					ballotElectionGroupTypes.put(answerAdditionalInformation.identificationIds(), ballotElectionGroupType);
				} else {
					final List<BallotElectionType> ballotElections = ballotElectionGroupType.getBallotElection();
					final Optional<BallotElectionType> ballotElectionType = ballotElections.stream()
							.filter(ballotElection -> ballotElection.getElectionIdentification().equals(electionIdentification))
							.findFirst();
					if (ballotElectionType.isPresent()) {
						ballotElectionType.get().getChosenCandidateIdentification().add(answerIdentification);
					} else {
						ballotElections.add(new BallotElectionType()
								.withElectionIdentification(electionIdentification)
								.withChosenCandidateIdentification(answerIdentification));
					}
				}

			}
			// Matches lists and the empty list.
			case LIST_IDENTIFICATION -> {
				BallotElectionGroupType ballotElectionGroupType = ballotElectionGroupTypes.get(answerAdditionalInformation.identificationIds());
				final String electionIdentification = answerAdditionalInformation.additionalIdentifier();
				if (ballotElectionGroupType == null) {
					final BallotElectionType ballotElectionType = new BallotElectionType()
							.withElectionIdentification(electionIdentification)
							.withChosenListIdentification(answerIdentification);
					ballotElectionGroupType = new BallotElectionGroupType()
							.withBallotElection(ballotElectionType);

					ballotElectionGroupTypes.put(answerAdditionalInformation.identificationIds(), ballotElectionGroupType);
				} else {
					final List<BallotElectionType> ballotElections = ballotElectionGroupType.getBallotElection();
					final Optional<BallotElectionType> ballotElectionType = ballotElections.stream()
							.filter(ballotElection -> ballotElection.getElectionIdentification().equals(electionIdentification))
							.findFirst();
					if (ballotElectionType.isPresent()) {
						ballotElectionType.get().setChosenListIdentification(answerIdentification);
					} else {
						ballotElections.add(new BallotElectionType()
								.withElectionIdentification(electionIdentification)
								.withChosenListIdentification(answerIdentification));
					}
				}
			}
			case EMPTY_POSITION_IDENTIFICATION -> {
				BallotElectionGroupType ballotElectionGroupType = ballotElectionGroupTypes.get(answerAdditionalInformation.identificationIds());
				final String electionIdentification = answerAdditionalInformation.additionalIdentifier();
				if (ballotElectionGroupType == null) {
					final BallotElectionType ballotElectionType = new BallotElectionType()
							.withElectionIdentification(electionIdentification)
							.withChosenCandidateListIdentification(answerIdentification);
					ballotElectionGroupType = new BallotElectionGroupType()
							.withBallotElection(ballotElectionType);

					ballotElectionGroupTypes.put(answerAdditionalInformation.identificationIds(), ballotElectionGroupType);
				} else {
					final List<BallotElectionType> ballotElections = ballotElectionGroupType.getBallotElection();
					final Optional<BallotElectionType> ballotElectionType = ballotElections.stream()
							.filter(ballotElection -> ballotElection.getElectionIdentification().equals(electionIdentification))
							.findFirst();
					if (ballotElectionType.isPresent()) {
						ballotElectionType.get().getChosenCandidateListIdentification().add(answerIdentification);
					} else {
						ballotElections.add(new BallotElectionType()
								.withElectionIdentification(electionIdentification)
								.withChosenCandidateListIdentification(answerIdentification));
					}
				}
			}
			case WRITE_INS_CANDIDATE_VALUE -> {
				final String decodedWriteIn;
				if (currentWriteInIndex < listOfDecodedWriteInsPerVoter.size()) {
					// It is assumed all dummy values across elections are at the end.
					decodedWriteIn = listOfDecodedWriteInsPerVoter.get(currentWriteInIndex++);
				} else {
					LOGGER.warn("There is no decoded write-in left while generating results delivery file. [index: {}, size: {}]",
							currentWriteInIndex, listOfDecodedWriteInsPerVoter.size());
					decodedWriteIn = UNDECODABLE_WRITE_IN;
				}

				BallotElectionGroupType ballotElectionGroupType = ballotElectionGroupTypes.get(answerAdditionalInformation.identificationIds());
				final String electionIdentification = answerAdditionalInformation.additionalIdentifier();
				if (ballotElectionGroupType == null) {
					final BallotElectionType ballotElectionType = new BallotElectionType()
							.withElectionIdentification(electionIdentification)
							.withChosenWriteInsCandidateValue(decodedWriteIn);
					ballotElectionGroupType = new BallotElectionGroupType()
							.withBallotElection(ballotElectionType);

					ballotElectionGroupTypes.put(answerAdditionalInformation.identificationIds(), ballotElectionGroupType);
				} else {
					final List<BallotElectionType> ballotElections = ballotElectionGroupType.getBallotElection();
					final Optional<BallotElectionType> ballotElectionType = ballotElections.stream()
							.filter(ballotElection -> ballotElection.getElectionIdentification().equals(electionIdentification))
							.findFirst();
					if (ballotElectionType.isPresent()) {
						ballotElectionType.get().getChosenWriteInsCandidateValue().add(decodedWriteIn);
					} else {
						ballotElections.add(new BallotElectionType()
								.withElectionIdentification(electionIdentification)
								.withChosenWriteInsCandidateValue(decodedWriteIn));
					}
				}
			}
			default ->
					throw new IllegalStateException(String.format("No matching found for answer. [answerIdentification: %s]", answerIdentification));
			}
		}

		ballotVoteTypes.forEach((ids, ballotVoteType) -> {
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.VoteType vote =
					ballotBoxType.getCountingCircle().stream()
							.map(CountingCircleType::getDomainOfInfluence)
							.flatMap(Collection::stream)
							.filter(domainOfInfluenceType -> domainOfInfluenceType.getDomainOfInfluenceIdentification()
									.equals(ids.domainOfInfluenceIdentification()))
							.map(DomainOfInfluenceType::getVote)
							.flatMap(Collection::stream)
							.filter(voteType -> voteType.getVoteIdentification().equals(ids.typeIdentification()))
							.collect(MoreCollectors.onlyElement());

			vote.getBallot().add(ballotVoteType);
		});

		ballotElectionGroupTypes.forEach((ids, ballotElectionGroupType) -> {
			final ElectionGroupType electionGroup =
					ballotBoxType.getCountingCircle().stream()
							.map(CountingCircleType::getDomainOfInfluence)
							.flatMap(Collection::stream)
							.filter(domainOfInfluenceType -> domainOfInfluenceType.getDomainOfInfluenceIdentification()
									.equals(ids.domainOfInfluenceIdentification()))
							.map(DomainOfInfluenceType::getElectionGroup)
							.flatMap(Collection::stream)
							.filter(electionGroupType -> electionGroupType.getElectionGroupIdentification().equals(ids.typeIdentification()))
							.collect(MoreCollectors.onlyElement());

			electionGroup.getBallot().add(ballotElectionGroupType);
		});

	}

	/**
	 * @param generalIdentification represents the prefix of the actual voting option. It must be either the question identification or the election
	 *                              identification.
	 */
	private static AnswerAdditionalInformation getAnswerAdditionalInformation(final ContestType contestType,
			final List<String> domainOfInfluencesOfBallotBox, final String generalIdentification, final String answerIdentification) {
		final Optional<AnswerAdditionalInformation> optionalVoteAnswerAdditionalInformation =
				contestType.getVoteInformation().stream().parallel()
						.map(VoteInformationType::getVote)
						// Keep votes if any of their answer (either standard, variant or tie-break) matches the voter selection.
						.filter(vote -> vote.getBallot().stream()
								.anyMatch(ballotType -> isVotingOptionPresentAsAnswer(generalIdentification, answerIdentification, ballotType)))
						.map(vote -> new AnswerAdditionalInformation(AnswerAdditionalInformationEnum.VOTE_IDENTIFICATION,
								new IdentificationIds(vote.getDomainOfInfluence(), vote.getVoteIdentification()), null))
						.findAny();

		if (optionalVoteAnswerAdditionalInformation.isPresent()) {
			return optionalVoteAnswerAdditionalInformation.get();
		}

		for (final ElectionGroupBallotType electionGroupBallot : contestType.getElectionGroupBallot()) {
			final String domainOfInfluence = electionGroupBallot.getDomainOfInfluence();
			final String electionGroupIdentification = electionGroupBallot.getElectionGroupIdentification();
			for (final ElectionInformationType electionInformation : electionGroupBallot.getElectionInformation()) {
				final String electionIdentification = electionInformation.getElection().getElectionIdentification();
				if (!electionIdentification.equals(generalIdentification)) {
					// the answer does not belong to this election.
					continue;
				}

				// Candidate identification.
				final Optional<CandidateType> optionalCandidateMatch = electionInformation.getCandidate().stream()
						.filter(candidateType -> answerIdentification.equals(candidateType.getCandidateIdentification()))
						.findAny();

				if (optionalCandidateMatch.isPresent()) {
					return new AnswerAdditionalInformation(AnswerAdditionalInformationEnum.CANDIDATE_IDENTIFICATION,
							new IdentificationIds(domainOfInfluence, electionGroupIdentification), electionIdentification);
				}

				// List identification.
				final Optional<ListType> optionalListIdentificationMatch = electionInformation.getList().stream()
						.filter(list -> answerIdentification.equals(list.getListIdentification()))
						.findAny();

				if (optionalListIdentificationMatch.isPresent()) {
					return new AnswerAdditionalInformation(AnswerAdditionalInformationEnum.LIST_IDENTIFICATION,
							new IdentificationIds(domainOfInfluence, electionGroupIdentification), electionIdentification);
				}

				// Empty list identification.
				if (answerIdentification.equals(electionInformation.getEmptyList().getListIdentification())) {
					return new AnswerAdditionalInformation(AnswerAdditionalInformationEnum.LIST_IDENTIFICATION,
							new IdentificationIds(domainOfInfluence, electionGroupIdentification), electionIdentification);
				}

				// Empty position identification.
				final Optional<EmptyPositionType> optionalEmptyPositionMatch = electionInformation.getEmptyList().getEmptyPosition().stream()
						.filter(emptyPosition -> answerIdentification.equals(emptyPosition.getEmptyPositionIdentification()))
						.findAny();

				if (optionalEmptyPositionMatch.isPresent()) {
					return new AnswerAdditionalInformation(AnswerAdditionalInformationEnum.EMPTY_POSITION_IDENTIFICATION,
							new IdentificationIds(domainOfInfluence, electionGroupIdentification), electionIdentification);
				}

				// Write-in candidate identification.
				final boolean writeInsAllowed = electionInformation.getElection().isWriteInsAllowed();
				final Optional<String> optionalWriteInCandidateMatch = writeInsAllowed ?
						electionInformation.getWriteInCandidate().stream()
								.map(WriteInCandidateType::getWriteInCandidateIdentification)
								.filter(answerIdentification::equals)
								.findAny() :
						Optional.empty();

				if (optionalWriteInCandidateMatch.isPresent() && domainOfInfluencesOfBallotBox.contains(domainOfInfluence)) {
					return new AnswerAdditionalInformation(AnswerAdditionalInformationEnum.WRITE_INS_CANDIDATE_VALUE,
							new IdentificationIds(domainOfInfluence, electionGroupIdentification), electionIdentification);
				}
			}
		}

		return new AnswerAdditionalInformation(AnswerAdditionalInformationEnum.UNKNOWN, new IdentificationIds(null, null), null);
	}

	/**
	 * @param generalIdentification represents the prefix of the actual voting option. It must be either the question identification or the election
	 *                              identification.
	 */
	private static boolean isVotingOptionPresentAsAnswer(final String generalIdentification, final String answerIdentification,
			final BallotType ballotType) {
		final StandardBallotType standardBallot = ballotType.getStandardBallot();
		final VariantBallotType variantBallot = ballotType.getVariantBallot();

		final Optional<String> optionalStandardQuestionMatch = Streams.concat(
						standardBallot != null ? Stream.of(standardBallot.getQuestionIdentification()) : Stream.empty(),
						variantBallot != null ? variantBallot.getStandardQuestion().stream()
								.map(StandardQuestionType::getQuestionIdentification) : Stream.empty())
				.filter(generalIdentification::equals)
				.findAny();
		final Optional<String> optionalTiebreakQuestionMatch =
				variantBallot != null ? variantBallot.getTieBreakQuestion().stream()
						.map(TieBreakQuestionType::getQuestionIdentification)
						.filter(generalIdentification::equals)
						.findAny() : Optional.empty();

		if (optionalStandardQuestionMatch.isEmpty() && optionalTiebreakQuestionMatch.isEmpty()) {
			// the answer does not belong to this vote.
			return false;
		}

		final Optional<StandardAnswerType> optionalStandardAnswerMatch = Streams.concat(
						standardBallot != null ? standardBallot.getAnswer().stream() : Stream.empty(),
						variantBallot != null ? variantBallot.getStandardQuestion().stream()
								.map(StandardQuestionType::getAnswer)
								.flatMap(Collection::stream) : Stream.empty())
				.filter(answer -> answerIdentification.equals(answer.getAnswerIdentification()))
				.findAny();

		final Optional<TiebreakAnswerType> optionalTiebreakAnswerMatch =
				variantBallot != null ? variantBallot.getTieBreakQuestion().stream()
						.map(TieBreakQuestionType::getAnswer)
						.flatMap(Collection::stream)
						.filter(answer -> answerIdentification.equals(answer.getAnswerIdentification()))
						.findAny() : Optional.empty();

		return optionalStandardAnswerMatch.isPresent() || optionalTiebreakAnswerMatch.isPresent();
	}

	enum AnswerAdditionalInformationEnum {
		VOTE_IDENTIFICATION,
		CANDIDATE_IDENTIFICATION,
		LIST_IDENTIFICATION,
		EMPTY_POSITION_IDENTIFICATION,
		WRITE_INS_CANDIDATE_VALUE,
		UNKNOWN
	}

	record IdentificationIds(String domainOfInfluenceIdentification, String typeIdentification) {
	}

	record AnswerAdditionalInformation(AnswerAdditionalInformationEnum type, IdentificationIds identificationIds, String additionalIdentifier) {
	}

}
