/*
 * (c) Copyright 2023 Swiss Post Ltd.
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

class DecodeWriteInsAlgorithmInputTest {

	private DecodeWriteInsAlgorithmInput.Builder decodeWriteInsAlgorithmInputBuilder;
	private GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions;
	private GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions;
	private GroupVector<GqElement, GqGroup> encodedWriteIns;

	@BeforeEach
	void setup() {
		decodeWriteInsAlgorithmInputBuilder = new DecodeWriteInsAlgorithmInput.Builder();
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(gqGroup);
		writeInVotingOptions = GroupVector.of(gqGroupGenerator.genSmallPrimeMember());
		selectedEncodedVotingOptions = GroupVector.of(gqGroupGenerator.genSmallPrimeMember());
		encodedWriteIns = gqGroupGenerator.genRandomGqElementVector(1);
	}

	@Test
	@DisplayName("DecodeWriteInsAlgorithmInput.Builder calling build when writeInVotingOptions is null throws a NullPointerException")
	void buildWhenWriteInVotingOptionsNullThrows() {
		final DecodeWriteInsAlgorithmInput.Builder builder = decodeWriteInsAlgorithmInputBuilder.setEncodedWriteIns(encodedWriteIns)
				.setSelectedEncodedVotingOptions(selectedEncodedVotingOptions);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("DecodeWriteInsAlgorithmInput.Builder calling build when encodedWriteIns is null throws a NullPointerException")
	void buildWhenEncodedWriteInsNullThrows() {
		final DecodeWriteInsAlgorithmInput.Builder builder = decodeWriteInsAlgorithmInputBuilder.setWriteInVotingOptions(writeInVotingOptions)
				.setSelectedEncodedVotingOptions(selectedEncodedVotingOptions);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("DecodeWriteInsAlgorithmInput.Builder calling build when selectedEncodedVotingOptions is null throws a NullPointerException")
	void buildWhenSelectedEncodedVotingOptionsNullThrows() {
		final DecodeWriteInsAlgorithmInput.Builder builder = decodeWriteInsAlgorithmInputBuilder.setWriteInVotingOptions(writeInVotingOptions)
				.setEncodedWriteIns(encodedWriteIns);
		assertThrows(NullPointerException.class, builder::build);
	}

	@Test
	@DisplayName("DecodeWriteInsAlgorithmInput.Builder calling build when encodedWriteIns different group throws an IllegalArgumentException")
	void buildWhenEncodedWriteInsDifferentGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encodedWriteIns.getGroup());
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(differentGqGroup);
		final GroupVector<GqElement, GqGroup> differentEncodedWriteIns = gqGroupGenerator.genRandomGqElementVector(1);
		final DecodeWriteInsAlgorithmInput.Builder builder = decodeWriteInsAlgorithmInputBuilder.setWriteInVotingOptions(writeInVotingOptions)
				.setEncodedWriteIns(differentEncodedWriteIns)
				.setSelectedEncodedVotingOptions(selectedEncodedVotingOptions);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
		assertEquals("The group of the encoded write-in options must be equal to the group of selected encoded voting options.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("DecodeWriteInsAlgorithmInput.Builder calling build when writeInVotingOptions different group throws an IllegalArgumentException")
	void buildWhenWriteInVotingOptionsDifferentGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(writeInVotingOptions.getGroup());
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(differentGqGroup);
		final GroupVector<PrimeGqElement, GqGroup> differentWriteInVotingOptions = GroupVector.of(gqGroupGenerator.genSmallPrimeMember());
		final DecodeWriteInsAlgorithmInput.Builder builder = decodeWriteInsAlgorithmInputBuilder.setWriteInVotingOptions(
						differentWriteInVotingOptions)
				.setEncodedWriteIns(encodedWriteIns)
				.setSelectedEncodedVotingOptions(selectedEncodedVotingOptions);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
		assertEquals("The group of the write-in voting options must be equal to the group of selected encoded voting options.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("DecodeWriteInsAlgorithmInput.Builder calling build when encodedWriteIns different size than writeInVotingOptions throws an IllegalArgumentException")
	void buildWhenEncodedWriteInsDifferentSizeThrows() {
		encodedWriteIns = GroupVector.of();
		final DecodeWriteInsAlgorithmInput.Builder builder = decodeWriteInsAlgorithmInputBuilder.setWriteInVotingOptions(writeInVotingOptions)
				.setEncodedWriteIns(encodedWriteIns)
				.setSelectedEncodedVotingOptions(selectedEncodedVotingOptions);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
		assertEquals("The must be the same number of write-in voting options as the number of encoded write-ins.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("DecodeWriteInsAlgorithmInput.Builder calling build when all fields correctly set returns a DecodeWriteInsAlgorithmInput")
	void buildWhenValidReturns() {
		final DecodeWriteInsAlgorithmInput.Builder builder = decodeWriteInsAlgorithmInputBuilder.setWriteInVotingOptions(writeInVotingOptions)
				.setEncodedWriteIns(encodedWriteIns)
				.setSelectedEncodedVotingOptions(selectedEncodedVotingOptions);
		final DecodeWriteInsAlgorithmInput decodeWriteInsAlgorithmInput = assertDoesNotThrow(builder::build);
		assertEquals(writeInVotingOptions, decodeWriteInsAlgorithmInput.getWriteInVotingOptions());
		assertEquals(encodedWriteIns, decodeWriteInsAlgorithmInput.getEncodedWriteIns());
		assertEquals(selectedEncodedVotingOptions, decodeWriteInsAlgorithmInput.getSelectedEncodedVotingOptions());
	}
}
