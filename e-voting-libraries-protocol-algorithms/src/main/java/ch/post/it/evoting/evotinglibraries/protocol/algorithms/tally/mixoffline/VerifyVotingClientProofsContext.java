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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;

/**
 * Regroups the context values needed by the VerifyVotingClientProofs algorithm.
 *
 * <ul>
 *     <li>(p, q, g), the encryption group. Not null.</li>
 *     <li>ee, the election event id. Not null and a valid UUID.</li>
 *     <li>vcs, the verification card set id. Not null and a valid UUID.</li>
 *     <li>pTable, the primes mapping table of size n. Not null.</li>
 *     <li>N<sub>E</sub>, the number of eligible voters for this verification card set. Strictly positive.</li>
 *     <li>&Lambda; = (&psi;, DoI, pg, ag), the electoral model context. Not null.</li>
 *     <li>EL<sub>pk</sub>, the election public key. Not null.</li>
 *     <li>pk<sub>CCR</sub>, the Choice Return Codes encryption public key. Not null.</li>
 * </ul>
 */
public class VerifyVotingClientProofsContext {

	private final GqGroup encryptionGroup;
	private final String electionEventId;
	private final String verificationCardSetId;
	private final PrimesMappingTable primesMappingTable;
	private final int numberOfEligibleVoters;
	private final ElectoralModelContext electoralModelContext;
	private final ElGamalMultiRecipientPublicKey electionPublicKey;
	private final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;

	private VerifyVotingClientProofsContext(final GqGroup encryptionGroup, final String electionEventId, final String verificationCardSetId,
			final PrimesMappingTable primesMappingTable, final int numberOfEligibleVoters, final ElectoralModelContext electoralModelContext,
			final ElGamalMultiRecipientPublicKey electionPublicKey, final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey) {
		this.encryptionGroup = encryptionGroup;
		this.electionEventId = electionEventId;
		this.verificationCardSetId = verificationCardSetId;
		this.primesMappingTable = primesMappingTable;
		this.numberOfEligibleVoters = numberOfEligibleVoters;
		this.electoralModelContext = electoralModelContext;
		this.electionPublicKey = electionPublicKey;
		this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public PrimesMappingTable getPrimesMappingTable() {
		return primesMappingTable;
	}

	public int getNumberOfEligibleVoters() {
		return numberOfEligibleVoters;
	}

	public ElectoralModelContext getElectoralModelContext() {
		return electoralModelContext;
	}

	public ElGamalMultiRecipientPublicKey getElectionPublicKey() {
		return electionPublicKey;
	}

	public ElGamalMultiRecipientPublicKey getChoiceReturnCodesEncryptionPublicKey() {
		return choiceReturnCodesEncryptionPublicKey;
	}

	public static class Builder {

		private GqGroup encryptionGroup;
		private String electionEventId;
		private String verificationCardSetId;
		private PrimesMappingTable primesMappingTable;
		private int numberOfEligibleVoters;
		private ElectoralModelContext electoralModelContext;
		private ElGamalMultiRecipientPublicKey electionPublicKey;
		private ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;

		public Builder setEncryptionGroup(final GqGroup encryptionGroup) {
			this.encryptionGroup = encryptionGroup;
			return this;
		}

		public Builder setElectionEventId(final String electionEventId) {
			this.electionEventId = electionEventId;
			return this;
		}

		public Builder setVerificationCardSetId(final String verificationCardSetId) {
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		public Builder setPrimesMappingTable(final PrimesMappingTable primesMappingTable) {
			this.primesMappingTable = primesMappingTable;
			return this;
		}

		public Builder setNumberOfEligibleVoters(final int numberOfEligibleVoters) {
			this.numberOfEligibleVoters = numberOfEligibleVoters;
			return this;
		}

		public Builder setElectoralModelContext(final ElectoralModelContext electoralModelContext) {
			this.electoralModelContext = electoralModelContext;
			return this;
		}

		public Builder setElectionPublicKey(final ElGamalMultiRecipientPublicKey electionPublicKey) {
			this.electionPublicKey = electionPublicKey;
			return this;
		}

		public Builder setChoiceReturnCodesEncryptionPublicKey(final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey) {
			this.choiceReturnCodesEncryptionPublicKey = choiceReturnCodesEncryptionPublicKey;
			return this;
		}

		public VerifyVotingClientProofsContext build() {
			checkNotNull(encryptionGroup);
			validateUUID(electionEventId);
			validateUUID(verificationCardSetId);
			checkNotNull(primesMappingTable);
			checkArgument(numberOfEligibleVoters > 0, "The number of eligible voters must be strictly positive.");
			checkNotNull(electoralModelContext);
			checkNotNull(electionPublicKey);
			checkNotNull(choiceReturnCodesEncryptionPublicKey);

			// Cross-group checks.
			checkArgument(encryptionGroup.equals(primesMappingTable.getEncryptionGroup()),
					"The primes mapping table's entries must belong to the encryption group. [encryptionGroup: %s]", encryptionGroup);
			checkArgument(encryptionGroup.equals(electionPublicKey.getGroup()),
					"The election public key must belong to the encryption group. [encryptionGroup: %s]", encryptionGroup);
			checkArgument(encryptionGroup.equals(choiceReturnCodesEncryptionPublicKey.getGroup()),
					"The Choice Return Codes encryption public key must belong to the encryption group. [encryptionGroup: %s]", encryptionGroup);

			// Size checks.
			final int psi_max = choiceReturnCodesEncryptionPublicKey.size();
			final int delta_max = electionPublicKey.size();
			checkArgument(psi_max > 0, "The Choice Return Codes encryption public key must not be empty.");
			checkArgument(delta_max > 0, "The election public key must not be empty.");
			checkArgument(delta_max - 1 <= psi_max, "delta_max - 1 should be smaller or equal to psi_max. [delta_max: %s, psi_max: %s]", delta_max,
					psi_max);

			return new VerifyVotingClientProofsContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
					numberOfEligibleVoters, electoralModelContext, electionPublicKey, choiceReturnCodesEncryptionPublicKey);
		}
	}

}
