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
package ch.post.it.evoting.evotinglibraries.xml.mapper;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.Entry.comparingByKey;
import static ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils.toXMLGregorianCalendar;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOptionUtils.ACTUAL_VOTING_OPTION_SPLIT_REGEX;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.xml.datatype.XMLGregorianCalendar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.MoreCollectors;
import com.google.common.collect.Streams;

import ch.ech.xmlns.ech_0058._5.HeaderType;
import ch.ech.xmlns.ech_0058._5.SendingApplicationType;
import ch.ech.xmlns.ech_0155._5.AnswerOptionIdentificationType;
import ch.ech.xmlns.ech_0222._3.Delivery;
import ch.ech.xmlns.ech_0222._3.ElectionRawDataType;
import ch.ech.xmlns.ech_0222._3.EventRawDataDelivery;
import ch.ech.xmlns.ech_0222._3.RawDataType;
import ch.ech.xmlns.ech_0222._3.ReportingBodyType;
import ch.ech.xmlns.ech_0222._3.VoteRawDataType;
import ch.ech.xmlns.ech_0222._3.VotingCardsInformationType;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.ActualVotingOptionsValidation;
import ch.post.it.evoting.evotinglibraries.xml.XmlNormalizer;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationObjectType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CountingCircleType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.WriteInPositionType;

public class RawDataDeliveryMapper {

	private static final XMLGregorianCalendar fixedDate = toXMLGregorianCalendar(LocalDateTime.of(2020, 1, 1, 0, 0, 0));
	private static final Logger log = LoggerFactory.getLogger(RawDataDeliveryMapper.class);

	private RawDataDeliveryMapper() {
		// Intentionally left blank.
	}

	/**
	 * @param configuration                                    the configuration of the event.
	 * @param authorizationNameToTallyComponentVotesPayloadMap a map with the authorization name as key, and the related tally component votes payload
	 *                                                         as value.
	 * @return the normalized eCH-0222.
	 */
	public static Delivery createECH0222(final Configuration configuration,
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationNameToTallyComponentVotesPayloadMap) {
		checkNotNull(configuration);
		checkNotNull(authorizationNameToTallyComponentVotesPayloadMap);

		final Delivery deliveryResult = new Delivery();
		deliveryResult.setDeliveryHeader(createDeliveryHeader());
		deliveryResult.setRawDataDelivery(createRawDataDelivery(configuration, authorizationNameToTallyComponentVotesPayloadMap));

		final XmlNormalizer xmlNormalizer = new XmlNormalizer();

		return xmlNormalizer.normalizeWriteInsEch0222(deliveryResult);
	}

	private static HeaderType createDeliveryHeader() {
		return new HeaderType()
				.withSenderId("https://www.post.ch")
				.withMessageId(fixedDate.toString())
				.withMessageType("https://www.post.ch")
				.withSendingApplication(createSendingApplication())
				.withMessageDate(fixedDate)
				.withAction("1")
				.withTestDeliveryFlag(false);
	}

	private static EventRawDataDelivery createRawDataDelivery(final Configuration configuration,
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationNameToTallyComponentVotesPayloadMap) {
		final EventRawDataDelivery eventRawDataDelivery = new EventRawDataDelivery();

		eventRawDataDelivery.setReportingBody(createReportingBody());
		eventRawDataDelivery.setRawData(createRawData(configuration, authorizationNameToTallyComponentVotesPayloadMap));

		return eventRawDataDelivery;
	}

	private static SendingApplicationType createSendingApplication() {
		return new SendingApplicationType()
				.withManufacturer("SwissPost")
				.withProduct("E-Voting")
				.withProductVersion("1");
	}

	private static ReportingBodyType createReportingBody() {
		final ReportingBodyType reportingBody = new ReportingBodyType();

		reportingBody.setReportingBodyIdentification("SwissPost");
		reportingBody.setCreationDateTime(fixedDate);

		return reportingBody;
	}

