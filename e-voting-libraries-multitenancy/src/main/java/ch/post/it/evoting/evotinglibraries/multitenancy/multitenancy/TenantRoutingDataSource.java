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
package ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy;

import static com.google.common.base.Preconditions.checkState;

import java.util.stream.Collectors;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

public class TenantRoutingDataSource extends AbstractRoutingDataSource {

	private final ContextHolder contextHolder;

	public TenantRoutingDataSource(final ContextHolder contextHolder, final TenantService tenantService) {
		this.contextHolder = contextHolder;
		checkState(!tenantService.getTenants().isEmpty(), "No tenants found");
		this.setTargetDataSources(tenantService.getTenants().stream().collect(Collectors.toMap(Tenant::id, Tenant::dataSource)));
		this.setLenientFallback(false);
		this.setDefaultTargetDataSource(tenantService.getTenants().get(0).dataSource());
	}

	@Override
	protected Object determineCurrentLookupKey() {
		return contextHolder.getTenantId();
	}
}
