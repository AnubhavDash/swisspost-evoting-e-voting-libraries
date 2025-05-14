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
package ch.post.it.evoting.evotinglibraries.domain.election.generators;

import static ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement.PrimeGqElementFactory.getSmallPrimeGroupMembers;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;

import java.math.BigInteger;
import java.util.List;

import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.evotinglibraries.domain.election.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.election.Contest;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionAttributes;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionOption;
import ch.post.it.evoting.evotinglibraries.domain.election.Identifier;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimarySecondaryType;
import ch.post.it.evoting.evotinglibraries.domain.election.Question;

public class BallotGenerator {

	private static final Random random = RandomFactory.createRandom();
	private static final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();

	/**
	 * Creates a Ballot with 36 voting options in total:
	 * <li>One election with write-ins with 4 voting options.</li>
	 * <li>One election with lists with 32 voting options.</li>
	 *
	 * @return the {@link Ballot}.
	 */
	public Ballot generate() {
		final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
		final String ballotId = random.genRandomString(ID_LENGTH, base16Alphabet);

		return generate(electionEventId, ballotId);
	}

	/**
	 * Creates a Ballot with 36 voting options in total:
	 * <li>One election with write-ins with 4 voting options.</li>
	 * <li>One election with lists with 32 voting options.</li>
	 *
	 * @return the {@link Ballot}.
	 */
	public Ballot generate(final String electionEventId, final String ballotId) {
		final int numberOfVotingOptions = 36;
		final List<String> encodedVotingOptions = getSmallPrimeGroupMembers(GroupTestData.getLargeGqGroup(),
				numberOfVotingOptions).stream()
				.map(PrimeGqElement::getValue)
				.map(BigInteger::toString)
				.toList();
		final List<Contest> contests = List.of(
				genWriteInsContest(encodedVotingOptions.subList(0, 4)),
				genListsContest(encodedVotingOptions.subList(4, 36))
		);
		return new Ballot(ballotId, "ballot_CH_Testurne", "ballot_7228df42-9812-3434-a123-7af149a88672", "ballot", "LOCKED",
				new Identifier(electionEventId), contests);
	}

