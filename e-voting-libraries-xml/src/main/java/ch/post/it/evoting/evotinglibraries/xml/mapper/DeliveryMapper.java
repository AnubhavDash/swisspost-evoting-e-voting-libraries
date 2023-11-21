/*
 * (c) Copyright 2023 Swiss Post Ltd.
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

import static com.google.common.base.Preconditions.checkState;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.google.common.collect.MoreCollectors;

import ch.ech.xmlns.ech_0058._5.HeaderType;
import ch.ech.xmlns.ech_0058._5.SendingApplicationType;
import ch.ech.xmlns.ech_0110._4.BallotResultType;
import ch.ech.xmlns.ech_0110._4.CandidateInformationType;
import ch.ech.xmlns.ech_0110._4.CandidateListResultType;
import ch.ech.xmlns.ech_0110._4.CandidateResultType;
import ch.ech.xmlns.ech_0110._4.CountOfVotersInformationType;
import ch.ech.xmlns.ech_0110._4.CountingCircleResultsType;
import ch.ech.xmlns.ech_0110._4.Delivery;
import ch.ech.xmlns.ech_0110._4.ElectionGroupResultsType;
import ch.ech.xmlns.ech_0110._4.ElectionResultType;
import ch.ech.xmlns.ech_0110._4.EventResultDelivery;
import ch.ech.xmlns.ech_0110._4.ListInformationType;
import ch.ech.xmlns.ech_0110._4.ListResultsType;
import ch.ech.xmlns.ech_0110._4.ReportingBodyType;
import ch.ech.xmlns.ech_0110._4.ResultDetailType;
import ch.ech.xmlns.ech_0110._4.StandardBallotResultType;
import ch.ech.xmlns.ech_0110._4.VariantBallotResultType;
import ch.ech.xmlns.ech_0110._4.VoteResultType;
import ch.ech.xmlns.ech_0110._4.VotingCardsInformationType;
import ch.ech.xmlns.ech_0155._4.BallotDescriptionInformationType;
import ch.ech.xmlns.ech_0155._4.BallotQuestionType;
import ch.ech.xmlns.ech_0155._4.ContestType;
import ch.ech.xmlns.ech_0155._4.CountingCircleType;
import ch.ech.xmlns.ech_0155._4.ElectionDescriptionInformationType;
import ch.ech.xmlns.ech_0155._4.ElectionGroupDescriptionType;
import ch.ech.xmlns.ech_0155._4.ElectionType;
import ch.ech.xmlns.ech_0155._4.TieBreakQuestionType;
import ch.ech.xmlns.ech_0155._4.TieBreakQuestionType.TieBreakQuestionInfo;
import ch.ech.xmlns.ech_0155._4.VoteDescriptionInformationType;
import ch.ech.xmlns.ech_0155._4.VoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationObjectType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionDescriptionInformationType.ElectionDescriptionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.RegisterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotBoxType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.BallotVoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.DomainOfInfluenceType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.Results;

/**
 * Maps to {@link ch.ech.xmlns.ech_0110._4.Delivery}.
 */
@Mapper
public interface DeliveryMapper {

	DeliveryMapper INSTANCE = Mappers.getMapper(DeliveryMapper.class);

	BigInteger PROPORTIONAL = BigInteger.ONE;
	BigInteger MAJORAL = BigInteger.valueOf(2);

	String BLANK_STR = "BLANK";
	String EMPTY_STR = "EMPTY";
	String NO_STR = "NO";
	String YES_STR = "YES";
	String DUMMY_STR = "DUMMY";

	@Mapping(target = "EVotingPeriod.EVotingPeriodFrom", source = "contestType.evotingFromDate")
	@Mapping(target = "EVotingPeriod.EVotingPeriodTill", source = "contestType.evotingToDate")
	ContestType mapToContestInformation(final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType contestType);

	VoteDescriptionInformationType mapToVoteDescription(
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteDescriptionInformationType voteDescriptionInformationType);

	@Mapping(target = "electionDescriptionInfo", source = "electionGroupDescriptionInfo")
	ElectionGroupDescriptionType mapToElectionGroupDescription(final ElectionGroupDescriptionInformationType electionGroupDescriptionInfo);

	@Mapping(target = "electionDescriptionShort", source = "electionGroupDescriptionShort")
	@Mapping(target = "electionDescription", source = "electionGroupDescription")
	ElectionDescriptionInformationType.ElectionDescriptionInfo electionGroupDescriptionInfoToElectionDescriptionInfo(
			ElectionGroupDescriptionInformationType.ElectionGroupDescriptionInfo electionGroupDescriptionInfo);

	BallotDescriptionInformationType mapToBallotDescriptionInformation(
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotDescriptionInformationType ballotDescriptionInformationType);

	BallotQuestionType mapToBallotQuestion(final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType ballotQuestionType);

	@Mapping(target = "language", source = "ballotQuestionInfo.language")
	@Mapping(target = "tieBreakQuestionTitle", source = "ballotQuestionInfo.ballotQuestionTitle")
	@Mapping(target = "tieBreakQuestion", source = "ballotQuestionInfo.ballotQuestion")
	TieBreakQuestionInfo mapToTieBreakQuestionInfo(
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType.BallotQuestionInfo ballotQuestionInfo);

	ElectionType mapToElectionType(final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType electionType);

	@Mapping(target = "candidateReference", source = "candidateType.referenceOnPosition")
	@Mapping(target = "officialCandidateYesNo", expression = "java(candidateType.getCandidateIdentification() != null)")
	CandidateInformationType mapToCandidateInformationType(
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType candidateType);

	ListInformationType mapToListInformationType(final ListType listType);

	ElectionDescriptionInformationType.ElectionDescriptionInfo mapToElectionGroupDescription(
			final ElectionDescriptionInfo electionDescriptionInfo);

	default Delivery map(final String electionEventId, final Configuration configuration, final Results results,
			final List<AuthorizationType> authorizationTypes) {

		return new Delivery()
				.withDeliveryHeader(mapToDeliveryHeader(electionEventId))
				.withResultDelivery(mapToResultDelivery(configuration, results, authorizationTypes));
	}

	private static HeaderType mapToDeliveryHeader(final String electionEventId) {

		final XMLGregorianCalendar messageDate;
		try {
			messageDate = DatatypeFactory.newInstance().newXMLGregorianCalendar(LocalDateTime.now().toString());
		} catch (final DatatypeConfigurationException e) {
			throw new IllegalStateException("Could not instantiate message date.", e);
		}

		return new HeaderType()
				.withSenderId("http://www.post.ch")
				.withMessageId(electionEventId)
				.withMessageType("http://www.post.ch")
				.withSendingApplication(new SendingApplicationType()
						.withManufacturer("SwissPost")
						.withProduct("E-Voting")
						.withProductVersion("1"))
				.withMessageDate(messageDate)
				.withAction("1")
				.withTestDeliveryFlag(false);
	}

	private EventResultDelivery mapToResultDelivery(final Configuration configuration, final Results results,
			final List<AuthorizationType> authorizationTypes) {

		return new EventResultDelivery()
				.withReportingBody(mapToReportingBodyType())
				.withContestInformation(mapToContestInformation(configuration.getContest()))
				.withCountingCircleResults(mapToCountingCircleResultsTypes(configuration, results, authorizationTypes));
	}

	private ReportingBodyType mapToReportingBodyType() {

		final XMLGregorianCalendar creationDateTime;
		try {
			creationDateTime = DatatypeFactory.newInstance().newXMLGregorianCalendar(LocalDateTime.now().toString());
		} catch (final DatatypeConfigurationException e) {
			throw new IllegalStateException("Could not instantiate message date.", e);
		}

		return new ReportingBodyType()
				.withReportingBodyIdentification("SwissPost")
				.withCreationDateTime(creationDateTime);
	}

