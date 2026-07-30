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

import java.util.List;
import java.util.Optional;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.AbstentionPosition;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Candidate;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionInformation;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.WriteInPosition;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AbstentionPositionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListUnionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.WriteInPositionType;

@Mapper(uses = { ElectionMapper.class, EmptyListMapper.class })
public interface ElectionInformationMapper {

	ElectionInformationMapper INSTANCE = Mappers.getMapper(ElectionInformationMapper.class);

	@Mapping(target = "candidates", source = "electionInformationType.candidate")
	@Mapping(target = "lists", source = "electionInformationType.list")
	@Mapping(target = "listUnions", source = "electionInformationType.listUnion")
	@Mapping(target = "writeInPositions", source = "electionInformationType.writeInPosition")
	@Mapping(target = "implicitWriteInCandidates", source = "electionInformationType.implicitWriteInCandidate")
	@Mapping(target = "abstentionPositions", source = "abstentionPositionsType")
	ElectionInformation electionInformationTypeToElectionInformation(final ElectionInformationType electionInformationType,
			final AbstentionPositionsType abstentionPositionsType);

	default ImmutableList<Candidate> mapCandidates(final List<CandidateType> values) {
		return values.stream()
				.map(CandidateMapper.INSTANCE::candidateTypeToCandidate)
				.collect(toImmutableList());
	}

	default ImmutableList<ch.post.it.evoting.evotinglibraries.domain.electoralmodel.List> mapLists(final List<ListType> values) {
		return values.stream()
				.map(ListMapper.INSTANCE::mapListTypeToList)
				.collect(toImmutableList());
	}

	default ImmutableList<ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ListUnion> mapListUnions(final List<ListUnionType> values) {
		return values.stream()
				.map(ListUnionMapper.INSTANCE::mapListUnionTypeToListUnion)
				.collect(toImmutableList());
	}

	default ImmutableList<WriteInPosition> mapWriteInPositions(final List<WriteInPositionType> values) {
		return values.stream()
				.map(WriteInPositionMapper.INSTANCE::map)
				.collect(toImmutableList());
	}

	default ImmutableList<String> mapImplicitWriteInCandidates(final List<String> values) {
		return ImmutableList.from(values);
	}

	default ImmutableList<AbstentionPosition> mapAbstentionPositions(final AbstentionPositionsType abstentionPositionsType) {
		return Optional.ofNullable(abstentionPositionsType)
				.map(abstentionPositions ->
						abstentionPositions.getAbstentionPosition().stream()
								.map(AbstentionPositionMapper.INSTANCE::map)
								.collect(toImmutableList()))
				.orElseGet(ImmutableList::emptyList);
	}

}
