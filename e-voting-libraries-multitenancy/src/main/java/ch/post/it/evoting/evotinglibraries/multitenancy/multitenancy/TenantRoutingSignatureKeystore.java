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

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.TENANT_ID;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.security.SignatureException;
import java.util.Map;
import java.util.stream.Collectors;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.direct.trust.SignatureKeystoreFactory;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextHolder;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

public class TenantRoutingSignatureKeystore implements SignatureKeystore<Alias> {

	private final ContextHolder contextHolder;
	private final Map<String, SignatureKeystore<Alias>> tenantsKeystores;

	public TenantRoutingSignatureKeystore(final ContextHolder contextHolder, final TenantService tenantService, final Alias alias) {
		this.contextHolder = contextHolder;
		checkState(!tenantService.getTenants().isEmpty(), "No tenants found");
		this.tenantsKeystores = tenantService.getTenants().stream().collect(Collectors.toMap(Tenant::id, t -> {
			final KeystoreRepository repository = t.keystoreRepository();
			try {
				return SignatureKeystoreFactory.createSignatureKeystore(repository.getKeyStore(), repository.getKeystorePassword(),
						alias);
			} catch (final IOException e) {
				throw new IllegalStateException(String.format("Unable to load the keystores. [tenantId: %s]", t.id()), e);
			}
		}));
	}

	private String determineCurrentLookupKey() {
		return contextHolder.getValue(TENANT_ID);
	}

	@Override
	public ImmutableByteArray generateSignature(final Hashable message, final Hashable additionalContextData) throws SignatureException {
		return this.tenantsKeystores.get(determineCurrentLookupKey()).generateSignature(message, additionalContextData);
	}

	@Override
	public boolean verifySignature(final Alias signerAlias, final Hashable message, final Hashable additionalContextData,
			final ImmutableByteArray signature) throws SignatureException {
		return this.tenantsKeystores.get(determineCurrentLookupKey()).verifySignature(signerAlias, message, additionalContextData, signature);
	}
}
