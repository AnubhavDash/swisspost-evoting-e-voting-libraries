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
package ch.post.it.evoting.evotinglibraries.xml.hashable;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashableList.toHashableList;

import java.math.BigInteger;

import javax.annotation.Nullable;

import ch.ech.xmlns.ech_0155._4.AnswerInformationType;
import ch.ech.xmlns.ech_0155._4.AnswerOptionIdentificationType;
import ch.ech.xmlns.ech_0155._4.BallotDescriptionInformationType;
import ch.ech.xmlns.ech_0155._4.BallotQuestionType;
import ch.ech.xmlns.ech_0155._4.CandidateTextInformationType;
import ch.ech.xmlns.ech_0155._4.CandidateType;
import ch.ech.xmlns.ech_0155._4.ContestDescriptionInformationType;
import ch.ech.xmlns.ech_0155._4.ContestType;
import ch.ech.xmlns.ech_0155._4.CountingCircleType;
import ch.ech.xmlns.ech_0155._4.DomainOfInfluenceType;
import ch.ech.xmlns.ech_0155._4.EVotingPeriodType;
import ch.ech.xmlns.ech_0155._4.ElectionDescriptionInformationType;
import ch.ech.xmlns.ech_0155._4.ElectionGroupDescriptionType;
import ch.ech.xmlns.ech_0155._4.ElectionType;
import ch.ech.xmlns.ech_0155._4.ListDescriptionInformationType;
import ch.ech.xmlns.ech_0155._4.OccupationalTitleInformationType;
import ch.ech.xmlns.ech_0155._4.PartyAffiliationformationType;
import ch.ech.xmlns.ech_0155._4.PoliticalAddressInfoType;
import ch.ech.xmlns.ech_0155._4.ReferencedElectionInformationType;
import ch.ech.xmlns.ech_0155._4.RoleInformationType;
import ch.ech.xmlns.ech_0155._4.TieBreakQuestionType;
import ch.ech.xmlns.ech_0155._4.VoteDescriptionInformationType;
import ch.ech.xmlns.ech_0155._4.VoteType;
import ch.ech.xmlns.ech_0155._4.VotingCardType;
import ch.ech.xmlns.ech_0155._4.VotingPersonIdentificationType;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

interface HashableEch0155Factory {

	static Hashable fromAnswerInformation(
			@Nullable
			final AnswerInformationType answerInformation) {

		return HashableUtils.fromNullable(answerInformation, "answerInformation", ait ->
				HashableList.of(
						HashableUtils.fromNullableBigInteger(ait.getAnswerType(), "answer"),
						ait.getAnswerOptionIdentification().stream()
								.map(HashableEch0155Factory::fromAnswerOptionIdentification)
								.collect(toHashableList())
				));
	}

	static Hashable fromAnswerOptionIdentification(final AnswerOptionIdentificationType answerOptionIdentification) {
		return HashableList.of(
				HashableString.from(answerOptionIdentification.getAnswerIdentification()),
				HashableBigInteger.from(answerOptionIdentification.getAnswerSequenceNumber()),
				answerOptionIdentification.getAnswerTextInformation().stream()
						.map(HashableEch0155Factory::fromAnswerTextInformation)
						.collect(toHashableList())
		);
	}

	static Hashable fromAnswerTextInformation(final AnswerOptionIdentificationType.AnswerTextInformation answerTextInformation) {
		return HashableList.of(
				HashableString.from(answerTextInformation.getLanguage()),
				HashableUtils.fromNullableString(answerTextInformation.getAnswerTextShort(), "answerTextShort"),
				HashableString.from(answerTextInformation.getAnswerText())
		);
	}

	static Hashable fromBallotDescription(final BallotDescriptionInformationType ballotDescription) {
		return ballotDescription.getBallotDescriptionInfo().stream()
				.map(HashableEch0155Factory::fromBallotDescriptionInfo)
				.collect(toHashableList());
	}

	static Hashable fromBallotDescriptionInfo(final BallotDescriptionInformationType.BallotDescriptionInfo ballotDescriptionInfo) {
		return HashableList.of(
				HashableString.from(ballotDescriptionInfo.getLanguage()),
				HashableUtils.fromNullableString(ballotDescriptionInfo.getBallotDescriptionLong(), "ballotDescriptionLong"),
				HashableUtils.fromNullableString(ballotDescriptionInfo.getBallotDescriptionShort(), "ballotDescriptionShort")
		);
	}