	private static RawDataType createRawData(final Configuration configuration,
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationNameToTallyComponentVotesPayloadMap) {
		final RawDataType rawDataType = new RawDataType();

		rawDataType.setContestIdentification(configuration.getContest().getContestIdentification());
		rawDataType.setCountingCircleRawData(createCountingCircleRawData(configuration, authorizationNameToTallyComponentVotesPayloadMap));

		return rawDataType;
	}

	private static List<RawDataType.CountingCircleRawData> createCountingCircleRawData(final Configuration configuration,
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationNameToTallyComponentVotesPayloadMap) {
		final Map<String, List<String>> ccIdsToDoiIds = configuration.getAuthorizations().getAuthorization().stream()
				.flatMap(authorizationType -> authorizationType.getAuthorizationObject().stream())
				.map(authorizationObjectType -> new AbstractMap.SimpleEntry<>(
						authorizationObjectType.getCountingCircle().getCountingCircleIdentification(),
						authorizationObjectType.getDomainOfInfluence().getDomainOfInfluenceIdentification()
				))
				.collect(Collectors.groupingBy(
						AbstractMap.SimpleEntry::getKey,
						Collectors.mapping(AbstractMap.SimpleEntry::getValue, Collectors.toList())
				));

		final ImmutableMap<String, List<TallyComponentVotesPayload>> ccIdToTallyComponentVotesPayloads = ImmutableMap.from(
				ccIdsToDoiIds.keySet().stream()
						.flatMap(countingCircleId ->
								authorizationNameToTallyComponentVotesPayloadMap.entrySet().stream()
										.filter(entry -> entry.key().getAuthorizationObject().stream()
												.map(AuthorizationObjectType::getCountingCircle)
												.map(CountingCircleType::getCountingCircleIdentification)
												.anyMatch(countingCircleId::equals))
										.map(entry -> new AbstractMap.SimpleEntry<>(countingCircleId, entry.value()))
						)
						.collect(Collectors.groupingBy(AbstractMap.SimpleEntry::getKey,
								Collectors.mapping(AbstractMap.SimpleEntry::getValue, Collectors.toList()))));

		return ccIdToTallyComponentVotesPayloads.entrySet().stream()
				.sorted(comparingByKey())
				.map(entry -> {
					final String ccId = entry.key();
					final List<TallyComponentVotesPayload> tallyComponentVotesPayloads = entry.value().stream()
							.sorted(Comparator.comparing(TallyComponentVotesPayload::getBallotBoxId))
							.toList();

					final List<String> doiIds = ccIdsToDoiIds.get(ccId);

					final ContestType contest = configuration.getContest();

					final List<VoteType> voteTypes = contest.getVoteInformation().stream()
							.map(VoteInformationType::getVote)
							.filter(voteType -> doiIds.contains(voteType.getDomainOfInfluence()))
							.toList();
					final List<VoteRawDataType> voteRawData = createVoteRawData(voteTypes, tallyComponentVotesPayloads);

					final List<ElectionGroupBallotType> electionGroupBallotTypes = contest.getElectionGroupBallot().stream()
							.filter(electionGroupBallotType -> doiIds.contains(
									electionGroupBallotType.getDomainOfInfluence()))
							.toList();
					final ElectionGroupBallotRawDataAndInvalidVotes electionGroupBallotRawDataAndInvalidVotes = createElectionGroupBallotRawData(
							electionGroupBallotTypes, tallyComponentVotesPayloads);

					final int numberOfVotes = (int) tallyComponentVotesPayloads.stream()
							.mapToLong(payload -> payload.getDecryptedVotes().size()).sum();
					// The eCH-0222 standard filters out votes for party lists without candidates when the minimalCandidateSelection parameter is set to 1 and reports them as invalid votes.
					final long numberOfInvalidVotes = electionGroupBallotRawDataAndInvalidVotes.numberOfInvalidVotes();

					final VotingCardsInformationType votingCardsInformation = new VotingCardsInformationType()
							.withCountOfReceivedValidVotingCardsTotal(BigInteger.valueOf(numberOfVotes - numberOfInvalidVotes))
							.withCountOfReceivedInvalidVotingCardsTotal(BigInteger.valueOf(numberOfInvalidVotes));

					final RawDataType.CountingCircleRawData countingCircleRawData = new RawDataType.CountingCircleRawData()
							.withCountingCircleId(ccId)
							.withVotingCardsInformation(votingCardsInformation);

					if (numberOfVotes == 0) {
						return countingCircleRawData;
					}

					if (!voteRawData.isEmpty()) {
						countingCircleRawData.setVoteRawData(voteRawData);
					}
					if (!electionGroupBallotRawDataAndInvalidVotes.electionGroupBallotRawData.isEmpty()) {
						countingCircleRawData.setElectionGroupBallotRawData(
								electionGroupBallotRawDataAndInvalidVotes.electionGroupBallotRawData);
					}
					return countingCircleRawData;
				})
				.toList();
	}

