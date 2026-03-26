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
package ch.post.it.evoting.evotinglibraries.domain.common;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Set;
import java.util.function.Consumer;

import org.slf4j.MDC;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

import io.micrometer.context.ContextRegistry;

/**
 * Holds application context values as key-value pairs stored in the SLF4J {@link MDC}.
 *
 * <p>Each key must be registered at construction time along with a validator. Only registered keys can be used with
 * {@link #setValue(String, String)}. Context values are automatically propagated to other threads and to reactive
 * streams (WebFlux) via Micrometer's {@link ContextRegistry}.
 */
public class ContextHolder {

	private final ImmutableMap<String, Consumer<String>> validators;

	/**
	 * Creates a new {@code ContextHolder} and registers the provided keys for context propagation.
	 *
	 * <p>Each key is registered as a {@link io.micrometer.context.ThreadLocalAccessor} in the {@link ContextRegistry},
	 * backed by the {@link MDC}. The {@code contextPropagationInitializer} is invoked immediately upon construction.
	 *
	 * @param valuesValidators              a map of context keys to their validation functions. Must be non-null, non-empty, and all keys must be
	 *                                      non-null and non-blank.
	 * @param contextPropagationInitializer a {@link Runnable} invoked immediately upon construction. Must be non-null.
	 * @throws NullPointerException     if {@code valuesValidators} or {@code contextPropagationInitializer} is null.
	 * @throws IllegalArgumentException if {@code valuesValidators} is empty or contains a null or blank key.
	 */
	public ContextHolder(final ImmutableMap<String, Consumer<String>> valuesValidators, final Runnable contextPropagationInitializer) {
		checkNotNull(valuesValidators);
		checkArgument(!valuesValidators.isEmpty(), "The validators map must contain at least one key.");
		checkArgument(valuesValidators.keySet().stream().allMatch(key -> key != null && !key.isBlank()),
				"The validator keys must not be null or blank.");
		this.validators = valuesValidators;

		checkNotNull(contextPropagationInitializer).run();
		initialize(valuesValidators.asMap().keySet());
	}

	private void initialize(final Set<String> keySet) {
		keySet.forEach(key -> ContextRegistry.getInstance().registerThreadLocalAccessor(
				key,
				() -> MDC.get(key),
				value -> MDC.put(key, value),
				() -> MDC.remove(key)));
	}

	/**
	 * Returns the value associated with the given key from the current MDC context.
	 *
	 * @param key the context key to look up.
	 * @return the value associated with {@code key}, or {@code null} if no value is set.
	 */
	public String getValue(final String key) {
		return MDC.get(key);
	}

	/**
	 * Sets a value in the MDC context for the given key, after validating it with the key's registered validator.
	 *
	 * @param key   the context key. Must be non-null and registered in this holder.
	 * @param value the value to associate with {@code key}. Must be non-null and pass the key's validator.
	 * @throws NullPointerException     if {@code key} or {@code value} is null.
	 * @throws IllegalArgumentException if {@code key} is not a registered context key.
	 */
	public void setValue(final String key, final String value) {
		checkNotNull(key);
		checkArgument(validators.containsKey(key), "The key must be a registered context key. [key: %s]", key);

		checkNotNull(value);

		validators.get(key).accept(value);
		MDC.put(key, value);
	}

	/**
	 * Clears all values from the MDC context.
	 */
	public void clear() {
		MDC.clear();
	}
}