	static Hashable fromBallotQuestion(
			@Nullable
			final BallotQuestionType ballotQuestion) {

		return HashableUtils.fromNullable(ballotQuestion, "ballotQuestion",
				bq -> bq.getBallotQuestionInfo().stream()
						.map(HashableEch0155Factory::fromBallotQuestionInfo)
						.collect(toHashableList()));
	}

	static Hashable fromBallotQuestionInfo(final BallotQuestionType.BallotQuestionInfo ballotQuestionInfo) {
		return HashableList.of(
				HashableString.from(ballotQuestionInfo.getLanguage()),
				HashableUtils.fromNullableString(ballotQuestionInfo.getBallotQuestionTitle(), "ballotQuestionTitle"),
				HashableString.from(ballotQuestionInfo.getBallotQuestion())
		);
	}

	static Hashable fromCandidateTextInfo(final CandidateTextInformationType.CandidateTextInfo candidateTextInfo) {
		return HashableList.of(
				HashableString.from(candidateTextInfo.getLanguage()),
				HashableString.from(candidateTextInfo.getCandidateText())
		);
	}

	static Hashable fromCandidate(final CandidateType candidate) {
		final boolean isSwiss = candidate.getSwiss() != null;
		return HashableList.of(
				HashableUtils.fromNullable(candidate.getVn(), "vn", vn -> HashableBigInteger.from(BigInteger.valueOf(vn))),
				HashableString.from(candidate.getCandidateIdentification()),
				HashableUtils.fromNullable(candidate.getBfSNumberCanton(),
						"bfsNumberCanton",
						bfsNumberCanton -> HashableBigInteger.from(BigInteger.valueOf(bfsNumberCanton))),
				HashableString.from(candidate.getFamilyName()),
				HashableUtils.fromNullableString(candidate.getFirstName(), "firstName"),
				HashableString.from(candidate.getCallName()),
				candidate.getCandidateText().getCandidateTextInfo().stream()
						.map(HashableEch0155Factory::fromCandidateTextInfo)
						.collect(toHashableList()),
				HashableUtils.fromDate(candidate.getDateOfBirth()),
				HashableString.from(candidate.getSex()),
				HashableUtils.fromNullable(candidate.getOccupationalTitle(),
						"occupationalTitle",
						occupationalTitle -> occupationalTitle.getOccupationalTitleInfo().stream()
								.map(HashableEch0155Factory::fromOccupationalTitleInfo)
								.collect(toHashableList())),
				HashableEch0010Factory.fromPersonMailAddress(candidate.getContactAddress()),
				fromPoliticalAddressInfo(candidate.getPoliticalAddress()),
				HashableEch0010Factory.fromAddressInformation(candidate.getDwellingAddress()),
				isSwiss ?
						fromCandidateSwiss(candidate.getSwiss()) :
						fromCandidateForeigner(candidate.getForeigner()),
				HashableUtils.fromNullableString(candidate.getMrMrs(), "mrMrs"),
				HashableUtils.fromNullableString(candidate.getTitle(), "title"),
				HashableUtils.fromNullableString(candidate.getLanguageOfCorrespondence(), "languageOfCorrespondance"),
				HashableUtils.fromNullableBoolean(candidate.isIncumbentYesNo(), "incumbentYesNo"),
				HashableUtils.fromNullableString(candidate.getCandidateReference(), "candidateReference"),
				fromRoleInformation(candidate.getRole()),
				fromPartyAffiliation(candidate.getPartyAffiliation())
		);
	}

	static Hashable fromOccupationalTitleInfo(final OccupationalTitleInformationType.OccupationalTitleInfo occupationalTitleInfo) {
		return HashableList.of(
				HashableString.from(occupationalTitleInfo.getLanguage()),
				HashableString.from(occupationalTitleInfo.getOccupationalTitle())
		);
	}

