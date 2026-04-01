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
package ch.post.it.evoting.evotinglibraries.domain.signature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.regex.Pattern;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class AliasTest {

	@ParameterizedTest
	@EnumSource(Alias.class)
	void testAliasGetByName(final Alias alias) {
		// given
		final String aliasName = alias.get();

		// when
		final Alias aliasFromMap = Alias.getByComponentName(aliasName);

		// then
		assertEquals(alias, aliasFromMap);
	}

	@ParameterizedTest
	@ValueSource(strings = { "WRONG_NAME" })
	@NullSource
	void testAliasGetByNameWithInvalidName(final String alias) {
		// given

		// when / then
		assertThrows(RuntimeException.class, () -> Alias.getByComponentName(alias));
	}

	@ParameterizedTest
	@ValueSource(ints = { 1, 2, 3, 4 })
	void testAliasGetControlComponentByNodeIdWithValidValues(final int nodeId) {
		// given
		final Alias expectedAlias = Alias.getByComponentName("control_component_" + nodeId);

		// when
		final Alias alias = Alias.getControlComponentByNodeId(nodeId);

		// then
		assertEquals(expectedAlias, alias);
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, 5 })
	void testAliasGetControlComponentByNodeIdWithInvalidValues(final int nodeId) {
		// given

		// when / then
		assertThrows(IllegalArgumentException.class, () -> Alias.getControlComponentByNodeId(nodeId));
	}

	@ParameterizedTest
	@EnumSource(Alias.class)
	void validateAliasName(final Alias alias) {
		// given
		final Pattern validName = Pattern.compile("^([a-z0-9]+_)*[a-z0-9]+$");

		// when
		final String aliasName = alias.get();

		// then
		assertTrue(validName.matcher(aliasName).matches());
	}
}
