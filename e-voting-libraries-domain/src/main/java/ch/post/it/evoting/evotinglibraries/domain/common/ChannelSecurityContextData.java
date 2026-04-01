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
package ch.post.it.evoting.evotinglibraries.domain.common;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;

import java.math.BigInteger;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

/**
 * Centralizes the addition of the context data to each message - according to the section "Channel Security" in the system specification.
 */
public final class ChannelSecurityContextData {

	static final String NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE = "The node id must be part of the known node ids. [nodeId: %s]";

	private ChannelSecurityContextData() {
		// utility class
	}

	/**
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ElectionEventContextPayload.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	public static Hashable electionEventContext(final String electionEventId) {
		final String ee = validateUUID(electionEventId);

		return HashableList.of(
				HashableString.from("election event context"),
				HashableString.from(ee));
	}

	/**
	 * @param nodeId          j, the node id. Must be part of the known node ids.
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ControlComponentPublicKeysPayload.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentPublicKeys(final int nodeId, final String electionEventId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);

		return HashableList.of(
				HashableString.from("OnlineCC keys"),
				HashableBigInteger.from(j),
				HashableString.from(ee));
	}

	/**
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message SetupComponentVerificationDataPayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable setupComponentVerificationData(final String electionEventId, final String verificationCardSetId) {
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);

		return HashableList.of(
				HashableString.from("verification data"),
				HashableString.from(ee),
				HashableString.from(vcs));
	}

	/**
	 * @param nodeId                j, the node id. Must be part of the known node ids.
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ControlComponentCodeSharesPayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentCodeShares(final int nodeId, final String electionEventId, final String verificationCardSetId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);

		return HashableList.of(
				HashableString.from("encrypted code shares"),
				HashableBigInteger.from(j),
				HashableString.from(ee),
				HashableString.from(vcs));
	}

	/**
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message L<sub>lVCC</sub>.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable setupComponentLVCCAllowList(final String electionEventId, final String verificationCardSetId) {
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);

		return HashableList.of(
				HashableString.from("lvcc allow list"),
				HashableString.from(ee),
				HashableString.from(vcs));
	}

	/**
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message CMtable.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable setupComponentCMTable(final String electionEventId, final String verificationCardSetId) {
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);

		return HashableList.of(
				HashableString.from("cm table"),
				HashableString.from(ee),
				HashableString.from(vcs));
	}

	/**
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message VCks.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable setupComponentVerificationCardKeystores(final String electionEventId, final String verificationCardSetId) {
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);

		return HashableList.of(
				HashableString.from("vc keystore"),
				HashableString.from(ee),
				HashableString.from(vcs));
	}

	/**
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ( credentialID, hAuth ).
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable setupComponentVoterAuthenticationData(final String electionEventId, final String verificationCardSetId) {
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);

		return HashableList.of(
				HashableString.from("voter authentication"),
				HashableString.from(ee),
				HashableString.from(vcs));
	}

	/**
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message SetupComponentPublicKeysPayload.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	public static Hashable setupComponentPublicKeys(final String electionEventId) {
		final String ee = validateUUID(electionEventId);

		return HashableList.of(
				HashableString.from("public keys"),
				HashableString.from("setup"),
				HashableString.from(ee));
	}

	/**
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message SetupComponentTallyDataPayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable setupComponentTallyData(final String electionEventId, final String verificationCardSetId) {
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);

		return HashableList.of(
				HashableString.from("tally data"),
				HashableString.from(ee),
				HashableString.from(vcs));
	}

	/**
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ( hPW<sub>0</sub>, ..., hPW<sub>k-1</sub> ).
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	public static Hashable setupComponentElectoralBoardHashes(final String electionEventId) {
		final String ee = validateUUID(electionEventId);

		return HashableList.of(
				HashableString.from("electoral board hashes"),
				HashableString.from(ee));
	}

	/**
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @param verificationCardId    vc<sub>id</sub>, the verification card id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ( E1, E2, E&#771;1, π<sub>Exp</sub>, π<sub>EqEnc</sub> ).
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable votingServerEncryptedVote(final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);
		final String vc_id = validateUUID(verificationCardId);

		return HashableList.of(
				HashableString.from("encrypted vote"),
				HashableString.from(ee),
				HashableString.from(vcs),
				HashableString.from(vc_id));
	}

	/**
	 * @param nodeId                j, the node id. Must be part of the known node ids.
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @param verificationCardId    vc<sub>id</sub>, the verification card id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ( d<sub>j</sub>, π<sub>decPCC,j</sub> ).
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentPartialDecrypt(final int nodeId, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);
		final String vc_id = validateUUID(verificationCardId);

		return HashableList.of(
				HashableString.from("partial decrypt"),
				HashableBigInteger.from(j),
				HashableString.from(ee),
				HashableString.from(vcs),
				HashableString.from(vc_id));
	}

	/**
	 * @param nodeId                j, the node id. Must be part of the known node ids.
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @param verificationCardId    vc<sub>id</sub>, the verification card id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ControlComponentlCCSharePayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentlCCShare(final int nodeId, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);
		final String vc_id = validateUUID(verificationCardId);

		return HashableList.of(
				HashableString.from("lcc share"),
				HashableBigInteger.from(j),
				HashableString.from(ee),
				HashableString.from(vcs),
				HashableString.from(vc_id));
	}

	/**
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @param verificationCardId    vc<sub>id</sub>, the verification card id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message CK<sub>id</sub>.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable votingServerConfirm(final String electionEventId, final String verificationCardSetId, final String verificationCardId) {
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);
		final String vc_id = validateUUID(verificationCardId);

		return HashableList.of(
				HashableString.from("confirmation key"),
				HashableString.from(ee),
				HashableString.from(vcs),
				HashableString.from(vc_id));
	}

	/**
	 * @param nodeId                j, the node id. Must be part of the known node ids.
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @param verificationCardId    vc<sub>id</sub>, the verification card id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ControlComponenthlVCCSharePayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponenthlVCCShare(final int nodeId, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);
		final String vc_id = validateUUID(verificationCardId);

		return HashableList.of(
				HashableString.from("hlvcc"),
				HashableBigInteger.from(j),
				HashableString.from(ee),
				HashableString.from(vcs),
				HashableString.from(vc_id));
	}

	/**
	 * @param nodeId                j, the node id. Must be part of the known node ids.
	 * @param electionEventId       ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @param verificationCardId    vc<sub>id</sub>, the verification card id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ControlComponentlVCCSharePayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentlVCCShare(final int nodeId, final String electionEventId, final String verificationCardSetId,
			final String verificationCardId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);
		final String vc_id = validateUUID(verificationCardId);

		return HashableList.of(HashableString.from("lvcc share"),
				HashableBigInteger.from(j),
				HashableString.from(ee),
				HashableString.from(vcs),
				HashableString.from(vc_id));
	}

	/**
	 * @param nodeId          j, the node id. Must be part of the known node ids.
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @param ballotBoxId     bb, the ballot box id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message hvc<sub>j</sub>.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentVotesHash(final int nodeId, final String electionEventId, final String ballotBoxId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);
		final String bb = validateUUID(ballotBoxId);

		return HashableList.of(
				HashableString.from("voteshash"),
				HashableBigInteger.from(j),
				HashableString.from(ee),
				HashableString.from(bb));
	}

	/**
	 * @param nodeId          j, the node id. Must be part of the known node ids.
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @param ballotBoxId     bb, the ballot box id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ControlComponentBallotBoxPayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentBallotBox(final int nodeId, final String electionEventId, final String ballotBoxId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);
		final String bb = validateUUID(ballotBoxId);

		return HashableList.of(
				HashableString.from("ballotbox"),
				HashableBigInteger.from(j),
				HashableString.from(ee),
				HashableString.from(bb));
	}

	/**
	 * @param nodeId          j, the node id. Must be part of the known node ids.
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @param ballotBoxId     bb, the ballot box id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ControlComponentShufflePayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentShuffle(final int nodeId, final String electionEventId, final String ballotBoxId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);
		final String bb = validateUUID(ballotBoxId);

		return HashableList.of(
				HashableString.from("shuffle"),
				HashableBigInteger.from(j),
				HashableString.from(ee),
				HashableString.from(bb));
	}

	/**
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @param ballotBoxId     bb, the ballot box id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message TallyComponentShufflePayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable tallyComponentShuffle(final String electionEventId, final String ballotBoxId) {
		final String ee = validateUUID(electionEventId);
		final String bb = validateUUID(ballotBoxId);

		return HashableList.of(
				HashableString.from("shuffle"),
				HashableString.from("offline"),
				HashableString.from(ee),
				HashableString.from(bb));
	}

	/**
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @param ballotBoxId     bb, the ballot box id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message TallyComponentVotesPayload.
	 * @throws NullPointerException      if any id is null.
	 * @throws FailedValidationException if any id is not a valid UUID.
	 */
	public static Hashable tallyComponentVotes(final String electionEventId, final String ballotBoxId) {
		final String ee = validateUUID(electionEventId);
		final String bb = validateUUID(ballotBoxId);

		return HashableList.of(
				HashableString.from("decoded votes"),
				HashableString.from(ee),
				HashableString.from(bb));
	}

