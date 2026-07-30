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

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.EmptyPosition;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyListType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.EmptyPositionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.ListDescriptionInformationType;

@Mapper(uses = { EmptyPositionMapper.class })
public interface EmptyListMapper {

	@Mapping(target = "emptyPositions", source = "emptyPosition")
	EmptyList emptyListTypeToEmptyList(final EmptyListType emptyListType);

	default ImmutableMap<Language, String> mapDescription(final ListDescriptionInformationType listDescriptionInformationType) {
		return MapperUtils.getLanguageMap(listDescriptionInformationType.getListDescriptionInfo(),
				ListDescriptionInformationType.ListDescriptionInfo::getLanguage,
				ListDescriptionInformationType.ListDescriptionInfo::getListDescription);
	}

	default ImmutableList<EmptyPosition> map(final List<EmptyPositionType> values) {
		return values.stream()
				.map(EmptyPositionMapper.INSTANCE::emptyPositionTypeToEmptyPosition)
				.collect(toImmutableList());
	}

}
