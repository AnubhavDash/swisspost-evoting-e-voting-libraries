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
package ch.post.it.evoting.evotinglibraries.domain.election.generators;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getAbstentionPositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getAnswerActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getBlankCandidatePositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getCandidateActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption.getWriteInPositionActualVotingOption;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getAnswerCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getBlankCandidatePositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getCandidateCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation.getWriteInPositionCorrectnessInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getAbstentionPositionSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getAnswerSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getBlankCandidatePositionSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getCandidateSemanticInformation;
import static ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation.getWriteInPositionSemanticInformation;

import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.ActualVotingOption;
import ch.post.it.evoting.evotinglibraries.domain.election.CorrectnessInformation;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.election.SemanticInformation;

public class PrimesMappingTableGenerator {

	private final GqGroup encryptionGroup;

	public PrimesMappingTableGenerator(final GqGroup encryptionGroup) {
		this.encryptionGroup = encryptionGroup;
	}

	public PrimesMappingTableGenerator() {
		this(GroupTestData.getLargeGqGroup());
	}

	public PrimesMappingTable generate(final int numberOfSelectableVotingOptions, final int numberOfAllowedWriteInsPlusOne) {
		return generate(generateSemanticInformation(numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne));
	}

	public PrimesMappingTable generate(final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions,
			final int numberOfSelectableVotingOptions, final int numberOfAllowedWriteInsPlusOne) {
		final int pTableSize = encodedVotingOptions.size();
		return generate(generateActualVotingOption(pTableSize), encodedVotingOptions,
				generateSemanticInformation(numberOfSelectableVotingOptions, numberOfAllowedWriteInsPlusOne),
				generateCorrectnessInformation(pTableSize));
	}

	public PrimesMappingTable generate(final int desiredNumberOfPrimes) {
		final GroupVector<PrimeGqElement, GqGroup> smallPrimeGroupMembers = getSmallPrimeGroupMembers(encryptionGroup, desiredNumberOfPrimes);
		return generate(smallPrimeGroupMembers);
	}

	public PrimesMappingTable generate(final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		return generate(generateActualVotingOption(encodedVotingOptions.size()), encodedVotingOptions);
	}

	public PrimesMappingTable generate(final ImmutableList<ActualVotingOption> actualVotingOptions,
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		final int pTableSize = actualVotingOptions.size();
		return generate(actualVotingOptions, encodedVotingOptions, generateSemanticInformation(pTableSize),
				generateCorrectnessInformation(pTableSize));
	}

	public PrimesMappingTable generate(final ImmutableList<ActualVotingOption> actualVotingOptions,
			final ImmutableList<CorrectnessInformation> correctnessInformation) {
		final int pTableSize = actualVotingOptions.size();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = getSmallPrimeGroupMembers(encryptionGroup, pTableSize);
		return generate(actualVotingOptions, encodedVotingOptions, generateSemanticInformation(pTableSize), correctnessInformation);
	}

	public PrimesMappingTable generate(final ImmutableList<SemanticInformation> semanticInformation) {
		final int pTableSize = semanticInformation.size();
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = getSmallPrimeGroupMembers(encryptionGroup, pTableSize);
		return generate(generateActualVotingOption(pTableSize), encodedVotingOptions, semanticInformation,
				generateCorrectnessInformation(pTableSize));
	}

	public PrimesMappingTable generate(final ImmutableList<ActualVotingOption> actualVotingOptions,
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions, final ImmutableList<SemanticInformation> semanticInformation,
			final ImmutableList<CorrectnessInformation> correctnessInformation) {
		return PrimesMappingTable.from(IntStream.range(0, encodedVotingOptions.size())
				.mapToObj(i -> new PrimesMappingTableEntry(actualVotingOptions.get(i), encodedVotingOptions.get(i), semanticInformation.get(i),
						correctnessInformation.get(i)))
				.collect(toImmutableList()));
	}

