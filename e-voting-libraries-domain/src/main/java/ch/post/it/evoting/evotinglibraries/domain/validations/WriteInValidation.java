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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_WRITE_IN_OPTION_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.WriteInAlphabet.WRITE_IN_ALPHABET;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Validation of a write-in.
 */
public class WriteInValidation {

	private WriteInValidation() {
		// Intentionally left blank.
	}

	/**
	 * Validates the write-in. <br/> A write-in is valid if:
	 * <ul>
	 *     <li>the write-in must not be empty;</li>
	 *     <li>the size of the write-in is equal to or smaller than {@value ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants#MAXIMUM_WRITE_IN_OPTION_LENGTH};</li>
	 *     <li>the write-in characters must be in the write-in alphabet;</li>
	 *     <li>the write-in must comply with the required format;</li>
	 * </ul>
	 *
	 * @param writeIn the write-in. Must be non-null.
	 * @throws NullPointerException     if the write-in is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the write-in is empty.</li>
	 *                                      <li>the size of the write-in is greater than {@value ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants#MAXIMUM_WRITE_IN_OPTION_LENGTH}.</li>
	 *                                      <li>a write-in character is not in the write-in alphabet.</li>
	 *                                      <li>the write-in does not comply with the required format.</li>
	 *                                  </ul>
	 */
	public static void validate(final String writeIn) {
		checkNotNull(writeIn);

		checkArgument(writeIn.length() > 0, "The write-in cannot be empty.");
		checkArgument(writeIn.length() <= MAXIMUM_WRITE_IN_OPTION_LENGTH, "The write-in must be at most of size %s.", MAXIMUM_WRITE_IN_OPTION_LENGTH);
		checkArgument(writeIn.chars()
						.mapToObj(Character::toString)
						.allMatch(character -> WRITE_IN_ALPHABET.stream().anyMatch(el -> el.equals(character))),
				"The write-in characters must be in the defined alphabet.");
	}
}
