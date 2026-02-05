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
package ch.post.it.evoting.evotinglibraries.domain.mapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

import tools.jackson.core.StreamReadConstraints;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JacksonModule;
import tools.jackson.dataformat.cbor.CBORFactory;
import tools.jackson.dataformat.cbor.CBORMapper;

public class CBORObjectMapper {

	private CBORObjectMapper() {
		// Intentionally left blank.
	}

	public static CBORMapper getNewInstance() {
		final JacksonModule module = DomainObjectMapper.newImmutableByteArray();

		final StreamReadConstraints streamReadConstraints = StreamReadConstraints
				.builder()
				.maxStringLength(Integer.MAX_VALUE)
				.build();

		final CBORFactory cborFactory = CBORFactory.builder()
				.streamReadConstraints(streamReadConstraints)
				.build();

		return CBORMapper.builder(cborFactory)
				.addMixIn(ImmutableList.class, ImmutableListMixIn.class)
				.addMixIn(ImmutableByteArray.class, ImmutableByteArrayMixIn.class)
				.addModule(module)
				.disable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
				.build();
	}

}
