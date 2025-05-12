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
package ch.post.it.evoting.evotinglibraries.domain.returncodes;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;

public record SetupComponentVerificationData(
		String verificationCardId,
		ElGamalMultiRecipientPublicKey verificationCardPublicKey,
		ElGamalMultiRecipientCiphertext encryptedHashedSquaredPartialChoiceReturnCodes,
		ElGamalMultiRecipientCiphertext encryptedHashedSquaredConfirmationKey
) implements HashableList {

	/**
	 * Encapsulates the setup component's output when precomputing return codes (both choice return codes and vote cast return codes) in the setup 
     * phase - namely in the algorithm GenVerDat.
	 *
	 * @param verificationCardId                             the verification card identifier.
	 * @param verificationCardPublicKey                      the verification card public key.
	 * @param encryptedHashedSquaredPartialChoiceReturnCodes the encrypted hashed squared partial choice return codes.
	 * @param encryptedHashedSquaredConfirmationKey          the encrypted hashed squared confirmation key.
	 */
	public SetupComponentVerificationData {

		validateUUID(verificationCardId);
		checkNotNull(encryptedHashedSquaredConfirmationKey);
		checkNotNull(encryptedHashedSquaredPartialChoiceReturnCodes);
		checkNotNull(verificationCardPublicKey);

		checkArgument(encryptedHashedSquaredConfirmationKey.getGroup().equals(encryptedHashedSquaredPartialChoiceReturnCodes.getGroup()),
				"The encrypted hashed squared confirmation key and the encrypted hashed squared Partial Choice Return Codes must have the same group.");
		checkArgument(encryptedHashedSquaredConfirmationKey.getGroup().equals(verificationCardPublicKey.getGroup()),
				"The encrypted hashed squared confirmation key and the verification card public key must have the same group.");
		checkArgument(encryptedHashedSquaredConfirmationKey.size() == 1, "The encrypted hashed squared confirmation key must be of size 1.");
		checkArgument(verificationCardPublicKey.size() == 1, "The verification card public key must be of size 1.");
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(verificationCardId),
				verificationCardPublicKey,
				encryptedHashedSquaredPartialChoiceReturnCodes,
				encryptedHashedSquaredConfirmationKey);
	}

}
