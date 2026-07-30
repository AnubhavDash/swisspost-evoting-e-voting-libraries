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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.tally.mixoffline;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.math.GqElement.GqElementFactory.fromValue;
import static ch.post.it.evoting.cryptoprimitives.math.RandomFactory.createRandom;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_WRITE_IN_OPTION_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.InputStream;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamal;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalFactory;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.LatinAlphabet;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.JsonData;
import ch.post.it.evoting.cryptoprimitives.test.tools.serialization.TestParameters;
import ch.post.it.evoting.cryptoprimitives.utils.Strings;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.NumberOfSelectionsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.FactorizeAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.electoralmodel.PrimesMappingTableAlgorithms;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.DecodeWriteInsAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.IntegerToWriteInAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.IsWriteInOptionAlgorithm;
import ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins.QuadraticResidueToWriteInAlgorithm;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Tests of ProcessPlaintextsAlgorithm.
 * <ul>
 *     <li>
 *         with valid votes, it gives the expected output
 *         <ul>
 *             <li>without write-ins</li>
 *             <li>with specific write-ins</li>
 *             <li>with write-ins longer than the allowed maximum write-in length</li>
 *             <li>with random write-ins</li>
 *         </ul>
 *     </li>
 *     <li>
 *         with invalid input, it throws an exception
 *         <ul>
 *             <li>null arguments</li>
 *             <li>different groups</li>
 *             <li>unaligned sizes</li>
 *             <li>insufficient number of mixed votes</li>
 *             <li>incorrect combination of factors</li>
 *             <li>invalid combination of voting options</li>
 *         </ul>
 *     </li>
 * </ul>
 */
@SuppressWarnings("java:S117")
@DisplayName("ProcessPlaintexts with")
class ProcessPlaintextsAlgorithmTest {

	private static final SecureRandom secureRandom = new SecureRandom();
	private static final PrimesMappingTableAlgorithms primesMappingTableAlgorithms = new PrimesMappingTableAlgorithms();
	private static final GqGroup gqGroup = GroupTestData.getLargeGqGroup();
	private static final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(gqGroup);
	private static final PrimesMappingTableGenerator primesMappingTableGenerator = new PrimesMappingTableGenerator(gqGroup);

	private static ProcessPlaintextsAlgorithm processPlaintextsAlgorithm;

	private ProcessContext context;
	private GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes;

	private int numberOfAllowedWriteInsPlusOne;

	private static ProcessContext processContext(final GqGroup group, final PrimesMappingTable pTable) {
		final NumberOfSelectionsVector numberOfSelectionsVector = new NumberOfSelectionsVector(ImmutableList.of(1, 1));
		final PresentationGroupsVector presentationGroupsVector = new PresentationGroupsVector(ImmutableList.of(0, 1));
		return new ProcessContext(group, pTable, numberOfSelectionsVector, presentationGroupsVector);
	}

	@BeforeAll
	static void setupAll() {
		final IntegerToWriteInAlgorithm integerToWriteInAlgorithm = new IntegerToWriteInAlgorithm();
		final QuadraticResidueToWriteInAlgorithm quadraticResidueToWriteInAlgorithm = new QuadraticResidueToWriteInAlgorithm(
				integerToWriteInAlgorithm);
		final DecodeWriteInsAlgorithm decodeWriteInsAlgorithm = new DecodeWriteInsAlgorithm(new IsWriteInOptionAlgorithm(),
				quadraticResidueToWriteInAlgorithm);
		final ElGamal elGamal = ElGamalFactory.createElGamal();
		final FactorizeAlgorithm factorizeAlgorithm = new FactorizeAlgorithm();
		final ProcessInvalidEncodingAlgorithm processInvalidEncodingAlgorithm = new ProcessInvalidEncodingAlgorithm(primesMappingTableAlgorithms);
		processPlaintextsAlgorithm = new ProcessPlaintextsAlgorithm(elGamal, factorizeAlgorithm, decodeWriteInsAlgorithm,
				primesMappingTableAlgorithms,
				processInvalidEncodingAlgorithm);
	}

