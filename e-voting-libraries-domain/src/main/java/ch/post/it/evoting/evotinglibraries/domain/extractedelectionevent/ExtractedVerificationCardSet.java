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

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

/**
 * Represents an extracted verification card set.
 *
 * @param hashContext                      h, the hash context. Must be non-null and a valid Base64 encoded string of size l<sub>HB64</sub>.
 * @param verificationCardSetId            vcs, the verification card set id. Must be non-null and a valid UUID.
 * @param numberOfSelections               &psi;, the number of selections. Must be in range [1, &psi;<sub>sup</sub>].
 * @param numberOfWriteInsPlusOne          &delta;, the number of write-ins + 1. Must be in range [1, &delta;<sub>sup</sub>].
 * @param longVoteCastReturnCodesAllowList L<sub>lVCC</sub>, the long Vote Cast Return Codes allow list. Must be non-null and not empty. Must contain
 *                                         valid Base64 encoded strings of size l<sub>HB64</sub>.
 */
public record ExtractedVerificationCardSet(String hashContext,
										   String verificationCardSetId,
										   int numberOfSelections,
										   int numberOfWriteInsPlusOne,
										   ImmutableList<String> longVoteCastReturnCodesAllowList) implements HashableList {

	public ExtractedVerificationCardSet {
		checkNotNull(hashContext);
		validateUUID(verificationCardSetId);
		checkNotNull(longVoteCastReturnCodesAllowList);

		checkArgument(hashContext.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
				"The hash of the context must be of size l_HB64. [size: %s, l_HB64: %s]", hashContext.length(), BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		validateBase64Encoded(hashContext);

		checkArgument(numberOfSelections > 0, "The number of selections must be strictly positive. [psi: %s]", numberOfSelections);
		checkArgument(numberOfSelections <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS,
				"The number of selections must be smaller or equal to the maximum supported number of selections. [psi: %s, psi_sup: %s]",
				numberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);

		checkArgument(numberOfWriteInsPlusOne > 0, "The number of write-ins + 1 must be strictly positive. [delta: %s]", numberOfWriteInsPlusOne);
		checkArgument(numberOfWriteInsPlusOne <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1,
				"The number of write-ins + 1 must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				numberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);

		checkArgument(!longVoteCastReturnCodesAllowList.isEmpty(), "The long Vote Cast Return Codes allow list must not be empty.");
		longVoteCastReturnCodesAllowList.forEach(lVCC -> {
			checkArgument(lVCC.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
					"The long Vote Cast Return Code must be of size l_HB64. [size: %s, l_HB64: %s]", lVCC.length(),
					BASE64_ENCODED_HASH_OUTPUT_LENGTH);
			validateBase64Encoded(lVCC);
		});
	}

	@Override
	public ImmutableList<? extends Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(hashContext),
				HashableString.from(verificationCardSetId),
				HashableBigInteger.from(numberOfSelections),
				HashableBigInteger.from(numberOfWriteInsPlusOne),
				longVoteCastReturnCodesAllowList.stream()
						.map(HashableString::from)
						.collect(HashableList.toHashableList()));
	}

}
