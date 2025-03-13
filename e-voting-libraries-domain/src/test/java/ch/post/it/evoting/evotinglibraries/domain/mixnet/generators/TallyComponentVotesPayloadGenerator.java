/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;

public class TallyComponentVotesPayloadGenerator {

	private static final Hash hash = createHash();
	private static final Random random = RandomFactory.createRandom();
	private static final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private final GqGroup encryptionGroup;

	public TallyComponentVotesPayloadGenerator(final GqGroup encryptionGroup) {
		this.encryptionGroup = encryptionGroup;
	}

	public TallyComponentVotesPayloadGenerator() {
		this(GroupTestData.getLargeGqGroup());
	}

	public TallyComponentVotesPayload generate() {
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
		return generate(electionEventId, ballotBoxId);
	}

	public TallyComponentVotesPayload generate(final String electionEventId, final String ballotBoxId) {

		final int desiredNumberOfPrimes = 3;
		final GroupVector<PrimeGqElement, GqGroup> primeGroupMembers =
				PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers(encryptionGroup, desiredNumberOfPrimes);
		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> decryptedVotes = GroupVector.of(GroupVector.from(primeGroupMembers),
				GroupVector.from(primeGroupMembers));

		final ImmutableList<ImmutableList<String>> actualSelectedVotingOptions = decryptedVotes.stream()
				.map(actualSelectedVotingOption -> actualSelectedVotingOption.stream()
						.map(v -> "124124aa-154153|id-for-candidate")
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

}
