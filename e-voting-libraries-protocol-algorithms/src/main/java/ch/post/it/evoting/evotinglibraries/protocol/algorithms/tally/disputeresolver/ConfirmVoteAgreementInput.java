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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.disputeresolver;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Regroups the input needed by the ConfirmVoteAgreement algorithm.
 *
 * <ul>
 *     <li>(hlVCC<sub>1,id</sub>, hlVCC<sub>2,id</sub>, hlVCC<sub>3,id</sub>, hlVCC<sub>4,id</sub>), the ordered list of CCR's hashed long Vote Cast Return Code shares. Not null.</li>
 * </ul>
 */
public record ConfirmVoteAgreementInput(ImmutableList<String> ccrHashedLongVoteCastReturnCodeShares) {

	public ConfirmVoteAgreementInput {
		checkNotNull(ccrHashedLongVoteCastReturnCodeShares);
		checkArgument(ccrHashedLongVoteCastReturnCodeShares.size() == ControlComponentNode.numberOfIds(),
				"There must be as many CCR's hashed long Vote Cast Return Code shares as node ids.");
		checkArgument(ccrHashedLongVoteCastReturnCodeShares.stream().allMatch(share -> share.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH),
				"The length of the CCR's hashed long Vote Cast Return Code shares elements must be equal to l_HB64. [l_HB64: %s]",
				BASE64_ENCODED_HASH_OUTPUT_LENGTH);
		ccrHashedLongVoteCastReturnCodeShares.forEach(Validations::validateBase64Encoded);
	}
}
