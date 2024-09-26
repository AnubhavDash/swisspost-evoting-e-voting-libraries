/*
 * (c) Copyright 2024 Swiss Post Ltd.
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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Map;
import java.util.function.Function;

import com.google.common.base.Preconditions;
import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.evotinglibraries.domain.common.ContextIds;
import ch.post.it.evoting.evotinglibraries.domain.common.EncryptedVerifiableVote;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

/**
 * Regroups the input values needed by the VerifyVotingClientProofs algorithm.
 *
 * <ul>
 *     <li>vc<sub>1</sub>, the control component’s list of confirmed verification card IDs. Not null.</li>
 *     <li>E1<sub>1</sub>, the control component’s list of  encrypted, confirmed votes. Not null.</li>
 *     <li>E&#771;1<sub>1</sub>, the control component’s list of exponentiated, encrypted, confirmed votes. Not null.</li>
 *     <li>E2<sub>1</sub>, the control component’s list of encrypted, partial Choice Return Codes. Not null.</li>
 *     <li>&pi;<sub>Exp, 1</sub>, the control component’s list of exponentiation proofs. Not null.</li>
 *     <li>&pi;<sub>EqEnc, 1</sub>, the control component’s list of plaintext equality proofs. Not null.</li>
 *     <li>KMap, the key-value map of the verification card public keys. Not null.</li>
 *
 * </ul>
 */
public class VerifyVotingClientProofsInput {

	private final ImmutableList<String> confirmedVerificationCardIds;
	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedConfirmedVotes;
	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedVotes;
	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPartialChoiceReturnCodes;
	private final ImmutableList<ExponentiationProof> exponentiationProofs;
	private final ImmutableList<PlaintextEqualityProof> plaintextEqualityProofs;
	private final Map<String, ElGamalMultiRecipientPublicKey> verificationCardPublicKeys;

