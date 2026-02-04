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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import java.util.Arrays;

import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

/**
 * Deserializes a json into a {@link GroupVector} of {@link ExponentiationProof}s.
 */
public class ExponentiationProofGroupVectorDeserializer extends ValueDeserializer<GroupVector<ExponentiationProof, ZqGroup>> {

	/**
	 * The {@code context} must provide the {@link GqGroup} that will be used to reconstruct the underlying {@link ZqElement}s.
	 *
	 * {@inheritDoc}
	 */
	@Override
	public GroupVector<ExponentiationProof, ZqGroup> deserialize(final JsonParser parser, final DeserializationContext context) {
		final ExponentiationProof[] proofsArray = context
				.readTreeAsValue(parser.readValueAsTree(), ExponentiationProof[].class);

		return GroupVector.from(Arrays.asList(proofsArray));
	}

}
