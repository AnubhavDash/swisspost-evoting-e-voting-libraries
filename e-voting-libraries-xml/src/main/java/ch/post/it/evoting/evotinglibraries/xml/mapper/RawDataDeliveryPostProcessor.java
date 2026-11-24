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

import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import ch.ech.xmlns.ech_0222._3.Delivery;
import ch.ech.xmlns.ech_0222._3.ElectionRawDataType;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;

/**
 * The eCH-0222 Raw Data Delivery contains the selected actual voting options after decryption and decoding, represented by their identifiers.
 * For certain elections, it also contains statistical information, such as the list from which a voter was selected, represented by additional
 * candidate reference numbers. In special cases, such as majoritarian elections with candidates appearing on multiple lists, this statistical
 * information requires post-processing.
 */
final class RawDataDeliveryPostProcessor {

	private static final BigInteger MAJORITARIAN_ELECTION = BigInteger.TWO;

	private RawDataDeliveryPostProcessor() {
		// Intentionally left blank.
	}

	/**
	 * Post-processes, in place, the eCH-0222 delivery. The candidate references on position of the votes for candidates appearing on several
	 * lists of a majoritarian election are set by list, see {@link #assignSharedCandidateReferences(Configuration, Delivery)}.
	 *
	 * @param configuration the configuration of the event.
	 * @param delivery      the eCH-0222 delivery built from the configuration.
	 */
	static void postProcess(final Configuration configuration, final Delivery delivery) {
		checkNotNull(configuration);
		checkNotNull(delivery);

		assignSharedCandidateReferences(configuration, delivery);
	}

	/**
	 * Sets the candidate reference on position of the votes for candidates appearing on several lists of a majoritarian election (alliances).
	 * <ul>
	 *     <li>Rule 01: when the list of the ballot contains the candidate, the vote gets the reference of the candidate on this list.</li>
	 *     <li>Rule 02: otherwise (no list, empty list or a list without the candidate), the votes of the candidate are split over the candidate's
	 *     lists in proportion to the ballots per list, using the largest remainder method with ties broken by {@code listOrderOfPrecedence}, or
	 *     equal weights when no list of the candidate has a ballot. The split references are spread over the eCH-0222 with a smooth weighted
	 *     round robin.</li>
	 * </ul>
	 * Proportional elections, majoritarian elections without a candidate on several lists and the votes for candidates on one list only are left
	 * unchanged.
	 */
	private static void assignSharedCandidateReferences(final Configuration configuration, final Delivery delivery) {
		final Map<String, List<ElectionRawDataType>> electionIdToRawData = electionIdToRawData(delivery);

		configuration.getContest().getElectionGroup().stream()
				.flatMap(electionGroup -> electionGroup.getElectionInformation().stream())
				.filter(electionInformation -> MAJORITARIAN_ELECTION.equals(electionInformation.getElection().getTypeOfElection()))
				.forEach(electionInformation -> assignSharedCandidateReferencesOfElection(electionInformation,
						electionIdToRawData.getOrDefault(electionInformation.getElection().getElectionIdentification(), List.of())));
	}

	private static Map<String, List<ElectionRawDataType>> electionIdToRawData(final Delivery delivery) {
		return delivery.getRawDataDelivery().getRawData().getCountingCircleRawData().stream()
				.flatMap(countingCircleRawData -> countingCircleRawData.getElectionGroupBallotRawData().stream())
				.flatMap(electionGroupBallotRawData -> electionGroupBallotRawData.getElectionRawData().stream())
				.collect(Collectors.groupingBy(ElectionRawDataType::getElectionIdentification));
	}