	@SuppressWarnings("java:S1117")
	// To facilitate reading with the specifications, we deliberately use the same names for the local variables on which we perform checks.
	public VerifyVotingClientProofsInput(final ImmutableList<EncryptedVerifiableVote> encryptedVerifiableVotes,
			final Map<String, ElGamalMultiRecipientPublicKey> verificationCardPublicKeys) {
		checkNotNull(encryptedVerifiableVotes);
		checkArgument(!encryptedVerifiableVotes.isEmpty(), "The list of encrypted verifiable votes must not be empty.");
		checkNotNull(verificationCardPublicKeys);
		verificationCardPublicKeys.forEach(Preconditions::checkNotNull);

		final ImmutableList<String> confirmedVerificationCardIds = encryptedVerifiableVotes.stream()
				.map(encryptedVerifiableVote -> encryptedVerifiableVote.contextIds().verificationCardId())
				.collect(toImmutableList());
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedConfirmedVotesVector = encryptedVerifiableVotes.stream()
				.map(EncryptedVerifiableVote::encryptedVote)
				.collect(GroupVector.toGroupVector());
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedVotesVector = encryptedVerifiableVotes.stream()
				.map(EncryptedVerifiableVote::exponentiatedEncryptedVote)
				.collect(GroupVector.toGroupVector());
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPartialChoiceReturnCodesVector = encryptedVerifiableVotes.stream()
				.map(EncryptedVerifiableVote::encryptedPartialChoiceReturnCodes)
				.collect(GroupVector.toGroupVector());
		final ImmutableList<ExponentiationProof> exponentiationProofs = encryptedVerifiableVotes.stream()
				.map(EncryptedVerifiableVote::exponentiationProof)
				.collect(toImmutableList());
		final ImmutableList<PlaintextEqualityProof> plaintextEqualityProofs = encryptedVerifiableVotes.stream()
				.map(EncryptedVerifiableVote::plaintextEqualityProof)
				.collect(toImmutableList());
		final Map<String, ElGamalMultiRecipientPublicKey> verificationCardPublicKeysCopy = Map.copyOf(verificationCardPublicKeys);

		// Input empty checks.
		checkArgument(!confirmedVerificationCardIds.isEmpty(), "The list of confirmed verification card IDs must not be empty.");
		checkArgument(!encryptedConfirmedVotesVector.isEmpty(), "The list of encrypted, confirmed votes must not be empty.");
		checkArgument(!exponentiatedEncryptedVotesVector.isEmpty(), "The list of exponentiated, encrypted, confirmed votes must not be empty.");
		checkArgument(!encryptedPartialChoiceReturnCodesVector.isEmpty(), "The list of encrypted, partial Choice Return Codes must not be empty.");
		checkArgument(!exponentiationProofs.isEmpty(), "The list of plaintext equality proofs must not be empty.");
		checkArgument(!plaintextEqualityProofs.isEmpty(), "The list of plaintext equality proofs must not be empty.");
		checkArgument(!verificationCardPublicKeysCopy.isEmpty(), "The map of verification card public keys must not be empty.");

		// Input ID checks.
		confirmedVerificationCardIds.forEach(Validations::validateUUID);
		verificationCardPublicKeysCopy.keySet().forEach(Validations::validateUUID);
		final String electionEventId = encryptedVerifiableVotes.get(0).contextIds().electionEventId();
		checkArgument(allEqual(encryptedVerifiableVotes.stream().map(EncryptedVerifiableVote::contextIds).map(ContextIds::electionEventId),
				e -> e.equals(electionEventId)), "All encrypted verifiable votes should be part of the same election.");

		// Input size checks.
		final ImmutableList<Integer> inputsSize = ImmutableList.of(confirmedVerificationCardIds.size(), encryptedConfirmedVotesVector.size(),
				exponentiatedEncryptedVotesVector.size(), encryptedPartialChoiceReturnCodesVector.size(), exponentiationProofs.size(),
				plaintextEqualityProofs.size());
		checkArgument(allEqual(inputsSize.stream(), Function.identity()), "All control component's lists must be the same size. [N_C: %s]",
				inputsSize.get(0));
		exponentiatedEncryptedVotesVector.forEach(
				exp -> checkArgument(exp.size() == 1, "The size of each exponentiated, encrypted, confirmed vote should be 1."));
		checkArgument(encryptedConfirmedVotesVector.get(0).size() > 0, "delta should be strictly greater than 0. [delta: %s]",
				encryptedConfirmedVotesVector.getElementSize() > 0);

		// Input GqGroup checks.
		final GqGroup gqGroup = encryptedConfirmedVotesVector.get(0).getGroup();

		checkArgument(allEqual(Streams.concat(
						encryptedConfirmedVotesVector.stream(),
						exponentiatedEncryptedVotesVector.stream(),
						encryptedPartialChoiceReturnCodesVector.stream(),
						exponentiationProofs.stream(),
						plaintextEqualityProofs.stream(),
						verificationCardPublicKeysCopy.values().stream()),
				elt -> gqGroup.hasSameOrderAs(elt.getGroup())), "All input must have the same group.");

		// Require.
		final int N_C = confirmedVerificationCardIds.size();
		final int N_E = verificationCardPublicKeysCopy.size();
		// At least one confirmed vote is present (N_C >= 1) because confirmedVerificationCardIds is not empty.
		checkArgument(N_E >= N_C, "N_E should be greater or equal to N_C. [N_E: %s, N_C: %s]", N_E, N_C);
		checkArgument(hasNoDuplicates(confirmedVerificationCardIds),
				"The list of confirmed verification card IDs must not contain any duplicates.");

		this.confirmedVerificationCardIds = confirmedVerificationCardIds;
		this.encryptedConfirmedVotes = encryptedConfirmedVotesVector;
		this.exponentiatedEncryptedVotes = exponentiatedEncryptedVotesVector;
		this.encryptedPartialChoiceReturnCodes = encryptedPartialChoiceReturnCodesVector;
		this.exponentiationProofs = exponentiationProofs;
		this.plaintextEqualityProofs = plaintextEqualityProofs;
		this.verificationCardPublicKeys = verificationCardPublicKeysCopy;
	}

	public ImmutableList<String> getConfirmedVerificationCardIds() {
		return confirmedVerificationCardIds;
	}

	public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedConfirmedVotes() {
		return encryptedConfirmedVotes;
	}

	public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getExponentiatedEncryptedVotes() {
		return exponentiatedEncryptedVotes;
	}

	public GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> getEncryptedPartialChoiceReturnCodes() {
		return encryptedPartialChoiceReturnCodes;
	}

	public ImmutableList<ExponentiationProof> getExponentiationProofs() {
		return exponentiationProofs;
	}

	public ImmutableList<PlaintextEqualityProof> getPlaintextEqualityProofs() {
		return plaintextEqualityProofs;
	}

	public Map<String, ElGamalMultiRecipientPublicKey> getVerificationCardPublicKeys() {
		return verificationCardPublicKeys;
	}
}