	static Hashable fromPoliticalAddressInfo(final PoliticalAddressInfoType politicalAddressInfo) {
		return HashableList.of(
				HashableEch0010Factory.fromSwissAddressInformation(politicalAddressInfo.getPoliticalAddress()),
				HashableBigInteger.from(BigInteger.valueOf(politicalAddressInfo.getMunicipalityId()))
		);
	}

	static Hashable fromCandidateSwiss(final CandidateType.Swiss swissCandidate) {
		return swissCandidate.getOrigin().stream().collect(HashableUtils.stringsToHashableList());
	}

	static Hashable fromCandidateForeigner(final CandidateType.Foreigner foreignCandidate) {
		return HashableList.of(
				HashableUtils.fromNullableString(foreignCandidate.getResidencePermit(), "residencePermit"),
				HashableEch0010Factory.fromSwissAddressInformation(foreignCandidate.getDwellingAddress()),
				HashableUtils.fromDate(foreignCandidate.getInCantonSince()),
				HashableEch0008Factory.fromCountry(foreignCandidate.getNationality())
		);
	}

	static Hashable fromRoleInformation(final RoleInformationType roleInformation) {
		return roleInformation.getRoleInfo().stream()
				.map(HashableEch0155Factory::fromRoleInfo)
				.collect(toHashableList());
	}

	static Hashable fromRoleInfo(final RoleInformationType.RoleInfo roleInfo) {
		return HashableList.of(
				HashableString.from(roleInfo.getLanguage()),
				HashableString.from(roleInfo.getRole())
		);
	}

	static Hashable fromPartyAffiliation(final PartyAffiliationformationType partyAffiliationformation) {
		return partyAffiliationformation.getPartyAffiliationInfo().stream()
				.map(HashableEch0155Factory::fromPartyAffiliationInfo)
				.collect(toHashableList());
	}

	static Hashable fromPartyAffiliationInfo(final PartyAffiliationformationType.PartyAffiliationInfo partyAffiliationInfo) {
		return HashableList.of(
				HashableString.from(partyAffiliationInfo.getLanguage()),
				HashableString.from(partyAffiliationInfo.getPartyAffiliationShort()),
				HashableUtils.fromNullableString(partyAffiliationInfo.getPartyAffiliationLong(), "partyAffiliationLong")
		);
	}

	static Hashable fromContestInformation(final ContestType contestInformation) {
		return HashableList.of(
				fromContestIdentification(contestInformation.getContestIdentification()),
				HashableUtils.fromDate(contestInformation.getContestDate()),
				HashableUtils.fromNullable(contestInformation.getContestDescription(), "contestDescription", HashableEch0155Factory::fromContestDescription),
				HashableUtils.fromNullable(contestInformation.getEVotingPeriod(), "eVotingPeriod", HashableEch0155Factory::fromEvotingPeriod)
		);
	}

	static Hashable fromContestDescription(final ContestDescriptionInformationType contestDescription) {
		return contestDescription.getContestDescriptionInfo().stream()
				.map(HashableEch0155Factory::fromContestDescriptionInformation)
				.collect(toHashableList());
	}

	static Hashable fromContestDescriptionInformation(final ContestDescriptionInformationType.ContestDescriptionInfo contestDescriptionInformation) {
		return HashableList.of(
				HashableString.from(contestDescriptionInformation.getLanguage()),
				HashableString.from(contestDescriptionInformation.getContestDescription())
		);
	}

	static Hashable fromEvotingPeriod(final EVotingPeriodType eVotingPeriod) {
		return HashableList.of(
				HashableUtils.fromDate(eVotingPeriod.getEVotingPeriodFrom()),
				HashableUtils.fromDate(eVotingPeriod.getEVotingPeriodTill())
		);
	}

	static Hashable fromCandidateTextInformation(
			@Nullable
			final CandidateTextInformationType candidateTextInformation) {
		return HashableUtils.fromNullable(candidateTextInformation, "candidateTextInformation",
				cti -> cti.getCandidateTextInfo().stream()
						.map(HashableEch0155Factory::fromCandidateTextInfo)
						.collect(toHashableList()));
	}

