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

import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedControlComponentPayload;

@DisplayName("PayloadListValidation calling")
class ControlComponentPayloadListValidationTest {

	@Test
	@DisplayName("validate with null argument throws a NullPointerException")
	void validateWithNullArgumentThrows() {
		assertThrows(NullPointerException.class, () -> ControlComponentPayloadListValidation.validate(null));
	}

	@Test
	@DisplayName("validate with list containing null throws a NullPointerException")
	void validateWithListContainingNullThrows() {
		final ArrayList<SignedControlComponentPayload> listWithNull = new ArrayList<>();
		listWithNull.add(null);
		assertThrows(NullPointerException.class, () -> ControlComponentPayloadListValidation.validate(listWithNull));
	}

	@Test
	@DisplayName("validate with empty list throws an IllegalArgumentException")
	void validateWithEmptyListThrows() {
		final ArrayList<EmptySignedPayload> emptyList = new ArrayList<>();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> ControlComponentPayloadListValidation.validate(emptyList));
		final String expectedErrorMessage = "The list of Control Component payloads must not be empty.";
		assertEquals(expectedErrorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("validate with list size different 4 throws an IllegalArgumentException")
	void validateWithListWrongSizeThrows() {
		final EmptySignedPayload signedPayload = new EmptySignedPayload();
		final ArrayList<EmptySignedPayload> tooShortList = new ArrayList<>();
		tooShortList.add(signedPayload);
		tooShortList.add(signedPayload);
		tooShortList.add(signedPayload);

		final IllegalArgumentException exception1 = assertThrows(IllegalArgumentException.class,
				() -> ControlComponentPayloadListValidation.validate(tooShortList));
		final String expectedErrorMessage = String.format("There must be exactly %s %ss.", NODE_IDS.size(),
				signedPayload.getClass().getSimpleName());
		assertEquals(expectedErrorMessage, Throwables.getRootCause(exception1).getMessage());

		final ArrayList<EmptySignedPayload> tooLongList = new ArrayList<>();
		tooLongList.add(signedPayload);
		tooLongList.add(signedPayload);
		tooLongList.add(signedPayload);
		tooLongList.add(signedPayload);
		tooLongList.add(signedPayload);

		final IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class,
				() -> ControlComponentPayloadListValidation.validate(tooLongList));
		assertEquals(expectedErrorMessage, Throwables.getRootCause(exception2).getMessage());
	}

	static class EmptySignedPayload implements SignedControlComponentPayload {

		@Override
		public GqGroup getEncryptionGroup() {
			return null;
		}

		@Override
		public int getNodeId() {
			return 0;
		}

		@Override
		public List<? extends Hashable> toHashableForm() {
			return null;
		}

		@Override
		public CryptoPrimitivesSignature getSignature() {
			return null;
		}

		@Override
		public void setSignature(final CryptoPrimitivesSignature signature) {

		}
	}
}