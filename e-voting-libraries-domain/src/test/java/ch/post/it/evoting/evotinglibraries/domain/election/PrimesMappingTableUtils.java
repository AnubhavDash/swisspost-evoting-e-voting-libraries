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

import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;

public class PrimesMappingTableUtils {

	private static final Random random = RandomFactory.createRandom();

	private PrimesMappingTableUtils() {
		// Intentionally left blank.
	}

	public static PrimesMappingTable genPrimesMappingTable(final GqGroup encryptionGroup, final int numberOfSelectableVotingOptions,
			final int numberOfAllowedWriteInsPlusOne) {
		return genPrimesMappingTable(encryptionGroup, genSemanticInformation(numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne));
	}

	public static PrimesMappingTable genPrimesMappingTable(final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions,
			final int numberOfSelectableVotingOptions, final int numberOfAllowedWriteInsPlusOne) {
		final int pTableSize = encodedVotingOptions.size();
		return createPrimesMappingTable(genActualVotingOption(pTableSize), encodedVotingOptions,
				genSemanticInformation(numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne), genCorrectnessInformation(pTableSize));
	}

	public static PrimesMappingTable genPrimesMappingTable(final GqGroup encryptionGroup, final int desiredNumberOfPrimes) {
		final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = getSmallPrimeGroupMembers(encryptionGroup, desiredNumberOfPrimes);
		return genPrimesMappingTable(smallPrimeGroupMembers);
	}

	public static PrimesMappingTable genPrimesMappingTable(final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		return genPrimesMappingTable(genActualVotingOption(encodedVotingOptions.size()), encodedVotingOptions);
	}

	public static PrimesMappingTable genPrimesMappingTable(final List<String> actualVotingOptions,
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		final int pTableSize = actualVotingOptions.size();
		return createPrimesMappingTable(actualVotingOptions, encodedVotingOptions, genSemanticInformation(pTableSize),
				genCorrectnessInformation(pTableSize));
	}

	public static PrimesMappingTable genPrimesMappingTable(final GqGroup encryptionGroup, final List<String> actualVotingOptions,
			final List<String> correctnessInformation) {
		final int pTableSize = actualVotingOptions.size();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = getSmallPrimeGroupMembers(encryptionGroup, pTableSize);
		return createPrimesMappingTable(actualVotingOptions, encodedVotingOptions, genSemanticInformation(pTableSize), correctnessInformation);
	}

	public static PrimesMappingTable genPrimesMappingTable(final GqGroup encryptionGroup, final List<String> semanticInformation) {
		final int pTableSize = semanticInformation.size();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = getSmallPrimeGroupMembers(encryptionGroup, pTableSize);
		return createPrimesMappingTable(genActualVotingOption(pTableSize), encodedVotingOptions, semanticInformation,
				genCorrectnessInformation(pTableSize));
	}

	public static PrimesMappingTable createPrimesMappingTable(final List<String> actualVotingOptions,
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions, final List<String> semanticInformation,
			final List<String> correctnessInformation) {
		return PrimesMappingTable.from(IntStream.range(0, encodedVotingOptions.size())
				.mapToObj(i -> new PrimesMappingTableEntry(actualVotingOptions.get(i), encodedVotingOptions.get(i), semanticInformation.get(i),
						correctnessInformation.get(i)))
				.toList());
	}

	/**
	 * @return a {@link PrimesMappingTable} representing a simple election with write-ins and vote.
	 */
	public static PrimesMappingTable genPrimesMappingTable(final GqGroup encryptionGroup) {
		final int pTableSize = 24;
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = getSmallPrimeGroupMembers(encryptionGroup, pTableSize);

		final List<PrimesMappingTableEntry> primesMappingTableEntries = new ArrayList<>();
		primesMappingTableEntries.addAll(genPrimesMappingTableEntriesWriteIns(encodedVotingOptions));
		primesMappingTableEntries.addAll(genPrimesMappingTableEntriesVote(encodedVotingOptions.subVector(12, 24)));

		return PrimesMappingTable.from(primesMappingTableEntries);
	}

