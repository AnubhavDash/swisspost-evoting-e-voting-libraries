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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.LinkedList;

import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.evotinglibraries.domain.common.Alphabet;
import ch.post.it.evoting.evotinglibraries.domain.common.WriteInAlphabet;

/**
 * Implements the IntegerToWriteIn algorithm.
 */
public class IntegerToWriteInAlgorithm {

	/**
	 * Maps a {@link ZqElement} to a write-in string.
	 *
	 * @param encoding x, the encoding as a {@link ZqElement}. Must be non-null and different from zero.
	 * @return the write-in string.
	 * @throws NullPointerException     if any parameter is null.
	 * @throws IllegalArgumentException if the encoding's value is zero.
	 */
	@SuppressWarnings("java:S117")
	public String integerToWriteIn(final ZqElement encoding) {
		// Input.
		BigInteger x = checkNotNull(encoding).getValue();
		checkArgument(!x.equals(BigInteger.ZERO), "The encoding x value must not be zero.");

		final Alphabet A_writein = WriteInAlphabet.getInstance();
		final BigInteger a = BigInteger.valueOf(A_writein.size());

		// Operation.
		final LinkedList<String> s = new LinkedList<>();
		while (x.compareTo(BigInteger.ZERO) > 0) {
			final BigInteger b = x.mod(a);
			final String c = A_writein.get(b.intValueExact());
			s.add(0, c);
			x = x.subtract(b).divide(a);
		}

		return String.join("", s);
	}
}