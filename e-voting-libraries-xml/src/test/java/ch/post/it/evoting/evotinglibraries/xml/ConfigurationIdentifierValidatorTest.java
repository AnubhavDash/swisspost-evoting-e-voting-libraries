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
package ch.post.it.evoting.evotinglibraries.xml;

import static ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils.now;
import static ch.post.it.evoting.evotinglibraries.xml.XsdConstants.CANTON_CONFIG_XSD;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.abstentionPositions;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.authorization;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.authorizationObject;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.authorizations;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.ballot;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.candidate;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.candidatePosition;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.contest;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.electionGroup;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.electionInformation;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.explicitCandidate;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.generate;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.list;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.listUnion;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.presentationGroup;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.presentationGroupVotes;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.presentationGroups;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.register;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.standardBallot;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.standardQuestionType;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.tieBreakQuestionType;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.variantBallot;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.voteInformation;
import static ch.post.it.evoting.evotinglibraries.xml.generators.ConfigurationIdentifierGenerator.writeInPosition;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.math.BigInteger;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EligibilityType;

@DisplayName("ConfigurationIdentifierValidator validateUniqueIdentifiers")
class ConfigurationIdentifierValidatorTest {

	@Test
	@DisplayName("throws NullPointerException with null configuration")
	void nullConfigurationThrows() {
		assertThrowsExactly(NullPointerException.class, () -> ConfigurationIdentifierValidator.validateUniqueIdentifiers(null));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("validConfigurations")
	@DisplayName("does not throw with")
	void validConfigurationDoesNotThrow(final String description, final Configuration configuration) {
		assertDoesNotThrow(() -> ConfigurationIdentifierValidator.validateUniqueIdentifiers(configuration));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("configurationWithExceptions")
	@DisplayName("does not throw with exception")
	void exceptionDoesNotThrow(final String description, final Configuration configuration) {
		assertDoesNotThrow(() -> ConfigurationIdentifierValidator.validateUniqueIdentifiers(configuration));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("invalidConfigurations")
	@DisplayName("throws IllegalArgumentException showing the exact duplicate identifiers with")
	void invalidConfigurationThrows(final String description, final Configuration configuration, final List<String> expectedDuplicateIdentifiers) {
		final IllegalArgumentException exception =
				assertThrowsExactly(IllegalArgumentException.class, () -> ConfigurationIdentifierValidator.validateUniqueIdentifiers(configuration));

		assertEquals(expectedDuplicateIdentifiersMessage(expectedDuplicateIdentifiers), exception.getMessage());
	}

	@ParameterizedTest(name = "{0}.")
	@MethodSource("testdataConfigurations")
	@DisplayName("does not throw with")
	void testdataConfigurationDoesNotThrow(final String description, final Configuration configuration) {
		assertDoesNotThrow(() -> ConfigurationIdentifierValidator.validateUniqueIdentifiers(configuration));
	}

	private static Stream<Arguments> validConfigurations() {
		return Stream.of(
				Arguments.of("default configuration (list unions, write-ins, both kinds of presentation groups)", generate()),

				Arguments.of("different candidates in the primary and secondary elections of a two-election group", generate(
						contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1").withCandidate(candidate("candidate1")),
										electionInformation("election2", "emptyList2").withCandidate(candidate("candidate2")))
								))),

				Arguments.of("contest with a vote and no election group", generate(
						contest("contest", "electoralBoard")
								.withVoteInformation(
										voteInformation("vote", ballot("ballot", standardBallot("question", "answer1", "answer2")))
								))),

				Arguments.of("contest with an election group and no vote", generate(
						contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup", electionInformation("election", "emptyList"))
								))),

				Arguments.of("election containing write-in positions", generate(
						contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election", "emptyList")
												.withWriteInPosition(writeInPosition("writeIn1"), writeInPosition("writeIn2"))
								)))),

				Arguments.of("presentation group with abstention positions", generate(
						contest("contest", "electoralBoard")
								.withPresentationGroups(presentationGroups(
										presentationGroup("presentationGroup")
												.withVotes(presentationGroupVotes(abstentionPositions("abstention1", "abstention2"))))
								))),

