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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.AnswerType;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.BallotQuestion;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Election;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionInformation;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyPosition;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardAnswer;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;

@DisplayName("ElectoralModelContextFactory")
class ElectoralModelContextFactoryTest {

	private static final ZqGroup Z_2 = new ZqGroup(BigInteger.TWO);

	private static PresentationGroup presentationGroup(final int position, final boolean abstentionAllowed,
			final ImmutableList<VoteTexts> votesTexts, final ImmutableList<ElectionTexts> electionsTexts) {
		return new PresentationGroup(UUID.randomUUID().toString(), languageMap(), position, abstentionAllowed, votesTexts, electionsTexts);
	}

	private static VoteTexts voteTexts(final String voteIdentification, final String domainOfInfluence, final int votePosition,
			final int ballotCount) {
		final ImmutableList<Ballot> ballots = IntStream.rangeClosed(1, ballotCount)
				.mapToObj(ElectoralModelContextFactoryTest::standardBallot)
				.collect(ImmutableList.toImmutableList());

		return new VoteTexts(voteIdentification, domainOfInfluence, votePosition, languageMap(), ballots, ImmutableList.emptyList());
	}

	private static Ballot standardBallot(final int ballotPosition) {
		final int answerPosition = 1;
		final StandardAnswer answer = new StandardAnswer(UUID.randomUUID().toString(), answerPosition, AnswerType.YES, languageMap());

		final String questionNumber = "1";
		return new StandardBallot(UUID.randomUUID().toString(), ballotPosition, UUID.randomUUID().toString(), questionNumber,
				new BallotQuestion(languageMap()), ImmutableList.of(answer));
	}

	private static ElectionTexts electionTexts(final String electionGroupIdentification, final String domainOfInfluence,
			final int electionGroupPosition, final int numberOfMandates) {
		final int typeOfElection = 1;
		final int candidateAccumulation = 1;
		final int minimalCandidateSelectionInList = 1;
		final Election election = new Election(electionGroupIdentification, typeOfElection, languageMap(), languageMap(), electionGroupPosition,
				numberOfMandates, false, candidateAccumulation, minimalCandidateSelectionInList, ImmutableList.emptyList());

		// The number of empty positions must match the election's numberOfMandates.
		final ImmutableList<EmptyPosition> emptyPositions = IntStream.rangeClosed(1, numberOfMandates)
				.mapToObj(positionOnList -> new EmptyPosition(UUID.randomUUID().toString(), positionOnList, languageMap()))
				.collect(ImmutableList.toImmutableList());
		final String listIndentureNumber = "1";
		final EmptyList emptyList = new EmptyList(UUID.randomUUID().toString(), listIndentureNumber, languageMap(), emptyPositions);
		final ElectionInformation electionInformation = new ElectionInformation(election, ImmutableList.emptyList(), ImmutableList.emptyList(),
				emptyList, ImmutableList.emptyList(), ImmutableList.emptyList(), ImmutableList.emptyList(), ImmutableList.emptyList());

		return new ElectionTexts(electionGroupIdentification, domainOfInfluence, electionGroupPosition, ImmutableList.of(electionInformation));
	}

	private static ImmutableMap<Language, String> languageMap() {
		return ImmutableMap.of(Language.DE, "de", Language.FR, "fr", Language.IT, "it", Language.RM, "rm");
	}

	@Nested
	@DisplayName("create with")
	class CreateTest {

		@Test
		@DisplayName("in-scope votes and elections builds the position-ordered electoral model context")
		void inScopeVotesAndElections() {
			final String domainOfInfluence = "doi";

			final PresentationGroup presentationGroupA = presentationGroup(1, true,
					ImmutableList.of(voteTexts("v1", domainOfInfluence, 1, 1)),
					ImmutableList.of(electionTexts("e1", domainOfInfluence, 2, 1)));
			final PresentationGroup presentationGroupB = presentationGroup(2, false,
					ImmutableList.of(voteTexts("v2", domainOfInfluence, 4, 3)),
					ImmutableList.of(electionTexts("e2", domainOfInfluence, 3, 2)));

			final ImmutableList<PresentationGroup> presentationGroups = ImmutableList.of(presentationGroupA, presentationGroupB);
			final ImmutableList<String> domainsOfInfluence = ImmutableList.of(domainOfInfluence);

			final ElectoralModelContext context = ElectoralModelContextFactory.create(presentationGroups, domainsOfInfluence);

			final List<ZqElement> expectedAbstentionGroups = List.of(ZqElement.create(BigInteger.ONE, Z_2),
					ZqElement.create(BigInteger.ZERO, Z_2));

			assertAll(
					() -> assertEquals(List.of(1, 1, 2, 3), context.numberOfSelectionsVector().values().stream().toList()),
					() -> assertEquals(List.of(0, 0, 1, 1), context.presentationGroupsVector().values().stream().toList()),
					() -> assertEquals(expectedAbstentionGroups, context.abstentionGroupsVector().values().stream().toList()),
					() -> assertEquals(List.of(domainOfInfluence), context.domainsOfInfluence().stream().toList()));
		}
	}
}
