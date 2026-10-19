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
package ch.post.it.evoting.evotinglibraries.domain.mixnet.generators;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.cryptoprimitives.hashing.HashFactory.createHash;
import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext.VERIFICATION_CARD_SET_PREFIX;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.AbstentionGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;
import ch.post.it.evoting.evotinglibraries.domain.election.NumberOfSelectionsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PresentationGroupsVector;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;
import ch.post.it.evoting.evotinglibraries.domain.election.VotingOptionType;
import ch.post.it.evoting.evotinglibraries.domain.election.generators.PrimesMappingTableGenerator;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.AnswerType;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.BallotQuestion;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Candidate;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Election;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionInformation;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Eligibility;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyPosition;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardAnswer;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VariantBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.WriteInPosition;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElectionEventContextPayload;
import ch.post.it.evoting.evotinglibraries.domain.signature.CryptoPrimitivesSignature;

public class ElectionEventContextPayloadGenerator {

	private static final Hash hash = createHash();
	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	private final GqGroup encryptionGroup;
	private final PrimesMappingTableGenerator primesMappingTableGenerator;

	public ElectionEventContextPayloadGenerator(final GqGroup encryptionGroup) {
		this.encryptionGroup = encryptionGroup;
		this.primesMappingTableGenerator = new PrimesMappingTableGenerator(encryptionGroup);
	}

	public ElectionEventContextPayloadGenerator() {
		this(GroupTestData.getLargeGqGroup());
	}

