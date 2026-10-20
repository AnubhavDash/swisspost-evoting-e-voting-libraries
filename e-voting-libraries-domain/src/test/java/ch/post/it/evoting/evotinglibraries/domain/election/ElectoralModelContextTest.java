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
package ch.post.it.evoting.evotinglibraries.domain.election;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.MAXIMUM_XS_TOKEN_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.internal.math.TestRandomService;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ZqGroupGenerator;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainJsonMapper;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

import tools.jackson.databind.json.JsonMapper;

@DisplayName("ElectoralModelContext")
class ElectoralModelContextTest {

	private static final TestRandomService randomService = new TestRandomService();
	private static final ZqGroup Z_2 = new ZqGroup(BigInteger.TWO);
	private static final ZqGroupGenerator z2GroupGenerator = new ZqGroupGenerator(Z_2);

	private int t;
	private int eta;
	private NumberOfSelectionsVector numberOfSelectionsVector;
	private ImmutableList<String> domainsOfInfluence;
	private PresentationGroupsVector presentationGroupsVector;
	private AbstentionGroupsVector abstentionGroupsVector;

	@BeforeEach
	void setUp() {
		t = randomService.genRandomInteger(2, 11);
		eta = randomService.genRandomInteger(1, t);

		final ImmutableList<Integer> psiVector = IntStream.range(0, t)
				.mapToObj(_ -> randomService.genRandomInteger(1, 6))
				.collect(toImmutableList());
		numberOfSelectionsVector = new NumberOfSelectionsVector(psiVector);

		domainsOfInfluence = IntStream.range(0, t)
				.mapToObj(_ -> UUID.randomUUID().toString())
				.collect(toImmutableList());

		final ImmutableList<Integer> pgVector = IntStream.range(0, t).mapToObj(i -> Math.min(i, eta - 1)).collect(toImmutableList());
		presentationGroupsVector = new PresentationGroupsVector(pgVector);

		final GroupVector<ZqElement, ZqGroup> agVector = z2GroupGenerator.genRandomZqElementVector(eta);
		abstentionGroupsVector = new AbstentionGroupsVector(agVector);
	}

	@Test
	@DisplayName("serialization round-trip preserves values")
	void serializationRoundTrip() {
		final ElectoralModelContext electoralModelContext = new ElectoralModelContext(
				numberOfSelectionsVector, domainsOfInfluence, presentationGroupsVector, abstentionGroupsVector);

		final JsonMapper jsonMapper = DomainJsonMapper.getNewInstance();
		final String json = jsonMapper.writeValueAsString(electoralModelContext);

		final ElectoralModelContext deserialized = jsonMapper.readValue(json, ElectoralModelContext.class);

		assertEquals(electoralModelContext, deserialized);
	}

	@Nested
	@DisplayName("constructed with")
	class ConstructorTest {

		@Test
		@DisplayName("valid parameters does not throw")
		void validParams() {
			assertDoesNotThrow(() -> new ElectoralModelContext(
					numberOfSelectionsVector, domainsOfInfluence, presentationGroupsVector, abstentionGroupsVector));
		}

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParams() {
			assertThrows(NullPointerException.class, () -> new ElectoralModelContext(
					null, domainsOfInfluence, presentationGroupsVector, abstentionGroupsVector));
			assertThrows(NullPointerException.class, () -> new ElectoralModelContext(
					numberOfSelectionsVector, null, presentationGroupsVector, abstentionGroupsVector));
			assertThrows(NullPointerException.class, () -> new ElectoralModelContext(
					numberOfSelectionsVector, domainsOfInfluence, null, abstentionGroupsVector));
			assertThrows(NullPointerException.class, () -> new ElectoralModelContext(
					numberOfSelectionsVector, domainsOfInfluence, presentationGroupsVector, null));
		}

		@Test
		@DisplayName("empty domains of influence throws IllegalArgumentException")
		void emptyDomainsOfInfluence() {
			final ImmutableList<String> emptyDomainsOfInfluence = ImmutableList.emptyList();

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectoralModelContext(numberOfSelectionsVector, emptyDomainsOfInfluence,
							presentationGroupsVector, abstentionGroupsVector));
			assertEquals("The domains of influence must not be empty.", exception.getMessage());
		}