	/**
	 * @return a {@link PrimesMappingTable} representing a simple election with write-ins, abstentions and vote.
	 */
	public PrimesMappingTable generate() {
		final int pTableSize = 27;
		final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions = getSmallPrimeGroupMembers(encryptionGroup, pTableSize);

		final ImmutableList<PrimesMappingTableEntry> primesMappingTableEntries = Stream.concat(
				generatePrimesMappingTableEntriesWriteIns(encodedVotingOptions).stream(),
				generatePrimesMappingTableEntriesVote(encodedVotingOptions.subVector(15, 27)).stream()
		).collect(toImmutableList());

		return PrimesMappingTable.from(primesMappingTableEntries);
	}

	/**
	 * @return a list of {@link PrimesMappingTableEntry} representing a simple election with write-ins. There are 15 options where 3 are blank,
	 * 3 are write-ins and 3 are abstentions.
	 */
	private ImmutableList<PrimesMappingTableEntry> generatePrimesMappingTableEntriesWriteIns(
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		final String electionIdentifier = "majorz_test";
		final String presentationGroupIdentifier = "pg_test";

		return ImmutableList.of(
				// Candidates.
				new PrimesMappingTableEntry(
						getCandidateActualVotingOption(electionIdentifier, "9bfe1f69-6d35-4966-b281-a5dc39655e3a", 0),
						encodedVotingOptions.get(0),
						getCandidateSemanticInformation("Rot", "Doris", "1961-11-29"),
						getCandidateCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getCandidateActualVotingOption(electionIdentifier, "b5c605ec-9398-41d9-b934-006c548381c3", 0),
						encodedVotingOptions.get(1),
						getCandidateSemanticInformation("Gelb", "Henry", "1954-11-29"),
						getCandidateCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getCandidateActualVotingOption(electionIdentifier, "8cc68a36-df81-4381-aaff-83544ffe6e6c", 0),
						encodedVotingOptions.get(2),
						getCandidateSemanticInformation("Eins", "Anton", "1982-01-01"),
						getCandidateCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getCandidateActualVotingOption(electionIdentifier, "d396ab8f-3c5f-4a88-81bc-494dba0142873", 0),
						encodedVotingOptions.get(3),
						getCandidateSemanticInformation("Zwei", "Beat", "1952-01-01"),
						getCandidateCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getCandidateActualVotingOption(electionIdentifier, "d113bd2d-10aa-4519-89e9-ad7b49eafa76", 0),
						encodedVotingOptions.get(4),
						getCandidateSemanticInformation("Drei", "Christine", "1965-01-01"),
						getCandidateCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getCandidateActualVotingOption(electionIdentifier, "1da9fbd3-07a5-4d9e-b3c1-2342a07684f2", 0),
						encodedVotingOptions.get(5),
						getCandidateSemanticInformation("Vier", "Dagmar", "1968-01-01"),
						getCandidateCorrectnessInformation(electionIdentifier)
				),

				// Blank.
				new PrimesMappingTableEntry(getBlankCandidatePositionActualVotingOption(electionIdentifier, "1cde3adc-d3b8-3077-95b4-21ac2958a8fe"),
						encodedVotingOptions.get(6),
						getBlankCandidatePositionSemanticInformation(1),
						getBlankCandidatePositionCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getBlankCandidatePositionActualVotingOption(electionIdentifier, "79937431-0d8f-33ff-a445-3f7b757833ff"),
						encodedVotingOptions.get(7),
						getBlankCandidatePositionSemanticInformation(2),
						getBlankCandidatePositionCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getBlankCandidatePositionActualVotingOption(electionIdentifier, "3c0f7c01-4e81-34bf-aaa3-719a3e1f1a2a"),
						encodedVotingOptions.get(8),
						getBlankCandidatePositionSemanticInformation(3),
						getBlankCandidatePositionCorrectnessInformation(electionIdentifier)
				),

				// Write-ins.
				new PrimesMappingTableEntry(
						getWriteInPositionActualVotingOption(electionIdentifier, "2cde3adc-d3b8-3077-95b4-21ac2958a8fe"),
						encodedVotingOptions.get(9),
						getWriteInPositionSemanticInformation(1),
						getWriteInPositionCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getWriteInPositionActualVotingOption(electionIdentifier, "f71ffce9-78c9-3621-895b-aebcc0849ad1"),
						encodedVotingOptions.get(10),
						getWriteInPositionSemanticInformation(2),
						getWriteInPositionCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getWriteInPositionActualVotingOption(electionIdentifier, "ef035c34-72be-3b97-a95b-7d72ffb28f8a"),
						encodedVotingOptions.get(11),
						getWriteInPositionSemanticInformation(3),
						getWriteInPositionCorrectnessInformation(electionIdentifier)
				),

				// Abstentions.
				new PrimesMappingTableEntry(
						getAbstentionPositionActualVotingOption(presentationGroupIdentifier, "34de3adc-hd8s-9304-1439-35gh2947abdg"),
						encodedVotingOptions.get(12),
						getAbstentionPositionSemanticInformation(1, 1),
						getCandidateCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAbstentionPositionActualVotingOption(presentationGroupIdentifier, "561jdoe5-83j7-9274-283g-ahdbf8372hd7"),
						encodedVotingOptions.get(13),
						getAbstentionPositionSemanticInformation(1, 2),
						getCandidateCorrectnessInformation(electionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAbstentionPositionActualVotingOption(presentationGroupIdentifier, "28366n83-08dd-7d89-b35d-1c23kkg43g3f"),
						encodedVotingOptions.get(14),
						getAbstentionPositionSemanticInformation(1, 3),
						getCandidateCorrectnessInformation(electionIdentifier)
				)
		);
	}

	/**
	 * @return a list of {@link PrimesMappingTableEntry} representing a vote. There are 12 options where 4 are blank.
	 */
	private ImmutableList<PrimesMappingTableEntry> generatePrimesMappingTableEntriesVote(
			final GroupVector<PrimeGqElement, GqGroup> encodedVotingOptions) {
		final String firstBallotQuestionIdentifier = "806f52e6-9d49-4906-b2a8-7c89dfdf53e2";
		final ImmutableList<String> firstBallotQuestionDescription = ImmutableList.of(
				"Wollen Sie den ersten Vorschlag annehmen?",
				"Acceptez-vous la première proposition ?",
				"accettate la prima proposta ?",
				"acceptar l’emprima proposta ?"
		);

		final String secondBallotFirstStandardQuestionIdentifier = "16f99be5-0ce6-4a81-ae8b-1817ceecaebc";
		final ImmutableList<String> secondBallotFirstStandardQuestionDescription = ImmutableList.of(
				"Wollen Sie den Vorschlag annehmen?",
				"Acceptez-vous la deuxième proposition ?",
				"Accettare la seconda proposta ?",
				"Acceptar la segunda proposta ?"
		);

		final String secondBallotSecondStandardQuestionIdentifier = "b173aebb-7b2c-476a-97fa-c81d640e498a";
		final ImmutableList<String> secondBallotSecondStandardQuestionDescription = ImmutableList.of(
				"Wollen Sie den Gegenvorschlag annehmen?",
				"Acceptez-vous la contre proposition ?",
				"Accettare la contra proposta ?",
				"Acceptar la cuntra proposta ?"
		);

		final String secondBallotTiebreakQuestionIdentifier = "1129f74b-1e49-4636-9731-84dba618bec6";
		final ImmutableList<String> secondBallotTiebreakQuestionDescription = ImmutableList.of(
				"Bei Gleichstand: Wollen Sie den Vorschlag oder den Gegenvorschlag annehmen?",
				"En cas d'égalité : voulez-vous accepter la proposition ou la contre-proposition ?",
				"In caso di parità di voti: volete accettare la proposta o la controproposta?",
				"En connex cun l’egualitad: vulais Vus acceptar la proposta u la cuntraproposta?"
		);

		final ImmutableList<ImmutableList<String>> standardQuestionAnswerDescription = ImmutableList.of(
				ImmutableList.of("Ja", "Oui", "Si", "Gea"),
				ImmutableList.of("Nein", "Non", "No", "Na")
		);
		final ImmutableList<ImmutableList<String>> tiebreakQuestionAnswerDescription = ImmutableList.of(
				ImmutableList.of("Initiative", "Initiative", "Iniziativa", "Iniziativa"),
				ImmutableList.of("Gegenentwurf", "Contre-projet", "Controprogetto", "Cuntraproposta")
		);
		final ImmutableList<String> blankAnswerDescription = ImmutableList.of("Leer", "Blanc", "Bianco", "Vid");

		return ImmutableList.of(
				// Standard ballot - question 1.
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(firstBallotQuestionIdentifier, "3aa38c9e-6e93-3159-91e1-c3da90681572"),
						encodedVotingOptions.get(0),
						getAnswerSemanticInformation(false, firstBallotQuestionDescription, Function.identity(),
								standardQuestionAnswerDescription.getFirst(),
								Function.identity()),
						getAnswerCorrectnessInformation(firstBallotQuestionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(firstBallotQuestionIdentifier, "16ac94e3-0c72-3570-9df9-050ebb18a9cc"),
						encodedVotingOptions.get(1),
						getAnswerSemanticInformation(false, firstBallotQuestionDescription, Function.identity(),
								standardQuestionAnswerDescription.get(1),
								Function.identity()),
						getAnswerCorrectnessInformation(firstBallotQuestionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(firstBallotQuestionIdentifier, "fbed7bf6-a7ed-3812-bb0c-22e449aa4f96"),
						encodedVotingOptions.get(2),
						getAnswerSemanticInformation(true, firstBallotQuestionDescription, Function.identity(), blankAnswerDescription,
								Function.identity()),
						getAnswerCorrectnessInformation(firstBallotQuestionIdentifier)
				),

				// Variant ballot - standard question 1.
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(secondBallotFirstStandardQuestionIdentifier, "d7a1b387-a90c-31ca-bfc2-ad038a1d9816"),
						encodedVotingOptions.get(3),
						getAnswerSemanticInformation(false, secondBallotFirstStandardQuestionDescription, Function.identity(),
								standardQuestionAnswerDescription.getFirst(), Function.identity()),
						getAnswerCorrectnessInformation(secondBallotFirstStandardQuestionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(secondBallotFirstStandardQuestionIdentifier, "e9da718b-469e-35d4-8d7d-d6329621e755"),
						encodedVotingOptions.get(4),
						getAnswerSemanticInformation(false, secondBallotFirstStandardQuestionDescription, Function.identity(),
								standardQuestionAnswerDescription.get(1), Function.identity()),
						getAnswerCorrectnessInformation(secondBallotFirstStandardQuestionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(secondBallotFirstStandardQuestionIdentifier, "ecdbcc43-396a-348f-a671-919abfff4e12"),
						encodedVotingOptions.get(5),
						getAnswerSemanticInformation(true, secondBallotFirstStandardQuestionDescription, Function.identity(), blankAnswerDescription,
								Function.identity()),
						getAnswerCorrectnessInformation(secondBallotFirstStandardQuestionIdentifier)
				),

				// Variant ballot - standard question 2.
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(secondBallotSecondStandardQuestionIdentifier, "d0f886b7-03a8-3d8a-9e7d-4c9bfa02ddc6"),
						encodedVotingOptions.get(6),
						getAnswerSemanticInformation(false, secondBallotSecondStandardQuestionDescription, Function.identity(),
								standardQuestionAnswerDescription.getFirst(), Function.identity()),
						getAnswerCorrectnessInformation(secondBallotSecondStandardQuestionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(secondBallotSecondStandardQuestionIdentifier, "562a2034-f9a8-3783-abf5-624ec5ac08be"),
						encodedVotingOptions.get(7),
						getAnswerSemanticInformation(false, secondBallotSecondStandardQuestionDescription, Function.identity(),
								standardQuestionAnswerDescription.get(1), Function.identity()),
						getAnswerCorrectnessInformation(secondBallotSecondStandardQuestionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(secondBallotSecondStandardQuestionIdentifier, "004e5a94-c242-3ba4-837b-131b5698eaa7"),
						encodedVotingOptions.get(8),
						getAnswerSemanticInformation(true, secondBallotSecondStandardQuestionDescription, Function.identity(), blankAnswerDescription,
								Function.identity()),
						getAnswerCorrectnessInformation(secondBallotSecondStandardQuestionIdentifier)
				),

				// Variant ballot - tiebreak question 1.
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(secondBallotTiebreakQuestionIdentifier, "65113930-4472-3aac-9cfd-162f501c78f5"),
						encodedVotingOptions.get(9),
						getAnswerSemanticInformation(false, secondBallotTiebreakQuestionDescription, Function.identity(),
								tiebreakQuestionAnswerDescription.getFirst(), Function.identity()),
						getAnswerCorrectnessInformation(secondBallotTiebreakQuestionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(secondBallotTiebreakQuestionIdentifier, "b4277282-00aa-3ccb-bdf2-4703ba2724e4"),
						encodedVotingOptions.get(10),
						getAnswerSemanticInformation(false, secondBallotTiebreakQuestionDescription, Function.identity(),
								tiebreakQuestionAnswerDescription.get(1), Function.identity()),
						getAnswerCorrectnessInformation(secondBallotTiebreakQuestionIdentifier)
				),
				new PrimesMappingTableEntry(
						getAnswerActualVotingOption(secondBallotTiebreakQuestionIdentifier, "e6467637-1921-3c4f-b669-88ba2f73a193"),
						encodedVotingOptions.get(11),
						getAnswerSemanticInformation(true, secondBallotTiebreakQuestionDescription, Function.identity(), blankAnswerDescription,
								Function.identity()),
						getAnswerCorrectnessInformation(secondBallotTiebreakQuestionIdentifier)
				));
	}

	private ImmutableList<ActualVotingOption> generateActualVotingOption(final int size) {
		return IntStream.range(0, size)
				.mapToObj(i -> "majorz_test|7a31df2c-f3fe-3187-8e3f-a88e3158" + i)
				.map(ActualVotingOption::new)
				.collect(toImmutableList());
	}

	private ImmutableList<SemanticInformation> generateSemanticInformation(final int size) {
		final ImmutableList<String> questionInfo = ImmutableList.of("Frage %s", "Question %s", "Domanda %s", "Dumonda %s");
		final ImmutableList<String> answerInfo = ImmutableList.of("Antwort %s", "Réponse %s", "Risposta %s", "Resposta %s");
		return IntStream.range(0, size)
				.mapToObj(i -> {
					final Function<String, String> getInfo = s -> String.format(s, i);
					return getAnswerSemanticInformation(i % 3 == 0, questionInfo, getInfo, answerInfo, getInfo);
				})
				.collect(toImmutableList());
	}

	private ImmutableList<SemanticInformation> generateSemanticInformation(final int numberOfSelectableVotingOptions,
			final int numberOfAllowedWriteInsPlusOne) {
		return Stream.concat(
						IntStream.range(0, numberOfSelectableVotingOptions)
								.mapToObj(SemanticInformation::getBlankCandidatePositionSemanticInformation),
						Stream.concat(
								IntStream.range(0, numberOfAllowedWriteInsPlusOne - 1)
										.mapToObj(SemanticInformation::getWriteInPositionSemanticInformation),
								IntStream.range(0, 2 * numberOfSelectableVotingOptions)
										.mapToObj(i -> getCandidateSemanticInformation("Jane n" + i, "Doe", "07.08.1977")))
				)
				.collect(toImmutableList());
	}

	private ImmutableList<CorrectnessInformation> generateCorrectnessInformation(final int size) {
		return IntStream.range(0, size)
				.mapToObj(i -> "1129f74b-1e49-4636-9731-84dba618bec6")
				.map(CorrectnessInformation::new)
				.collect(toImmutableList());
	}
}
