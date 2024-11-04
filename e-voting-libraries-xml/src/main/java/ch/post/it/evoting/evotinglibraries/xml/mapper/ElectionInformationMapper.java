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
package ch.post.it.evoting.evotinglibraries.xml.mapper;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Candidate;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionInformation;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.WriteInCandidate;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidateType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.WriteInCandidateType;

@Mapper(uses = { ElectionMapper.class, CandidateMapper.class, ListMapper.class, EmptyListMapper.class, WriteInCandidateMapper.class })
public interface ElectionInformationMapper {

	ElectionInformationMapper INSTANCE = Mappers.getMapper(ElectionInformationMapper.class);

	@Mapping(target = "candidates", source = "candidate")
	@Mapping(target = "lists", source = "list")
	@Mapping(target = "writeInCandidates", source = "writeInCandidate")
	@Mapping(target = "implicitWriteInCandidates", source = "implicitWriteInCandidate")
	ElectionInformation electionInformationTypeToElectionInformation(final ElectionInformationType electionInformationType);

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

	default ImmutableList<WriteInCandidate> mapWriteInCandidates(final List<WriteInCandidateType> values) {
		return values.stream()
				.map(WriteInCandidateMapper.INSTANCE::mapWriteInCandidateType)
				.collect(toImmutableList());
	}

	default ImmutableList<String> mapImplicitWriteInCandidates(final List<String> values) {
		return values.stream().collect(toImmutableList());
	}
}
