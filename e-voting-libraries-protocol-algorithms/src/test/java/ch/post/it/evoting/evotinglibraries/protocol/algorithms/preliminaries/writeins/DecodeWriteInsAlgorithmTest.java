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
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;

class DecodeWriteInsAlgorithmTest {

	private static DecodeWriteInsContext context;
	private static DecodeWriteInsInput input;
	private static DecodeWriteInsAlgorithm decodeWriteInsAlgorithm;

	@BeforeAll
	public static void setupAll() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();
		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = GroupVector.of(PrimeGqElement.PrimeGqElementFactory.fromValue(17, gqGroup));
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(
				PrimeGqElement.PrimeGqElementFactory.fromValue(17, gqGroup), PrimeGqElement.PrimeGqElementFactory.fromValue(41, gqGroup));
		final GroupVector<GqElement, GqGroup> encodedWriteIns = GroupVector.of(GqElement.GqElementFactory.fromValue(BigInteger.valueOf(17), gqGroup));
		context = new DecodeWriteInsContext(writeInVotingOptions, selectedEncodedVotingOptions.size(), encodedWriteIns.size() + 1);
		input = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

		final IsWriteInOptionAlgorithm isWriteInOptionAlgorithm = new IsWriteInOptionAlgorithm();
		final IntegerToWriteInAlgorithm integerToWriteInAlgorithm = new IntegerToWriteInAlgorithm();
		final QuadraticResidueToWriteInAlgorithm quadraticResidueToWriteInAlgorithm = new QuadraticResidueToWriteInAlgorithm(
				integerToWriteInAlgorithm);
		decodeWriteInsAlgorithm = new DecodeWriteInsAlgorithm(isWriteInOptionAlgorithm, quadraticResidueToWriteInAlgorithm);
	}

	@Test
	void decodeWriteInsWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> decodeWriteInsAlgorithm.decodeWriteIns(null, input));
		assertThrows(NullPointerException.class, () -> decodeWriteInsAlgorithm.decodeWriteIns(context, null));
	}

	@Test
	void decodeWriteInsWithValidArgumentDoesNotThrow() {
		assertDoesNotThrow(() -> decodeWriteInsAlgorithm.decodeWriteIns(context, input));
	}
}