	private static void assignSharedCandidateReferencesOfElection(final ElectionInformationType electionInformation,
			final List<ElectionRawDataType> electionRawData) {
		final Map<String, ImmutableList<CandidateOnList>> sharedCandidates = sharedCandidates(electionInformation);
		if (sharedCandidates.isEmpty()) {
			return;
		}

		final Map<String, Long> ballotsPerList = electionRawData.stream()
				.map(ElectionRawDataType::getListRawData)
				.filter(Objects::nonNull)
				.collect(Collectors.groupingBy(ElectionRawDataType.ListRawData::getListIdentification, Collectors.counting()));

		final Map<String, List<ElectionRawDataType.BallotPosition.Candidate>> unassignableVotes = new LinkedHashMap<>();
		electionRawData.forEach(rawData -> {
			final String ballotListId = Optional.ofNullable(rawData.getListRawData())
					.map(ElectionRawDataType.ListRawData::getListIdentification)
					.orElse(null);

			rawData.getBallotPosition().stream()
					.map(ElectionRawDataType.BallotPosition::getCandidate)
					.filter(Objects::nonNull)
					.filter(candidate -> sharedCandidates.containsKey(candidate.getCandidateIdentification()))
					.forEach(candidate -> sharedCandidates.get(candidate.getCandidateIdentification()).stream()
							.filter(candidateOnList -> candidateOnList.listId().equals(ballotListId))
							.findFirst()
							.ifPresentOrElse(
									candidateOnList -> candidate.setCandidateReferenceOnPosition(candidateOnList.reference()),
									() -> unassignableVotes.computeIfAbsent(candidate.getCandidateIdentification(), _ -> new ArrayList<>())
											.add(candidate)));
		});

		unassignableVotes.forEach((candidateId, votes) -> {
			final ImmutableList<CandidateOnList> candidateLists = sharedCandidates.get(candidateId);
			final long[] weights = candidateLists.stream()
					.mapToLong(candidateOnList -> ballotsPerList.getOrDefault(candidateOnList.listId(), 0L))
					.toArray();
			final int[] quotas = largestRemainderQuotas(votes.size(), weights);
			final int[] sequence = smoothWeightedRoundRobin(quotas);

			IntStream.range(0, votes.size())
					.forEach(i -> votes.get(i).setCandidateReferenceOnPosition(candidateLists.get(sequence[i]).reference()));
		});
	}

	/**
	 * Maps each candidate appearing on several lists to its lists, ordered by {@code listOrderOfPrecedence}. The index in the returned lists is
	 * the tie-breaking priority.
	 */
	private static Map<String, ImmutableList<CandidateOnList>> sharedCandidates(final ElectionInformationType electionInformation) {
		final Map<String, Map<String, CandidateOnList>> candidateIdToLists = new HashMap<>();
		electionInformation.getList().stream()
				.sorted(Comparator.comparingInt(ListType::getListOrderOfPrecedence))
				.forEach(list -> list.getCandidatePosition().forEach(candidatePosition -> candidateIdToLists
						.computeIfAbsent(candidatePosition.getCandidateIdentification(), _ -> new LinkedHashMap<>())
						.putIfAbsent(list.getListIdentification(),
								new CandidateOnList(list.getListIdentification(), candidatePosition.getCandidateReferenceOnPosition()))));

		return candidateIdToLists.entrySet().stream()
				.filter(entry -> entry.getValue().size() > 1)
				.collect(Collectors.toMap(Map.Entry::getKey, entry -> ImmutableList.from(List.copyOf(entry.getValue().values()))));
	}

	/**
	 * Splits the given number of votes in proportion to the weights with the largest remainder method. Ties go to the lowest index. Equal
	 * weights are used when all weights are zero.
	 */
	private static int[] largestRemainderQuotas(final int numberOfVotes, final long[] weights) {
		final long[] effectiveWeights = Arrays.stream(weights).sum() == 0 ? Arrays.stream(weights).map(_ -> 1L).toArray() : weights;
		final long totalWeight = Arrays.stream(effectiveWeights).sum();

		// Integer arithmetic keeps the result identical on every platform, which the Verifier needs to rebuild the same eCH-0222.
		final int[] quotas = Arrays.stream(effectiveWeights).mapToInt(weight -> (int) (numberOfVotes * weight / totalWeight)).toArray();
		final long[] remainders = Arrays.stream(effectiveWeights).map(weight -> numberOfVotes * weight % totalWeight).toArray();
		final int leftover = numberOfVotes - Arrays.stream(quotas).sum();

		IntStream.range(0, quotas.length).boxed()
				.sorted(Comparator.comparingLong((Integer i) -> remainders[i]).reversed().thenComparingInt(i -> i))
				.limit(leftover)
				.forEach(i -> quotas[i]++);

		return quotas;
	}

	/**
	 * Returns a sequence of indices in which each index i appears exactly quotas[i] times, interleaved as evenly as possible. Ties go to the lowest
	 * index.
	 */
	private static int[] smoothWeightedRoundRobin(final int[] quotas) {
		final int total = Arrays.stream(quotas).sum();
		final long[] current = new long[quotas.length];
		final int[] sequence = new int[total];

		for (int step = 0; step < total; step++) {
			int selected = 0;
			for (int i = 0; i < quotas.length; i++) {
				current[i] += quotas[i];
				if (current[i] > current[selected]) {
					selected = i;
				}
			}
			current[selected] -= total;
			sequence[step] = selected;
		}

		return sequence;
	}

	private record CandidateOnList(String listId, String reference) {
	}
}