	private static List<VoteRawDataType> createVoteRawData(final List<VoteType> voteTypes,
			final List<TallyComponentVotesPayload> tallyComponentVotesPayload) {
		return voteTypes.stream()
				.map(voteType -> {
					final List<VoteRawDataType.BallotRawData> ballotRawDataList = voteType.getBallot().stream()
							.flatMap(ballotType ->
									tallyComponentVotesPayload.stream()
											.flatMap(payload -> payload.getDecodedVotes().stream())
											.map(actualSelectedVotingOptions -> {
												final VoteRawDataType.BallotRawData.BallotCasted ballotCasted = new VoteRawDataType.BallotRawData.BallotCasted()
														.withQuestionRawData(createQuestionRawData(ballotType, actualSelectedVotingOptions));

												return new VoteRawDataType.BallotRawData()
														.withElectronicBallotIdentification(ballotType.getBallotIdentification())
														.withBallotCasted(ballotCasted);

											})
											.filter(ballotRawData -> !ballotRawData.getBallotCasted().getQuestionRawData().isEmpty()))
							.toList();

					return new VoteRawDataType()
							.withVoteIdentification(voteType.getVoteIdentification())
							.withBallotRawData(ballotRawDataList);
				})
				.filter(voteRawDataType -> !voteRawDataType.getBallotRawData().isEmpty())
				.toList();
	}

	private static List<VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData> createQuestionRawData(final BallotType ballotType,
			final ImmutableList<String> actualSelectedVotingOptions) {
		final boolean isStandardBallot = ballotType.getStandardBallot() != null;
		return actualSelectedVotingOptions.stream()
				.filter(actualSelectedVotingOption -> {
					final String[] identifications = actualSelectedVotingOption.split(ACTUAL_VOTING_OPTION_SPLIT_REGEX);
					final String questionId = identifications[0];
					if (isStandardBallot && ballotType.getStandardBallot().getQuestionIdentification().equals(questionId)) {
						return true;
					} else if (!isStandardBallot) {
						if (ballotType.getVariantBallot().getStandardQuestion().stream()
								.map(StandardQuestionType::getQuestionIdentification).toList().contains(questionId)) {
							return true;
						}
						return ballotType.getVariantBallot().getTieBreakQuestion().stream()
								.map(TieBreakQuestionType::getQuestionIdentification).toList().contains(questionId);
					}
					return false;
				})
				.map(actualSelectedVotingOption -> {
					ActualVotingOptionsValidation.validate(actualSelectedVotingOption);
					final String[] identifications = actualSelectedVotingOption.split(ACTUAL_VOTING_OPTION_SPLIT_REGEX);
					final String questionId = identifications[0];
					final String answerId = identifications[1];

					final AnswerOptionIdentificationType answerOptionIdentificationType = new AnswerOptionIdentificationType()
							.withAnswerIdentification(answerId)
							.withAnswerSequenceNumber(getAnswerSequenceNumber(ballotType, isStandardBallot, answerId))
							.withAnswerTextInformation(createAnswerTextInformation(ballotType, isStandardBallot, answerId));

					final VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData.Casted casted = new VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData.Casted()
							.withAnswerOptionIdentification(answerOptionIdentificationType)
							.withCastedVote(BigInteger.valueOf(findAnswerType(ballotType, answerId)));

					return new VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData()
							.withQuestionIdentification(questionId)
							.withCasted(casted);
				})
				.toList();
	}