	public ElectionEventContextPayload generate() {
		final int maximumNumberOfSelections = 3;
		final int maximumNumberOfWriteInsPlusOne = 1;
		return generate(maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public ElectionEventContextPayload generate(final int numberOfEligibleVoters) {
		final int maximumNumberOfSelections = 3;
		final int maximumNumberOfWriteInsPlusOne = 1;
		return generate(maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, numberOfEligibleVoters);
	}

	public ElectionEventContextPayload generate(final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne) {
		final int numberOfEligibleVoters = 10;
		return generate(maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne, numberOfEligibleVoters);
	}

	public ElectionEventContextPayload generate(final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne,
			final int numberOfEligibleVoters) {
		final int numberOfVerificationCardSets = 2;
		final ImmutableList<VerificationCardSetContext> verificationCardSetContexts = IntStream.range(0, numberOfVerificationCardSets)
				.mapToObj(i -> generateVerificationCardSetContext(
						primesMappingTableGenerator.generate(maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne), numberOfEligibleVoters))
				.collect(toImmutableList());

		return generate(verificationCardSetContexts, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public ElectionEventContextPayload generate(final PrimesMappingTable primesMappingTable, final int numberOfEligibleVoters) {
		final int numberOfVerificationCardSets = 2;
		final ImmutableList<VerificationCardSetContext> verificationCardSetContexts = IntStream.range(0, numberOfVerificationCardSets)
				.mapToObj(i -> generateVerificationCardSetContext(primesMappingTable, numberOfEligibleVoters))
				.collect(toImmutableList());

		final int maximumNumberOfSelections = (int) primesMappingTable.pTable().stream()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.BLANK))
				.count();
		final int maximumNumberOfWriteInsPlusOne = (int) primesMappingTable.pTable().stream()
				.filter(primesMappingTableEntry -> primesMappingTableEntry.semanticInformation().startsWith(VotingOptionType.WRITE_IN))
				.count() + 1;

		return generate(verificationCardSetContexts, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne);
	}

	public ElectionEventContextPayload generate(final ImmutableList<VerificationCardSetContext> verificationCardSetContexts,
			final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne) {

		final String seed = "NE_20231124_TT05";
		final GroupVector<PrimeGqElement, GqGroup> smallPrimes = getSmallPrimeGroupMembers(encryptionGroup,
				MAXIMUM_SUPPORTED_NUMBER_OF_VOTING_OPTIONS);

		final ElectionEventContextPayload electionEventContextPayload = new ElectionEventContextPayload(encryptionGroup, seed, smallPrimes,
				generateElectionEventContext(verificationCardSetContexts, maximumNumberOfSelections, maximumNumberOfWriteInsPlusOne), "ne");

		final ImmutableByteArray payloadHash = hash.recursiveHash(electionEventContextPayload);
		final CryptoPrimitivesSignature signature = new CryptoPrimitivesSignature(payloadHash);
		electionEventContextPayload.setSignature(signature);

		return electionEventContextPayload;
	}

	private ElectionEventContext generateElectionEventContext(final ImmutableList<VerificationCardSetContext> verificationCardSetContexts,
			final int maximumNumberOfSelections, final int maximumNumberOfWriteInsPlusOne) {
		final String electionEventId = uuidGenerator.generate();
		final String electionEventAlias = electionEventId + "_alias";
		final String electionEventDescription = electionEventId + "_description";
		final LocalDateTime startTime = LocalDateTimeUtils.now().minusDays(1);
		final LocalDateTime finishTime = startTime.plusWeeks(1);
		final int maximumNumberOfVotingOptions = verificationCardSetContexts.stream()
				.map(VerificationCardSetContext::getPrimesMappingTable)
				.map(PrimesMappingTable::getNumberOfVotingOptions)
				.max(Integer::compareTo)
				.orElse(0);
		final VoteTexts voteTexts = generateVoteTexts();
		final ElectionTexts electionTexts = generateElectionTexts();
		final String presentationGroupIdentification = uuidGenerator.generate();
		final ImmutableMap<Language, String> presentationGroupDescription = createLanguageMap(
				"Presentation group 1",
				"Presentation group 1",
				"Presentation group 1",
				"Presentation group 1");
		final PresentationGroup presentationGroup = new PresentationGroup(presentationGroupIdentification, presentationGroupDescription, 1,
				false, ImmutableList.of(voteTexts), ImmutableList.of(electionTexts));

		return new ElectionEventContext(
				electionEventId,
				electionEventAlias,
				electionEventDescription,
				verificationCardSetContexts,
				startTime,
				finishTime,
				maximumNumberOfVotingOptions,
				maximumNumberOfSelections,
				maximumNumberOfWriteInsPlusOne,
				ImmutableList.of(presentationGroup)
		);
	}

	private VerificationCardSetContext generateVerificationCardSetContext(final PrimesMappingTable primesMappingTable,
			final int numberOfEligibleVoters) {
		final String verificationCardSetId = uuidGenerator.generate();
		final String verificationCardSetAlias = VERIFICATION_CARD_SET_PREFIX + verificationCardSetId;
		final String verificationCardSetDescription = verificationCardSetId + "_description";
		final String ballotBoxId = uuidGenerator.generate();
		final LocalDateTime startTime = LocalDateTimeUtils.now();
		final LocalDateTime finishTime = startTime.plusDays(5);
		final boolean testBallotBox = true;
		final int gracePeriod = 900;

		return new VerificationCardSetContext.Builder()
				.setVerificationCardSetId(verificationCardSetId)
				.setVerificationCardSetAlias(verificationCardSetAlias)
				.setVerificationCardSetDescription(verificationCardSetDescription)
				.setBallotBoxId(ballotBoxId)
				.setBallotBoxStartTime(startTime)
				.setBallotBoxFinishTime(finishTime)
				.setTestBallotBox(testBallotBox)
				.setNumberOfEligibleVoters(numberOfEligibleVoters)
				.setGracePeriod(gracePeriod)
				.setPrimesMappingTable(primesMappingTable)
				.setElectoralModelContext(generateElectoralModelContext())
				.build();
	}

	public static ElectoralModelContext generateElectoralModelContext() {
		final NumberOfSelectionsVector numberOfSelectionsVector = new NumberOfSelectionsVector(ImmutableList.of(3, 3, 6));
		final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doid-ch1-mu", "doid-ct1-mu");
		final PresentationGroupsVector presentationGroupsVector = new PresentationGroupsVector(ImmutableList.of(0, 0, 1));
		final ZqGroup zTwo = new ZqGroup(BigInteger.TWO);
		final AbstentionGroupsVector abstentionGroupsVector = new AbstentionGroupsVector(GroupVector.of(ZqElement.create(BigInteger.ONE, zTwo),
				ZqElement.create(BigInteger.ZERO, zTwo)));

		return new ElectoralModelContext(numberOfSelectionsVector, domainsOfInfluence, presentationGroupsVector, abstentionGroupsVector);
	}

	public static ElectoralModelContext generateElectoralModelContext(final ImmutableList<PresentationGroup> presentationGroups) {

		record VoteElectionGroup(Object voteOrElectionGroup, int presentationGroupPosition) {
		}

		final ImmutableList<VoteElectionGroup> voteElectionGroups = presentationGroups.stream()
				.sorted(Comparator.comparing(PresentationGroup::position))
				.flatMap(presentationGroup ->
						Stream.concat(
								presentationGroup.votesTexts().stream()
										.map(voteText -> new VoteElectionGroup(voteText, presentationGroup.position())),
								presentationGroup.electionsTexts().stream()
										.map(electionText -> new VoteElectionGroup(electionText, presentationGroup.position())))
				).collect(toImmutableList());

		final ImmutableList<Integer> numberOfSelections = voteElectionGroups.stream()
				.map(voteElectionGroup -> {
					if (voteElectionGroup.voteOrElectionGroup() instanceof final VoteTexts voteTexts) {
						return voteTexts.ballots().stream()
								.mapToInt(ballot -> {
									if (ballot instanceof StandardBallot) {
										return 1;
									} else {
										final VariantBallot variantBallot = ((VariantBallot) ballot);
										return variantBallot.getStandardQuestions().size() + variantBallot.getTieBreakQuestions().size();
									}
								})
								.sum();
					} else {
						final ElectionTexts electionTexts = (ElectionTexts) voteElectionGroup.voteOrElectionGroup();
						return electionTexts.electionsInformation().stream()
								.mapToInt(electionInformation -> {
									final Election election = electionInformation.election();
									final boolean hasLists = !electionInformation.lists().isEmpty();
									return election.numberOfMandates() + (hasLists ? 1 : 0);
								})
								.sum();
					}
				}).collect(toImmutableList());

		final NumberOfSelectionsVector numberOfSelectionsVector = new NumberOfSelectionsVector(numberOfSelections);
		final ImmutableList<String> domainsOfInfluence = ImmutableList.of("doid-ch1-mu", "doid-ct1-mu");
		final PresentationGroupsVector presentationGroupsVector = new PresentationGroupsVector(voteElectionGroups.stream()
				.map(VoteElectionGroup::presentationGroupPosition)
				.map(position -> position - 1) // presentation groups in spec are zero-based.
				.collect(toImmutableList()));
		final ZqGroup zTwo = new ZqGroup(BigInteger.TWO);
		final AbstentionGroupsVector abstentionGroupsVector = new AbstentionGroupsVector(presentationGroups.stream()
				.map(PresentationGroup::abstentionAllowed)
				.map(abstentionAllowed -> abstentionAllowed ? BigInteger.ONE : BigInteger.ZERO)
				.map(value -> ZqElement.create(value, zTwo))
				.collect(GroupVector.toGroupVector()));

		return new ElectoralModelContext(numberOfSelectionsVector, domainsOfInfluence, presentationGroupsVector, abstentionGroupsVector);
	}

	public static ImmutableList<PresentationGroup> generatePresentationGroups() {
		final VoteTexts voteTexts = generateVoteTexts();
		final ElectionTexts electionTexts = generateElectionTexts();
		final ImmutableMap<Language, String> presentationGroupDescription = createLanguageMap(
				"Presentation group",
				"Presentation group",
				"Presentation group",
				"Presentation group");
		return ImmutableList.of(
				new PresentationGroup(uuidGenerator.generate(), presentationGroupDescription, 1, false, ImmutableList.of(voteTexts),
						ImmutableList.emptyList()),
				new PresentationGroup(uuidGenerator.generate(), presentationGroupDescription, 2, true, ImmutableList.emptyList(),
						ImmutableList.of(electionTexts)));
	}

	public static VoteTexts generateVoteTexts() {
		final ImmutableMap<Language, String> voteDescription = createLanguageMap("Beispielabstimmung", "Votation d'exemple", "Votazione d'esempio",
				"votaziun d'exempel");
		final ImmutableMap<Language, String> question = createLanguageMap("Wollen Sie den ersten «**Vorschlag**» annehmen?",
				"Acceptez-vous la première «**proposition**» ?", "accettate la prima «**proposta**» ?",
				"acceptar l’emprima «**proposta**» ?");
		final BallotQuestion ballotQuestion = new BallotQuestion(question);
		final ImmutableMap<Language, String> answerInformation1 = createLanguageMap("Ja", "Oui", "Si", "Gea");
		final ImmutableMap<Language, String> answerInformation2 = createLanguageMap("Nein", "Non", "No", "Na");
		final ImmutableMap<Language, String> answerInformation3 = createLanguageMap("Leer", "Blanc", "Bianco", "Vid");
		final StandardAnswer standardAnswer1 = new StandardAnswer("3aa38c9e-6e93-3159-91e1-c3da90681572", 1, AnswerType.YES, answerInformation1);
		final StandardAnswer standardAnswer2 = new StandardAnswer("16ac94e3-0c72-3570-9df9-050ebb18a9cc", 2, AnswerType.NO, answerInformation2);
		final StandardAnswer standardAnswer3 = new StandardAnswer("fbed7bf6-a7ed-3812-bb0c-22e449aa4f96", 3, AnswerType.EMPTY, answerInformation3);
		final StandardBallot standardBallot = new StandardBallot("9cbcbd59-94ad-4f48-bc7d-4bc38e5c0c51", 1, "806f52e6-9d49-4906-b2a8-7c89dfdf53e2",
				"1", ballotQuestion, ImmutableList.of(standardAnswer1, standardAnswer2, standardAnswer3));

		return new VoteTexts("ch_test", "doid-ch1-mu", 1, voteDescription, ImmutableList.of(standardBallot), ImmutableList.emptyList());
	}

	public static ElectionTexts generateElectionTexts() {
		final ImmutableMap<Language, String> electionDescription = createLanguageMap("Beispielwahl mit Write-Ins",
				"Election d'exemple avec Write-Ins",
				"Elezioni d'esempio con Write-Ins", "Elecziuns d'exempel cun Write-Ins");
		final Election election = new Election("majorz_test", 2, electionDescription, null, 1, 1, true, 1, 1, null);
		final ImmutableMap<Language, String> candidate1DisplayCandidateLine1 = createLanguageMap("1 Rot Doris Rote Partei", "1 Rot Doris Rote Partei",
				"1 Rot Doris Rote Partei", "1 Rot Doris Rote Partei");
		final ImmutableMap<Language, String> candidate1DisplayCandidateLine2 = createLanguageMap("29.11.1961, Wil", "29.11.1961, Wil",
				"29.11.1961, Wil",
				"29.11.1961, Wil");
		final Candidate candidate1 = new Candidate("9bfe1f69-6d35-4966-b281-a5dc39655e3a", "familyName", "callName", 1, Eligibility.EXPLICIT,
				candidate1DisplayCandidateLine1, candidate1DisplayCandidateLine2, null, null, null);
		final ImmutableMap<Language, String> candidate2DisplayCandidateLine1 = createLanguageMap("2 Gelb Henry Gelbe Partei",
				"2 Gelb Henry Gelbe Partei", "2 Gelb Henry Gelbe Partei", "2 Gelb Henry Gelbe Partei");
		final ImmutableMap<Language, String> candidate2DisplayCandidateLine2 = createLanguageMap("29.11.1954, Wil", "29.11.1954, Wil",
				"29.11.1954, Wil", "29.11.1954, Wil");
		final Candidate candidate2 = new Candidate("b5c605ec-9398-41d9-b934-006c548381c3", "familyName", "callName", 2, Eligibility.EXPLICIT,
				candidate2DisplayCandidateLine1,
				candidate2DisplayCandidateLine2, null, null, null);
		final ImmutableMap<Language, String> listDescription = createLanguageMap("Leer", "Leer", "Leer", "Leer");
		final ImmutableMap<Language, String> emptyPositionText = createLanguageMap("Kein Name ausgewählt", "Aucun nom sélectionné",
				"Nessun nominativo selezionato", "Nagin num selecziunà");
		final EmptyPosition emptyPosition = new EmptyPosition("1cde3adc-d3b8-3077-95b4-21ac2958a8fe", 1, emptyPositionText);
		final EmptyList emptyList = new EmptyList("99", "99", listDescription, ImmutableList.of(emptyPosition));
		final ImmutableMap<Language, String> writeInDescriptions = createLanguageMap("Write-in description", "Write-in description",
				"Write-in description", "Write-in description");
		final WriteInPosition writeInPosition = new WriteInPosition("f71ffce9-78c9-3621-895b-aebcc0849ad1", 1, writeInDescriptions);
		final String implicitWriteInCandidate = "Abc .def";
		final ElectionInformation electionInformation = new ElectionInformation(
				election,
				ImmutableList.of(candidate1, candidate2),
				ImmutableList.emptyList(),
				emptyList,
				ImmutableList.emptyList(),
				ImmutableList.of(writeInPosition),
				ImmutableList.of(implicitWriteInCandidate),
				ImmutableList.emptyList());

		return new ElectionTexts("majorz_test", "doid-ct1-mu", 3, ImmutableList.of(electionInformation));
	}

	private static ImmutableMap<Language, String> createLanguageMap(final String de, final String fr, final String it, final String rm) {
		return ImmutableMap.of(Language.DE, de, Language.FR, fr, Language.IT, it, Language.RM, rm);
	}

}
