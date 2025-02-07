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
package ch.post.it.evoting.evotinglibraries.domain.tally;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashableList.toHashableList;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;
import java.util.stream.IntStream;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.ActualVotingOptionsValidation;

@JsonPropertyOrder({ "encryptionGroup", "electionEventId", "ballotBoxId", "decryptedVotes", "decodedVotes", "decodedWriteIns",
		"signature" })
@JsonDeserialize(using = TallyComponentVotesPayloadDeserializer.class)
public class TallyComponentVotesPayload implements SignedPayload {

	private final GqGroup encryptionGroup;
	private final String electionEventId;
	private final String ballotBoxId;
	private final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> decryptedVotes;
	private final ImmutableList<ImmutableList<String>> decodedVotes;
	private final ImmutableList<ImmutableList<String>> decodedWriteIns;
	private CryptoPrimitivesSignature signature;

	public TallyComponentVotesPayload(
			final GqGroup encryptionGroup,
			final String electionEventId,
			final String ballotBoxId,
			final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> decryptedVotes,
			final ImmutableList<ImmutableList<String>> decodedVotes,
			final ImmutableList<ImmutableList<String>> decodedWriteIns,
			final CryptoPrimitivesSignature signature
	) {
		this(encryptionGroup, electionEventId, ballotBoxId, decryptedVotes, decodedVotes, decodedWriteIns);
		this.signature = checkNotNull(signature);
	}

	public TallyComponentVotesPayload(
			final GqGroup encryptionGroup,
			final String electionEventId,
			final String ballotBoxId,
			final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> decryptedVotes,
			final ImmutableList<ImmutableList<String>> decodedVotes,
			final ImmutableList<ImmutableList<String>> decodedWriteIns
	) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.electionEventId = validateUUID(electionEventId);
		this.ballotBoxId = validateUUID(ballotBoxId);
		this.decryptedVotes = checkNotNull(decryptedVotes);
		this.decodedVotes = checkNotNull(decodedVotes);

		checkArgument(decryptedVotes.size() == this.decodedVotes.size(), "There must be as many actual selected voting options as votes.");
		IntStream.range(0, decryptedVotes.size()).forEach(i -> checkArgument(
				decryptedVotes.getElementSize() == this.decodedVotes.get(i).size(),
				"There must be as many actual selected voting options as votes."));
		checkArgument(decryptedVotes.isEmpty() || decryptedVotes.getGroup().equals(encryptionGroup),
				"The encryption group of the votes is different from the encryption group.");

		this.decodedVotes.stream()
				.flatMap(ImmutableList::stream)
				.forEach(ActualVotingOptionsValidation::validate);

		this.decodedWriteIns = checkNotNull(decodedWriteIns);

		checkArgument(decryptedVotes.size() == this.decodedWriteIns.size(), "There must be as many write-in voting options as votes.");

		checkArgument(this.decodedWriteIns.stream()
						.allMatch(decodedWriteInVote -> decodedWriteInVote.size() <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS),
				"The number of write-in voting options must not exceed %s", MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS);
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> getDecryptedVotes() {
		return decryptedVotes;
	}

	public ImmutableList<ImmutableList<String>> getDecodedVotes() {
		return decodedVotes;
	}

	public ImmutableList<ImmutableList<String>> getDecodedWriteIns() {
		return decodedWriteIns;
	}

	@Override
	public CryptoPrimitivesSignature getSignature() {
		return signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesSignature signature) {
		this.signature = signature;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final TallyComponentVotesPayload that = (TallyComponentVotesPayload) o;
		return Objects.equals(encryptionGroup, that.encryptionGroup) &&
				Objects.equals(electionEventId, that.electionEventId) &&
				Objects.equals(ballotBoxId, that.ballotBoxId) &&
				Objects.equals(decryptedVotes, that.decryptedVotes) && Objects.equals(decodedVotes, that.decodedVotes) &&
				Objects.equals(decodedWriteIns, that.decodedWriteIns) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, electionEventId, ballotBoxId, decryptedVotes, decodedVotes, decodedWriteIns, signature);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				encryptionGroup,
				HashableString.from(electionEventId),
				HashableString.from(ballotBoxId),
				decryptedVotes.stream()
						.map(vote -> vote.stream()
								.map(PrimeGqElement::getValue)
								.map(HashableBigInteger::from)
								.collect(toHashableList()))
						.collect(toHashableList()),
				decodedVotes.stream()
						.map(votingOption -> votingOption.stream()
								.map(HashableString::from)
								.collect(toHashableList()))
						.collect(toHashableList()),
				decodedWriteIns.stream()
						.map(decodedWriteInVote -> decodedWriteInVote.stream()
								.map(HashableString::from)
								.collect(toHashableList()))
						.collect(toHashableList()));
	}
}
