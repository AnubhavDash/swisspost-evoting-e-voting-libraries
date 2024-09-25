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

import static java.time.LocalDate.now;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.Arrays;
import java.util.function.Predicate;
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

	private static final Random RANDOM = RandomFactory.createRandom();
	public static final String KEYSTORE_PASSWORD_STRING = RANDOM.genRandomString(20, Base64Alphabet.getInstance());
	private static final char[] KEYSTORE_PASSWORD = KEYSTORE_PASSWORD_STRING.toCharArray();

	private KeystoreFilesCreator() {
		// utility class should not be instantiated
	}

	public static void create(final String keystoreLocation, final String keystorePasswordLocation, final String alias) {
		try {
			final KeyStore keystore = createKeystore(alias);

			try (final FileOutputStream fosPassword = new FileOutputStream(keystorePasswordLocation);
					final FileOutputStream fosKeystore = new FileOutputStream(keystoreLocation)) {

				fosPassword.write(KEYSTORE_PASSWORD_STRING.getBytes(StandardCharsets.UTF_8));
				keystore.store(fosKeystore, KEYSTORE_PASSWORD);
			}
		} catch (final Exception e) {
			throw new RuntimeException(e);
		}
	}

	private static KeyStore createKeystore(final String alias)
			throws KeyStoreException, IOException, NoSuchAlgorithmException, CertificateException {

		final KeysAndCert keyAndCertificate = generatePrivateKeyAndCertificate(alias);
		final KeyStore keyStore = KeyStore.getInstance("PKCS12");
		keyStore.load(null, KEYSTORE_PASSWORD);
		keyStore.setKeyEntry(alias, keyAndCertificate.privateKey(), KEYSTORE_PASSWORD, new Certificate[] { keyAndCertificate.certificate() });

		createEntriesForOtherComponents(keyStore, alias);

		return keyStore;
	}

	private static void createEntriesForOtherComponents(final KeyStore keyStore, final String excludedAlias) {
		Stream.of(Alias.values())
				.filter(alias -> !alias.get().equals(excludedAlias) &&
						Arrays.stream(Alias.values()).filter(Alias::hasPrivateKey).anyMatch(alias::equals))
				.forEach(alias -> {
					final KeysAndCert keyAndCertificate = generatePrivateKeyAndCertificate(alias.get());
					try {
						keyStore.setKeyEntry(alias.get(), keyAndCertificate.privateKey(), KEYSTORE_PASSWORD,
								new Certificate[] { keyAndCertificate.certificate() });
					} catch (final KeyStoreException e) {
						throw new RuntimeException(e);
					}
				});
	}

	static KeysAndCert generatePrivateKeyAndCertificate(final String alias) {
		final SignatureFactory factory = SignatureFactory.getInstance();
		final GenKeysAndCert digitalSignatures = factory.createGenKeysAndCert(
				AuthorityInformation.builder()
						.setCountry("dummy-C")
						.setCommonName(alias)
						.setOrganisation("DT_SG_20130620_TT01")
						.setLocality("dummy-L")
						.setState("dummy-St")
						.build());
		return digitalSignatures.genKeysAndCert(now(), now().plusDays(1));
	}
}
