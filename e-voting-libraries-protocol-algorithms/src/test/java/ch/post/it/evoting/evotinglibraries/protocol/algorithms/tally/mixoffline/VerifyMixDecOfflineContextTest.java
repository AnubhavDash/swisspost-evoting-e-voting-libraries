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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("Constructing a VerifyMixDecOfflineContext object with")
class VerifyMixDecOfflineContextTest {

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final Random RANDOM_SERVICE = RandomFactory.createRandom();

	private GqGroup encryptionGroup;
	private String electionEventId;
	private String ballotBoxId;
	private int numberOfAllowedWriteInsPlusOne;

	@BeforeEach
	void setup() {
		encryptionGroup = GroupTestData.getGqGroup();
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();

		electionEventId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);
		ballotBoxId = RANDOM_SERVICE.genRandomString(ID_LENGTH, base16Alphabet);
		numberOfAllowedWriteInsPlusOne = RANDOM.nextInt(5) + 1;
	}

	@Test
	@DisplayName("null arguments throws a NullPointerException")
	void constructWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> new VerifyMixDecOfflineContext(null, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne));
		assertThrows(NullPointerException.class,
				() -> new VerifyMixDecOfflineContext(encryptionGroup, null, ballotBoxId, numberOfAllowedWriteInsPlusOne));
		assertThrows(NullPointerException.class,
				() -> new VerifyMixDecOfflineContext(encryptionGroup, electionEventId, null, numberOfAllowedWriteInsPlusOne));
	}

	@Test
	@DisplayName("too small number of allowed write-ins + 1 throws an IllegalArgumentException")
	void constructWithTooSmallNumberOfWriteInsPlusOneThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyMixDecOfflineContext(encryptionGroup, electionEventId, ballotBoxId, 0));
		assertEquals("The number of allowed write-ins + 1 must be strictly positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid UUIDs throws a FailedValidationExeption")
	void constructWithInvalidUUIDThrows() {
		final String badId = "bad ID";
		assertThrows(FailedValidationException.class,
				() -> new VerifyMixDecOfflineContext(encryptionGroup, badId, ballotBoxId, numberOfAllowedWriteInsPlusOne));
		assertThrows(FailedValidationException.class,
				() -> new VerifyMixDecOfflineContext(encryptionGroup, electionEventId, badId, numberOfAllowedWriteInsPlusOne));
	}

	@Test
	@DisplayName("valid arguments does not throw")
	void constructWithValidArgumentsDoesNotThrow() {
		assertDoesNotThrow(() -> new VerifyMixDecOfflineContext(encryptionGroup, electionEventId, ballotBoxId, numberOfAllowedWriteInsPlusOne));
	}

}