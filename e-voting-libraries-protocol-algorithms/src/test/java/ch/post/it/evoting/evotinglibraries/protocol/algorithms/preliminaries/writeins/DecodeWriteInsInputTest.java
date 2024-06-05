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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;

class DecodeWriteInsInputTest {

	private GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions;
	private GroupVector<GqElement, GqGroup> encodedWriteIns;

	@BeforeEach
	void setup() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
		selectedEncodedVotingOptions = GroupVector.of(gqGroupGenerator.genSmallPrimeMember());
		encodedWriteIns = gqGroupGenerator.genRandomGqElementVector(1);
	}

	@Test
	@DisplayName("encodedWriteIns is null throws a NullPointerException")
	void encodedWriteInsNullThrows() {
		assertThrows(NullPointerException.class, () -> new DecodeWriteInsInput(selectedEncodedVotingOptions, null));
	}

	@Test
	@DisplayName("selectedEncodedVotingOptions is null throws a NullPointerException")
	void selectedEncodedVotingOptionsNullThrows() {
		assertThrows(NullPointerException.class, () -> new DecodeWriteInsInput(null, encodedWriteIns));
	}

	@Test
	@DisplayName("selectedEncodedVotingOptions is empty throws an IllegalArgumentException")
	void selectedEncodedVotingOptionsEmptyThrows() {
		final GroupVector<PrimeGqElement, GqGroup> emptySelectedEncodedVotingOptions = GroupVector.of();
		assertThrows(IllegalArgumentException.class, () -> new DecodeWriteInsInput(emptySelectedEncodedVotingOptions, encodedWriteIns));
	}

	@Test
	@DisplayName("encodedWriteIns different group throws an IllegalArgumentException")
	void encodedWriteInsDifferentGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encodedWriteIns.getGroup());
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(differentGqGroup);
		final GroupVector<GqElement, GqGroup> differentEncodedWriteIns = gqGroupGenerator.genRandomGqElementVector(1);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new DecodeWriteInsInput(selectedEncodedVotingOptions, differentEncodedWriteIns));
		assertEquals("The group of the encoded write-in options must be equal to the group of selected encoded voting options.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("all fields correctly set returns a DecodeWriteInsAlgorithmInput")
	void validParametersReturns() {
		final DecodeWriteInsInput decodeWriteInsInput = assertDoesNotThrow(
				() -> new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns));
		assertEquals(encodedWriteIns, decodeWriteInsInput.encodedWriteIns());
		assertEquals(selectedEncodedVotingOptions, decodeWriteInsInput.selectedEncodedVotingOptions());
	}
}
