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
package ch.post.it.evoting.evotinglibraries.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashableList.toHashableList;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.Validations;

@JsonDeserialize(using = SetupComponentTallyDataPayloadDeserializer.class)
@JsonPropertyOrder({ "encryptionGroup", "electionEventId", "verificationCardSetId", "verificationCardIds", "ballotBoxDefaultTitle",
		"verificationCardPublicKeys", "signature" })
public class SetupComponentTallyDataPayload implements SignedPayload {

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final String verificationCardSetId;

	@JsonProperty
	private final ImmutableList<String> verificationCardIds;

	@JsonProperty
	private final String ballotBoxDefaultTitle;

	@JsonProperty
	private final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> verificationCardPublicKeys;

	@JsonProperty
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public SetupComponentTallyDataPayload(
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,

			@JsonProperty("electionEventId")
			final String electionEventId,

			@JsonProperty("verificationCardSetId")
			final String verificationCardSetId,

			@JsonProperty("verificationCardIds")
			final ImmutableList<String> verificationCardIds,

			@JsonProperty("ballotBoxDefaultTitle")
			final String ballotBoxDefaultTitle,

			@JsonProperty("verificationCardPublicKeys")
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> verificationCardPublicKeys,

			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this(encryptionGroup, electionEventId, verificationCardSetId, verificationCardIds, ballotBoxDefaultTitle, verificationCardPublicKeys);
		this.signature = checkNotNull(signature);
	}

	public SetupComponentTallyDataPayload(
			final GqGroup encryptionGroup,
			final String electionEventId,
			final String verificationCardSetId,
			final ImmutableList<String> verificationCardIds,
			final String ballotBoxDefaultTitle,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> verificationCardPublicKeys) {

		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);

		this.verificationCardIds = checkNotNull(verificationCardIds);
		checkArgument(!this.verificationCardIds.isEmpty(), "The verification card ids list must be non-empty.");
		this.verificationCardIds.forEach(Validations::validateUUID);
		checkArgument(hasNoDuplicates(this.verificationCardIds), "The verification card ids list must not contain any duplicated id.");

		this.ballotBoxDefaultTitle = checkNotNull(ballotBoxDefaultTitle);
		checkArgument(!this.ballotBoxDefaultTitle.isBlank(), "The ballot box default title must not be blank.");

		this.verificationCardPublicKeys = checkNotNull(verificationCardPublicKeys);
		checkArgument(!this.verificationCardPublicKeys.isEmpty(), "The verification card public keys list must be non-empty.");
		checkArgument(allEqual(verificationCardPublicKeys.stream(), ElGamalMultiRecipientPublicKey::getGroup),
				"All verification card public keys should have the same group.");
		checkArgument(this.verificationCardPublicKeys.getFirst().getGroup().equals(this.encryptionGroup),
				"The encryption group must be the same as the group of the verification card public keys");
		checkArgument(this.verificationCardPublicKeys.getElementSize() == 1,
				"The size of the verification card public keys must be 1.");

		checkArgument(this.verificationCardIds.size() == this.verificationCardPublicKeys.size(),
				"The verification card ids list size must be equal to the verification card public keys list size.");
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

	public ImmutableList<String> getVerificationCardIds() {
		return verificationCardIds;
	}

	public String getBallotBoxDefaultTitle() {
		return ballotBoxDefaultTitle;
	}

	public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getVerificationCardPublicKeys() {
		return verificationCardPublicKeys;
	}

	@Override
	public CryptoPrimitivesSignature getSignature() {
		return signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final SetupComponentTallyDataPayload that = (SetupComponentTallyDataPayload) o;
		return Objects.equals(encryptionGroup, that.encryptionGroup) &&
				Objects.equals(electionEventId, that.electionEventId) &&
				Objects.equals(verificationCardSetId, that.verificationCardSetId) &&
				Objects.equals(verificationCardIds, that.verificationCardIds) &&
				Objects.equals(ballotBoxDefaultTitle, that.ballotBoxDefaultTitle) &&
				Objects.equals(verificationCardPublicKeys, that.verificationCardPublicKeys) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, electionEventId, verificationCardSetId, verificationCardIds, ballotBoxDefaultTitle,
				verificationCardPublicKeys, signature);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				encryptionGroup,
				HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId),
				verificationCardIds.stream().map(HashableString::from).collect(toHashableList()),
				HashableString.from(ballotBoxDefaultTitle),
				verificationCardPublicKeys
		);
	}
}
