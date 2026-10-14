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
package ch.post.it.evoting.evotinglibraries.domain.tally;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VariantBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;

public class ElectionEventResultUtils {

	private static final String IDENTIFICATION_DELIMITER = "|";

	private ElectionEventResultUtils() {
		// Intentionally left blank.
	}

	/**
	 * Retrieves the votes, elections and write-ins results for a given ballot box.
	 *
	 * @param electionEventContextPayload the election event context payload
	 * @param tallyComponentVotesPayload  the tally component votes payload
	 * @return the ballot box result
	 * @throws NullPointerException if the election event context payload or the tally component votes payload is null.
	 */
	public static BallotBoxResult getBallotBoxResult(final ElectionEventContextPayload electionEventContextPayload,
			final TallyComponentVotesPayload tallyComponentVotesPayload) {
		checkNotNull(electionEventContextPayload);
		checkNotNull(tallyComponentVotesPayload);
		checkArgument(electionEventContextPayload.getElectionEventContext().electionEventId().equals(tallyComponentVotesPayload.getElectionEventId()),
				"Payloads are not related, election event ids mismatch. [first id: %s, second id: %s]",
				electionEventContextPayload.getElectionEventContext().electionEventId(), tallyComponentVotesPayload.getElectionEventId());

		checkArgument(electionEventContextPayload.getElectionEventContext().verificationCardSetContexts().stream()
						.anyMatch(v -> v.getBallotBoxId().equals(tallyComponentVotesPayload.getBallotBoxId())),
				"Payloads are not related, ballot box id not found. [ballotBoxId: %s]", tallyComponentVotesPayload.getBallotBoxId());

		// Election event context.
		final ElectionEventContext electionEventContext = electionEventContextPayload.getElectionEventContext();

		// Ballot box id.
		final String ballotBoxId = tallyComponentVotesPayload.getBallotBoxId();

		// Verification card set context.
		final ImmutableList<VerificationCardSetContext> verificationCardSetContexts = electionEventContext.verificationCardSetContexts();
		final VerificationCardSetContext verificationCardSetContext = verificationCardSetContexts.stream()
				.filter(v -> v.getBallotBoxId().equals(ballotBoxId))
				.collect(MoreCollectors.onlyElement());
		final ImmutableList<String> domainsOfInfluence = verificationCardSetContext.getElectoralModelContext().domainsOfInfluence();

		// Voting option occurrence.
		final Map<String, Integer> votingOptionOccurrence = computeVotingOptionOccurrence(tallyComponentVotesPayload.getDecodedVotes());

		// Vote results.
		final ImmutableList<VoteTexts> relatedVoteTextsList = electionEventContext.votesTexts().stream()
				.filter(voteTexts -> domainsOfInfluence.contains(voteTexts.domainOfInfluence()))
				.collect(toImmutableList());
		final Map<String, Integer> votesResults = computeVotesResults(relatedVoteTextsList, votingOptionOccurrence);

		// Election candidates results.
		final ImmutableList<ElectionTexts> relatedElectionTextsList = electionEventContext.electionsTexts().stream()
				.filter(electionTexts -> domainsOfInfluence.contains(electionTexts.domainOfInfluence()))
				.collect(toImmutableList());
		final Map<String, Integer> electionCandidatesResults = computeElectionCandidatesResults(relatedElectionTextsList, votingOptionOccurrence);

		// Election supplementary votes results.
		final Map<String, Integer> electionSupplementaryVotesResults = computeElectionSupplementaryVotesResults(electionEventContext,
				domainsOfInfluence, tallyComponentVotesPayload.getDecodedVotes());

		// The election results are the combination of the election candidates results and the election supplementary votes.
		final Map<String, Integer> electionsResults = mergeElectionsResults(electionCandidatesResults, electionSupplementaryVotesResults);

		// Write-ins results.
		final Map<String, ImmutableList<String>> writeInsResults = computeWriteInsResults(electionEventContext,
				domainsOfInfluence, tallyComponentVotesPayload.getDecodedVotes(),
				tallyComponentVotesPayload.getDecodedWriteIns());

		return new BallotBoxResult(ballotBoxId, verificationCardSetContext.getVerificationCardSetDescription(),
				verificationCardSetContext.getNumberOfEligibleVoters(), tallyComponentVotesPayload.getDecodedVotes().size(), relatedVoteTextsList,
				ImmutableMap.from(votesResults), relatedElectionTextsList, ImmutableMap.from(electionsResults), ImmutableMap.from(writeInsResults));
	}

