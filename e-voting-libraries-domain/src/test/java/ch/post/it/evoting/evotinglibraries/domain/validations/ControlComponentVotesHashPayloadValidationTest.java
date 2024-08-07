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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.ControlComponentVotesHashPayloadValidation.validate;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentVotesHashPayload;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.generators.ControlComponentVotesHashPayloadGenerator;

@DisplayName("A ControlComponentVotesHashPayloadValidation with")
class ControlComponentVotesHashPayloadValidationTest {
	private static final Random random = RandomFactory.createRandom();
	private static final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final ControlComponentVotesHashPayloadGenerator controlComponentVotesHashPayloadGenerator = new ControlComponentVotesHashPayloadGenerator();
	private static final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private static final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private static final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads = controlComponentVotesHashPayloadGenerator.generate(
			electionEventId, ballotBoxId);

	@Test
	@DisplayName("null parameters throws")
	void nullThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class, () -> validate(null, ballotBoxId, controlComponentVotesHashPayloads)),
				() -> assertThrows(NullPointerException.class, () -> validate(electionEventId, null, controlComponentVotesHashPayloads)),
				() -> assertThrows(NullPointerException.class, () -> validate(electionEventId, ballotBoxId, null))
		);
	}

	@Test
	@DisplayName("non-uuid ids throws")
	void nonUUIDThrows() {

		final String invalidElectionEventId = "invalid";
		assertThrows(FailedValidationException.class, () -> validate(invalidElectionEventId, ballotBoxId, controlComponentVotesHashPayloads));

		final String invalidBallotBoxId = "invalid";
		assertThrows(FailedValidationException.class, () -> validate(electionEventId, invalidBallotBoxId, controlComponentVotesHashPayloads));
	}

	@Test
	@DisplayName("wrong size ControlComponentVotesHashPayloads throws")
	void wrongSizeControlComponentVotesHashPayloadsThrows() {

		final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloadsWrongSize = controlComponentVotesHashPayloads.subList(
				0,
				NODE_IDS.size() - 2);

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> validate(electionEventId, ballotBoxId, controlComponentVotesHashPayloadsWrongSize));

		assertEquals(String.format("There must be exactly %s Control Component Votes Hash Payloads.", NODE_IDS.size()),
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("wrong election event id throws")
	void wrongElectionEventIdThrows() {

		final String anotherElectionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> validate(anotherElectionEventId, ballotBoxId, controlComponentVotesHashPayloads));

		assertEquals("The election event id must match the election event id of the Control Component Votes Hash Payloads.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("wrong ballot box id throws")
	void wrongBallotBoxIdThrows() {

		final String anotherBallotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> validate(electionEventId, anotherBallotBoxId, controlComponentVotesHashPayloads));

		assertEquals("The ballot box id must match the ballot box id of the Control Component Votes Hash Payloads.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("non consistent election event id in Control Component Votes Hash Payloads throws")
	void inconsistentElectionEventIdsThrows() {
		final String anotherElectionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads = controlComponentVotesHashPayloadGenerator.generate(
				electionEventId, ballotBoxId);

		final ImmutableList<ControlComponentVotesHashPayload> inconsistent = Stream.concat(
				Stream.of(
						controlComponentVotesHashPayloads.get(0),
						controlComponentVotesHashPayloadGenerator.generate(2, anotherElectionEventId, ballotBoxId,
								controlComponentVotesHashPayloads.get(0).getEncryptedConfirmedVotesHash())),
				controlComponentVotesHashPayloads.stream().skip(2)
		).collect(toImmutableList());

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> validate(electionEventId, ballotBoxId, inconsistent));

		assertEquals("All Control Component Votes Hash Payloads must have the same election event id.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("non consistent ballot box id in Control Component Votes Hash Payloads throws")
	void inconsistentBallotBoxIdsThrows() {

		final String anotherBallotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);

		final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads = controlComponentVotesHashPayloadGenerator.generate(
				electionEventId, ballotBoxId);

		final ImmutableList<ControlComponentVotesHashPayload> inconsistent = Stream.concat(
				Stream.of(
						controlComponentVotesHashPayloads.get(0),
						controlComponentVotesHashPayloadGenerator.generate(2, electionEventId, anotherBallotBoxId,
								controlComponentVotesHashPayloads.get(0).getEncryptedConfirmedVotesHash())),
				controlComponentVotesHashPayloads.stream().skip(2)
		).collect(toImmutableList());

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> validate(electionEventId, ballotBoxId, inconsistent));

		assertEquals("All Control Component Votes Hash Payloads must have the same ballot box id.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("non consistent encrypted confirmed votes hash in Control Component Votes Hash Payloads throws")
	void inconsistentEncryptedConfirmedVotesHashThrows() {

		final String anotherEncryptedConfirmedVotesHash = random.genRandomString(BASE64_ENCODED_HASH_OUTPUT_LENGTH, Base64Alphabet.getInstance());

		final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads = controlComponentVotesHashPayloadGenerator.generate(
				electionEventId, ballotBoxId);

		final ImmutableList<ControlComponentVotesHashPayload> inconsistent = Stream.concat(
				Stream.of(
						controlComponentVotesHashPayloads.get(0),
						controlComponentVotesHashPayloadGenerator.generate(2, electionEventId, ballotBoxId, anotherEncryptedConfirmedVotesHash)),
				controlComponentVotesHashPayloads.stream().skip(2)
		).collect(toImmutableList());

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> validate(electionEventId, ballotBoxId, inconsistent));

		assertEquals("All Control Component Votes Hash Payloads must have the same encrypted confirmed votes hash.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("duplicated node id Control Component Votes Hash Payloads throws")
	void duplicatedNodeIdPayloadThrows() {

		final ImmutableList<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads = controlComponentVotesHashPayloadGenerator.generate(
				electionEventId, ballotBoxId);

		final ImmutableList<ControlComponentVotesHashPayload> duplicated = Stream.concat(
				Stream.of(controlComponentVotesHashPayloads.get(1)),
				controlComponentVotesHashPayloads.stream().skip(1)
		).collect(toImmutableList());

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class,
				() -> validate(electionEventId, ballotBoxId, duplicated));

		assertEquals("There must be no duplicated Control Component Votes Hash payload node id.",
				Throwables.getRootCause(illegalArgumentException).getMessage());
	}

	@Test
	@DisplayName("valid payloads validates")
	void happyPath() {
		assertDoesNotThrow(() -> validate(electionEventId, ballotBoxId, controlComponentVotesHashPayloads));
	}
}
