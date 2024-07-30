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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.google.common.base.Preconditions;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableBigInteger;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;

public record ElectionEventContext(String electionEventId,
								   String electionEventAlias,
								   String electionEventDescription,
								   List<VerificationCardSetContext> verificationCardSetContexts,
								   LocalDateTime startTime,
								   LocalDateTime finishTime,
								   int maximumNumberOfVotingOptions,
								   int maximumNumberOfSelections,
								   int maximumNumberOfWriteInsPlusOne,
								   List<VoteTexts> votesTexts,
								   List<ElectionTexts> electionsTexts) implements HashableList {

	public ElectionEventContext(
			final String electionEventId,
			final String electionEventAlias,
			final String electionEventDescription,
			final List<VerificationCardSetContext> verificationCardSetContexts,
			final LocalDateTime startTime,
			final LocalDateTime finishTime,
			final int maximumNumberOfVotingOptions,
			final int maximumNumberOfSelections,
			final int maximumNumberOfWriteInsPlusOne,
			@JsonSetter(nulls = Nulls.AS_EMPTY)
			final List<VoteTexts> votesTexts,
			@JsonSetter(nulls = Nulls.AS_EMPTY)
			final List<ElectionTexts> electionsTexts) {

		this.electionEventId = validateUUID(electionEventId);
		this.electionEventAlias = validateXsToken(electionEventAlias);
		this.electionEventDescription = validateNonBlankUCS(electionEventDescription);
		this.verificationCardSetContexts = checkNotNull(verificationCardSetContexts).stream()
				.map(Preconditions::checkNotNull)
				.sorted(Comparator.comparing(VerificationCardSetContext::getVerificationCardSetId))
				.toList();
		this.startTime = checkNotNull(startTime);
		this.finishTime = checkNotNull(finishTime);
		this.maximumNumberOfVotingOptions = maximumNumberOfVotingOptions;
		this.maximumNumberOfSelections = maximumNumberOfSelections;
		this.maximumNumberOfWriteInsPlusOne = maximumNumberOfWriteInsPlusOne;
		this.votesTexts = checkNotNull(votesTexts).stream().map(Preconditions::checkNotNull).toList();
		this.electionsTexts = checkNotNull(electionsTexts).stream().map(Preconditions::checkNotNull).toList();

		checkArgument(!this.verificationCardSetContexts.isEmpty(), "VerificationCardSetContexts cannot be empty.");
		checkArgument(hasNoDuplicates(this.verificationCardSetContexts.stream()
				.map(VerificationCardSetContext::getBallotBoxId)
				.toList()), "VerificationCardSetContexts cannot contain duplicate BallotBoxIds.");
		checkArgument(hasNoDuplicates(this.verificationCardSetContexts.stream()
				.map(VerificationCardSetContext::getVerificationCardSetId)
				.toList()), "VerificationCardSetContexts cannot contain duplicate VerificationCardSetIds.");
		checkArgument(hasNoDuplicates(this.verificationCardSetContexts.stream()
				.map(VerificationCardSetContext::getVerificationCardSetAlias)
				.toList()), "VerificationCardSetContexts cannot contain duplicate VerificationCardSetAliases.");
		checkArgument(startTime.isBefore(finishTime) || startTime.equals(finishTime), "The start time must not be after the finish time.");
		checkArgument(this.verificationCardSetContexts.stream()
						.map(VerificationCardSetContext::getBallotBoxStartTime)
						.allMatch(ballotBoxStartTime -> (startTime.isBefore(ballotBoxStartTime) || startTime.equals(ballotBoxStartTime))
								&& (ballotBoxStartTime.isBefore(finishTime) || ballotBoxStartTime.equals(finishTime))),
				"The ballot box start times must be between the election event start and finish times.");
		checkArgument(this.verificationCardSetContexts.stream()
						.map(VerificationCardSetContext::getBallotBoxFinishTime)
						.allMatch(ballotBoxFinishTime -> (startTime.isBefore(ballotBoxFinishTime) || startTime.equals(ballotBoxFinishTime))
								&& (ballotBoxFinishTime.isBefore(finishTime) || ballotBoxFinishTime.equals(finishTime))),
				"The ballot box finish times must be between the election event start and finish times.");
		checkArgument(allEqual(this.verificationCardSetContexts.stream()
						.map(VerificationCardSetContext::getPrimesMappingTable), PrimesMappingTable::getEncryptionGroup),
				"The primes mapping tables of all verification card set contexts must have the same encryption group.");
		checkArgument(maximumNumberOfVotingOptions >= 0 && maximumNumberOfVotingOptions <= MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS,
				"The maximum number of voting options must be greater than zero and smaller or equal to the maximum supported number of voting options. [n_max: %s, n_sup: %s]",
				maximumNumberOfVotingOptions, MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);
		checkArgument(maximumNumberOfSelections >= 0 && maximumNumberOfSelections <= MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS,
				"The maximum number of selections must be greater than zero and smaller or equal to the maximum supported number of selections. [psi_max: %s, psi_sup: %s]",
				maximumNumberOfSelections, MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS);
		checkArgument(maximumNumberOfWriteInsPlusOne > 0 && maximumNumberOfWriteInsPlusOne <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1,
				"The maximum number of write-ins + 1 must be strictly greater than zero and smaller or equal to the maximum supported number of write-ins + 1. [delta_max: %s, delta_sup: %s]",
				maximumNumberOfWriteInsPlusOne, MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS + 1);
		checkArgument(maximumNumberOfVotingOptions == this.verificationCardSetContexts.stream()
				.parallel()
				.map(VerificationCardSetContext::getPrimesMappingTable)
				.map(PrimesMappingTable::getNumberOfVotingOptions)
				.max(Integer::compareTo)
				.orElse(0), "The maximum number of voting options is not correct.");
		checkArgument(maximumNumberOfSelections == this.verificationCardSetContexts.stream()
				.parallel()
				.map(VerificationCardSetContext::getPrimesMappingTable)
				.map(primesMappingTable -> primesMappingTable.getPTable().stream()
						.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.BLANK.name()))
						.count())
				.max(Long::compareTo)
				.orElse(0L), "The maximum number of selections is not correct.");
		checkArgument(maximumNumberOfWriteInsPlusOne == this.verificationCardSetContexts.stream()
				.parallel()
				.map(VerificationCardSetContext::getPrimesMappingTable)
				.map(primesMappingTable -> primesMappingTable.getPTable().stream()
						.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.WRITE_IN.name()))
						.count() + 1)
				.max(Long::compareTo)
				.orElse(0L), "The maximum number of write-ins + 1 is not correct.");
		checkArgument(!this.votesTexts.isEmpty() || !this.electionsTexts.isEmpty(), "There must be at least one vote texts or election texts.");
	}

	@JsonIgnore
	public GqGroup encryptionGroup() {
		// The primes mapping tables of the election event context all have the same group.
		return verificationCardSetContexts.getFirst().getPrimesMappingTable().getEncryptionGroup();
	}

	@Override
	public List<VoteTexts> votesTexts() {
		return List.copyOf(votesTexts);
	}

	@Override
	public List<ElectionTexts> electionsTexts() {
		return List.copyOf(electionsTexts);
	}

	@Override
	public List<Hashable> toHashableForm() {
		return List.of(HashableString.from(electionEventId),
				HashableString.from(electionEventAlias),
				HashableString.from(electionEventDescription),
				HashableList.from(verificationCardSetContexts),
				HashableString.from(startTime.toString()),
				HashableString.from(finishTime.toString()),
				HashableBigInteger.from(maximumNumberOfVotingOptions),
				HashableBigInteger.from(maximumNumberOfSelections),
				HashableBigInteger.from(maximumNumberOfWriteInsPlusOne));
	}
}