		@Test
		@DisplayName("duplicated domains of influence throws IllegalArgumentException")
		void duplicatedDomainsOfInfluence() {
			final ImmutableList<String> duplicatedDomainsOfInfluence =
					domainsOfInfluence.subList(0, domainsOfInfluence.size() - 1).append(domainsOfInfluence.getFirst());

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectoralModelContext(numberOfSelectionsVector, duplicatedDomainsOfInfluence, presentationGroupsVector,
							abstentionGroupsVector));
			assertEquals("The domains of influence must not contain duplicates. [domainsOfInfluence: %s]".formatted(duplicatedDomainsOfInfluence),
					exception.getMessage());
		}

		@Test
		@DisplayName("invalid domain of influence throws FailedValidationException")
		void invalidDomainsOfInfluence() {
			final String invalidDoi = "domain with space";
			final ImmutableList<String> invalidDomainsOfInfluence = ImmutableList.of(invalidDoi);
			final String expectedPattern = String.format("^[\\w-]{1,%s}$", MAXIMUM_XS_TOKEN_LENGTH);

			final FailedValidationException exception = assertThrows(FailedValidationException.class,
					() -> new ElectoralModelContext(numberOfSelectionsVector, invalidDomainsOfInfluence,
							presentationGroupsVector, abstentionGroupsVector));
			assertEquals(
					String.format("The given string does not comply with the required format. [string: %s, format: %s].",
							invalidDoi, expectedPattern),
					exception.getMessage());
		}

		@Test
		@DisplayName("domains of influence size strictly bigger than t throws IllegalArgumentException")
		void domainsOfInfluenceSizeStrictlyBiggerThanT() {
			final ImmutableList<String> wrongSizeDomainsOfInfluence = Stream.concat(
							domainsOfInfluence.stream(), Stream.of(UUID.randomUUID().toString()))
					.collect(toImmutableList());

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectoralModelContext(numberOfSelectionsVector, wrongSizeDomainsOfInfluence,
							presentationGroupsVector, abstentionGroupsVector));
			assertEquals(
					String.format(
							"The size of the domains of influence must be smaller or equal to t. [domainsOfInfluenceSize: %s, t: %s].",
							wrongSizeDomainsOfInfluence.size(), t),
					exception.getMessage());
		}

		@Test
		@DisplayName("presentation groups vector size different from number of selections vector size throws IllegalArgumentException")
		void presentationGroupsVectorDifferentSize() {
			final ImmutableList<Integer> pgVector = Stream.concat(
							presentationGroupsVector.values().stream(), Stream.of(presentationGroupsVector.values().getLast()))
					.collect(toImmutableList());
			final PresentationGroupsVector wrongSizePresentationGroupsVector = new PresentationGroupsVector(pgVector);

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectoralModelContext(numberOfSelectionsVector, domainsOfInfluence,
							wrongSizePresentationGroupsVector, abstentionGroupsVector));
			assertEquals(
					String.format(
							"The size of the number of selections vector and the size of the presentation groups vector must be equal. [numberOfSelectionsVectorSize: %s, presentationGroupsVectorSize: %s]",
							t, wrongSizePresentationGroupsVector.size()),
					exception.getMessage());
		}

		@Test
		@DisplayName("domains of influence size smaller than t does not throw")
		void domainsOfInfluenceSmallerThanT() {
			final ImmutableList<String> smallerDomainsOfInfluence = domainsOfInfluence.stream()
					.limit(Math.max(0, t - 1))
					.collect(toImmutableList());

			assertDoesNotThrow(() -> new ElectoralModelContext(numberOfSelectionsVector, smallerDomainsOfInfluence,
					presentationGroupsVector, abstentionGroupsVector));
		}

		@Test
		@DisplayName("last presentation group not equal to abstention groups vector size throws IllegalArgumentException")
		void lastPresentationGroupMismatch() {
			final int wrongEta = eta + 1;
			final AbstentionGroupsVector wrongAbstentionGroupsVector = new AbstentionGroupsVector(
					z2GroupGenerator.genRandomZqElementVector(wrongEta));

			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
					() -> new ElectoralModelContext(numberOfSelectionsVector, domainsOfInfluence,
							presentationGroupsVector, wrongAbstentionGroupsVector));
			assertEquals(
					String.format(
							"The last element of the presentation groups vector must be equal to the size of the abstention groups vector - 1. [presentationGroupsLastElement: %s, abstentionGroupsVectorSize - 1: %s]",
							presentationGroupsVector.values().getLast(), wrongEta - 1),
					exception.getMessage());
		}
	}
}
