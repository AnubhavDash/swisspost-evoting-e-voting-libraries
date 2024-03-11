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
package ch.post.it.evoting.evotinglibraries.xml.hashable;

import ch.ech.xmlns.ech_0044._4.DatePartiallyKnownType;
import ch.ech.xmlns.ech_0044._4.NamedPersonIdType;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

interface HashableEch0044Factory {
	static Hashable fromDatePartiallyKnown(final DatePartiallyKnownType dateOfBirth) {
		if (dateOfBirth.getYearMonthDay() != null) {
			return HashableUtils.fromDate(dateOfBirth.getYearMonthDay());
		} else if (dateOfBirth.getYearMonth() != null) {
			return HashableUtils.fromDate(dateOfBirth.getYearMonth());
		} else {
			return HashableUtils.fromDate(dateOfBirth.getYear());
		}
	}

	static Hashable fromNamedPersonId(final NamedPersonIdType namedPersonId) {
		return HashableList.of(
				HashableString.from(namedPersonId.getPersonIdCategory()),
				HashableString.from(namedPersonId.getPersonId())
		);
	}
}
