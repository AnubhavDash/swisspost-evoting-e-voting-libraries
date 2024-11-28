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
package ch.post.it.evoting.evotinglibraries.domain.mapper;

import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.dataformat.cbor.databind.CBORMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

public class CBORObjectMapper {

	private CBORObjectMapper() {
		// Intentionally left blank.
	}

	public static CBORMapper getNewInstance() {
		final SimpleModule module = DomainObjectMapper.newImmutableByteArray();

		final CBORMapper cborMapper = CBORMapper.builder()
				.addMixIn(ImmutableList.class, ImmutableListMixIn.class)
				.addMixIn(ImmutableByteArray.class, ImmutableByteArrayMixIn.class)
				.addModule(module)
				.build();

		cborMapper.tokenStreamFactory().setStreamReadConstraints(StreamReadConstraints
				.builder()
				.maxStringLength(Integer.MAX_VALUE)
				.build());

		return cborMapper;
	}

}