	/**
	 * @return a list of {@link PrimesMappingTableEntry} representing a simple election with write-ins. There are 12 options where 3 are write-ins and
	 * 3 are blanks.
	 */
	private static List<PrimesMappingTableEntry> genPrimesMappingTableEntriesWriteIns(
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		final String correctnessInformation = random.genRandomString(ID_LENGTH, base16Alphabet);

		return List.of(
				// Candidates.
				new PrimesMappingTableEntry("majorz_test|9bfe1f69-6d35-4966-b281-a5dc39655e3a", encodedVotingOptions.get(0),
						"NON_BLANK|Rot|Doris|Doris|1961-11-29", correctnessInformation),
				new PrimesMappingTableEntry("majorz_test|b5c605ec-9398-41d9-b934-006c548381c3", encodedVotingOptions.get(1),
						"NON_BLANK|Gelb|Henry|Henry|1954-11-29", correctnessInformation),
				new PrimesMappingTableEntry("majorz_test|8cc68a36-df81-4381-aaff-83544ffe6e6c", encodedVotingOptions.get(2),
						"NON_BLANK|Eins|Kandidat|Anton|1982-01-01", correctnessInformation),
				new PrimesMappingTableEntry("majorz_test|d396ab8f-3c5f-4a88-81bc-494dba0142873", encodedVotingOptions.get(3),
						"NON_BLANK|Zwei|Kandidat|Beat|1952-01-01", correctnessInformation),
				new PrimesMappingTableEntry("majorz_test|d113bd2d-10aa-4519-89e9-ad7b49eafa76", encodedVotingOptions.get(4),
						"NON_BLANK|Drei|Kandidat|Christine|1965-01-01", correctnessInformation),
				new PrimesMappingTableEntry("majorz_test|1da9fbd3-07a5-4d9e-b3c1-2342a07684f2", encodedVotingOptions.get(5),
						"NON_BLANK|Vier|Kandidat|Dagmar|1968-01-01", correctnessInformation),

				// Blank.
				new PrimesMappingTableEntry("1cde3adc-d3b8-3077-95b4-21ac2958a8fe", encodedVotingOptions.get(6),
						"BLANK|EMPTY_CANDIDATE_POSITION-1", correctnessInformation),
				new PrimesMappingTableEntry("79937431-0d8f-33ff-a445-3f7b757833ff", encodedVotingOptions.get(7),
						"BLANK|EMPTY_CANDIDATE_POSITION-2", correctnessInformation),
				new PrimesMappingTableEntry("3c0f7c01-4e81-34bf-aaa3-719a3e1f1a2a", encodedVotingOptions.get(8),
						"BLANK|EMPTY_CANDIDATE_POSITION-3", correctnessInformation),

				// Write-ins.
				new PrimesMappingTableEntry("WRITE_IN_1cde3adc-d3b8-3077-95b4-21ac2958a8fe", encodedVotingOptions.get(9),
						"WRITE_IN|WRITE_IN_POSITION-1", correctnessInformation),
				new PrimesMappingTableEntry("WRITE_IN_f71ffce9-78c9-3621-895b-aebcc0849ad1", encodedVotingOptions.get(10),
						"WRITE_IN|WRITE_IN_POSITION-2", correctnessInformation),
				new PrimesMappingTableEntry("WRITE_IN_ef035c34-72be-3b97-a95b-7d72ffb28f8a", encodedVotingOptions.get(11),
						"WRITE_IN|WRITE_IN_POSITION-3", correctnessInformation)
		);
	}

