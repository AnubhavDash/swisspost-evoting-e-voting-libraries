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
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.AbstentionPosition;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AbstentionPositionsType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteDescriptionInformationType.VoteDescriptionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;

@Mapper
public interface VoteTextsMapper {

	VoteTextsMapper INSTANCE = Mappers.getMapper(VoteTextsMapper.class);

	@Mapping(target = "ballots", source = "voteType.ballot")
	@Mapping(target = "abstentionPositions", source = "abstentionPositionsType")
	VoteTexts voteTypeToVoteTexts(final VoteType voteType, final AbstentionPositionsType abstentionPositionsType);

	default ImmutableMap<Language, String> mapDescriptions(final VoteDescriptionInformationType voteDescriptionInformationType) {
		return MapperUtils.getLanguageMap(voteDescriptionInformationType.getVoteDescriptionInfo(), VoteDescriptionInfo::getLanguage,
				VoteDescriptionInfo::getVoteDescription);
	}

	default ImmutableList<Ballot> mapBallots(final List<BallotType> values) {
		return values.stream()
				.map(BallotMapper.INSTANCE::ballotTypeToBallot)
				.collect(toImmutableList());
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
