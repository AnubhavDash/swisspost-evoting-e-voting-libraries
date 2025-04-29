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

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Election;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.ReferencedElectionInformation;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionDescriptionInformationType.ElectionDescriptionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionRulesExplanationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionRulesExplanationType.DisplayLineInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ElectionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ReferencedElectionInformationType;

@Mapper
public interface ElectionMapper {

	@Mapping(target = "referencedElectionsInformation", source = "referencedElection")
	Election electionTypeToElection(final ElectionType electionType);

	default ImmutableMap<Language, String> mapDescription(final ElectionDescriptionInformationType electionDescriptionInformationType) {
		return MapperUtils.getLanguageMap(electionDescriptionInformationType.getElectionDescriptionInfo(), ElectionDescriptionInfo::getLanguage,
				ElectionDescriptionInfo::getElectionDescription);
	}

	default ImmutableMap<Language, String> mapExplanation(final ElectionRulesExplanationType electionRulesExplanationType) {
		if (electionRulesExplanationType == null) {
			return null;
		}

		return MapperUtils.getLanguageMap(electionRulesExplanationType.getDisplayLineInfo(), DisplayLineInfo::getLanguage,
				DisplayLineInfo::getDisplayLineText);
	}

	default ImmutableList<ReferencedElectionInformation> map(final List<ReferencedElectionInformationType> values) {
		return values.stream()
				.map(ReferencedElectionInformationMapper.INSTANCE::map)
				.collect(toImmutableList());
	}
}
