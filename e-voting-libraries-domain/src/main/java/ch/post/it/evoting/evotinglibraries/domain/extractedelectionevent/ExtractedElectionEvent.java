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
package ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Comparator;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

/**
 * Represents an extracted election event.
 *
 * @param hashElectionEventContext      hContext, the hash of the election event context. Must be non-null.
 * @param encryptionGroup               (p, q, g), the encryption group. Must be non-null.
 * @param electionEventId               ee, the election event id. Must be non-null and a valid UUID.
 * @param extractedVerificationCardSets evcs, the list of  {@link ExtractedVerificationCardSet}. Must be non-null and not empty.
 */
@JsonDeserialize(using = ExtractedElectionEventDeserializer.class)
public record ExtractedElectionEvent(String hashElectionEventContext,
									 GqGroup encryptionGroup,
									 String electionEventId,
									 ImmutableList<ExtractedVerificationCardSet> extractedVerificationCardSets) implements HashableList {

	public ExtractedElectionEvent(final String hashElectionEventContext, final GqGroup encryptionGroup, final String electionEventId,
			final ImmutableList<ExtractedVerificationCardSet> extractedVerificationCardSets) {
		this.hashElectionEventContext = checkNotNull(hashElectionEventContext);
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.electionEventId = validateUUID(electionEventId);
		this.extractedVerificationCardSets = checkNotNull(extractedVerificationCardSets).stream()
				.sorted(Comparator.comparing(ExtractedVerificationCardSet::verificationCardSetId))
				.collect(toImmutableList());

		checkArgument(hashElectionEventContext.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
				"The hash of the election event context must be of size l_HB64. [size: %s, l_HB64: %s]", hashElectionEventContext.length(),
				BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		validateBase64Encoded(hashElectionEventContext);

		checkArgument(!extractedVerificationCardSets.isEmpty(), "The list of extracted verification card sets must not be empty.");
		checkArgument(hasNoDuplicates(
						extractedVerificationCardSets.stream().map(ExtractedVerificationCardSet::verificationCardSetId).collect(toImmutableList())),
				"The verification card set ids must be unique.");
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(hashElectionEventContext),
				encryptionGroup,
				HashableString.from(electionEventId),
				HashableList.from(extractedVerificationCardSets));
	}

}
