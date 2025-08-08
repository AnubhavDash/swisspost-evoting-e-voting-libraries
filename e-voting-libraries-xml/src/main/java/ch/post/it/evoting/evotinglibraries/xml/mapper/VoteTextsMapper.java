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
package ch.post.it.evoting.evotinglibraries.xml.mapper;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VoteTexts;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteDescriptionInformationType.VoteDescriptionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.VoteType;

@Mapper(uses = BallotMapper.class)
public interface VoteTextsMapper {

	VoteTextsMapper INSTANCE = Mappers.getMapper(VoteTextsMapper.class);

	@Mapping(target = "ballots", source = "ballot")
	VoteTexts voteTypeToVoteTexts(final VoteType voteType);

	default ImmutableMap<Language, String> map(final VoteDescriptionInformationType voteDescriptionInformationType) {
		return MapperUtils.getLanguageMap(voteDescriptionInformationType.getVoteDescriptionInfo(), VoteDescriptionInfo::getLanguage,
				VoteDescriptionInfo::getVoteDescription);
	}

	default ImmutableList<Ballot> map(final List<BallotType> values) {
		return values.stream()
				.map(BallotMapper.INSTANCE::ballotTypeToBallot)
				.collect(toImmutableList());
	}

}