	/**
	 * Creates the Ballot contest of an election with lists with 32 voting options. The {@link ElectionAttributes} are created in arbitrary order to
	 * test the correct ordering of the methods {@link Ballot#getActualVotingOptions()} and {@link Ballot#getSemanticInformation()}.
	 *
	 * @param encodedVotingOptions the primes for every option.
	 * @return the {@link Contest}.
	 */
	private Contest genListsContest(final List<String> encodedVotingOptions) {
		final List<ElectionOption> options = List.of(
				new ElectionOption("A80C7DB0B001102E6B130265412C7383", "12A865C8D59D6708A1E732294ED7237F",
						"NON_BLANK|Partei 01|Partei 01|Partei 01|Partei 01",
						encodedVotingOptions.get(0)),
				new ElectionOption("5D5E1779CB648E86522166FE05614530", "941FF02C87C9F3079A418B3E69822496",
						"NON_BLANK|Partei 02|Partei 02|Partei 02|Partei 02",
						encodedVotingOptions.get(1)),
				new ElectionOption("C221449824CF43A76DBA829CC22CB611", "35FA20FE95F627ABE94B940E2D8151B9",
						"NON_BLANK|Partei 03|Partei 03|Partei 03|Partei 03",
						encodedVotingOptions.get(2)),
				new ElectionOption("2BF9EE07B05CFCCC81548671D6147B74", "0C6C5B9FAE315D6010E5F21F8298A763", "NON_BLANK|Eins|Kandidat|Anton|1982-01-01",
						encodedVotingOptions.get(5)),
				new ElectionOption("B7768AF54DE2688EE17D10E6D08CF681", "D8956D9755BC5890B070A500572E5E37", "NON_BLANK|Zwei|Kandidat|Beat|1952-01-01",
						encodedVotingOptions.get(6)),
				new ElectionOption("2F5485F3830625D23D551AE8935FECCA", "32DEC2E7976286B6137923EEE88C8F2C",
						"NON_BLANK|Partei 10|Partei 10|Partei 10|Partei 10",
						encodedVotingOptions.get(3)),
				new ElectionOption("8E30ED6EA70E6CD6DCD83D369E9FBC13", "FF2CE3ABAD5123A8D7409DE5400A1F6A",
						"BLANK|Wahlzettel ohne Parteibezeichnung|Wahlzettel ohne Parteibezeichnung|Wahlzettel ohne Parteibezeichnung|Wahlzettel ohne Parteibezeichnung",
						encodedVotingOptions.get(4)),
				new ElectionOption("5CAD7B70738C36C1DCBD406FAAB0C0F8", "375B8A003B8D6074C8B653DC1FADFBE5",
						"NON_BLANK|Drei|Kandidat|Christine|1965-01-01",
						encodedVotingOptions.get(7)),
				new ElectionOption("F01D4DDE042CD5C2B53853113F7204EE", "60E4BAE8BA34AC06B0D28EADD85C2F26",
						"NON_BLANK|Vier|Kandidat|Dagmar|1968-01-01",
						encodedVotingOptions.get(8)),
				new ElectionOption("68E3175D5F1300B97FC137FCE2AB73BB", "3BD56D5B14D1A15F70DB059EC476372A",
						"NON_BLANK|Fünf|Kandidat|Eberhard|1992-01-01",
						encodedVotingOptions.get(9)),
				new ElectionOption("5AD8D699EFF3185E8FBB241D6F5C3186", "D02BBAA1AF73150368644F907178F85D",
						"NON_BLANK|Sechs|Kandidat|Franziska|1970-01-29",
						encodedVotingOptions.get(10)),
				new ElectionOption("5AD8461C306B908B74E279893F6CE118", "C4E18DF08600EB515853F1A72224008B",
						"NON_BLANK|Dreizehn|Kandidat|Maximilian|1964-01-01",
						encodedVotingOptions.get(11)),
				new ElectionOption("702B1885E7693A853617127152148B81", "175C5C3F98C63CE7F49F51A4103411AB",
						"NON_BLANK|Vierzehn|Kandidat|Nina|1967-01-01",
						encodedVotingOptions.get(12)),
				new ElectionOption("B781607B3AEEA2BD02F46CF3DB178458", "310AC88F407B23EB4720DE4FFAC749D0",
						"NON_BLANK|Fünfzehn|Kandidat|Orhan|1963-01-01",
						encodedVotingOptions.get(13)),
				new ElectionOption("3DEBC6D0612D6268C47186691E80FA55", "D1D81064CF5A7C355FB86390520F5BCF",
						"NON_BLANK|Sechszehn|Kandidat|Patrick|1977-01-01",
						encodedVotingOptions.get(14)),
				new ElectionOption("D8317E0A77E6F0A837F233A316FDE271", "FB8858AA570BF69971CD73F77C80D948",
						"NON_BLANK|Siebzehn|Kandidat|Qadira|1970-01-01",
						encodedVotingOptions.get(15)),
				new ElectionOption("F1D77F445F802380844906A0A12F2594", "E7410E1AA709B562D0E202EA59C1FACD",
						"NON_BLANK|Achtzehn|Kandidat|Rolf|1968-01-01",
						encodedVotingOptions.get(16)),
				new ElectionOption("FB9A904A97051811D6F07D00F4175C8C", "5B4A216FC6AB747B00B9E4BF7AA31CD1",
						"NON_BLANK|Neunzehn|Kandidat|Elena|1975-01-01",
						encodedVotingOptions.get(17)),
				new ElectionOption("A32C10AB7239D442A344938E6E1FA86A", "8C565D0787C997FA3E07B19CF2728BDE",
						"NON_BLANK|Zwanzig|Kandidat|Friedrich|1964-01-01",
						encodedVotingOptions.get(18)),
				new ElectionOption("8FCD8206330DAEF2CDD322B3B590EDC9", "7C90113587E5A4007727CEA0A3A59239",
						"NON_BLANK|Einundzwanzig|Kandidat|Gerda|1960-01-01",
						encodedVotingOptions.get(20)),
				new ElectionOption("95819B0E7946A37BDCE10673F9D6A915", "D2D439CE45B669F575A61A45ADDE1C44",
						"NON_BLANK|Zweiundzwanzig|Kandidat|Horst|1986-01-01",
						encodedVotingOptions.get(21)),
				new ElectionOption("573BB377F3EDF9E8C246E2F6214C97D6", "0466F5042C181F9A82E51039CFCF8BC0",
						"NON_BLANK|Dreiundzwanzig|Kandidat|Ines|1957-01-01",
						encodedVotingOptions.get(22)),
				new ElectionOption("7415AA91F5A765532D82BF665F6933F6", "49F3D1D8D3867DCEFDD72DF3BF5E18C9",
						"NON_BLANK|Vierundzwanzig|Kandidat|Jack|1984-01-01",
						encodedVotingOptions.get(23)),
				new ElectionOption("57EB378997067C0E9DC6BFA6A309351B", "510A97E61B9C39447E80282423477C49",
						"NON_BLANK|Fünfundzwanzig|Kandidat|Klara|1981-01-01",
						encodedVotingOptions.get(24)),
				new ElectionOption("211C469EBDDCC562329DEC4A5A1ECADB", "20F59C58F2066E6EA9D2B0CB5A06C500", "NON_BLANK|Acht|Kandidat|Hilde|1984-01-01",
						encodedVotingOptions.get(25)),
				new ElectionOption("7401749A1005CDF19267A1A6282780C2", "54F39021E41FCE4BC8F3E628A879E7DE", "BLANK|EMPTY_CANDIDATE_POSITION-1",
						encodedVotingOptions.get(26)),
				new ElectionOption("3552DE8729D19D9DB8444B51204EE524", "CA419868561833EC531DA652BFF60BAD", "BLANK|EMPTY_CANDIDATE_POSITION-2",
						encodedVotingOptions.get(27)),
				new ElectionOption("4B2D493D03C9C07E9BA765311292DB74", "56C4A9A11EF34F5F2248D81FEA0E71A2", "BLANK|EMPTY_CANDIDATE_POSITION-3",
						encodedVotingOptions.get(28)),
				new ElectionOption("FAE225AB54B6BC003F64F0597CE998DF", "2254507D41591634B9D119243099B532", "BLANK|EMPTY_CANDIDATE_POSITION-4",
						encodedVotingOptions.get(29)),
				new ElectionOption("C7AE5A6633021BA73223E11032C926CC", "21B16FFF0D5CC545B42A3D584529C542", "BLANK|EMPTY_CANDIDATE_POSITION-5",
						encodedVotingOptions.get(30)),
				new ElectionOption("BDC29BD62B68B29625B6518859710293", "22293330B603330EF0607F98EBEF5EDB", "BLANK|EMPTY_CANDIDATE_POSITION-6",
						encodedVotingOptions.get(31))
		);
		final List<ElectionAttributes> attributes = List.of(
				new ElectionAttributes("1F76BB600F6B742B7504E30C7D70E07F", "lists", List.of(), true),
				new ElectionAttributes("12A865C8D59D6708A1E732294ED7237F", "nrw_test|244ab111-a5d4-4090-bed3-79f850a27fa1",
						List.of("1F76BB600F6B742B7504E30C7D70E07F"), false),
				new ElectionAttributes("941FF02C87C9F3079A418B3E69822496", "nrw_test|50504845-5222-4e70-8d34-f812fce04009",
						List.of("1F76BB600F6B742B7504E30C7D70E07F"), false),
				new ElectionAttributes("E44C4FA799E57540306C0671C481522F", "candidates", List.of(), true),
				new ElectionAttributes("0C6C5B9FAE315D6010E5F21F8298A763", "nrw_test|8cc68a36-df81-4381-aaff-83544ffe6e6c|0",
						List.of("E44C4FA799E57540306C0671C481522F", "12A865C8D59D6708A1E732294ED7237F"), false),
				new ElectionAttributes("D8956D9755BC5890B070A500572E5E37", "nrw_test|d396ab8f-3c5f-4a88-81bc-494dba014287|0",
						List.of("E44C4FA799E57540306C0671C481522F", "12A865C8D59D6708A1E732294ED7237F"), false),
				new ElectionAttributes("375B8A003B8D6074C8B653DC1FADFBE5", "nrw_test|d113bd2d-10aa-4519-89e9-ad7b49eafa76|0",
						List.of("E44C4FA799E57540306C0671C481522F", "12A865C8D59D6708A1E732294ED7237F"), false),
				new ElectionAttributes("35FA20FE95F627ABE94B940E2D8151B9", "nrw_test|9ef97382-006e-4e3d-b079-1b7e53da339b",
						List.of("1F76BB600F6B742B7504E30C7D70E07F"), false),
				new ElectionAttributes("32DEC2E7976286B6137923EEE88C8F2C", "nrw_test|97e7687a-9ce7-4724-91bb-17396344b50c",
						List.of("1F76BB600F6B742B7504E30C7D70E07F"), false),
				new ElectionAttributes("FF2CE3ABAD5123A8D7409DE5400A1F6A", "nrw_test|99", List.of("1F76BB600F6B742B7504E30C7D70E07F"), false),
				new ElectionAttributes("60E4BAE8BA34AC06B0D28EADD85C2F26", "nrw_test|1da9fbd3-07a5-4d9e-b3c1-2342a07684f2|0",
						List.of("E44C4FA799E57540306C0671C481522F", "12A865C8D59D6708A1E732294ED7237F"), false),
				new ElectionAttributes("3BD56D5B14D1A15F70DB059EC476372A", "nrw_test|f74aacda-e4f1-493e-95b8-0984f0f18d89|0",
						List.of("E44C4FA799E57540306C0671C481522F", "12A865C8D59D6708A1E732294ED7237F"), false),
				new ElectionAttributes("D02BBAA1AF73150368644F907178F85D", "nrw_test|ed9f8446-fb14-4927-b5ec-b4db51cb77b1|0",
						List.of("E44C4FA799E57540306C0671C481522F", "12A865C8D59D6708A1E732294ED7237F"), false),
				new ElectionAttributes("C4E18DF08600EB515853F1A72224008B", "nrw_test|6eb5e01e-755a-4794-9781-b76a32e7175c|0",
						List.of("E44C4FA799E57540306C0671C481522F", "941FF02C87C9F3079A418B3E69822496"), false),
				new ElectionAttributes("175C5C3F98C63CE7F49F51A4103411AB", "nrw_test|1d48f2f5-08a3-4d1f-be5e-80cfb6ed76e4|0",
						List.of("E44C4FA799E57540306C0671C481522F", "941FF02C87C9F3079A418B3E69822496"), false),
				new ElectionAttributes("310AC88F407B23EB4720DE4FFAC749D0", "nrw_test|93d09b22-5b53-46cd-97c3-ae9cb122eab0|0",
						List.of("E44C4FA799E57540306C0671C481522F", "941FF02C87C9F3079A418B3E69822496"), false),
				new ElectionAttributes("D1D81064CF5A7C355FB86390520F5BCF", "nrw_test|8ed07d87-b81d-4dc8-aaeb-0d5d29a1c2dd|0",
						List.of("E44C4FA799E57540306C0671C481522F", "941FF02C87C9F3079A418B3E69822496"), false),
				new ElectionAttributes("FB8858AA570BF69971CD73F77C80D948", "nrw_test|8c12fee2-619f-47e1-82dd-cd4314c95807|0",
						List.of("E44C4FA799E57540306C0671C481522F", "941FF02C87C9F3079A418B3E69822496"), false),
				new ElectionAttributes("E7410E1AA709B562D0E202EA59C1FACD", "nrw_test|f5074d62-71f3-4a0e-9fb5-82cb03d4751e|0",
						List.of("E44C4FA799E57540306C0671C481522F", "941FF02C87C9F3079A418B3E69822496"), false),
				new ElectionAttributes("5B4A216FC6AB747B00B9E4BF7AA31CD1", "nrw_test|e5b16bd6-815b-4e02-8e9e-04064a19b6d0|0",
						List.of("E44C4FA799E57540306C0671C481522F", "32DEC2E7976286B6137923EEE88C8F2C"), false),
				new ElectionAttributes("8C565D0787C997FA3E07B19CF2728BDE", "nrw_test|3a89019a-87ba-45b6-ac92-501ace75d05f|0",
						List.of("E44C4FA799E57540306C0671C481522F", "35FA20FE95F627ABE94B940E2D8151B9"), false),
				new ElectionAttributes("7C90113587E5A4007727CEA0A3A59239", "nrw_test|cdd0f070-a3a2-4a89-b525-fa19825d1305|0",
						List.of("E44C4FA799E57540306C0671C481522F", "35FA20FE95F627ABE94B940E2D8151B9"), false),
				new ElectionAttributes("D2D439CE45B669F575A61A45ADDE1C44", "nrw_test|1eb4e5e4-d2fc-4cdf-bbc4-2f84439b9870|0",
						List.of("E44C4FA799E57540306C0671C481522F", "35FA20FE95F627ABE94B940E2D8151B9"), false),
				new ElectionAttributes("0466F5042C181F9A82E51039CFCF8BC0", "nrw_test|9b175406-327d-42a2-9979-fcefb95e7620|0",
						List.of("E44C4FA799E57540306C0671C481522F", "35FA20FE95F627ABE94B940E2D8151B9"), false),
				new ElectionAttributes("49F3D1D8D3867DCEFDD72DF3BF5E18C9", "nrw_test|04998ee9-33ce-4aae-beec-5fa4159e1ec0|0",
						List.of("E44C4FA799E57540306C0671C481522F", "35FA20FE95F627ABE94B940E2D8151B9"), false),
				new ElectionAttributes("510A97E61B9C39447E80282423477C49", "nrw_test|25d225ee-2a75-49ac-b8f5-18a1be37f574|0",
						List.of("E44C4FA799E57540306C0671C481522F", "35FA20FE95F627ABE94B940E2D8151B9"), false),
				new ElectionAttributes("20F59C58F2066E6EA9D2B0CB5A06C500", "nrw_test|ff671047-7e0f-4198-974f-0041a55f1c70|0",
						List.of("E44C4FA799E57540306C0671C481522F", "32DEC2E7976286B6137923EEE88C8F2C"), false),
				new ElectionAttributes("54F39021E41FCE4BC8F3E628A879E7DE", "nrw_test|4ea3eb45-4872-3418-81d9-1e928937fc1b",
						List.of("E44C4FA799E57540306C0671C481522F"), false),
				new ElectionAttributes("CA419868561833EC531DA652BFF60BAD", "nrw_test|d2838d83-b21e-3758-b3db-428094b8c39f",
						List.of("E44C4FA799E57540306C0671C481522F"), false),
				new ElectionAttributes("56C4A9A11EF34F5F2248D81FEA0E71A2", "nrw_test|c2275508-2e7e-33e7-8fb8-4aaa48979288",
						List.of("E44C4FA799E57540306C0671C481522F"), false),
				new ElectionAttributes("2254507D41591634B9D119243099B532", "nrw_test|0e08a1c6-62d3-3e54-8642-6792536ba039",
						List.of("E44C4FA799E57540306C0671C481522F"), false),
				new ElectionAttributes("21B16FFF0D5CC545B42A3D584529C542", "nrw_test|899e6604-8374-370d-961c-e1537d2f7d53",
						List.of("E44C4FA799E57540306C0671C481522F"), false),
				new ElectionAttributes("22293330B603330EF0607F98EBEF5EDB", "nrw_test|1a6ea144-5fe6-376a-a659-aa8d72bb2ad8",
						List.of("E44C4FA799E57540306C0671C481522F"), false)
		);
		final List<Question> questions = List.of(
				new Question("53F321AA9BA9A276174A5473BC8A7D6F", 1, 0, 1, false, List.of("FF2CE3ABAD5123A8D7409DE5400A1F6A"),
						List.of(), "1F76BB600F6B742B7504E30C7D70E07F", List.of(), "-", false, "-", "nrw_test",
						PrimarySecondaryType.STANDARD, List.of(), List.of()),
				new Question("4EA2DAC9C403FF9AE6620F59E1D7BAF2", 6, 1, 1, false,
						List.of("54F39021E41FCE4BC8F3E628A879E7DE", "CA419868561833EC531DA652BFF60BAD", "56C4A9A11EF34F5F2248D81FEA0E71A2",
								"2254507D41591634B9D119243099B532", "21B16FFF0D5CC545B42A3D584529C542", "22293330B603330EF0607F98EBEF5EDB"),
						List.of(), "E44C4FA799E57540306C0671C481522F", List.of(), "-", false, "-", "nrw_test",
						PrimarySecondaryType.STANDARD, List.of(), List.of())
		);
		return new Contest("2CA9ED291466C1AEDB68104DAD367285", "Beispielwahl mit Listen", "Beispielwahl mit Listen", "nrw_test",
				"listsAndCandidates", true, options, attributes, questions);
	}