	static Hashable fromDomainOfInfluence(final DomainOfInfluenceType domainOfInfluence) {
		return HashableList.of(
				HashableString.from(domainOfInfluence.getDomainOfInfluenceType().value()),
				HashableString.from(domainOfInfluence.getLocalDomainOfInfluenceIdentification()),
				HashableString.from(domainOfInfluence.getDomainOfInfluenceName()),
				HashableUtils.fromNullableString(domainOfInfluence.getDomainOfInfluenceShortname(), "domainOfInfluenceShortname")
		);
	}

	static Hashable fromCountingCircle(final CountingCircleType countingCircle) {
		return HashableList.of(
				HashableUtils.fromNullable(countingCircle.getCountingCircleId(), "countingCircleId", HashableEch0155Factory::fromCountingCircleId),
				HashableUtils.fromNullableString(countingCircle.getCountingCircleName(), "countingCircleName")
		);
	}

	static Hashable fromVote(final VoteType vote) {
		return HashableList.of(
				fromVoteIdentification(vote.getVoteIdentification()),
				HashableString.from(vote.getDomainOfInfluenceIdentification()),
				HashableUtils.fromNullable(vote.getVoteDescription(), "voteDescription", HashableEch0155Factory::fromVoteDescription)
		);
	}

	static Hashable fromVoteDescription(final VoteDescriptionInformationType voteDescription) {
		return voteDescription.getVoteDescriptionInfo().stream()
				.map(HashableEch0155Factory::fromVoteDescriptionInfo)
				.collect(toHashableList());
	}

	static Hashable fromVoteDescriptionInfo(final VoteDescriptionInformationType.VoteDescriptionInfo voteDescriptionInfo) {
		return HashableList.of(
				HashableString.from(voteDescriptionInfo.getLanguage()),
				HashableString.from(voteDescriptionInfo.getVoteDescription())
		);
	}

	static Hashable fromElectionDescriptionInfo(final ElectionDescriptionInformationType.ElectionDescriptionInfo electionDescriptionInfo) {
		return HashableList.of(
				HashableString.from(electionDescriptionInfo.getLanguage()),
				HashableUtils.fromNullableString(electionDescriptionInfo.getElectionDescriptionShort(), "electionDescriptionShort"),
				HashableString.from(electionDescriptionInfo.getElectionDescription())
		);
	}

	static Hashable fromElection(final ElectionType electionType) {
		return HashableList.of(
				HashableString.from(electionType.getElectionIdentification()),
				HashableBigInteger.from(electionType.getTypeOfElection()),
				HashableUtils.fromNullableBigInteger(electionType.getElectionPosition(), "electionPosition"),
				electionType.getElectionDescription().getElectionDescriptionInfo().stream()
						.map(HashableEch0155Factory::fromElectionDescriptionInfo)
						.collect(toHashableList()),
				HashableBigInteger.from(electionType.getNumberOfMandates()),
				electionType.getReferencedElection().stream()
						.map(HashableEch0155Factory::fromReferencedElectionInformation)
						.collect(toHashableList())
		);
	}

	static Hashable fromReferencedElectionInformation(final ReferencedElectionInformationType referencedElectionInformation) {
		return HashableList.of(
				HashableString.from(referencedElectionInformation.getReferencedElection()),
				HashableBigInteger.from(referencedElectionInformation.getElectionRelation())
		);
	}

	static Hashable fromVotingCard(final VotingCardType votingCard) {
		return HashableList.of(
				HashableUtils.fromNullableString(votingCard.getVotingCardNumber(), "votingCardNumber"),
				HashableUtils.fromNullable(votingCard.getVotingPersonIdentification(),
						"votingPersonIdentification",
						HashableEch0155Factory::fromVotingPersonIdentification),
				votingCard.getDomainOfInfluence().stream()
						.map(HashableEch0155Factory::fromDomainOfInfluence)
						.collect(toHashableList()),
				HashableUtils.fromNullableBigInteger(votingCard.getVoterType(), "voterType"),
				HashableUtils.fromNullableBigInteger(votingCard.getVotingChannel(), "votingChannel"),
				HashableUtils.fromNullableDate(votingCard.getDateOfVoting(), "dateOfVoting"),
				HashableUtils.fromNullableDate(votingCard.getTimeOfVoting(), "timeOfVoting"),
				HashableUtils.fromNullableString(votingCard.getPlaceOfVoting(), "placeOfVoting"),
				HashableUtils.fromNullableBoolean(votingCard.isElectronicVotingCardYesNo(), "electronicVotingCardYesNo")
		);
	}

