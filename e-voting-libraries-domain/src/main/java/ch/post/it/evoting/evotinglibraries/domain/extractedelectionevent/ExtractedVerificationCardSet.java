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
package ch.post.it.evoting.evotinglibraries.domain.extractedelectionevent;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

/**
 * Represents an extracted verification card set.
 *
 * @param hashContext                       h, the hash context. Must be non-null and a valid Base64 encoded string of size l<sub>HB64</sub>.
 * @param verificationCardSetId             vcs, the verification card set id. Must be non-null and a valid UUID.
 * @param partialChoiceReturnCodesAllowList L<sub>pCC</sub>, the partial Choice Return Codes allow list. Must be non-null and not empty. Must contain
 *                                          valid Base64 encoded strings of size l<sub>HB64</sub>.
 * @param longVoteCastReturnCodesAllowList  L<sub>lVCC</sub>, the long Vote Cast Return Codes allow list. Must be non-null and not empty. Must contain
 *                                          valid Base64 encoded strings of size l<sub>HB64</sub>.
 */
public record ExtractedVerificationCardSet(String hashContext,
										   String verificationCardSetId,
										   ImmutableList<String> partialChoiceReturnCodesAllowList,
										   ImmutableList<String> longVoteCastReturnCodesAllowList) implements HashableList {

	public ExtractedVerificationCardSet {
		checkNotNull(hashContext);
		validateUUID(verificationCardSetId);
		checkNotNull(longVoteCastReturnCodesAllowList);
		checkNotNull(partialChoiceReturnCodesAllowList);

		checkArgument(hashContext.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
				"The hash of the context must be of size l_HB64. [size: %s, l_HB64: %s]", hashContext.length(), BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		validateBase64Encoded(hashContext);

		checkArgument(!partialChoiceReturnCodesAllowList.isEmpty(), "The partial Choice Return Codes allow list must not be empty.");
		partialChoiceReturnCodesAllowList.forEach(pCC -> {
			checkArgument(pCC.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
					"The partial Choice Return Code must be of size l_HB64. [size: %s, l_HB64: %s]", pCC.length(),
					BASE64_ENCODED_HASH_OUTPUT_LENGTH);
			validateBase64Encoded(pCC);
		});

		checkArgument(!longVoteCastReturnCodesAllowList.isEmpty(), "The long Vote Cast Return Codes allow list must not be empty.");
		longVoteCastReturnCodesAllowList.forEach(lVCC -> {
			checkArgument(lVCC.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
					"The long Vote Cast Return Code must be of size l_HB64. [size: %s, l_HB64: %s]", lVCC.length(),
					BASE64_ENCODED_HASH_OUTPUT_LENGTH);
			validateBase64Encoded(lVCC);
		});

		checkArgument(partialChoiceReturnCodesAllowList.size() % longVoteCastReturnCodesAllowList.size() == 0,
				"The partial Choice Return Codes allow list size must be a multiple of the long Vote Cast Return Codes allow list size. [n*N_E: %s, N_E: %s]",
				partialChoiceReturnCodesAllowList.size(), longVoteCastReturnCodesAllowList.size());

		partialChoiceReturnCodesAllowList = partialChoiceReturnCodesAllowList.stream()
				.sorted()
				.collect(toImmutableList());

		longVoteCastReturnCodesAllowList = longVoteCastReturnCodesAllowList.stream()
				.sorted()
				.collect(toImmutableList());
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(hashContext),
				HashableString.from(verificationCardSetId),
				partialChoiceReturnCodesAllowList.stream()
						.map(HashableString::from)
						.collect(HashableList.toHashableList()),
				longVoteCastReturnCodesAllowList.stream()
						.map(HashableString::from)
						.collect(HashableList.toHashableList())
		);
	}

}