	private static BigInteger getAnswerSequenceNumber(final BallotType ballotType, final boolean isStandardBallot, final String answerId) {
		final Integer answerSequenceNumber;
		if (isStandardBallot) {
			answerSequenceNumber = ballotType.getStandardBallot().getAnswer().stream()
					.filter(standardAnswerType -> standardAnswerType.getAnswerIdentification().equals(answerId))
					.map(StandardAnswerType::getAnswerPosition)
					.collect(MoreCollectors.onlyElement());
		} else {
			final Optional<StandardAnswerType> standardAnswerType = ballotType.getVariantBallot().getStandardQuestion().stream()
					.flatMap(standardQuestionType -> standardQuestionType.getAnswer().stream())
					.filter(answer -> answer.getAnswerIdentification().equals(answerId))
					.collect(MoreCollectors.toOptional());
			if (standardAnswerType.isPresent()) {
				answerSequenceNumber = standardAnswerType.get().getAnswerPosition();
			} else {
				final TiebreakAnswerType tieBrakeAnswerType = ballotType.getVariantBallot().getTieBreakQuestion().stream()
						.flatMap(tieBreakQuestionType -> tieBreakQuestionType.getAnswer().stream())
						.filter(answer -> answer.getAnswerIdentification().equals(answerId))
						.collect(MoreCollectors.onlyElement());
				answerSequenceNumber = tieBrakeAnswerType.getAnswerPosition();
			}
		}
		return BigInteger.valueOf(answerSequenceNumber);
	}

	private static List<AnswerOptionIdentificationType.AnswerTextInformation> createAnswerTextInformation(final BallotType ballotType,
			final boolean isStandardBallot, final String answerId) {
		if (isStandardBallot) {
			return ballotType.getStandardBallot().getAnswer().stream()
					.filter(standardAnswerType -> standardAnswerType.getAnswerIdentification().equals(answerId))
					.flatMap(answer -> answer.getAnswerInfo().stream())
					.map(answerInformationType -> new AnswerOptionIdentificationType.AnswerTextInformation()
							.withLanguage(answerInformationType.getLanguage().value())
							.withAnswerText(answerInformationType.getAnswer()))
					.toList();
		} else {
			final Optional<StandardAnswerType> standardAnswerType = ballotType.getVariantBallot().getStandardQuestion().stream()
					.flatMap(standardQuestionType -> standardQuestionType.getAnswer().stream())
					.filter(answer -> answer.getAnswerIdentification().equals(answerId))
					.collect(MoreCollectors.toOptional());
			if (standardAnswerType.isPresent()) {
				return standardAnswerType.get().getAnswerInfo().stream()
						.map(answerInformationType -> new AnswerOptionIdentificationType.AnswerTextInformation()
								.withLanguage(answerInformationType.getLanguage().value())
								.withAnswerText(answerInformationType.getAnswer()))
						.toList();
			} else {
				final TiebreakAnswerType tieBrakeAnswerType = ballotType.getVariantBallot().getTieBreakQuestion().stream()
						.flatMap(tieBreakQuestionType -> tieBreakQuestionType.getAnswer().stream())
						.filter(answer -> answer.getAnswerIdentification().equals(answerId))
						.collect(MoreCollectors.onlyElement());
				return tieBrakeAnswerType.getAnswerInfo().stream()
						.map(answerInformationType -> new AnswerOptionIdentificationType.AnswerTextInformation()
								.withLanguage(answerInformationType.getLanguage().value())
								.withAnswerText(answerInformationType.getAnswer()))
						.toList();
			}
		}
	}

