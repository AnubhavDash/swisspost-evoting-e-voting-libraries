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
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Regroups the context needed by the ConfirmVoteAgreement algorithm.
 *
 * <ul>
 *     <li>ee, the election event id. Not null and a valid UUID.</li>
 *     <li>vcs, the verification card set id. Not null and a valid UUID.</li>
 *     <li>vc<sub>id</sub>, the verification card id. Not null and a valid UUID.</li>
 *     <li>L<sub>lVCC</sub>, The long Vote Cast Return Codes allow list. Not null.</li>
 * </ul>
 */
public class ConfirmVoteAgreementContext {

	private final String electionEventId;
	private final String verificationCardSetId;
	private final String verificationCardId;
	private final ImmutableList<String> longVoteCastReturnCodesAllowList;

	private ConfirmVoteAgreementContext(final String electionEventId, final String verificationCardSetId, final String verificationCardId,
			final ImmutableList<String> longVoteCastReturnCodesAllowList) {
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
		this.verificationCardId = verificationCardId;
		this.longVoteCastReturnCodesAllowList = longVoteCastReturnCodesAllowList;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public String getVerificationCardId() {
		return verificationCardId;
	}

	public ImmutableList<String> getLongVoteCastReturnCodesAllowList() {
		return longVoteCastReturnCodesAllowList;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ConfirmVoteAgreementContext that = (ConfirmVoteAgreementContext) o;
		return Objects.equals(electionEventId, that.electionEventId) && Objects.equals(verificationCardSetId, that.verificationCardSetId)
				&& Objects.equals(verificationCardId, that.verificationCardId) && Objects.equals(longVoteCastReturnCodesAllowList,
				that.longVoteCastReturnCodesAllowList);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, verificationCardSetId, verificationCardId, longVoteCastReturnCodesAllowList);
	}

	public static class Builder {

		private String electionEventId;
		private String verificationCardSetId;
		private String verificationCardId;
		private ImmutableList<String> longVoteCastReturnCodesAllowList;

		public Builder setElectionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setVerificationCardSetId(final String verificationCardSetId) {
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		public Builder setVerificationCardId(final String verificationCardId) {
			this.verificationCardId = verificationCardId;
			return this;
		}

		public Builder setLongVoteCastReturnCodesAllowList(final ImmutableList<String> longVoteCastReturnCodesAllowList) {
			this.longVoteCastReturnCodesAllowList = longVoteCastReturnCodesAllowList;
			return this;
		}

		public ConfirmVoteAgreementContext build() {
			validateUUID(electionEventId);
			validateUUID(verificationCardSetId);
			validateUUID(verificationCardId);
			checkNotNull(longVoteCastReturnCodesAllowList);

			checkArgument(!longVoteCastReturnCodesAllowList.isEmpty(),
					"The long Vote Cast Return Codes allow list must have at least one element.");
			checkArgument(longVoteCastReturnCodesAllowList.stream().allMatch(lVCC -> lVCC.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH),
					"The length of the long Vote Cast Return Codes allow list elements must be equal to l_HB64. [l_HB64: %s]",
					BASE64_ENCODED_HASH_OUTPUT_LENGTH);
			longVoteCastReturnCodesAllowList.forEach(Validations::validateBase64Encoded);

			return new ConfirmVoteAgreementContext(electionEventId, verificationCardSetId, verificationCardId, longVoteCastReturnCodesAllowList);
		}
	}
}
