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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_WRITE_IN_OPTION_LENGTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

@DisplayName("validate write in with")
class WriteInValidationTest {

	private static final String VALID_WRITE_IN = "Rot Rougež, 25.08.1978, (CH)";

	@Test
	@DisplayName("a null write-in throws a NullPointerException.")
	void nullWriteInThrowsNullPointerException() {
		assertThrows(NullPointerException.class, () -> WriteInValidation.validate(null));
	}

	@Test
	@DisplayName("an empty throws an IllegalArgumentException.")
	void emptyWriteInThrowsIllegalArgumentException() {
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> WriteInValidation.validate(""));
		assertEquals("The write-in cannot be empty.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a write-in with too many characters throws an IllegalArgumentException.")
	void tooLongWriteInThrowsIllegalArgumentException() {
		final String tooLongWriteIn = IntStream.range(0, MAXIMUM_WRITE_IN_OPTION_LENGTH + 1)
				.mapToObj(ignored -> "c")
				.reduce("", String::concat);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> WriteInValidation.validate(tooLongWriteIn));
		assertEquals(String.format("The write-in must be at most of size %s.", MAXIMUM_WRITE_IN_OPTION_LENGTH),
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("a write-in containing a character that's not in the write-in alphabet throws an IllegalArgumentException.")
	void notInAlphabetWriteInThrowsIllegalArgumentException() {
		final String notInAlphabetWriteIn = VALID_WRITE_IN + "!";
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> WriteInValidation.validate(notInAlphabetWriteIn));
		assertEquals("The write-in characters must be in the defined alphabet.", Throwables.getRootCause(exception).getMessage());
	}
}
