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
package ch.post.it.evoting.evotinglibraries.xml.hashable;

import static ch.post.it.evoting.evotinglibraries.xml.hashable.HashableEch0058Factory.fromHeader;
import static ch.post.it.evoting.evotinglibraries.xml.hashable.HashableEch0155Factory.fromContestInformation;
import static ch.post.it.evoting.evotinglibraries.xml.hashable.HashableEch0155Factory.fromCountingCircle;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;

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
import ch.ech.xmlns.ech_0110._4.VotingCardsResultDetailType;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

public interface HashableEch0110Factory {
	static Hashable fromDelivery(final Delivery delivery) {
		return HashableList.of(
				fromHeader(delivery.getDeliveryHeader()),
				fromEventResultDelivery(delivery.getResultDelivery()),
				HashableUtils.fromNullableBigInteger(delivery.getMinorVersion(), "minorVersion")
		);
	}

	private static Hashable fromEventResultDelivery(final EventResultDelivery resultDelivery) {
		checkArgument(resultDelivery.getRawData() == null, "Hashing of raw data is not supported");

		return HashableList.of(
				fromReportingBody(resultDelivery.getReportingBody()),
				fromContestInformation(resultDelivery.getContestInformation()),
				resultDelivery.getCountingCircleResults().stream().map(HashableEch0110Factory::fromCountingCircleResults)
						.collect(HashableList.toHashableList())
				// raw data is not supported.
				// extensions are not supported.
		);
	}

	private static Hashable fromReportingBody(final ReportingBodyType reportingBody) {
		return HashableList.of(
				HashableString.from(reportingBody.getReportingBodyIdentification()),
				HashableUtils.fromNullable(reportingBody.getDomainOfInfluence(), "domainOfInfluence", HashableEch0155Factory::fromDomainOfInfluence),
				HashableUtils.fromDate(reportingBody.getCreationDateTime())
		);
	}

	private static Hashable fromCountingCircleResults(final CountingCircleResultsType countingCircleResults) {
		return HashableList.of(
				fromCountingCircle(countingCircleResults.getCountingCircle()),
				fromVotingCardsInformation(countingCircleResults.getVotingCardsInformation()),
				HashableUtils.fromNullableCollection(countingCircleResults.getVoteResults(), "voteResults",
						voteResults -> voteResults.stream().map(HashableEch0110Factory::fromVoteResults).collect(HashableList.toHashableList())),
				HashableUtils.fromNullableCollection(countingCircleResults.getElectionGroupResults(), "electionGroupResults",
						electionGroupResults -> electionGroupResults.stream().map(HashableEch0110Factory::fromElectionGroupResults)
						.collect(HashableList.toHashableList()))
		);
	}

	private static Hashable fromVotingCardsInformation(final VotingCardsInformationType votingCardsInformation) {
		return HashableList.of(
				HashableUtils.fromNullableCollection(votingCardsInformation.getReceivedValidVotingCards(), "receivedValidVotingCards",
						receivedValidVotingCards -> receivedValidVotingCards.stream().map(HashableEch0155Factory::fromVotingCard)
								.collect(HashableList.toHashableList())),
				HashableUtils.fromNullableCollection(votingCardsInformation.getReceivedInvalidVotingCards(), "receivedInvalidVotingCards",
						receivedInvalidVotingCards -> receivedInvalidVotingCards.stream().map(HashableEch0155Factory::fromVotingCard)
								.collect(HashableList.toHashableList())),
				HashableBigInteger.from(votingCardsInformation.getCountOfReceivedValidVotingCardsTotal()),
				HashableBigInteger.from(votingCardsInformation.getCountOfReceivedInvalidVotingCardsTotal()),
				votingCardsInformation.getSubTotalInfo().stream().map(HashableEch0110Factory::fromVotingCardResultsDetail)
						.collect(HashableList.toHashableList())
		);
	}

	private static Hashable fromVotingCardResultsDetail(final VotingCardsResultDetailType votingCardsResultDetail) {
		return HashableList.of(
				HashableBigInteger.from(votingCardsResultDetail.getCountOfReceivedVotingCards()),
				HashableUtils.fromNullableBigInteger(votingCardsResultDetail.getVoterType(), "voterType"),
				HashableUtils.fromNullableBoolean(votingCardsResultDetail.isAllowsEvoting(), "allowsEvoting"),
				HashableUtils.fromNullableBoolean(votingCardsResultDetail.isValid(), "valid"),
				HashableUtils.fromNullableBigInteger(votingCardsResultDetail.getChannel(), "channel")
		);
	}

