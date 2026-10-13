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
package ch.post.it.evoting.evotinglibraries.xml.generators;

import static ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils.now;
import static ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils.toXMLGregorianCalendar;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.IntStream;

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
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectoralBoardType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EligibilityType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListUnionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupVoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupVotesType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.RegisterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoterType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.WriteInPositionType;

public final class ConfigurationIdentifierGenerator {

	public static final int DEFAULT_NUMBER_OF_VOTERS = 40;

	private ConfigurationIdentifierGenerator() {
		// Intentionally left blank.
	}

	/**
	 * @return a fully valid configuration whose identifiers are all globally unique.
	 */
	public static Configuration generate() {
		final ContestType contest = contest("contest", "electoralBoard")
				.withElectionGroup(electionGroup("electionGroup",
						electionInformation("election", "emptyList")
								.withCandidate(candidate("candidate1"), candidate("candidate2"))
								.withList(list("list", candidatePosition("candidateList", "candidate1")))
								.withWriteInPosition(writeInPosition("writeInPosition"))
								.withListUnion(listUnion("listUnion1"), listUnion("listUnion2"))))
				.withVoteInformation(voteInformation("vote", ballot("ballot", standardBallot("question", "answer1", "answer2"))))
				.withPresentationGroups(presentationGroups(
						presentationGroup("presentationGroup1")
								.withElectionGroups(presentationGroupElectionGroups(
										abstentionPositions("abstentionPosition1", "abstentionPosition2"))),
						presentationGroup("presentationGroup2")
								.withVotes(presentationGroupVotes(abstentionPositions("abstentionPosition3", "abstentionPosition4")))));
		return generate(contest);
	}

	public static Configuration generate(final ContestType contest) {
		return generate(contest, authorizations("authorization", "domainOfInfluence", "countingCircle"));
	}

	public static Configuration generate(final ContestType contest, final AuthorizationsType authorizations) {
		return new Configuration()
				.withContest(contest)
				.withAuthorizations(authorizations)
				.withRegister(register(DEFAULT_NUMBER_OF_VOTERS));
	}

	public static ContestType contest(final String contestId, final String electoralBoardId) {
		return new ContestType()
				.withContestIdentification(contestId)
				.withElectoralBoard(electoralBoard(electoralBoardId))
				.withPresentationGroups(new PresentationGroupsType());
	}

	public static ElectionGroupType electionGroup(final String electionGroupId, final ElectionInformationType... electionInformation) {
		return new ElectionGroupType()
				.withElectionGroupIdentification(electionGroupId)
				.withElectionInformation(electionInformation);
	}

	public static ElectionInformationType electionInformation(final String electionId, final String emptyListId) {
		return electionInformation(electionId, emptyListId, BigInteger.ONE);
	}

	public static ElectionInformationType electionInformation(final String electionId, final String emptyListId,
			final BigInteger candidateAccumulation) {
		return new ElectionInformationType()
				.withElection(election(electionId, candidateAccumulation))
				.withEmptyList(emptyList(emptyListId));
	}

	public static CandidateType candidate(final String candidateId) {
		return new CandidateType().withCandidateIdentification(candidateId);
	}

	public static CandidateType explicitCandidate(final String candidateId) {
		final LocalDateTime date = now();
		return explicitCandidate(candidateId, "familyName %s".formatted(candidateId), "firstName %s".formatted(candidateId),
				"callName %s".formatted(candidateId), date, date);
	}

	public static CandidateType explicitCandidate(final String candidateId, final String familyName, final String firstName, final String callName,
			final LocalDateTime dateOfBirth, final LocalDateTime yearOfBirth) {
		return candidate(candidateId)
				.withEligibility(EligibilityType.EXPLICIT)
				.withFamilyName(familyName)
				.withFirstName(firstName)
				.withCallName(callName)
				.withDateOfBirth(toXMLGregorianCalendar(dateOfBirth))
				.withYearOfBirth(toXMLGregorianCalendar(yearOfBirth));
	}

	public static ListType list(final String listId, final CandidatePositionType... candidatePositions) {
		return new ListType()
				.withListIdentification(listId)
				.withCandidatePosition(candidatePositions);
	}

	public static ListUnionType listUnion(final String listUnionId) {
		return new ListUnionType().withListUnionIdentification(listUnionId);
	}

	public static CandidatePositionType candidatePosition(final String candidateListId, final String candidateId) {
		return new CandidatePositionType()
				.withCandidateListIdentification(candidateListId)
				.withCandidateIdentification(candidateId);
	}

	public static WriteInPositionType writeInPosition(final String writeInPositionId) {
		return new WriteInPositionType().withWriteInPositionIdentification(writeInPositionId);
	}

	public static VoteInformationType voteInformation(final String voteId, final BallotType... ballots) {
		return new VoteInformationType().withVote(new VoteType()
				.withVoteIdentification(voteId)
				.withBallot(ballots));
	}

	public static BallotType ballot(final String ballotId, final StandardBallotType standardBallot) {
		return new BallotType()
				.withBallotIdentification(ballotId)
				.withStandardBallot(standardBallot);
	}

	public static BallotType ballot(final String ballotId, final VariantBallotType variantBallotType) {
		return new BallotType()
				.withBallotIdentification(ballotId)
				.withVariantBallot(variantBallotType);
	}

	public static StandardBallotType standardBallot(final String questionId, final String... answerIds) {
		return new StandardBallotType()
				.withQuestionIdentification(questionId)
				.withAnswer(Arrays.stream(answerIds)
						.map(answerId -> new StandardAnswerType().withAnswerIdentification(answerId))
						.toList());
	}

