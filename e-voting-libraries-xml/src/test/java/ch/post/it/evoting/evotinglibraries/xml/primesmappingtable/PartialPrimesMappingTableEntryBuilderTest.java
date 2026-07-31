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
package ch.post.it.evoting.evotinglibraries.xml.primesmappingtable;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getAnswerCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getBlankCandidatePositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getCandidateCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getListCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getWriteInPositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.xml.XsdConstants.CANTON_CONFIG_XSD;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.PartialPrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.VotingOptionType;
import ch.post.it.evoting.evotinglibraries.xml.XmlFileRepository;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VariantBallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;

class PartialPrimesMappingTableEntryBuilderTest {

	private static ImmutableList<Configuration> configurations;

	private static Map<String, Map<String, PartialPrimesMappingTableEntryBuilder.AbstentionGroup>> abstentionGroups;

	@BeforeAll
	static void setUpAll() {
		final XmlFileRepository<Configuration> repository = new XmlFileRepository<>();
		configurations = Stream.of("Post_E2E_DEV", "Post_E2E_DEV_lists_and_write_ins", "Post_E2E_DEV_primary_secondary")
				.map(electionEvent -> String.format("testdata/election-events/%s/D1/data-integration-service/configuration-anonymized.xml",
						electionEvent))
				.map(resource -> {
					try {
						return Objects.requireNonNull(PartialPrimesMappingTableEntryBuilderTest.class.getClassLoader().getResource(resource)).toURI();
					} catch (final URISyntaxException e) {
						throw new RuntimeException(e);
					}
				}).map(Path::of)
				.map(configurationPath -> repository.read(configurationPath, CANTON_CONFIG_XSD, Configuration.class))
				.collect(toImmutableList());

		abstentionGroups = configurations.stream()
				.collect(Collectors.toMap(
						configuration -> configuration.getContest().getContestIdentification(),
						configuration -> PartialPrimesMappingTableEntryBuilder.buildAbstentionGroups(configuration,
								allDomainsOfInfluence(configuration))));
	}

	private static ImmutableList<String> allDomainsOfInfluence(final Configuration configuration) {
		return Stream.concat(
						configuration.getContest().getElectionGroup().stream().map(ElectionGroupType::getDomainOfInfluence),
						configuration.getContest().getVoteInformation().stream()
								.map(voteInformation -> voteInformation.getVote().getDomainOfInfluence()))
				.collect(toImmutableList());
	}

