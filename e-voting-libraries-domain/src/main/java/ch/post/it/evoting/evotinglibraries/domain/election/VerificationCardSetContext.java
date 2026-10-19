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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.evotinglibraries.domain.validations.GracePeriodValidation.validate;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;

@JsonPropertyOrder({ "verificationCardSetId", "verificationCardSetAlias", "verificationCardSetDescription", "ballotBoxId", "ballotBoxStartTime",
		"ballotBoxFinishTime", "testBallotBox", "numberOfEligibleVoters", "gracePeriod", "primesMappingTable", "electoralModelContext" })
@JsonDeserialize(builder = VerificationCardSetContext.Builder.class)
public final class VerificationCardSetContext implements HashableList {

	public static final String VERIFICATION_CARD_SET_PREFIX = "vcs_";

	private final String verificationCardSetId;
	private final String verificationCardSetAlias;
	private final String verificationCardSetDescription;
	private final String ballotBoxId;
	private final LocalDateTime ballotBoxStartTime;
	private final LocalDateTime ballotBoxFinishTime;
	private final boolean testBallotBox;
	private final int numberOfEligibleVoters;
	private final int gracePeriod;
	private final PrimesMappingTable primesMappingTable;
	private final ElectoralModelContext electoralModelContext;

	@SuppressWarnings("java:S107")
	private VerificationCardSetContext(
			final String verificationCardSetId,
			final String verificationCardSetAlias,
			final String verificationCardSetDescription,
			final String ballotBoxId,
			final LocalDateTime ballotBoxStartTime,
			final LocalDateTime ballotBoxFinishTime,
			final boolean testBallotBox,
			final int numberOfEligibleVoters,
			final int gracePeriod,
			final PrimesMappingTable primesMappingTable,
			final ElectoralModelContext electoralModelContext
	) {
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		checkArgument(checkNotNull(verificationCardSetAlias).startsWith(VERIFICATION_CARD_SET_PREFIX),
				"The verification card set alias must start with the prefix '%s'.".formatted(VERIFICATION_CARD_SET_PREFIX));
		validateXsToken(verificationCardSetAlias.substring(VERIFICATION_CARD_SET_PREFIX.length()));
		this.verificationCardSetAlias = verificationCardSetAlias;
		this.verificationCardSetDescription = validateNonBlankUCS(verificationCardSetDescription);
		this.ballotBoxId = validateUUID(ballotBoxId);
		this.electoralModelContext = checkNotNull(electoralModelContext);
		checkArgument(ballotBoxStartTime.isBefore(ballotBoxFinishTime) || ballotBoxStartTime.equals(ballotBoxFinishTime),
				"The ballot box start time must not be after the ballot box finish time.");
		this.ballotBoxStartTime = ballotBoxStartTime;
		this.ballotBoxFinishTime = ballotBoxFinishTime;
		this.testBallotBox = testBallotBox;
		checkArgument(numberOfEligibleVoters > 0, "The number of eligible voters must be strictly positive.");
		this.numberOfEligibleVoters = numberOfEligibleVoters;
		this.gracePeriod = validate(gracePeriod);
		this.primesMappingTable = checkNotNull(primesMappingTable);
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

	public int getNumberOfEligibleVoters() {
		return numberOfEligibleVoters;
	}

	public int getGracePeriod() {
		return gracePeriod;
	}

	public PrimesMappingTable getPrimesMappingTable() {
		return primesMappingTable;
	}

	public ElectoralModelContext getElectoralModelContext() {
		return electoralModelContext;
	}

	@JsonIgnore
	public int getNumberOfVotingOptions() {
		return primesMappingTable.getNumberOfVotingOptions();
	}

	@JsonIgnore
	public String getAuthorizationIdentification() {
		return verificationCardSetAlias.substring(VERIFICATION_CARD_SET_PREFIX.length());
	}

	@Override
	public ImmutableList<Hashable> toHashableForm() {
		return ImmutableList.of(
				HashableString.from(verificationCardSetId),
				HashableString.from(verificationCardSetAlias),
				HashableString.from(verificationCardSetDescription),
				HashableString.from(ballotBoxId),
				HashableString.from(LocalDateTimeUtils.format(ballotBoxStartTime)),
				HashableString.from(LocalDateTimeUtils.format(ballotBoxFinishTime)),
				HashableString.from(String.valueOf(testBallotBox)),
				HashableBigInteger.from(BigInteger.valueOf(numberOfEligibleVoters)),
				HashableBigInteger.from(BigInteger.valueOf(gracePeriod)),
				primesMappingTable,
				electoralModelContext);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final VerificationCardSetContext that = (VerificationCardSetContext) o;
		return testBallotBox == that.testBallotBox && numberOfEligibleVoters == that.numberOfEligibleVoters && gracePeriod == that.gracePeriod
				&& Objects.equals(verificationCardSetId, that.verificationCardSetId) && Objects.equals(verificationCardSetAlias,
				that.verificationCardSetAlias) && Objects.equals(verificationCardSetDescription, that.verificationCardSetDescription)
				&& Objects.equals(ballotBoxId, that.ballotBoxId) && Objects.equals(ballotBoxStartTime, that.ballotBoxStartTime)
				&& Objects.equals(ballotBoxFinishTime, that.ballotBoxFinishTime) && Objects.equals(primesMappingTable,
				that.primesMappingTable) && Objects.equals(electoralModelContext, that.electoralModelContext);
	}

	@Override
	public int hashCode() {
		return Objects.hash(verificationCardSetId, verificationCardSetAlias, verificationCardSetDescription, ballotBoxId, ballotBoxStartTime,
				ballotBoxFinishTime, testBallotBox, numberOfEligibleVoters, gracePeriod, primesMappingTable, electoralModelContext);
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
		private int numberOfEligibleVoters;
		private int gracePeriod;
		private PrimesMappingTable primesMappingTable;
		private ElectoralModelContext electoralModelContext;

		@JsonProperty("verificationCardSetId")
		public Builder setVerificationCardSetId(final String verificationCardSetId) {
			this.verificationCardSetId = verificationCardSetId;
			return this;
		}

		@JsonProperty("verificationCardSetAlias")
		public Builder setVerificationCardSetAlias(final String verificationCardSetAlias) {
			this.verificationCardSetAlias = verificationCardSetAlias;
			return this;
		}

		@JsonProperty("verificationCardSetDescription")
		public Builder setVerificationCardSetDescription(final String verificationCardSetDescription) {
			this.verificationCardSetDescription = verificationCardSetDescription;
			return this;
		}

		@JsonProperty("ballotBoxId")
		public Builder setBallotBoxId(final String ballotBoxId) {
			this.ballotBoxId = ballotBoxId;
			return this;
		}

		@JsonProperty("ballotBoxStartTime")
		public Builder setBallotBoxStartTime(final LocalDateTime ballotBoxStartTime) {
			this.ballotBoxStartTime = ballotBoxStartTime;
			return this;
		}

		@JsonProperty("ballotBoxFinishTime")
		public Builder setBallotBoxFinishTime(final LocalDateTime ballotBoxFinishTime) {
			this.ballotBoxFinishTime = ballotBoxFinishTime;
			return this;
		}

		@JsonProperty("testBallotBox")
		public Builder setTestBallotBox(final boolean testBallotBox) {
			this.testBallotBox = testBallotBox;
			return this;
		}

		@JsonProperty("numberOfEligibleVoters")
		public Builder setNumberOfEligibleVoters(final int numberOfEligibleVoters) {
			this.numberOfEligibleVoters = numberOfEligibleVoters;
			return this;
		}

		@JsonProperty("gracePeriod")
		public Builder setGracePeriod(final int gracePeriod) {
			this.gracePeriod = gracePeriod;
			return this;
		}

		@JsonProperty("primesMappingTable")
		public Builder setPrimesMappingTable(final PrimesMappingTable primesMappingTable) {
			this.primesMappingTable = primesMappingTable;
			return this;
		}

		@JsonProperty("electoralModelContext")
		public Builder setElectoralModelContext(final ElectoralModelContext electoralModelContext) {
			this.electoralModelContext = electoralModelContext;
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
					numberOfEligibleVoters,
					gracePeriod,
					primesMappingTable,
					electoralModelContext
			);
		}

	}

}