	public static VariantBallotType variantBallot(final StandardQuestionType standardQuestionType, final TieBreakQuestionType tieBreakQuestionType) {
		return new VariantBallotType()
				.withStandardQuestion(standardQuestionType)
				.withTieBreakQuestion(tieBreakQuestionType);
	}

	public static StandardQuestionType standardQuestionType(final String questionId, final String... answerIds) {
		return new StandardQuestionType()
				.withQuestionIdentification(questionId)
				.withAnswer(Arrays.stream(answerIds)
						.map(answerId -> new StandardAnswerType().withAnswerIdentification(answerId))
						.toList());
	}

	public static TieBreakQuestionType tieBreakQuestionType(final String questionId, final String... answerIds) {
		return new TieBreakQuestionType()
				.withQuestionIdentification(questionId)
				.withAnswer(Arrays.stream(answerIds)
						.map(answerId -> new TiebreakAnswerType().withAnswerIdentification(answerId))
						.toList());
	}

	public static PresentationGroupsType presentationGroups(final PresentationGroupType... presentationGroups) {
		return new PresentationGroupsType().withPresentationGroup(presentationGroups);
	}

	public static PresentationGroupType presentationGroup(final String presentationGroupId) {
		return new PresentationGroupType().withPresentationGroupIdentification(presentationGroupId);
	}

	public static PresentationGroupVotesType presentationGroupVotes(final AbstentionPositionsType abstentionPositions) {
		return new PresentationGroupVotesType().withVote(new PresentationGroupVoteType().withAbstentionPositions(abstentionPositions));
	}

	public static AbstentionPositionsType abstentionPositions(final String... abstentionPositionIds) {
		return new AbstentionPositionsType().withAbstentionPosition(Arrays.stream(abstentionPositionIds)
				.map(abstentionPositionId -> new AbstentionPositionType().withAbstentionPositionIdentification(abstentionPositionId))
				.toList());
	}

	public static AuthorizationsType authorizations(final String authorizationId, final String domainOfInfluenceId, final String countingCircleId) {
		return authorizations(authorization(authorizationId, domainOfInfluenceId, countingCircleId));
	}

	public static AuthorizationsType authorizations(final AuthorizationType... authorizations) {
		return new AuthorizationsType().withAuthorization(authorizations);
	}

	public static AuthorizationType authorization(final String authorizationId, final String domainOfInfluenceId, final String countingCircleId) {
		return authorization(authorizationId, domainOfInfluenceId, "domain of influence name %s".formatted(domainOfInfluenceId), countingCircleId,
				"counting circle name %s".formatted(countingCircleId));
	}

	public static AuthorizationType authorization(final String authorizationId, final String domainOfInfluenceId, final String domainOfInfluenceName,
			final String countingCircleId, final String countingCircleName) {
		return new AuthorizationType()
				.withAuthorizationIdentification(authorizationId)
				.withAuthorizationObject(new AuthorizationObjectType()
						.withDomainOfInfluence(new DomainOfInfluenceType()
								.withDomainOfInfluenceIdentification(domainOfInfluenceId)
								.withDomainOfInfluenceName(domainOfInfluenceName))
						.withCountingCircle(new CountingCircleType()
								.withCountingCircleIdentification(countingCircleId)
								.withCountingCircleName(countingCircleName)));
	}

	public static AuthorizationType authorization(final String authorizationId, final AuthorizationObjectType... authorizationObjects) {
		return new AuthorizationType()
				.withAuthorizationIdentification(authorizationId)
				.withAuthorizationObject(authorizationObjects);
	}

	public static AuthorizationObjectType authorizationObject(final String domainOfInfluenceId, final String countingCircleId) {
		return authorizationObject(domainOfInfluenceId, "domain of influence name %s".formatted(domainOfInfluenceId), countingCircleId,
				"counting circle name %s".formatted(countingCircleId));
	}

	public static AuthorizationObjectType authorizationObject(final String domainOfInfluenceId, final String doimainOfInfluenceName,
			final String countingCircleId, final String countingCircleName) {
		return new AuthorizationObjectType()
				.withDomainOfInfluence(new DomainOfInfluenceType()
						.withDomainOfInfluenceIdentification(domainOfInfluenceId)
						.withDomainOfInfluenceName(doimainOfInfluenceName)
				)
				.withCountingCircle(new CountingCircleType()
						.withCountingCircleIdentification(countingCircleId)
						.withCountingCircleName(countingCircleName)
				);
	}

	public static RegisterType register(final String... voterIds) {
		return new RegisterType().withVoter(Arrays.stream(voterIds)
				.map(voterId -> new VoterType().withVoterIdentification(voterId))
				.toList());
	}

	private static ElectionType election(final String electionId, final BigInteger candidateAccumulation) {
		return new ElectionType()
				.withElectionIdentification(electionId)
				.withCandidateAccumulation(candidateAccumulation);
	}

	private static EmptyListType emptyList(final String emptyListId) {
		return new EmptyListType().withListIdentification(emptyListId);
	}

	private static PresentationGroupElectionGroupsType presentationGroupElectionGroups(final AbstentionPositionsType abstentionPositions) {
		return new PresentationGroupElectionGroupsType().withElectionGroup(new PresentationGroupElectionGroupType()
				.withElections(new PresentationGroupElectionsType()
						.withElection(new PresentationGroupElectionType().withAbstentionPositions(abstentionPositions))));
	}

	private static ElectoralBoardType electoralBoard(final String electoralBoardId) {
		return new ElectoralBoardType().withElectoralBoardIdentification(electoralBoardId);
	}

	private static RegisterType register(final int numberOfVoters) {
		return new RegisterType().withVoter(IntStream.range(0, numberOfVoters)
				.mapToObj(i -> new VoterType().withVoterIdentification("voter" + i))
				.toList());
	}
}