	@BeforeEach
	void setup() {
		numberOfAllowedWriteInsPlusOne = secureRandom.nextInt(5) + 1;
		final int numberOfSelectableVotingOptions = secureRandom.nextInt(MAXIMUM_SUPPORTED_NUMBER_OF_SELECTIONS) + 1;
		final PrimesMappingTable primesMappingTable = primesMappingTableGenerator.generate(numberOfSelectableVotingOptions,
				numberOfAllowedWriteInsPlusOne);
		context = processContext(gqGroup, primesMappingTable);

		final int n = secureRandom.nextInt(4) + 2;
		plaintextVotes = elGamalGenerator.genRandomMessageVector(n, numberOfAllowedWriteInsPlusOne);
	}

	@Test
	@DisplayName("valid inputs behaves as expected")
	void happyPath() {
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = PrimeGqElementFactory.getSmallPrimeGroupMembers(gqGroup, 4);

		final int selectableVotingOptions = 2;
		final int allowedWriteInsPlusOne = 1;
		final PrimesMappingTable primesMappingTable = primesMappingTableGenerator.generate(encodedVotingOptions, selectableVotingOptions,
				allowedWriteInsPlusOne);
		final ImmutableList<ActualVotingOption> actualVotingOptions = primesMappingTable.pTable().stream()
				.map(PrimesMappingTableEntry::actualVotingOption)
				.collect(toImmutableList());

		final GqElement gqElement = encodedVotingOptions.get(0).multiply(encodedVotingOptions.get(1));
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotesVector = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(gqElement)),
				new ElGamalMultiRecipientMessage(GroupVector.of(gqElement)));

		final ProcessContext processContext = processContext(gqGroup, primesMappingTable);
		final ProcessPlaintextsOutput processPlaintextsOutput = assertDoesNotThrow(
				() -> processPlaintextsAlgorithm.processPlaintexts(processContext, plaintextVotesVector));

		final GroupVector<PrimeGqElement, GqGroup> encodedVotes = encodedVotingOptions.subVector(0, 2);

		final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> listOfDecryptedVotes = GroupVector.of(encodedVotes, encodedVotes);
		final ImmutableList<ImmutableList<ActualVotingOption>> listOfDecodedVotes = ImmutableList.of(
				ImmutableList.of(actualVotingOptions.get(0), actualVotingOptions.get(1)),
				ImmutableList.of(actualVotingOptions.get(0), actualVotingOptions.get(1)));

		assertEquals(listOfDecryptedVotes, processPlaintextsOutput.getListOfDecryptedVotes());
		assertEquals(listOfDecodedVotes, processPlaintextsOutput.getListOfDecodedVotes());
		assertTrue(processPlaintextsOutput.getListOfDecodedWriteIns().stream().allMatch(ImmutableList::isEmpty));
	}

	static Stream<String> writeInsProvider() {
		return Stream.of(
				" # # # ",
				"John Doe#Jane Doe",
				"John Doe#John Doe",
				"11#John Doe",
				"0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ #'(),-./¢ŠšŽžŒœŸÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖØÙÚÛÜÝÞßàáâãäåæçèéêëìíîïðñòóôõöøùúûüýþÿ",
				"// abc def",
				"quadraticResidueToWriteInAlgorithm.quadraticResidueToWriteIn(GqElement.GqElementFactory.fromValue(BigInteger.ONE, gqGroup))",
				" ",
				"                                               ",
				// This should match the largest quadratic residue of the group.
				"Îr3AÙATqÃÊÁCÇšEóÎ8Õ Ê8úŸJáqêý6ÔÔDäŠÌûVÔžH.UÐæÚÛCéëZ/àWYFæÃ¢ÝànoêçžöòÈNZJHÚ-ý,vÍüÆÄõNDÛâUÎéËêþöÙÙbjòŠdÂEãÕ 'òÎbÌÿ3nÇÊrÏØqçôóÏ#múwÙ3SõùâÎýYDŒJ-8ŠóHYUØv2ñnXoÈaroþqlŒAçxçöûTYÀþ4ÞeuÇIöÑñÇ(ÄY99çg1œ¢uÓÎZxHð¢ TÝcŽÕ4 0UsÄÕïsKsÀñÏöSMâNŒjÃ,JôvõaŸÌŽïXÚÈ¢ãóWqxzUKÌ0SvmÄûËXs)ÙKC#1¢ZÓOæãâdEÆÔNÿîÒÛñ9eMzÃïZ-ÿÑÀÏMèß1kÑCoD-ï)ñÎ'ßsyWÎÓkHðåúa8þóCËhRNÅœÊÞ)þþÈnDîíîljŠ(.tyð4sëüEhþÕsýg 4ÈÖõq9Ý(ÓâÖBËlŸbhIûì2íDzókêzàYßëF,Påp"
		);
	}

	@ParameterizedTest
	@MethodSource("writeInsProvider")
	@DisplayName("valid decoded write-ins does not throw")
	void processPlaintextsWithValidDecodedWriteIns(final String writeIn) {
		final PrimesMappingTable pTable = primesMappingTableGenerator.generate();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = pTable.pTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());

		final GqElement writeIn1 = writeInToQuadraticResidue("WriteIn 1"); // Election with write-ins - "WriteIn 1"
		final GqElement writeIn2 = writeInToQuadraticResidue("WriteIn 2"); // Election with write-ins - "WriteIn 2"
		final GqElement writeIn3 = writeInToQuadraticResidue("WriteIn 3"); // Election with write-ins - "WriteIn 3"
		final GqElement validVote1 = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(24)); // Variant ballot - tiebreak question 1 - YES answer
		final GqElement validVote2 = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(25)); // Variant ballot - tiebreak question 1 - NO answer
		final GqElement writeInWithDash = writeInToQuadraticResidue(writeIn);
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotesVector = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote1, writeIn1, writeIn2, writeIn3)),
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote2, writeInWithDash, writeIn2, writeIn3)));

		final ProcessContext processContext = processContext(gqGroup, pTable);
		final ProcessPlaintextsOutput output = assertDoesNotThrow(
				() -> processPlaintextsAlgorithm.processPlaintexts(processContext, plaintextVotesVector));

		assertEquals(Strings.truncate(writeIn, MAXIMUM_WRITE_IN_OPTION_LENGTH),
				output.getListOfDecodedWriteIns().get(1).get(0));
	}

	@Test
	@DisplayName("dummy encoded write-ins give blank decoded write-ins")
	void processPlaintextsWithEmptyEncodedWriteIns() {
		final PrimesMappingTable pTable = primesMappingTableGenerator.generate();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = pTable.pTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());

		final GqElement validVote2 = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(25)); // Variant ballot - tiebreak question 1 - NO answer
		final GqElement dummyWriteIn = GqElement.GqElementFactory.fromValue(BigInteger.ONE, gqGroup);
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotesVector = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote2, dummyWriteIn, dummyWriteIn, dummyWriteIn)),
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote2, dummyWriteIn, dummyWriteIn, dummyWriteIn)));

		final ProcessContext processContext = processContext(gqGroup, pTable);
		final ProcessPlaintextsOutput output = assertDoesNotThrow(
				() -> processPlaintextsAlgorithm.processPlaintexts(processContext, plaintextVotesVector));

		assertEquals(ImmutableList.of(" ", " ", " "), output.getListOfDecodedWriteIns().get(0));
	}

	@Test
	@DisplayName("write-ins longer than the maximum write-in length are truncated")
	void processPlaintextsWithWriteInsLongerThanMaximumLength() {
		final PrimesMappingTable pTable = primesMappingTableGenerator.generate();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = pTable.pTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());

		final GqElement writeIn1 = fromValue(new BigInteger("46928612711058088553678383246183990336"),
				gqGroup); // Election with write-ins - "WriteIn 1"
		final GqElement writeIn2 = fromValue(new BigInteger("46928612711058088567379275583701001649"),
				gqGroup); // Election with write-ins - "WriteIn 2"
		final GqElement writeIn3 = fromValue(new BigInteger("46928612711058088581080167921218012964"),
				gqGroup); // Election with write-ins - "WriteIn 3"
		final GqElement validVote1 = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(24)); // Variant ballot - tiebreak question 1 - YES answer
		final GqElement validVote2 = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(24)); // Variant ballot - tiebreak question 1 - YES answer

		// Hardcode first character to 'a' in order to avoid '#' as first character.
		final String maximumLengthWriteIn = 'a' + createRandom().genRandomString(MAXIMUM_WRITE_IN_OPTION_LENGTH - 1, LatinAlphabet.getInstance());
		final GqElement tooLongWriteInResidue = writeInToQuadraticResidue(maximumLengthWriteIn + "a");
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotesVector = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote1, writeIn1, writeIn2, writeIn3)),
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote2, tooLongWriteInResidue, writeIn2, writeIn3)));

		final ProcessContext processContext = processContext(gqGroup, pTable);
		final ProcessPlaintextsOutput output = assertDoesNotThrow(
				() -> processPlaintextsAlgorithm.processPlaintexts(processContext, plaintextVotesVector));

		assertEquals(maximumLengthWriteIn, output.getListOfDecodedWriteIns().get(1).get(0));
	}

	@RepeatedTest(100)
	@DisplayName("random write-ins processes the plaintexts correctly")
	void processPlaintextsWithRandomWrite() {
		final PrimesMappingTable pTable = primesMappingTableGenerator.generate();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = pTable.pTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());

		final GqElement one = gqGroup.getIdentity();

		final GqElement validVote1 = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(24)); // Variant ballot - tiebreak question 1 - YES answer
		final GqElement validVote2 = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(24)); // Variant ballot - tiebreak question 1 - YES answer
		final GqElement randomWriteIn = new GqGroupGenerator(gqGroup).genMember();
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotesVector = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote1, one, one, one)),
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote2, randomWriteIn, one, one)));

		final ProcessContext processContext = processContext(gqGroup, pTable);
		assertDoesNotThrow(() -> processPlaintextsAlgorithm.processPlaintexts(processContext, plaintextVotesVector));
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
		final PrimesMappingTableGenerator otherGqGroupPrimesMappingTableGenerator = new PrimesMappingTableGenerator(otherGqGroup);
		final PrimesMappingTable primesMappingTableFromOtherGroup = otherGqGroupPrimesMappingTableGenerator.generate(1);
		final ProcessContext contextFromOtherGroup = processContext(otherGqGroup, primesMappingTableFromOtherGroup);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(contextFromOtherGroup, plaintextVotes));

		assertEquals("The context and input must have the same encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("there is more write-ins than the number of allowed write-ins plus one throws an IllegalArgumentException")
	void processPlaintextsWithMorePlaintextVotesElementSizeAndDeltaThrows() {
		final int n = plaintextVotes.size();
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> differentElementSizePlaintextVote = elGamalGenerator.genRandomMessageVector(n,
				numberOfAllowedWriteInsPlusOne + 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(context, differentElementSizePlaintextVote));
		assertEquals(String.format(
				"The number of elements in the decrypted votes must be equal to the number of allowed write-ins plus one. [m_i_size: %s, delta: %s]",
				numberOfAllowedWriteInsPlusOne + 1, numberOfAllowedWriteInsPlusOne), Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("there is fewer write-ins than the number of allowed write-ins plus one throws an IllegalArgumentException")
	void processPlaintextsWithLessPlaintextVotesElementSizeAndDeltaThrows() {
		// Abort test if there is only one write-in.
		assumeTrue(numberOfAllowedWriteInsPlusOne > 1);

		final int n = plaintextVotes.size();
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> differentElementSizePlaintextVote = elGamalGenerator.genRandomMessageVector(n,
				numberOfAllowedWriteInsPlusOne - 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(context, differentElementSizePlaintextVote));
		assertEquals(String.format(
				"The number of elements in the decrypted votes must be equal to the number of allowed write-ins plus one. [m_i_size: %s, delta: %s]",
				numberOfAllowedWriteInsPlusOne - 1, numberOfAllowedWriteInsPlusOne), Throwables.getRootCause(exception).getMessage());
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

	static Stream<Arguments> invalidFactorizationProvider() {
		final PrimesMappingTable pTable = primesMappingTableGenerator.generate();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = pTable.pTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());
		final GqElement tooFewFactorsVote = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)); // Variant ballot - standard question 2 - YES answer

		final GqElement tooManyFactorsVote = tooFewFactorsVote
				.multiply(encodedVotingOptions.get(24)) // Variant ballot - tiebreak question 1 - YES answer
				.multiply(encodedVotingOptions.get(26)); // Variant ballot - tiebreak question 1 - BLANK answer

		final GqElement duplicateFactorsVote = tooFewFactorsVote.multiply(encodedVotingOptions.get(9));

		final GqElement remainderVote = tooFewFactorsVote
				.multiply(encodedVotingOptions.get(25)) // Variant ballot - tiebreak question 1 - NO answer
				.multiply(gqGroup.getGenerator());

		return Stream.of(
				Arguments.of(tooFewFactorsVote,
						String.format("The actual number of prime factors does not match the expected number of factors psi. [i: %s, psi: %s]",
								6, primesMappingTableAlgorithms.getPsi(pTable))),
				Arguments.of(tooManyFactorsVote,
						String.format("The actual number of prime factors does not match the expected number of factors psi. [i: %s, psi: %s]",
								8, primesMappingTableAlgorithms.getPsi(pTable))),
				Arguments.of(duplicateFactorsVote,
						String.format("The actual number of prime factors does not match the expected number of factors psi. [i: %s, psi: %s]",
								6, primesMappingTableAlgorithms.getPsi(pTable))),
				Arguments.of(remainderVote,
						String.format("The message x could not be factorized using the provided encoding primes. [x: %s, p_tilde: %s]", remainderVote,
								encodedVotingOptions))
		);
	}

	@ParameterizedTest
	@MethodSource("invalidFactorizationProvider")
	@DisplayName("vote where the product of primes misses a prime factor throws an IllegalStateException")
	void processPlaintextsWithMissingFactors(final GqElement invalidVote, final String errorMessage) {
		final PrimesMappingTable pTable = primesMappingTableGenerator.generate();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = pTable.pTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());

		final GqElement writeIn1 = fromValue(new BigInteger("46928612711058088553678383246183990336"),
				gqGroup); // Election with write-ins - "WriteIn 1"
		final GqElement writeIn2 = fromValue(new BigInteger("46928612711058088567379275583701001649"),
				gqGroup); // Election with write-ins - "WriteIn 2"
		final GqElement writeIn3 = fromValue(new BigInteger("46928612711058088581080167921218012964"),
				gqGroup); // Election with write-ins - "WriteIn 3"
		final GqElement validVote = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(24)); // Variant ballot - tiebreak question 1 - YES answer
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotesVector = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote, writeIn1, writeIn2, writeIn3)),
				new ElGamalMultiRecipientMessage(GroupVector.of(invalidVote, writeIn1, writeIn2, writeIn3)));

		final ProcessContext processContext = processContext(gqGroup, pTable);
		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(processContext, plaintextVotesVector));

		assertEquals(errorMessage, Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("invalid combination of voting options throws an IllegalStateException")
	void processPlaintextsInvalidVoteThrows() {
		final PrimesMappingTable pTable = primesMappingTableGenerator.generate();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = pTable.pTable().stream()
				.map(PrimesMappingTableEntry::encodedVotingOption)
				.collect(GroupVector.toGroupVector());

		final GqElement writeIn1 = writeInToQuadraticResidue("WriteIn 1"); // Election with write-ins - "WriteIn 1"
		final GqElement writeIn2 = writeInToQuadraticResidue("WriteIn 2"); // Election with write-ins - "WriteIn 2"
		final GqElement writeIn3 = writeInToQuadraticResidue("WriteIn 3"); // Election with write-ins - "WriteIn 3"
		final GqElement validVote = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(24)); // Variant ballot - tiebreak question 1 - YES answer
		final GqElement invalidVote = encodedVotingOptions.get(9) // Write-in
				.multiply(encodedVotingOptions.get(10)) // Write-in
				.multiply(encodedVotingOptions.get(11)) // Write-in
				.multiply(encodedVotingOptions.get(15)) // Standard ballot - question 1 - YES answer
				.multiply(encodedVotingOptions.get(18)) // Variant ballot - standard question 1 - YES answer
				.multiply(encodedVotingOptions.get(21)) // Variant ballot - standard question 2 - YES answer
				.multiply(encodedVotingOptions.get(22)); // Variant ballot - standard question 2 - NO answer (invalid)
		final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotesVector = GroupVector.of(
				new ElGamalMultiRecipientMessage(GroupVector.of(validVote, writeIn1, writeIn2, writeIn3)),
				new ElGamalMultiRecipientMessage(GroupVector.of(invalidVote, writeIn1, writeIn2, writeIn3)));

		final ImmutableList<CorrectnessInformation> blankCorrectnessInformation = primesMappingTableAlgorithms.getBlankCorrectnessInformation(pTable);
		final GroupVector<PrimeGqElement, GqGroup> invalidVoteEncodedVO = GroupVector.of(encodedVotingOptions.get(9), encodedVotingOptions.get(10),
				encodedVotingOptions.get(11), encodedVotingOptions.get(15), encodedVotingOptions.get(18), encodedVotingOptions.get(21),
				encodedVotingOptions.get(22));
		final ImmutableList<ActualVotingOption> invalidVoteActualVO = primesMappingTableAlgorithms.getActualVotingOptions(pTable,
				invalidVoteEncodedVO);
		final ImmutableList<CorrectnessInformation> invalidVoteCI = primesMappingTableAlgorithms.getCorrectnessInformation(pTable,
				invalidVoteActualVO);

		final ProcessContext processContext = processContext(gqGroup, pTable);
		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> processPlaintextsAlgorithm.processPlaintexts(processContext, plaintextVotesVector));

		final String expected = String.format(
				"A decrypted vote contains an invalid combination of voting options. [tau_hat: %s, tau_prime: %s]", blankCorrectnessInformation,
				invalidVoteCI);
		assertEquals(expected, Throwables.getRootCause(exception).getMessage());
	}

	static Stream<Arguments> jsonFileArgumentProvider() {
		final InputStream inputStream = ProcessPlaintextsAlgorithm.class.getResourceAsStream("/process-plaintexts.json");

		final JsonMapper mapper = DomainJsonMapper.getNewInstance();
		final ImmutableList<TestParameters> parametersList = ImmutableList.of(
				mapper.readValue(inputStream, TestParameters[].class));

		return parametersList.stream().parallel().map(testParameters -> {
			try {
				// Context.
				final JsonData context = testParameters.getContext();
				final GqGroup encryptionGroup = mapper.readValue(context.getJsonData("encryptionGroup").jsonNode().toString(), GqGroup.class);
				final PrimesMappingTable primesMappingTable = mapper.readerFor(PrimesMappingTable.class)
						.withAttribute("group", encryptionGroup)
						.readValue(context.getJsonData("primesMappingTable").jsonNode().toString());
				final NumberOfSelectionsVector numberOfSelectionsVector = new NumberOfSelectionsVector(
						ImmutableList.of(mapper.readerForArrayOf(Integer.class)
								.readValue(context.getJsonData("numberOfSelectionsVector").jsonNode())));
				final PresentationGroupsVector presentationGroupsVector = new PresentationGroupsVector(
						ImmutableList.of(mapper.readerForArrayOf(Integer.class)
								.readValue(context.getJsonData("presentationGroupsVector").jsonNode())));

				final ProcessContext processContext = new ProcessContext(encryptionGroup, primesMappingTable, numberOfSelectionsVector,
						presentationGroupsVector);

				// Input.
				final JsonData input = testParameters.getInput();
				final List<ElGamalMultiRecipientMessage> plaintextVotesList = List.of(mapper.readerForArrayOf(ElGamalMultiRecipientMessage.class)
						.withAttribute("group", encryptionGroup)
						.readValue(input.getJsonData("plaintextVotes").jsonNode()));
				final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes = GroupVector.from(plaintextVotesList);

				// Output.
				final JsonData output = testParameters.getOutput();

				final JsonNode selectedEncodedVotingOptionsNodes = output.getJsonData("selectedEncodedVotingOptions").jsonNode();
				final GroupVector<GroupVector<PrimeGqElement, GqGroup>, GqGroup> selectedEncodedVotingOptions = selectedEncodedVotingOptionsNodes.values()
						.stream()
						.map(selectedEncodeVotingOptionsNode -> (PrimeGqElement[]) mapper.readerForArrayOf(PrimeGqElement.class)
								.withAttribute("group", encryptionGroup)
								.readValue(selectedEncodeVotingOptionsNode))
						.map(Arrays::asList)
						.map(GroupVector::from)
						.collect(GroupVector.toGroupVector());
				final JsonNode selectedDecodedVotingOptionsNodes = output.getJsonData("selectedDecodedVotingOptions").jsonNode();
				final ImmutableList<ImmutableList<ActualVotingOption>> selectedDecodedVotingOptions = selectedDecodedVotingOptionsNodes.values()
						.stream()
						.map(selectedDecodeVotingOptionsNode -> (String[]) mapper.readerForArrayOf(String.class)
								.readValue(selectedDecodeVotingOptionsNode))
						.map(Arrays::asList)
						.map(ImmutableList::from)
						.map(actualVotingOptions -> actualVotingOptions.stream().map(ActualVotingOption::new)
								.collect(ImmutableList.toImmutableList()))
						.collect(ImmutableList.toImmutableList());
				final JsonNode selectedDecodedWriteInVotesNodes = output.getJsonData("selectedDecodedWriteInVotes").jsonNode();
				final ImmutableList<ImmutableList<String>> selectedDecodedWriteInVotes = selectedDecodedWriteInVotesNodes.values().stream()
						.map(selectedDecodedWriteInVotesNode -> (String[]) mapper.readerForArrayOf(String.class)
								.readValue(selectedDecodedWriteInVotesNode))
						.map(Arrays::asList)
						.map(ImmutableList::from)
						.collect(ImmutableList.toImmutableList());

				final ProcessPlaintextsOutput processPlaintextsOutput = new ProcessPlaintextsOutput.Builder()
						.setListOfDecryptedVotes(selectedEncodedVotingOptions)
						.setListOfDecodedVotes(selectedDecodedVotingOptions)
						.setListOfDecodedWriteIns(selectedDecodedWriteInVotes)
						.build();

				return Arguments.of(processContext, plaintextVotes, processPlaintextsOutput, testParameters.getDescription());
			} catch (final Exception e) {
				throw new RuntimeException("Failed to read json test file.", e);
			}
		});
	}

	@ParameterizedTest
	@DisplayName("processPlaintexts with real values gives expected result")
	@MethodSource("jsonFileArgumentProvider")
	void realValuesDoesNotThrow(final ProcessContext context, final GroupVector<ElGamalMultiRecipientMessage, GqGroup> plaintextVotes,
			final ProcessPlaintextsOutput expected, final String description) {
		final ProcessPlaintextsOutput output = processPlaintextsAlgorithm.processPlaintexts(context, plaintextVotes);
		assertEquals(expected, output, String.format("assertion failed for: %s", description));
	}

	@SuppressWarnings("java:S117")
	private GqElement writeInToQuadraticResidue(final String s) {
		final LatinAlphabet ALatin = LatinAlphabet.getInstance();

		final BigInteger a = BigInteger.valueOf(ALatin.size());

		BigInteger x = BigInteger.ZERO;
		for (final char c : s.toCharArray()) {
			final int b = ALatin.indexOf(String.valueOf(c));
			x = x.multiply(a).add(BigInteger.valueOf(b));
		}
		return GqElement.GqElementFactory.fromSquareRoot(x, gqGroup);
	}

}
