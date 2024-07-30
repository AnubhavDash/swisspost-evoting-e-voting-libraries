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

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import com.google.common.collect.MoreCollectors;
import com.google.common.collect.Streams;

import ch.ech.xmlns.ech_0058._5.HeaderType;
import ch.ech.xmlns.ech_0058._5.SendingApplicationType;
import ch.ech.xmlns.ech_0155._4.AnswerOptionIdentificationType;
import ch.ech.xmlns.ech_0222._1.Delivery;
import ch.ech.xmlns.ech_0222._1.ElectionRawDataType;
import ch.ech.xmlns.ech_0222._1.EventRawDataDelivery;
import ch.ech.xmlns.ech_0222._1.RawDataType;
import ch.ech.xmlns.ech_0222._1.ReportingBodyType;
import ch.ech.xmlns.ech_0222._1.VoteRawDataType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotVoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.Results;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.VoteType;

public class RawDataDeliveryMapper {

	private RawDataDeliveryMapper() {
		// Intentionally left blank.
	}

	/**
	 * @param configuration the configuration of the event.
	 * @param decrypt       the evoting-decrypt.
	 * @return the eCH-0222.
	 */
	public static Delivery createECH0222(final String electionEventId, final Configuration configuration, final Results decrypt) {
		final Delivery deliveryResult = new Delivery();

		deliveryResult.setDeliveryHeader(createDeliveryHeader(electionEventId));
		deliveryResult.setRawDataDelivery(createRawDataDelivery(configuration, decrypt));

		return deliveryResult;
	}

	private static HeaderType createDeliveryHeader(final String electionEventId) {
		return new HeaderType()
				.withSenderId("http://www.post.ch")
				.withMessageId(electionEventId)
				.withMessageType("http://www.post.ch")
				.withSendingApplication(createSendingApplication())
				.withMessageDate(currentXMLGregorianCalendar())
				.withAction("1")
				.withTestDeliveryFlag(false);
	}

	private static EventRawDataDelivery createRawDataDelivery(final Configuration configuration, final Results decrypt) {

		final EventRawDataDelivery eventRawDataDelivery = new EventRawDataDelivery();

		eventRawDataDelivery.setReportingBody(createReportingBody());
		eventRawDataDelivery.setRawData(createRawData(configuration, decrypt));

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
		reportingBody.setCreationDateTime(currentXMLGregorianCalendar());

		return reportingBody;
	}

	private static RawDataType createRawData(final Configuration configuration, final Results decrypt) {
		final RawDataType rawDataType = new RawDataType();

		rawDataType.setContestIdentification(decrypt.getContestIdentification());
		rawDataType.setCountingCircleRawData(createCountingCircleRawData(configuration, decrypt));

		return rawDataType;
	}

	private static List<RawDataType.CountingCircleRawData> createCountingCircleRawData(final Configuration configuration, final Results decrypt) {

		final Map<String, List<VoteType>> mappingDecryptVoteToEch0222 = mappingDecryptVoteToEch0222(decrypt);
		final Map<String, List<ElectionGroupType>> mappingDecryptElectionToEch0222 = mappingDecryptElectionGroupToEch0222(decrypt);

		final List<String> allCountingCircles = new ArrayList<>(mappingDecryptVoteToEch0222.keySet());
		allCountingCircles.addAll(mappingDecryptElectionToEch0222.keySet());

		return allCountingCircles.stream()
				.distinct()
				.map(ccid -> {
					final RawDataType.CountingCircleRawData countingCircleRawData = new RawDataType.CountingCircleRawData();
					countingCircleRawData.setCountingCircleId(ccid);

					if (mappingDecryptVoteToEch0222.get(ccid) != null) {
						countingCircleRawData.setVoteRawData(createVoteRawData(configuration, mappingDecryptVoteToEch0222.get(ccid), ccid));
					}

					if (mappingDecryptElectionToEch0222.get(ccid) != null) {
						countingCircleRawData.setElectionGroupBallotRawData(
								createElectionGroupBallotRawData(configuration, mappingDecryptElectionToEch0222.get(ccid)));
					}

					return countingCircleRawData;
				})
				.toList();
	}

