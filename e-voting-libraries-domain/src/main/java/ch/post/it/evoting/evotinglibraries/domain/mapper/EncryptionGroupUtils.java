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

import static com.google.common.base.Preconditions.checkState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

public class EncryptionGroupUtils {

	private static final Logger LOGGER = LoggerFactory.getLogger(EncryptionGroupUtils.class);

	private static final Map<String, EncryptionGroup> ENCRYPTION_GROUPS = new ConcurrentHashMap<>();

	private EncryptionGroupUtils() {
		// Intentionally left blank.
	}

	public static GqGroup getEncryptionGroup(final DeserializationContext context, final JsonNode encryptionGroupNode) {

		final String key = encryptionGroupNode.get("p").asString();

		final EncryptionGroup encryptionGroup = ENCRYPTION_GROUPS.computeIfAbsent(key, k -> {
			LOGGER.info("Instantiation of a new GqGroup. [p: {}]", key);

			return new EncryptionGroup(context.readTreeAsValue(encryptionGroupNode, GqGroup.class), encryptionGroupNode);
		});

		// Sanity check in case q and/or g were manipulated in the payload.
		checkState(encryptionGroup.jsonNode.equals(encryptionGroupNode), "The deserialized group does not match the received parameters.");

		return encryptionGroup.gqGroup();
	}

	private record EncryptionGroup(GqGroup gqGroup, JsonNode jsonNode) {
	}

}
