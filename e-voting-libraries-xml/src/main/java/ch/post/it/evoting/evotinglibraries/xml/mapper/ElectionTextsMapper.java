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
package ch.post.it.evoting.evotinglibraries.xml.mapper;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.Map;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionInformation;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AbstentionPositionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupType;

@Mapper
public interface ElectionTextsMapper {

	ElectionTextsMapper INSTANCE = Mappers.getMapper(ElectionTextsMapper.class);

	default ElectionTexts electionTypeToElectionTexts(final ElectionGroupType electionGroupType,
			final Map<String, AbstentionPositionsType> abstentionPositionsMap) {

		final ImmutableList<ElectionInformation> electionsInformation = electionGroupType.getElectionInformation().stream()
				.map(electionInformation ->
						ElectionInformationMapper.INSTANCE.electionInformationTypeToElectionInformation(electionInformation,
								abstentionPositionsMap.get(electionInformation.getElection().getElectionIdentification())))
				.collect(toImmutableList());

		return new ElectionTexts(
				electionGroupType.getElectionGroupIdentification(),
				electionGroupType.getDomainOfInfluence(),
				electionGroupType.getElectionGroupPosition(),
				electionsInformation);
	}
}
