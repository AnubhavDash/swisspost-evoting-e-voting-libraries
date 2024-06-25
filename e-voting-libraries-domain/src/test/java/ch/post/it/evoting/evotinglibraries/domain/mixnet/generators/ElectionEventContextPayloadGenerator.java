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
package ch.post.it.evoting.evotinglibraries.domain.mixnet.generators;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VotingOptionType;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ElectionEventContextPayloadGenerator {

	private static final Hash hash = createHash();
	private static final Random random = RandomFactory.createRandom();
	private static final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private final GqGroup encryptionGroup;
	private final PrimesMappingTableGenerator primesMappingTableGenerator;

	public ElectionEventContextPayloadGenerator(final GqGroup encryptionGroup) {
		this.encryptionGroup = encryptionGroup;
		this.primesMappingTableGenerator = new PrimesMappingTableGenerator(encryptionGroup);
	}

	public ElectionEventContextPayloadGenerator() {
		this(GroupTestData.getLargeGqGroup());
	}

	public ElectionEventContextPayload generate() {
		final int maximumNumberOfSelections = 3;
		final int maximumNumberOfWriteInsPlusOne = 1;
		return generate(maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public ElectionEventContextPayload generate(final int numberOfVotingCards) {
		final int maximumNumberOfSelections = 3;
		final int maximumNumberOfWriteInsPlusOne = 1;
		return generate(maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, numberOfVotingCards);
	}

	public ElectionEventContextPayload generate(final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne) {
		final int numberOfVotingCards = 10;
		return generate(maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, numberOfVotingCards);
	}

	public ElectionEventContextPayload generate(final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne,
			final int numberOfVotingCards) {
		final int numberOfVerificationCardSets = 2;
		final List<VerificationCardSetContext> verificationCardSetContexts = IntStream.range(0, numberOfVerificationCardSets)
				.mapToObj(i -> generateVerificationCardSetContext(
						primesMappingTableGenerator.generate(maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne), numberOfVotingCards))
				.toList();

		return generate(verificationCardSetContexts, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public ElectionEventContextPayload generate(final PrimesMappingTable primesMappingTable, final int numberOfVotingCards) {
		final int numberOfVerificationCardSets = 2;
		final List<VerificationCardSetContext> verificationCardSetContexts = IntStream.range(0, numberOfVerificationCardSets)
				.mapToObj(i -> generateVerificationCardSetContext(primesMappingTable, numberOfVotingCards))
				.toList();

		final int maximumNumberOfSelections = (int) primesMappingTable.getPTable().stream()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.BLANK.name()))
				.count();
		final int maximumNumberOfWriteInsPlusOne = (int) primesMappingTable.getPTable().stream()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.WRITE_IN.name()))
				.count() + 1;

		return generate(verificationCardSetContexts, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public ElectionEventContextPayload generate(final List<VerificationCardSetContext> verificationCardSetContexts,
			final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne) {

		final String seed = "NE_20231124_TT05";
		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = getSmallPrimeGroupMembers(encryptionGroup,
				MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);

		final ElectionEventContextPayload electionEventContextPayload = new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes,
				generateElectionEventContext(verificationCardSetContexts, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne));

		final ImmutableByteArray payloadHash = hash.recursiveHash(electionEventContextPayload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		electionEventContextPayload.setSignature(signature);

		return electionEventContextPayload;
	}

	private ElectionEventContext generateElectionEventContext(final List<VerificationCardSetContext> verificationCardSetContexts,
			final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne) {
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String electionEventAlias = electionEventId + "_alias";
		final String electionEventDescription = electionEventId + "_description";
		final LocalDateTime startTime = LocalDateTime.now().minusDays(1);
		final LocalDateTime finishTime = startTime.plusWeeks(1);
		final int maximumNumberOfVotingOptions = verificationCardSetContexts.stream()
				.map(VerificationCardSetContext::getPrimesMappingTable)
				.map(PrimesMappingTable::getNumberOfVotingOptions)
				.max(Integer::compareTo)
				.orElse(0);

		return new ElectionEventContext(
				electionEventId,
				electionEventAlias,
				electionEventDescription,
				verificationCardSetContexts,
				startTime,
				finishTime,
				maximumNumberOfVotingOptions,
				maximumNumberOfSelections,
				maximumNumberOfWriteInsPlusOne
		);
	}

	private VerificationCardSetContext generateVerificationCardSetContext(final PrimesMappingTable primesMappingTable,
			final int numberOfVotingCards) {
		final String verificationCardSetId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String verificationCardSetAlias = verificationCardSetId + "_alias";
		final String verificationCardSetDescription = verificationCardSetId + "_description";
		final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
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
