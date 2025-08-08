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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixonline;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

/**
 * Regroups the output values produced by the GetMixnetInitialCiphertexts algorithm.
 *
 * <ul>
 *     <li>hvc<sub>j</sub>, the CCM<sub>j</sub> hash of the encrypted, confirmed votes. Not null and a valid Base64 encoded String of size {@value ch.post.it.evoting.evotinglibraries.domain.common.Constants#BASE64_ENCODED_HASH_OUTPUT_LENGTH}.</li>
 *     <li>c<sub>init,j</sub>, the mix net initial ciphertexts. Not null.</li>
 * </ul>
 */
public record GetMixnetInitialCiphertextsOutput(String encryptedConfirmedVotesHash,
												GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> mixnetInitialCiphertexts) {

	public GetMixnetInitialCiphertextsOutput {
		checkNotNull(encryptedConfirmedVotesHash);
		checkArgument(encryptedConfirmedVotesHash.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
				"The hash of the encrypted, confirmed votes must be of size %s. [size: %s]", BASE64_ENCODED_HASH_OUTPUT_LENGTH,
				encryptedConfirmedVotesHash.length());
		validateBase64Encoded(encryptedConfirmedVotesHash);
		checkNotNull(mixnetInitialCiphertexts);
	}
}
