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
package ch.post.it.evoting.evotinglibraries.xml;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.ech.xmlns.ech_0110._4.CandidateResultType;
import ch.ech.xmlns.ech_0110._4.CountingCircleResultsType;
import ch.ech.xmlns.ech_0110._4.Delivery;
import ch.ech.xmlns.ech_0110._4.ElectionGroupResultsType;
import ch.ech.xmlns.ech_0110._4.ElectionResultType;
import ch.ech.xmlns.ech_0110._4.EventResultDelivery;
import ch.ech.xmlns.ech_0222._1.ElectionRawDataType;
import ch.ech.xmlns.ech_0222._1.EventRawDataDelivery;
import ch.ech.xmlns.ech_0222._1.RawDataType;

class XmlNormalizerTest {

	@ParameterizedTest
	@MethodSource("provideStringsForNormalizeOnDeliveryWithWriteIn")
	void normalizeOnDeliveryWithWriteIn(final String inputWriteIn, final String expectedOutputWriteIn) {
		final Delivery delivery = createEch0110DeliveryWithWriteIn(inputWriteIn);
		final Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0110(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(createEch0110DeliveryWithWriteIn(expectedOutputWriteIn));
	}

	@Test
	void normalizeOnDeliveryWithNoWriteIns() {
		final Delivery delivery = new Delivery();
		final Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0110(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(new Delivery());
	}

	private static Stream<Arguments> provideStringsForNormalizeOnDeliveryWithWriteIn() {
		return Stream.of(
				Arguments.of(" ", "-"),
				Arguments.of("test  two spaces", "test two spaces"),
				Arguments.of("test two spaces", "test two spaces")
		);
	}

	private Delivery createEch0110DeliveryWithWriteIn(final String writeIn) {
		final CandidateResultType candidateResultType = new CandidateResultType().withWriteIn(writeIn);
		final ElectionResultType.ProportionalElection proportionalElection = new ElectionResultType.ProportionalElection().withCandidate(
				candidateResultType);
		final ElectionResultType.MajoralElection majoralElection = new ElectionResultType.MajoralElection().withCandidate(candidateResultType);
		final ElectionResultType.ElectedCandidate electedCandidate = new ElectionResultType.ElectedCandidate().withWriteIn(writeIn);
		final ElectionResultType electionResultType = new ElectionResultType().withElectedCandidate(electedCandidate)
				.withMajoralElection(majoralElection).withProportionalElection(proportionalElection);
		final ElectionGroupResultsType electionGroupResultsType = new ElectionGroupResultsType().withElectionResults(electionResultType);
		final CountingCircleResultsType countingCircleResultsType = new CountingCircleResultsType().withElectionGroupResults(
				electionGroupResultsType);
		final EventResultDelivery eventResultDelivery = new EventResultDelivery();
		eventResultDelivery.withCountingCircleResults(countingCircleResultsType);
		final Delivery delivery = new Delivery();
		delivery.withResultDelivery(eventResultDelivery);
		return delivery;
	}

	@ParameterizedTest
	@MethodSource("provideStringsForNormalizeOnEch0220DeliveryWithWriteIn")
	void normalizeOnEch0220DeliveryWithWriteIn(final String inputWriteIn, final String expectedOutputWriteIn) {
		final ch.ech.xmlns.ech_0222._1.Delivery delivery = createEch0220DeliveryWithWriteIn(inputWriteIn);
		final ch.ech.xmlns.ech_0222._1.Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0220(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(createEch0220DeliveryWithWriteIn(expectedOutputWriteIn));
	}

	@Test
	void normalizeOnEch0220DeliveryWithNoWriteIns() {
		final ch.ech.xmlns.ech_0222._1.Delivery delivery = new ch.ech.xmlns.ech_0222._1.Delivery();
		final ch.ech.xmlns.ech_0222._1.Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0220(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(new ch.ech.xmlns.ech_0222._1.Delivery());
	}

	private ch.ech.xmlns.ech_0222._1.Delivery createEch0220DeliveryWithWriteIn(final String writeIn) {
		final ElectionRawDataType.BallotRawData.BallotPosition.Candidate candidate = new ElectionRawDataType.BallotRawData.BallotPosition.Candidate();
		candidate.withWriteIn(writeIn);
		final ElectionRawDataType.BallotRawData.BallotPosition ballotPosition = new ElectionRawDataType.BallotRawData.BallotPosition();
		ballotPosition.withCandidate(candidate);
		final ElectionRawDataType.BallotRawData ballotRawData = new ElectionRawDataType.BallotRawData();
		ballotRawData.withBallotPosition(ballotPosition);
		final ElectionRawDataType electionRawDataType = new ElectionRawDataType();
		electionRawDataType.withBallotRawData(ballotRawData);
		final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroupBallotRawData = new RawDataType.CountingCircleRawData.ElectionGroupBallotRawData();
		electionGroupBallotRawData.withElectionRawData(electionRawDataType);
		final RawDataType.CountingCircleRawData countingCircleRawData = new RawDataType.CountingCircleRawData();
		countingCircleRawData.withElectionGroupBallotRawData(electionGroupBallotRawData);
		final RawDataType rawDataType = new RawDataType();
		rawDataType.withCountingCircleRawData(countingCircleRawData);
		final EventRawDataDelivery eventRawDataDelivery = new EventRawDataDelivery();
		eventRawDataDelivery.withRawData(rawDataType);
		final ch.ech.xmlns.ech_0222._1.Delivery delivery = new ch.ech.xmlns.ech_0222._1.Delivery();
		return delivery.withRawDataDelivery(eventRawDataDelivery);
	}

	private static Stream<Arguments> provideStringsForNormalizeOnEch0220DeliveryWithWriteIn() {
		return Stream.of(
				Arguments.of(" ", "-"),
				Arguments.of("test  two spaces", "test two spaces"),
				Arguments.of("test two spaces", "test two spaces")
		);
	}

}