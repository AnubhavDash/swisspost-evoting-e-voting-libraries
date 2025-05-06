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

import org.mapstruct.Mapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.PositionTextInfoType;

@Mapper
public interface PositionTextInfoMapper {

	default ImmutableMap<Language, String> mapEmptyPositionText(final PositionTextInfoType positionTextInfoType) {
		return MapperUtils.getLanguageMap(positionTextInfoType.getPositionText(), PositionTextInfoType.PositionText::getLanguage,
				PositionTextInfoType.PositionText::getPositionTextLong);
	}

}