	/**
	 * @return a list of {@link PrimesMappingTableEntry} representing a vote. There are 12 options where 4 are blank.
	 */
	private static List<PrimesMappingTableEntry> genPrimesMappingTableEntriesVote(final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();
		final String firstQuestionCorrectnessInformation = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String firstStandardQuestionCorrectnessInformation = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String secondStandardQuestionCorrectnessInformation = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String firstTiebreakQuestionCorrectnessInformation = random.genRandomString(ID_LENGTH, base16Alphabet);

		return List.of(
				// Standard ballot - question 1.
				new PrimesMappingTableEntry("ch_test|3aa38c9e-6e93-3159-91e1-c3da90681572", encodedVotingOptions.get(0),
						"NON_BLANK|Wollen Sie den ersten Vorschlag annehmen?|Acceptez-vous la première proposition ?|accettate la prima proposta ?|acceptar l’emprima proposta ?|Ja|Oui|Si|Gea",
						firstQuestionCorrectnessInformation),
				new PrimesMappingTableEntry("ch_test|16ac94e3-0c72-3570-9df9-050ebb18a9cc", encodedVotingOptions.get(1),
						"NON_BLANK|Wollen Sie den ersten Vorschlag annehmen?|Acceptez-vous la première proposition ?|accettate la prima proposta ?|acceptar l’emprima proposta ?|Nein|Non|No|Na",
						firstQuestionCorrectnessInformation),
				new PrimesMappingTableEntry("ch_test|fbed7bf6-a7ed-3812-bb0c-22e449aa4f96", encodedVotingOptions.get(2),
						"BLANK|Wollen Sie den ersten Vorschlag annehmen?|Acceptez-vous la première proposition ?|accettate la prima proposta ?|acceptar l’emprima proposta ?|Leer|Blanc|Bianco|Vid",
						firstQuestionCorrectnessInformation),

				// Variant ballot - standard question 1.
				new PrimesMappingTableEntry("ch_test|d7a1b387-a90c-31ca-bfc2-ad038a1d9816", encodedVotingOptions.get(3),
						"NON_BLANK|Wollen Sie den Vorschlag annehmen?|Acceptez-vous la deuxième proposition ?|Accettare la seconda proposta ?|Acceptar la segunda proposta ?|Ja|Oui|Si|Gea",
						firstStandardQuestionCorrectnessInformation),
				new PrimesMappingTableEntry("ch_test|e9da718b-469e-35d4-8d7d-d6329621e755", encodedVotingOptions.get(4),
						"NON_BLANK|Wollen Sie den Vorschlag annehmen?|Acceptez-vous la deuxième proposition ?|Accettare la seconda proposta ?|Acceptar la segunda proposta ?|Nein|Non|No|Na",
						firstStandardQuestionCorrectnessInformation),
				new PrimesMappingTableEntry("ch_test|ecdbcc43-396a-348f-a671-919abfff4e12", encodedVotingOptions.get(5),
						"BLANK|Wollen Sie den Vorschlag annehmen?|Acceptez-vous la deuxième proposition ?|Accettare la seconda proposta ?|Acceptar la segunda proposta ?|Leer|Blanc|Bianco|Vid",
						firstStandardQuestionCorrectnessInformation),

				// Variant ballot - standard question 2.
				new PrimesMappingTableEntry("ch_test|d0f886b7-03a8-3d8a-9e7d-4c9bfa02ddc6", encodedVotingOptions.get(6),
						"NON_BLANK|Wollen Sie den Gegenvorschlag annehmen?|Acceptez-vous la contre proposition ?|Accettare la contra proposta ?|Acceptar la cuntra proposta ?|Ja|Oui|Si|Gea",
						secondStandardQuestionCorrectnessInformation),
				new PrimesMappingTableEntry("ch_test|562a2034-f9a8-3783-abf5-624ec5ac08be", encodedVotingOptions.get(7),
						"NON_BLANK|Wollen Sie den Gegenvorschlag annehmen?|Acceptez-vous la contre proposition ?|Accettare la contra proposta ?|Acceptar la cuntra proposta ?|Nein|Non|No|Na",
						secondStandardQuestionCorrectnessInformation),
				new PrimesMappingTableEntry("ch_test|004e5a94-c242-3ba4-837b-131b5698eaa7", encodedVotingOptions.get(8),
						"BLANK|Wollen Sie den Gegenvorschlag annehmen?|Acceptez-vous la contre proposition ?|Accettare la contra proposta ?|Acceptar la cuntra proposta ?|Leer|Blanc|Bianco|Vid",
						secondStandardQuestionCorrectnessInformation),

				// Variant ballot - tiebreak question 1.
				new PrimesMappingTableEntry("ch_test|65113930-4472-3aac-9cfd-162f501c78f5", encodedVotingOptions.get(9),
						"NON_BLANK|Bei Gleichstand: Wollen Sie den Vorschlag oder den Gegenvorschlag annehmen?|En cas d'égalité : voulez-vous accepter la proposition ou la contre-proposition ?|In caso di parità di voti: volete accettare la proposta o la controproposta?|En connex cun l’egualitad: vulais Vus acceptar la proposta u la cuntraproposta?|Initiative|Initiative|Iniziativa|Iniziativa",
						firstTiebreakQuestionCorrectnessInformation),
				new PrimesMappingTableEntry("ch_test|b4277282-00aa-3ccb-bdf2-4703ba2724e4", encodedVotingOptions.get(10),
						"NON_BLANK|Bei Gleichstand: Wollen Sie den Vorschlag oder den Gegenvorschlag annehmen?|En cas d'égalité : voulez-vous accepter la proposition ou la contre-proposition ?|In caso di parità di voti: volete accettare la proposta o la controproposta?|En connex cun l’egualitad: vulais Vus acceptar la proposta u la cuntraproposta?|Gegenentwurf|Contre-projet|Controprogetto|Cuntraproposta",
						firstTiebreakQuestionCorrectnessInformation),
				new PrimesMappingTableEntry("ch_test|e6467637-1921-3c4f-b669-88ba2f73a193", encodedVotingOptions.get(11),
						"BLANK|Bei Gleichstand: Wollen Sie den Vorschlag oder den Gegenvorschlag annehmen?|En cas d'égalité : voulez-vous accepter la proposition ou la contre-proposition ?|In caso di parità di voti: volete accettare la proposta o la controproposta?|En connex cun l’egualitad: vulais Vus acceptar la proposta u la cuntraproposta?|Leer|Blanc|Bianco|Vid",
						firstTiebreakQuestionCorrectnessInformation)
		);
	}

