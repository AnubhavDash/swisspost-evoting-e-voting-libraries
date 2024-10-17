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
package ch.post.it.evoting.evotinglibraries.domain.signature;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.stream.Stream;

import com.google.common.base.Supplier;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

/**
 * Alias of the participants of direct trust.
 */
public enum Alias implements Supplier<String> {
	CANTON("canton", true),
	SDM_CONFIG("sdm_config", true),
	SDM_TALLY("sdm_tally", true),
	VOTING_SERVER("voting_server", true),
	CONTROL_COMPONENT_1("control_component_1", true),
	CONTROL_COMPONENT_2("control_component_2", true),
	CONTROL_COMPONENT_3("control_component_3", true),
	CONTROL_COMPONENT_4("control_component_4", true),
	VERIFIER("verifier", false),
	PRINTING_COMPONENT("printing_component", true),
	DISPUTE_RESOLVER("dispute_resolver", true);

	private static final ImmutableMap<String, Alias> ALIAS_MAP = Stream.of(Alias.values())
			.map(alias -> ImmutableMap.entry(alias.componentName, alias))
			.collect(toImmutableMap());

	private final String componentName;
	private final boolean hasPrivateKey;

	public static Alias getByComponentName(final String componentName) {
		checkNotNull(componentName);
		checkArgument(ALIAS_MAP.containsKey(componentName), String.format("Alias '%s' does not exist.", componentName));
		return ALIAS_MAP.get(componentName);
	}

	public static Alias getControlComponentByNodeId(final int nodeId) {
		checkArgument(nodeId > 0 && nodeId <= 4, "The node ID must be in the range (0,4].");
		final String aliasName = "control_component_" + nodeId;
		return ALIAS_MAP.get(aliasName);
	}

	Alias(final String componentName, final boolean hasPrivateKey) {
		this.componentName = componentName;
		this.hasPrivateKey = hasPrivateKey;
	}

	@Override
	public String get() {
		return componentName;
	}

	public boolean hasPrivateKey() {
		return hasPrivateKey;
	}
}