	private static Integer findAnswerType(final BallotType ballotType, final String answerId) {
		final Optional<StandardAnswerType> answer = Streams.concat(
						ballotType.getStandardBallot() != null ? ballotType.getStandardBallot().getAnswer().stream() : Stream.empty(),
						ballotType.getVariantBallot() != null ? ballotType.getVariantBallot().getStandardQuestion().stream()
								.map(StandardQuestionType::getAnswer)
								.flatMap(Collection::stream) : Stream.empty()
				)
				.filter(standardAnswer -> standardAnswer.getAnswerIdentification().equals(answerId))
				.collect(MoreCollectors.toOptional());

		if (answer.isPresent()) {
			return answer.get().getAnswerPosition();
		} else {
			final Optional<TiebreakAnswerType> answerTiebreak = ballotType.getVariantBallot().getTieBreakQuestion().stream()
					.map(TieBreakQuestionType::getAnswer)
					.flatMap(Collection::stream)
					.filter(a -> a.getAnswerIdentification().equals(answerId))
					.collect(MoreCollectors.toOptional());

			if (answerTiebreak.isPresent()) {
				return answerTiebreak.get().getAnswerPosition();
			} else {
				throw new IllegalStateException(String.format("Error mapping answerType. [answerId: %s]", answerId));
			}
		}
	}

	private static ElectionGroupBallotRawDataAndInvalidVotes createElectionGroupBallotRawData(
			final List<ElectionGroupBallotType> electionGroupBallotTypes, final List<TallyComponentVotesPayload> tallyComponentVotesPayloads) {
		final int numberOfVotes = (int) tallyComponentVotesPayloads.stream()
				.mapToLong(payload -> payload.getDecryptedVotes().size()).sum();
		final ImmutableList<ImmutableList<String>> actualSelectedVotingOptions = tallyComponentVotesPayloads.stream()
				.flatMap(payload -> payload.getDecodedVotes().stream())
				.collect(ImmutableList.toImmutableList());
		final ImmutableList<ImmutableList<String>> decodedWriteInVotes = tallyComponentVotesPayloads.stream()
				.flatMap(payload -> payload.getDecodedWriteIns().stream())
				.collect(ImmutableList.toImmutableList());
		final AtomicInteger[] writeInIndex = new AtomicInteger[numberOfVotes];
		final AtomicBoolean[] isInvalidVote = new AtomicBoolean[numberOfVotes];

		for (int i = 0; i < numberOfVotes; i++) {
			writeInIndex[i] = new AtomicInteger();
			isInvalidVote[i] = new AtomicBoolean(false);
		}

		final List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> electionGroupBallotRawData = electionGroupBallotTypes.stream()
				.flatMap(electionGroupBallotType -> IntStream.range(0, numberOfVotes)
						.mapToObj(i -> {
							final ImmutableList<String> actualSelectedVotingOptionsPerVoter = actualSelectedVotingOptions.get(i);
							final ImmutableList<String> decodedWriteInVotesPerVoter = decodedWriteInVotes.get(i);

							final List<ElectionRawDataType> electionRawData = electionGroupBallotType.getElectionInformation().stream()
									.filter(electionInformationType -> actualSelectedVotingOptionsPerVoter.stream()
											.anyMatch(actualVotingOption -> actualVotingOption.split("\\|")[0].equals(electionInformationType.getElection().getElectionIdentification())))
									.map(electionInformationType -> {
										final ElectionRawDataOrInvalid electionRawDataOrInvalid = createElectionRawData(electionInformationType,
												actualSelectedVotingOptionsPerVoter,
												decodedWriteInVotesPerVoter, writeInIndex[i]);
										writeInIndex[i].set(electionRawDataOrInvalid.lastWriteInIndex);

										if (electionRawDataOrInvalid.isInvalidBallot) {
											isInvalidVote[i].set(true);
											log.warn("The raw data (eCH-0222) filtered out an invalid vote. [election: {}, election group: {}].",
													electionInformationType.getElection().getElectionIdentification(),
													electionGroupBallotType.getElectionGroupIdentification());
										}

										return electionRawDataOrInvalid;
									})
									.filter(electionRawDataOrInvalid -> !electionRawDataOrInvalid.isInvalidBallot())
									.map(ElectionRawDataOrInvalid::electionRawDataType)
									.toList();

							return new RawDataType.CountingCircleRawData.ElectionGroupBallotRawData()
									.withElectionGroupIdentification(electionGroupBallotType.getElectionGroupIdentification())
									.withElectionRawData(electionRawData);
						}))
				.filter(electionGroupBallot -> !electionGroupBallot.getElectionRawData().isEmpty())
				.toList();

		return new ElectionGroupBallotRawDataAndInvalidVotes(electionGroupBallotRawData,
				Arrays.stream(isInvalidVote).filter(AtomicBoolean::get).count());
	}