	/**
	 * Merges the election candidates results and the election supplementary votes results into a single map.
	 * <p>
	 * Both maps are keyed by {@code electionIdentification|identifier} which have to be distinct.
	 *
	 * @throws IllegalStateException if the two maps share one or more keys.
	 */
	@VisibleForTesting
	static Map<String, Integer> mergeElectionsResults(final Map<String, Integer> electionCandidatesResults,
			final Map<String, Integer> electionSupplementaryVotesResults) {
		final Set<String> overlappingKeys = electionCandidatesResults.keySet().stream()
				.filter(electionSupplementaryVotesResults::containsKey)
				.collect(Collectors.toCollection(TreeSet::new));
		checkState(overlappingKeys.isEmpty(),
				"The election candidates results and the election supplementary votes results must not share keys. [overlappingKeys: %s]",
				overlappingKeys);

		final Map<String, Integer> electionsResults = new HashMap<>();
		electionsResults.putAll(electionCandidatesResults);
		electionsResults.putAll(electionSupplementaryVotesResults);
		return electionsResults;
	}

	/**
	 * Computes the voting option occurrence based on the decoded votes.
	 * <p>
	 * The result is a map with the voting option identification as key and the number of occurrences of this key as value. The key is built using the
	 * two first elements of the actual voting option.
	 */
	private static Map<String, Integer> computeVotingOptionOccurrence(final ImmutableList<ImmutableList<ActualVotingOption>> decodedVotes) {
		return decodedVotes.stream()
				.flatMap(ImmutableList::stream)
				.collect(Collectors.toMap(
						actualVotingOption ->
								actualVotingOption.getFirstIdentifier() + IDENTIFICATION_DELIMITER + actualVotingOption.getSecondIdentifier(),
						_ -> 1,
						Integer::sum));
	}

	/**
	 * Computes the vote results based on the voting option occurrence map.
	 * <p>
	 * The result is a map with the vote identification as key and the number of occurrences of this vote as value. The key is built using the
	 * question identification and the answer identification.
	 */
	@VisibleForTesting
	static Map<String, Integer> computeVotesResults(final ImmutableList<VoteTexts> relatedVoteTextsList,
			final Map<String, Integer> votingOptionOccurrence) {

		return relatedVoteTextsList.stream()
				.flatMap(voteTexts -> voteTexts.ballots().stream()) // Ballots
				.flatMap(ballot ->
						switch (ballot) {
							// Standard ballots.
							case final StandardBallot standardBallot -> standardBallot.getAnswers().stream()
									.map(answer -> buildIdentification(standardBallot.getQuestionIdentification(),
											answer.answerIdentification()));

							// Variant ballots.
							case final VariantBallot variantBallot -> Stream.concat(
									// Standard questions.
									variantBallot.getStandardQuestions().stream()
											.flatMap(standardQuestion -> standardQuestion.answers().stream()
													.map(answer -> buildIdentification(standardQuestion.questionIdentification(),
															answer.answerIdentification()))),
									// TieBreak questions.
									variantBallot.getTieBreakQuestions().stream()
											.flatMap(tieBreakQuestion -> tieBreakQuestion.answers().stream()
													.map(answer -> buildIdentification(tieBreakQuestion.questionIdentification(),
															answer.answerIdentification()))));
						})
				.collect(Collectors.toMap(
						identification -> identification,
						identification -> votingOptionOccurrence.getOrDefault(identification, 0)
				));
	}

	/**
	 * Computes the election candidates results based on the voting option occurrence map.
	 * <p>
	 * The result is a map with the candidate identification as key and the number of occurrences of this candidate as value. The key is built using
	 * the election identification and the candidate identification.
	 */
	@VisibleForTesting
	static Map<String, Integer> computeElectionCandidatesResults(final ImmutableList<ElectionTexts> relatedElectionTextsList,
			final Map<String, Integer> votingOptionOccurrence) {
		return relatedElectionTextsList.stream()
				.flatMap(electionTexts -> electionTexts.electionsInformation().stream()) // Election information
				.flatMap(electionInformation -> {
					final String electionIdentification = electionInformation.election().electionIdentification();

					// Candidates votes.
					return electionInformation.candidates().stream()
							.map(candidate -> buildIdentification(electionIdentification, candidate.candidateIdentification()));

				})
				.collect(Collectors.toMap(
						identification -> identification,
						identification -> votingOptionOccurrence.getOrDefault(identification, 0)
				));
	}

