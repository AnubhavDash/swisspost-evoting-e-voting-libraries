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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.HadamardArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.ProductArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.SingleValueProductArgument;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

@SuppressWarnings({ "java:S116", "java:S117", "unused" })
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({ "c_b", "hadamardArgument", "singleValueProductArgument" })
@JsonDeserialize(using = ProductArgumentMixIn.ProductArgumentDeserializer.class)
@JsonAutoDetect(getterVisibility = JsonAutoDetect.Visibility.NONE)
public abstract class ProductArgumentMixIn {

	@JsonProperty
	GqElement c_b;

	@JsonProperty
	HadamardArgument hadamardArgument;

	@JsonProperty
	SingleValueProductArgument singleValueProductArgument;

	static class ProductArgumentDeserializer extends ValueDeserializer<ProductArgument> {

		@Override
		public ProductArgument deserialize(final JsonParser parser, final DeserializationContext context) {
			final String groupAttribute = "group";
			final GqGroup gqGroup = (GqGroup) context.getAttribute(groupAttribute);

			final JsonNode node = parser.readValueAsTree();

			final SingleValueProductArgument singleValueProductArgument = context
					.setAttribute(groupAttribute, gqGroup)
					.readTreeAsValue(node.get("singleValueProductArgument"), SingleValueProductArgument.class);

			if (node.has("hadamardArgument")) {
				final GqElement c_b = context
						.setAttribute(groupAttribute, gqGroup)
						.readTreeAsValue(node.get("c_b"), GqElement.class);
				final HadamardArgument hadamardArgument = context
						.setAttribute(groupAttribute, gqGroup)
						.readTreeAsValue(node.get("hadamardArgument"), HadamardArgument.class);

				return new ProductArgument(c_b, hadamardArgument, singleValueProductArgument);
			} else {
				return new ProductArgument(singleValueProductArgument);
			}
		}
	}
}
