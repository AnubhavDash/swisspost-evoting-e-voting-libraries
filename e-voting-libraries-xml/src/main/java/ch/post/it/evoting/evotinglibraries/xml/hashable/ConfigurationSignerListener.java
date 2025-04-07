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
package ch.post.it.evoting.evotinglibraries.xml.hashable;

import java.security.SignatureException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.domain.common.ChannelSecurityContextData;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.RegisterType;

import org.w3._2000._09.xmldsig_.SignatureType;
import org.w3._2000._09.xmldsig_.SignatureValueType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoterType;

import jakarta.xml.bind.Marshaller;

public class ConfigurationSignerListener extends Marshaller.Listener {
	private final Configuration configuration;
	private final SignatureKeystore<Alias> signatureService;
	private ImmutableList<Hashable> voterHashes = ImmutableList.emptyList();

	private static final Logger log = LoggerFactory.getLogger(ConfigurationSignerListener.class);

	public ConfigurationSignerListener(final Configuration configuration, final SignatureKeystore<Alias> signatureService) {
		this.configuration = configuration;
		this.signatureService = signatureService;
	}

	@Override
	public void beforeMarshal(final Object source) {
		super.beforeMarshal(source);
		if (source instanceof final VoterType voterType) {
			try {
				voterHashes = voterHashes.append(calculateVoterHash(voterType));
			} catch (final Exception e) {
				throw new IllegalStateException("Unable to compute voter hash", e);
			}
		}
	}

	@Override
	public void afterMarshal(final Object source) {
		super.afterMarshal(source);
		if (source instanceof RegisterType) {
			final Hashable configurationHash = calculateConfigurationHash();
			signConfiguration(configuration, configurationHash);
		}
	}

	private Hashable calculateVoterHash(final VoterType source) {
		return HashableCantonConfigFactory.fromVoter(source);
	}

	private Hashable calculateConfigurationHash() {
		return HashableCantonConfigFactory.fromConfigurationStreamedVoters(configuration, HashableList.from(voterHashes));
	}

	private void signConfiguration(final Configuration configuration, final Hashable configurationHash) {
		final Hashable additionalContextData = ChannelSecurityContextData.cantonConfig();
		try {
			log.info("Signing the configuration file");
			final byte[] signatureValue = signatureService.generateSignature(configurationHash, additionalContextData).elements();
			final SignatureType signature = new SignatureType()
					.withSignatureValue(new SignatureValueType()
							.withValue(signatureValue));
			configuration.setSignature(signature);
		} catch (final SignatureException e) {
			throw new IllegalStateException("Unable to generate the signature", e);
		}
	}
}
