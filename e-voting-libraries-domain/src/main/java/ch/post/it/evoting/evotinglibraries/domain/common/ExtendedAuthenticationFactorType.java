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

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * The different types of extended authentication factors supported.
 */
public enum ExtendedAuthenticationFactorType {

	/**
	 * Type for birthdate. The expected format is YYYY-MM-DD.
	 */
	BIRTH_DATE("birthDate", Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$")),

	/**
	 * Type for birthyear. The expected format is YYYY.
	 */
	BIRTH_YEAR("birthYear", Pattern.compile("^\\d{4}$")),

	/**
	 * Type for eGovernment token. The expected format is an alphanumeric string of length 32.
	 */
	E_GOV_TOKEN("eGovToken", Pattern.compile("^[0-9a-zA-Z]{32}$"));

	private static final Map<String, ExtendedAuthenticationFactorType> byName =
			Arrays.stream(values()).collect(Collectors.toMap(t -> t.name, Function.identity()));

	private final String name;
	private final Pattern pattern;

	ExtendedAuthenticationFactorType(final String name, final Pattern pattern) {
		this.name = name;
		this.pattern = pattern;
	}

	/**
	 * Creates an {@link ExtendedAuthenticationFactorType} from the provided name.
	 *
	 * @param name the name of the extended authentication factor type. Must be non-null.
	 * @return the corresponding {@link ExtendedAuthenticationFactorType}.
	 * @throws IllegalArgumentException if {@code name} does not correspond to any supported type.
	 */
	public static ExtendedAuthenticationFactorType from(final String name) {
		final ExtendedAuthenticationFactorType type = byName.get(checkNotNull(name));
		checkArgument(type != null, "Unsupported extended authentication factor type. [name: %s]", name);

		return type;
	}

	/**
	 * @return the name of the extended authentication factor type.
	 */
	@JsonValue
	public String getName() {
		return name;
	}

	/**
	 * Checks if the provided value matches the pattern defined for this type.
	 *
	 * @param value the value to check. Must be non-null.
	 * @return true if the value matches the pattern, false otherwise.
	 * @throws NullPointerException if {@code value} is null.
	 */
	public boolean matches(final String value) {
		checkNotNull(value);
		return pattern.matcher(value).matches();
	}

}
