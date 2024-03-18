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

import static ch.post.it.evoting.evotinglibraries.direct.trust.KeystoreFilesCreator.KEYSTORE_PASSWORD_STRING;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@DisplayName("KeystoreValidator calling validateKeystore with")
class KeystoreValidatorTest {

	@TempDir
	static Path tempKeystorePath;

	@Test
	@DisplayName("a valid keystore and alias returns true")
	void validKeystore() throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException {
		// given
		final String keystoreLocation = tempKeystorePath.resolve("signing_keystore_test.p12").toString();
		final String keystorePasswordLocation = tempKeystorePath.resolve("signing_pw_test.txt").toString();
		final Alias alias = Alias.CONTROL_COMPONENT_1;
		KeystoreFilesCreator.create(keystoreLocation, keystorePasswordLocation, alias.get());
		final KeyStore keyStore = KeyStore.getInstance("PKCS12");
		keyStore.load(Files.newInputStream(Paths.get(keystoreLocation)),
				Files.readString(Paths.get(keystorePasswordLocation)).toCharArray());

		// when
		final boolean isValid = KeystoreValidator.validateKeystore(keyStore, alias, KEYSTORE_PASSWORD_STRING.toCharArray()).isVerified();

		// then
		assertTrue(isValid);
	}

	@Test
	@DisplayName("a keystore with a missing certificate returns false")
	void invalidKeystoreWithMissingCertificate() throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException {
		// given
		final String keystoreLocation = tempKeystorePath.resolve("signing_keystore_test.p12").toString();
		final String keystorePasswordLocation = tempKeystorePath.resolve("signing_pw_test.txt").toString();
		final Alias alias = Alias.CONTROL_COMPONENT_1;
		KeystoreFilesCreator.create(keystoreLocation, keystorePasswordLocation, alias.get());
		final KeyStore keyStore = KeyStore.getInstance("PKCS12");
		keyStore.load(Files.newInputStream(Paths.get(keystoreLocation)),
				Files.readString(Paths.get(keystorePasswordLocation)).toCharArray());
		keyStore.deleteEntry(Alias.VOTING_SERVER.get());

		// when
		final boolean isValid = KeystoreValidator.validateKeystore(keyStore, alias, KEYSTORE_PASSWORD_STRING.toCharArray()).isVerified();

		// then
		assertFalse(isValid);
	}

	@Test
	@DisplayName("a keystore with a missing private key returns false")
	void invalidKeystoreWithMissingPrivateKey() throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException {
		// given
		final String keystoreLocation = tempKeystorePath.resolve("signing_keystore_test.p12").toString();
		final String keystorePasswordLocation = tempKeystorePath.resolve("signing_pw_test.txt").toString();
		final Alias alias = Alias.CONTROL_COMPONENT_1;
		KeystoreFilesCreator.create(keystoreLocation, keystorePasswordLocation, alias.get());
		final KeyStore keyStore = KeyStore.getInstance("PKCS12");
		keyStore.load(Files.newInputStream(Paths.get(keystoreLocation)),
				Files.readString(Paths.get(keystorePasswordLocation)).toCharArray());

		final Certificate certificate = keyStore.getCertificate(alias.get());
		keyStore.deleteEntry(alias.get());
		keyStore.setCertificateEntry(alias.get(), certificate);

		// when
		final boolean isValid = KeystoreValidator.validateKeystore(keyStore, alias, KEYSTORE_PASSWORD_STRING.toCharArray()).isVerified();

		// then
		assertFalse(isValid);
	}

	@Test
	@DisplayName("a keystore with an invalid password returns false")
	void invalidKeystoreWithInvalidPassword() throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException {
		// given
		final String keystoreLocation = tempKeystorePath.resolve("signing_keystore_test.p12").toString();
		final String keystorePasswordLocation = tempKeystorePath.resolve("signing_pw_test.txt").toString();
		final Alias alias = Alias.CONTROL_COMPONENT_1;
		KeystoreFilesCreator.create(keystoreLocation, keystorePasswordLocation, alias.get());
		final KeyStore keyStore = KeyStore.getInstance("PKCS12");
		keyStore.load(Files.newInputStream(Paths.get(keystoreLocation)),
				Files.readString(Paths.get(keystorePasswordLocation)).toCharArray());

		final Certificate certificate = keyStore.getCertificate(alias.get());
		keyStore.deleteEntry(alias.get());
		keyStore.setCertificateEntry(alias.get(), certificate);

		// when
		final boolean isValid = KeystoreValidator.validateKeystore(keyStore, alias, "kvd".toCharArray()).isVerified();

		// then
		assertFalse(isValid);
	}

	@Test
	@DisplayName("an unloaded keystore throws IllegalArgumentException")
	void unloadedKeystore() throws KeyStoreException {
		// given
		final Alias alias = Alias.CONTROL_COMPONENT_1;
		final KeyStore keyStore = KeyStore.getInstance("PKCS12");
		final char[] keystorePassword = KEYSTORE_PASSWORD_STRING.toCharArray();

		// when -> then
		assertThrows(IllegalArgumentException.class,
				() -> KeystoreValidator.validateKeystore(keyStore, alias, keystorePassword));
	}

	@Test
	void invalidKeystoreWithProtectedPrivateKeyWithDifferentPassword()
			throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException, UnrecoverableKeyException {
		// given
		final String keystoreLocation = tempKeystorePath.resolve("signing_keystore_test.p12").toString();
		final String keystorePasswordLocation = tempKeystorePath.resolve("signing_pw_test.txt").toString();
		final Alias alias = Alias.CONTROL_COMPONENT_1;
		KeystoreFilesCreator.create(keystoreLocation, keystorePasswordLocation, alias.get());
		final KeyStore keyStore = KeyStore.getInstance("PKCS12");
		keyStore.load(Files.newInputStream(Paths.get(keystoreLocation)),
				Files.readString(Paths.get(keystorePasswordLocation)).toCharArray());

		final Certificate certificate = keyStore.getCertificate(alias.get());
		final Key key = keyStore.getKey(alias.get(), KEYSTORE_PASSWORD_STRING.toCharArray());
		keyStore.deleteEntry(alias.get());
		keyStore.setKeyEntry(alias.get(), key, "pw".toCharArray(), new Certificate[] { certificate });

		// when
		final boolean isValid = KeystoreValidator.validateKeystore(keyStore, alias, KEYSTORE_PASSWORD_STRING.toCharArray()).isVerified();

		// then
		assertFalse(isValid);
	}

	@Test
	void emptyKeystore() throws KeyStoreException, CertificateException, IOException, NoSuchAlgorithmException {
		// given
		final Alias alias = Alias.CONTROL_COMPONENT_1;
		final KeyStore keyStore = KeyStore.getInstance("PKCS12");
		keyStore.load(null, "".toCharArray());

		// when
		final boolean isValid = KeystoreValidator.validateKeystore(keyStore, alias, KEYSTORE_PASSWORD_STRING.toCharArray()).isVerified();

		// then
		assertFalse(isValid);
	}
}