	private static Hashable fromVoteResults(final VoteResultType voteResult) {
		return HashableList.of(
				HashableEch0155Factory.fromVote(voteResult.getVote()),
				fromCountOfVotersInformation(voteResult.getCountOfVotersInformation()),
				voteResult.getBallotResult().stream().map(HashableEch0110Factory::fromBallotResult).collect(HashableList.toHashableList())
		);
	}

	private static Hashable fromCountOfVotersInformation(final CountOfVotersInformationType countOfVotersInformation) {
		return HashableList.of(
				HashableBigInteger.from(countOfVotersInformation.getCountOfVotersTotal()),
				HashableUtils.fromNullableCollection(countOfVotersInformation.getSubtotalInfo(), "subtotalInfo",
						subtotalInfo -> subtotalInfo.stream().map(HashableEch0110Factory::fromCountOfVotersInformationSubtotalInfo)
						.collect(HashableList.toHashableList()))
		);
	}

	private static Hashable fromCountOfVotersInformationSubtotalInfo(final CountOfVotersInformationType.SubtotalInfo subtotalInfo) {
		return HashableList.of(
				HashableBigInteger.from(subtotalInfo.getCountOfVoters()),
				HashableUtils.fromNullableBigInteger(subtotalInfo.getVoterType(), "voterType"),
				HashableUtils.fromNullableString(subtotalInfo.getSex(), "sex"),
				HashableUtils.fromNullableBoolean(subtotalInfo.isAllowsEvoting(), "allowsEvoting")
		);
	}

	private static Hashable fromBallotResult(final BallotResultType ballotResult) {
		final boolean isStandard = ballotResult.getStandardBallot() != null;
		final boolean isVariant = ballotResult.getVariantBallot() != null;

		checkState(isStandard ^ isVariant, "BallotResult must be either standard or variant. [ballotIdentification=%s, ballotPosition=%s]",
				ballotResult.getBallotIdentification(), ballotResult.getBallotPosition());

		return HashableList.of(
				HashableString.from(ballotResult.getBallotIdentification()),
				HashableUtils.fromNullableString(ballotResult.getBallotGroup(), "ballotGroup"),
				HashableBigInteger.from(ballotResult.getBallotPosition()),
				HashableUtils.fromNullable(ballotResult.getBallotDescription(), "ballotDescription", HashableEch0155Factory::fromBallotDescription),
				fromResultDetail(ballotResult.getCountOfReceivedBallotsTotal()),
				fromResultDetail(ballotResult.getCountOfAccountedBallotsTotal()),
				fromResultDetail(ballotResult.getCountOfUnaccountedBallotsTotal()),
				fromResultDetail(ballotResult.getCountOfUnaccountedBlankBallots()),
				fromResultDetail(ballotResult.getCountOfUnaccountedInvalidBallots()),
				isStandard ?
						fromStandardBallotResult(ballotResult.getStandardBallot()) :
						fromVariantBallotResult(ballotResult.getVariantBallot())
				// caveat: extensions are not supported
		);
	}

	private static Hashable fromResultDetail(final ResultDetailType resultDetail) {
		return HashableList.of(
				HashableBigInteger.from(resultDetail.getTotal()),
				HashableUtils.fromNullableCollection(resultDetail.getSubTotalInfo(), "subTotalInfo",
						subTotalInfo -> subTotalInfo.stream().map(HashableEch0110Factory::fromResultDetailSubtotalInfo)
						.collect(HashableList.toHashableList()))
		);
	}

	private static Hashable fromResultDetailSubtotalInfo(final ResultDetailType.SubTotalInfo subTotalInfo) {
		return HashableList.of(
				HashableBigInteger.from(subTotalInfo.getSubTotal()),
				HashableBigInteger.from(subTotalInfo.getChannel())
		);
	}

	private static Hashable fromStandardBallotResult(final StandardBallotResultType standardBallot) {
		return HashableList.of(
				HashableString.from(standardBallot.getQuestionIdentification()),
				HashableUtils.fromNullable(standardBallot.getAnswerType(), "answerType", HashableEch0155Factory::fromAnswerInformation),
				HashableUtils.fromNullable(standardBallot.getQuestion(), "question", HashableEch0155Factory::fromBallotQuestion),
				fromResultDetail(standardBallot.getCountOfAnswerYes()),
				fromResultDetail(standardBallot.getCountOfAnswerNo()),
				fromResultDetail(standardBallot.getCountOfAnswerInvalid()),
				fromResultDetail(standardBallot.getCountOfAnswerEmpty())
		);
	}

