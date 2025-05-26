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

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.CandidatePosition;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.List;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.CandidatePositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.DisplayLineInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.DisplayLineInformationType.DisplayLineInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListDescriptionInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListDescriptionInformationType.ListDescriptionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListType;

@Mapper
public interface ListMapper {

	ListMapper INSTANCE = Mappers.getMapper(ListMapper.class);

	@Mapping(target = "candidatePositions", source = "candidatePosition")
	List mapListTypeToList(final ListType listType);

	default ImmutableMap<Language, String> mapListDescriptions(final ListDescriptionInformationType listDescriptionInformationType) {
		return MapperUtils.getLanguageMap(listDescriptionInformationType.getListDescriptionInfo(), ListDescriptionInfo::getLanguage,
				ListDescriptionInfo::getListDescription);
	}

	default ImmutableMap<Language, String> mapDisplayLine(final DisplayLineInformationType displayLineInformationType) {
		if (displayLineInformationType == null) {
			return null;
		}

		return MapperUtils.getLanguageMap(displayLineInformationType.getDisplayLineInfo(), DisplayLineInfo::getLanguage,
				DisplayLineInfo::getDisplayLineText);
	}

	default ImmutableList<CandidatePosition> map(final java.util.List<CandidatePositionType> values) {
		return values.stream()
				.map(CandidatePositionMapper.INSTANCE::map)
				.collect(toImmutableList());
	}

}
