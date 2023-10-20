/*
 * (c) Copyright 2023 Swiss Post Ltd.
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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

public record VerificationCardSetContext(String verificationCardSetId,
										 String verificationCardSetAlias,
										 String verificationCardSetDescription,
										 String ballotBoxId,
										 LocalDateTime ballotBoxStartTime,
										 LocalDateTime ballotBoxFinishTime,
										 boolean testBallotBox,
										 int numberOfVotingCards,
										 int gracePeriod,
										 PrimesMappingTable primesMappingTable,
										 List<String> ciSelections,
										 @JsonDeserialize(using = PrimeGqElementGroupVectorDeserializer.class)
										 GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions) implements HashableList {

	public VerificationCardSetContext(
			final String verificationCardSetId,
			final String verificationCardSetAlias,
			final String verificationCardSetDescription,
			final String ballotBoxId,
			final LocalDateTime ballotBoxStartTime,
			final LocalDateTime ballotBoxFinishTime,
			final boolean testBallotBox,
			final int numberOfVotingCards,
			final int gracePeriod,
			final PrimesMappingTable primesMappingTable,
			final List<String> ciSelections,
			@JsonDeserialize(using = PrimeGqElementGroupVectorDeserializer.class)
			final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions
	) {
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.verificationCardSetAlias = validateNonBlankUCS(verificationCardSetAlias);
		this.verificationCardSetDescription = validateNonBlankUCS(verificationCardSetDescription);
		this.ballotBoxId = validateUUID(ballotBoxId);
		checkArgument(ballotBoxStartTime.isBefore(ballotBoxFinishTime) || ballotBoxStartTime.equals(ballotBoxFinishTime),
				"The ballot box start time must not be after the ballot box finish time.");
		this.ballotBoxStartTime = ballotBoxStartTime;
		this.ballotBoxFinishTime = ballotBoxFinishTime;
		this.testBallotBox = testBallotBox;
		checkArgument(numberOfVotingCards > 0, "The number of voting cards must be strictly positive.");
		this.numberOfVotingCards = numberOfVotingCards;
		checkArgument(gracePeriod >= 0, "The grace period must be positive.");
		this.gracePeriod = gracePeriod;
		this.primesMappingTable = checkNotNull(primesMappingTable);
		this.ciSelections = List.copyOf(checkNotNull(ciSelections));
		this.listOfWriteInOptions = checkNotNull(listOfWriteInOptions);
		checkArgument(!this.ciSelections.isEmpty(), "The ci selections must not be empty.");

		checkArgument(this.ciSelections.size() < this.primesMappingTable.size(),
				"The size of ci selections must be strictly smaller than the size of the primes mapping table. [ciSelections: %s, primesMappingTable: %s]",
				this.ciSelections.size(), this.primesMappingTable.size());

		final List<String> ciVotingOptions = this.primesMappingTable.getCiVotingOptions();

		checkArgument(this.ciSelections.stream().parallel().allMatch(ciVotingOptions::contains),
				"Each ci selection must be part of the primes mapping table.");
	}

	@Override
	public List<Hashable> toHashableForm() {
		return List.of(
				HashableString.from(verificationCardSetId),
				HashableString.from(ballotBoxId),
				HashableString.from(String.valueOf(testBallotBox)),
				HashableBigInteger.from(BigInteger.valueOf(numberOfVotingCards)),
				HashableBigInteger.from(BigInteger.valueOf(gracePeriod)),
				primesMappingTable,
				HashableList.from(ciSelections.stream().map(HashableString::from).toList()),
				listOfWriteInOptions);
	}

	@JsonIgnore
	public int getNumberOfVotingOptions() {
		return primesMappingTable.size();
	}

	@JsonIgnore
	public int getNumberOfSelections() {
		return ciSelections.size();
	}

	@JsonIgnore
	public int getNumberOfWriteIns() {
		return listOfWriteInOptions.size();
	}

	public static class Builder {

		private String verificationCardSetId;
		private String verificationCardSetAlias;
		private String verificationCardSetDescription;
		private String ballotBoxId;
		private LocalDateTime ballotBoxStartTime;
		private LocalDateTime ballotBoxFinishTime;
		private boolean testBallotBox;
		private int numberOfVotingCards;
		private int gracePeriod;
		private PrimesMappingTable primesMappingTable;
		private List<String> ciSelections;
		private GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions;

		public Builder setVerificationCardSetId(final String verificationCardSetId) {
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		public Builder setVerificationCardSetAlias(final String verificationCardSetAlias) {
			this.verificationCardSetAlias = verificationCardSetAlias;
			return this;
		}

		public Builder setVerificationCardSetDescription(final String verificationCardSetDescription) {
			this.verificationCardSetDescription = verificationCardSetDescription;
			return this;
		}

		public Builder setBallotBoxId(final String ballotBoxId) {
			this.ballotBoxId = ballotBoxId;
			return this;
		}

		public Builder setBallotBoxStartTime(final LocalDateTime ballotBoxStartTime) {
			this.ballotBoxStartTime = ballotBoxStartTime;
			return this;
		}

		public Builder setBallotBoxFinishTime(final LocalDateTime ballotBoxFinishTime) {
			this.ballotBoxFinishTime = ballotBoxFinishTime;
			return this;
		}

		public Builder setTestBallotBox(final boolean testBallotBox) {
			this.testBallotBox = testBallotBox;
			return this;
		}

		public Builder setNumberOfVotingCards(final int numberOfVotingCards) {
			this.numberOfVotingCards = numberOfVotingCards;
			return this;
		}

		public Builder setGracePeriod(final int gracePeriod) {
			this.gracePeriod = gracePeriod;
			return this;
		}

		public Builder setPrimesMappingTable(final PrimesMappingTable primesMappingTable) {
			this.primesMappingTable = primesMappingTable;
			return this;
		}

		public Builder setCiSelections(final List<String> ciSelections) {
			this.ciSelections = List.copyOf(ciSelections);
			return this;
		}

		public Builder setListOfWriteInOptions(
				final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions) {
			this.listOfWriteInOptions = listOfWriteInOptions;
			return this;
		}

		public VerificationCardSetContext build() {
			return new VerificationCardSetContext(
					verificationCardSetId,
					verificationCardSetAlias,
					verificationCardSetDescription,
					ballotBoxId,
					ballotBoxStartTime,
					ballotBoxFinishTime,
					testBallotBox,
					numberOfVotingCards,
					gracePeriod,
					primesMappingTable,
					ciSelections,
					listOfWriteInOptions
			);
		}

	}

}
