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

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;

/**
 * @param verificationCardId                 vc<sub>id</sub>, the verification card id. Must be non-null and a valid UUID.
 * @param verificationCardSetId              vcs, the verification card id. Must be non-null and a valid UUID.
 * @param encryptedVote                      E1, the encrypted vote. Must be non-null.
 * @param hashedLongVoteCastReturnCodeShares (hlVCC<sub>id,1</sub>, hlVCC<sub>id,2</sub>, hlVCC<sub>id,3</sub>, hlVCC<sub>id,4</sub>), the CCR's
 *                                           hashed long Vote Cast Return Code shares. Empty if the vote has not been confirmed. Must be non-null.
 */
public record ExtractedVerificationCard(String verificationCardId,
										String verificationCardSetId,
										ElGamalMultiRecipientCiphertext encryptedVote,
										ImmutableList<String> hashedLongVoteCastReturnCodeShares) implements HashableList {

	public ExtractedVerificationCard {
		validateUUID(verificationCardId);
		validateUUID(verificationCardSetId);
		checkNotNull(encryptedVote);
		checkNotNull(hashedLongVoteCastReturnCodeShares);

		final int delta = encryptedVote.size();
		checkArgument(delta <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1,
				"The size of the encrypted vote must be smaller or equal to the maximum supported number of write-ins + 1. [delta: %s, delta_sup: %s]",
				delta, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);

		if (!hashedLongVoteCastReturnCodeShares.isEmpty()) {
			checkArgument(hashedLongVoteCastReturnCodeShares.size() == ControlComponentNode.ids().size(),
					"There must be exactly %s hashed Long Vote Cast Return Code shares.", ControlComponentNode.ids().size());
			hashedLongVoteCastReturnCodeShares.forEach(hlVCC -> {
				checkArgument(hlVCC.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
						"The hashed long Vote Cast Return Code shares must be of size l_HB64. [size: %s, l_HB64: %s]", hlVCC.length(),
						BASE64_ENCODED_HASH_OUTPUT_LENGTH);
				validateBase64Encoded(hlVCC);
			});
		}
	}

	@JsonIgnore
	public boolean isConfirmed() {
		return !hashedLongVoteCastReturnCodeShares.isEmpty();
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(verificationCardId),
				HashableString.from(verificationCardSetId),
				encryptedVote,
				hashedLongVoteCastReturnCodeShares.stream()
						.map(HashableString::from)
						.collect(HashableList.toHashableList())
		);
	}
}