	private static List<VoteRawDataType> createVoteRawData(final Configuration configuration, final List<VoteType> votes,
			final String countingCircleId) {

		return votes.stream()
				.map(vote -> {
					final Optional<ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType> voteConfig = configuration.getContest()
							.getVoteInformation().stream().parallel()
							.map(VoteInformationType::getVote)
							.filter(vt -> vt.getVoteIdentification().equals(vote.getVoteIdentification()))
							.findFirst();

					if (voteConfig.isEmpty()) {
						throw new IllegalStateException(String.format("voteConfig not found. [countingCircleId: %s]", countingCircleId));
					} else {
						final VoteRawDataType voteRawDataType = new VoteRawDataType();
						voteRawDataType.setVoteIdentification(vote.getVoteIdentification());
						voteRawDataType.setBallotRawData(createVoteBallotRawData(vote, voteConfig.get()));
						return voteRawDataType;
					}
				})
				.filter(voteRawDataType -> !voteRawDataType.getBallotRawData().isEmpty())
				.toList();
	}

	private static List<RawDataType.CountingCircleRawData.ElectionGroupBallotRawData> createElectionGroupBallotRawData(
			final Configuration configuration, final List<ElectionGroupType> electionGroups) {

		return electionGroups.stream()
				.flatMap(electionGroup -> electionGroup.getBallot().stream()
						.map(electionGroupBallot -> createElectionGroupBallot(electionGroup.getElectionGroupIdentification(),
								electionGroupBallot.getBallotElection(), configuration)))
				.filter(electionGroupBallotRawData -> !electionGroupBallotRawData.getElectionRawData().isEmpty())
				.toList();
	}

	private static RawDataType.CountingCircleRawData.ElectionGroupBallotRawData createElectionGroupBallot(final String electionGroupIdentification,
			final List<BallotElectionType> ballotElectionTypes, final Configuration configuration) {

		final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroupBallotRawData = new RawDataType.CountingCircleRawData.ElectionGroupBallotRawData();
		electionGroupBallotRawData.setElectionGroupIdentification(electionGroupIdentification);

		final List<ElectionRawDataType> elections = ballotElectionTypes.stream()
				.map(ballotElectionType -> createElectionRawData(configuration, ballotElectionType.getElectionIdentification(), ballotElectionType))
				.toList();

		electionGroupBallotRawData.setElectionRawData(elections);

		return electionGroupBallotRawData;
	}

	private static ElectionRawDataType createElectionRawData(final Configuration configuration, final String electionIdentification,
			final BallotElectionType ballotElectionType) {

		final ElectionRawDataType election = new ElectionRawDataType();

		election.setElectionIdentification(electionIdentification);
		election.setBallotRawData(createElectionBallotRawData(ballotElectionType, configuration, electionIdentification));

		return election;
	}

	private static List<VoteRawDataType.BallotRawData> createVoteBallotRawData(final VoteType voteType,
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType voteConfig) {

		return voteType.getBallot().stream()
				.flatMap(ballotVote -> {
					final Map<String, VoteRawDataType.BallotRawData> ballotRawDataMap = new HashMap<>();

					for (final String answerId : ballotVote.getChosenAnswerIdentification()) {
						final String questionId = findQuestionIdentification(answerId, voteConfig);
						final Integer answerType = findAnswerType(answerId, voteConfig);
						final String ballotIdentification = findBallotIdentificationFromQuestionIdentification(questionId, voteConfig);

						final VoteRawDataType.BallotRawData ballotRawData = ballotRawDataMap.computeIfAbsent(ballotIdentification,
								key -> new VoteRawDataType.BallotRawData()
										.withBallotIdentification(key)
										.withBallotCasted(new VoteRawDataType.BallotRawData.BallotCasted()));

						final VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData questionRawData = new VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData();
						questionRawData.setQuestionIdentification(questionId);

						final VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData.Casted castedAnswer = new VoteRawDataType.BallotRawData.BallotCasted.QuestionRawData.Casted();
						castedAnswer.setCastedVote(BigInteger.valueOf(answerType));
						castedAnswer.setAnswerOptionIdentification(createAnswerOptionIdentification(answerId, answerType, voteConfig));
						questionRawData.setCasted(castedAnswer);

						ballotRawData.getBallotCasted().getQuestionRawData().add(questionRawData);
					}

					return ballotRawDataMap.values().stream();
				})
				.toList();
	}

