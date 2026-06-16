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
package ch.post.it.evoting.evotinglibraries.domain;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;

public final class UUIDGenerator {

	private static final Random random = RandomFactory.createRandom();
	private static final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private static UUIDGenerator instance;

	private UUIDGenerator() {
	}

	public static UUIDGenerator getInstance() {
		if (instance == null) {
			synchronized (UUIDGenerator.class) {
				instance = new UUIDGenerator();
			}
		}
		return instance;
	}

	public String generate() {
		return random.genRandomString(ID_LENGTH, base16Alphabet);
	}
}
