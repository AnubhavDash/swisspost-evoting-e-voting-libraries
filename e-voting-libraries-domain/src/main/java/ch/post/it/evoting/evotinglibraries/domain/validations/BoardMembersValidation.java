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

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.google.common.base.Preconditions;

public class BoardMembersValidation {
	public static final int MINIMUM_NUMBER_OF_BOARD_MEMBERS = 1;
	public static final int MAXIMUM_NUMBER_OF_BOARD_MEMBERS = 10;

	private BoardMembersValidation() {
		// Intentionally left blank.
	}

	public static List<String> validate(final List<String> boardMembers) {
		checkNotNull(boardMembers);
		boardMembers.forEach(Preconditions::checkNotNull);
		checkArgument(hasNoDuplicates(boardMembers), "The board members must not contain duplicates.");
		checkArgument(MINIMUM_NUMBER_OF_BOARD_MEMBERS <= boardMembers.size() && boardMembers.size() <= MAXIMUM_NUMBER_OF_BOARD_MEMBERS,
				"There must be at least %s board members and at most %s board members. [numberOfBoardMembers: %s]",
				MINIMUM_NUMBER_OF_BOARD_MEMBERS, MAXIMUM_NUMBER_OF_BOARD_MEMBERS, boardMembers.size());
		return boardMembers;
	}
}
