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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ElectionTexts;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.PresentationGroup;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AbstentionPositionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupDescriptionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupDescriptionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionGroupsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupElectionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PresentationGroupVotesType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteInformationType;

@Mapper
public interface PresentationGroupsMapper {

	PresentationGroupsMapper INSTANCE = Mappers.getMapper(PresentationGroupsMapper.class);

	default PresentationGroup presentationGroupTypeToPresentationGroup(final Configuration configuration,
			final PresentationGroupType presentationGroupType) {

		final boolean abstentionAllowed = presentationGroupType.isAbstentionAllowed();

		return new PresentationGroup(
				presentationGroupType.getPresentationGroupIdentification(),
				mapDescriptions(presentationGroupType.getPresentationGroupDescriptions()),
				presentationGroupType.getPosition(),
				abstentionAllowed,
				mapVotesTexts(configuration, presentationGroupType.getVotes(), abstentionAllowed),
				mapElectionsTexts(configuration, presentationGroupType.getElectionGroups(), abstentionAllowed));
	}

	default ImmutableMap<Language, String> mapDescriptions(final PresentationGroupDescriptionsType presentationGroupDescriptionsType) {
		return MapperUtils.getLanguageMap(presentationGroupDescriptionsType.getPresentationGroupDescription(),
				PresentationGroupDescriptionType::getLanguage, PresentationGroupDescriptionType::getDescription);
	}

	default ImmutableList<VoteTexts> mapVotesTexts(final Configuration configuration, final PresentationGroupVotesType presentationGroupVotesType,
			final boolean abstentionAllowed) {

		final List<VoteInformationType> voteInformation = configuration.getContest().getVoteInformation();

		// The votes are optional.
		if (presentationGroupVotesType == null || voteInformation == null) {
			return ImmutableList.emptyList();
		}

		// Map used to find to which presentation group the vote belongs to and then get its corresponding abstention positions for the mapper.
		final Map<String, AbstentionPositionsType> presentationGroups = new HashMap<>();
		presentationGroupVotesType.getVote()
				.forEach(vote ->
						presentationGroups.put(
								vote.getVoteIdentification(),
								abstentionAllowed ? vote.getAbstentionPositions() : null));

		return voteInformation.stream()
				.map(VoteInformationType::getVote)
				.filter(voteType -> presentationGroups.containsKey(voteType.getVoteIdentification()))
				.map(voteType ->
						VoteTextsMapper.INSTANCE.voteTypeToVoteTexts(voteType, presentationGroups.get(voteType.getVoteIdentification())))
				.collect(toImmutableList());
	}

	default ImmutableList<ElectionTexts> mapElectionsTexts(final Configuration configuration,
			final PresentationGroupElectionGroupsType presentationGroupElectionGroupsType, final boolean abstentionAllowed) {

		final List<ElectionGroupType> electionGroups = configuration.getContest().getElectionGroup();

		// The election groups are optional.
		if (presentationGroupElectionGroupsType == null || electionGroups == null) {
			return ImmutableList.emptyList();
		}

		// Map used to find to which presentation group the election group belongs to.
		// The inner map is used to get the abstention positions corresponding to the election for the mapper.
		final Map<String, Map<String, AbstentionPositionsType>> presentationGroups = new HashMap<>();
		for (final PresentationGroupElectionGroupType pgElectionGroup : presentationGroupElectionGroupsType.getElectionGroup()) {
			final Map<String, AbstentionPositionsType> innerMap = new HashMap<>();
			for (final PresentationGroupElectionsType elections : pgElectionGroup.getElections()) {
				for (final PresentationGroupElectionType election : elections.getElection()) {
					innerMap.put(
							election.getElectionIdentification(),
							abstentionAllowed ? election.getAbstentionPositions() : null);
				}
			}
			presentationGroups.put(pgElectionGroup.getElectionGroupIdentification(), innerMap);
		}

		return electionGroups.stream()
				.filter(electionGroupType -> presentationGroups.containsKey(electionGroupType.getElectionGroupIdentification()))
				.map(electionGroupType ->
						ElectionTextsMapper.INSTANCE.electionTypeToElectionTexts(electionGroupType,
								presentationGroups.get(electionGroupType.getElectionGroupIdentification())))
				.collect(toImmutableList());
	}

}
