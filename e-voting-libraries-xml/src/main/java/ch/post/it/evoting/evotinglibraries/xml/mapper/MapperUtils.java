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

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.LanguageType;

public class MapperUtils {

	private MapperUtils() {
		// Intentionally left blank.
	}

	public static <T> ImmutableMap<Language, String> getLanguageMap(final List<T> list, final Function<T, LanguageType> languageExtractor,
			final Function<T, String> textExtractor) {

		return list.stream()
				.map(element -> {
					final Language language = Language.valueOfInsensitive(languageExtractor.apply(element).value());
					final String displayLineText = textExtractor.apply(element);
					return Map.entry(language, displayLineText);
				})
				.collect(ImmutableMap.toImmutableMap(
						Map.Entry::getKey,
						Map.Entry::getValue,
						(a, b) -> {
							throw new IllegalStateException("Duplicated language key.");
						},
						TreeMap::new));
	}

}
