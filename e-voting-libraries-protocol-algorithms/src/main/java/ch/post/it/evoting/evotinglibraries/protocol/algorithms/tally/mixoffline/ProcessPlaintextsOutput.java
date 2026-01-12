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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Objects;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.validations.WriteInValidation;

/**
 * Regroups the outputs of the ProcessPlaintexts algorithm.
 *
 * <ul>
 *     <li>L<sub>votes</sub>, the list of decrypted votes. Not null.</li>
 *     <li>L<sub>decodedVotes</sub>, the list of decoded votes. Not null.</li>
 *     <li>L<sub>writeIns</sub>, the list of decoded write-ins. Not null.</li>
 * </ul>
 */
public class ProcessPlaintextsOutput {

	private final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> listOfDecryptedVotes;
	private final ImmutableList<ImmutableList<ActualVotingOption>> listOfDecodedVotes;
	private final ImmutableList<ImmutableList<String>> listOfDecodedWriteIns;

	private ProcessPlaintextsOutput(final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> listOfDecryptedVotes,
			final ImmutableList<ImmutableList<ActualVotingOption>> listOfDecodedVotes,
			final ImmutableList<ImmutableList<String>> listOfDecodedWriteIns) {
		this.listOfDecryptedVotes = checkNotNull(listOfDecryptedVotes);
		this.listOfDecodedVotes = checkNotNull(listOfDecodedVotes);
		this.listOfDecodedWriteIns = checkNotNull(listOfDecodedWriteIns);

		// The constructor of ActualVotingOption ensures the selected decoded voting options are valid actual voting options.

		this.listOfDecodedWriteIns.stream()
				.flatMap(ImmutableList::stream)
				.forEach(WriteInValidation::validate);

		checkArgument(this.listOfDecryptedVotes.size() == this.listOfDecodedVotes.size(),
				"The size of the list of decrypted votes and the size of the list of decoded votes must be equal. [L_votes_size: %s, L_decodedVotes_size: %s]",
				this.listOfDecryptedVotes.size(), this.listOfDecodedVotes.size());

		checkArgument(this.listOfDecryptedVotes.size() == this.listOfDecodedWriteIns.size(),
				"The size of the list of decrypted votes and the size of the list of decoded write-ins must be equal. [L_votes_size: %s, L_writeIns_size: %s]",
				this.listOfDecryptedVotes.size(), this.listOfDecodedWriteIns.size());

		// The same size for the elements of the listOfDecryptedVotes is guaranteed by the GroupVector object.
		checkArgument(allEqual(this.listOfDecodedVotes.stream(), ImmutableList::size),
				"All decoded votes must have the same size.");

		if (!this.listOfDecryptedVotes.isEmpty()) {
			final int decryptedVotesSize = this.listOfDecryptedVotes.getElementSize();
			final int decodedVotesSize = this.listOfDecodedVotes.get(0).size();
			checkArgument(decryptedVotesSize == decodedVotesSize,
					"The size of the elements of the list of decrypted votes must be equal to the size of the list of decoded votes. [decryptedVotesSize: %s, decodedVotesSize: %s]",
					decryptedVotesSize, decodedVotesSize);
			checkArgument(decryptedVotesSize != 0, "No decrypted votes or decoded votes should be empty.");
		}

		checkArgument(this.listOfDecodedWriteIns.stream()
						.allMatch(decodedWriteIn -> decodedWriteIn.size() <= MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS),
				"The number of write-in voting options must not exceed %s.", MAXIMUM_SUPPORTED_NUMBER_OF_WRITE_INS);

	}

	public GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> getListOfDecryptedVotes() {
		return listOfDecryptedVotes;
	}

	public ImmutableList<ImmutableList<ActualVotingOption>> getListOfDecodedVotes() {
		return listOfDecodedVotes;
	}

	public ImmutableList<ImmutableList<String>> getListOfDecodedWriteIns() {
		return listOfDecodedWriteIns;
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
		return Objects.equals(listOfDecryptedVotes, that.listOfDecryptedVotes) && Objects.equals(
				listOfDecodedVotes, that.listOfDecodedVotes) && Objects.equals(listOfDecodedWriteIns,
				that.listOfDecodedWriteIns);
	}

	@Override
	public int hashCode() {
		return Objects.hash(listOfDecryptedVotes, listOfDecodedVotes, listOfDecodedWriteIns);
	}

	public static class Builder {

		private GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> listOfDecryptedVotes;
		private ImmutableList<ImmutableList<ActualVotingOption>> listOfDecodedVotes;
		private ImmutableList<ImmutableList<String>> listOfDecodedWriteIns;

		public Builder setListOfDecryptedVotes(
				final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> listOfDecryptedVotes) {
			this.listOfDecryptedVotes = listOfDecryptedVotes;
			return this;
		}

		public Builder setListOfDecodedVotes(final ImmutableList<ImmutableList<ActualVotingOption>> listOfDecodedVotes) {
			this.listOfDecodedVotes = listOfDecodedVotes;
			return this;
		}

		public Builder setListOfDecodedWriteIns(final ImmutableList<ImmutableList<String>> listOfDecodedWriteIns) {
			this.listOfDecodedWriteIns = listOfDecodedWriteIns;
			return this;
		}

		public ProcessPlaintextsOutput build() {
			return new ProcessPlaintextsOutput(listOfDecryptedVotes, listOfDecodedVotes, listOfDecodedWriteIns);
		}
	}
}
