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

import static ch.post.it.evoting.evotinglibraries.domain.validations.EncryptionParametersSeedValidation.validateSeed;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedPayload;

/**
 * This payload represents the ElectionEventContextPayload message
 */
@JsonDeserialize(using = ElectionEventContextPayloadDeserializer.class)
@JsonPropertyOrder({ "encryptionGroup", "seed", "smallPrimes", "electionEventContext", "signature" })
public class ElectionEventContextPayload implements SignedPayload {

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final String seed;

	@JsonProperty
	private final GroupVector<PrimeGqElement, GqGroup> smallPrimes;

	@JsonProperty
	private final ElectionEventContext electionEventContext;

	@JsonProperty
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public ElectionEventContextPayload(
			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,

			@JsonProperty("seed")
			final String seed,

			@JsonProperty("smallPrimes")
			final GroupVector<PrimeGqElement, GqGroup> smallPrimes,

			@JsonProperty("electionEventContext")
			final ElectionEventContext electionEventContext,

			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature
	) {

		this(encryptionGroup, seed, smallPrimes, electionEventContext);
		this.signature = checkNotNull(signature);
	}

	public ElectionEventContextPayload(final GqGroup encryptionGroup, final String seed, final GroupVector<PrimeGqElement, GqGroup> smallPrimes,
			final ElectionEventContext electionEventContext) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.seed = validateSeed(seed);
		this.smallPrimes = checkNotNull(smallPrimes);
		this.electionEventContext = checkNotNull(electionEventContext);

		checkArgument(!smallPrimes.isEmpty(), "The smallPrimes must not be empty.");
		checkArgument(VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS == smallPrimes.size(),
				"There must be the correct number of smallPrimes. [expected: %s, actual: %s]",
				VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS, smallPrimes.size());
		checkArgument(encryptionGroup.equals(smallPrimes.getGroup()),
				"The groups of the smallPrimes and the encryptionGroup must be equal.");

		// check for ascending order of the primes
		final boolean isStrictlyAscending = IntStream.range(0, smallPrimes.size() - 1)
				.allMatch(i -> smallPrimes.get(i).getValue().compareTo(smallPrimes.get(i + 1).getValue()) < 0);
		checkArgument(isStrictlyAscending, "The elements of smallPrimes must be in ascending order.");

		// The primes mapping tables of the election event context all have the same group
		// Check that the encryption group is the same
		checkArgument(encryptionGroup.equals(electionEventContext.verificationCardSetContexts().get(0).getPrimesMappingTable().getEncryptionGroup()),
				"The encryption group and the verification card set contexts' primes mapping tables' groups must be the same.");
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public String getSeed() {
		return seed;
	}

	public GroupVector<PrimeGqElement, GqGroup> getSmallPrimes() {
		return smallPrimes;
	}

	public ElectionEventContext getElectionEventContext() {
		return electionEventContext;
	}

	public CryptoPrimitivesSignature getSignature() {
		return signature;
	}

	public void setSignature(final CryptoPrimitivesSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public List<Hashable> toHashableForm() {
		return List.of(encryptionGroup,
				HashableString.from(seed),
				HashableList.from(smallPrimes),
				electionEventContext);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ElectionEventContextPayload that = (ElectionEventContextPayload) o;
		return encryptionGroup.equals(that.encryptionGroup) &&
				seed.equals(that.seed) &&
				smallPrimes.equals(that.smallPrimes) &&
				electionEventContext.equals(that.electionEventContext)
				&& Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, seed, smallPrimes, electionEventContext, signature);
	}
}
