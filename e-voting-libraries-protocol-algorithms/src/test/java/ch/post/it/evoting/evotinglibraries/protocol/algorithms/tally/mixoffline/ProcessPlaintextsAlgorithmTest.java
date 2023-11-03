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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableUtils.genPrimesMappingTable;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.FactorizeAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetActualVotingOptionsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetBlankCorrectnessInformationAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetDeltaHatAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetEncodedVotingOptionsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetPsiAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.GetWriteInEncodedVotingOptionsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.DecodeWriteInsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.IntegerToWriteInAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.IsWriteInOptionAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.QuadraticResidueToWriteInAlgorithm;

/**
 * Tests of ProcessPlaintextsAlgorithm.
 */
@DisplayName("ProcessPlaintexts with")
class ProcessPlaintextsAlgorithmTest {

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final GqGroup GQ_GROUP = GroupTestData.getLargeGqGroup();
	private static final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(GQ_GROUP);

	private static ProcessPlaintextsAlgorithm processPlaintextsAlgorithm;

	private GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes;

	private int numberOfAllowedWriteInsPlusOne;
	private PrimesMappingTable primesMappingTable;

	@BeforeAll
	static void setupAll() {
		final IntegerToWriteInAlgorithm integerToWriteInAlgorithm = new IntegerToWriteInAlgorithm();
		final QuadraticResidueToWriteInAlgorithm quadraticResidueToWriteInAlgorithm = new QuadraticResidueToWriteInAlgorithm(
				integerToWriteInAlgorithm);
		final DecodeWriteInsAlgorithm decodeWriteInsAlgorithm = new DecodeWriteInsAlgorithm(new IsWriteInOptionAlgorithm(),
				quadraticResidueToWriteInAlgorithm);
		final GetWriteInEncodedVotingOptionsAlgorithm getWriteInEncodedVotingOptionsAlgorithm = new GetWriteInEncodedVotingOptionsAlgorithm();
		final GetPsiAlgorithm getPsiAlgorithm = new GetPsiAlgorithm(new GetBlankCorrectnessInformationAlgorithm());
		processPlaintextsAlgorithm = new ProcessPlaintextsAlgorithm(ElGamalFactory.createElGamal(), new FactorizeAlgorithm(),
				decodeWriteInsAlgorithm, new GetEncodedVotingOptionsAlgorithm(), new GetActualVotingOptionsAlgorithm(),
				getWriteInEncodedVotingOptionsAlgorithm, getPsiAlgorithm, new GetDeltaHatAlgorithm(getWriteInEncodedVotingOptionsAlgorithm));
	}

	@BeforeEach
	void setup() {
		numberOfAllowedWriteInsPlusOne = RANDOM.nextInt(5) + 1;
		primesMappingTable = genPrimesMappingTable(GQ_GROUP, RANDOM.nextInt(120) + 1, numberOfAllowedWriteInsPlusOne);

		final int n = RANDOM.nextInt(4) + 2;
		plaintextVotes = elGamalGenerator.genRandomMessageVector(n, numberOfAllowedWriteInsPlusOne);
	}

	@Test
	@DisplayName("valid inputs behaves as expected")
	void happyPath() {
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = PrimeGqElementFactory.getSmallPrimeGroupMembers(GQ_GROUP, 4);

		final int numberOfSelectableVotingOptions = 2;
		final int numberOfAllowedWriteInsPlusOne = 1;
		final PrimesMappingTable pTable = genPrimesMappingTable(encodedVotingOptions, numberOfSelectableVotingOptions,
				numberOfAllowedWriteInsPlusOne);
		final List<String> actualVotingOptions = pTable.getPTable().stream().map(PrimesMappingTableEntry::actualVotingOption).toList();

		final GqElement gqElement = encodedVotingOptions.get(0).multiply(encodedVotingOptions.get(1));
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(gqElement)),
				new ElGamalMultiRecipientMessage(GroupVector.of(gqElement)));

		final ProcessPlaintextsOutput processPlaintextsOutput = assertDoesNotThrow(
				() -> processPlaintextsAlgorithm.processPlaintexts(GQ_GROUP, pTable, plaintextVotes));

		final GroupVector<PrimeGqElement, GqGroup> encodedVotes = encodedVotingOptions.subVector(0, 2);

		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> L_votes = GroupVector.of(encodedVotes, encodedVotes);
		final List<List<String>> L_decodedVotes = List.of(
				List.of(actualVotingOptions.get(0), actualVotingOptions.get(1)),
				List.of(actualVotingOptions.get(0), actualVotingOptions.get(1)));

		assertEquals(L_votes, processPlaintextsOutput.getSelectedEncodedVotingOptions());
		assertEquals(L_decodedVotes, processPlaintextsOutput.getSelectedDecodedVotingOptions());
		assertTrue(processPlaintextsOutput.getSelectedDecodedWriteInVotes().stream().allMatch(List::isEmpty));
	}

	@Test
	@DisplayName("null parameters throws NullPointerException")
	void processPlaintextsWithNullParametersThrows() {
		assertAll(
				() -> assertThrows(NullPointerException.class,
						() -> processPlaintextsAlgorithm.processPlaintexts(null, primesMappingTable, plaintextVotes)),
				() -> assertThrows(NullPointerException.class, () -> processPlaintextsAlgorithm.processPlaintexts(GQ_GROUP, null, plaintextVotes)),
				() -> assertThrows(NullPointerException.class,
						() -> processPlaintextsAlgorithm.processPlaintexts(GQ_GROUP, primesMappingTable, null)));
	}

	@Test
	@DisplayName("inputs from different groups throws an IllegalArgumentException")
	void processPlaintextsWithInputsOfDifferentGroupsThrows() {
		final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(GQ_GROUP);
		final PrimesMappingTable primesMappingTableFromOtherGroup = genPrimesMappingTable(otherGqGroup, 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(GQ_GROUP, primesMappingTableFromOtherGroup, plaintextVotes));

		assertEquals("The primes mapping table's entries must belong to the encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("the number of elements in the decrypted votes not equal to number of allowed write-ins plus one throws an IllegalArgumentException")
	void processPlaintextsWithDifferentPlaintextVotesElementSizeAndDeltaHatThrows() {
		final int n = plaintextVotes.size();
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> differentElementSizePlaintextVote = elGamalGenerator.genRandomMessageVector(n,
				numberOfAllowedWriteInsPlusOne + 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(GQ_GROUP, primesMappingTable, differentElementSizePlaintextVote));
		assertEquals(String.format(
				"The number of elements in the decrypted votes must be equal to the number of allowed write-ins plus one. [m_i_size: %s, delta_hat: %s]",
				numberOfAllowedWriteInsPlusOne + 1, numberOfAllowedWriteInsPlusOne), Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("fewer than two mixed votes throws an IllegalArgumentException")
	void processPlaintextsWithTooSmallPlaintextVotesThrows() {
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> singlePlaintextVotes = elGamalGenerator.genRandomMessageVector(1,
				numberOfAllowedWriteInsPlusOne);
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(GQ_GROUP, primesMappingTable, singlePlaintextVotes));

		assertEquals(String.format("There must be at least two mixed votes. [N_c_hat: %s]", singlePlaintextVotes.size()),
				Throwables.getRootCause(exception).getMessage());
	}
}
