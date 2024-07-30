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

import static com.google.common.base.Preconditions.checkState;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationObjectType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateTextInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ContestType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CountingCircleType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.DisplayLineInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.DomainOfInfluenceType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.DwellingAddressType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionRulesExplanationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectoralBoardMembersType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectoralBoardType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectronicAddressType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ExtendedAuthenticationKeyType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ExtendedAuthenticationKeysDefinitionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ExtendedAuthenticationKeysType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.HeaderType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.IncumbentTextInfoType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.IncumbentTextType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.IncumbentType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.LanguageType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListUnionDescriptionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListUnionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.OccupationalTitleInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PartyAffiliationformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PersonType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PhysicalAddressType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PositionTextInfoType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PositionTextInfoType.PositionText;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ReferencedElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.RegisterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VarListTextInfoType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VarListTextType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.WriteInCandidateType;

public interface HashableCantonConfigFactory {

	static Hashable fromConfiguration(final Configuration configuration) {
		return HashableList.of(
				fromHeader(configuration.getHeader()),
				fromContest(configuration.getContest()),
				fromAuthorizations(configuration.getAuthorizations()),
				fromRegister(configuration.getRegister())
		);
	}

	static Hashable fromConfigurationStreamedVoters(final Configuration configuration, final Hashable registerHash) {
		return HashableList.of(
				fromHeader(configuration.getHeader()),
				fromContest(configuration.getContest()),
				fromAuthorizations(configuration.getAuthorizations()),
				registerHash
		);
	}

	private static Hashable fromHeader(final HeaderType header) {
		return HashableList.of(
				HashableUtils.fromDate(header.getFileDate()),
				HashableBigInteger.from(header.getVoterTotal()),
				HashableUtils.fromNullable(header.getPartialDelivery(), "partialDelivery", HashableCantonConfigFactory::fromPartialDelivery));
	}

	private static Hashable fromPartialDelivery(final HeaderType.PartialDelivery partialDelivery) {
		return HashableList.of(
				HashableBigInteger.from(partialDelivery.getVoterFrom()),
				HashableBigInteger.from(partialDelivery.getVoterTo())
		);
	}

	private static Hashable fromContest(final ContestType contest) {
		return HashableList.of(
				HashableString.from(contest.getContestIdentification()),
				fromLanguage(contest.getContestDefaultLanguage()),
				HashableUtils.fromDate(contest.getContestDate()),
				fromContestDescription(contest.getContestDescription()),
				HashableUtils.fromDate(contest.getEvotingFromDate()),
				HashableUtils.fromDate(contest.getEvotingToDate()),
				fromElectoralBoard(contest.getElectoralBoard()),
				HashableUtils.fromNullable(contest.getExtendedAuthenticationKeys(), "electoralAuthority",
						HashableCantonConfigFactory::fromExtendedAuthenticationKeys),
				HashableUtils.fromNullableCollection(contest.getElectionGroupBallot(), "electionGroupBallot",
						HashableCantonConfigFactory::fromElectionGroupBallot),
				HashableUtils.fromNullableCollection(contest.getVoteInformation(), "voteInformation",
						HashableCantonConfigFactory::fromVoteInformation)
		);
	}

