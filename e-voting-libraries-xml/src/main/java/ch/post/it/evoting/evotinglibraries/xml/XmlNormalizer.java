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

import java.util.Collections;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ch.ech.xmlns.ech_0222._1.ElectionRawDataType;
import ch.ech.xmlns.ech_0222._1.EventRawDataDelivery;
import ch.ech.xmlns.ech_0222._1.RawDataType;

public class XmlNormalizer {

	private static final Logger LOGGER = LoggerFactory.getLogger(XmlNormalizer.class);

	/**
	 * Normalize recursively write-ins in the Delivery object for ech-0222
	 *
	 * @param toNormalize the object to normalize
	 * @return the object normalized in place
	 */
	public ch.ech.xmlns.ech_0222._1.Delivery normalizeWriteInsEch0222(final ch.ech.xmlns.ech_0222._1.Delivery toNormalize) {
		Optional.ofNullable(toNormalize)
				.map(ch.ech.xmlns.ech_0222._1.Delivery::getRawDataDelivery)
				.map(EventRawDataDelivery::getRawData)
				.ifPresent(this::normalizeWriteInsEch0222RawData);

		return toNormalize;
	}

	private void normalizeWriteInsEch0222RawData(final RawDataType toNormalize) {
		Optional.ofNullable(toNormalize)
				.map(RawDataType::getCountingCircleRawData)
				.orElse(Collections.emptyList())
				.forEach(countingCircleRawData -> Optional.ofNullable(countingCircleRawData.getElectionGroupBallotRawData())
						.orElse(Collections.emptyList())
						.forEach(electionGroupBallotRawData -> electionGroupBallotRawData.getElectionRawData()
								.forEach(electionRawDataType -> electionRawDataType.getBallotRawData()
										.forEach(ballotRawData -> ballotRawData.getBallotPosition()
												.forEach(ballotPosition ->
														Optional.ofNullable(ballotPosition.getCandidate())
																.ifPresent(candidate -> normalizeWriteIn(candidate,
																		ElectionRawDataType.BallotRawData.BallotPosition.Candidate::getWriteIn,
																		ElectionRawDataType.BallotRawData.BallotPosition.Candidate::setWriteIn)
																)
												)
										)
								)
						)
				);
	}

	private <T> void normalizeWriteIn(final T object, final Function<T, String> getWriteIn, final BiConsumer<T, String> setWriteIn) {
		Optional.ofNullable(getWriteIn.apply(object))
				.ifPresent(writeIn -> {
					final String xsTokenNormalizedWriteIn = XmlUtils.xsTokenNormalize(writeIn);
					final String normalizedWriteIn = xsTokenNormalizedWriteIn.equals("") ? "-" : xsTokenNormalizedWriteIn;
					if (!normalizedWriteIn.equals(writeIn)) {
						LOGGER.info("Write-in was normalized. [original: {}, normalized: {}]", writeIn, normalizedWriteIn);
					}
					setWriteIn.accept(object, normalizedWriteIn);
				});
	}

}

