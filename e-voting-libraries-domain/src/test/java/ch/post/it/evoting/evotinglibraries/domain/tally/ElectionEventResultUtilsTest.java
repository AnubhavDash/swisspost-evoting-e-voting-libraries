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
package ch.post.it.evoting.evotinglibraries.domain.tally;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ElectionEventContextPayloadGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.TallyComponentVotesPayloadGenerator;

class ElectionEventResultUtilsTest {

	private static final TallyComponentVotesPayloadGenerator tallyComponentVotesPayloadGenerator = new TallyComponentVotesPayloadGenerator();
	private static final ElectionEventContextPayloadGenerator electionEventContextPayloadGenerator = new ElectionEventContextPayloadGenerator();

	private static TallyComponentVotesPayload tallyComponentVotesPayload;
	private static ElectionEventContextPayload electionEventContextPayload;

	@BeforeAll
	static void setUpAll() {
		electionEventContextPayload = electionEventContextPayloadGenerator.generate();
		final String electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();
		final String ballotBoxId = electionEventContextPayload.getElectionEventContext().verificationCardSetContexts().get(0).getBallotBoxId();
		tallyComponentVotesPayload = tallyComponentVotesPayloadGenerator.generate(electionEventId, ballotBoxId);
	}

	@Test
	void happyPath() {
		final BallotBoxResult ballotBoxResult = ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload, tallyComponentVotesPayload);
		assertNotNull(ballotBoxResult);
	}

	@Test
	void nullElectionEventContextPayloadThrow() {
		assertThrows(NullPointerException.class, () -> ElectionEventResultUtils.getBallotBoxResult(null, tallyComponentVotesPayload));
	}

	@Test
	void nullTallyComponentVotesPayloadThrow() {
		assertThrows(NullPointerException.class, () -> ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload, null));
	}

	@Test
	void electionEventIdNotRelatedPayloadsThrow() {
		final Random random = RandomFactory.createRandom();
		final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();
		final String notRelatedElectionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String ballotBoxId = electionEventContextPayload.getElectionEventContext().verificationCardSetContexts().get(0).getBallotBoxId();

		final TallyComponentVotesPayload notRelatedPayload = tallyComponentVotesPayloadGenerator.generate(notRelatedElectionEventId, ballotBoxId);
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload, notRelatedPayload));

		final String expectedMessage = String.format("Payloads are not related, election event ids mismatch. [first id: %s, second id: %s]",
				electionEventContextPayload.getElectionEventContext().electionEventId(), notRelatedElectionEventId);
		assertEquals(expectedMessage, illegalArgumentException.getMessage());
	}

	@Test
	void ballotBoxIdNotRelatedPayloadsThrow() {
		final Random random = RandomFactory.createRandom();
		final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();
		final String electionEventId = electionEventContextPayload.getElectionEventContext().electionEventId();
		final String notRelatedBallotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final TallyComponentVotesPayload notRelatedPayload = tallyComponentVotesPayloadGenerator.generate(electionEventId, notRelatedBallotBoxId);
		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> ElectionEventResultUtils.getBallotBoxResult(electionEventContextPayload, notRelatedPayload));

		final String expectedMessage = String.format("Payloads are not related, ballot box id not found. [ballotBoxId: %s]", notRelatedBallotBoxId);
		assertEquals(expectedMessage, illegalArgumentException.getMessage());
	}
}