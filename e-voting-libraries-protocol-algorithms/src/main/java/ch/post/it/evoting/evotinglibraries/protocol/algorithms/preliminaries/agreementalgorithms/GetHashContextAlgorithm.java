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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.agreementalgorithms;

import static ch.post.it.evoting.cryptoprimitives.hashing.HashableString.from;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.util.stream.Stream;

import com.google.common.collect.Streams;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.evotinglibraries.domain.election.AbstentionGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;
import ch.post.it.evoting.evotinglibraries.domain.election.NumberOfSelectionsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;

public class GetHashContextAlgorithm {

	private final Base64 base64;
	private final Hash hash;
	private final PrimesMappingTableAlgorithms primesMappingTableAlgorithms;

	public GetHashContextAlgorithm(final Base64 base64, final Hash hash, final PrimesMappingTableAlgorithms primesMappingTableAlgorithms) {
		this.base64 = base64;
		this.hash = hash;
		this.primesMappingTableAlgorithms = primesMappingTableAlgorithms;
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
	 * @param electoralModelContext                &Lambda; = (&psi;, DoI, pg, ag), the electoral model context. Must be non-null.
	 * @param electionPublicKey                    EL<sub>pk</sub>, the election public key. Must be non-null and defined for the encryption group.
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
			final PrimesMappingTable primesMappingTable, final ElectoralModelContext electoralModelContext,
			final ElGamalMultiRecipientPublicKey electionPublicKey, final ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey) {
		checkNotNull(encryptionGroup);

		// Context.
		final BigInteger p = encryptionGroup.getP();
		final BigInteger q = encryptionGroup.getQ();
		final GqElement g = encryptionGroup.getGenerator();
		final String ee = validateUUID(electionEventId);
		final String vcs = validateUUID(verificationCardSetId);
		final PrimesMappingTable pTable = checkNotNull(primesMappingTable);
		final ElectoralModelContext Lambda = checkNotNull(electoralModelContext);
		final NumberOfSelectionsVector psi = Lambda.numberOfSelectionsVector();
		final ImmutableList<String> DoI = Lambda.domainsOfInfluence();
		final PresentationGroupsVector pg = Lambda.presentationGroupsVector();
		final AbstentionGroupsVector ag = Lambda.abstentionGroupsVector();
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
				primesMappingTableAlgorithms.getActualVotingOptions(pTable, GroupVector.of()).stream(),
				Stream.of(from("EncodedVotingOptions")),
				primesMappingTableAlgorithms.getEncodedVotingOptions(pTable, ImmutableList.emptyList()).toHashableForm().stream(),
				Stream.of(from("SemanticInformation")),
				primesMappingTableAlgorithms.getSemanticInformation(pTable).stream(),
				Stream.of(from("CorrectnessInformation")),
				primesMappingTableAlgorithms.getCorrectnessInformation(pTable, ImmutableList.emptyList()).stream(),
				Stream.of(from("NumberOfSelections")), psi.toHashableForm().stream(),
				Stream.of(from("DomainsOfInfluence")), DoI.stream().map(HashableString::from),
				Stream.of(from("PresentationGroups")), pg.toHashableForm().stream(),
				Stream.of(from("AbstentionGroups")), ag.toHashableForm().stream(),
				Stream.of(from("ELpk")), EL_pk.toHashableForm().stream(),
				Stream.of(from("pkCCR")), pk_CCR.toHashableForm().stream()
		).collect(HashableList.toHashableList());

		return base64.base64Encode(hash.recursiveHash(h));
	}
}