	/**
	 * Creates the Ballot contest of a write-in election with 4 voting options.
	 *
	 * @param encodedVotingOptions the primes for every option.
	 * @return the {@link Contest}.
	 */
	private Contest genWriteInsContest(final List<String> encodedVotingOptions) {
		final List<ElectionOption> options = List.of(
				new ElectionOption("6E3ACFF82BE3E2BA6F65CA5B093BCFED", "A64F7E171C0CF05AABF31045C507B10D", "NON_BLANK|Rot|Doris|Doris|1961-11-29",
						encodedVotingOptions.get(0)),
				new ElectionOption("08739CE197091396AC869DBDF2B099B7", "EC4E2A02339F33862789B968DDDBAFF6", "NON_BLANK|Gelb|Henry|Henry|1954-11-29",
						encodedVotingOptions.get(1)),
				new ElectionOption("3076870007D7D0899E8F3EA5656AA545", "FC526C398951CFF4A0D1C30EF1329955", "BLANK|EMPTY_CANDIDATE_POSITION-1",
						encodedVotingOptions.get(2)),
				new ElectionOption("6507F66E8016C0075002F2988C517B7D", "8159B5ABB5271E249DED5DA797E96FC8", "WRITE_IN|WRITE_IN_POSITION-1",
						encodedVotingOptions.get(3))
		);
		final List<ElectionAttributes> attributes = List.of(
				new ElectionAttributes("FD7C6A4FCC0457D8A241439AF87D4AB9", "list_for_9bfe1f69-6d35-4966-b281-a5dc39655e3a", List.of(), false),
				new ElectionAttributes("01EC403C8F5405471F1F7DFC90B4A133", "list_for_b5c605ec-9398-41d9-b934-006c548381c3", List.of(), false),
				new ElectionAttributes("C0D59666A6FCA8911863D5D398D41F45", "candidates", List.of(), true),
				new ElectionAttributes("A64F7E171C0CF05AABF31045C507B10D", "majorz_test|9bfe1f69-6d35-4966-b281-a5dc39655e3a|0",
						List.of("C0D59666A6FCA8911863D5D398D41F45", "FD7C6A4FCC0457D8A241439AF87D4AB9"), false),
				new ElectionAttributes("EC4E2A02339F33862789B968DDDBAFF6", "majorz_test|b5c605ec-9398-41d9-b934-006c548381c3|0",
						List.of("C0D59666A6FCA8911863D5D398D41F45", "01EC403C8F5405471F1F7DFC90B4A133"), false),
				new ElectionAttributes("FC526C398951CFF4A0D1C30EF1329955", "majorz_test|1cde3adc-d3b8-3077-95b4-21ac2958a8fe",
						List.of("C0D59666A6FCA8911863D5D398D41F45"), false),
				new ElectionAttributes("8159B5ABB5271E249DED5DA797E96FC8", "majorz_test|f71ffce9-78c9-3621-895b-aebcc0849ad1",
						List.of("C0D59666A6FCA8911863D5D398D41F45"), false)
		);
		final List<Question> questions = List.of(
				new Question("B7AED89BCE41218A3F3AD677D9F491E4", 1, 1, 1, true, List.of("FC526C398951CFF4A0D1C30EF1329955"),
						List.of("8159B5ABB5271E249DED5DA797E96FC8"), "C0D59666A6FCA8911863D5D398D41F45", List.of(), "-", false, "-", "majorz_test",
						PrimarySecondaryType.STANDARD, List.of(), List.of())
		);
		return new Contest("E5BF13375E967AD15F8D7FAF31AEA288", "Beispielwahl mit Write-Ins", "Beispielwahl mit Write-Ins", "majorz_test",
				"listsAndCandidates", true, options, attributes, questions);
	}
}
