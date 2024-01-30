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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;

public class ElectionEventContextPayloadUtils {

	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final GqGroup encryptionGroup = GroupTestData.getLargeGqGroup();

	private ElectionEventContextPayloadUtils() {
		// Intentionally left blank.
	}

	public static ElectionEventContextPayload genElectionEventContextPayload(final String electionEventId) {
		final String seed = "NE_20231124_TT05";
		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = getSmallPrimeGroupMembers(encryptionGroup,
				MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);

		return new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes, genElectionEventContext(electionEventId));
	}

	public static ElectionEventContextPayload genElectionEventContextPayload() {
		final String seed = "NE_20231124_TT05";
		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = getSmallPrimeGroupMembers(encryptionGroup,
				MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);

		return new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes, genElectionEventContext());
	}

	public static ElectionEventContextPayload genElectionEventContextPayload(final GqGroup encryptionGroup) {
		final int maximumNumberOfSelections = 3;
		final int maximumNumberOfWriteInsPlusOne = 1;
		return genElectionEventContextPayload(encryptionGroup, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public static ElectionEventContextPayload genElectionEventContextPayload(final GqGroup encryptionGroup, final int maximumNumberOfSelections,
			final int maximumNumberOfWriteInsPlusOne) {
		final String seed = "NE_20231124_TT05";
		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = getSmallPrimeGroupMembers(encryptionGroup,
				MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
		final int numberOfVerificationCardSets = 2;

		return new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes,
				genElectionEventContext(encryptionGroup, numberOfVerificationCardSets, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));
	}

	public static ElectionEventContext genElectionEventContext() {
		return genElectionEventContext(encryptionGroup, 2);
	}

	public static ElectionEventContext genElectionEventContext(final GqGroup encryptionGroup, final int numberOfVerificationCardSets,
			final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne) {
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final List<VerificationCardSetContext> verificationCardSetContexts = IntStream.range(0, numberOfVerificationCardSets)
				.mapToObj(i -> genVerificationCardSetContext(encryptionGroup))
				.toList();

		return genElectionEventContext(electionEventId, verificationCardSetContexts, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public static ElectionEventContext genElectionEventContext(final GqGroup encryptionGroup, final int numberOfVerificationCardSets) {
		final int maximumNumberOfSelections = 3;
		final int maximumNumberOfWriteInsPlusOne = 1;

		return genElectionEventContext(encryptionGroup, numberOfVerificationCardSets, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public static ElectionEventContext genElectionEventContext(final String electionEventId) {
		final List<VerificationCardSetContext> verificationCardSetContexts = IntStream.range(0, 2)
				.mapToObj(i -> genVerificationCardSetContext(encryptionGroup))
				.toList();

		return genElectionEventContext(electionEventId, verificationCardSetContexts);
	}

	public static ElectionEventContext genElectionEventContext(final List<VerificationCardSetContext> verificationCardSetContexts) {
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);

		return genElectionEventContext(electionEventId, verificationCardSetContexts);
	}

	public static ElectionEventContext genElectionEventContext(final String electionEventId,
			final List<VerificationCardSetContext> verificationCardSetContexts) {
		final int maximumNumberOfSelections = 3;
		final int maximumNumberOfWriteInsPlusOne = 1;

		return genElectionEventContext(electionEventId, verificationCardSetContexts, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public static ElectionEventContext genElectionEventContext(final String electionEventId,
			final List<VerificationCardSetContext> verificationCardSetContexts, final int maximumNumberOfSelections,
			final int maximumNumberOfWriteInsPlusOne) {
		final String electionEventAlias = electionEventId + "_alias";
		final String electionEventDescription = electionEventId + "_description";
		final LocalDateTime startTime = LocalDateTime.now().minusDays(1);
		final LocalDateTime finishTime = startTime.plusWeeks(1);
		final int maximumNumberOfVotingOptions = 30;

		return new ElectionEventContext(electionEventId, electionEventAlias, electionEventDescription, verificationCardSetContexts,
				startTime, finishTime, maximumNumberOfVotingOptions, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public static VerificationCardSetContext genVerificationCardSetContext() {
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);

		return ElectionEventContextPayloadUtils.genVerificationCardSetContext(verificationCardSetId, encryptionGroup);
	}

	public static VerificationCardSetContext genVerificationCardSetContext(final GqGroup encryptionGroup) {
		final PrimesMappingTable primesMappingTable = PrimesMappingTableUtils.genPrimesMappingTable(encryptionGroup);

		return genVerificationCardSetContext(primesMappingTable);
	}

	public static VerificationCardSetContext genVerificationCardSetContext(final PrimesMappingTable primesMappingTable) {
		return genVerificationCardSetContext(primesMappingTable, 10);
	}

	public static VerificationCardSetContext genVerificationCardSetContext(final PrimesMappingTable primesMappingTable,
			final int numberOfVotingCards) {
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetAlias = verificationCardSetId + "_alias";
		final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);

		return genVerificationCardSetContext(verificationCardSetId, verificationCardSetAlias, ballotBoxId, primesMappingTable, numberOfVotingCards);
	}

	public static VerificationCardSetContext genVerificationCardSetContextWithIds(final String verificationCardSetId, final String ballotBoxId) {
		final String verificationCardSetAlias = verificationCardSetId + "_alias";
		final PrimesMappingTable primesMappingTable = PrimesMappingTableUtils.genPrimesMappingTable(encryptionGroup);

		return genVerificationCardSetContext(verificationCardSetId, verificationCardSetAlias, ballotBoxId, primesMappingTable, 10);
	}

	public static VerificationCardSetContext genVerificationCardSetContextWithAlias(final String verificationCardSetAlias) {
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final PrimesMappingTable primesMappingTable = PrimesMappingTableUtils.genPrimesMappingTable(encryptionGroup);

		return genVerificationCardSetContext(verificationCardSetId, verificationCardSetAlias, ballotBoxId, primesMappingTable, 10);
	}

	public static VerificationCardSetContext genVerificationCardSetContext(final String verificationCardSetId, final GqGroup encryptionGroup) {
		final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetAlias = verificationCardSetId + "_alias";
		final PrimesMappingTable primesMappingTable = PrimesMappingTableUtils.genPrimesMappingTable(encryptionGroup);

		return genVerificationCardSetContext(verificationCardSetId, verificationCardSetAlias, ballotBoxId, primesMappingTable, 10);
	}

	public static VerificationCardSetContext genVerificationCardSetContext(final String verificationCardSetId, final String verificationCardSetAlias,
			final String ballotBoxId, final PrimesMappingTable primesMappingTable, final int numberOfVotingCards) {
		final String verificationCardSetDescription = verificationCardSetId + "_description";
		final LocalDateTime startTime = LocalDateTime.now();
		final LocalDateTime finishTime = startTime.plusDays(5);
		final boolean testBallotBox = true;
		final int gracePeriod = 900;

		return new VerificationCardSetContext.Builder()
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardSetAlias(verificationCardSetAlias)
				.setVerificationCardSetDescription(verificationCardSetDescription)
				.setBallotBoxId(ballotBoxId)
				.setBallotBoxStartTime(startTime)
				.setBallotBoxFinishTime(finishTime)
				.setTestBallotBox(testBallotBox)
				.setNumberOfVotingCards(numberOfVotingCards)
				.setGracePeriod(gracePeriod)
				.setPrimesMappingTable(primesMappingTable)
				.build();
	}
}
