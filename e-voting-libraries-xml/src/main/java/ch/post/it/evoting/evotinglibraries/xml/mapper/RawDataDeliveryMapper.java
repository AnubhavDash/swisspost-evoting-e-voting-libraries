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
package ch.post.it.evoting.evotinglibraries.xml.mapper;

import static ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils.toXMLGregorianCalendar;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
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
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.xml.XmlNormalizer;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupType;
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

	private static Map<ActualVotingOption, Long> actualVotingOptionsCounts;

	private RawDataDeliveryMapper() {
		// Intentionally left blank.
	}

	/**
	 * Creates the eCH-0222 XML containing the election event result raw data of the election event.
	 *
	 * @param configuration                                the configuration of the election event.
	 * @param authorizationToTallyComponentVotesPayloadMap a map with the authorization (a configuration object that defines a voter’s voting rights and specifies where the corresponding votes are counted) as key, and the related tally component votes payload as
	 *                                                     value.
	 * @return the normalized eCH-0222.
	 */
	public static Delivery createECH0222(final Configuration configuration,
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationToTallyComponentVotesPayloadMap) {
		checkNotNull(configuration);
		checkNotNull(authorizationToTallyComponentVotesPayloadMap);

		validateAuthorizationDoiAssignments(configuration);

		final Delivery deliveryResult = new Delivery();
		deliveryResult.setDeliveryHeader(createDeliveryHeader());
		deliveryResult.setRawDataDelivery(createRawDataDelivery(configuration, authorizationToTallyComponentVotesPayloadMap));

		RawDataDeliveryPostProcessor.postProcess(configuration, deliveryResult);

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
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationToTallyComponentVotesPayloadMap) {
		final EventRawDataDelivery eventRawDataDelivery = new EventRawDataDelivery();

		eventRawDataDelivery.setReportingBody(createReportingBody());
		eventRawDataDelivery.setRawData(createRawData(configuration, authorizationToTallyComponentVotesPayloadMap));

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
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationToTallyComponentVotesPayloadMap) {
		final RawDataType rawDataType = new RawDataType();

		rawDataType.setContestIdentification(configuration.getContest().getContestIdentification());
		rawDataType.setCountingCircleRawData(createCountingCircleRawData(configuration, authorizationToTallyComponentVotesPayloadMap));

		return rawDataType;
	}

	private static List<RawDataType.CountingCircleRawData> createCountingCircleRawData(final Configuration configuration,
			final ImmutableMap<AuthorizationType, TallyComponentVotesPayload> authorizationToTallyComponentVotesPayloadMap) {
		final Map<String, List<PayloadAndDois>> ccIdToPayloadAndDois = new HashMap<>();
		authorizationToTallyComponentVotesPayloadMap.entrySet().forEach(entry -> {
			final Map<String, List<String>> ccIdToDoiIds = entry.key().getAuthorizationObject().stream()
					.collect(Collectors.groupingBy(
							authorizationObjectType -> authorizationObjectType.getCountingCircle().getCountingCircleIdentification(),
							Collectors.mapping(
									authorizationObjectType -> authorizationObjectType.getDomainOfInfluence().getDomainOfInfluenceIdentification(),
									Collectors.toList()
							)
					));

			ccIdToDoiIds.forEach((countingCircleId, doiIds) -> ccIdToPayloadAndDois
					.computeIfAbsent(countingCircleId, ignored -> new ArrayList<>())
					.add(new PayloadAndDois(entry.value(), doiIds)));
		});

		final List<String> presentationGroupIdentifications = configuration.getContest().getPresentationGroups().getPresentationGroup().stream()
				.filter(PresentationGroupType::isAbstentionAllowed)
				.map(PresentationGroupType::getPresentationGroupIdentification)
				.toList();

		actualVotingOptionsCounts = authorizationToTallyComponentVotesPayloadMap.values().stream()
				.flatMap(payload -> payload.getDecodedVotes().stream())
				.flatMap(ImmutableList::stream)
				// The actual voting options for abstentions are not mapped by the eCH-0222
				// (if an actual voting option represents an abstention, its first identifier is the presentation group identifier)
				.filter(actualVotingOption -> !presentationGroupIdentifications.contains(actualVotingOption.getFirstIdentifier()))
				.collect(Collectors.groupingBy(Function.identity(), ConcurrentHashMap::new, Collectors.counting()));

		final List<RawDataType.CountingCircleRawData> countingCirclesRawData = ccIdToPayloadAndDois.entrySet().stream()
				.sorted(Map.Entry.comparingByKey())
				.map(entry -> {
					final String ccId = entry.getKey();
					final List<PayloadAndDois> payloadAndDois = entry.getValue().stream()
							.sorted(Comparator.comparing(payloadAndDoi -> payloadAndDoi.payload().getBallotBoxId()))
							.toList();
					final ContestType contest = configuration.getContest();

					final List<VoteType> voteTypes = contest.getVoteInformation().stream()
							.map(VoteInformationType::getVote)
							.filter(voteType -> payloadAndDois.stream()
									.anyMatch(payloadAndDoi -> payloadAndDoi.doiIds().contains(voteType.getDomainOfInfluence())))
							.toList();
					final List<VoteRawDataType> voteRawData = combineVoteRawData(voteTypes, payloadAndDois);

					final List<ElectionGroupType> electionGroupTypes = contest.getElectionGroup().stream()
							.filter(electionGroupType -> payloadAndDois.stream()
									.anyMatch(payloadAndDoi -> payloadAndDoi.doiIds().contains(electionGroupType.getDomainOfInfluence())))
							.toList();
					final List<ElectionGroupBallotRawDataAndInvalidVotes> electionGroupBallotRawDataAndInvalidVotes = payloadAndDois.stream()
							.map(payloadAndDoi ->
									createElectionGroupBallotRawData(contest.getElectionGroup(), payloadAndDoi.doiIds(),
											List.of(payloadAndDoi.payload())))
							.toList();
					final List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> electionGroupBallotRawData = combineElectionGroupBallotRawData(
							electionGroupTypes, electionGroupBallotRawDataAndInvalidVotes);

					final int numberOfVotes = (int) payloadAndDois.stream()
							.map(PayloadAndDois::payload)
							.mapToLong(payload -> payload.getDecryptedVotes().size()).sum();
					// The eCH-0222 standard filters out votes for party lists without candidates when the minimalCandidateSelection parameter is set to 1 and reports them as invalid votes.
					final long numberOfInvalidVotes = electionGroupBallotRawDataAndInvalidVotes.stream()
							.mapToLong(ElectionGroupBallotRawDataAndInvalidVotes::numberOfInvalidVotes)
							.sum();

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
					if (!electionGroupBallotRawData.isEmpty()) {
						countingCircleRawData.setElectionGroupBallotRawData(electionGroupBallotRawData);
					}
					return countingCircleRawData;
				})
				.toList();

		final Set<ActualVotingOption> remainingActualVotingOptions = actualVotingOptionsCounts.entrySet().stream()
				.filter(entry -> entry.getValue() == null || entry.getValue() != 0)
				.map(Map.Entry::getKey)
				.collect(Collectors.toSet());

		checkState(remainingActualVotingOptions.isEmpty(), "Some actual voting options were not completely processed. [actual voting options: %s]",
				remainingActualVotingOptions);

		return countingCirclesRawData;
	}

	private static void validateAuthorizationDoiAssignments(final Configuration configuration) {
		configuration.getAuthorizations().getAuthorization().forEach(authorization ->
				checkArgument(hasNoDuplicates(authorization.getAuthorizationObject().stream()
								.map(authorizationObjectType -> authorizationObjectType.getDomainOfInfluence().getDomainOfInfluenceIdentification())
								.collect(ImmutableList.toImmutableList())), "An authorization must not assign the same domain of influence more than once. "
								+ "[authorizationIdentification: %s, authorizationName: %s]",
						authorization.getAuthorizationIdentification(), authorization.getAuthorizationName()));
	}

	private static List<VoteRawDataType> combineVoteRawData(final List<VoteType> voteTypes, final List<PayloadAndDois> payloadAndDois) {
		return voteTypes.stream()
				.flatMap(voteType -> {
					final List<TallyComponentVotesPayload> payloads = payloadAndDois.stream()
							.filter(payloadAndDoi -> payloadAndDoi.doiIds()
									.contains(voteType.getDomainOfInfluence()))
							.map(PayloadAndDois::payload)
							.toList();
					return createVoteRawData(List.of(voteType), payloads).stream();
				})
				.toList();
	}

	private static List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> combineElectionGroupBallotRawData(
			final List<ElectionGroupType> electionGroupTypes,
			final List<ElectionGroupBallotRawDataAndInvalidVotes> electionGroupBallotRawDataAndInvalidVotes) {
		return electionGroupTypes.stream()
				.flatMap(electionGroupType -> electionGroupBallotRawDataAndInvalidVotes.stream()
						.flatMap(result -> result.electionGroupBallotRawData().stream())
						.filter(electionGroupBallotRawData -> electionGroupBallotRawData.getElectionGroupIdentification()
								.equals(electionGroupType.getElectionGroupIdentification())))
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
			final ImmutableList<ActualVotingOption> actualSelectedVotingOptions) {
		final boolean isStandardBallot = ballotType.getStandardBallot() != null;
		return actualSelectedVotingOptions.stream()
				.filter(actualSelectedVotingOption -> {
					final String firstIdentifier = actualSelectedVotingOption.getFirstIdentifier();
					if (isStandardBallot && ballotType.getStandardBallot().getQuestionIdentification().equals(firstIdentifier)) {
						return true;
					} else if (!isStandardBallot) {
						if (ballotType.getVariantBallot().getStandardQuestion().stream()
								.map(StandardQuestionType::getQuestionIdentification).toList().contains(firstIdentifier)) {
							return true;
						}
						return ballotType.getVariantBallot().getTieBreakQuestion().stream()
								.map(TieBreakQuestionType::getQuestionIdentification).toList().contains(firstIdentifier);
					}
					return false;
				})
				.map(actualSelectedVotingOption -> {
					// Unlike the election path, no guard is needed here: a vote answer is only reached for payloads already scoped to the
					// relevant domain of influence, so each option is visited (and decremented) exactly once.
					updateRemainingActualVotingOptions(actualSelectedVotingOption, "answer", true);

					final String questionId = actualSelectedVotingOption.getFirstIdentifier();
					final String answerId = actualSelectedVotingOption.getSecondIdentifier();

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
			final List<ElectionGroupType> electionGroupTypes, final List<String> doiIds,
			final List<TallyComponentVotesPayload> tallyComponentVotesPayloads) {
		final int numberOfVotes = (int) tallyComponentVotesPayloads.stream()
				.mapToLong(payload -> payload.getDecryptedVotes().size()).sum();
		final ImmutableList<ImmutableList<ActualVotingOption>> actualSelectedVotingOptions = tallyComponentVotesPayloads.stream()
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

		// Write-in indices span the whole contest, including elections assigned to other counting circles.
		final List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> electionGroupBallotRawData = electionGroupTypes.stream()
				.flatMap(electionGroupType -> IntStream.range(0, numberOfVotes)
						.mapToObj(i -> {
							final ImmutableList<ActualVotingOption> actualSelectedVotingOptionsPerVoter = actualSelectedVotingOptions.get(i);
							final ImmutableList<String> decodedWriteInVotesPerVoter = decodedWriteInVotes.get(i);

							final List<ElectionRawDataType> electionRawData = electionGroupType.getElectionInformation().stream()
									.filter(electionInformationType -> actualSelectedVotingOptionsPerVoter.stream()
											.anyMatch(actualVotingOption -> actualVotingOption.getFirstIdentifier()
													.equals(electionInformationType.getElection().getElectionIdentification())))
									.map(electionInformationType -> {
										// This path also runs for election groups outside the current domain of influence, solely to advance the
										// contest-wide write-in index; the last argument gates the decrement so those out-of-scope passes do not
										// consume an actual voting option that no counting circle emits.
										final ElectionRawDataOrInvalid electionRawDataOrInvalid = createElectionRawData(electionInformationType,
												actualSelectedVotingOptionsPerVoter, decodedWriteInVotesPerVoter, writeInIndex[i],
												doiIds.contains(electionGroupType.getDomainOfInfluence()));
										writeInIndex[i].set(electionRawDataOrInvalid.lastWriteInIndex);

										if (electionRawDataOrInvalid.isInvalidBallot
												&& doiIds.contains(electionGroupType.getDomainOfInfluence())) {
											isInvalidVote[i].set(true);
											log.warn("The raw data (eCH-0222) filtered out an invalid vote. [election: {}, election group: {}].",
													electionInformationType.getElection().getElectionIdentification(),
													electionGroupType.getElectionGroupIdentification());
										}

										return electionRawDataOrInvalid;
									})
									.filter(electionRawDataOrInvalid -> !electionRawDataOrInvalid.isInvalidBallot())
									.map(ElectionRawDataOrInvalid::electionRawDataType)
									.toList();

							return new RawDataType.CountingCircleRawData.ElectionGroupBallotRawData()
									.withElectionGroupIdentification(electionGroupType.getElectionGroupIdentification())
									.withElectionRawData(electionRawData);
						})
						.filter(ignored -> doiIds.contains(electionGroupType.getDomainOfInfluence())))
				.filter(electionGroupBallot -> !electionGroupBallot.getElectionRawData().isEmpty())
				.toList();

		return new ElectionGroupBallotRawDataAndInvalidVotes(electionGroupBallotRawData,
				Arrays.stream(isInvalidVote).filter(AtomicBoolean::get).count());
	}

	private static ElectionRawDataOrInvalid createElectionRawData(final ElectionInformationType electionInformationType,
			final ImmutableList<ActualVotingOption> actualSelectedVotingOptionsPerVoter, final ImmutableList<String> decodedWriteInVotesPerVoter,
			final AtomicInteger writeInIndex, final boolean mustUpdateRemainingActualVotingOptions) {

		final ElectionRawDataType.ListRawData listRawData = new ElectionRawDataType.ListRawData();
		final List<ElectionRawDataType.BallotPosition> ballotPositions = new ArrayList<>();

		actualSelectedVotingOptionsPerVoter.stream()
				.filter(actualSelectedVotingOption -> {
					final String firstIdentifier = actualSelectedVotingOption.getFirstIdentifier();
					return electionInformationType.getElection().getElectionIdentification().equals(firstIdentifier);
				})
				.forEach(actualSelectedVotingOption -> {
					final String answerId = actualSelectedVotingOption.getSecondIdentifier();

					final EmptyListType emptyList = electionInformationType.getEmptyList();
					if (emptyList.getListIdentification().equals(answerId)) {
						listRawData.setListIdentification(emptyList.getListIdentification());

						updateRemainingActualVotingOptions(actualSelectedVotingOption, "empty list", mustUpdateRemainingActualVotingOptions);
					} else {
						final Optional<ListType> list = electionInformationType.getList().stream()
								.filter(listType -> listType.getListIdentification().equals(answerId))
								.collect(MoreCollectors.toOptional());

						list.ifPresent(listType -> {
							listRawData.setListIdentification(listType.getListIdentification());

							updateRemainingActualVotingOptions(actualSelectedVotingOption, "list", mustUpdateRemainingActualVotingOptions);
						});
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

						updateRemainingActualVotingOptions(actualSelectedVotingOption, "candidate", mustUpdateRemainingActualVotingOptions);
					});

					final Optional<EmptyPositionType> emptyPosition = emptyList.getEmptyPosition().stream()
							.filter(emptyPositionType -> emptyPositionType.getEmptyPositionIdentification().equals(answerId))
							.collect(MoreCollectors.toOptional());

					emptyPosition.ifPresent(_ -> {
						final ElectionRawDataType.BallotPosition ballotPosition = new ElectionRawDataType.BallotPosition()
								.withIsEmpty(true);
						ballotPositions.add(ballotPosition);

						updateRemainingActualVotingOptions(actualSelectedVotingOption, "empty position", mustUpdateRemainingActualVotingOptions);
					});

					final Optional<WriteInPositionType> writeInPosition = electionInformationType.getWriteInPosition().stream()
							.filter(writeInPositionType -> writeInPositionType.getWriteInPositionIdentification().equals(answerId))
							.collect(MoreCollectors.toOptional());

					writeInPosition.ifPresent(_ -> {
						final ElectionRawDataType.BallotPosition.Candidate ballotCandidate = new ElectionRawDataType.BallotPosition.Candidate()
								.withWriteIn(decodedWriteInVotesPerVoter.get(writeInIndex.getAndIncrement()));

						final ElectionRawDataType.BallotPosition ballotPosition = new ElectionRawDataType.BallotPosition()
								.withCandidate(ballotCandidate);
						ballotPositions.add(ballotPosition);

						updateRemainingActualVotingOptions(actualSelectedVotingOption, "write-in position", mustUpdateRemainingActualVotingOptions);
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

	private static void updateRemainingActualVotingOptions(final ActualVotingOption actualVotingOption, final String optionType,
			final boolean mustUpdate) {
		if (mustUpdate) {
			checkState(actualVotingOptionsCounts.containsKey(actualVotingOption), "Unknown actual voting option for %s. [actual voting option: %s]",
					optionType, actualVotingOption);
			actualVotingOptionsCounts.compute(actualVotingOption, (_, v) -> {
				checkState(v != null && v > 0, "No more remaining actual voting options for %s. [actual voting option: %s]", optionType,
						actualVotingOption);
				return --v;
			});
		}
	}

	private record ElectionGroupBallotRawDataAndInvalidVotes(
			List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> electionGroupBallotRawData,
			long numberOfInvalidVotes) {
	}

	private record PayloadAndDois(TallyComponentVotesPayload payload, List<String> doiIds) {
	}

	private record ElectionRawDataOrInvalid(ElectionRawDataType electionRawDataType, int lastWriteInIndex, boolean isInvalidBallot) {
	}
}