	private static Hashable fromElectionGroupBallot(final List<ElectionGroupBallotType> electionGroupBallot) {
		return electionGroupBallot.stream()
				.map(HashableCantonConfigFactory::fromElectionGroupBallot)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromElectionGroupBallot(final ElectionGroupBallotType electionGroupBallot) {
		return HashableList.of(
				HashableString.from(electionGroupBallot.getElectionGroupIdentification()),
				HashableString.from(electionGroupBallot.getDomainOfInfluence()),
				fromElectionGroupDescription(electionGroupBallot.getElectionGroupDescription()),
				HashableBigInteger.from(electionGroupBallot.getElectionGroupPosition()),
				fromElectionInformation(electionGroupBallot.getElectionInformation())
		);
	}

	private static Hashable fromElectionGroupDescription(final ElectionGroupDescriptionInformationType electionGroupDescription) {
		return electionGroupDescription.getElectionGroupDescriptionInfo().stream()
				.map(HashableCantonConfigFactory::fromElectionGroupDescriptionInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromElectionGroupDescriptionInfo(
			final ElectionGroupDescriptionInformationType.ElectionGroupDescriptionInfo electionGroupDescriptionInfo) {
		return HashableList.of(
				fromLanguage(electionGroupDescriptionInfo.getLanguage()),
				HashableString.from(electionGroupDescriptionInfo.getElectionGroupDescription())
		);
	}

	private static Hashable fromLanguage(final LanguageType language) {
		return HashableString.from(language.value());
	}

	private static Hashable fromContestDescription(final ContestDescriptionInformationType contestDescriptions) {
		return contestDescriptions.getContestDescriptionInfo().stream().map(HashableCantonConfigFactory::fromContestDescriptionInformation)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromContestDescriptionInformation(final ContestDescriptionInformationType.ContestDescriptionInfo contestDescription) {
		return HashableList.of(
				fromLanguage(contestDescription.getLanguage()),
				HashableString.from(contestDescription.getContestDescription())
		);
	}

	private static Hashable fromElectoralBoard(final ElectoralBoardType electoralBoard) {
		return HashableList.of(
				HashableString.from(electoralBoard.getElectoralBoardIdentification()),
				HashableString.from(electoralBoard.getElectoralBoardName()),
				HashableString.from(electoralBoard.getElectoralBoardDescription()),
				fromElectoralBoardMembers(electoralBoard.getElectoralBoardMembers())
		);
	}

	private static Hashable fromElectoralBoardMembers(final ElectoralBoardMembersType members) {
		return members.getElectoralBoardMemberName().stream().collect(HashableUtils.stringsToHashableList());
	}

	private static Hashable fromExtendedAuthenticationKeys(final ExtendedAuthenticationKeysDefinitionType extendedAuthenticationKeys) {
		return extendedAuthenticationKeys.getKeyName().stream().collect(HashableUtils.stringsToHashableList());
	}

	private static Hashable fromElectionInformation(final List<ElectionInformationType> electionInformation) {
		return electionInformation.stream().map(HashableCantonConfigFactory::fromElectionInformation).collect(HashableList.toHashableList());
	}

	private static Hashable fromElectionInformation(final ElectionInformationType electionInformation) {
		return HashableList.of(
				fromElection(electionInformation.getElection()),
				HashableUtils.fromNullableCollection(electionInformation.getCandidate(), "candidate",
						HashableCantonConfigFactory::fromCandidate),
				HashableUtils.fromNullableCollection(electionInformation.getList(), "list", HashableCantonConfigFactory::fromList),
				fromEmptyList(electionInformation.getEmptyList()),
				HashableUtils.fromNullableCollection(electionInformation.getListUnion(), "listUnion",
						HashableCantonConfigFactory::fromListUnion),
				HashableUtils.fromNullableCollection(electionInformation.getWriteInCandidate(), "writeInCandidate",
						HashableCantonConfigFactory::fromWriteInCandidate)
		);
	}

	private static Hashable fromWriteInCandidate(final List<WriteInCandidateType> writeInCandidate) {
		return writeInCandidate.stream().map(HashableCantonConfigFactory::fromWriteInCandidate).collect(HashableList.toHashableList());
	}

	private static Hashable fromWriteInCandidate(final WriteInCandidateType writeInCandidate) {
		return HashableList.of(
				HashableString.from(writeInCandidate.getWriteInCandidateIdentification()),
				HashableBigInteger.from(writeInCandidate.getPosition()),
				fromPositionTextInfo(writeInCandidate.getReturnCodeWriteInDescriptionInfo())
		);
	}

	private static Hashable fromElection(final ElectionType election) {
		return HashableList.of(
				HashableString.from(election.getElectionIdentification()),
				HashableBigInteger.from(election.getTypeOfElection()),
				HashableUtils.fromNullable(election.getElectionRulesExplanation(), "electionRulesExplanation",
						HashableCantonConfigFactory::fromElectionRulesExplanation),
				fromElectionDescription(election.getElectionDescription()),
				HashableBigInteger.from(election.getElectionPosition()),
				HashableBigInteger.from(election.getNumberOfMandates()),
				HashableString.from(Boolean.toString(election.isWriteInsAllowed())),
				HashableBigInteger.from(election.getCandidateAccumulation()),
				HashableBigInteger.from(election.getMinimalCandidateSelectionInList()),
				HashableUtils.fromNullableCollection(election.getReferencedElection(), "referencedElection",
						HashableCantonConfigFactory::fromReferencedElection)
		);
	}

	private static Hashable fromElectionRulesExplanation(final ElectionRulesExplanationType electionRulesExplanationType) {
		return electionRulesExplanationType.getDisplayLineInfo().stream().map(HashableCantonConfigFactory::fromDisplayLineInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromDisplayLineInfo(final ElectionRulesExplanationType.DisplayLineInfo displayLineInfo) {
		return HashableList.of(
				HashableCantonConfigFactory.fromLanguage(displayLineInfo.getLanguage()),
				HashableString.from(displayLineInfo.getDisplayLineText())
		);
	}

	private static Hashable fromElectionDescription(final ElectionDescriptionInformationType electionDescription) {
		return electionDescription.getElectionDescriptionInfo().stream().map(HashableCantonConfigFactory::fromElectionDescriptionInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromElectionDescriptionInfo(final ElectionDescriptionInformationType.ElectionDescriptionInfo electionDescriptionInfo) {
		return HashableList.of(
				fromLanguage(electionDescriptionInfo.getLanguage()),
				HashableString.from(electionDescriptionInfo.getElectionDescriptionShort()),
				HashableString.from(electionDescriptionInfo.getElectionDescription())
		);
	}

	private static Hashable fromReferencedElection(final List<ReferencedElectionInformationType> referencedElection) {
		return referencedElection.stream().map(HashableCantonConfigFactory::fromReferencedElectionInformation).collect(HashableList.toHashableList());
	}

	private static Hashable fromReferencedElectionInformation(final ReferencedElectionInformationType referencedElection) {
		return HashableList.of(
				HashableString.from(referencedElection.getReferencedElection()),
				HashableBigInteger.from(referencedElection.getElectionRelation())
		);
	}

	private static Hashable fromCandidate(final List<CandidateType> candidate) {
		return candidate.stream().map(HashableCantonConfigFactory::fromCandidate).collect(HashableList.toHashableList());
	}

	private static Hashable fromCandidate(final CandidateType candidate) {
		return HashableList.of(
				HashableString.from(candidate.getCandidateIdentification()),
				HashableUtils.fromNullableString(candidate.getMrMrs(), "mrMrs"),
				HashableUtils.fromNullableString(candidate.getTitle(), "title"),
				HashableUtils.fromNullableString(candidate.getFamilyName(), "familyName"),
				HashableUtils.fromNullableString(candidate.getFirstName(), "firstName"),
				HashableString.from(candidate.getCallName()),
				fromCandidateTextInformation(candidate.getCandidateText()),
				HashableUtils.fromDate(candidate.getDateOfBirth()),
				HashableString.from(candidate.getSex()),
				fromIncumbent(candidate.getIncumbent()),
				HashableUtils.fromNullable(candidate.getDwellingAddress(), "dwellingAddress",
						HashableCantonConfigFactory::fromDwellingAddress),
				fromSwiss(candidate.getSwiss()),
				HashableUtils.fromNullable(candidate.getOccupationalTitle(), "occupationalTitle",
						HashableCantonConfigFactory::fromOccupationalTitle),
				HashableUtils.fromNullableInteger(candidate.getPosition(), "position"),
				HashableUtils.fromNullableString(candidate.getReferenceOnPosition(), "referenceOnPosition"),
				HashableUtils.fromNullable(candidate.getPartyAffiliation(), "partyAffiliation",
						HashableCantonConfigFactory::fromPartyAffiliation),
				HashableString.from(candidate.getEligibility().value()),
				fromDisplayLineInformation(candidate.getDisplayCandidateLine1()),
				fromDisplayLineInformation(candidate.getDisplayCandidateLine2()),
				HashableUtils.fromNullable(candidate.getDisplayCandidateLine3(), "displayCandidateLine3",
						HashableCantonConfigFactory::fromDisplayLineInformation),
				HashableUtils.fromNullable(candidate.getDisplayCandidateLine4(), "displayCandidateLine4",
						HashableCantonConfigFactory::fromDisplayLineInformation),
				HashableUtils.fromNullable(candidate.getDisplayCandidateLine5(), "displayCandidateLine5",
						HashableCantonConfigFactory::fromDisplayLineInformation)
		);
	}

	private static Hashable fromDisplayLineInformation(final DisplayLineInformationType displayLineInformation) {
		return displayLineInformation.getDisplayLineInfo().stream().map(HashableCantonConfigFactory::fromDisplayLineInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromDisplayLineInfo(final DisplayLineInformationType.DisplayLineInfo displayLineInfo) {
		return HashableList.of(
				HashableCantonConfigFactory.fromLanguage(displayLineInfo.getLanguage()),
				HashableString.from(displayLineInfo.getDisplayLineText())
		);
	}

	private static Hashable fromCandidateTextInformation(final CandidateTextInformationType candidateTextInformation) {
		return candidateTextInformation.getCandidateTextInfo().stream().map(HashableCantonConfigFactory::fromCandidateTextInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromCandidateTextInfo(final CandidateTextInformationType.CandidateTextInfo candidateTextInfo) {
		return HashableList.of(
				fromLanguage(candidateTextInfo.getLanguage()),
				HashableString.from(candidateTextInfo.getCandidateText())
		);
	}

	private static Hashable fromIncumbent(final IncumbentType incumbent) {
		return HashableList.of(
				HashableString.from(Boolean.toString(incumbent.isIncumbent())),
				HashableUtils.fromNullable(incumbent.getIncumbentText(), "incumbentText", HashableCantonConfigFactory::fromIncumbentText)
		);
	}

	private static Hashable fromIncumbentText(final IncumbentTextType incumbentText) {
		return incumbentText.getIncumbentTextInfo().stream().map(HashableCantonConfigFactory::fromIncumbentTextInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromIncumbentTextInfo(final IncumbentTextInfoType incumbentTextInfo) {
		return HashableList.of(
				fromLanguage(incumbentTextInfo.getLanguage()),
				HashableString.from(incumbentTextInfo.getIncumbentText())
		);
	}

	private static Hashable fromDwellingAddress(final DwellingAddressType dwellingAddress) {
		final boolean hasSwissZipCode = dwellingAddress.getSwissZipCode() != null;
		final boolean hasForeignZipCode = dwellingAddress.getForeignZipCode() != null;

		checkState(hasSwissZipCode ^ hasForeignZipCode, "Either swissZipCode or foreignZipCode must be present.");

		return HashableList.of(
				HashableUtils.fromNullableString(dwellingAddress.getStreet(), "street"),
				HashableUtils.fromNullableString(dwellingAddress.getHouseNumber(), "houseNumber"),
				hasSwissZipCode ?
						HashableBigInteger.from(BigInteger.valueOf(dwellingAddress.getSwissZipCode())) :
						HashableString.from(dwellingAddress.getForeignZipCode()),
				HashableString.from(dwellingAddress.getTown())
		);
	}

	private static Hashable fromSwiss(final CandidateType.Swiss swiss) {
		return HashableUtils.fromNullableCollection(swiss.getOrigin(), "origin", f -> f.stream().collect(HashableUtils.stringsToHashableList()));
	}

	private static Hashable fromOccupationalTitle(final OccupationalTitleInformationType occupationalTitle) {
		return occupationalTitle.getOccupationalTitleInfo().stream().map(HashableCantonConfigFactory::fromOccupationalTitleInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromOccupationalTitleInfo(final OccupationalTitleInformationType.OccupationalTitleInfo occupationalTitle) {
		return HashableList.of(
				fromLanguage(occupationalTitle.getLanguage()),
				HashableString.from(occupationalTitle.getOccupationalTitle())
		);
	}

	private static Hashable fromPartyAffiliation(final PartyAffiliationformationType partyAffiliation) {
		return partyAffiliation.getPartyAffiliationInfo().stream().map(HashableCantonConfigFactory::fromPartyAffiliationInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromPartyAffiliationInfo(final PartyAffiliationformationType.PartyAffiliationInfo partyAffiliationInfo) {
		return HashableList.of(
				fromLanguage(partyAffiliationInfo.getLanguage()),
				HashableString.from(partyAffiliationInfo.getPartyAffiliationShort()),
				HashableUtils.fromNullableString(partyAffiliationInfo.getPartyAffiliationLong(), "partyAffiliationLong")
		);
	}

	private static Hashable fromList(final List<ListType> list) {
		return list.stream().map(HashableCantonConfigFactory::fromList).collect(HashableList.toHashableList());
	}

	private static Hashable fromList(final ListType list) {
		return HashableList.of(
				HashableString.from(list.getListIdentification()),
				HashableString.from(list.getListIndentureNumber()),
				fromListDescription(list.getListDescription()),
				HashableBigInteger.from(list.getListOrderOfPrecedence()),
				HashableUtils.fromNullableCollection(list.getCandidatePosition(), "candidatePosition",
						HashableCantonConfigFactory::fromCandidatePosition),
				HashableUtils.fromNullable(list.getVarListText1(), "varListText1", HashableCantonConfigFactory::fromVarListText),
				HashableUtils.fromNullable(list.getVarListText2(), "varListText2", HashableCantonConfigFactory::fromVarListText),
				fromDisplayLineInformation(list.getDisplayListLine1()),
				HashableUtils.fromNullable(list.getDisplayListLine2(), "displayListLine2",
						HashableCantonConfigFactory::fromDisplayLineInformation),
				HashableUtils.fromNullable(list.getDisplayListLine3(), "displayListLine3",
						HashableCantonConfigFactory::fromDisplayLineInformation),
				HashableUtils.fromNullable(list.getDisplayListLine4(), "displayListLine4",
						HashableCantonConfigFactory::fromDisplayLineInformation),
				HashableUtils.fromNullable(list.getDisplayListLine5(), "displayListLine5",
						HashableCantonConfigFactory::fromDisplayLineInformation)
		);
	}

	private static Hashable fromListDescription(final ListDescriptionInformationType listDescriptionInformation) {
		return listDescriptionInformation.getListDescriptionInfo().stream().map(HashableCantonConfigFactory::fromListDescriptionInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromListDescriptionInfo(final ListDescriptionInformationType.ListDescriptionInfo listDescription) {
		return HashableList.of(
				fromLanguage(listDescription.getLanguage()),
				HashableUtils.fromNullableString(listDescription.getListDescriptionShort(), "listDescriptionShort"),
				HashableString.from(listDescription.getListDescription())
		);
	}

	private static Hashable fromCandidatePosition(final List<CandidatePositionType> candidatePosition) {
		return candidatePosition.stream().map(HashableCantonConfigFactory::fromCandidatePosition).collect(HashableList.toHashableList());
	}

	private static Hashable fromCandidatePosition(final CandidatePositionType candidatePosition) {
		return HashableList.of(
				HashableString.from(candidatePosition.getCandidateListIdentification()),
				HashableBigInteger.from(candidatePosition.getPositionOnList()),
				HashableString.from(candidatePosition.getCandidateReferenceOnPosition()),
				HashableString.from(candidatePosition.getCandidateIdentification()),
				fromCandidateTextInformation(candidatePosition.getCandidateTextOnPosition())
		);
	}

	private static Hashable fromVarListText(final VarListTextType varListText) {
		return varListText.getVarListTextInfo().stream().map(HashableCantonConfigFactory::fromVarListTextInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromVarListTextInfo(final VarListTextInfoType varListTextInfo) {
		return HashableList.of(
				fromLanguage(varListTextInfo.getLanguage()),
				HashableString.from(varListTextInfo.getVarListText())
		);
	}

	private static Hashable fromEmptyList(final EmptyListType emptyList) {
		return HashableList.of(
				HashableString.from(emptyList.getListIdentification()),
				HashableString.from(emptyList.getListIndentureNumber()),
				fromListDescription(emptyList.getListDescription()),
				HashableBigInteger.from(emptyList.getListOrderOfPrecedence()),
				fromEmptyPositions(emptyList.getEmptyPosition())
		);
	}

	private static Hashable fromEmptyPositions(final List<EmptyPositionType> emptyPositions) {
		return emptyPositions.stream().map(HashableCantonConfigFactory::fromEmptyPosition).collect(HashableList.toHashableList());
	}

	private static Hashable fromEmptyPosition(final EmptyPositionType emptyPosition) {
		return HashableList.of(
				HashableString.from(emptyPosition.getEmptyPositionIdentification()),
				HashableBigInteger.from(emptyPosition.getPositionOnList()),
				fromPositionTextInfo(emptyPosition.getEmptyPositionTextInfo())
		);
	}

	private static Hashable fromPositionTextInfo(final PositionTextInfoType positionTextInfo) {
		return positionTextInfo.getPositionText().stream().map(HashableCantonConfigFactory::fromPositionText).collect(HashableList.toHashableList());
	}

	private static Hashable fromPositionText(final PositionText positionText) {
		return HashableList.of(
				fromLanguage(positionText.getLanguage()),
				HashableString.from(positionText.getPositionTextLong()),
				HashableString.from(positionText.getPositionTextShort())
		);
	}

	private static Hashable fromListUnion(final List<ListUnionType> listUnion) {
		return listUnion.stream().map(HashableCantonConfigFactory::fromListUnion).collect(HashableList.toHashableList());
	}

	private static Hashable fromListUnion(final ListUnionType listUnion) {
		return HashableList.of(
				HashableString.from(listUnion.getListUnionIdentification()),
				fromListUnionDescription(listUnion.getListUnionDescription()),
				HashableBigInteger.from(listUnion.getListUnionType()),
				listUnion.getReferencedList().stream().collect(HashableUtils.stringsToHashableList())
		);
	}

	private static Hashable fromListUnionDescription(final ListUnionDescriptionType listUnionDescription) {
		return listUnionDescription.getListUnionDescriptionInfo().stream().map(HashableCantonConfigFactory::fromListUnionDescriptionInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromListUnionDescriptionInfo(final ListUnionDescriptionType.ListUnionDescriptionInfo listUnionDescriptionInfo) {
		return HashableList.of(
				fromLanguage(listUnionDescriptionInfo.getLanguage()),
				HashableString.from(listUnionDescriptionInfo.getListUnionDescription())
		);
	}

	private static Hashable fromVoteInformation(final List<VoteInformationType> voteInformation) {
		return voteInformation.stream().map(HashableCantonConfigFactory::fromVoteInformation).collect(HashableList.toHashableList());
	}

	private static Hashable fromVoteInformation(final VoteInformationType voteInformation) {
		final VoteType vote = voteInformation.getVote();
		return HashableList.of(
				HashableString.from(vote.getVoteIdentification()),
				HashableString.from(vote.getDomainOfInfluence()),
				fromVoteDescriptionInformation(vote.getVoteDescription()),
				HashableBigInteger.from(vote.getVotePosition()),
				fromBallot(vote.getBallot())
		);
	}

	private static Hashable fromVoteDescriptionInformation(final VoteDescriptionInformationType voteDescriptionInformation) {
		return voteDescriptionInformation.getVoteDescriptionInfo().stream().map(HashableCantonConfigFactory::fromVoteDescription)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromVoteDescription(final VoteDescriptionInformationType.VoteDescriptionInfo voteDescription) {
		return HashableList.of(
				fromLanguage(voteDescription.getLanguage()),
				HashableString.from(voteDescription.getVoteDescription())
		);
	}

	private static Hashable fromBallot(final List<BallotType> ballot) {
		return ballot.stream().map(HashableCantonConfigFactory::fromBallot).collect(HashableList.toHashableList());
	}

	private static Hashable fromBallot(final BallotType ballot) {
		final boolean isStandard = ballot.getStandardBallot() != null;
		final boolean isVariant = ballot.getVariantBallot() != null;

		checkState(isStandard ^ isVariant, "Ballot must be either standard or variant. [ballotIdentification=%s, ballotPosition=%s]",
				ballot.getBallotIdentification(), ballot.getBallotPosition());

		return HashableList.of(
				HashableString.from(ballot.getBallotIdentification()),
				HashableBigInteger.from(ballot.getBallotPosition()),
				HashableUtils.fromNullable(ballot.getBallotDescription(), "ballotDescription", HashableCantonConfigFactory::fromBallotDescription),
				isStandard ?
						fromStandardBallot(ballot.getStandardBallot()) :
						fromVariantBallot(ballot.getVariantBallot())
		);
	}

	private static Hashable fromBallotDescription(final BallotDescriptionInformationType ballotDescriptionInformation) {
		return ballotDescriptionInformation.getBallotDescriptionInfo().stream().map(HashableCantonConfigFactory::fromBallotDescriptionInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromBallotDescriptionInfo(final BallotDescriptionInformationType.BallotDescriptionInfo ballotDescription) {
		final List<Hashable> elements = new ArrayList<>();
		elements.add(fromLanguage(ballotDescription.getLanguage()));
		elements.add(HashableUtils.fromNullableString(ballotDescription.getBallotDescriptionLong(), "ballotDescriptionLong"));
		elements.add(HashableUtils.fromNullableString(ballotDescription.getBallotDescriptionShort(), "ballotDescriptionShort"));

		return HashableList.from(elements);
	}

	private static Hashable fromStandardBallot(final StandardBallotType standardBallot) {
		return HashableList.of(
				HashableString.from(standardBallot.getQuestionIdentification()),
				HashableString.from(standardBallot.getQuestionNumber()),
				HashableUtils.fromNullableBigInteger(standardBallot.getAnswerType(), "answerType"),
				fromBallotQuestion(standardBallot.getBallotQuestion()),
				fromAnswer(standardBallot.getAnswer())
		);
	}

	private static Hashable fromBallotQuestion(final BallotQuestionType ballotQuestion) {
		return ballotQuestion.getBallotQuestionInfo().stream().map(HashableCantonConfigFactory::fromBallotQuestionInfo)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromBallotQuestionInfo(final BallotQuestionType.BallotQuestionInfo ballotQuestionInfo) {
		return HashableList.of(
				fromLanguage(ballotQuestionInfo.getLanguage()),
				HashableString.from(ballotQuestionInfo.getBallotQuestionTitle()),
				HashableString.from(ballotQuestionInfo.getBallotQuestion())
		);
	}

	private static Hashable fromAnswer(final List<StandardAnswerType> answer) {
		return answer.stream().map(HashableCantonConfigFactory::fromAnswer).collect(HashableList.toHashableList());
	}

	private static Hashable fromAnswer(final StandardAnswerType answer) {
		return HashableList.of(
				HashableString.from(answer.getAnswerIdentification()),
				HashableBigInteger.from(answer.getAnswerPosition()),
				HashableString.from(answer.getStandardAnswerType()),
				HashableUtils.fromNullableBoolean(answer.isHiddenAnswer(), "hiddenAnswer"),
				fromAnswerInfo(answer.getAnswerInfo())
		);
	}

	private static Hashable fromAnswerInfo(final List<AnswerInformationType> answerInformation) {
		return answerInformation.stream().map(HashableCantonConfigFactory::fromAnswerInformation).collect(HashableList.toHashableList());
	}

	private static Hashable fromAnswerInformation(final AnswerInformationType answerInformation) {
		return HashableList.of(
				fromLanguage(answerInformation.getLanguage()),
				HashableString.from(answerInformation.getAnswer())
		);
	}

	private static Hashable fromVariantBallot(final VariantBallotType variantBallot) {
		return HashableList.of(
				variantBallot.getStandardQuestion().stream().map(HashableCantonConfigFactory::fromStandardQuestion)
						.collect(HashableList.toHashableList()),
				HashableUtils.fromNullableCollection(variantBallot.getTieBreakQuestion(), "tieBreakQuestion",
						tieBreakQuestion -> tieBreakQuestion.stream().map(HashableCantonConfigFactory::fromTiebreakQuestion)
								.collect(HashableList.toHashableList()))
		);
	}

	private static Hashable fromStandardQuestion(final StandardQuestionType question) {
		return HashableList.of(
				HashableString.from(question.getQuestionIdentification()),
				HashableBigInteger.from(question.getQuestionPosition()),
				HashableString.from(question.getQuestionNumber()),
				HashableBigInteger.from(question.getAnswerType()),
				fromBallotQuestion(question.getBallotQuestion()),
				fromAnswer(question.getAnswer())
		);
	}

	private static Hashable fromTiebreakQuestion(final TieBreakQuestionType question) {
		return HashableList.of(
				HashableString.from(question.getQuestionIdentification()),
				HashableBigInteger.from(question.getQuestionPosition()),
				HashableString.from(question.getQuestionNumber()),
				HashableBigInteger.from(question.getAnswerType()),
				fromBallotQuestion(question.getBallotQuestion()),
				fromTiebreakAnswer(question.getAnswer())
		);
	}

	private static Hashable fromTiebreakAnswer(final List<TiebreakAnswerType> answer) {
		return answer.stream().map(HashableCantonConfigFactory::fromTiebreakAnswer).collect(HashableList.toHashableList());
	}

	private static Hashable fromTiebreakAnswer(final TiebreakAnswerType tiebreakAnswer) {
		return HashableList.of(
				HashableString.from(tiebreakAnswer.getAnswerIdentification()),
				HashableBigInteger.from(tiebreakAnswer.getAnswerPosition()),
				HashableUtils.fromNullableString(tiebreakAnswer.getStandardQuestionReference(), "standardQuestionReference"),
				HashableUtils.fromNullableBoolean(tiebreakAnswer.isHiddenAnswer(), "hiddenAnswer"),
				fromAnswerInfo(tiebreakAnswer.getAnswerInfo())
		);
	}

	private static Hashable fromAuthorizations(final AuthorizationsType authorizations) {
		return authorizations.getAuthorization().stream().map(HashableCantonConfigFactory::fromAuthorization)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromAuthorization(final AuthorizationType authorization) {
		return HashableList.of(
				HashableString.from(authorization.getAuthorizationIdentification()),
				HashableString.from(authorization.getAuthorizationName()),
				HashableString.from(authorization.getAuthorizationAlias()),
				HashableString.from(Boolean.toString(authorization.isAuthorizationTest())),
				HashableUtils.fromDate(authorization.getAuthorizationFromDate()),
				HashableUtils.fromDate(authorization.getAuthorizationToDate()),
				HashableBigInteger.from(authorization.getAuthorizationGracePeriod()),
				fromAuthorizationObject(authorization.getAuthorizationObject())
		);
	}

	private static Hashable fromAuthorizationObject(final List<AuthorizationObjectType> authorizationObject) {
		return authorizationObject.stream().map(HashableCantonConfigFactory::fromAuthorizationObject).collect(HashableList.toHashableList());
	}

	private static Hashable fromAuthorizationObject(final AuthorizationObjectType authorizationObject) {
		return HashableList.of(
				fromDomainOfInfluence(authorizationObject.getDomainOfInfluence()),
				fromCountingCircle(authorizationObject.getCountingCircle())
		);
	}

	private static Hashable fromDomainOfInfluence(final DomainOfInfluenceType domainOfInfluence) {
		return HashableList.of(
				HashableString.from(domainOfInfluence.getDomainOfInfluenceIdentification()),
				HashableString.from(domainOfInfluence.getDomainOfInfluenceType()),
				HashableString.from(domainOfInfluence.getDomainOfInfluenceName()),
				HashableUtils.fromNullableString(domainOfInfluence.getDomainOfInfluenceShortname(), "domainOfInfluenceShortname")
		);
	}

	private static Hashable fromCountingCircle(final CountingCircleType countingCircle) {
		return HashableList.of(
				HashableString.from(countingCircle.getCountingCircleIdentification()),
				HashableString.from(countingCircle.getCountingCircleName())
		);
	}

	private static Hashable fromRegister(final RegisterType register) {
		return register.getVoter().stream().map(HashableCantonConfigFactory::fromVoter).collect(HashableList.toHashableList());
	}

	static Hashable fromVoter(final VoterType voter) {
		return HashableList.of(
				HashableString.from(voter.getVoterIdentification()),
				HashableString.from(voter.getAuthorization()),
				HashableUtils.fromNullable(voter.getExtendedAuthenticationKeys(), "extendedAuthenticationKeys",
						HashableCantonConfigFactory::fromExtendedAuthenticationKeys),
				HashableString.from(voter.getSex().value()),
				HashableString.from(voter.getVoterType().value()),
				HashableUtils.fromNullable(voter.getPerson(), "person", HashableCantonConfigFactory::fromPerson)
		);
	}

	private static Hashable fromExtendedAuthenticationKeys(final ExtendedAuthenticationKeysType extendedAuthenticationKeys) {
		return extendedAuthenticationKeys.getExtendedAuthenticationKey().stream()
				.map(HashableCantonConfigFactory::fromExtendedAuthenticationKey)
				.collect(HashableList.toHashableList());
	}

	private static Hashable fromExtendedAuthenticationKey(final ExtendedAuthenticationKeyType extendedAuthenticationKey) {
		return HashableList.of(
				HashableString.from(extendedAuthenticationKey.getName()),
				HashableString.from(extendedAuthenticationKey.getValue())
		);
	}

	private static Hashable fromPerson(final PersonType person) {
		return HashableList.of(
				HashableString.from(person.getOfficialName()),
				HashableString.from(person.getFirstName()),
				HashableString.from(person.getSex()),
				HashableUtils.fromDate(person.getDateOfBirth()),
				fromLanguage(person.getLanguageOfCorrespondance()),
				HashableString.from(person.getResidenceCountryId()),
				fromMunicipality(person.getMunicipality()),
				HashableUtils.fromNullable(person.getPhysicalAddress(), "physicalAddress", HashableCantonConfigFactory::fromPhysicalAddress),
				HashableUtils.fromNullableCollection(person.getElectronicAddress(), "electronicAddress",
						HashableCantonConfigFactory::fromElectronicAddress)
		);
	}

	private static Hashable fromMunicipality(final PersonType.Municipality municipality) {
		return HashableList.of(
				HashableBigInteger.from(BigInteger.valueOf(municipality.getMunicipalityId())),
				HashableString.from(municipality.getMunicipalityName())
		);
	}

	private static Hashable fromPhysicalAddress(final PhysicalAddressType physicalAddress) {
		return HashableList.of(
				HashableUtils.fromNullableString(physicalAddress.getMrMrs(), "mrMrs"),
				HashableUtils.fromNullableString(physicalAddress.getTitle(), "title"),
				HashableUtils.fromNullableString(physicalAddress.getFirstName(), "firstName"),
				HashableUtils.fromNullableString(physicalAddress.getLastName(), "lastName"),
				HashableUtils.fromNullableString(physicalAddress.getStreet(), "street"),
				HashableUtils.fromNullableString(physicalAddress.getHouseNumber(), "houseNumber"),
				HashableUtils.fromNullableString(physicalAddress.getDwellingNumber(), "dwellingNumber"),
				HashableUtils.fromNullableString(physicalAddress.getPostOfficeBoxText(), "postOfficeBoxText"),
				HashableUtils.fromNullableLong(physicalAddress.getPostOfficeBoxNumber(), "postOfficeBoxNumber"),
				HashableUtils.fromNullableString(physicalAddress.getZipCode(), "zipCode"),
				HashableUtils.fromNullableString(physicalAddress.getTown(), "town"),
				HashableUtils.fromNullableString(physicalAddress.getCountry(), "country"),
				HashableString.from(physicalAddress.getCountryNameShort()),
				HashableUtils.fromNullableCollection(physicalAddress.getBelowTitleLine(), "belowTownLine",
						f -> f.stream().collect(HashableUtils.stringsToHashableList())),
				HashableUtils.fromNullableCollection(physicalAddress.getBelowNameLine(), "belowNameLine",
						f -> f.stream().collect(HashableUtils.stringsToHashableList())),
				HashableUtils.fromNullableCollection(physicalAddress.getBelowStreetLine(), "belowStreetLine",
						f -> f.stream().collect(HashableUtils.stringsToHashableList())),
				HashableUtils.fromNullableCollection(physicalAddress.getBelowPostOfficeBoxLine(), "belowPostOfficeBoxLine",
						f -> f.stream().collect(HashableUtils.stringsToHashableList())),
				HashableUtils.fromNullableCollection(physicalAddress.getBelowTownLine(), "belowTownLine",
						f -> f.stream().collect(HashableUtils.stringsToHashableList())),
				HashableUtils.fromNullableCollection(physicalAddress.getBelowCountryLine(), "belowCountryLine",
						f -> f.stream().collect(HashableUtils.stringsToHashableList())),
				HashableUtils.fromNullable(physicalAddress.getFrankingArea(), "frankingArea", f -> HashableString.from(f.value()))
		);
	}

	private static Hashable fromElectronicAddress(final List<ElectronicAddressType> electronicAddress) {
		return electronicAddress.stream().map(HashableCantonConfigFactory::fromElectronicAddress).collect(HashableList.toHashableList());
	}

	private static Hashable fromElectronicAddress(final ElectronicAddressType electronicAddress) {
		return HashableList.of(
				HashableBigInteger.from(BigInteger.valueOf(electronicAddress.getElectronicAddressType())),
				HashableString.from(electronicAddress.getElectronicAddressValue())
		);
	}
}
