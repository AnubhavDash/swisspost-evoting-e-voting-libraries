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

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import java.security.SecureRandom;
import java.util.List;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentVotesHashPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ControlComponentVotesHashPayloadGenerator {

	private static final Random random = RandomFactory.createRandom();
	private static final SecureRandom secureRandom = new SecureRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private static final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private static final String encryptedConfirmedVotesHash = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance());
	private static final byte[] randomBytes = new byte[10];

	public static ControlComponentVotesHashPayload generate(final int nodeId) {

		// Generate random bytes for signature content and create payload signature.
		secureRandom.nextBytes(randomBytes);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(randomBytes);

		return new ControlComponentVotesHashPayload(electionEventId, ballotBoxId, nodeId, encryptedConfirmedVotesHash, signature);
	}

	public static ControlComponentVotesHashPayload generate(final String electionEventId, final String ballotBoxId, final int nodeId) {

		// Generate random bytes for signature content and create payload signature.
		secureRandom.nextBytes(randomBytes);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(randomBytes);

		return new ControlComponentVotesHashPayload(electionEventId, ballotBoxId, nodeId, encryptedConfirmedVotesHash, signature);
	}

	public static List<ControlComponentVotesHashPayload> generate(final String electionEventId, final String ballotBoxId) {
		return NODE_IDS.stream()
				.map(nodeId -> generate(electionEventId, ballotBoxId, nodeId))
				.toList();
	}
}
