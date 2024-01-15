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

import static ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory.fromValue;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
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
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.FactorizeAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.DecodeWriteInsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.IntegerToWriteInAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.IsWriteInOptionAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.QuadraticResidueToWriteInAlgorithm;

/**
 * Tests of ProcessPlaintextsAlgorithm.
 */
@DisplayName("ProcessPlaintexts with")
class ProcessPlaintextsAlgorithmTest {

	private static final SecureRandom secureRandom = new SecureRandom();
	private static final Random random = RandomFactory.createRandom();
	private static final PrimesMappingTableAlgorithms primesMappingTableAlgorithms = new PrimesMappingTableAlgorithms();
	private static final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
	private static final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private static final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);

	private static ProcessPlaintextsAlgorithm processPlaintextsAlgorithm;

	private ProcessPlaintextsContext context;
	private GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes;

	private int numberOfAllowedWriteInsPlusOne;

	@BeforeAll
	static void setupAll() {
		final IntegerToWriteInAlgorithm integerToWriteInAlgorithm = new IntegerToWriteInAlgorithm();
		final QuadraticResidueToWriteInAlgorithm quadraticResidueToWriteInAlgorithm = new QuadraticResidueToWriteInAlgorithm(
				integerToWriteInAlgorithm);
		final DecodeWriteInsAlgorithm decodeWriteInsAlgorithm = new DecodeWriteInsAlgorithm(new IsWriteInOptionAlgorithm(),
				quadraticResidueToWriteInAlgorithm);
		processPlaintextsAlgorithm = new ProcessPlaintextsAlgorithm(ElGamalFactory.createElGamal(), new FactorizeAlgorithm(),
				decodeWriteInsAlgorithm, new PrimesMappingTableAlgorithms());
	}

	@BeforeEach
	void setup() {
		numberOfAllowedWriteInsPlusOne = secureRandom.nextInt(5) + 1;
		final int numberOfSelectableVotingOptions = secureRandom.nextInt(120) + 1;
		final PrimesMappingTable primesMappingTable = genPrimesMappingTable(gqGroup, numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne);
		context = new ProcessPlaintextsContext(gqGroup, electionEventId, ballotBoxId, primesMappingTable);

		final int n = secureRandom.nextInt(4) + 2;
		plaintextVotes = elGamalGenerator.genRandomMessageVector(n, numberOfAllowedWriteInsPlusOne);
	}

	@Test
	@DisplayName("valid inputs behaves as expected")
	void happyPath() {
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, 4);

		final int numberOfSelectableVotingOptions = 2;
		final int numberOfAllowedWriteInsPlusOne = 1;
		final PrimesMappingTable pTable = genPrimesMappingTable(encodedVotingOptions, numberOfSelectableVotingOptions,
				numberOfAllowedWriteInsPlusOne);
		final List<String> actualVotingOptions = pTable.getPTable().stream().map(PrimesMappingTableEntry::actualVotingOption).toList();

		final GqElement gqElement = encodedVotingOptions.get(0).multiply(encodedVotingOptions.get(1));
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(gqElement)),
				new ElGamalMultiRecipientMessage(GroupVector.of(gqElement)));

		final ProcessPlaintextsContext context = new ProcessPlaintextsContext(gqGroup, electionEventId, ballotBoxId, pTable);
		final ProcessPlaintextsOutput processPlaintextsOutput = assertDoesNotThrow(
				() -> processPlaintextsAlgorithm.processPlaintexts(context, plaintextVotes));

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
						() -> processPlaintextsAlgorithm.processPlaintexts(null, plaintextVotes)),
				() -> assertThrows(NullPointerException.class, () -> processPlaintextsAlgorithm.processPlaintexts(context, null))
		);
	}

	@Test
	@DisplayName("inputs from different groups throws an IllegalArgumentException")
	void processPlaintextsWithInputsOfDifferentGroupsThrows() {
		final GqGroup otherGqGroup = GroupTestData.getDifferentGqGroup(gqGroup);
		final PrimesMappingTable primesMappingTableFromOtherGroup = genPrimesMappingTable(otherGqGroup, 1);
		final ProcessPlaintextsContext contextFromOtherGroup = new ProcessPlaintextsContext(otherGqGroup, electionEventId, ballotBoxId,
				primesMappingTableFromOtherGroup);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(contextFromOtherGroup, plaintextVotes));

		assertEquals("The group of the plaintext votes must be equal to the encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("the number of elements in the decrypted votes not equal to number of allowed write-ins plus one throws an IllegalArgumentException")
	void processPlaintextsWithDifferentPlaintextVotesElementSizeAndDeltaHatThrows() {
		final int n = plaintextVotes.size();
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> differentElementSizePlaintextVote = elGamalGenerator.genRandomMessageVector(n,
				numberOfAllowedWriteInsPlusOne + 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(context, differentElementSizePlaintextVote));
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
				() -> processPlaintextsAlgorithm.processPlaintexts(context, singlePlaintextVotes));

		assertEquals(String.format("There must be at least two mixed votes. [N_c_hat: %s]", singlePlaintextVotes.size()),
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid vote throws an IllegalStateException")
	void processPlaintextsInvalidVoteThrows() {
		final PrimesMappingTable pTable = genPrimesMappingTable(gqGroup);
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = pTable.getPTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());

		final GqElement writeIn1 = fromValue(encodedVotingOptions.get(0).getValue(), gqGroup); // Election with write-ins - candidate 1
		final GqElement writeIn2 = fromValue(encodedVotingOptions.get(1).getValue(), gqGroup); // Election with write-ins - candidate 2
		final GqElement writeIn3 = fromValue(encodedVotingOptions.get(2).getValue(), gqGroup); // Election with write-ins - candidate 3
		final GqElement validVote = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(12)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(15)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(21)); // Variant ballot - tiebreak question 1 - YES answer
		final GqElement invalidVote = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(12)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(15)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(19)); // Variant ballot - standard question 2 - NO answer (invalid)
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote, writeIn1, writeIn2, writeIn3)),
				new ElGamalMultiRecipientMessage(GroupVector.of(invalidVote, writeIn1, writeIn2, writeIn3)));

		final List<String> blankCorrectnessInformation = primesMappingTableAlgorithms.getBlankCorrectnessInformation(pTable);
		final GroupVector<PrimeGqElement, GqGroup> invalidVoteEncodedVO = GroupVector.of(encodedVotingOptions.get(9), encodedVotingOptions.get(10),
				encodedVotingOptions.get(11), encodedVotingOptions.get(12), encodedVotingOptions.get(15), encodedVotingOptions.get(18),
				encodedVotingOptions.get(19));
		final List<String> invalidVoteActualVO = primesMappingTableAlgorithms.getActualVotingOptions(pTable, invalidVoteEncodedVO);
		final List<String> invalidVoteCI = primesMappingTableAlgorithms.getCorrectnessInformation(pTable, invalidVoteActualVO);

		final ProcessPlaintextsContext context = new ProcessPlaintextsContext(gqGroup, electionEventId, ballotBoxId, pTable);
		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(context, plaintextVotes));

		final String expected = String.format(
				"A decrypted vote contains an invalid combination of voting options. [ee: %s, bb: %s, tau_hat: %s, tau_prime: %s]",
				electionEventId, ballotBoxId, blankCorrectnessInformation, invalidVoteCI);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}
}
