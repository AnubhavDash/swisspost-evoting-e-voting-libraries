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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixonline;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;

@DisplayName("A GetMixnetInitialCiphertextsContext built with")
class GetMixnetInitialCiphertextsContextTest {

	private GqGroup encryptionGroup;
	private int numberOfAllowedWriteInsPlusOne;

	@BeforeEach
	void setUp() {
		encryptionGroup = GroupTestData.getGqGroup();
		numberOfAllowedWriteInsPlusOne = 1;
	}

	@Test
	@DisplayName("null parameter throws NullPointerException.")
	void nullParameterThrows() {
		assertThrows(NullPointerException.class, () -> new GetMixnetInitialCiphertextsContext(null, numberOfAllowedWriteInsPlusOne));
	}

	@Test
	@DisplayName("too small number of write-ins + 1 throws IllegalArgumentException.")
	void tooSmallNumberOfWriteInsPlusOneThrows() {
		final int tooSmallNumberOfWriteInsPlusOne = 0;

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new GetMixnetInitialCiphertextsContext(encryptionGroup, tooSmallNumberOfWriteInsPlusOne));
		assertEquals("The number of allowed write-ins + 1 must be strictly positive.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("valid parameters does not throw.")
	void ValidParametersDoesNotThrow() {
		final GetMixnetInitialCiphertextsContext result = assertDoesNotThrow(
				() -> new GetMixnetInitialCiphertextsContext(encryptionGroup, numberOfAllowedWriteInsPlusOne));

		assertEquals(encryptionGroup, result.encryptionGroup());
		assertEquals(numberOfAllowedWriteInsPlusOne, result.numberOfAllowedWriteInsPlusOne());
	}

}