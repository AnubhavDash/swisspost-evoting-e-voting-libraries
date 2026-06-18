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

import java.util.Arrays;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

/**
 * Provide a safe way to manage passwords and ensure the minimal password traces in the memory.
 */
public final class SafePasswordHolder implements AutoCloseable {

	private final char[] password;
	private ImmutableList<char[]> clonedPasswords = ImmutableList.emptyList();

	/**
	 * Create a password based on the given char array. The input array is clean after the creation of the password.
	 */
	public SafePasswordHolder(final char[] password) {
		this.password = password.clone();
		Arrays.fill(password, '0');
	}

	/**
	 * Create another password based on the given password.
	 * <p>
	 * The new password is not linked to the previous one and its lifecycle has to be managed separately!
	 */
	public SafePasswordHolder copy() {
		return new SafePasswordHolder(password.clone());
	}

	/**
	 * @return the password in a char array which is erased when this @SafePasswordHolder is closed.
	 */
	public char[] get() {
		final char[] temporaryPassword = password.clone();
		clonedPasswords = clonedPasswords.append(temporaryPassword);
		return temporaryPassword;
	}

	/**
	 * @return the length of the password.
	 */
	public int length() {
		return password.length;
	}

	/**
	 * Clear the stored password and all the cloned passwords.
	 */
	public void clear() {
		Arrays.fill(password, '0');
		clonedPasswords.forEach(chars -> Arrays.fill(chars, '0'));
		clonedPasswords = ImmutableList.emptyList();
	}

	@Override
	public void close() {
		clear();
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof final SafePasswordHolder that)) {
			return false;
		}

		return Arrays.equals(password, that.password);
	}

	@Override
	public int hashCode() {
		return Arrays.hashCode(password);
	}

	@Override
	public String toString() {
		return "PasswordWrapperResource=" + "*".repeat(length());
	}
}
