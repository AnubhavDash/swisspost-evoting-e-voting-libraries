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

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.ech.xmlns.ech_0222._3.Delivery;
import ch.ech.xmlns.ech_0222._3.ElectionRawDataType;
import ch.ech.xmlns.ech_0222._3.EventRawDataDelivery;
import ch.ech.xmlns.ech_0222._3.RawDataType;

class XmlNormalizerTest {

	@ParameterizedTest
	@MethodSource("provideStringsForNormalizeOnEch0222DeliveryWithWriteIn")
	void normalizeOnEch0222DeliveryWithWriteIn(final String inputWriteIn, final String expectedOutputWriteIn) {
		final Delivery delivery = createEch0222DeliveryWithWriteIn(inputWriteIn);
		final Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0222(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(createEch0222DeliveryWithWriteIn(expectedOutputWriteIn));
	}

	@Test
	void normalizeOnEch0222DeliveryWithNoWriteIns() {
		final Delivery delivery = new Delivery();
		final Delivery normalizedDelivery = new XmlNormalizer().normalizeWriteInsEch0222(delivery);
		assertThat(normalizedDelivery)
				.usingRecursiveComparison()
				.isEqualTo(new Delivery());
	}

	private Delivery createEch0222DeliveryWithWriteIn(final String writeIn) {
		final ElectionRawDataType.BallotPosition.Candidate candidate = new ElectionRawDataType.BallotPosition.Candidate()
				.withWriteIn(writeIn);
		final ElectionRawDataType.BallotPosition ballotPosition = new ElectionRawDataType.BallotPosition()
				.withCandidate(candidate);
		final ElectionRawDataType electionRawDataType = new ElectionRawDataType()
				.withBallotPosition(ballotPosition);
		final RawDataType.CountingCircleRawData.ElectionGroupBallotRawData electionGroupBallotRawData = new RawDataType.CountingCircleRawData.ElectionGroupBallotRawData()
				.withElectionRawData(electionRawDataType);
		final RawDataType.CountingCircleRawData countingCircleRawData = new RawDataType.CountingCircleRawData()
				.withElectionGroupBallotRawData(electionGroupBallotRawData);
		final RawDataType rawDataType = new RawDataType()
				.withCountingCircleRawData(countingCircleRawData);
		final EventRawDataDelivery eventRawDataDelivery = new EventRawDataDelivery()
				.withRawData(rawDataType);
		return new Delivery()
				.withRawDataDelivery(eventRawDataDelivery);
	}

	private static Stream<Arguments> provideStringsForNormalizeOnEch0222DeliveryWithWriteIn() {
		return Stream.of(
				Arguments.of("", "-"),
				Arguments.of(" ", "-"),
				Arguments.of("test  two spaces", "test two spaces"),
				Arguments.of("test two spaces", "test two spaces")
		);
	}

}
