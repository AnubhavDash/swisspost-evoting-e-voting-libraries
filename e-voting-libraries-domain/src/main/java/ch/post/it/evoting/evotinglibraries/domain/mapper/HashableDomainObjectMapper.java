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

import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

/**
 * Global configuration of the {@link ObjectMapper} needed to serialize/deserialize the hashable objects. This configuration adds all necessary
 * mixIns and serializers.
 */
public class HashableDomainObjectMapper {

	private HashableDomainObjectMapper() {
		// Intentionally left blank.
	}

	/**
	 * @return a new instance of an already configured {@link ObjectMapper}.
	 */
	public static ObjectMapper getNewInstance() {
		return JsonMapper.builder()
				// Hashable
				.addMixIn(HashableBigInteger.class, HashableBigIntegerMixIn.class)
				.addMixIn(HashableString.class, HashableStringMixIn.class)
				.addMixIn(HashableList.class, HashableListMixIn.class)
				// Collections.
				.addMixIn(ImmutableByteArray.class, ImmutableByteArrayMixIn.class)
				.addMixIn(ImmutableList.class, ImmutableListMixIn.class)
				.addMixIn(ImmutableMap.class, ImmutableMapMixIn.class)
				.addMixIn(ImmutableSet.class, ImmutableSetMixIn.class)
				.disable(MapperFeature.USE_GETTERS_AS_SETTERS)
				.addModule(newJavaTimeModule())
				.addModule(newImmutableByteArray())
				.build()
				.registerModule(new Jdk8Module());
	}

	private static JavaTimeModule newJavaTimeModule() {
		final JavaTimeModule module = new JavaTimeModule();
		module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer());
		module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer());
		return module;
	}

	private static SimpleModule newImmutableByteArray() {
		final SimpleModule module = new SimpleModule();
		module.addSerializer(ImmutableByteArray.class, new ImmutableByteArraySerializer());
		module.addDeserializer(ImmutableByteArray.class, new ImmutableByteArrayDeserializer());
		return module;
	}

}
