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
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

@JsonDeserialize(builder = VerificationCardSetContext.Builder.class)
public final class VerificationCardSetContext implements HashableList {
	private final String verificationCardSetId;
	private final String verificationCardSetAlias;
	private final String verificationCardSetDescription;
	private final String ballotBoxId;
	private final LocalDateTime ballotBoxStartTime;
	private final LocalDateTime ballotBoxFinishTime;
	private final boolean testBallotBox;
	private final int numberOfVotingCards;
	private final int gracePeriod;
	private final PrimesMappingTable primesMappingTable;
	private final GroupVector<PrimeGqElement, GqGroup> listOfWriteInOptions;

	private VerificationCardSetContext(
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
		this.listOfWriteInOptions = checkNotNull(listOfWriteInOptions);
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public String getVerificationCardSetAlias() {
		return verificationCardSetAlias;
	}

	public String getVerificationCardSetDescription() {
		return verificationCardSetDescription;
	}

	public String getBallotBoxId() {
		return ballotBoxId;
	}

	public LocalDateTime getBallotBoxStartTime() {
		return ballotBoxStartTime;
	}

	public LocalDateTime getBallotBoxFinishTime() {
		return ballotBoxFinishTime;
	}

	public boolean isTestBallotBox() {
		return testBallotBox;
	}

	public int getNumberOfVotingCards() {
		return numberOfVotingCards;
	}

	public int getGracePeriod() {
		return gracePeriod;
	}

	public PrimesMappingTable getPrimesMappingTable() {
		return primesMappingTable;
	}

	@JsonDeserialize(using = PrimeGqElementGroupVectorDeserializer.class)
	public GroupVector<PrimeGqElement, GqGroup> getListOfWriteInOptions() {
		return listOfWriteInOptions;
	}

	@JsonIgnore
	public int getNumberOfVotingOptions() {
		return primesMappingTable.size();
	}

	@JsonIgnore
	public int getNumberOfWriteIns() {
		return listOfWriteInOptions.size();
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
				listOfWriteInOptions);
	}

	@Override
	public boolean equals(final Object obj) {
		if (obj == this) {
			return true;
		}

		if (obj == null || obj.getClass() != this.getClass()) {
			return false;
		}

		final VerificationCardSetContext that = (VerificationCardSetContext) obj;
		return this.verificationCardSetId.equals(that.verificationCardSetId) &&
				this.verificationCardSetAlias.equals(that.verificationCardSetAlias) &&
				this.verificationCardSetDescription.equals(that.verificationCardSetDescription) &&
				this.ballotBoxId.equals(that.ballotBoxId) &&
				this.ballotBoxStartTime.equals(that.ballotBoxStartTime) &&
				this.ballotBoxFinishTime.equals(that.ballotBoxFinishTime) &&
				this.testBallotBox == that.testBallotBox &&
				this.numberOfVotingCards == that.numberOfVotingCards &&
				this.gracePeriod == that.gracePeriod &&
				this.primesMappingTable.equals(that.primesMappingTable) &&
				this.listOfWriteInOptions.equals(that.listOfWriteInOptions);
	}

	@Override
	public int hashCode() {
		return Objects.hash(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime,
				ballotBoxFinishTime, testBallotBox, numberOfVotingCards, gracePeriod, primesMappingTable, listOfWriteInOptions);
	}

	@JsonPOJOBuilder(withPrefix = "set")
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
		@JsonDeserialize(using = PrimeGqElementGroupVectorDeserializer.class)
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
					listOfWriteInOptions
			);
		}

	}

}