	private static ElectionRawDataOrInvalid createElectionRawData(final ElectionInformationType electionInformationType,
			final ImmutableList<String> actualSelectedVotingOptionsPerVoter, final ImmutableList<String> decodedWriteInVotesPerVoter,
			final AtomicInteger writeInIndex) {

		final ElectionRawDataType.ListRawData listRawData = new ElectionRawDataType.ListRawData();
		final List<ElectionRawDataType.BallotPosition> ballotPositions = new ArrayList<>();

		actualSelectedVotingOptionsPerVoter.stream()
				.filter(actualSelectedVotingOption -> {
					final String[] identifications = actualSelectedVotingOption.split(ACTUAL_VOTING_OPTION_SPLIT_REGEX);
					final String electionId = identifications[0];
					return electionInformationType.getElection().getElectionIdentification().equals(electionId);
				})
				.forEach(actualSelectedVotingOption -> {
					final String[] identifications = actualSelectedVotingOption.split(ACTUAL_VOTING_OPTION_SPLIT_REGEX);
					final String answerId = identifications[1];

					final EmptyListType emptyList = electionInformationType.getEmptyList();
					if (emptyList.getListIdentification().equals(answerId)) {
						listRawData.setListIdentification(emptyList.getListIdentification());
					} else {
						final Optional<ListType> list = electionInformationType.getList().stream()
								.filter(listType -> listType.getListIdentification().equals(answerId))
								.collect(MoreCollectors.toOptional());

						list.ifPresent(listType -> listRawData.setListIdentification(listType.getListIdentification()));
					}

					final Optional<CandidateType> candidate = electionInformationType.getCandidate().stream()
							.filter(candidateType -> candidateType.getCandidateIdentification().equals(answerId))
							.collect(MoreCollectors.toOptional());

					candidate.ifPresent(candidateType -> {
						final ElectionRawDataType.BallotPosition.Candidate ballotCandidate = new ElectionRawDataType.BallotPosition.Candidate()
								.withCandidateIdentification(candidateType.getCandidateIdentification())
								.withCandidateReferenceOnPosition(candidateType.getReferenceOnPosition());

						final ElectionRawDataType.BallotPosition ballotPosition = new ElectionRawDataType.BallotPosition()
								.withCandidate(ballotCandidate);
						ballotPositions.add(ballotPosition);
					});

					final Optional<EmptyPositionType> emptyPosition = emptyList.getEmptyPosition().stream()
							.filter(emptyPositionType -> emptyPositionType.getEmptyPositionIdentification().equals(answerId))
							.collect(MoreCollectors.toOptional());

					emptyPosition.ifPresent(emptyPositionType -> {
						final ElectionRawDataType.BallotPosition ballotPosition = new ElectionRawDataType.BallotPosition()
								.withIsEmpty(true);
						ballotPositions.add(ballotPosition);
					});

					final Optional<WriteInPositionType> writeInPosition = electionInformationType.getWriteInPosition().stream()
							.filter(writeInPositionType -> writeInPositionType.getWriteInPositionIdentification().equals(answerId))
							.collect(MoreCollectors.toOptional());

					writeInPosition.ifPresent(writeInPositionType -> {
						final ElectionRawDataType.BallotPosition.Candidate ballotCandidate = new ElectionRawDataType.BallotPosition.Candidate()
								.withWriteIn(decodedWriteInVotesPerVoter.get(writeInIndex.getAndIncrement()));

						final ElectionRawDataType.BallotPosition ballotPosition = new ElectionRawDataType.BallotPosition()
								.withCandidate(ballotCandidate);
						ballotPositions.add(ballotPosition);
					});
				});

		final String emptyListId = electionInformationType.getEmptyList().getListIdentification();
		final boolean noListSelected = Objects.isNull(listRawData.getListIdentification()) ||
				emptyListId.equals(listRawData.getListIdentification());
		final boolean noCandidatesSelected = ballotPositions.stream()
				.allMatch(ballotPosition -> ballotPosition.isIsEmpty() != null && ballotPosition.isIsEmpty());

		final boolean isInvalidBallot =
				!noListSelected && noCandidatesSelected && electionInformationType.getElection().getMinimalCandidateSelectionInList() > 0;

		final boolean isUnchangedBallot = isUnchangedBallot(electionInformationType, listRawData, ballotPositions);

		final ElectionRawDataType electionRawDataType = new ElectionRawDataType()
				.withElectionIdentification(electionInformationType.getElection().getElectionIdentification())
				.withListRawData(listRawData.getListIdentification() != null ? listRawData : null)
				.withBallotPosition(ballotPositions)
				.withIsUnchangedBallot(isUnchangedBallot);

		return new ElectionRawDataOrInvalid(electionRawDataType, writeInIndex.get(), isInvalidBallot);
	}

