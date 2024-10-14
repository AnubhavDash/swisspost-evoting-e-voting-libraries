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

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.google.common.base.Preconditions;
import com.google.common.collect.Streams;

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

	private final List<String> confirmedVerificationCardIds;
	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedConfirmedVotes;
	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedVotes;
	private final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPartialChoiceReturnCodes;
	private final List<ExponentiationProof> exponentiationProofs;
	private final List<PlaintextEqualityProof> plaintextEqualityProofs;
	private final Map<String, ElGamalMultiRecipientPublicKey> verificationCardPublicKeys;

	public VerifyVotingClientProofsInput(final List<EncryptedVerifiableVote> encryptedVerifiableVotes,
			final Map<String, ElGamalMultiRecipientPublicKey> verificationCardPublicKeys) {
		// Input null checks.
		checkNotNull(encryptedVerifiableVotes);
		final List<EncryptedVerifiableVote> encryptedVerifiableVotesCopy = encryptedVerifiableVotes.stream()
				.map(Preconditions::checkNotNull)
				.toList();
		checkArgument(!encryptedVerifiableVotesCopy.isEmpty(), "The list of encrypted verifiable votes must not be empty.");
		checkNotNull(verificationCardPublicKeys);
		verificationCardPublicKeys.forEach(Preconditions::checkNotNull);

		final List<String> confirmedVerificationCardIdsCopy = encryptedVerifiableVotesCopy.stream()
				.map(encryptedVerifiableVote -> encryptedVerifiableVote.contextIds().verificationCardId())
				.toList();
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedConfirmedVotesCopy = encryptedVerifiableVotesCopy.stream()
				.map(EncryptedVerifiableVote::encryptedVote)
				.collect(GroupVector.toGroupVector());
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> exponentiatedEncryptedVotesCopy = encryptedVerifiableVotesCopy.stream()
				.map(EncryptedVerifiableVote::exponentiatedEncryptedVote)
				.collect(GroupVector.toGroupVector());
		final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> encryptedPartialChoiceReturnCodesCopy = encryptedVerifiableVotesCopy.stream()
				.map(EncryptedVerifiableVote::encryptedPartialChoiceReturnCodes)
				.collect(GroupVector.toGroupVector());
		final List<ExponentiationProof> exponentiationProofsCopy = encryptedVerifiableVotesCopy.stream()
				.map(EncryptedVerifiableVote::exponentiationProof)
				.toList();
		final List<PlaintextEqualityProof> plaintextEqualityProofsCopy = encryptedVerifiableVotesCopy.stream()
				.map(EncryptedVerifiableVote::plaintextEqualityProof)
				.toList();
		final Map<String, ElGamalMultiRecipientPublicKey> verificationCardPublicKeysCopy = Map.copyOf(verificationCardPublicKeys);

		// Input empty checks.
		checkArgument(!confirmedVerificationCardIdsCopy.isEmpty(), "The list of confirmed verification card IDs must not be empty.");
		checkArgument(!encryptedConfirmedVotesCopy.isEmpty(), "The list of encrypted, confirmed votes must not be empty.");
		checkArgument(!exponentiatedEncryptedVotesCopy.isEmpty(), "The list of exponentiated, encrypted, confirmed votes must not be empty.");
		checkArgument(!encryptedPartialChoiceReturnCodesCopy.isEmpty(), "The list of encrypted, partial Choice Return Codes must not be empty.");
		checkArgument(!exponentiationProofsCopy.isEmpty(), "The list of plaintext equality proofs must not be empty.");
		checkArgument(!plaintextEqualityProofsCopy.isEmpty(), "The list of plaintext equality proofs must not be empty.");
		checkArgument(verificationCardPublicKeysCopy.size() > 0, "The map of verification card public keys must not be empty.");

		// Input ID checks.
		confirmedVerificationCardIdsCopy.forEach(Validations::validateUUID);
		verificationCardPublicKeysCopy.keySet().forEach(Validations::validateUUID);
		final String electionEventId = encryptedVerifiableVotesCopy.get(0).contextIds().electionEventId();
		checkArgument(allEqual(encryptedVerifiableVotesCopy.stream().map(EncryptedVerifiableVote::contextIds).map(ContextIds::electionEventId),
				e -> e.equals(electionEventId)), "All encrypted verifiable votes should be part of the same election.");

		// Input size checks.
		final List<Integer> inputsSize = Arrays.asList(confirmedVerificationCardIdsCopy.size(), encryptedConfirmedVotesCopy.size(),
				exponentiatedEncryptedVotesCopy.size(), encryptedPartialChoiceReturnCodesCopy.size(), exponentiationProofsCopy.size(),
				plaintextEqualityProofsCopy.size());
		checkArgument(allEqual(inputsSize.stream(), Function.identity()), "All control component's lists must be the same size. [N_C: %s]",
				inputsSize.get(0));
		exponentiatedEncryptedVotesCopy.forEach(
				exp -> checkArgument(exp.size() == 1, "The size of each exponentiated, encrypted, confirmed vote should be 1."));
		checkArgument(encryptedConfirmedVotesCopy.get(0).size() > 0, "delta should be strictly greater than 0. [delta: %s]",
				encryptedConfirmedVotesCopy.getElementSize() > 0);

		// Input GqGroup checks.
		final GqGroup gqGroup = encryptedConfirmedVotesCopy.get(0).getGroup();

		checkArgument(allEqual(Streams.concat(
						encryptedConfirmedVotesCopy.stream(),
						exponentiatedEncryptedVotesCopy.stream(),
						encryptedPartialChoiceReturnCodesCopy.stream(),
						exponentiationProofsCopy.stream(),
						plaintextEqualityProofsCopy.stream(),
						verificationCardPublicKeysCopy.values().stream()),
				elt -> gqGroup.hasSameOrderAs(elt.getGroup())), "All input must have the same group.");

		// Require.
		final int N_C = confirmedVerificationCardIdsCopy.size();
		final int N_E = verificationCardPublicKeysCopy.size();
		// At least one confirmed vote is present (N_C >= 1) because confirmedVerificationCardIds is not empty.
		checkArgument(N_E >= N_C, "N_E should be greater or equal to N_C. [N_E: %s, N_C: %s]", N_E, N_C);
		checkArgument(hasNoDuplicates(confirmedVerificationCardIdsCopy),
				"The list of confirmed verification card IDs must not contain any duplicates.");

		this.confirmedVerificationCardIds = confirmedVerificationCardIdsCopy;
		this.encryptedConfirmedVotes = encryptedConfirmedVotesCopy;
		this.exponentiatedEncryptedVotes = exponentiatedEncryptedVotesCopy;
		this.encryptedPartialChoiceReturnCodes = encryptedPartialChoiceReturnCodesCopy;
		this.exponentiationProofs = exponentiationProofsCopy;
		this.plaintextEqualityProofs = plaintextEqualityProofsCopy;
		this.verificationCardPublicKeys = verificationCardPublicKeysCopy;
	}

	public List<String> getConfirmedVerificationCardIds() {
		return confirmedVerificationCardIds.stream().toList();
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

	public List<ExponentiationProof> getExponentiationProofs() {
		return exponentiationProofs.stream().toList();
	}

	public List<PlaintextEqualityProof> getPlaintextEqualityProofs() {
		return plaintextEqualityProofs.stream().toList();
	}

	public Map<String, ElGamalMultiRecipientPublicKey> getVerificationCardPublicKeys() {
		return verificationCardPublicKeys;
	}
}
