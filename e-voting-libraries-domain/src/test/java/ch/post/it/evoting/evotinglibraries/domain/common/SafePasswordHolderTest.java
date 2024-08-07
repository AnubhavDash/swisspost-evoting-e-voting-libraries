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
package ch.post.it.evoting.evotinglibraries.domain.common;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;

class SafePasswordHolderTest {

	private static final int DEFAULT_PASSWORD_LENGTH = 32;
	private static final Random RANDOM = RandomFactory.createRandom();

	@Test
	void testCreationClearInputPassword() {
		// give
		final char[] password = getRandomPassword();

		// when
		new SafePasswordHolder(password);

		// then
		assertArrayEquals(getClearedArray(), password);
	}

	@Test
	void testTryWithResourceClearPassword() {
		// give
		final char[] password = getRandomPassword();
		final SafePasswordHolder safePasswordHolder = new SafePasswordHolder(password.clone());

		// when
		try (safePasswordHolder) {
			assertArrayEquals(password, safePasswordHolder.get());
		}

		// then
		assertArrayEquals(getClearedArray(), safePasswordHolder.get());
	}

	@Test
	void testReferredPasswordsAreClear() {
		// give
		final char[] password = getRandomPassword();

		// when / then
		ImmutableList<char[]> referredPasswords = ImmutableList.emptyList();
		final char[] clearedArray = getClearedArray();
		try (final SafePasswordHolder safePasswordHolder = new SafePasswordHolder(password.clone())) {
			for (int i = 0; i < 10; i++) {
				referredPasswords = referredPasswords.append(safePasswordHolder.get());
			}
			referredPasswords.forEach(chars -> assertArrayEquals(password, chars));
		}
		referredPasswords.forEach(chars -> assertArrayEquals(clearedArray, chars));
	}

	@Test
	void testLengthMethod() {
		// give
		final SafePasswordHolder password = new SafePasswordHolder(getRandomPassword());

		// when
		final int actualLength = password.length();

		// then
		assertEquals(DEFAULT_PASSWORD_LENGTH, actualLength);
	}

	@Test
	void testEqualsAndHashcode() {
		// give
		final SafePasswordHolder password = new SafePasswordHolder(getRandomPassword());

		// when
		final SafePasswordHolder clone = password.copy();

		// then
		assertEquals(clone.hashCode(), password.hashCode());
		assertEquals(clone, password);
	}

	@Test
	void testPasswordIsNotInToStringOutput() {
		// give
		final SafePasswordHolder password = new SafePasswordHolder(getConstantArray('1'));

		// when
		final String actual = password.toString();

		// then
		assertEquals("PasswordWrapperResource=" + new String(getConstantArray('*')), actual);
	}

	@Test
	void testClear() {
		// give
		final SafePasswordHolder password = new SafePasswordHolder(getConstantArray('1'));

		// when
		password.clear();

		// then
		assertArrayEquals(getClearedArray(), password.get());
	}

	private char[] getRandomPassword() {
		return RANDOM.genRandomString(DEFAULT_PASSWORD_LENGTH, Base64Alphabet.getInstance()).toCharArray();
	}

	private char[] getClearedArray() {
		return getConstantArray('0');
	}

	private char[] getConstantArray(final char constant) {
		final char[] array = new char[DEFAULT_PASSWORD_LENGTH];
		Arrays.fill(array, constant);
		return array;
	}
}