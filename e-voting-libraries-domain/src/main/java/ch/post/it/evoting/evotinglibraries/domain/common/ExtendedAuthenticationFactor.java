/*
 * (c) Copyright 2026 Swiss Post Ltd.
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

import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

/**
 * Encapsulates an extended authentication factor. The value must match one of the patterns defined in {@link ExtendedAuthenticationFactorType}.
 *
 * @param value the value of the extended authentication factor.
 */
public record ExtendedAuthenticationFactor(String value, ExtendedAuthenticationFactorType type) implements HashableString {

	/**
	 * Creates a {@link ExtendedAuthenticationFactor} instance with the given value.
	 *
	 * @param value the value of the extended authentication factor. Must match the type defined in {@link ExtendedAuthenticationFactorType}.
	 * @param type  the type of the extended authentication factor. Must be non-null.
	 * @throws NullPointerException     if any of the parameters is null.
	 * @throws IllegalArgumentException if {@code value} does not match the given {@code type}.
	 */
	public ExtendedAuthenticationFactor {
		checkNotNull(value);
		checkNotNull(type);
		checkArgument(type.matches(value), "Invalid extended authentication factor format.");
	}

	@Override
	public String toHashableForm() {
		return value;
	}

}
