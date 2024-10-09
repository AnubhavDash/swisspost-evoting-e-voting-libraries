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
package ch.post.it.evoting.evotinglibraries.direct.trust;

import java.io.InputStream;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.cryptoprimitives.utils.VerificationResult;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

public class SignatureKeystoreFactory {

	private static final Logger LOGGER = LoggerFactory.getLogger(SignatureKeystoreFactory.class);
	private static final String KEYSTORE_TYPE = "PKCS12";

	private SignatureKeystoreFactory() {
		// Intentionally left blank.
	}

	public static SignatureKeystore<Alias> createSignatureKeystore(final InputStream keyStoreStream, final char[] password,
			final Alias signingAlias) {
		final SignatureKeystore<Alias> signatureKeystore = ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreFactory.createSignatureKeystore(
				keyStoreStream,
				KEYSTORE_TYPE,
				password.clone(),
				keystore -> {
					final VerificationResult result = KeystoreValidator.validateKeystore(keystore, signingAlias, password.clone());
					if (!result.isVerified()) {
						LOGGER.error("Keystore validation failed:");
						result.getErrorMessages().descendingIterator().forEachRemaining(LOGGER::error);
					}
					return result.isVerified();
				},
				signingAlias);
		Arrays.fill(password, '0');
		return signatureKeystore;
	}
}