	private static Hashable fromVariantBallotResult(final VariantBallotResultType variantBallotResult) {
		return HashableList.of(
				variantBallotResult.getQuestionInformation().stream().map(HashableEch0110Factory::fromStandardBallotResult)
						.collect(HashableList.toHashableList()),
				HashableUtils.fromNullableCollection(variantBallotResult.getTieBreak(), "tieBreak",
						tieBreak -> tieBreak.stream().map(HashableEch0110Factory::fromTieBreak).collect(HashableList.toHashableList()))
		);
	}

	private static Hashable fromTieBreak(final VariantBallotResultType.TieBreak tieBreak) {
		return HashableList.of(
				HashableString.from(tieBreak.getQuestionIdentification()),
				HashableUtils.fromNullable(tieBreak.getAnswerType(), "answerType", HashableEch0155Factory::fromAnswerInformation),
				HashableUtils.fromNullable(tieBreak.getTieBreakQuestion(), "tieBreakQuestion", HashableEch0155Factory::fromTieBreakQuestion),
				fromResultDetail(tieBreak.getCountOfAnswerInvalid()),
				fromResultDetail(tieBreak.getCountOfAnswerEmpty()),
				tieBreak.getCountInFavourOf().stream().map(HashableEch0110Factory::fromCountInFavourOf).collect(HashableList.toHashableList())
		);
	}

	private static Hashable fromCountInFavourOf(final VariantBallotResultType.TieBreak.CountInFavourOf countInFavourOf) {
		return HashableList.of(
				HashableString.from(countInFavourOf.getQuestionIdentification()),
				fromResultDetail(countInFavourOf.getCountOfValidAnswers())
		);
	}

	private static Hashable fromElectionGroupResults(final ElectionGroupResultsType electionGroupResults) {
		return HashableList.of(
				HashableUtils.fromNullableString(electionGroupResults.getElectionGroupIdentification(), "electionGroupIdentification"),
				HashableString.from(electionGroupResults.getDomainOfInfluenceIdentification()),
				HashableUtils.fromNullable(electionGroupResults.getElectionGroupDescription(), "electionGroupDescription", HashableEch0155Factory::fromElectionGroupDescription),
				HashableUtils.fromNullableBigInteger(electionGroupResults.getElectionGroupPosition(), "electionGroupPosition"),
				fromCountOfVotersInformation(electionGroupResults.getCountOfVotersInformation()),
				fromResultDetail(electionGroupResults.getCountOfReceivedBallotsTotal()),
				fromResultDetail(electionGroupResults.getCountOfAccountedBallots()),
				fromResultDetail(electionGroupResults.getCountOfUnaccountedBallots()),
				fromResultDetail(electionGroupResults.getCountOfUnaccountedBlankBallots()),
				fromResultDetail(electionGroupResults.getCountOfUnaccountedInvalidBallots()),
				HashableUtils.fromNullableCollection(electionGroupResults.getElectionResults(), "electionResults",
						electionResults -> electionResults.stream().map(HashableEch0110Factory::fromElectionResult)
						.collect(HashableList.toHashableList()))
		);
	}

	private static Hashable fromElectionResult(final ElectionResultType electionResult) {
		final boolean isMajoral = electionResult.getMajoralElection() != null;
		final boolean isProportional = electionResult.getProportionalElection() != null;

		checkState(isMajoral ^ isProportional, "ElectionResult must be either majoral or proportional. [election=%s]",
				electionResult.getElection().getElectionIdentification());

		return HashableList.of(
				HashableEch0155Factory.fromElection(electionResult.getElection()),
				isMajoral ?
						fromMajoralElection(electionResult.getMajoralElection()) :
						fromProportionalElection(electionResult.getProportionalElection()),
				HashableUtils.fromNullableCollection(electionResult.getElectedCandidate(), "electedCandidate",
						electedCandidate -> electedCandidate.stream().map(HashableEch0110Factory::fromElectedCandidate)
						.collect(HashableList.toHashableList()))
				// caveat: extensions not supported
		);
	}

	private static Hashable fromMajoralElection(final ElectionResultType.MajoralElection majoralElection) {
		return HashableList.of(
				majoralElection.getCandidate().stream().map(HashableEch0110Factory::fromCandidateResult).collect(HashableList.toHashableList()),
				HashableUtils.fromNullable(majoralElection.getCountOfInvalidVotesTotal(), "countOfInvalidVotesTotal",
						HashableEch0110Factory::fromResultDetail),
				HashableUtils.fromNullable(majoralElection.getCountOfBlankVotesTotal(), "countOfBlankVotesTotal",
						HashableEch0110Factory::fromResultDetail),
				HashableUtils.fromNullable(majoralElection.getCountOfIndividualVotesTotal(), "countOfIndividualVotesTotal",
						HashableEch0110Factory::fromResultDetail)
		);
	}