	private static AnswerOptionIdentificationType createAnswerOptionIdentification(final String answerId, final Integer answerType,
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType voteConfig) {

		final AnswerOptionIdentificationType answerOptionIdentificationType = new AnswerOptionIdentificationType();

		answerOptionIdentificationType.setAnswerIdentification(answerId);
		answerOptionIdentificationType.setAnswerSequenceNumber(BigInteger.valueOf(answerType));
		answerOptionIdentificationType.setAnswerTextInformation(createAnswerTextInformation(answerId, voteConfig));

		return answerOptionIdentificationType;
	}

	private static List<AnswerOptionIdentificationType.AnswerTextInformation> createAnswerTextInformation(final String answerId,
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType voteConfig) {

		final Optional<StandardAnswerType> answer = voteConfig.getBallot().stream().parallel()
				.flatMap(ballotType -> Streams.concat(
						ballotType.getStandardBallot() != null ? ballotType.getStandardBallot().getAnswer().stream() : Stream.empty(),
						ballotType.getVariantBallot() != null ? ballotType.getVariantBallot().getStandardQuestion().stream()
								.map(StandardQuestionType::getAnswer)
								.flatMap(Collection::stream) : Stream.empty()
				))
				.filter(standardAnswer -> standardAnswer.getAnswerIdentification().equals(answerId))
				.findFirst();

		if (answer.isPresent()) {
			return answer.get().getAnswerInfo().stream()
					.map(answerInformation -> {
						final AnswerOptionIdentificationType.AnswerTextInformation answerTextInformation = new AnswerOptionIdentificationType.AnswerTextInformation();
						answerTextInformation.setLanguage(answerInformation.getLanguage().value());
						answerTextInformation.setAnswerText(answerInformation.getAnswer());
						return answerTextInformation;
					})
					.toList();
		} else {
			final Optional<TiebreakAnswerType> tieAnswer = voteConfig.getBallot().stream().parallel()
					.map(BallotType::getVariantBallot)
					.filter(Objects::nonNull)
					.map(VariantBallotType::getTieBreakQuestion)
					.flatMap(Collection::stream)
					.map(TieBreakQuestionType::getAnswer)
					.flatMap(Collection::stream)
					.filter(a -> a.getAnswerIdentification().equals(answerId))
					.findFirst();

			if (tieAnswer.isPresent()) {
				return tieAnswer.get().getAnswerInfo().stream()
						.map(answerInformation -> {
							final AnswerOptionIdentificationType.AnswerTextInformation answerTextInformation = new AnswerOptionIdentificationType.AnswerTextInformation();
							answerTextInformation.setLanguage(answerInformation.getLanguage().value());
							answerTextInformation.setAnswerText(answerInformation.getAnswer());
							return answerTextInformation;
						})
						.toList();
			} else {
				throw new IllegalStateException(String.format("Unable to find answer. [answerId: %s]", answerId));
			}
		}
	}

