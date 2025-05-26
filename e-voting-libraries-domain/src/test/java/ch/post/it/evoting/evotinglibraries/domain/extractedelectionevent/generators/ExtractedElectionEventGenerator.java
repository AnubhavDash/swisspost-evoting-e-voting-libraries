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
package ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.generators;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.math.RandomFactory.createRandom;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedElectionEvent;
import ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent.ExtractedVerificationCardSet;

public class ExtractedElectionEventGenerator {

	private static final Random random = createRandom();
	private static final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();
	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	final GqGroup encryptionGroup;
	final ElGamalGenerator elGamalGenerator;

	public ExtractedElectionEventGenerator(final GqGroup encryptionGroup) {
		this.encryptionGroup = encryptionGroup;
		this.elGamalGenerator = new ElGamalGenerator(encryptionGroup);
	}

	public ExtractedElectionEventGenerator() {
		this(GroupTestData.getLargeGqGroup());
	}

	public ExtractedElectionEvent generate() {
		final String electionEventId = uuidGenerator.generate();

		return generate(electionEventId);
	}

	public ExtractedElectionEvent generate(final String electionEventId) {

		final String hashElectionEventContext = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet);

		final ImmutableList<ExtractedVerificationCardSet> extractedVerificationCardSets = generateExtractedVerificationCardSets();

		return new ExtractedElectionEvent(hashElectionEventContext, encryptionGroup, electionEventId, extractedVerificationCardSets);
	}

	private ImmutableList<ExtractedVerificationCardSet> generateExtractedVerificationCardSets() {
		final int numberOfVerificationCardSets = random.genRandomInteger(2) + 1;
		return IntStream.range(0, numberOfVerificationCardSets)
				.mapToObj(i -> {
					final String hashContext = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet);
					final String verificationCardSetId = uuidGenerator.generate();
					final int numberOfVotingOptions = 3;
					final int numberOfEligibleVoters = 5;
					final ImmutableList<String> partialChoiceReturnCodesAllowList = Stream
							.generate(() -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
							.limit(numberOfVotingOptions * numberOfEligibleVoters)
							.collect(toImmutableList());
					final ImmutableList<String> longVoteCastReturnCodesAllowList = Stream
							.generate(() -> random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, base64Alphabet))
							.limit(numberOfEligibleVoters)
							.collect(toImmutableList());

					return new ExtractedVerificationCardSet(hashContext, verificationCardSetId, partialChoiceReturnCodesAllowList,
							longVoteCastReturnCodesAllowList);
				}).collect(toImmutableList());
	}
}
