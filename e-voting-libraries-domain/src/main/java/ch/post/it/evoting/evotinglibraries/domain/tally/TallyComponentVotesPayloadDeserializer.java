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
package ch.post.it.evoting.evotinglibraries.domain.tally;

import static ch.post.it.evoting.evotinglibraries.domain.JsonSchemaConstants.TALLY_COMPONENT_VOTES_PAYLOAD_SCHEMA;
import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.math.GroupVector.toGroupVector;
import static ch.post.it.evoting.evotinglibraries.domain.validations.JsonSchemaValidation.validate;

import java.util.Arrays;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.caching.GqGroupCache;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class TallyComponentVotesPayloadDeserializer extends ValueDeserializer<TallyComponentVotesPayload> {

	@Override
	public TallyComponentVotesPayload deserialize(final JsonParser parser, final DeserializationContext context) {

		final JsonNode node = validate(parser.readValueAsTree(), TALLY_COMPONENT_VOTES_PAYLOAD_SCHEMA);
		final JsonNode encryptionGroupNode = node.get("encryptionGroup");
		final GqGroup encryptionGroup = GqGroupCache.getInstance().getGqGroupFromContext(context, encryptionGroupNode);

		final String electionEventId = context.readTreeAsValue(node.get("electionEventId"), String.class);
		final String ballotBoxId = context.readTreeAsValue(node.get("ballotBoxId"), String.class);

		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> votes = Arrays.stream(context
						.setAttribute("group", encryptionGroup)
						.readTreeAsValue(node.get("decryptedVotes"), PrimeGqElement[][].class))
				.map(GroupVector::of)
				.collect(toGroupVector());

		final ImmutableList<ImmutableList<ActualVotingOption>> actualSelectedVotingOptions = Arrays.stream(context
						.readTreeAsValue(node.get("decodedVotes"), ActualVotingOption[][].class))
				.map(Arrays::stream)
				.map(stream -> stream.collect(toImmutableList()))
				.collect(toImmutableList());

		final ImmutableList<ImmutableList<String>> decodedWriteInVotes = Arrays.stream(context
						.readTreeAsValue(node.get("decodedWriteIns"), String[][].class))
				.map(Arrays::stream)
				.map(stream -> stream.collect(toImmutableList()))
				.collect(toImmutableList());

		final CryptoPrimitivesSignature signature = context.readTreeAsValue(node.get("signature"), CryptoPrimitivesSignature.class);

		return new TallyComponentVotesPayload(encryptionGroup, electionEventId, ballotBoxId, votes, actualSelectedVotingOptions, decodedWriteInVotes,
				signature);
	}
}