	private static List<ElectionRawDataType.BallotRawData> createElectionBallotRawData(final BallotElectionType ballotElection,
			final Configuration configuration, final String electionIdentification) {

		final List<ElectionRawDataType.BallotRawData> ballotRawDatas = new ArrayList<>();
		final ElectionRawDataType.BallotRawData result = new ElectionRawDataType.BallotRawData();

		final List<ElectionRawDataType.BallotRawData.BallotPosition> ballotPositions = createBallotPosition(configuration, ballotElection,
				electionIdentification);
		result.setBallotPosition(ballotPositions);
		result.setListRawData(createListRawData(configuration, ballotElection, electionIdentification));

		final ElectionInformationType electionInformationType = configuration.getContest().getElectionGroupBallot().stream().parallel()
				.flatMap(electionGroupBallotType -> electionGroupBallotType.getElectionInformation().stream())
				.filter(electionInformation -> electionInformation.getElection().getElectionIdentification().equals(electionIdentification))
				.collect(MoreCollectors.onlyElement());

		final boolean isUnchanged;
		final String chosenListIdentification = ballotElection.getChosenListIdentification();
		// If there is no list, the changed/unchanged information is not relevant.
		if (chosenListIdentification != null) {
			// For the empty list case.
			final EmptyListType emptyList = electionInformationType.getEmptyList();
			if (chosenListIdentification.equals(emptyList.getListIdentification())) {
				final int numberOfMandates = electionInformationType.getElection().getNumberOfMandates();
				isUnchanged = ballotPositions.size() == numberOfMandates &&
						ballotPositions.stream()
								// If a candidate has been put on the empty list, the isEmpty field is null.
								.allMatch(ballotPosition -> Optional.ofNullable(ballotPosition.isIsEmpty()).orElse(false));
			} else {
				final ListType listType = electionInformationType.getList().stream()
						.filter(li -> li.getListIdentification().equals(chosenListIdentification))
						.collect(MoreCollectors.onlyElement());

				final List<String> configCandidatesIdentifications = listType.getCandidatePosition().stream()
						.map(CandidatePositionType::getCandidateIdentification)
						// Ignore empty positions.
						.filter(Objects::nonNull)
						// Sort lexicographically for lists comparison, ignoring permutations.
						.sorted()
						.toList();
				final List<String> decryptCandidatesIdentifications = ballotPositions.stream()
						// Ignore empty positions.
						.filter(ballotPosition -> !Optional.ofNullable(ballotPosition.isIsEmpty()).orElse(false))
						.map(ElectionRawDataType.BallotRawData.BallotPosition::getCandidate)
						.map(ElectionRawDataType.BallotRawData.BallotPosition.Candidate::getCandidateIdentification)
						// Sort lexicographically for lists comparison, ignoring permutations.
						.sorted()
						.toList();
				isUnchanged = configCandidatesIdentifications.equals(decryptCandidatesIdentifications);
			}

			result.setIsUnchangedBallot(isUnchanged);
		}

		ballotRawDatas.add(result);
		return ballotRawDatas;
	}

