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
package ch.post.it.evoting.evotinglibraries.domain.returncodes;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashableList.toHashableList;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;

@JsonPropertyOrder({ "electionEventId", "verificationCardSetId", "partialChoiceReturnCodesAllowList", "chunkId", "encryptionGroup",
		"setupComponentVerificationData", "signature" })
@JsonDeserialize(using = SetupComponentVerificationDataPayloadDeserializer.class)
public class SetupComponentVerificationDataPayload implements SignedPayload {

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final String verificationCardSetId;

	@JsonProperty
	private final ImmutableList<String> partialChoiceReturnCodesAllowList;

	@JsonProperty
	private final int chunkId;

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final ImmutableList<SetupComponentVerificationData> setupComponentVerificationData;

	@JsonProperty
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public SetupComponentVerificationDataPayload(

			@JsonProperty("electionEventId")
			final String electionEventId,

			@JsonProperty("verificationCardSetId")
			final String verificationCardSetId,

			@JsonProperty("partialChoiceReturnCodesAllowList")
			final ImmutableList<String> partialChoiceReturnCodesAllowList,

			@JsonProperty("chunkId")
			final int chunkId,

			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,

			@JsonProperty("setupComponentVerificationData")
			final ImmutableList<SetupComponentVerificationData> setupComponentVerificationData,

			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this(electionEventId, verificationCardSetId, partialChoiceReturnCodesAllowList, chunkId, encryptionGroup,
				setupComponentVerificationData);
		this.signature = checkNotNull(signature);
	}

	public SetupComponentVerificationDataPayload(final String electionEventId, final String verificationCardSetId,
			final ImmutableList<String> partialChoiceReturnCodesAllowList, final int chunkId, final GqGroup encryptionGroup,
			final ImmutableList<SetupComponentVerificationData> setupComponentVerificationData) {

		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.partialChoiceReturnCodesAllowList = checkNotNull(partialChoiceReturnCodesAllowList);
		this.chunkId = chunkId;
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.setupComponentVerificationData = checkNotNull(setupComponentVerificationData);

		checkNotNull(this.partialChoiceReturnCodesAllowList);

		checkArgument(!this.partialChoiceReturnCodesAllowList.isEmpty(), "The partial Choice Return Codes Allow List must not be empty.");
		checkArgument(this.partialChoiceReturnCodesAllowList.stream().noneMatch(String::isBlank),
				"The partial Choice Return Codes Allow List must not contain empty or whitespace strings.");
		// The partial Choice Return Codes Allow List must only contain Base64 strings.
		this.partialChoiceReturnCodesAllowList.forEach(BaseEncodingFactory.createBase64()::base64Decode);

		checkArgument(!this.setupComponentVerificationData.isEmpty(), "The setup component verification data must not be empty.");

		checkArgument(allEqual(this.setupComponentVerificationData.stream().map(SetupComponentVerificationData::verificationCardPublicKey),
				ElGamalMultiRecipientPublicKey::getGroup), "All setup verification data must have the same group.");
		checkArgument(this.encryptionGroup.equals(this.setupComponentVerificationData.get(0).verificationCardPublicKey().getGroup()),
				"The groups of the setup component verification data must be equal to the encryption group.");

		checkArgument(allEqual(this.setupComponentVerificationData.stream()
						.map(SetupComponentVerificationData::encryptedHashedSquaredPartialChoiceReturnCodes)
						.map(ElGamalMultiRecipientCiphertext::getPhis), GroupVector::size),
				"All encrypted hashed squared Partial Choice Return Codes must have the same size.");

		checkArgument(hasNoDuplicates(this.setupComponentVerificationData.stream()
				.map(SetupComponentVerificationData::verificationCardId)
				.collect(toImmutableList())), "The verification card IDs must all be distinct.");
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public ImmutableList<String> getPartialChoiceReturnCodesAllowList() {
		return partialChoiceReturnCodesAllowList;
	}

	public int getChunkId() {
		return chunkId;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public ImmutableList<SetupComponentVerificationData> getSetupComponentVerificationData() {
		return setupComponentVerificationData;
	}

	public CryptoPrimitivesSignature getSignature() {
		return signature;
	}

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
		final SetupComponentVerificationDataPayload that = (SetupComponentVerificationDataPayload) o;
		return chunkId == that.chunkId &&
				electionEventId.equals(that.electionEventId) &&
				verificationCardSetId.equals(that.verificationCardSetId) &&
				partialChoiceReturnCodesAllowList.equals(that.partialChoiceReturnCodesAllowList) &&
				encryptionGroup.equals(that.encryptionGroup) &&
				setupComponentVerificationData.equals(that.setupComponentVerificationData) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, verificationCardSetId, partialChoiceReturnCodesAllowList, chunkId, encryptionGroup,
				setupComponentVerificationData, signature);
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		final HashableList hashableAllowList = partialChoiceReturnCodesAllowList.stream()
				.map(HashableString::from)
				.collect(toHashableList());

		return ImmutableList.of(
				HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId),
				hashableAllowList,
				HashableBigInteger.from(BigInteger.valueOf(chunkId)),
				encryptionGroup,
				HashableList.from(setupComponentVerificationData));
	}
}
