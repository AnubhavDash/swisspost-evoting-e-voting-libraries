/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
package ch.post.it.evoting.evotinglibraries.domain.common;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Map;
import java.util.function.Consumer;

import org.slf4j.MDC;

import io.micrometer.context.ContextRegistry;
import io.micrometer.context.ThreadLocalAccessor;

public class ContextHolder {
	public static final String TENANT_ID = "tenantId";

	private static final Consumer<String> DO_NOTHING = v -> {
	};
	private final Map<String, Consumer<String>> validators;

	public ContextHolder(final Map<String, Consumer<String>> valuesValidators, final Runnable webFluxContextPropagationEnabler) {
		this.validators = checkNotNull(valuesValidators);
		checkNotNull(webFluxContextPropagationEnabler).run();
	}

	public String getValue(final String key) {
		return MDC.get(key);
	}

	public String getTenantId() {
		return getValue(TENANT_ID);
	}

	public void setValue(final String key, final String value) {
		checkNotNull(key);
		checkArgument(!key.isEmpty());

		checkNotNull(value);
		checkArgument(!value.isEmpty());

		validators.getOrDefault(key, DO_NOTHING).accept(value);
		initializeIfAbsent(key);
		MDC.put(key, value);
	}

	public void setTenantId(final String tenantId) {
		setValue(TENANT_ID, tenantId);
	}

	public void removeValue(final String key) {
		checkNotNull(key);
		checkArgument(!key.isEmpty());

		MDC.remove(key);
	}

	public void clear() {
		MDC.clear();
	}

	private boolean isKeyRegistered(final String key) {
		return ContextRegistry.getInstance().getThreadLocalAccessors().stream()
				.map(ThreadLocalAccessor::key)
				.filter(String.class::isInstance)
				.map(k -> (String) k)
				.anyMatch(key::equals);
	}

	private void initializeIfAbsent(final String key) {
		if (!isKeyRegistered(key)) {
			ContextRegistry.getInstance().registerThreadLocalAccessor(
					key,
					() -> MDC.get(key),
					value -> MDC.put(key, value),
					() -> MDC.remove(key));
		}
	}

}
