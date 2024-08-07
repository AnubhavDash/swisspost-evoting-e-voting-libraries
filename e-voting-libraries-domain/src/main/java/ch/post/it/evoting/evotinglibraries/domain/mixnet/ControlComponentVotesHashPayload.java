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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;

@JsonPropertyOrder({ "electionEventId", "ballotBoxId", "nodeId", "encryptedConfirmedVotesHash", "signature" })
public class ControlComponentVotesHashPayload implements SignedPayload {

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final String ballotBoxId;

	@JsonProperty
	private final int nodeId;

	@JsonProperty
	private final String encryptedConfirmedVotesHash;

	@JsonProperty
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public ControlComponentVotesHashPayload(

			@JsonProperty(value = "electionEventId")
			final String electionEventId,

			@JsonProperty(value = "ballotBoxId")
			final String ballotBoxId,

			@JsonProperty(value = "nodeId")
			final int nodeId,

			@JsonProperty(value = "encryptedConfirmedVotesHash")
			final String encryptedConfirmedVotesHash,

			@JsonProperty(value = "signature")
			final CryptoPrimitivesSignature signature) {

		this(electionEventId, ballotBoxId, nodeId, encryptedConfirmedVotesHash);
		this.signature = checkNotNull(signature);
	}

	public ControlComponentVotesHashPayload(final String electionEventId, final String ballotBoxId, final int nodeId,
			final String encryptedConfirmedVotesHash) {
		this.electionEventId = validateUUID(electionEventId);
		this.ballotBoxId = validateUUID(ballotBoxId);
		this.nodeId = nodeId;
		this.encryptedConfirmedVotesHash = checkNotNull(encryptedConfirmedVotesHash);
		checkArgument(encryptedConfirmedVotesHash.length() == BASE64_ENCODED_HASH_OUTPUT_LENGTH,
				"The hash of the encrypted, confirmed votes must be of size %s. [size: %s]", BASE64_ENCODED_HASH_OUTPUT_LENGTH,
				encryptedConfirmedVotesHash.length());
		validateBase64Encoded(encryptedConfirmedVotesHash);

		checkArgument(ControlComponentConstants.NODE_IDS.contains(this.nodeId),
				"The node id must be part of the known node ids. [nodeId: %s]", nodeId);
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public int getNodeId() {
		return nodeId;
	}

	public String getEncryptedConfirmedVotesHash() {
		return encryptedConfirmedVotesHash;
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
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(electionEventId),
				HashableString.from(ballotBoxId),
				HashableBigInteger.from(BigInteger.valueOf(nodeId)),
				HashableString.from(encryptedConfirmedVotesHash));
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ControlComponentVotesHashPayload that = (ControlComponentVotesHashPayload) o;
		return electionEventId.equals(that.electionEventId) &&
				ballotBoxId.equals(that.ballotBoxId) &&
				nodeId == that.nodeId &&
				encryptedConfirmedVotesHash.equals(that.encryptedConfirmedVotesHash) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(electionEventId, ballotBoxId, nodeId, encryptedConfirmedVotesHash, signature);
	}
}
