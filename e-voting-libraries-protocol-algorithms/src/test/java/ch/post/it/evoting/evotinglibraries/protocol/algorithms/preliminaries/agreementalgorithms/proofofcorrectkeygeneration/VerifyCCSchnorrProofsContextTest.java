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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.agreementalgorithms.proofofcorrectkeygeneration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;

@DisplayName("VerifyCCSchnorrProofsContext with")
class VerifyCCSchnorrProofsContextTest extends TestGroupSetup {

	private final int numberOfComponentsToVerify = 4;
	private final int numberOfElementsOfPublicKey = 2;

	@Test
	@DisplayName("null parameters throws NullPointerException.")
	void nullParametersThrows() {
		assertThrows(NullPointerException.class,
				() -> new VerifyCCSchnorrProofsContext(null, numberOfComponentsToVerify, numberOfElementsOfPublicKey));
	}

	@Test
	@DisplayName("number of components to verify not equal to 1 or 4 throws IllegalArgumentException.")
	void invalidNumberOfComponentsToVerifyThrows() {
		final int invalidNumberOfComponentsToVerify = 3;
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyCCSchnorrProofsContext(gqGroup, invalidNumberOfComponentsToVerify,
						numberOfElementsOfPublicKey));
		assertEquals(String.format("The number of components to verify must be equal to 1 or %s. [numberOfComponentsToVerify: %s]", 4,
				invalidNumberOfComponentsToVerify), Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("number of components to verify equal to 1 or 4 is accepted.")
	void validNumberOfComponentsToVerify() {
		assertDoesNotThrow(() -> new VerifyCCSchnorrProofsContext(gqGroup, 1, numberOfElementsOfPublicKey));
		assertDoesNotThrow(() -> new VerifyCCSchnorrProofsContext(gqGroup, 4, numberOfElementsOfPublicKey));
	}

	@Test
	@DisplayName("negative number of elements of public keys throws IllegalArgumentException.")
	void invalidNumberOfElementsOfPublicKeyThrows() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyCCSchnorrProofsContext(gqGroup, numberOfComponentsToVerify, 0));
		assertEquals(String.format("The number of elements of public keys must be strictly positive. [numberOfElementsOfPublicKey: %s]", 0),
				Throwables.getRootCause(exception).getMessage());

		final int negativeNumberOfElementsOfPublicKey = -3;
		final IllegalArgumentException exceptionNegative = assertThrows(IllegalArgumentException.class,
				() -> new VerifyCCSchnorrProofsContext(gqGroup, numberOfComponentsToVerify,
						negativeNumberOfElementsOfPublicKey));
		assertEquals(String.format("The number of elements of public keys must be strictly positive. [numberOfElementsOfPublicKey: %s]",
				negativeNumberOfElementsOfPublicKey), Throwables.getRootCause(exceptionNegative).getMessage());
	}
}
