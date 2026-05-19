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
package ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.evotinglibraries.domain.ConversionUtils;

public class KeystoreRepository {

	private final ImmutableByteArray keyStore;
	private final ImmutableByteArray keystorePassword;

	public KeystoreRepository(final ImmutableByteArray keyStore, final ImmutableByteArray keystorePassword) {
		checkNotNull(keyStore);
		checkNotNull(keystorePassword);
		this.keyStore = keyStore;
		this.keystorePassword = keystorePassword;
	}

	/**
	 * @return the input stream containing the keystore.
	 * @throws IOException if an I/O error occurs during the creation of the input stream.
	 */
	public InputStream getKeyStore() throws IOException {
		return new ByteArrayInputStream(keyStore.elements());
	}

	/**
	 * @return a new {@code char} array containing the keystore password characters.
	 * @throws IOException if an I/O error occurs reading the keystore password.
	 */
	public char[] getKeystorePassword() throws IOException {
		return ConversionUtils.byteArrayToCharArray(keystorePassword);
	}
}
