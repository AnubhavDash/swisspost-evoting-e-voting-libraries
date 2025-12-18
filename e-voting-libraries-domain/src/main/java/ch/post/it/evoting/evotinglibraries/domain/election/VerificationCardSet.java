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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCSWithPrefix;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

/**
 * Encapsulates the information contained within a verification card set.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({ "id", "defaultTitle", "defaultDescription", "alias", "numberOfEligibleVoters", "status", "electionEvent", "ballotBox",
		"domainsOfInfluence" })
public record VerificationCardSet(String id,
								  String defaultTitle,
								  String defaultDescription,
								  String alias,
								  Integer numberOfEligibleVoters,
								  String status,
								  Identifier electionEvent,
								  Identifier ballotBox,
								  ImmutableList<String> domainsOfInfluence) {

	@JsonIgnore
	public static final String PREFIX = "vcs_";

	public VerificationCardSet {
		validateUUID(id);
		validateNonBlankUCSWithPrefix(defaultTitle, PREFIX);
		validateNonBlankUCS(defaultDescription);
		validateXsToken(alias);
		validateXsToken(status);
		checkNotNull(electionEvent);
		checkNotNull(ballotBox);

		checkArgument(numberOfEligibleVoters > 0,
				"The number of eligible voters must be strictly positive. [numberOfEligibleVoters: %s, verificationCardSetId: %s]",
				numberOfEligibleVoters, id);
		checkNotNull(domainsOfInfluence);
		checkArgument(!domainsOfInfluence.isEmpty(), "There must be at least one domain of influence. [verificationCardSetId: %s]", id);
	}

	public static final class VerificationCardSetBuilder {
		private String id;
		private String defaultTitle;
		private String defaultDescription;
		private String alias;
		private Integer numberOfEligibleVoters;
		private String status;
		private Identifier electionEvent;
		private Identifier ballotBox;
		private ImmutableList<String> domainsOfInfluence;

		public VerificationCardSetBuilder setId(final String id) {
			this.id = id;
			return this;
		}

		public VerificationCardSetBuilder setDefaultTitle(final String defaultTitle) {
			this.defaultTitle = defaultTitle;
			return this;
		}

		public VerificationCardSetBuilder setDefaultDescription(final String defaultDescription) {
			this.defaultDescription = defaultDescription;
			return this;
		}

		public VerificationCardSetBuilder setAlias(final String alias) {
			this.alias = alias;
			return this;
		}

		public VerificationCardSetBuilder setNumberOfEligibleVoters(final Integer numberOfEligibleVoters) {
			this.numberOfEligibleVoters = numberOfEligibleVoters;
			return this;
		}

		public VerificationCardSetBuilder setStatus(final String status) {
			this.status = status;
			return this;
		}

		public VerificationCardSetBuilder setElectionEvent(final Identifier electionEvent) {
			this.electionEvent = electionEvent;
			return this;
		}

		public VerificationCardSetBuilder setBallotBox(final Identifier ballotBox) {
			this.ballotBox = ballotBox;
			return this;
		}

		public VerificationCardSetBuilder setDomainsOfInfluence(final ImmutableList<String> domainsOfInfluence) {
			this.domainsOfInfluence = domainsOfInfluence;
			return this;
		}

		public VerificationCardSet build() {
			return new VerificationCardSet(id, defaultTitle, defaultDescription, alias, numberOfEligibleVoters, status, electionEvent,
					ballotBox, domainsOfInfluence);
		}
	}
}