	static Hashable fromVotingPersonIdentification(final VotingPersonIdentificationType votingPersonIdentification) {
		return HashableList.of(
				HashableUtils.fromNullable(votingPersonIdentification.getVn(), "vn", vn -> HashableBigInteger.from(BigInteger.valueOf(vn))),
				HashableEch0044Factory.fromNamedPersonId(votingPersonIdentification.getLocalPersonId()),
				votingPersonIdentification.getOtherPersonId().stream()
						.map(HashableEch0044Factory::fromNamedPersonId)
						.collect(toHashableList()),
				HashableUtils.fromNullableString(votingPersonIdentification.getOfficialName(), "officialName"),
				HashableUtils.fromNullableString(votingPersonIdentification.getFirstName(), "firstName"),
				HashableUtils.fromNullableString(votingPersonIdentification.getSex(), "sex"),
				HashableUtils.fromNullable(votingPersonIdentification.getDateOfBirth(), "dateOfBirth", HashableEch0044Factory::fromDatePartiallyKnown)
		);
	}

	static Hashable fromElectionGroupDescription(
			@Nullable
			final ElectionGroupDescriptionType electionGroupDescription) {
		return HashableUtils.fromNullable(electionGroupDescription, "electionGroupDescription",
				egd -> egd.getElectionDescriptionInfo().stream()
						.map(HashableEch0155Factory::fromElectionDescriptionInfo)
						.collect(toHashableList()));
	}

	static Hashable fromListDescriptionInfo(final ListDescriptionInformationType.ListDescriptionInfo listDescriptionInfo) {
		return HashableList.of(
				HashableString.from(listDescriptionInfo.getLanguage()),
				HashableUtils.fromNullableString(listDescriptionInfo.getListDescriptionShort(), "listDescriptionShort"),
				HashableString.from(listDescriptionInfo.getListDescription())
		);
	}

	static Hashable fromTieBreakQuestion(
			@Nullable
			final TieBreakQuestionType tieBreakQuestion) {
		return HashableUtils.fromNullable(tieBreakQuestion, "tieBreakQuestion", tbq -> tbq.getTieBreakQuestionInfo().stream()
				.map(HashableEch0155Factory::fromTieBreakQuestionInfo)
				.collect(toHashableList()));
	}

	static Hashable fromTieBreakQuestionInfo(final TieBreakQuestionType.TieBreakQuestionInfo tieBreakQuestionInfo) {
		return HashableList.of(
				HashableString.from(tieBreakQuestionInfo.getLanguage()),
				HashableUtils.fromNullableString(tieBreakQuestionInfo.getTieBreakQuestionTitle(), "tieBreakQuestionTitle"),
				HashableString.from(tieBreakQuestionInfo.getTieBreakQuestion()),
				HashableUtils.fromNullableString(tieBreakQuestionInfo.getTieBreakQuestion2(), "tieBreakQuestion2")
		);
	}

	static Hashable fromIdentifier(final String identifier) {
		return HashableString.from(identifier);
	}

	static Hashable fromContestIdentification(final String contestIdentification) {
		return fromIdentifier(contestIdentification);
	}

	static Hashable fromCountingCircleId(final String countingCircleId) {
		return fromIdentifier(countingCircleId);
	}

	static Hashable fromVoteIdentification(final String voteIdentification) {
		return fromIdentifier(voteIdentification);
	}

	static Hashable fromBallotIdentification(final String ballotIdentification) {
		return fromIdentifier(ballotIdentification);
	}

	static Hashable fromQuestionId(final String questionIdentification) {
		return fromIdentifier(questionIdentification);
	}

	static Hashable fromElectionIdentification(final String electionGroupIdentification) {
		return fromIdentifier(electionGroupIdentification);
	}

	static Hashable fromListIdentification(final String listIdentification) {
		return fromIdentifier(listIdentification);
	}

	static Hashable fromWriteIn(final String writeIn) {
		return HashableString.from(writeIn);
	}

	static Hashable fromCandidateReferenceOnPosition(final String candidateReferenceOnPosition) {
		return HashableString.from(candidateReferenceOnPosition);
	}
}