	/**
	 * Computes the election supplementary votes results based on the decoded votes.
	 * <p>
	 * A supplementary vote is counted for a list if the voter has selected the list and one or more empty positions of the list.
	 * <p>
	 * The result is a map with the list identification as key and the number of supplementary votes for this list as value. The key is built using
	 * the election identification and the list identification.
	 */
	private static Map<String, Integer> computeElectionSupplementaryVotesResults(final ElectionEventContext electionEventContext,
			final ImmutableList<String> domainsOfInfluence, final ImmutableList<ImmutableList<ActualVotingOption>> decodedVotes) {
		return electionEventContext.electionsTexts().stream()
				.filter(electionTexts -> domainsOfInfluence.contains(electionTexts.domainOfInfluence()))
				.flatMap(electionTexts -> electionTexts.electionsInformation().stream()) // Election information
				.flatMap(electionInformation -> {
					final String electionIdentification = electionInformation.election().electionIdentification();

					// Empty positions list.
					final ImmutableList<String> emptyPositionIds = electionInformation.emptyList().emptyPositions().stream()
							.map(emptyPosition -> buildIdentification(electionIdentification, emptyPosition.emptyPositionIdentification()))
							.collect(toImmutableList());

					return electionInformation.lists().stream()
							.map(list -> {
								final String listId = buildIdentification(electionIdentification, list.listIdentification());
								final int supplementaryVotes = decodedVotes.stream()
										.mapToInt(selectedActualVotingOptions -> countSupplementaryVotesForVoter(listId, emptyPositionIds,
												selectedActualVotingOptions))
										.sum();

								return Map.entry(listId, supplementaryVotes);
							});

				})
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
	}

	private static int countSupplementaryVotesForVoter(final String listId, final ImmutableList<String> emptyPositionIds,
			final ImmutableList<ActualVotingOption> selectedActualVotingOptions) {
		final ImmutableList<String> selectedActualVotingOptionsValues = selectedActualVotingOptions.stream()
				.map(ActualVotingOption::value)
				.collect(toImmutableList());
		if (selectedActualVotingOptionsValues.contains(listId)) {
			return (int) selectedActualVotingOptionsValues.stream().filter(emptyPositionIds::contains).count();
		} else {
			return 0;
		}
	}

	/**
	 * Computes the write-ins results based on the decoded votes and decoded write-ins.
	 * <p>
	 * The result is a map with the write-ins candidate identification as key and the list of decoded write-ins for this write-ins candidate as value.
	 * The key is built using the election identification and the write-ins identification.
	 */
	private static Map<String, ImmutableList<String>> computeWriteInsResults(final ElectionEventContext electionEventContext,
			final ImmutableList<String> domainsOfInfluence, final ImmutableList<ImmutableList<ActualVotingOption>> decodedVotes,
			final ImmutableList<ImmutableList<String>> decodedWriteIns) {

		final ImmutableList<String> writeInsIds = electionEventContext.electionsTexts().stream()
				.filter(electionTexts -> domainsOfInfluence.contains(electionTexts.domainOfInfluence()))
				.flatMap(electionTexts -> electionTexts.electionsInformation().stream()) // Election information
				.filter(electionInformation -> electionInformation.election().writeInsAllowed())
				.flatMap(electionInformation -> {
					final String electionIdentification = electionInformation.election().electionIdentification();

					// WriteIns ids
					return electionInformation.writeInPositions().stream()
							.map(writeInCandidate -> buildIdentification(electionIdentification, writeInCandidate.writeInPositionIdentification()));

				})
				.collect(toImmutableList());

		return extractWriteIns(writeInsIds, decodedVotes, decodedWriteIns);
	}

	/**
	 * Collect in a map the write-ins values for each write-in id.
	 */
	private static Map<String, ImmutableList<String>> extractWriteIns(final ImmutableList<String> writeInsIds,
			final ImmutableList<ImmutableList<ActualVotingOption>> decodedVotes,
			final ImmutableList<ImmutableList<String>> decodedWriteIns) {

		return IntStream.range(0, decodedVotes.size())
				.mapToObj(voterIndex -> {
					// Extract write-ins values for each voter.
					final Map<String, String> writeInsValues = new HashMap<>();
					// As decodedWriteIns contains only the actual filled write-ins values by the voter, we use separate counter to retrieve these values.
					final AtomicInteger writeInCounter = new AtomicInteger(0);
					writeInsIds.stream().forEach(writeInsId -> {
						if (decodedVotes.get(voterIndex).stream().map(ActualVotingOption::value).collect(toImmutableList()).contains(writeInsId)) {
							writeInsValues.put(writeInsId, decodedWriteIns.get(voterIndex).get(writeInCounter.getAndIncrement()));
						}
					});
					return writeInsValues;
				})
				.flatMap(map -> map.entrySet().stream())
				// Collect in a map the write-ins values for each write-in id.
				.collect(Collectors.groupingBy(
						Map.Entry::getKey,
						Collectors.mapping(Map.Entry::getValue, toImmutableList())
				));

	}

	private static String buildIdentification(final String first, final String second) {
		return first + IDENTIFICATION_DELIMITER + second;
	}
}
