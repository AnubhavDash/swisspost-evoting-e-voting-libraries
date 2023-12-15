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
package ch.post.it.evoting.evotinglibraries.direct.trust;

import static java.time.LocalDate.now;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.signing.AuthorityInformation;
import ch.post.it.evoting.cryptoprimitives.signing.GenKeysAndCert;
import ch.post.it.evoting.cryptoprimitives.signing.KeysAndCert;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureFactory;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

public final class KeystoreFilesCreator {

	private static final Random random = RandomFactory.createRandom();

	private KeystoreFilesCreator() {
		// utility class should not be instantiated
	}

	public static void create(final String keystoreLocation, final String keystorePasswordLocation, final String alias) {
		try {
			final String password = random.genRandomString(20, Base64Alphabet.getInstance());
			final KeyStore keystore = createKeystore(password, alias);

			try (final FileOutputStream fosPassword = new FileOutputStream(keystorePasswordLocation);
					final FileOutputStream fosKeystore = new FileOutputStream(keystoreLocation)) {

				fosPassword.write(password.getBytes(StandardCharsets.UTF_8));
				keystore.store(fosKeystore, password.toCharArray());
			}
		} catch (final Exception e) {
			throw new RuntimeException(e);
		}
	}

	private static KeyStore createKeystore(final String password, final String alias)
			throws KeyStoreException, IOException, NoSuchAlgorithmException, CertificateException {

		final KeysAndCert keyAndCertificate = generatePrivateKeyAndCertificate();
		final KeyStore keyStore = KeyStore.getInstance("PKCS12");
		keyStore.load(null, password.toCharArray());
		keyStore.setKeyEntry(alias, keyAndCertificate.privateKey(), "".toCharArray(), new Certificate[] { keyAndCertificate.certificate() });

		createEntriesForOtherComponents(keyStore, alias);

		return keyStore;
	}

	private static void createEntriesForOtherComponents(final KeyStore keyStore, final String excludedAlias) {
		Stream.of(Alias.values())
				.filter(alias -> !alias.get().equals(excludedAlias) && !alias.get().equals(Alias.VERIFIER.get()))
				.forEach(alias -> {
					final KeysAndCert keyAndCertificate = generatePrivateKeyAndCertificate();
					try {
						keyStore.setKeyEntry(alias.get(), keyAndCertificate.privateKey(), "".toCharArray(),
								new Certificate[] { keyAndCertificate.certificate() });
					} catch (final KeyStoreException e) {
						throw new RuntimeException(e);
					}
				});
	}

	static KeysAndCert generatePrivateKeyAndCertificate() {
		final SignatureFactory factory = SignatureFactory.getInstance();
		final GenKeysAndCert digitalSignatures = factory.createGenKeysAndCert(
				AuthorityInformation.builder().setCountry("dummy-C").setCommonName("dummy-Cn").setOrganisation("dummy-O").setLocality("dummy-L")
						.setState("dummy-St").build());
		return digitalSignatures.genKeysAndCert(now(), now().plusDays(1));
	}
}
