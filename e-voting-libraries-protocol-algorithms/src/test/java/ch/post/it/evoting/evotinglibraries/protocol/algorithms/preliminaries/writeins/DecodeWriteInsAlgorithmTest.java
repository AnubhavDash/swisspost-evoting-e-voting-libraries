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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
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

	/**
	 * <p>Election: 2 seats, write-ins allowed, 2 predefined candidates. Primes of G<sub>29</sub> = {5, 7, 17, 19, 29, 41, 53}</p>
	 *
	 * <ul>
	 * 	<li>Candidate1 = p<sub>1</sub> = 5</li>
	 * 	<li>Candidate2 = p<sub>2</sub> = 7</li>
	 * 	<li>WriteIn1 = p<sub>3</sub> = 17</li>
	 * 	<li>WriteIn2 = p<sub>4</sub> = 19</li>
	 * </ul>
	 *
	 * <p>Scenario: Pick Candidate1 and Candidate2, manipulate vote to add encoded write-ins. Since no write-in position was selected, we expect the
	 * algorithm to ignore the contents of the write-in fields and to return an empty list.</p>
	 *
	 * <h4>CreateVote</h4>
	 * &rho; = p<sub>1</sub> * p<sub>2</sub> = 5 * 7 = 35<br>
	 * w<sub>0</sub> = 41 (only need to be in G<sub>29</sub>)<br>
	 * w<sub>1</sub> = 53 (only need to be in G<sub>29</sub>)<br>
	 * <h4>ProcessPlainTexts</h4>
	 * m<sub>i</sub> = (&rho;, w<sub>0</sub>, w<sub>1</sub>) = (35, 41, 53)<br>
	 * DecodeWriteIns((5, 7), (41, 53))<br>
	 */
	@Test
	void decodeWriteInsIgnoresDummy() {
		final GqGroup gqGroup = GroupTestData.getGroupP59();

		final GroupVector<PrimeGqElement, GqGroup> writeInVotingOptions = GroupVector.of(
				PrimeGqElement.PrimeGqElementFactory.fromValue(17, gqGroup),
				PrimeGqElement.PrimeGqElementFactory.fromValue(19, gqGroup)
		);
		final GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions = GroupVector.of(
				PrimeGqElement.PrimeGqElementFactory.fromValue(5, gqGroup),
				PrimeGqElement.PrimeGqElementFactory.fromValue(7, gqGroup)
		);
		final DecodeWriteInsContext decodeWriteInsContext = new DecodeWriteInsContext(writeInVotingOptions, 2, 3);

		final GroupVector<GqElement, GqGroup> encodedWriteIns = GroupVector.of(
				GqElement.GqElementFactory.fromValue(BigInteger.valueOf(41), gqGroup),
				GqElement.GqElementFactory.fromValue(BigInteger.valueOf(53), gqGroup)
		);
		final DecodeWriteInsInput decodeWriteInsInput = new DecodeWriteInsInput(selectedEncodedVotingOptions, encodedWriteIns);

		final ImmutableList<String> decodedWriteIns = decodeWriteInsAlgorithm.decodeWriteIns(decodeWriteInsContext, decodeWriteInsInput);

		assertTrue(decodedWriteIns.isEmpty());
	}

}
