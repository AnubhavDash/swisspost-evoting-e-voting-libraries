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
package ch.post.it.evoting.evotinglibraries.domain.mapper;

import java.time.LocalDateTime;

import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class LocalDateTimeSerializer extends ValueSerializer<LocalDateTime> {

	@Override
	public void serialize(final LocalDateTime localDateTime, final tools.jackson.core.JsonGenerator generator, final SerializationContext context)
			throws JacksonException {
		generator.writeString(LocalDateTimeUtils.format(localDateTime));
	}
}
