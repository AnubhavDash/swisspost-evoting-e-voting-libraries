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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.BoardMembersValidation.MAXIMUM_NUMBER_OF_BOARD_MEMBERS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.BoardMembersValidation.MINIMUM_NUMBER_OF_BOARD_MEMBERS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

@DisplayName("BoardMembersValidation calling")
class BoardMembersValidationTest {

	@Test
	@DisplayName("validate with null arguments throws a NullPointerException")
	void validateWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class, () -> BoardMembersValidation.validate(null));
	}

	@Test
	@DisplayName("validate with duplicate board members throws an IllegalArgumentException")
	void validateWithDuplicateBoardMembersThrows() {
		final ImmutableList<String> boardMembersWithDuplicates = ImmutableList.of("duplicate", "duplicate", "other");
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> BoardMembersValidation.validate(boardMembersWithDuplicates));
		assertEquals("The board members must not contain duplicates.", exception.getMessage());
	}

	@Test
	@DisplayName("validate with number of board members smaller than the minimum number of board members throws an IllegalArgumentException")
	void validateWithLessThanMinimumNumberOfBoardMembersThrows() {
		final ImmutableList<String> listOfBoardMembersSmallerThanMinimum = ImmutableList.emptyList();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> BoardMembersValidation.validate(listOfBoardMembersSmallerThanMinimum));
		final String expectedMessage = String.format(
				"There must be at least %s board members and at most %s board members. [numberOfBoardMembers: %s]",
				MINIMUM_NUMBER_OF_BOARD_MEMBERS, MAXIMUM_NUMBER_OF_BOARD_MEMBERS, 0);
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	@DisplayName("validate with number of board members greater than the maximum number of board members throws an IllegalArgumentException")
	void validateWithMoreThanMaximumNumberOfBoardMembersThrows() {
		final ImmutableList<String> tooManyBoardMembers = IntStream.range(0, MAXIMUM_NUMBER_OF_BOARD_MEMBERS + 1)
				.mapToObj(String::valueOf)
				.collect(toImmutableList());
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> BoardMembersValidation.validate(tooManyBoardMembers));
		final String expectedMessage = String.format(
				"There must be at least %s board members and at most %s board members. [numberOfBoardMembers: %s]",
				MINIMUM_NUMBER_OF_BOARD_MEMBERS, MAXIMUM_NUMBER_OF_BOARD_MEMBERS, tooManyBoardMembers.size());
		assertEquals(expectedMessage, exception.getMessage());
	}
}