				Arguments.of("duplicate domain of influence identification across authorizations",
						generate(contest("contest", "electoralBoard"),
								authorizations(
										authorization("authorization1", "doi1", "countingCircle1"),
										authorization("authorization2", "doi1", "countingCircle2"),
										authorization("authorization3", "doi1", "countingCircle3")
								))),

				Arguments.of("duplicate counting circle identification within one authorization and across authorizations",
						generate(contest("contest", "electoralBoard"),
								authorizations(
										authorization("authorization1",
												authorizationObject("doi1", "countingCircle1"),
												authorizationObject("doi2", "countingCircle1")),
										authorization("authorization2", "doi3", "countingCircle1")
								)))
		);
	}

	private static Stream<Arguments> configurationWithExceptions() {
		final String duplicateIdentification = "duplicateIdentification";

		return Stream.of(
				Arguments.of("1: duplicate election identification in election group with exactly one election",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup(duplicateIdentification,
										electionInformation(duplicateIdentification, "emptyList")))
						)),

				Arguments.of("2: duplicate candidate identification of explicit candidate in election group with two elections",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1").withCandidate(explicitCandidate(duplicateIdentification)),
										electionInformation("election2", "emptyList2").withCandidate(explicitCandidate(duplicateIdentification)))
								))),

				Arguments.of("3: duplicate candidate identification of accumulated candidate on the same list",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election", "emptyList", BigInteger.TWO)
												.withCandidate(candidate("candidate"))
												.withList(list("list",
														candidatePosition(duplicateIdentification, "candidate"),
														candidatePosition(duplicateIdentification, "candidate")))
								))))
		);
	}

	private static Stream<Arguments> invalidConfigurations() {
		final LocalDateTime date = now();
		final String duplicateIdentification = "duplicateIdentification";
		final List<String> expectedDuplicateIdentifiers = List.of(duplicateIdentification);

		return Stream.of(
				Arguments.of("contest identification equal to electoral board identification",
						generate(contest(duplicateIdentification, duplicateIdentification)),
						expectedDuplicateIdentifiers),

				Arguments.of("election group identification equal to election identification in an election group with two elections",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup(duplicateIdentification,
										electionInformation(duplicateIdentification, "emptyList1"),
										electionInformation("election", "emptyList2")))),
						expectedDuplicateIdentifiers),

				Arguments.of("election group identification equal to election identification of another election group",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(
										electionGroup(duplicateIdentification, electionInformation("election", "emptyList1")),
										electionGroup("electionGroup", electionInformation(duplicateIdentification, "emptyList2")))),
						expectedDuplicateIdentifiers),

				Arguments.of("election group identification equal to candidate list identification",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup(duplicateIdentification,
										electionInformation("election", "emptyList")
												.withList(list("list", candidatePosition(duplicateIdentification, "candidate")))))),
						expectedDuplicateIdentifiers),

				Arguments.of("election identification equal to candidate identification",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation(duplicateIdentification, "emptyList")
												.withCandidate(candidate(duplicateIdentification), candidate("candidate2"))))),
						expectedDuplicateIdentifiers),

				Arguments.of("candidate identification equal to list identification",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election", "emptyList")
												.withCandidate(candidate(duplicateIdentification), candidate("candidate2"))
												.withList(list(duplicateIdentification))))),
						expectedDuplicateIdentifiers),

				Arguments.of("explicit candidate identification in secondary election equal to list identification in primary election",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1")
												.withCandidate(candidate("candidate1"), candidate("candidate2"))
												.withList(list(duplicateIdentification)),
										electionInformation("election2", "emptyList2")
												.withCandidate(explicitCandidate(duplicateIdentification), candidate("candidate4"))
												.withList(list("list"))))),
						expectedDuplicateIdentifiers),

				Arguments.of("implicit candidate identification in secondary election equal to list identification in primary election",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1")
												.withCandidate(candidate("candidate1"), candidate("candidate2"))
												.withList(list(duplicateIdentification)),
										electionInformation("election2", "emptyList2")
												.withCandidate(candidate(duplicateIdentification).withEligibility(EligibilityType.IMPLICIT),
														candidate("candidate4"))
												.withList(list("list"))))),
						expectedDuplicateIdentifiers),

				Arguments.of("list identification equal to list union identification",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election", "emptyList")
												.withList(list(duplicateIdentification), list("list2"))
												.withListUnion(listUnion("listUnion1"), listUnion(duplicateIdentification))))),
						expectedDuplicateIdentifiers),

				Arguments.of("write-in position identification equal to list identification",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election", "emptyList")
												.withList(list(duplicateIdentification), list("list2"))
												.withWriteInPosition(writeInPosition(duplicateIdentification))))),
						expectedDuplicateIdentifiers),

				Arguments.of("election group identification equal to vote identification",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup(duplicateIdentification, electionInformation("election", "emptyList")))
								.withVoteInformation(voteInformation(duplicateIdentification))),
						expectedDuplicateIdentifiers),

				Arguments.of("vote identification equal to election identification",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup", electionInformation(duplicateIdentification, "emptyList")))
								.withVoteInformation(voteInformation(duplicateIdentification))),
						expectedDuplicateIdentifiers),

				Arguments.of("vote identification equal to authorization identification",
						generate(contest("contest", "electoralBoard")
										.withVoteInformation(
												voteInformation(duplicateIdentification, ballot("ballot", standardBallot("question", "answer")))),
								authorizations(duplicateIdentification, "domainOfInfluence", "countingCircle")),
						expectedDuplicateIdentifiers),

				Arguments.of("standard ballot identification equal to answer identification",
						generate(contest("contest", "electoralBoard")
								.withVoteInformation(voteInformation("vote",
										ballot(duplicateIdentification,
												standardBallot("question", duplicateIdentification, "answer"))))),
						expectedDuplicateIdentifiers),

				Arguments.of("variant ballot identification equal to tie break answer identification",
						generate(contest("contest", "electoralBoard")
								.withVoteInformation(voteInformation("vote",
										ballot(duplicateIdentification, variantBallot(
												standardQuestionType("question1", "answer1", "answer2"),
												tieBreakQuestionType("question2", duplicateIdentification, "answer3")))))),
						expectedDuplicateIdentifiers),

				Arguments.of("question identification equal to answer identification",
						generate(contest("contest", "electoralBoard")
								.withVoteInformation(voteInformation("vote",
										ballot("ballot", standardBallot(duplicateIdentification, duplicateIdentification, "answer"))))),
						expectedDuplicateIdentifiers),

				Arguments.of("presentation group identification equal to vote identification",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(
										electionGroup("electionGroup1", electionInformation("election1", "emptyList1")),
										electionGroup("electionGroup2", electionInformation("election2", "emptyList2")))
								.withVoteInformation(voteInformation("vote1"), voteInformation(duplicateIdentification))
								.withPresentationGroups(
										presentationGroups(presentationGroup(duplicateIdentification), presentationGroup("presentationGroup2")))),
						expectedDuplicateIdentifiers),

				Arguments.of("presentation group identification equal to election group identification",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(
										electionGroup(duplicateIdentification, electionInformation("election1", "emptyList1")),
										electionGroup("electionGroup2", electionInformation("election2", "emptyList2")))
								.withVoteInformation(voteInformation("vote1"), voteInformation("vote2"))
								.withPresentationGroups(
										presentationGroups(presentationGroup(duplicateIdentification), presentationGroup("presentationGroup2")))),
						expectedDuplicateIdentifiers),

				Arguments.of("domain of influence identification equal to contest identification",
						generate(contest(duplicateIdentification, "electoralBoard"),
								authorizations("authorization", duplicateIdentification, "countingCircle")),
						expectedDuplicateIdentifiers),

				Arguments.of("counting circle identification equal to electoral board identification",
						generate(contest("contest", duplicateIdentification),
								authorizations("authorization", "doi", duplicateIdentification)),
						expectedDuplicateIdentifiers),

				Arguments.of("voter identification equal to authorization identification",
						generate(contest("contest", "electoralBoard"),
								authorizations(duplicateIdentification, "domainOfInfluence", "countingCircle"))
								.withRegister(register("voter1", "voter2", "voter3", duplicateIdentification)),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification across two unrelated election groups",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(
										electionGroup("electionGroup1",
												electionInformation("election1", "emptyList1")
														.withCandidate(candidate(duplicateIdentification))),
										electionGroup("electionGroup2",
												electionInformation("election2", "emptyList2")
														.withCandidate(candidate(duplicateIdentification))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate list identification for two different candidates in an election with accumulation enabled",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election", "emptyList", BigInteger.TWO)
												.withCandidate(candidate("candidate1"), candidate("candidate2"))
												.withList(list("list",
														candidatePosition(duplicateIdentification, "candidate1"),
														candidatePosition(duplicateIdentification, "candidate2")))))),
						expectedDuplicateIdentifiers),

				Arguments.of("accumulated candidate in an election with accumulation disabled",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election", "emptyList", BigInteger.ONE)
												.withCandidate(candidate("candidate"))
												.withList(list("list",
														candidatePosition(duplicateIdentification, "candidate"),
														candidatePosition(duplicateIdentification, "candidate")))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification of non-explicit candidate reused in election group with two elections",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1")
												.withCandidate(candidate(duplicateIdentification)),
										electionInformation("election2", "emptyList2")
												.withCandidate(candidate(duplicateIdentification))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification of explicit candidate in only one election of an election group with two elections",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1")
												.withCandidate(explicitCandidate(duplicateIdentification)),
										electionInformation("election2", "emptyList2")
												.withCandidate(candidate(duplicateIdentification))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification in candidates with different family name of an election group with two elections",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName1", "firstName", "callName", date, date)),
										electionInformation("election2", "emptyList2").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName2", "firstName", "callName", date, date))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification in candidates with different first name of an election group with two elections",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName", "firstName1", "callName", date, date)),
										electionInformation("election2", "emptyList2").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName", "firstName2", "callName", date, date))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification in candidates with different call name of an election group with two elections",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName", "firstName", "callName1", date, date)),
										electionInformation("election2", "emptyList2").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName", "firstName", "callName2", date, date))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification in candidates with different date of birth of an election group with two elections",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName", "firstName", "callName", date.minusDays(2),
														date)),
										electionInformation("election2", "emptyList2").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName", "firstName", "callName", date, date))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification in candidates with different year of birth of an election group with two elections",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName", "firstName", "callName", date, date)),
										electionInformation("election2", "emptyList2").withCandidate(
												explicitCandidate(duplicateIdentification, "familyName", "firstName", "callName", date,
														date.minusYears(2)))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate list identification across different lists in an election with accumulation enabled",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election", "emptyList", BigInteger.TWO)
												.withCandidate(candidate("candidate1"), candidate("candidate2"))
												.withList(
														list("list1", candidatePosition(duplicateIdentification, "candidate1")),
														list("list2", candidatePosition(duplicateIdentification, "candidate2")))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification within the first election of an election group",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1")
												.withCandidate(explicitCandidate(duplicateIdentification),
														explicitCandidate(duplicateIdentification)),
										electionInformation("election2", "emptyList2")
												.withCandidate(candidate("candidate"))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate candidate identification within the second election of an election group",
						generate(contest("contest", "electoralBoard")
								.withElectionGroup(electionGroup("electionGroup",
										electionInformation("election1", "emptyList1")
												.withCandidate(explicitCandidate("candidate")),
										electionInformation("election2", "emptyList2")
												.withCandidate(candidate(duplicateIdentification), candidate(duplicateIdentification))))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate domain of influence identification within a single authorization",
						generate(contest("contest", "electoralBoard"),
								authorizations(authorization("authorization",
										authorizationObject(duplicateIdentification, "countingCircle1"),
										authorizationObject(duplicateIdentification, "countingCircle2")))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate domain of influence identification across and within authorizations",
						generate(contest("contest", "electoralBoard"),
								authorizations(
										authorization("authorization1", duplicateIdentification, "countingCircle1"),
										authorization("authorization2", duplicateIdentification, "countingCircle2"),
										authorization("authorization3",
												authorizationObject(duplicateIdentification, "countingCircle3"),
												authorizationObject(duplicateIdentification, "countingCircle3")))),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate domain of influence identification across authorizations with different domain of influence name",
						generate(contest("contest", "electoralBoard"),
								authorizations(
										authorization("authorization1", duplicateIdentification, "doiName1", "countingCircle1",
												"countingCircleName1"),
										authorization("authorization2", duplicateIdentification, "doiName2", "countingCircle2",
												"countingCircleName2"),
										authorization("authorization3", duplicateIdentification, "doiName3", "countingCircle3", "countingCircleName3")
								)),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate counting circle identification within one authorization with different counting circle name",
						generate(contest("contest", "electoralBoard"),
								authorizations(
										authorization("authorization1",
												authorizationObject("doi1", "doiName1", duplicateIdentification, "countingCircleName1"),
												authorizationObject("doi2", "doiName2", duplicateIdentification, "countingCircleName2")),
										authorization("authorization2", "doi3", "countingCircle3")
								)),
						expectedDuplicateIdentifiers),

				Arguments.of("duplicate counting circle identification across authorizations with different counting circle name",
						generate(contest("contest", "electoralBoard"),
								authorizations(
										authorization("authorization1",
												authorizationObject("doi1", "doiName1", "countingCircle1", "countingCircleName1"),
												authorizationObject("doi2", "doiName2", duplicateIdentification, "countingCircleName2")),
										authorization("authorization2", "doi3", "doiName3", duplicateIdentification, "countingCircle3")
								)),
						expectedDuplicateIdentifiers),

				Arguments.of("multiple duplicate identifications",
						generate(contest("duplicate3", "electoralBoard")
										.withElectionGroup(electionGroup("duplicate1", electionInformation("election", "duplicate2")))
										.withVoteInformation(voteInformation("vote1", ballot("ballot1", standardBallot("question1", "duplicate1"))))
										.withVoteInformation(voteInformation("vote2", ballot("ballot2", variantBallot(
												standardQuestionType("question2", "answer1", "answer2"),
												tieBreakQuestionType("duplicate3", "answer3", "answer4"))))),
								authorizations("authorization", "doi", "duplicate2"))
								.withRegister(register("voter1", "duplicate2", "voter2", "vote3")),
						List.of("duplicate1", "duplicate2", "duplicate3"))
		);
	}

	private static Stream<Arguments> testdataConfigurations() {
		final XmlFileRepository<Configuration> repository = new XmlFileRepository<>();
		return Stream.of("Post_E2E_DEV", "Post_E2E_DEV-no-accumulation", "Post_E2E_DEV_1000", "Post_E2E_DEV_10000",
						"Post_E2E_DEV_lists_and_write_ins", "Post_E2E_DEV_primary_secondary")
				.map("testdata/election-events/%s/D1/data-integration-service/configuration-anonymized.xml"::formatted)
				.map(resource -> {
					try {
						return Objects.requireNonNull(ConfigurationIdentifierValidatorTest.class.getClassLoader().getResource(resource)).toURI();
					} catch (final URISyntaxException e) {
						throw new RuntimeException(e);
					}
				}).map(Path::of)
				.map(configurationPath -> repository.read(configurationPath, CANTON_CONFIG_XSD, Configuration.class))
				.map(configuration -> Arguments.of(configuration.getContest().getContestIdentification(), configuration));
	}

	private static String expectedDuplicateIdentifiersMessage(final List<String> duplicateIdentifiers) {
		return """
				The Configuration contains invalid duplicate identifiers.
				The identifiers of the Configuration must be globally unique. These are the only exceptions:
				\t1. electionGroupIdentification/electionIdentification: election groups that contain exactly one election.
				\t2. candidateIdentification: same explicit candidates in primary/secondary elections.
				\t3. candidateListIdentification: accumulated candidates in a same list.
				The duplicate identifiers are:  %s.
				"""
				.formatted(duplicateIdentifiers);
	}
}