	/**
	 * Checks if the candidate selection is unchanged.
	 * <p>
	 * If any write-in was selected, the ballot is considered as changed. Otherwise, the ballot is considered unchanged, if either no list and no
	 * candidates, or a list and all candidates belonging to it were selected.
	 *
	 * @param electionInformationType the election information
	 * @param listRawData             the selected list
	 * @param ballotPositions         the ballot positions with the selected candidates
	 * @return true if the candidate selection is unchanged, false otherwise
	 */
	private static boolean isUnchangedBallot(final ElectionInformationType electionInformationType,
			final ElectionRawDataType.ListRawData listRawData,
			final List<ElectionRawDataType.BallotPosition> ballotPositions) {
		final boolean areWriteInsSelected = ballotPositions.stream()
				.map(ElectionRawDataType.BallotPosition::getCandidate)
				.filter(Objects::nonNull)
				.anyMatch(candidate -> candidate.getCandidateIdentification() == null);

		if (areWriteInsSelected) {
			return false;
		}

		final Optional<ListType> candidateList = electionInformationType.getList().stream()
				.filter(listType -> listType.getListIdentification().equals(listRawData.getListIdentification()))
				.collect(MoreCollectors.toOptional());

		final List<String> candidateIds = ballotPositions.stream()
				.map(ElectionRawDataType.BallotPosition::getCandidate)
				.filter(Objects::nonNull)
				.map(ElectionRawDataType.BallotPosition.Candidate::getCandidateIdentification)
				.sorted()
				.toList();

		if (candidateList.isPresent()) {
			final List<String> candidateIdsFromList = candidateList.get().getCandidatePosition().stream()
					.map(CandidatePositionType::getCandidateIdentification)
					.sorted()
					.toList();

			return candidateIds.equals(candidateIdsFromList);
		}

		return candidateIds.isEmpty();
	}

	private record ElectionGroupBallotRawDataAndInvalidVotes(
			List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> electionGroupBallotRawData,
			long numberOfInvalidVotes) {
	}

	private record ElectionRawDataOrInvalid(ElectionRawDataType electionRawDataType, int lastWriteInIndex, boolean isInvalidBallot) {
	}
}
