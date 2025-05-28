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
package ch.post.it.evoting.evotinglibraries.domain.common;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Encapsulates the properties of an extended authentication factor.
 *
 * @param name   the extended authentication factor. Must be non-null.
 * @param length the extended authentication factor length. Must be non-null and strictly positive.
 * @param regex  the extended authentication factor name regular expression pattern. Must be non-null
 */
public record ExtendedAuthenticationFactor(String name, Integer length, String regex) {

	public ExtendedAuthenticationFactor {
		checkNotNull(name);

		checkNotNull(length);
		checkArgument(length > 0, "The extended authentication factor length must be strictly positive. [length: %s]", length);

		checkNotNull(regex);
	}
}
