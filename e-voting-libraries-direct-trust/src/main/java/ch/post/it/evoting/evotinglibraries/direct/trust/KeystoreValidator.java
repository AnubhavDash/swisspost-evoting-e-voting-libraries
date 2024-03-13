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

import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Objects;

import ch.post.it.evoting.cryptoprimitives.internal.utils.Verifiable;
import ch.post.it.evoting.cryptoprimitives.utils.VerificationResult;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

/**
 * Validates that the keystore contains the private key of this authority and the certificates of the other authorities.
 */
public final class KeystoreValidator {

	private KeystoreValidator() {
		// utility class
	}

	/**
	 * Validates that the given keystore has the expected configuration:
	 * <ul>
	 *     <li>the keystore must contain the expected number of entries</li>
	 *     <li>all signing certificates must be present (CC1, CC2, CC3, CC4, Setup, Tally control component, Voting Server, Canton)</li>
	 *     <li>a signing key with the given alias must be present</li>
	 * </ul>
	 *
	 * @param keyStore     the keystore to be validated.
	 * @param signingAlias the alias of the signing key stored in the keystore.
	 * @return {@code true} if all validations pass, {@code false} otherwise.
	 */
	public static VerificationResult validateKeystore(final KeyStore keyStore, final Alias signingAlias) {
		final Alias[] aliases = Arrays.stream(Alias.values()).filter(Alias::hasPrivateKey).toList().toArray(new Alias[] {});
		final int keystoreSize;
		try {
			keystoreSize = keyStore.size();
		} catch (final KeyStoreException e) {
			throw new IllegalArgumentException("Could not retrieve number of entries in keystore", e);
		}

		final Verifiable expectedNumberOfEntriesPresent = Verifiable.create(() -> aliases.length == keystoreSize,
				String.format("Keystore does not have the expected number of entries. [expected: %d, actual: %d]", aliases.length,
						keystoreSize));

		final Verifiable signerCertificatesPresent = Arrays.stream(aliases)
				.map(alias -> Verifiable.create(() -> {
					try {
						return keyStore.getCertificate(alias.get()) != null;
					} catch (final KeyStoreException e) {
						return false;
					}
				}, String.format("The signer certificate for the given alias is not present. [alias: %s]", alias)))
				.reduce(Verifiable::and)
				.orElse(Verifiable.create(() -> false, "A technical error occurred."));

		final Verifiable signingKeyPresent = Verifiable.create(() -> {
			try {
				return signingAlias != null && keyStore.getKey(signingAlias.get(), "".toCharArray()) != null;
			} catch (final KeyStoreException | NoSuchAlgorithmException | UnrecoverableKeyException e) {
				return false;
			}
		}, String.format("The signing key for the given alias is not present. [signingAlias: %s]",
				signingAlias != null ? signingAlias.get() : ""));

		final Verifiable startTimesSimilar = validateStartTimes(keyStore, aliases);
		final Verifiable finishTimesSimilar = validateFinishTimes(keyStore, aliases);

		Verifiable verification = expectedNumberOfEntriesPresent
				.and(signerCertificatesPresent)
				.and(startTimesSimilar)
				.and(finishTimesSimilar);

		if (signingAlias != null) {
			verification = verification.and(signingKeyPresent);
		}

		return verification.verify();
	}

	private static Verifiable validateStartTimes(final KeyStore keyStore, final Alias[] aliases) {
		final Instant earliestStartTime = Arrays.stream(aliases)
				.map(alias -> {
					try {
						return keyStore.getCertificate(alias.get());
					} catch (final KeyStoreException e) {
						return null;
					}
				})
				.filter(Objects::nonNull)
				.map(certificate -> ((X509Certificate) certificate).getNotBefore().toInstant())
				.min(Instant::compareTo)
				.orElse(Instant.MAX);

		final Instant latestStartTime = Arrays.stream(aliases)
				.map(alias -> {
					try {
						return keyStore.getCertificate(alias.get());
					} catch (final KeyStoreException e) {
						return null;
					}
				})
				.filter(Objects::nonNull)
				.map(certificate -> ((X509Certificate) certificate).getNotBefore().toInstant())
				.max(Instant::compareTo)
				.orElse(Instant.MIN);

		return Verifiable.create(() -> earliestStartTime.isAfter(latestStartTime.minus(14, ChronoUnit.DAYS)),
				String.format("The certificates' start times must not be more than 2 weeks apart. [earliest: %s, latest: %s]", earliestStartTime,
						latestStartTime));
	}

	private static Verifiable validateFinishTimes(final KeyStore keyStore, final Alias[] aliases) {
		final Instant earliestFinishTime = Arrays.stream(aliases)
				.map(alias -> {
					try {
						return keyStore.getCertificate(alias.get());
					} catch (final KeyStoreException e) {
						return null;
					}
				})
				.filter(Objects::nonNull)
				.map(certificate -> ((X509Certificate) certificate).getNotAfter().toInstant())
				.min(Instant::compareTo)
				.orElse(Instant.MAX);

		final Instant latestFinishTime = Arrays.stream(aliases)
				.map(alias -> {
					try {
						return keyStore.getCertificate(alias.get());
					} catch (final KeyStoreException e) {
						return null;
					}
				})
				.filter(Objects::nonNull)
				.map(certificate -> ((X509Certificate) certificate).getNotAfter().toInstant())
				.max(Instant::compareTo)
				.orElse(Instant.MIN);

		return Verifiable.create(() -> earliestFinishTime.isAfter(latestFinishTime.minus(14, ChronoUnit.DAYS)),
				String.format("The certificates' finish times must not be more than 2 weeks apart. [earliest: %s, latest: %s]", earliestFinishTime,
						latestFinishTime));
	}
}
