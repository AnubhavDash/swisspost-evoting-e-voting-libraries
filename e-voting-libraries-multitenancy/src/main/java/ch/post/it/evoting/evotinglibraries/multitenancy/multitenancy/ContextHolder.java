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

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Locale;
import java.util.Optional;

import org.slf4j.MDC;

import io.micrometer.context.ContextRegistry;
import reactor.core.publisher.Hooks;

public class ContextHolder {

	public static final String TENANT_ID = "tenantId";
	private final Optional<TenantService> tenantService;

	public ContextHolder(final Optional<TenantService> tenantService) {
		this.tenantService = tenantService;
		initialize();
	}

	private void initialize() {
		// Enable automatic context propagation for Reactor
		Hooks.enableAutomaticContextPropagation();

		// Enable TENANT_ID's context propagation from threads to threads
		ContextRegistry.getInstance().registerThreadLocalAccessor(
				TENANT_ID,
				() -> MDC.get(TENANT_ID),
				value -> MDC.put(TENANT_ID, value),
				() -> MDC.remove(TENANT_ID));
	}

	public String getTenantId() {
		return MDC.get(TENANT_ID);
	}

	public void setTenantId(final String tenantId) {
		final String tenantLowercase = checkNotNull(tenantId).toLowerCase(Locale.ENGLISH);
		if (tenantService.isPresent() && !tenantService.get().existTenant(tenantLowercase)) {
			throw new IllegalArgumentException(String.format("Tenant does not exist. [tenantId: %s]", tenantLowercase));
		}
		MDC.put(TENANT_ID, tenantLowercase);
	}

	public void clear() {
		MDC.clear();
	}
}
