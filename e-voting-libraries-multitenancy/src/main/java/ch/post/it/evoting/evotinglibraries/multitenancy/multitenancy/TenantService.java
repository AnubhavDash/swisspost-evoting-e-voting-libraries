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
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.function.BiFunction;

import javax.sql.DataSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.configuration.DatasourceProperty;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.configuration.TenantProperties;
import ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.configuration.TenantProperty;

public class TenantService {

	private final ImmutableList<Tenant> tenants;

	public TenantService(final TenantProperties properties, final BiFunction<String, DatasourceProperty, DataSource> dataSourceCreator,
			final boolean ensureDirectTrustPresence) {
		checkState(properties.getTenants() != null && !properties.getTenants().isEmpty(), "No tenants found");
		this.tenants = properties.getTenants().entrySet().stream().map(e -> {
			final String tenantId = e.getKey();
			final TenantProperty tenantProperty = e.getValue();

			final DataSource dataSource = dataSourceCreator.apply(tenantId, tenantProperty.getDatasource());

			KeystoreRepository keystoreRepository = null;
			try {
				if (tenantProperty.getDirectTrust() != null) {
					keystoreRepository = new KeystoreRepository(
							new ImmutableByteArray(Files.readAllBytes(Paths.get(tenantProperty.getDirectTrust().getKeystoreLocation()))),
							new ImmutableByteArray(Files.readAllBytes(Paths.get(tenantProperty.getDirectTrust().getPasswordLocation()))));
				} else if (ensureDirectTrustPresence) {
					throw new IllegalStateException(String.format("Direct trust configuration is missing for tenant [tenantId: %s]", e.getKey()));
				}
			} catch (final IOException ex) {
				throw new IllegalStateException(String.format("Unable to load direct trust for tenant [tenantId: %s]", e.getKey()), ex);
			}

			return new Tenant(e.getKey(), dataSource, keystoreRepository);
		}).collect(ImmutableList.toImmutableList());
	}

	public boolean existTenant(final String tenantId) {
		checkNotNull(tenantId);
		return tenants.stream().anyMatch(t -> tenantId.equals(t.id()));
	}

	public ImmutableList<Tenant> getTenants() {
		return tenants;
	}

	public Tenant getTenant(final String tenantId) {
		checkNotNull(tenantId);
		return tenants.stream().filter(t -> tenantId.equals(t.id())).findFirst().orElseThrow();
	}

}