	private static List<ElectionRawDataType.BallotRawData.BallotPosition> createBallotPosition(final Configuration configuration,
			final BallotElectionType ballotElectionType, final String electionIdentification) {

		final List<ElectionRawDataType.BallotRawData.BallotPosition> ballotPositions = new ArrayList<>();

		ballotElectionType.getChosenCandidateIdentification().forEach(chosenCandidateIdentification -> {
			final ElectionRawDataType.BallotRawData.BallotPosition ballotPosition = new ElectionRawDataType.BallotRawData.BallotPosition();

			final Optional<CandidateType> candidate = configuration.getContest().getElectionGroupBallot().stream().parallel()
					.flatMap(electionGroupBallotType -> electionGroupBallotType.getElectionInformation().stream())
					.filter(electionInformation -> electionInformation.getElection().getElectionIdentification().equals(electionIdentification))
					.map(ElectionInformationType::getCandidate)
					.flatMap(Collection::stream)
					.filter(ca -> ca.getCandidateIdentification().equals(chosenCandidateIdentification))
					.findFirst();

			if (candidate.isEmpty()) {
				throw new IllegalStateException(
						String.format("Candidate not found. [chosenCandidateIdentification: %s", chosenCandidateIdentification));
			} else {
				ballotPosition.setCandidate(createCandidate(candidate.get()));
				ballotPositions.add(ballotPosition);
			}
		});

		// Currently the chosenCandidateListIdentification represents the emptyPositionIdentification because the actual voting options do not use the
		// candidateListIdentification yet.
		ballotElectionType.getChosenCandidateListIdentification().forEach(emptyPositionIdentification -> {
			final ElectionRawDataType.BallotRawData.BallotPosition ballotPosition = new ElectionRawDataType.BallotRawData.BallotPosition();

			final Optional<EmptyPositionType> emptyPosition = configuration.getContest().getElectionGroupBallot().stream().parallel()
					.flatMap(electionGroupBallotType -> electionGroupBallotType.getElectionInformation().stream())
					.filter(electionInformation -> electionInformation.getElection().getElectionIdentification().equals(electionIdentification))
					.map(ElectionInformationType::getEmptyList)
					.map(EmptyListType::getEmptyPosition)
					.flatMap(Collection::stream)
					.filter(emptyPositionType -> emptyPositionType.getEmptyPositionIdentification().equals(emptyPositionIdentification))
					.findFirst();

			if (emptyPosition.isEmpty()) {
				throw new IllegalStateException(String.format("No EmptyPosition found. [emptyPositionIdentification: %s]",
						emptyPositionIdentification));
			} else {
				ballotPosition.setIsEmpty(true);
				ballotPositions.add(ballotPosition);
			}
		});

		ballotElectionType.getChosenWriteInsCandidateValue().forEach(chosenWriteInsCandidateValue -> {
			final ElectionRawDataType.BallotRawData.BallotPosition ballotPosition = new ElectionRawDataType.BallotRawData.BallotPosition();
			ballotPosition.setCandidate(createCandidate(chosenWriteInsCandidateValue));
			ballotPositions.add(ballotPosition);
		});

		return ballotPositions;
	}

	private static ElectionRawDataType.BallotRawData.BallotPosition.Candidate createCandidate(final CandidatePositionType candidatePosition) {
		final ElectionRawDataType.BallotRawData.BallotPosition.Candidate candidate = new ElectionRawDataType.BallotRawData.BallotPosition.Candidate();
		candidate.setCandidateIdentification(candidatePosition.getCandidateIdentification());
		candidate.setCandidateReferenceOnPosition(candidatePosition.getCandidateReferenceOnPosition());
		return candidate;
	}

	private static ElectionRawDataType.BallotRawData.BallotPosition.Candidate createCandidate(final CandidateType configCandidate) {
		final ElectionRawDataType.BallotRawData.BallotPosition.Candidate candidate = new ElectionRawDataType.BallotRawData.BallotPosition.Candidate();
		candidate.setCandidateIdentification(configCandidate.getCandidateIdentification());
		candidate.setCandidateReferenceOnPosition(configCandidate.getReferenceOnPosition());
		return candidate;
	}

	private static ElectionRawDataType.BallotRawData.BallotPosition.Candidate createCandidate(final String writeIn) {
		final ElectionRawDataType.BallotRawData.BallotPosition.Candidate candidate = new ElectionRawDataType.BallotRawData.BallotPosition.Candidate();
		candidate.setWriteIn(writeIn);
		return candidate;
	}

	private static ElectionRawDataType.BallotRawData.ListRawData createListRawData(final Configuration configuration,
			final BallotElectionType ballotElectionType, final String electionIdentification) {

		if (ballotElectionType.getChosenListIdentification() != null) {
			final Optional<ListType> list = configuration.getContest().getElectionGroupBallot().stream().parallel()
					.flatMap(electionGroupBallotType -> electionGroupBallotType.getElectionInformation().stream())
					.filter(electionInformation -> electionInformation.getElection().getElectionIdentification().equals(electionIdentification))
					.map(ElectionInformationType::getList)
					.flatMap(Collection::stream)
					.filter(li -> li.getListIdentification().equals(ballotElectionType.getChosenListIdentification()))
					.findFirst();

			if (list.isPresent()) {
				final ElectionRawDataType.BallotRawData.ListRawData listRawData = new ElectionRawDataType.BallotRawData.ListRawData();
				listRawData.setListIdentification(list.get().getListIdentification());
				return listRawData;
			} else {
				final Optional<EmptyListType> emptyList = configuration.getContest().getElectionGroupBallot().stream().parallel()
						.flatMap(electionGroupBallotType -> electionGroupBallotType.getElectionInformation().stream())
						.filter(electionInformation -> electionInformation.getElection().getElectionIdentification().equals(electionIdentification))
						.map(ElectionInformationType::getEmptyList)
						.filter(li -> li.getListIdentification().equals(ballotElectionType.getChosenListIdentification()))
						.findFirst();
				if (emptyList.isPresent()) {
					final ElectionRawDataType.BallotRawData.ListRawData listRawData = new ElectionRawDataType.BallotRawData.ListRawData();
					listRawData.setListIdentification(emptyList.get().getListIdentification());
					return listRawData;
				} else {
					throw new IllegalStateException(String.format("No list present in configuration. [chosenListIdentification: %s]",
							ballotElectionType.getChosenListIdentification()));
				}
			}
		}

		return null;
	}