	private static Hashable fromCandidateResult(final CandidateResultType candidateResult) {
		final boolean hasCandidateInformation = candidateResult.getCandidateInformation() != null;
		final boolean isWriteIn = candidateResult.getWriteIn() != null;

		checkState(hasCandidateInformation ^ isWriteIn, "CandidateResult must have either candidate information or must be write-in.");

		return HashableList.of(
				hasCandidateInformation ?
						fromCandidateInformation(candidateResult.getCandidateInformation()) :
						HashableString.from(candidateResult.getWriteIn()),
				HashableUtils.fromNullableCollection(candidateResult.getListResults(), "listResults",
						listResults -> listResults.stream().map(HashableEch0110Factory::fromCandidateListResults)
								.collect(HashableList.toHashableList())),
				HashableBigInteger.from(candidateResult.getCountOfVotesTotal())
		);
	}

	private static Hashable fromCandidateInformation(final CandidateInformationType candidateInformation) {
		return HashableList.of(
				HashableString.from(candidateInformation.getCandidateIdentification()),
				HashableString.from(candidateInformation.getCandidateReference()),
				HashableString.from(candidateInformation.getFamilyName()),
				HashableUtils.fromNullableString(candidateInformation.getFirstName(), "firstName"),
				HashableString.from(candidateInformation.getCallName()),
				HashableUtils.fromNullable(candidateInformation.getCandidateText(), "candidateText", HashableEch0155Factory::fromCandidateTextInformation),
				HashableString.from(Boolean.toString(candidateInformation.isOfficialCandidateYesNo()))
		);
	}

	private static Hashable fromCandidateListResults(final CandidateListResultType listResults) {
		return HashableList.of(
				HashableString.from(listResults.getListIdentification()),
				fromResultDetail(listResults.getCountOfvotesFromUnchangedBallots()),
				fromResultDetail(listResults.getCountOfvotesFromChangedBallots())
		);
	}

	private static Hashable fromProportionalElection(final ElectionResultType.ProportionalElection proportionalElection) {
		return HashableList.of(
				fromResultDetail(proportionalElection.getCountOfChangedBallotsWithPartyAffiliation()),
				fromResultDetail(proportionalElection.getCountOfChangedBallotsWithoutPartyAffiliation()),
				fromResultDetail(proportionalElection.getCountOfEmptyVotesOfChangedBallotsWithoutPartyAffiliation()),
				proportionalElection.getList().stream().map(HashableEch0110Factory::fromListResults).collect(HashableList.toHashableList()),
				proportionalElection.getCandidate().stream().map(HashableEch0110Factory::fromCandidateResult).collect(HashableList.toHashableList())
		);
	}

	private static Hashable fromListResults(final ListResultsType listResults) {
		return HashableList.of(
				fromListInformation(listResults.getListInformation()),
				fromResultDetail(listResults.getCountOfChangedBallots()),
				fromResultDetail(listResults.getCountOfUnchangedBallots()),
				fromResultDetail(listResults.getCountOfCandidateVotes()),
				fromResultDetail(listResults.getCountOfAdditionalVotes()),
				fromResultDetail(listResults.getCountOfPartyVotes())
		);
	}

	private static Hashable fromListInformation(final ListInformationType listInformation) {
		return HashableList.of(
				HashableString.from(listInformation.getListIdentification()),
				HashableString.from(listInformation.getListIndentureNumber()),
				listInformation.getListDescription().getListDescriptionInfo().stream().map(HashableEch0155Factory::fromListDescriptionInfo)
						.collect(HashableList.toHashableList())
		);
	}

	private static Hashable fromElectedCandidate(final ElectionResultType.ElectedCandidate electedCandidate) {
		final boolean hasCandidate = electedCandidate.getCandidate() != null;
		final boolean isWriteIn = electedCandidate.getWriteIn() != null;

		checkState(hasCandidate ^ isWriteIn, "ElectedCandidate must have either candidate or write-in.");

		return hasCandidate ?
				HashableEch0155Factory.fromCandidate(electedCandidate.getCandidate()) :
				HashableString.from(electedCandidate.getWriteIn());
	}

}
