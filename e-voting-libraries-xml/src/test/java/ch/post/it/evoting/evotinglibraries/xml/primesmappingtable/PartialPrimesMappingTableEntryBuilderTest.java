/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
package ch.post.it.evoting.evotinglibraries.xml.primesmappingtable;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.election.PartialPrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;
import ch.post.it.evoting.evotinglibraries.xml.XmlFileRepository;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupBallotType;

class PartialPrimesMappingTableEntryBuilderTest {

	private static final ObjectMapper objectMapper = DomainObjectMapper.getNewInstance();

	@Test
	void testDoesNotThrow() throws URISyntaxException {
		final URI uri = PartialPrimesMappingTableEntryBuilderTest.class.getClassLoader()
				.getResource("testdata/election-events/Post_E2E_DEV/D1/data-integration-service/configuration-anonymized.xml").toURI();
		final Path configurationPath = Path.of(uri);

		final XmlFileRepository<Configuration> repository = new XmlFileRepository<>();
		final Configuration configuration = repository.read(configurationPath, "/xsd/evoting-config-8-0.xsd", Configuration.class);
		final ImmutableList<String> domainsOfInfluence = Stream.concat(
						configuration.getContest().getElectionGroupBallot().stream().map(ElectionGroupBallotType::getDomainOfInfluence),
						configuration.getContest().getVoteInformation().stream().map(voteInformation -> voteInformation.getVote().getDomainOfInfluence()))
				.collect(toImmutableList());
		final ImmutableList<PartialPrimesMappingTableEntry> partialPrimesMappingTableEntries = PartialPrimesMappingTableEntryBuilder.create(
				configuration,
				domainsOfInfluence);

		assertDoesNotThrow(() -> objectMapper.writeValueAsString(partialPrimesMappingTableEntries));
	}

}