	private static Map<String, List<VoteType>> mappingDecryptVoteToEch0222(final Results decrypt) {
		return decrypt.getBallotsBox().stream()
				.flatMap(ballotBoxType -> ballotBoxType.getCountingCircle().stream())
				.map(countingCircleType -> new AbstractMap.SimpleEntry<>(
						countingCircleType.getCountingCircleIdentification(),
						countingCircleType.getDomainOfInfluence().stream()
								.flatMap(domainOfInfluenceType -> domainOfInfluenceType.getVote().stream())
								.toList()))
				.collect(Collectors.toMap(
						AbstractMap.SimpleEntry::getKey,
						AbstractMap.SimpleEntry::getValue,
						(final List<VoteType> l1, final List<VoteType> l2) -> {
							final List<VoteType> merged = new ArrayList<>(l1);
							merged.addAll(l2);
							return new ArrayList<>(
									merged.stream()
											.map(voteType -> new AbstractMap.SimpleEntry<>(voteType.getVoteIdentification(), voteType))
											.collect(Collectors.toMap(
													AbstractMap.SimpleEntry::getKey,
													AbstractMap.SimpleEntry::getValue,
													(final VoteType v1, final VoteType v2) -> {
														final List<BallotVoteType> ballotVoteTypes = new ArrayList<>(v1.getBallot());
														ballotVoteTypes.addAll(new ArrayList<>(v2.getBallot()));
														final VoteType voteType = new VoteType();
														voteType.setVoteIdentification(v1.getVoteIdentification());
														voteType.setBallot(ballotVoteTypes);
														return voteType;
													}))
											.values());
						}));
	}

	private static Map<String, List<ElectionGroupType>> mappingDecryptElectionGroupToEch0222(final Results decrypt) {
		return decrypt.getBallotsBox().stream()
				.flatMap(ballotBoxType -> ballotBoxType.getCountingCircle().stream())
				.map(countingCircleType -> new AbstractMap.SimpleEntry<>(
						countingCircleType.getCountingCircleIdentification(),
						countingCircleType.getDomainOfInfluence().stream()
								.flatMap(domainOfInfluenceType -> domainOfInfluenceType.getElectionGroup().stream())
								.toList()))
				.collect(Collectors.toMap(
						AbstractMap.SimpleEntry::getKey,
						AbstractMap.SimpleEntry::getValue,
						(final List<ElectionGroupType> l1, final List<ElectionGroupType> l2) -> {
							final List<ElectionGroupType> merged = new ArrayList<>(l1);
							merged.addAll(l2);
							return merged;
						}));
	}