	private static List<String> genActualVotingOption(final int size) {
		return IntStream.range(0, size)
				.mapToObj(i -> "7a31df2c-f3fe-3187-8e3f-a88e31582a" + i)
				.toList();
	}

	private static List<String> genSemanticInformation(final int size) {
		return IntStream.range(0, size)
				.mapToObj(i -> "NON_BLANK|semantic information " + i)
				.toList();
	}

	private static List<String> genSemanticInformation(final int numberOfSelectableVotingOptions, final int numberOfAllowedWriteInsPlusOne) {
		final List<String> semanticInformation = new ArrayList<>();
		semanticInformation.addAll(IntStream.range(0, numberOfSelectableVotingOptions)
				.mapToObj(i -> "BLANK|EMPTY_CANDIDATE_POSITION-" + i)
				.toList());
		semanticInformation.addAll(IntStream.range(0, numberOfAllowedWriteInsPlusOne - 1)
				.mapToObj(i -> "WRITE_IN|WRITE_IN_POSITION-" + i)
				.toList());
		semanticInformation.addAll(IntStream.range(0, 2 * numberOfSelectableVotingOptions)
				.mapToObj(i -> "NON_BLANK|option number " + i)
				.toList());
		return semanticInformation;
	}

	private static List<String> genCorrectnessInformation(final int size) {
		final Alphabet base16Alphabet = Base16Alphabet.getInstance();

		return IntStream.range(0, size)
				.mapToObj(i -> random.genRandomString(ID_LENGTH, base16Alphabet))
				.toList();
	}
}
