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

import static ch.post.it.evoting.evotinglibraries.domain.validations.ActualVotingOptionsValidation.validate;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants;

/**
 * Represents the primes mapping table - pTable = ((v<sub>0</sub>, p&#771;<sub>0</sub>, &#963;<sub>0</sub>, &#964;<sub>0</sub>),...,(v<sub>n-1</sub>,
 * p&#771;<sub>n-1</sub>, &#963;<sub>n-1</sub>, &#964;<sub>n-1</sub>)) - an ordered table of {@link PrimesMappingTableEntry} elements with
 * <ul>
 *     <li>Actual voting options v&#771; = (v<sub>0</sub>,...,v<sub>n-1</sub>)</li>
 *     <li>Encoded voting options p&#771; = (p&#771;<sub>0</sub>,...,p&#771;<sub>n-1</sub>)</li>
 *     <li>Semantic information &#963; = (&#963;<sub>0</sub>,...,&#963;<sub>n-1</sub>)</li>
 *     <li>Correctness information &#964; = (&#964;<sub>0</sub>,...,&#964;<sub>n-1</sub>)</li>
 * </ul>
 * This class is immutable.
 */
@JsonDeserialize(using = PrimesMappingTableDeserializer.class)
@JsonPropertyOrder({ "encryptionGroup", "pTable" })
public class PrimesMappingTable implements HashableList {

	@JsonProperty
	private GqGroup encryptionGroup;

	@JsonProperty
	private GroupVector<PrimesMappingTableEntry, GqGroup> pTable;

	@JsonCreator
	public PrimesMappingTable(
			@JsonProperty(value = "encryptionGroup")
			final GqGroup encryptionGroup,
			@JsonProperty("pTable")
			final GroupVector<PrimesMappingTableEntry, GqGroup> pTable) {
		this.encryptionGroup = checkNotNull(encryptionGroup);
		this.pTable = checkNotNull(pTable);

		checkArgument(encryptionGroup.equals(pTable.getGroup()),
				"The primes mapping table encryption group must be equal to the group of the primes mapping table entries.");
		checkArgument(!this.pTable.isEmpty(), "The primes mapping table cannot be empty.");
		checkArgument(this.pTable.size() <= VotingOptionsConstants.MAXIMUM_NUMBER_OF_VOTING_OPTIONS,
				"The primes mapping table cannot have more than omega elements. [omega: %s]",
				VotingOptionsConstants.MAXIMUM_NUMBER_OF_VOTING_OPTIONS);
	}

	/**
	 * Builds a primes mapping table based on the given list of primes mapping table entries.
	 *
	 * @param primesMappingTableEntries the list of primes mapping table entries to be built from. Must be non-null, non-empty and its encoded voting
	 *                                  options must not contain any duplicate.
	 * @throws NullPointerException     if the primes mapping table entries is null.
	 * @throws IllegalArgumentException if the encoded or actual voting options of the primes mapping table entries contain duplicates, or if the
	 *                                  given list of primes mapping table entries is empty or has more than
	 *                                  {@value VotingOptionsConstants#MAXIMUM_NUMBER_OF_VOTING_OPTIONS} elements.
	 */
	public static PrimesMappingTable from(final List<PrimesMappingTableEntry> primesMappingTableEntries) {
		checkNotNull(primesMappingTableEntries);
		final GroupVector<PrimesMappingTableEntry, GqGroup> primesMappingTableEntriesVector = GroupVector.from(primesMappingTableEntries);

		checkArgument(!primesMappingTableEntriesVector.isEmpty(), "The vector of primes mapping table entries cannot be empty.");

		checkArgument(hasNoDuplicates(primesMappingTableEntriesVector.stream()
						.map(PrimesMappingTableEntry::encodedVotingOption)
						.collect(GroupVector.toGroupVector())),
				"The primes mapping table entries contain duplicated encoded voting options.");

		checkArgument(hasNoDuplicates(primesMappingTableEntriesVector.stream()
						.map(PrimesMappingTableEntry::actualVotingOption)
						.toList()),
				"The primes mapping table entries contain duplicated actual voting options.");

		checkArgument(primesMappingTableEntriesVector.stream()
						.map(PrimesMappingTableEntry::semanticInformation)
						.anyMatch(semanticInformation -> semanticInformation.startsWith(VotingOptionType.BLANK.name())),
				"The primes mapping table entries must contain at least one blank voting option.");

		return new PrimesMappingTable(primesMappingTableEntriesVector.getGroup(), primesMappingTableEntriesVector);
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	/**
	 * Returns the number of elements in this primes mapping table.
	 *
	 * @return the number of elements in this primes mapping table.
	 */
	public int size() {
		return pTable.size();
	}

	/**
	 * Returns the i-th entry, of the primes mapping table - pTable - corresponding to the given encoded voting option.
	 *
	 * @param encodedVotingOption p&#771;<sub>i</sub>, the encoded voting option. Must be non-null.
	 * @return the i-th entry of the primes mapping table, (v<sub>i</sub>, p&#771;<sub>i</sub>, &#963;<sub>i</sub>, &#964;<sub>i</sub>).
	 * @throws NullPointerException   if the encoded voting option is null.
	 * @throws NoSuchElementException if no primes mapping table entry corresponds to the given encoded voting option.
	 */
	@JsonIgnore
	public PrimesMappingTableEntry getPrimesMappingTableEntry(final PrimeGqElement encodedVotingOption) {
		checkNotNull(encodedVotingOption);

		return pTable.stream()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.encodedVotingOption().equals(encodedVotingOption))
				.collect(MoreCollectors.onlyElement());
	}

	/**
	 * Returns the i-th entry, of the primes mapping table - pTable - corresponding to the given actual voting option.
	 *
	 * @param actualVotingOption v<sub>i</sub>, the actual voting option. Must be non-null.
	 * @return the i-th entry of the primes mapping table, (v<sub>i</sub>, p&#771;<sub>i</sub>, &#963;<sub>i</sub>, &#964;<sub>i</sub>).
	 * @throws NullPointerException     if the actual voting option is null.
	 * @throws IllegalArgumentException if the actual voting option is not in the right format.
	 * @throws NoSuchElementException   if no primes mapping table entry corresponds to the given actual voting option.
	 */
	@JsonIgnore
	public PrimesMappingTableEntry getPrimesMappingTableEntry(final String actualVotingOption) {
		validate(actualVotingOption);

		return pTable.stream()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.actualVotingOption().equals(actualVotingOption))
				.collect(MoreCollectors.onlyElement());
	}

	@JsonIgnore
	public GroupVector<PrimesMappingTableEntry, GqGroup> getPTable() {
		return pTable;
	}

	/**
	 * @return the list of correctness information of the primes mapping table.
	 */
	@JsonIgnore
	public List<String> getCiVotingOptions() {
		return pTable.stream()
				.map(PrimesMappingTableEntry::correctnessInformation)
				.toList();
	}

	@Override
	public List<Hashable> toHashableForm() {
		return List.of(encryptionGroup, pTable);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final PrimesMappingTable that = (PrimesMappingTable) o;
		return encryptionGroup.equals(that.encryptionGroup) && pTable.equals(that.pTable);
	}

	@Override
	public int hashCode() {
		return Objects.hash(encryptionGroup, pTable);
	}
}