	private static Integer findAnswerType(final String answerId,
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType voteConfig) {
		final Optional<StandardAnswerType> answer = voteConfig.getBallot().stream().parallel()
				.flatMap(ballotType -> Streams.concat(
						ballotType.getStandardBallot() != null ? ballotType.getStandardBallot().getAnswer().stream() : Stream.empty(),
						ballotType.getVariantBallot() != null ? ballotType.getVariantBallot().getStandardQuestion().stream()
								.map(StandardQuestionType::getAnswer)
								.flatMap(Collection::stream) : Stream.empty()
				))
				.filter(standardAnswer -> standardAnswer.getAnswerIdentification().equals(answerId))
				.findFirst();

		if (answer.isPresent()) {
			return answer.get().getAnswerPosition();
		} else {
			final Optional<TiebreakAnswerType> answerTiebreak = voteConfig.getBallot().stream().parallel()
					.map(BallotType::getVariantBallot)
					.filter(Objects::nonNull)
					.map(VariantBallotType::getTieBreakQuestion)
					.flatMap(Collection::stream)
					.map(TieBreakQuestionType::getAnswer)
					.flatMap(Collection::stream)
					.filter(a -> a.getAnswerIdentification().equals(answerId))
					.findFirst();

			if (answerTiebreak.isPresent()) {
				return answerTiebreak.get().getAnswerPosition();
			} else {
				throw new IllegalStateException(String.format("Error mapping answerType. [answerId: %s]", answerId));
			}
		}
	}

	private static String findQuestionIdentification(final String answerId,
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType voteConfig) {
		final Optional<StandardBallotType> question = voteConfig.getBallot().stream().parallel()
				.map(BallotType::getStandardBallot)
				.filter(Objects::nonNull)
				.filter(standardBallot -> standardBallot.getAnswer().stream()
						.anyMatch(standardAnswer -> standardAnswer.getAnswerIdentification().equals(answerId)))
				.findFirst();

		if (question.isPresent()) {
			return question.get().getQuestionIdentification();
		} else {
			final Optional<StandardQuestionType> standQuestion = voteConfig.getBallot().stream().parallel()
					.map(BallotType::getVariantBallot)
					.filter(Objects::nonNull)
					.map(VariantBallotType::getStandardQuestion)
					.flatMap(Collection::stream)
					.filter(standardQuestion -> standardQuestion.getAnswer().stream()
							.anyMatch(standardAnswer -> standardAnswer.getAnswerIdentification().equals(answerId)))
					.findFirst();

			if (standQuestion.isPresent()) {
				return standQuestion.get().getQuestionIdentification();
			} else {
				final Optional<TieBreakQuestionType> tieQuestion = voteConfig.getBallot().stream().parallel()
						.map(BallotType::getVariantBallot)
						.filter(Objects::nonNull)
						.map(VariantBallotType::getTieBreakQuestion)
						.flatMap(Collection::stream)
						.filter(tieBreakQuestion -> tieBreakQuestion.getAnswer()
								.stream().anyMatch(tiebreakAnswer -> tiebreakAnswer.getAnswerIdentification().equals(answerId)))
						.findFirst();

				if (tieQuestion.isPresent()) {
					return tieQuestion.get().getQuestionIdentification();
				} else {
					throw new IllegalStateException(String.format("QuestionIdentification not found. [answerId: %s]", answerId));
				}
			}
		}
	}

	private static String findBallotIdentificationFromQuestionIdentification(final String questionId,
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType voteConfig) {
		return voteConfig.getBallot().stream()
				.parallel()
				.filter(ballotType -> {
					if (ballotType.getStandardBallot() != null) {
						return questionId.equals(ballotType.getStandardBallot().getQuestionIdentification());
					} else {
						return Stream.concat(
										ballotType.getVariantBallot().getStandardQuestion().stream().map(StandardQuestionType::getQuestionIdentification),
										ballotType.getVariantBallot().getTieBreakQuestion().stream().map(TieBreakQuestionType::getQuestionIdentification))
								.anyMatch(questionId::equals);
					}
				}).findFirst()
				.orElseThrow(() -> new IllegalStateException(String.format("BallotIdentification not found. [questionId: %s]", questionId)))
				.getBallotIdentification();
	}

	private static XMLGregorianCalendar currentXMLGregorianCalendar() {
		try {
			return DatatypeFactory.newInstance().newXMLGregorianCalendar(LocalDateTime.now().toString());
		} catch (final DatatypeConfigurationException e) {
			throw new IllegalStateException("Could not instantiate message date.", e);
		}
	}

}