	/**
	 * From the {@link AuthorizationType}s map to the {@link CountingCircleResultsType}s. Each {@link AuthorizationType} has multiple
	 * {@link AuthorizationObjectType}s which define tuples of domain of influence - counting circle.
	 */
	private List<CountingCircleResultsType> mapToCountingCircleResultsTypes(final Configuration configuration, final Results results,
			final List<AuthorizationType> authorizationTypes) {

		record CountingCircleTypeRecord(String id, String name) {
		}

		return authorizationTypes.stream().parallel()
				.sorted(Comparator.comparing(AuthorizationType::getAuthorizationName))
				.map(AuthorizationType::getAuthorizationObject)
				.flatMap(Collection::stream)
				.map(AuthorizationObjectType::getCountingCircle)
				.map(countingCircleType -> new CountingCircleTypeRecord(countingCircleType.getCountingCircleIdentification(),
						countingCircleType.getCountingCircleName()))
				.distinct()
				.map(countingCircleTypeRecord -> new CountingCircleType()
						.withCountingCircleId(countingCircleTypeRecord.id())
						.withCountingCircleName(countingCircleTypeRecord.name()))
				.map(countingCircleType -> new CountingCircleResultsType()
						.withCountingCircle(countingCircleType)
						.withVotingCardsInformation(mapToVotingCardsInformationType(countingCircleType.getCountingCircleId(), results))
						.withVoteResults(mapToVoteResults(configuration, results, countingCircleType.getCountingCircleId(), authorizationTypes))
						.withElectionGroupResults(
								mapToElectionGroupResultsType(configuration, results, countingCircleType.getCountingCircleId(), authorizationTypes))
				)
				.toList();
	}

	private VotingCardsInformationType mapToVotingCardsInformationType(final String countingCircleIdentification, final Results results) {

		// For the specific counting circle identification, given the ballot boxes of the decrypt file
		final BigInteger countOfReceivedValidVotingCardsTotal = BigInteger.valueOf(
				results.getBallotsBox().stream().parallel()
						.map(BallotBoxType::getCountingCircle)
						.flatMap(Collection::stream)
						// filter only ballot boxes having the specific counting circle identification
						.filter(countingCircleType -> countingCircleType.getCountingCircleIdentification().equals(countingCircleIdentification))
						// flat map to have all domain of influences of the counting circle identification
						.map(ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.CountingCircleType::getDomainOfInfluence)
						.flatMap(Collection::stream)
						// keep only the first domain of influence
						.findFirst()
						.map(domainOfInfluenceType -> {
							// get the first vote
							if (!domainOfInfluenceType.getVote().isEmpty()) {
								return domainOfInfluenceType.getVote().get(0).getBallot().size();
							}
							// get the first election
							if (!domainOfInfluenceType.getElection().isEmpty()) {
								return domainOfInfluenceType.getElection().get(0).getBallot().size();
							}
							return 0;
						})
						.orElse(0));

		return new VotingCardsInformationType()
				.withCountOfReceivedValidVotingCardsTotal(countOfReceivedValidVotingCardsTotal)
				// in the context of e-voting there's no vote counted as invalid.
				.withCountOfReceivedInvalidVotingCardsTotal(BigInteger.ZERO);
	}

	private List<VoteResultType> mapToVoteResults(final Configuration configuration, final Results results,
			final String countingCircleIdentification, final List<AuthorizationType> authorizationTypes) {

		final List<VoteInformationType> voteInformationTypes = configuration.getContest().getVoteInformation();
		final RegisterType registerType = configuration.getRegister();

		// For all vote information types
		return voteInformationTypes.stream().parallel()
				.map(VoteInformationType::getVote)
				// filter only the ones with domain of influence in given counting circle
				.filter(voteType ->
						isDomainOfInfluenceInCountingCircle(voteType.getDomainOfInfluence(), countingCircleIdentification, authorizationTypes))
				.map(voteType -> {
					final String domainOfInfluence = voteType.getDomainOfInfluence();

					return new VoteResultType()
							.withVote(new VoteType()
									.withVoteIdentification(voteType.getVoteIdentification())
									.withDomainOfInfluenceIdentification(domainOfInfluence)
									.withVoteDescription(mapToVoteDescription(voteType.getVoteDescription())))
							.withCountOfVotersInformation(new CountOfVotersInformationType()
									.withCountOfVotersTotal(
											getCountOfVotersTotal(registerType, countingCircleIdentification, domainOfInfluence, authorizationTypes)))
							.withBallotResult(mapToBallotResultTypes(voteType, results, countingCircleIdentification));
				})
				.toList();
	}

	private List<ElectionGroupResultsType> mapToElectionGroupResultsType(final Configuration configuration, final Results results,
			final String countingCircleIdentification, final List<AuthorizationType> authorizationTypes) {

		final RegisterType registerType = configuration.getRegister();

		return configuration.getContest().getElectionGroupBallot().stream().parallel()
				.filter(electionGroupBallotType -> isDomainOfInfluenceInCountingCircle(electionGroupBallotType.getDomainOfInfluence(),
						countingCircleIdentification,
						authorizationTypes))
				.map(electionGroupBallotType -> mapToElectionGroupResultsType(results, countingCircleIdentification, authorizationTypes, registerType,
						electionGroupBallotType))
				.toList();
	}

	private ElectionGroupResultsType mapToElectionGroupResultsType(final Results results, final String countingCircleIdentification,
			final List<AuthorizationType> authorizationTypes,
			final RegisterType registerType,
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType electionGroupType) {

		final String domainOfInfluenceIdentification = electionGroupType.getDomainOfInfluence();

		final List<ElectionInformationType> electionInformationTypes = electionGroupType.getElectionInformation().stream().parallel()
				.toList();

		record ElectionGroupInformation(List<BallotElectionTypeExtended> validBallotElectionTypesExtended,
										List<BallotElectionTypeExtended> invalidBallotElectionTypesExtended,
										BigInteger countOfUnaccountedBlankBallots, BigInteger countOfUnaccountedInvalidBallots,
										ElectionResultType electionResult) {

		}

		final List<ElectionGroupInformation> electionGroupInformationList = electionInformationTypes.stream()
				.map(electionInformationType -> {
					final String electionIdentification = electionInformationType.getElection().getElectionIdentification();
					final List<ListType> listTypes = electionInformationType.getList();

					// Compute the list of ballots for the given counting circle, domain of influence and election identification.
					final List<BallotElectionType> ballotElectionTypes =
							results.getBallotsBox().stream().parallel()
									.map(BallotBoxType::getCountingCircle)
									.flatMap(Collection::stream)
									// Keep only entries having same counting circle
									.filter(countingCircleType -> countingCircleType.getCountingCircleIdentification()
											.equals(countingCircleIdentification))
									.map(ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.CountingCircleType::getDomainOfInfluence)
									.flatMap(Collection::stream)
									// Keep only entries having same domain of influence
									.filter(domainOfInfluenceType -> domainOfInfluenceType.getDomainOfInfluenceIdentification()
											.equals(domainOfInfluenceIdentification))
									.map(DomainOfInfluenceType::getElection)
									.flatMap(Collection::stream)
									// Keep only entries having result for the desired election
									.filter(et -> et.getElectionIdentification().equals(electionIdentification))
									.map(ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.ElectionType::getBallot)
									.flatMap(Collection::stream)
									.toList();

					final Integer numberOfMandates = electionInformationType.getElection().getNumberOfMandates();
					final int minimalCandidateSelectionInList = electionInformationType.getElection().getMinimalCandidateSelectionInList();

					final Map<Boolean, List<BallotElectionTypeExtended>> ballotElectionTypeExtendedListMap = toBallotElectionTypeExtendedListMap(
							ballotElectionTypes, listTypes, numberOfMandates, minimalCandidateSelectionInList);

					final List<BallotElectionTypeExtended> validBallotElectionTypesExtended = ballotElectionTypeExtendedListMap.get(true);
					final List<BallotElectionTypeExtended> invalidBallotElectionTypesExtended = ballotElectionTypeExtendedListMap.get(false);

					final BigInteger countOfUnaccountedBlankBallots = getCountOfUnaccountedBlankBallots(validBallotElectionTypesExtended);
					final BigInteger countOfUnaccountedInvalidBallots = BigInteger.valueOf(invalidBallotElectionTypesExtended.size());

					return new ElectionGroupInformation(validBallotElectionTypesExtended, invalidBallotElectionTypesExtended,
							countOfUnaccountedBlankBallots, countOfUnaccountedInvalidBallots,
							mapToElectionResultType(electionInformationType, validBallotElectionTypesExtended));
				}).toList();

		final List<ElectionResultType> electionResultTypes = electionGroupInformationList.stream()
				.map(ElectionGroupInformation::electionResult)
				.toList();

		final Integer totalCountOfValidBallots = electionGroupInformationList.stream()
				.map(ElectionGroupInformation::validBallotElectionTypesExtended)
				.map(List::size)
				.reduce(0, Integer::sum);
		final Integer totalCountOfInvalidBallots = electionGroupInformationList.stream()
				.map(ElectionGroupInformation::invalidBallotElectionTypesExtended)
				.map(List::size)
				.reduce(0, Integer::sum);

		final BigInteger countOfUnaccountedBlankBallots = electionGroupInformationList.stream()
				.map(ElectionGroupInformation::countOfUnaccountedBlankBallots)
				.reduce(BigInteger.ZERO, BigInteger::add);
		final BigInteger countOfUnaccountedInvalidBallots = electionGroupInformationList.stream()
				.map(ElectionGroupInformation::countOfUnaccountedInvalidBallots)
				.reduce(BigInteger.ZERO, BigInteger::add);

		final ElectionGroupResultsType electionGroupResultsType = new ElectionGroupResultsType()
				.withElectionResults(electionResultTypes)
				.withDomainOfInfluenceIdentification(domainOfInfluenceIdentification)
				.withElectionGroupDescription(mapToElectionGroupDescription(electionGroupType.getElectionGroupDescription()))
				.withCountOfVotersInformation(new CountOfVotersInformationType().withCountOfVotersTotal(
						getCountOfVotersTotal(registerType, countingCircleIdentification, domainOfInfluenceIdentification,
								authorizationTypes)))
				.withCountOfReceivedBallotsTotal(new ResultDetailType().withTotal(
						BigInteger.valueOf((long) totalCountOfValidBallots + (long) totalCountOfInvalidBallots)))
				.withCountOfUnaccountedInvalidBallots(new ResultDetailType().withTotal(countOfUnaccountedInvalidBallots))
				.withCountOfUnaccountedBlankBallots(new ResultDetailType().withTotal(countOfUnaccountedBlankBallots))
				.withCountOfUnaccountedBallots(new ResultDetailType()
						.withTotal(countOfUnaccountedBlankBallots.add(countOfUnaccountedInvalidBallots)));

		final BigInteger countOfReceivedBallotsTotal = electionGroupResultsType.getCountOfReceivedBallotsTotal().getTotal();
		final BigInteger countOfUnaccountedBallots = electionGroupResultsType.getCountOfUnaccountedBallots().getTotal();
		return electionGroupResultsType
				.withCountOfAccountedBallots(new ResultDetailType()
						.withTotal(countOfReceivedBallotsTotal.subtract(countOfUnaccountedBallots)));
	}