	@ParameterizedTest
	@MethodSource("electionInformationTypeProvider")
	void testNumberOfNonBlankListEntries(final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries,
			final ElectionInformationType electionInformationType) {
		final String electionIdentification = electionInformationType.getElection().getElectionIdentification();

		final long numberOfNonBlankListEntries = partialPrimesMappingTableEntries.stream().parallel()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.NON_BLANK))
				.filter(primesMappingTableEntry -> primesMappingTableEntry.correctnessInformation()
						.equals(getListCorrectnessInformation(electionIdentification)))
				.count();

		assertEquals(electionInformationType.getList().size(), numberOfNonBlankListEntries);
	}

	@ParameterizedTest
	@MethodSource("electionInformationTypeProvider")
	void testNumberOfBlankListEntries(final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries,
			final ElectionInformationType electionInformationType) {
		final String electionIdentification = electionInformationType.getElection().getElectionIdentification();

		final long numberOfBlankListEntries = partialPrimesMappingTableEntries.stream().parallel()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.BLANK))
				.filter(primesMappingTableEntry -> primesMappingTableEntry.correctnessInformation()
						.equals(getListCorrectnessInformation(electionIdentification)))
				.count();

		assertEquals(electionInformationType.getList().isEmpty() ? 0 : 1, numberOfBlankListEntries);
	}

	@ParameterizedTest
	@MethodSource("electionInformationTypeProvider")
	void testNumberOfCandidateEntries(final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries,
			final ElectionInformationType electionInformationType) {
		final String electionIdentification = electionInformationType.getElection().getElectionIdentification();

		final long numberOfCandidateEntries = partialPrimesMappingTableEntries.stream().parallel()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.NON_BLANK))
				.filter(primesMappingTableEntry -> primesMappingTableEntry.correctnessInformation()
						.equals(getCandidateCorrectnessInformation(electionIdentification)))
				.count();

		assertEquals(electionInformationType.getCandidate().size() * electionInformationType.getElection().getCandidateAccumulation().longValue(),
				numberOfCandidateEntries);
	}

	@ParameterizedTest
	@MethodSource("electionInformationTypeProvider")
	void testNumberOfBlankCandidatePositionEntries(final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries,
			final ElectionInformationType electionInformationType) {
		final String electionIdentification = electionInformationType.getElection().getElectionIdentification();

		final long numberOfBlankCandidatePositionEntries = partialPrimesMappingTableEntries.stream().parallel()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.BLANK))
				.filter(primesMappingTableEntry -> primesMappingTableEntry.correctnessInformation()
						.equals(getBlankCandidatePositionCorrectnessInformation(electionIdentification)))
				.count();

		assertEquals(electionInformationType.getEmptyList().getEmptyPosition().size(), numberOfBlankCandidatePositionEntries);
	}

	@ParameterizedTest
	@MethodSource("electionInformationTypeProvider")
	void testNumberOfWriteInPositionEntries(final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries,
			final ElectionInformationType electionInformationType) {
		final String electionIdentification = electionInformationType.getElection().getElectionIdentification();

		final long numberOfWriteInPositionEntries = partialPrimesMappingTableEntries.stream().parallel()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.WRITE_IN))
				.filter(primesMappingTableEntry -> primesMappingTableEntry.correctnessInformation()
						.equals(getWriteInPositionCorrectnessInformation(electionIdentification)))
				.count();

		assertEquals(electionInformationType.getWriteInPosition().size(), numberOfWriteInPositionEntries);
	}

	@ParameterizedTest
	@MethodSource("electionInformationTypeProvider")
	void testNumberOfElectionAbstentionPositionEntries(final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries,
			final ElectionInformationType electionInformationType, final boolean abstentionAllowed) {

		final String electionIdentification = electionInformationType.getElection().getElectionIdentification();
		final boolean hasLists = !electionInformationType.getList().isEmpty();

		final long numberOfAbstentionPositionEntries = partialPrimesMappingTableEntries.stream().parallel()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.ABSTENTION))
				.filter(primesMappingTableEntry ->
						primesMappingTableEntry.correctnessInformation().equals(getCandidateCorrectnessInformation(electionIdentification)) ||
								primesMappingTableEntry.correctnessInformation().equals(getListCorrectnessInformation(electionIdentification)))
				.count();

		final int expectedNumberOfPositions = abstentionAllowed ?
				electionInformationType.getElection().getNumberOfMandates() + (hasLists ? 1 : 0) :
				0;

		assertEquals(expectedNumberOfPositions, numberOfAbstentionPositionEntries);
	}

	@ParameterizedTest
	@MethodSource("voteInformationTypeProvider")
	void testNumberOfNonBlankAnswerEntries(final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries,
			final String questionIdentification, final int numberOfAnswers) {

		final long numberOfNonBlankAnswerEntries = partialPrimesMappingTableEntries.stream().parallel()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.NON_BLANK))
				.filter(primesMappingTableEntry -> primesMappingTableEntry.correctnessInformation()
						.equals(getAnswerCorrectnessInformation(questionIdentification)))
				.count();

		assertEquals(numberOfAnswers - 1, numberOfNonBlankAnswerEntries);
	}

	@ParameterizedTest
	@MethodSource("voteInformationTypeProvider")
	void testNumberOfBlankAnswerEntries(final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries,
			final String questionIdentification) {
		final long numberOfBlankAnswerEntries = partialPrimesMappingTableEntries.stream().parallel()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.BLANK))
				.filter(primesMappingTableEntry -> primesMappingTableEntry.correctnessInformation()
						.equals(getAnswerCorrectnessInformation(questionIdentification)))
				.count();

		assertEquals(1, numberOfBlankAnswerEntries);
	}

	@ParameterizedTest
	@MethodSource("voteInformationTypeProvider")
	void testNumberOfVoteAbstentionPositionEntries(final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries,
			final String questionIdentification, final int numberOfAnswers, final boolean isAbstentionAllowed) {

		final long numberOfAbstentionEntries = partialPrimesMappingTableEntries.stream().parallel()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.ABSTENTION))
				.filter(primesMappingTableEntry -> primesMappingTableEntry.correctnessInformation()
						.equals(getAnswerCorrectnessInformation(questionIdentification)))
				.count();

		assertEquals(isAbstentionAllowed ? 1 : 0, numberOfAbstentionEntries);
	}

	static Stream<Arguments> electionInformationTypeProvider() {
		return configurations.stream()
				.flatMap(configuration -> {
					final ImmutableList<String> domainsOfInfluence = Stream.concat(
									configuration.getContest().getElectionGroup().stream().map(ElectionGroupType::getDomainOfInfluence),
									configuration.getContest().getVoteInformation().stream()
											.map(voteInformation -> voteInformation.getVote().getDomainOfInfluence()))
							.collect(toImmutableList());
					final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries = PartialPrimesMappingTableEntryBuilder.create(
							configuration, domainsOfInfluence);

					return configuration.getContest().getElectionGroup().stream()
							.map(ElectionGroupType::getElectionInformation)
							.flatMap(List::stream)
							.map(electionInformationType -> {
								final String contestIdentification = configuration.getContest().getContestIdentification();
								final String electionIdentification = electionInformationType.getElection().getElectionIdentification();
								final boolean abstentionAllowed =
										Optional.ofNullable(abstentionGroups.get(contestIdentification).get(electionIdentification)).isPresent();

								return Arguments.of(partialPrimesMappingTableEntries, electionInformationType, abstentionAllowed);
							});
				});
	}

	static Stream<Arguments> voteInformationTypeProvider() {
		return configurations.stream()
				.flatMap(configuration -> {
					final ImmutableList<String> domainsOfInfluence = Stream.concat(
									configuration.getContest().getElectionGroup().stream().map(ElectionGroupType::getDomainOfInfluence),
									configuration.getContest().getVoteInformation().stream()
											.map(voteInformation -> voteInformation.getVote().getDomainOfInfluence()))
							.collect(toImmutableList());
					final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries = PartialPrimesMappingTableEntryBuilder.create(
							configuration, domainsOfInfluence);

					return configuration.getContest().getVoteInformation().stream()
							.map(VoteInformationType::getVote)
							.flatMap(voteType -> {
								final String voteIdentification = voteType.getVoteIdentification();
								final String contestIdentification = configuration.getContest().getContestIdentification();
								final boolean abstentionAllowed =
										Optional.ofNullable(abstentionGroups.get(contestIdentification).get(voteIdentification)).isPresent();

								return voteType.getBallot().stream()
										.flatMap(ballotType -> {
											if (ballotType.getStandardBallot() != null) {
												final StandardBallotType standardBallot = ballotType.getStandardBallot();

												return Stream.of(
														Arguments.of(partialPrimesMappingTableEntries, standardBallot.getQuestionIdentification(),
																standardBallot.getAnswer().size(), abstentionAllowed));
											} else {
												final VariantBallotType variantBallot = ballotType.getVariantBallot();
												return Stream.concat(
														variantBallot.getStandardQuestion().stream()
																.map(standardQuestionType -> Arguments.of(partialPrimesMappingTableEntries,
																		standardQuestionType.getQuestionIdentification(),
																		standardQuestionType.getAnswer().size(),
																		abstentionAllowed)),
														variantBallot.getTieBreakQuestion().stream()
																.map(tieBreakQuestionType -> Arguments.of(partialPrimesMappingTableEntries,
																		tieBreakQuestionType.getQuestionIdentification(),
																		tieBreakQuestionType.getAnswer().size(),
																		abstentionAllowed)));
											}
										});
							});
				});
	}
}
