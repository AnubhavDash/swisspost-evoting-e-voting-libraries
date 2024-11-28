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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.validations.ActualVotingOptionsValidation;
import ch.post.it.evoting.evotinglibraries.domain.validations.WriteInValidation;

/**
 * Regroups the outputs of the ProcessPlaintexts algorithm.
 *
 * <ul>
 *     <li>L<sub>votes</sub>, the list of all selected encoded voting options. Not null.</li>
 *     <li>L<sub>decodedVotes</sub>, the list of all selected decoded voting options. Not null.</li>
 *     <li>L<sub>writeIns</sub>, the list of all selected decoded write-in votes. Not null.</li>
 * </ul>
 */
public class ProcessPlaintextsOutput {

	private final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> selectedEncodedVotingOptions;
	private final ImmutableList<ImmutableList<String>> selectedDecodedVotingOptions;
	private final ImmutableList<ImmutableList<String>> selectedDecodedWriteInVotes;

	private ProcessPlaintextsOutput(final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> selectedEncodedVotingOptions,
			final ImmutableList<ImmutableList<String>> selectedDecodedVotingOptions,
			final ImmutableList<ImmutableList<String>> selectedDecodedWriteInVotes) {
		this.selectedEncodedVotingOptions = checkNotNull(selectedEncodedVotingOptions);
		this.selectedDecodedVotingOptions = checkNotNull(selectedDecodedVotingOptions);
		this.selectedDecodedWriteInVotes = checkNotNull(selectedDecodedWriteInVotes);

		// The selected decoded voting options must be valid actual voting options.
		this.selectedDecodedVotingOptions.stream()
				.flatMap(ImmutableList::stream)
				.forEach(ActualVotingOptionsValidation::validate);

		this.selectedDecodedWriteInVotes.stream()
				.flatMap(ImmutableList::stream)
				.forEach(WriteInValidation::validate);

		checkArgument(this.selectedEncodedVotingOptions.size() == this.selectedDecodedVotingOptions.size(),
				"The size of the list of all selected encoded voting options and the size of the list of all selected decoded voting options must be equal. [L_votes_size: %s, L_decodedVotes_size: %s]",
				this.selectedEncodedVotingOptions.size(), this.selectedDecodedVotingOptions.size());

		checkArgument(this.selectedEncodedVotingOptions.size() == this.selectedDecodedWriteInVotes.size(),
				"The size of the list of all selected encodedVotingOptions voting options and the size of the list of all selected decoded write-in votes must be equal. [L_votes_size: %s, L_writeIns_size: %s]",
				this.selectedEncodedVotingOptions.size(), this.selectedDecodedWriteInVotes.size());

		// The same size for the elements of the selectedEncodedVotingOptions is guaranteed by the GroupVector object.
		checkArgument(allEqual(this.selectedDecodedVotingOptions.stream(), ImmutableList::size),
				"All selected decoded voting options must have the same size.");

		if (!this.selectedEncodedVotingOptions.isEmpty()) {
			final int encodedVotesSize = this.selectedEncodedVotingOptions.getElementSize();
			final int decodedVotesSize = this.selectedDecodedVotingOptions.get(0).size();
			checkArgument(encodedVotesSize == decodedVotesSize,
					"The size of the elements of the list of all selected encoded voting options must be equal to the size of the list of all selected decoded voting options. [encodedVotesSize: %s, decodedVotesSize: %s]",
					encodedVotesSize, decodedVotesSize);
			checkArgument(encodedVotesSize != 0, "No selected encoded or decoded voting options should be empty.");
		}
	}

	public GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> getSelectedEncodedVotingOptions() {
		return selectedEncodedVotingOptions;
	}

	public ImmutableList<ImmutableList<String>> getSelectedDecodedVotingOptions() {
		return selectedDecodedVotingOptions;
	}

	public ImmutableList<ImmutableList<String>> getSelectedDecodedWriteInVotes() {
		return selectedDecodedWriteInVotes;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final ProcessPlaintextsOutput that = (ProcessPlaintextsOutput) o;
		return Objects.equals(selectedEncodedVotingOptions, that.selectedEncodedVotingOptions) && Objects.equals(
				selectedDecodedVotingOptions, that.selectedDecodedVotingOptions) && Objects.equals(selectedDecodedWriteInVotes,
				that.selectedDecodedWriteInVotes);
	}

	@Override
	public int hashCode() {
		return Objects.hash(selectedEncodedVotingOptions, selectedDecodedVotingOptions, selectedDecodedWriteInVotes);
	}

	public static class Builder {

		private GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> selectedEncodedVotingOptions;
		private ImmutableList<ImmutableList<String>> selectedDecodedVotingOptions;
		private ImmutableList<ImmutableList<String>> selectedDecodedWriteInVotes;

		public Builder setSelectedEncodedVotingOptions(
				final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> selectedEncodedVotingOptions) {
			this.selectedEncodedVotingOptions = selectedEncodedVotingOptions;
			return this;
		}

		public Builder setSelectedDecodedVotingOptions(final ImmutableList<ImmutableList<String>> selectedDecodedVotingOptions) {
			this.selectedDecodedVotingOptions = selectedDecodedVotingOptions;
			return this;
		}

		public Builder setSelectedDecodedWriteInVotes(final ImmutableList<ImmutableList<String>> selectedDecodedWriteInVotes) {
			this.selectedDecodedWriteInVotes = selectedDecodedWriteInVotes;
			return this;
		}

		public ProcessPlaintextsOutput build() {
			return new ProcessPlaintextsOutput(selectedEncodedVotingOptions, selectedDecodedVotingOptions, selectedDecodedWriteInVotes);
		}
	}
}