	private BigInteger getCountOfUnaccountedBlankBallots(final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {
		return BigInteger.valueOf(ballotElectionTypesExtended.stream().parallel()
				.filter(BallotElectionTypeExtended::isBlank)
				.count());
	}

	private ElectionResultType mapToElectionResultType(final ElectionInformationType electionInformationType,
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {
		final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType election = electionInformationType.getElection();
		final BigInteger typeOfElection = election.getTypeOfElection();

		final ElectionResultType electionResultType = new ElectionResultType()
				.withElection(mapToElectionType(election));

		if (PROPORTIONAL.equals(typeOfElection)) {
			return electionResultType
					.withProportionalElection(mapToProportionalElection(typeOfElection, electionInformationType, ballotElectionTypesExtended));
		} else if (MAJORAL.equals(typeOfElection)) {
			return electionResultType
					.withMajoralElection(mapToMajoralElection(typeOfElection, electionInformationType, ballotElectionTypesExtended));
		} else {
			throw new IllegalStateException(String.format("Unknown type of election. [typeOfElection: %s]", typeOfElection));
		}
	}

	private ElectionResultType.ProportionalElection mapToProportionalElection(final BigInteger typeOfElection,
			final ElectionInformationType electionInformationType, final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		final List<CandidateType> candidateTypes = electionInformationType.getCandidate();
		final List<ListType> listTypes = electionInformationType.getList();

		return new ElectionResultType.ProportionalElection()
				.withCountOfChangedBallotsWithPartyAffiliation(
						getCountOfChangedBallotsWithPartyAffiliation(ballotElectionTypesExtended))
				.withCountOfChangedBallotsWithoutPartyAffiliation(
						getCountOfChangedBallotsWithoutPartyAffiliation(ballotElectionTypesExtended))
				.withCountOfEmptyVotesOfChangedBallotsWithoutPartyAffiliation(
						getCountOfEmptyVotesOfChangedBallotsWithoutPartyAffiliation(ballotElectionTypesExtended))
				.withList(mapToListResults(listTypes, ballotElectionTypesExtended))
				.withCandidate(mapToCandidateResultTypes(typeOfElection, listTypes, candidateTypes, ballotElectionTypesExtended));
	}

	private ResultDetailType getCountOfEmptyVotesOfChangedBallotsWithoutPartyAffiliation(
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		return new ResultDetailType()
				.withTotal(BigInteger.valueOf(ballotElectionTypesExtended.stream().parallel()
						.filter(ballotElectionTypeExtended -> ballotElectionTypeExtended.isChangedBallot
								&& !ballotElectionTypeExtended.isWithPartyAffiliation)
						.mapToLong(BallotElectionTypeExtended::emptyVotes)
						.reduce(0, Math::addExact)));
	}

	private ResultDetailType getCountOfChangedBallotsWithoutPartyAffiliation(final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		return new ResultDetailType()
				.withTotal(BigInteger.valueOf(ballotElectionTypesExtended.stream().parallel()
						.filter(ballotElectionTypeExtended -> ballotElectionTypeExtended.isChangedBallot
								&& !ballotElectionTypeExtended.isWithPartyAffiliation)
						.count()));
	}

	private ResultDetailType getCountOfChangedBallotsWithPartyAffiliation(final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		return new ResultDetailType()
				.withTotal(BigInteger.valueOf(ballotElectionTypesExtended.stream().parallel()
						.filter(ballotElectionTypeExtended -> ballotElectionTypeExtended.isChangedBallot
								&& ballotElectionTypeExtended.isWithPartyAffiliation)
						.count()));
	}

	private List<CandidateResultType> mapToCandidateResultTypes(final BigInteger typeOfElection, final List<ListType> listTypes,
			final List<CandidateType> candidateTypes, final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		// (Official) Candidates from the configuration
		final List<CandidateResultType> candidateResultTypes = new ArrayList<>();
		candidateResultTypes.addAll(candidateTypes.stream().parallel()
				.map(candidate -> {
					final String candidateIdentification = candidate.getCandidateIdentification();

					final CandidateResultType candidateResultType = new CandidateResultType()
							.withCandidateInformation(mapToCandidateInformationType(candidate))
							.withListResults(
									mapToCandidateListResults(candidateIdentification, listTypes, ballotElectionTypesExtended));

					return candidateResultType.withCountOfVotesTotal(
							getCountOfVotesTotal(typeOfElection, listTypes, ballotElectionTypesExtended, candidateResultType));
				})
				.toList());

		// Write-ins candidates
		candidateResultTypes.addAll(ballotElectionTypesExtended.stream().parallel()
				.map(ballotElectionTypeExtended -> {
					final List<String> chosenWriteInsCandidateValues = ballotElectionTypeExtended.ballotElectionType.getChosenWriteInsCandidateValue();

					return chosenWriteInsCandidateValues.stream().parallel()
							.map(chosenWriteInsCandidateValue -> new CandidateResultType()
									.withWriteIn(chosenWriteInsCandidateValue)
									.withListResults(listTypes.stream().parallel()
											.map(list -> {

												final boolean isChosenList = list.getListIdentification()
														.equals(ballotElectionTypeExtended.chosenListIdentification);

												return new CandidateListResultType()
														.withListIdentification(list.getListIdentification())
														.withCountOfvotesFromChangedBallots(
																new ResultDetailType().withTotal(isChosenList ? BigInteger.ONE : BigInteger.ZERO))
														.withCountOfvotesFromUnchangedBallots(new ResultDetailType().withTotal(BigInteger.ZERO));
											})
											.toList())
									.withCountOfVotesTotal(BigInteger.ONE)
							)
							.toList();
				})
				.flatMap(Collection::stream)
				.toList());

		// Handle the edge case where we have no predefined candidates and no write-in votes were cast for this ballot box. This case never arises in a productive election event, but might arise in certain test scenarios.
		// The ech0110 doesn't support having no candidateResultType, hence we add a dummy candidate which will not be taken into account.
		if (candidateResultTypes.isEmpty()) {
			final CandidateInformationType dummyCandidateInformation = new CandidateInformationType()
					.withCandidateIdentification(DUMMY_STR)
					.withCandidateReference(DUMMY_STR)
					.withFamilyName(DUMMY_STR)
					.withCallName(DUMMY_STR)
					.withOfficialCandidateYesNo(false);
			final CandidateResultType dummyCandidateResult = new CandidateResultType()
					.withCandidateInformation(dummyCandidateInformation)
					.withCountOfVotesTotal(BigInteger.ZERO);
			candidateResultTypes.add(dummyCandidateResult);
		}

		return Collections.unmodifiableList(candidateResultTypes);
	}

	private BigInteger getCountOfVotesTotal(final BigInteger typeOfElection, final List<ListType> listTypes,
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended, final CandidateResultType candidateResultType) {

		final BigInteger countOfVotesTotal;

		if (PROPORTIONAL.equals(typeOfElection)) {
			record CountOfVotes(BigInteger fromUnchangedBallots, BigInteger fromChangedBallots) {
			}

			final List<CountOfVotes> countOfVotes = candidateResultType.getListResults().stream().parallel()
					.map(listResult -> new CountOfVotes(listResult.getCountOfvotesFromUnchangedBallots().getTotal(),
							listResult.getCountOfvotesFromChangedBallots().getTotal()))
					.toList();

			final BigInteger countOfvotesFromUnchangedBallots = countOfVotes.stream().parallel()
					.map(CountOfVotes::fromUnchangedBallots)
					.reduce(BigInteger.ZERO, BigInteger::add);

			final BigInteger countOfvotesFromChangedBallots = countOfVotes.stream().parallel()
					.map(CountOfVotes::fromChangedBallots)
					.reduce(BigInteger.ZERO, BigInteger::add);

			countOfVotesTotal = countOfvotesFromUnchangedBallots.add(countOfvotesFromChangedBallots);

		} else if (MAJORAL.equals(typeOfElection)) {

			final List<CandidatePositionType> candidatePositionTypes = listTypes.stream().parallel()
					.map(ListType::getCandidatePosition)
					.flatMap(Collection::stream)
					.toList();

			final String candidateIdentification = candidateResultType.getCandidateInformation().getCandidateIdentification();

			countOfVotesTotal = getCountOfVotesTotalWithoutWriteIns(candidateIdentification, ballotElectionTypesExtended, candidatePositionTypes);

		} else {
			throw new IllegalStateException(String.format("Unknown type of election. [typeOfElection: %s]", typeOfElection));
		}

		return countOfVotesTotal;
	}

	private List<ListResultsType> mapToListResults(final List<ListType> listTypes,
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		return listTypes.stream().parallel()
				.map(list -> {
					final String listIdentification = list.getListIdentification();
					final boolean isEmptyList = list.isListEmpty();

					final ListResultsType listResultsType = new ListResultsType()
							.withListInformation(mapToListInformationType(list))
							.withCountOfChangedBallots(getCountOfChangedBallots(listIdentification, ballotElectionTypesExtended))
							.withCountOfUnchangedBallots(getCountOfUnchangedBallots(listIdentification, ballotElectionTypesExtended))
							.withCountOfCandidateVotes(getCountOfCandidateVotes(listIdentification, isEmptyList, ballotElectionTypesExtended))
							.withCountOfAdditionalVotes(
									getCountOfAdditionalVotes(listIdentification, isEmptyList, ballotElectionTypesExtended));

					final BigInteger countOfCandidateVotes = listResultsType.getCountOfCandidateVotes().getTotal();
					final BigInteger countOfAdditionalVotes = listResultsType.getCountOfAdditionalVotes().getTotal();

					return listResultsType
							.withCountOfPartyVotes(
									new ResultDetailType().withTotal(isEmptyList ?
											BigInteger.ZERO :
											countOfCandidateVotes.add(countOfAdditionalVotes)));
				})
				.toList();
	}

	private ResultDetailType getCountOfAdditionalVotes(final String listIdentification,
			final boolean isEmptyList, final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		if (isEmptyList) {
			return new ResultDetailType().withTotal(BigInteger.ZERO);
		}

		return new ResultDetailType()
				.withTotal(BigInteger.valueOf(
						ballotElectionTypesExtended.stream().parallel()
								.filter(ballotElectionTypeExtended -> listIdentification.equals(ballotElectionTypeExtended.chosenListIdentification))
								.mapToLong(BallotElectionTypeExtended::emptyVotes)
								.reduce(0, Math::addExact)));
	}

	private ResultDetailType getCountOfCandidateVotes(final String listIdentification,
			final boolean isEmptyList, final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		final BigInteger countOfCandidateVotes = isEmptyList ?
				BigInteger.ZERO :
				BigInteger.valueOf(ballotElectionTypesExtended.stream().parallel()
						.mapToLong(ballotElectionTypeExtended -> ballotElectionTypeExtended.votesPerList.entrySet().stream().parallel()
								.filter(entry -> entry.getKey().equals(listIdentification))
								.mapToLong(Map.Entry::getValue)
								.findFirst()
								.orElse(0))
						.sum());

		return new ResultDetailType()
				.withTotal(countOfCandidateVotes);
	}

	private ResultDetailType getCountOfChangedBallots(final String listIdentification,
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {
		return new ResultDetailType()
				.withTotal(BigInteger.valueOf(
						ballotElectionTypesExtended.stream().parallel()
								.filter(ballotElectionTypeExtended -> listIdentification.equals(ballotElectionTypeExtended.chosenListIdentification))
								.filter(BallotElectionTypeExtended::isChangedBallot)
								.count()));

	}

	private ResultDetailType getCountOfUnchangedBallots(final String listIdentification,
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {
		return new ResultDetailType()
				.withTotal(BigInteger.valueOf(
						ballotElectionTypesExtended.stream().parallel()
								.filter(ballotElectionTypeExtended -> listIdentification.equals(ballotElectionTypeExtended.chosenListIdentification))
								.filter(ballotElectionTypeExtended -> !ballotElectionTypeExtended.isChangedBallot)
								.count()));

	}

	/**
	 * @return a map of extended ballot election types with some properties as, for example, if the ballot is a changed ballot or not. See
	 * {@link BallotElectionTypeExtended}. The map is partitioned by the ballot validity. The true key maps the valid ballot, while the false key maps
	 * to the invalid ones.
	 */
	private Map<Boolean, List<BallotElectionTypeExtended>> toBallotElectionTypeExtendedListMap(final List<BallotElectionType> ballotElectionTypes,
			final List<ListType> listTypes, final Integer numberOfMandates, final int minimalCandidateSelectionInList) {

		final ListType emptyListType = listTypes.stream().parallel()
				.filter(ListType::isListEmpty)
				.collect(MoreCollectors.onlyElement());

		final String emptyListTypeListIdentification = emptyListType.getListIdentification();

		final List<String> emptyListCandidateListIdentifications = emptyListType.getCandidatePosition().stream().parallel()
				.map(CandidatePositionType::getCandidateListIdentification)
				.toList();

		return ballotElectionTypes.stream().parallel()
				.map(ballotElectionType -> {

					final String chosenListIdentification = ballotElectionType.getChosenListIdentification();
					final boolean hasChosenListIdentification = Objects.nonNull(chosenListIdentification);
					final List<String> chosenWriteInsCandidateValues = ballotElectionType.getChosenWriteInsCandidateValue();
					final List<String> chosenCandidateListIdentifications = ballotElectionType.getChosenCandidateListIdentification();
					final List<String> chosenCandidateIdentifications = ballotElectionType.getChosenCandidateIdentification();

					checkState(chosenCandidateListIdentifications.size() <= numberOfMandates,
							"There cannot be more chosenCandidateListIdentifications than numberOfMandates. [size: %s, numberOfMandates: %s]",
							chosenCandidateListIdentifications.size(), numberOfMandates);
					checkState(chosenCandidateIdentifications.size() <= numberOfMandates,
							"There cannot be more chosenCandidateIdentifications than numberOfMandates. [size: %s, numberOfMandates: %s]",
							chosenCandidateIdentifications.size(), numberOfMandates);

					// Map for listId to # votes for selected candidates.
					// Ex: (List2 -> 4), (List3 -> 2), (99 -> 1)
					final Map<String, Long> votesPerList = chosenCandidateIdentifications.stream().parallel()
							.map(chosenCandidateIdentification -> getOptionalListIdentificationFromCandidateIdentification(listTypes,
									chosenCandidateIdentification))
							.filter(Optional::isPresent)
							.map(Optional::get)
							.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

					for (final Map.Entry<String, Long> entry : chosenCandidateListIdentifications.stream().parallel()
							.map(chosenCandidateListIdentification -> getListIdentificationFromCandidateListIdentification(listTypes,
									chosenCandidateListIdentification))
							.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
							.entrySet()) {

						votesPerList.merge(entry.getKey(), entry.getValue(), Long::sum);
					}

					final long emptyVotes = votesPerList.entrySet().stream().parallel()
							.filter(entry -> entry.getKey().equals(emptyListTypeListIdentification))
							.mapToLong(Map.Entry::getValue)
							.findFirst()
							.orElse(0);

					final boolean isEmptyListChosen = emptyListTypeListIdentification.equals(chosenListIdentification);

					// The eCH-0110 standard requires counting ballots that selected a list but no candidates as invalid ballots
					// (except if the election rules allow that combination).
					// This should not happen in practice since the system prevents the voter from casting an invalid ballot.
					//
					// An invalid ballot that selected a list but no candidate can be identified as follows:
					// - the minimalCandidateSelectionInList is equal to or larger than 1
					// - the ballot contains an actual list selection
					// - the selected list is not the empty list
					// - the ballot contains only the empty candidates (no actual candidates)
					final boolean isInvalid =
							(minimalCandidateSelectionInList >= 1) && Objects.nonNull(chosenListIdentification) && !isEmptyListChosen
									&& emptyVotes == numberOfMandates;
					if (isInvalid) {
						return BallotElectionTypeExtended.newInvalid();
					}

					final boolean hasNoChosenListButHasChosenCandidates = !hasChosenListIdentification &&
							(!chosenCandidateIdentifications.isEmpty() || !chosenWriteInsCandidateValues.isEmpty());

					final String chosenListId = hasNoChosenListButHasChosenCandidates ? emptyListTypeListIdentification : chosenListIdentification;

					final List<String> unchangedBallotChoices = buildUnchangedBallotChoices(chosenListId, listTypes, emptyListTypeListIdentification,
							emptyListCandidateListIdentifications, numberOfMandates).stream()
							// remove empty positions (we can ignore them for defining the property of changed/unchanged ballot).
							.filter(entry -> !entry.equals(emptyListCandidateListIdentifications.get(0)))
							// Sort lexicographically for lists comparison, ignoring permutations.
							.sorted()
							.toList();

					final List<String> currentBallotChoices = Stream.concat(chosenWriteInsCandidateValues.stream(),
									Stream.concat(chosenCandidateListIdentifications.stream(), chosenCandidateIdentifications.stream()))
							// remove empty positions (we can ignore them for defining the property of changed/unchanged ballot).
							.filter(entry -> !entry.equals(emptyListCandidateListIdentifications.get(0)))
							// Sort lexicographically for lists comparison, ignoring permutations.
							.sorted()
							.toList();

					final boolean areCurrentBallotChoicesUnchanged = unchangedBallotChoices.equals(currentBallotChoices);

					final boolean isChangedBallot = !areCurrentBallotChoicesUnchanged;
					final boolean isWithPartyAffiliation = !isEmptyListChosen;
					final boolean isBlank = (!hasChosenListIdentification || !isWithPartyAffiliation) && !isChangedBallot;

					return new BallotElectionTypeExtended(ballotElectionType, chosenListId, isBlank, isChangedBallot, isWithPartyAffiliation,
							emptyVotes, votesPerList);
				})
				.collect(Collectors.partitioningBy(Predicate.not(BallotElectionTypeExtended::isInvalid)));
	}

	/**
	 * @return a list representing the choices the ballot should have if it wasn't changed.
	 */
	private List<String> buildUnchangedBallotChoices(final String chosenListIdentification, final List<ListType> listTypes,
			final String emptyListTypeListIdentification, final List<String> emptyListCandidateListIdentifications,
			final long numberOfMandates) {

		if (emptyListTypeListIdentification.equals(chosenListIdentification)) {
			// case empty list, unchanged ballot is numberOfMandates times the first entry.
			return LongStream.range(0, numberOfMandates).parallel()
					.mapToObj(i -> emptyListCandidateListIdentifications.get(0))
					.toList();
		}

		final List<String> candidateIdentificationsFromChosenList = Objects.isNull(chosenListIdentification) ?
				Collections.emptyList() :
				listTypes.stream().parallel()
						.filter(list -> list.getListIdentification().equals(chosenListIdentification))
						.collect(MoreCollectors.onlyElement())
						.getCandidatePosition().stream().parallel()
						.map(CandidatePositionType::getCandidateIdentification)
						.toList();

		return Stream.concat(candidateIdentificationsFromChosenList.stream(),
						LongStream.range(0, numberOfMandates - candidateIdentificationsFromChosenList.size()).parallel()
								.mapToObj(i -> emptyListCandidateListIdentifications.get(0)))
				.toList();
	}

	/**
	 * Given all the lists and a specific candidateIdentification, returns the optional list identification to which this candidate belongs. If there
	 * are multiple match, the method will trigger an exception.
	 */
	private Optional<String> getOptionalListIdentificationFromCandidateIdentification(final List<ListType> lists,
			final String candidateIdentification) {
		final List<String> listsIdentifications = lists.stream().parallel()
				.filter(list -> list.getCandidatePosition().stream().parallel()
						.anyMatch(
								candidatePositionType -> candidateIdentification.equals(candidatePositionType.getCandidateIdentification())))
				.map(ListType::getListIdentification)
				.distinct()
				.toList();

		if (listsIdentifications.isEmpty()) {
			// Case of majoral elections: Candidate is not on any list.
			return Optional.empty();
		} else {
			// Case of proportional elections: Candidate is on a single list.
			// Case of majoral elections: Candidate can be on multiple lists but counting per list does not apply. We can therefore take the first.
			return Optional.of(listsIdentifications.get(0));
		}
	}

	private String getListIdentificationFromCandidateListIdentification(final List<ListType> lists, final String candidateListIdentification) {
		return lists.stream().parallel()
				.filter(list -> list.getCandidatePosition().stream().parallel()
						.anyMatch(
								candidatePositionType -> candidateListIdentification.equals(candidatePositionType.getCandidateListIdentification())))
				.map(ListType::getListIdentification)
				.distinct()
				.collect(MoreCollectors.onlyElement());
	}

	private ElectionResultType.MajoralElection mapToMajoralElection(final BigInteger typeOfElection,
			final ElectionInformationType electionInformationType,
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		final List<CandidateType> candidateTypes = electionInformationType.getCandidate();
		final List<ListType> listTypes = electionInformationType.getList();

		final BigInteger countOfInvalidVotesTotal = BigInteger.ZERO;

		return new ElectionResultType.MajoralElection()
				.withCandidate(mapToCandidateResultTypes(typeOfElection, listTypes, candidateTypes, ballotElectionTypesExtended))
				.withCountOfInvalidVotesTotal(new ResultDetailType().withTotal(countOfInvalidVotesTotal));
	}

	private BigInteger getCountOfVotesTotalWithoutWriteIns(final String candidateIdentification,
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended, final List<CandidatePositionType> candidatePositionTypes) {
		return BigInteger.valueOf(ballotElectionTypesExtended.stream().parallel()
				.map(BallotElectionTypeExtended::ballotElectionType)
				.mapToLong(ballotElectionType ->

						// Candidate chosen directly
						ballotElectionType.getChosenCandidateIdentification().stream().parallel()
								.filter(chosenCandidateIdentification -> chosenCandidateIdentification.equals(candidateIdentification))
								.count()

								+

								// Candidate chosen through list
								ballotElectionType.getChosenCandidateListIdentification().stream().parallel()
										.map(chosenCandidateListIdentification -> candidatePositionTypes.stream()
												.filter(candidatePosition ->
														candidateIdentification.equals(candidatePosition.getCandidateIdentification())
																&& candidatePosition.getCandidateListIdentification()
																.equals(chosenCandidateListIdentification))
												.toList())
										.mapToLong(Collection::size)
										.reduce(0, Math::addExact)
				)
				.reduce(0, Math::addExact));
	}

	private List<CandidateListResultType> mapToCandidateListResults(final String candidateIdentification, final List<ListType> listTypes,
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		final ListType emptyList = listTypes.stream().parallel()
				.filter(ListType::isListEmpty)
				.collect(MoreCollectors.onlyElement());

		final List<CandidatePositionType> candidatePositionTypes = listTypes.stream().parallel()
				.map(ListType::getCandidatePosition)
				.flatMap(Collection::stream)
				.toList();

		return listTypes.stream().parallel()
				.map(list -> new CandidateListResultType()
						.withListIdentification(list.getListIdentification())
						.withCountOfvotesFromUnchangedBallots(
								getCountOfvotesFromUnchangedBallot(candidateIdentification, list, ballotElectionTypesExtended))
						.withCountOfvotesFromChangedBallots(
								getCountOfvotesFromChangedBallot(candidateIdentification, list, candidatePositionTypes, ballotElectionTypesExtended,
										emptyList)))
				.toList();
	}

	private ResultDetailType getCountOfvotesFromChangedBallot(final String candidateIdentification, final ListType currentList,
			final List<CandidatePositionType> candidatePositionTypes, final List<BallotElectionTypeExtended> ballotElectionTypesExtended,
			final ListType emptyList) {

		final BigInteger countOfvotesFromChangedBallot = ballotElectionTypesExtended.stream().parallel()
				.filter(BallotElectionTypeExtended::isChangedBallot)
				.map(ballotElectionTypeExtended -> {
					final String chosenListIdentification = ballotElectionTypeExtended.chosenListIdentification;

					if (!currentList.getListIdentification().equals(chosenListIdentification)) {
						return BigInteger.ZERO;
					}

					if (currentList.getListIdentification().equals(emptyList.getListIdentification())) {
						// Case empty list

						final CandidatePositionType emptyListFirstCandidatePosition = emptyList.getCandidatePosition().get(0);
						final String emptyListCandidateListIdentification = emptyListFirstCandidatePosition.getCandidateListIdentification();
						final String emptyListCandidateIdentification = emptyListFirstCandidatePosition.getCandidateIdentification();

						final BallotElectionType ballotElectionType = ballotElectionTypeExtended.ballotElectionType;
						final List<String> chosenCandidateIdentifications = ballotElectionType.getChosenCandidateIdentification().stream()
								.parallel()
								.filter(chosenCandidateIdentification -> !chosenCandidateIdentification.equals(emptyListCandidateIdentification))
								.toList();

						final List<String> chosenCandidateListIdentifications = ballotElectionType.getChosenCandidateListIdentification().stream()
								.parallel()
								.filter(chosenCandidateListIdentification -> !chosenCandidateListIdentification.equals(
										emptyListCandidateListIdentification))
								.toList();

						final boolean candidatesChosenWithoutList =
								!chosenCandidateIdentifications.isEmpty() && chosenCandidateListIdentifications.isEmpty();
						final boolean candidatesChosenWithList =
								chosenCandidateIdentifications.isEmpty() && !chosenCandidateListIdentifications.isEmpty();

						if (candidatesChosenWithoutList) {
							// case 1: using direct candidate identifications choices.
							return BigInteger.valueOf(chosenCandidateIdentifications.stream().parallel()
									.filter(candidateIdentification::equals)
									.count());

						} else if (candidatesChosenWithList) {
							// case 2: using indirect (through lists) candidate list identifications choices.

							return BigInteger.valueOf(chosenCandidateListIdentifications.stream().parallel()
									.filter(chosenCandidateListIdentification ->
											candidatePositionTypes.stream().parallel()
													.anyMatch(candidatePosition ->
															candidateIdentification.equals(candidatePosition.getCandidateIdentification())
																	&& candidatePosition.getCandidateListIdentification()
																	.equals(chosenCandidateListIdentification)))
									.count());
						} else {
							return BigInteger.ZERO;
						}

					} else {
						// Case non-empty list
						final List<String> chosenCandidateListIdentifications = ballotElectionTypeExtended.ballotElectionType.getChosenCandidateListIdentification();
						final List<String> chosenCandidateIdentifications = ballotElectionTypeExtended.ballotElectionType.getChosenCandidateIdentification();

						return BigInteger.valueOf(

								// Count votes given through a list identification choice
								chosenCandidateListIdentifications.stream().parallel()
										.filter(chosenCandidateListIdentification ->
												candidatePositionTypes.stream().parallel()
														.anyMatch(candidatePosition ->
																candidateIdentification.equals(candidatePosition.getCandidateIdentification())
																		&& candidatePosition.getCandidateListIdentification()
																		.equals(chosenCandidateListIdentification))).count() +

										// Count votes given through a direct candidate identification
										chosenCandidateIdentifications.stream().parallel()
												.filter(chosenCandidateIdentification -> chosenCandidateIdentification.equals(
														candidateIdentification))
												.count()
						);
					}
				})
				.reduce(BigInteger.ZERO, BigInteger::add);

		return new ResultDetailType().withTotal(countOfvotesFromChangedBallot);
	}

	private ResultDetailType getCountOfvotesFromUnchangedBallot(final String candidateIdentification, final ListType currentList,
			final List<BallotElectionTypeExtended> ballotElectionTypesExtended) {

		final BigInteger countOfvotesFromUnchangedBallot = ballotElectionTypesExtended.stream().parallel()
				.filter(ballotElectionTypeExtended -> !ballotElectionTypeExtended.isChangedBallot)
				.map(ballotElectionTypeExtended -> {
					final String chosenListIdentification = ballotElectionTypeExtended.chosenListIdentification;

					if (!currentList.getListIdentification().equals(chosenListIdentification) || currentList.isListEmpty()) {
						return BigInteger.ZERO;
					}

					final List<String> chosenCandidateListIdentifications = ballotElectionTypeExtended.ballotElectionType.getChosenCandidateListIdentification();
					final List<String> chosenCandidateIdentifications = ballotElectionTypeExtended.ballotElectionType.getChosenCandidateIdentification();

					final List<CandidatePositionType> candidatePositionTypes = currentList.getCandidatePosition();

					return BigInteger.valueOf(

							// Count votes given through a list identification choice
							chosenCandidateListIdentifications.stream().parallel()
									.filter(chosenCandidateListIdentification ->
											candidatePositionTypes.stream().parallel()
													.anyMatch(candidatePosition ->
															candidateIdentification.equals(candidatePosition.getCandidateIdentification())
																	&& candidatePosition.getCandidateListIdentification()
																	.equals(chosenCandidateListIdentification))).count() +

									// Count votes given through a direct candidate identification
									chosenCandidateIdentifications.stream().parallel()
											.filter(chosenCandidateIdentification -> chosenCandidateIdentification.equals(candidateIdentification))
											.count()
					);
				})
				.reduce(BigInteger.ZERO, BigInteger::add);

		return new ResultDetailType()
				.withTotal(countOfvotesFromUnchangedBallot);
	}

	/**
	 * Given the list of {@link AuthorizationType}s, checks if the given domain of influence is part of the given counting circle.
	 */
	private static boolean isDomainOfInfluenceInCountingCircle(final String domainOfInfluenceIdentification,
			final String countingCircleIdentification, final List<AuthorizationType> authorizationTypes) {

		return authorizationTypes.stream().parallel()
				.map(AuthorizationType::getAuthorizationObject)
				.flatMap(Collection::stream)
				.filter(authorizationObjectType -> authorizationObjectType.getDomainOfInfluence().getDomainOfInfluenceIdentification()
						.equals(domainOfInfluenceIdentification))
				.map(AuthorizationObjectType::getCountingCircle)
				.map(ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CountingCircleType::getCountingCircleIdentification)
				.anyMatch(countingCircleId -> countingCircleId.equals(countingCircleIdentification));
	}

	/**
	 * Given the full register of voters, count the voters authorized to vote in the given counting circle with the given domain of influence.
	 */
	private static BigInteger getCountOfVotersTotal(final RegisterType registerType, final String countingCircleIdentification,
			final String domainOfInfluenceIdentification, final List<AuthorizationType> authorizationTypes) {
		final List<String> filteredAuthorizationIdentificationList = getFilteredAuthorizationIdentificationList(countingCircleIdentification,
				domainOfInfluenceIdentification, authorizationTypes);

		return BigInteger.valueOf(registerType.getVoter().stream().parallel()
				// Keep only voters authorized to vote in the given counting circle with the given domain of influence.
				.filter(voterType -> filteredAuthorizationIdentificationList.stream().parallel()
						.anyMatch(authorizationIdentification -> voterType.getAuthorization().equals(authorizationIdentification)))
				.count());
	}

	/**
	 * Given the all {@link AuthorizationType}s, a specific counting circle and a specific domain of influence, return the list of filtered
	 * authorizationIdentifications.
	 */
	private static List<String> getFilteredAuthorizationIdentificationList(final String countingCircleIdentification,
			final String domainOfInfluenceIdentification, final List<AuthorizationType> authorizationTypes) {

		return authorizationTypes.stream().parallel()
				.filter(authorizationType -> authorizationType.getAuthorizationObject().stream().parallel()
						.anyMatch(authorizationObjectType ->
								authorizationObjectType.getDomainOfInfluence().getDomainOfInfluenceIdentification()
										.equals(domainOfInfluenceIdentification) &&
										authorizationObjectType.getCountingCircle().getCountingCircleIdentification()
												.equals(countingCircleIdentification)))
				.map(AuthorizationType::getAuthorizationIdentification)
				.toList();
	}

	private List<BallotResultType> mapToBallotResultTypes(final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType voteType,
			final Results results, final String countingCircleIdentification) {

		final String voteIdentification = voteType.getVoteIdentification();
		final String domainOfInfluenceIdentification = voteType.getDomainOfInfluence();

		return voteType.getBallot().stream().parallel()
				.map(ballotType -> mapToBallotResultType(ballotType, results, countingCircleIdentification, domainOfInfluenceIdentification,
						voteIdentification))
				.toList();
	}

	private BallotResultType mapToBallotResultType(final BallotType ballotType, final Results results,
			final String countingCircleIdentification, final String domainOfInfluenceIdentification, final String voteIdentification) {

		// Compute the list of ballots for the given counting circle, domain of influence and vote identification.
		final List<BallotVoteType> allBallotVoteTypes =
				// For all ballot boxes of the decrypt
				results.getBallotsBox().stream().parallel()
						.map(BallotBoxType::getCountingCircle)
						.flatMap(Collection::stream)
						// Keep only entries having same counting circle
						.filter(countingCircleType -> countingCircleType.getCountingCircleIdentification().equals(countingCircleIdentification))
						.map(ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.CountingCircleType::getDomainOfInfluence)
						.flatMap(Collection::stream)
						// Keep only entries having same domain of influence
						.filter(domainOfInfluenceType -> domainOfInfluenceType.getDomainOfInfluenceIdentification()
								.equals(domainOfInfluenceIdentification))
						.map(DomainOfInfluenceType::getVote)
						.flatMap(Collection::stream)
						// Keep only entries having result for the desired vote
						.filter(voteType -> voteType.getVoteIdentification().equals(voteIdentification))
						.map(ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingdecrypt.VoteType::getBallot)
						.flatMap(Collection::stream)
						.toList();

		// The list of all chosen answer identifications as a single list for all ballots.
		final List<String> allAnswersIdentifications = allBallotVoteTypes.stream().parallel()
				.map(BallotVoteType::getChosenAnswerIdentification)
				.flatMap(Collection::stream)
				.toList();

		final BallotResultType ballotResultType = new BallotResultType()
				.withBallotIdentification(ballotType.getBallotIdentification())
				.withBallotPosition(BigInteger.valueOf(ballotType.getBallotPosition()))
				.withBallotDescription(mapToBallotDescriptionInformation(ballotType.getBallotDescription()))
				.withCountOfReceivedBallotsTotal(new ResultDetailType().withTotal(BigInteger.valueOf(allBallotVoteTypes.size())))
				.withStandardBallot(mapToStandardBallotResultType(ballotType.getStandardBallot(), allAnswersIdentifications));

		final Counts counts = getCounts(ballotType, allBallotVoteTypes, ballotResultType);

		ballotResultType
				.withVariantBallot(mapToVariantBallotResultType(ballotType.getVariantBallot(), allAnswersIdentifications, counts))
				.withCountOfAccountedBallotsTotal(new ResultDetailType().withTotal(counts.countOfAccountedBallotsTotal))
				.withCountOfUnaccountedBlankBallots(new ResultDetailType().withTotal(counts.countOfUnaccountedBlankBallots))
				.withCountOfUnaccountedInvalidBallots(new ResultDetailType().withTotal(BigInteger.ZERO));

		ballotResultType
				.withCountOfUnaccountedBallotsTotal(new ResultDetailType().withTotal(ballotResultType.getCountOfUnaccountedBlankBallots().getTotal()
						.add(ballotResultType.getCountOfUnaccountedInvalidBallots().getTotal())));

		return ballotResultType;
	}

	private static Counts getCounts(final BallotType ballotType, final List<BallotVoteType> allBallotVoteTypes,
			final BallotResultType ballotResultType) {
		if (ballotType.getStandardBallot() != null) {
			final StandardBallotResultType standardBallotType = ballotResultType.getStandardBallot();

			final BigInteger countOfAccountedBallotsTotal = standardBallotType.getCountOfAnswerYes().getTotal()
					.add(standardBallotType.getCountOfAnswerNo().getTotal());
			final BigInteger countOfUnaccountedBlankBallots = standardBallotType.getCountOfAnswerEmpty().getTotal();

			checkState(ballotResultType.getCountOfReceivedBallotsTotal().getTotal().subtract(countOfUnaccountedBlankBallots)
					.equals(countOfAccountedBallotsTotal));

			return new Counts(countOfAccountedBallotsTotal, countOfUnaccountedBlankBallots);

		} else if (ballotType.getVariantBallot() != null) {

			final List<List<String>> allVariantBallotsMapped = allBallotVoteTypes.stream().parallel()
					.map(BallotVoteType::getChosenAnswerIdentification)
					.map(listOfAnswersPerVoter -> listOfAnswersPerVoter.stream().parallel()
							.map(answer -> mapAnswer(answer, ballotType.getVariantBallot()))
							.filter(Objects::nonNull)
							.toList())
					.toList();

			final BigInteger countOfAccountedBallotsTotal = BigInteger.valueOf(allVariantBallotsMapped.stream().parallel()
					.filter(listOfMappedAnswersPerVoter -> listOfMappedAnswersPerVoter.stream().parallel()
							.anyMatch(answer -> !answer.equals(BLANK_STR)))
					.count());

			final BigInteger countOfUnaccountedBlankBallots = BigInteger.valueOf(allVariantBallotsMapped.stream().parallel()
					.filter(listOfMappedAnswersPerVoter -> listOfMappedAnswersPerVoter.stream().parallel()
							.allMatch(answer -> answer.equals(BLANK_STR)))
					.count());

			return new Counts(countOfAccountedBallotsTotal, countOfUnaccountedBlankBallots);
		} else {
			throw new IllegalStateException("Ballot must either be standard or variant.");
		}
	}

	private static String mapAnswer(final String answer, final VariantBallotType variantBallotType) {
		for (final StandardQuestionType standardQuestionType : variantBallotType.getStandardQuestion()) {

			final StandardAnswerType yesAnswerType = standardQuestionType.getAnswer().stream().parallel()
					.filter(standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(YES_STR))
					.collect(MoreCollectors.onlyElement());

			final StandardAnswerType noAnswerType = standardQuestionType.getAnswer().stream().parallel()
					.filter(standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(NO_STR))
					.collect(MoreCollectors.onlyElement());

			final StandardAnswerType emptyAnswerType = standardQuestionType.getAnswer().stream().parallel()
					.filter(standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(EMPTY_STR))
					.collect(MoreCollectors.onlyElement());

			if (answer.equals(yesAnswerType.getAnswerIdentification())) {
				return yesAnswerType.getStandardAnswerType();
			} else if (answer.equals(noAnswerType.getAnswerIdentification())) {
				return noAnswerType.getStandardAnswerType();
			} else if (answer.equals(emptyAnswerType.getAnswerIdentification())) {
				return BLANK_STR;
			}
		}

		for (final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType tieBreakQuestionType : variantBallotType.getTieBreakQuestion()) {
			final TiebreakAnswerType emptyAnswerType = tieBreakQuestionType.getAnswer().stream().parallel()
					.filter(a -> Objects.nonNull(a.isHiddenAnswer()))
					.filter(TiebreakAnswerType::isHiddenAnswer)
					.collect(MoreCollectors.onlyElement());

			if (answer.equals(emptyAnswerType.getAnswerIdentification())) {
				return BLANK_STR;
			}

			final List<TiebreakAnswerType> nonBlankTieBreakAnswerTypes = tieBreakQuestionType.getAnswer().stream().parallel()
					.filter(a -> Objects.isNull(a.isHiddenAnswer()) || !a.isHiddenAnswer())
					.toList();

			for (final TiebreakAnswerType tiebreakAnswerType : nonBlankTieBreakAnswerTypes) {
				final String questionIdentification = tiebreakAnswerType.getStandardQuestionReference();
				final String answerIdentification = tiebreakAnswerType.getAnswerIdentification();

				checkState(questionIdentification != null, "The question identification cannot be null.");

				if (answer.equals(answerIdentification)) {
					return questionIdentification;
				}
			}
		}

		return null;
	}

	private StandardBallotResultType mapToStandardBallotResultType(final StandardBallotType standardBallotType,
			final List<String> answersIdentifications) {

		if (standardBallotType == null) {
			return null;
		}

		final StandardAnswerType yesAnswerType = standardBallotType.getAnswer().stream().parallel()
				.filter(standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(YES_STR))
				.collect(MoreCollectors.onlyElement());

		final StandardAnswerType noAnswerType = standardBallotType.getAnswer().stream().parallel()
				.filter(standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(NO_STR))
				.collect(MoreCollectors.onlyElement());

		final StandardAnswerType emptyAnswerType = standardBallotType.getAnswer().stream().parallel()
				.filter(standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(EMPTY_STR))
				.collect(MoreCollectors.onlyElement());

		final long totalYes = answersIdentifications.stream().parallel()
				.filter(answerIdentification -> answerIdentification.equals(yesAnswerType.getAnswerIdentification()))
				.count();

		final long totalNo = answersIdentifications.stream().parallel()
				.filter(answerIdentification -> answerIdentification.equals(noAnswerType.getAnswerIdentification()))
				.count();

		final long totalEmpty = answersIdentifications.stream().parallel()
				.filter(answerIdentification -> answerIdentification.equals(emptyAnswerType.getAnswerIdentification()))
				.count();

		return new StandardBallotResultType()
				.withQuestionIdentification(standardBallotType.getQuestionIdentification())
				.withQuestion(mapToBallotQuestion(standardBallotType.getBallotQuestion()))
				.withCountOfAnswerYes(new ResultDetailType().withTotal(BigInteger.valueOf(totalYes)))
				.withCountOfAnswerNo(new ResultDetailType().withTotal(BigInteger.valueOf(totalNo)))
				.withCountOfAnswerInvalid(new ResultDetailType().withTotal(BigInteger.ZERO))
				.withCountOfAnswerEmpty(new ResultDetailType().withTotal(BigInteger.valueOf(totalEmpty)));
	}

	private VariantBallotResultType mapToVariantBallotResultType(final VariantBallotType variantBallotType,
			final List<String> answersIdentifications,
			final Counts counts) {

		if (variantBallotType == null) {
			return null;
		}

		final BigInteger unaccountedBlankBallots = counts.countOfUnaccountedBlankBallots;

		final List<StandardBallotResultType> questionInformationTypes = variantBallotType.getStandardQuestion().stream().parallel()
				.map(standardQuestion -> {

					final StandardAnswerType yesAnswerType = standardQuestion.getAnswer().stream().parallel()
							.filter(standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(YES_STR))
							.collect(MoreCollectors.onlyElement());

					final StandardAnswerType noAnswerType = standardQuestion.getAnswer().stream().parallel()
							.filter(standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(NO_STR))
							.collect(MoreCollectors.onlyElement());

					final StandardAnswerType emptyAnswerType = standardQuestion.getAnswer().stream().parallel()
							.filter(standardAnswerType -> standardAnswerType.getStandardAnswerType().equals(EMPTY_STR))
							.collect(MoreCollectors.onlyElement());

					final long totalYes = answersIdentifications.stream().parallel()
							.filter(answerIdentification -> answerIdentification.equals(yesAnswerType.getAnswerIdentification()))
							.count();

					final long totalNo = answersIdentifications.stream().parallel()
							.filter(answerIdentification -> answerIdentification.equals(noAnswerType.getAnswerIdentification()))
							.count();

					final long totalEmpty = answersIdentifications.stream().parallel()
							.filter(answerIdentification -> answerIdentification.equals(emptyAnswerType.getAnswerIdentification()))
							.count();

					return new StandardBallotResultType()
							.withQuestionIdentification(standardQuestion.getQuestionIdentification())
							.withQuestion(mapToBallotQuestion(standardQuestion.getBallotQuestion()))
							.withCountOfAnswerYes(new ResultDetailType().withTotal(BigInteger.valueOf(totalYes)))
							.withCountOfAnswerNo(new ResultDetailType().withTotal(BigInteger.valueOf(totalNo)))
							.withCountOfAnswerInvalid(new ResultDetailType().withTotal(BigInteger.ZERO))
							.withCountOfAnswerEmpty(
									new ResultDetailType().withTotal(BigInteger.valueOf(totalEmpty).subtract(unaccountedBlankBallots)));
				})
				.toList();

		final List<VariantBallotResultType.TieBreak> tieBreak = variantBallotType.getTieBreakQuestion().stream().parallel()
				.map(tieBreakQuestion -> {

					final TiebreakAnswerType emptyAnswerType = tieBreakQuestion.getAnswer().stream().parallel()
							.filter(a -> Objects.nonNull(a.isHiddenAnswer()))
							.filter(TiebreakAnswerType::isHiddenAnswer)
							.collect(MoreCollectors.onlyElement());

					final long totalEmpty = answersIdentifications.stream().parallel()
							.filter(answerIdentification -> answerIdentification.equals(emptyAnswerType.getAnswerIdentification()))
							.count();

					return new VariantBallotResultType.TieBreak()
							.withQuestionIdentification(tieBreakQuestion.getQuestionIdentification())
							.withTieBreakQuestion(mapToTieBreakQuestionType(tieBreakQuestion.getBallotQuestion()))
							.withCountOfAnswerInvalid(new ResultDetailType().withTotal(BigInteger.ZERO))
							.withCountOfAnswerEmpty(
									new ResultDetailType().withTotal(BigInteger.valueOf(totalEmpty).subtract(unaccountedBlankBallots)))
							.withCountInFavourOf(mapToCountInFavourOf(tieBreakQuestion, answersIdentifications));
				})
				.toList();

		return new VariantBallotResultType()
				.withQuestionInformation(questionInformationTypes)
				.withTieBreak(tieBreak);
	}

	private static List<VariantBallotResultType.TieBreak.CountInFavourOf> mapToCountInFavourOf(
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType tieBreakQuestionType,
			final List<String> answersIdentifications) {

		return tieBreakQuestionType.getAnswer().stream().parallel()
				.filter(a -> Objects.isNull(a.isHiddenAnswer()) || !a.isHiddenAnswer())
				.map(tiebreakAnswerType -> {

					final String questionIdentification = tiebreakAnswerType.getStandardQuestionReference();
					final String answerIdentification = tiebreakAnswerType.getAnswerIdentification();

					final long countOfValidAnswers = answersIdentifications.stream().parallel()
							.filter(answer -> answer.equals(answerIdentification))
							.count();

					return new VariantBallotResultType.TieBreak.CountInFavourOf()
							.withQuestionIdentification(questionIdentification)
							.withCountOfValidAnswers(new ResultDetailType().withTotal(BigInteger.valueOf(countOfValidAnswers)));

				})
				.toList();
	}

	private TieBreakQuestionType mapToTieBreakQuestionType(
			final ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType ballotQuestionType) {

		return new TieBreakQuestionType()
				.withTieBreakQuestionInfo(ballotQuestionType.getBallotQuestionInfo().stream().parallel()
						.map(this::mapToTieBreakQuestionInfo)
						.toList());
	}

	/**
	 * @param ballotElectionType       the original ballot election type.
	 * @param chosenListIdentification the list chosen by this ballot.
	 * @param isBlank                  is the ballot a blank ballot.
	 * @param isChangedBallot          is the ballot a changed ballot.
	 * @param isWithPartyAffiliation   is the ballot a ballot with party affiliation.
	 * @param emptyVotes               number of empty (blank) votes of the ballot.
	 * @param votesPerList             a {@link Map} giving the number of votes per candidates' original list.
	 */
	record BallotElectionTypeExtended(BallotElectionType ballotElectionType, String chosenListIdentification, boolean isBlank,
									  boolean isChangedBallot, boolean isWithPartyAffiliation, long emptyVotes, Map<String, Long> votesPerList,
									  boolean isInvalid) {

		BallotElectionTypeExtended(final BallotElectionType ballotElectionType, final String chosenListIdentification, final boolean isBlank,
				final boolean isChangedBallot, final boolean isWithPartyAffiliation, final long emptyVotes, final Map<String, Long> votesPerList) {
			this(ballotElectionType, chosenListIdentification, isBlank, isChangedBallot, isWithPartyAffiliation, emptyVotes, votesPerList, false);
		}

		private BallotElectionTypeExtended() {
			this(null, null, false, false, false, 0, null, true);
		}

		static BallotElectionTypeExtended newInvalid() {
			return new BallotElectionTypeExtended();
		}
	}

	record Counts(BigInteger countOfAccountedBallotsTotal, BigInteger countOfUnaccountedBlankBallots) {
	}

}