	/**
	 * @param nodeId          j, the node id. Must be part of the known node ids.
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ControlComponentExtractedElectionEventPayload.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentExtractedElectionEvent(final int nodeId, final String electionEventId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);

		return HashableList.of(
				HashableString.from("extracted election event"),
				HashableBigInteger.from(j),
				HashableString.from(ee));
	}

	/**
	 * @param nodeId          j, the node id. Must be part of the known node ids.
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message ControlComponentExtractedVerificationCardsPayload.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 * @throws IllegalArgumentException  if the node id is not part of the known node ids.
	 */
	public static Hashable controlComponentExtractedVerificationCards(final int nodeId, final String electionEventId) {
		final BigInteger j = validateControlComponentNodeId(nodeId);
		final String ee = validateUUID(electionEventId);

		return HashableList.of(
				HashableString.from("extracted verification cards"),
				HashableBigInteger.from(j),
				HashableString.from(ee));
	}

	/**
	 * @param electionEventId ee, the election event id. Must be non-null and a valid UUID.
	 * @return The additional context data for the message DisputeResolverResolvedConfirmedVotesPayload.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	public static Hashable disputeResolverResolvedConfirmedVotes(final String electionEventId) {
		final String ee = validateUUID(electionEventId);

		return HashableList.of(
				HashableString.from("resolved confirmed votes"),
				HashableString.from(ee));
	}

	private static BigInteger validateControlComponentNodeId(final int nodeId) {
		checkArgument(ControlComponentNode.ids().contains(nodeId), NODE_ID_INPUT_VALIDATION_ERROR_MESSAGE, nodeId);

		return BigInteger.valueOf(nodeId);
	}
}
