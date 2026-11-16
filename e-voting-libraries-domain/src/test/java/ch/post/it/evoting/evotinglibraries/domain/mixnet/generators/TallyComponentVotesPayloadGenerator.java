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
package ch.post.it.evoting.evotinglibraries.domain.mixnet.generators;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;

import java.util.stream.IntStream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;

public class TallyComponentVotesPayloadGenerator {

	private static final Hash hash = createHash();
	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private final GqGroup encryptionGroup;

	public TallyComponentVotesPayloadGenerator(final GqGroup encryptionGroup) {
		this.encryptionGroup = encryptionGroup;
	}

	public TallyComponentVotesPayloadGenerator() {
		this(GroupTestData.getLargeGqGroup());
	}

	public TallyComponentVotesPayload generate() {
		final String electionEventId = uuidGenerator.generate();
		final String ballotBoxId = uuidGenerator.generate();
		return generate(electionEventId, ballotBoxId);
	}

	public TallyComponentVotesPayload generate(final String electionEventId, final String ballotBoxId) {

		final int desiredNumberOfPrimes = 3;
		final GroupVector<PrimeGqElement, GqGroup> primeGroupMembers =
				PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(encryptionGroup, desiredNumberOfPrimes);
		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> decryptedVotes = GroupVector.of(GroupVector.from(primeGroupMembers),
				GroupVector.from(primeGroupMembers));

		final ImmutableList<ImmutableList<ActualVotingOption>> actualSelectedVotingOptions = decryptedVotes.stream()
				.map(actualSelectedVotingOption -> actualSelectedVotingOption.stream()
						.map(v -> "124124aa-154153|id-for-candidate")
						.map(ActualVotingOption::new)
						.collect(toImmutableList()))
				.collect(toImmutableList());

		final ImmutableList<ImmutableList<String>> decodedWriteIns = decryptedVotes.stream()
				.map(actualSelectedVotingOption -> actualSelectedVotingOption.stream()
						.map(v -> "James Bond")
						.collect(toImmutableList()))
				.collect(toImmutableList());

		final TallyComponentVotesPayload payload = new TallyComponentVotesPayload(encryptionGroup, electionEventId, ballotBoxId, decryptedVotes,
				actualSelectedVotingOptions, decodedWriteIns);
		final ImmutableByteArray payloadHash = hash.recursiveHash(payload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		payload.setSignature(signature);

		return payload;
	}

	public TallyComponentVotesPayload generate(final String ballotBoxId,
			final ImmutableList<ImmutableList<ActualVotingOption>> decodedVotes,
			final ImmutableList<ImmutableList<String>> decodedWriteIns) {
		return generate(uuidGenerator.generate(), ballotBoxId, decodedVotes, decodedWriteIns);
	}

	public TallyComponentVotesPayload generate(final String electionEventId, final String ballotBoxId,
			final ImmutableList<ImmutableList<ActualVotingOption>> decodedVotes,
			final ImmutableList<ImmutableList<String>> decodedWriteIns) {

		final int voterCount = decodedVotes.size();
		final int selectedOptionCount = decodedVotes.isEmpty() ? 0 : decodedVotes.get(0).size();

		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> decryptedVotes = IntStream.range(0, voterCount)
				.mapToObj(voter -> GroupVector.from(
						PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(encryptionGroup, selectedOptionCount)))
				.collect(GroupVector.toGroupVector());

		final TallyComponentVotesPayload payload = new TallyComponentVotesPayload(encryptionGroup, electionEventId, ballotBoxId, decryptedVotes,
				decodedVotes, decodedWriteIns);
		final ImmutableByteArray payloadHash = hash.recursiveHash(payload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		payload.setSignature(signature);

		return payload;
	}

}
