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
package ch.post.it.evoting.evotinglibraries.direct.trust;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.BooleanSupplier;

import org.bouncycastle.asn1.x500.AttributeTypeAndValue;
import org.bouncycastle.asn1.x500.RDN;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.asn1.x500.style.IETFUtils;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateHolder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.internal.utils.Verifiable;
import ch.post.it.evoting.cryptoprimitives.utils.VerificationResult;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.domain.validations.KeystoreOrganisationValidation;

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
	 *     <li>the keystore must contain the expected number of entries.</li>
	 *     <li>all signing certificates must be present (CC1, CC2, CC3, CC4, Setup, Tally control component, Voting Server, Canton).</li>
	 *     <li>a signing key with the given alias must be present.</li>
	 *     <li>all signing certificates must have the same keystore organisation.</li>
	 *     <li>the keystore organisation must follow the correct format.</li>
	 *     <li>the keystore common name must be equal to the alias component name.</li>
	 * </ul>
	 *
	 * @param keyStore     the keystore to be validated. Must be non-null.
	 * @param signingAlias the alias of the signing key stored in the keystore.
	 * @param password     the keystore password. Must be non-null.
	 * @return {@code true} if all validations pass, {@code false} otherwise.
	 */
	public static VerificationResult validateKeystore(final KeyStore keyStore, final Alias signingAlias, final char[] password) {
		checkNotNull(keyStore);
		checkNotNull(password);

		try {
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
						} catch (final KeyStoreException _) {
							return false;
						}
					}, String.format("The signer certificate for the given alias is not present. [alias: %s]", alias)))
					.reduce(Verifiable::and)
					.orElse(Verifiable.create(() -> false, "A technical error occurred."));

			final Verifiable signingKeyPresent = Verifiable.create(() -> {
				try {
					return signingAlias != null && keyStore.getKey(signingAlias.get(), password) != null;
				} catch (final KeyStoreException | NoSuchAlgorithmException | UnrecoverableKeyException _) {
					return false;
				}
			}, String.format("The signing key for the given alias is not present. [signingAlias: %s]",
					signingAlias != null ? signingAlias.get() : ""));

			final ImmutableList<X509Certificate> x509Certificates = Arrays.stream(aliases)
					.map(alias -> {
						try {
							return keyStore.getCertificate(alias.get());
						} catch (final KeyStoreException _) {
							return null;
						}
					})
					.filter(Objects::nonNull)
					.map(X509Certificate.class::cast)
					.collect(toImmutableList());

			final Verifiable startTimesSimilar = validateStartTimes(x509Certificates);
			final Verifiable finishTimesSimilar = validateFinishTimes(x509Certificates);
			final Verifiable validOrganisations = validateOrganisations(x509Certificates);
			final Verifiable validCommonNames = validateCommonNames(keyStore, aliases);

			Verifiable verification = expectedNumberOfEntriesPresent
					.and(signerCertificatesPresent)
					.and(startTimesSimilar)
					.and(finishTimesSimilar)
					.and(validOrganisations)
					.and(validCommonNames);

			if (signingAlias != null) {
				verification = verification.and(signingKeyPresent);
			}

			return verification.verify();
		} finally {
			Arrays.fill(password, '0');
		}
	}

	private static Verifiable validateStartTimes(final ImmutableList<X509Certificate> x509Certificates) {
		final Instant earliestStartTime = x509Certificates.stream()
				.map(x509Certificate -> x509Certificate.getNotBefore().toInstant())
				.min(Instant::compareTo)
				.orElse(Instant.MAX);

		final Instant latestStartTime = x509Certificates.stream()
				.map(x509Certificate -> x509Certificate.getNotBefore().toInstant())
				.max(Instant::compareTo)
				.orElse(Instant.MIN);

		return Verifiable.create(() -> earliestStartTime.isAfter(latestStartTime.minus(14, ChronoUnit.DAYS)),
				String.format("The certificates' start times must not be more than 2 weeks apart. [earliest: %s, latest: %s]", earliestStartTime,
						latestStartTime));
	}

	private static Verifiable validateFinishTimes(final ImmutableList<X509Certificate> x509Certificates) {
		final Instant earliestFinishTime = x509Certificates.stream()
				.map(x509Certificate -> x509Certificate.getNotAfter().toInstant())
				.min(Instant::compareTo)
				.orElse(Instant.MAX);

		final Instant latestFinishTime = x509Certificates.stream()
				.map(x509Certificate -> x509Certificate.getNotAfter().toInstant())
				.max(Instant::compareTo)
				.orElse(Instant.MIN);

		return Verifiable.create(() -> earliestFinishTime.isAfter(latestFinishTime.minus(14, ChronoUnit.DAYS)),
				String.format("The certificates' finish times must not be more than 2 weeks apart. [earliest: %s, latest: %s]", earliestFinishTime,
						latestFinishTime));
	}

	private static Verifiable validateCommonNames(final KeyStore keyStore, final Alias[] aliases) {
		final BooleanSupplier validateCommonNames = () -> {
			try {
				Arrays.stream(aliases)
						.map(Alias::get)
						.forEach(aliasComponentName -> {
							try {
								final Certificate certificate = keyStore.getCertificate(aliasComponentName);
								final X509Certificate x509Certificate = (X509Certificate) certificate;
								final JcaX509CertificateHolder jcaX509CertificateHolder = new JcaX509CertificateHolder(x509Certificate);
								final RDN commonNameRDN = jcaX509CertificateHolder.getSubject().getRDNs(BCStyle.CN)[0];
								final String commonName = IETFUtils.valueToString(commonNameRDN.getFirst().getValue());
								checkState(commonName.equals(aliasComponentName));
							} catch (final KeyStoreException | CertificateEncodingException e) {
								throw new IllegalStateException(e);
							}
						});
				return true;
			} catch (final NullPointerException | IllegalStateException _) {
				return false;
			}
		};

		return Verifiable.create(validateCommonNames, "The certificates' common name must be equal to the alias component name.");
	}

	private static Verifiable validateOrganisations(final ImmutableList<X509Certificate> x509Certificates) {
		final BooleanSupplier validateOrganisation = () -> {
			try {
				return x509Certificates.stream()
						.map(x509Certificate -> {
							try {
								return new JcaX509CertificateHolder(x509Certificate);
							} catch (final CertificateEncodingException e) {
								throw new IllegalStateException(e);
							}
						})
						.map(X509CertificateHolder::getSubject)
						.map(x500Name -> x500Name.getRDNs(BCStyle.O)[0])
						.map(RDN::getFirst)
						.map(AttributeTypeAndValue::getValue)
						.map(IETFUtils::valueToString)
						.map(KeystoreOrganisationValidation::validate)
						.distinct()
						.count() <= 1;
			} catch (final NullPointerException | FailedValidationException | IllegalStateException _) {
				return false;
			}
		};

		return Verifiable.create(validateOrganisation, "All certificates' organisations must follow the required format and must be equal.");
	}
}
