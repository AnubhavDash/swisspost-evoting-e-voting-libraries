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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashableString.from;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.List;
import java.util.stream.Stream;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashFactory;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

public class GetHashContextAlgorithm {

	private final Base64 base64;
	private final Hash hash;
	private final GetActualVotingOptionsAlgorithm getActualVotingOptionsAlgorithm;
	private final GetEncodedVotingOptionsAlgorithm getEncodedVotingOptionsAlgorithm;
	private final GetSemanticInformationAlgorithm getSemanticInformationAlgorithm;
	private final GetCorrectnessInformationAlgorithm getCorrectnessInformationAlgorithm;

	public GetHashContextAlgorithm() {
		base64 = BaseEncodingFactory.createBase64();
		hash = HashFactory.createHash();
		getActualVotingOptionsAlgorithm = new GetActualVotingOptionsAlgorithm();
		getEncodedVotingOptionsAlgorithm = new GetEncodedVotingOptionsAlgorithm();
		getSemanticInformationAlgorithm = new GetSemanticInformationAlgorithm();
		getCorrectnessInformationAlgorithm = new GetCorrectnessInformationAlgorithm();
	}

	/**
	 * Gets the hash context for the given arguments.
	 * <p>
	 * Recursively hashes the context information and then base64 encodes the result.
	 * </p>
	 *
	 * @param encryptionGroup                      (p, q, g), the encryption group. Must be non-null.
	 * @param electionEventId                      ee, the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId                vcs, the verification card set id. Must be non-null and a valid UUID.
	 * @param primesMappingTable                   pTable, the primes mapping table. Must be non-null and defined for the encryption group.
	 * @param electionPublicKey                    EL<sub>pk</sub>, the election public key. Must be non-null and defined for the encryption group.
	 *                                             Must be non-null.
	 * @param choiceReturnCodesEncryptionPublicKey pk<sub>CCR</sub>, the choice return codes encryption public key. Must be non-null.
	 * @return {@code d}, the hash context encoded in Base64.
	 * @throws NullPointerException      if any of the arguments is {@code null}.
	 * @throws IllegalArgumentException  if
	 *                                   <ul>
	 *                                       <li>the primes mapping table's group and the encryption group are not identical</li>
	 *                                       <li>the election public key's group and the encryption group are not identical</li>
	 *                                       <li>the choice return codes encryption public key's group and the encryption group are not identical</li>
	 *                                   </ul>
	 * @throws FailedValidationException if the election event id or the verification card set id is not a valid UUID.
	 */
	@SuppressWarnings("java:S117")
	public String getHashContext(final GqGroup encryptionGroup, final String electionEventId, final String verificationCardSetId,
			final PrimesMappingTable primesMappingTable, final ElGamalMultiRecipientPublicKey electionPublicKey,
			final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey) {
		checkNotNull(encryptionGroup);

		// Context.
		final BigInteger p = encryptionGroup.getP();
		final BigInteger q = encryptionGroup.getQ();
		final GqElement g = encryptionGroup.getGenerator();
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);
		final PrimesMappingTable pTable = checkNotNull(primesMappingTable);
		final ElGamalMultiRecipientPublicKey EL_pk = checkNotNull(electionPublicKey);
		final ElGamalMultiRecipientPublicKey pk_CCR = checkNotNull(choiceReturnCodesEncryptionPublicKey);

		// Cross-checks.
		checkArgument(encryptionGroup.equals(pTable.getEncryptionGroup()), "The pTable's group must be the same as the encryption group.");
		checkArgument(encryptionGroup.equals(EL_pk.getGroup()), "The election public key's group must be the same as the encryption group.");
		checkArgument(encryptionGroup.equals(pk_CCR.getGroup()),
				"The choice return codes encryption public key's group must be the same as the encryption group.");

		// Operation.
		final HashableList h = Streams.concat(
				Stream.of(from("EncryptionParameters"), HashableBigInteger.from(p), HashableBigInteger.from(q), g),
				Stream.of(from("ElectionEventContext"), from(ee), from(vcs)),
				Stream.of(from("ActualVotingOptions")),
				getActualVotingOptionsAlgorithm.getActualVotingOptions(pTable, GroupVector.of()).stream().map(HashableString::from),
				Stream.of(from("EncodedVotingOptions")),
				getEncodedVotingOptionsAlgorithm.getEncodedVotingOptions(pTable, List.of()).toHashableForm().stream(),
				Stream.of(from("SemanticInformation")),
				getSemanticInformationAlgorithm.getSemanticInformation(pTable).stream().map(HashableString::from),
				Stream.of(from("CorrectnessInformation")),
				getCorrectnessInformationAlgorithm.getCorrectnessInformation(pTable, List.of()).stream().map(HashableString::from),
				Stream.of(from("ELpk")), EL_pk.toHashableForm().stream(),
				Stream.of(from("pkCCR")), pk_CCR.toHashableForm().stream()
		).collect(HashableList.toHashableList());

		return base64.base64Encode(hash.recursiveHash(h));
	}
}
