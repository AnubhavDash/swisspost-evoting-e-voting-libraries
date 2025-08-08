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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Optional;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.ValidationMessage;

public class JsonSchemaValidation {

	private JsonSchemaValidation() {
		// Intentionally left blank.
	}

	/**
	 * Validates the given JSON node against the given schema.
	 *
	 * @param node   the JSON node to validate.
	 * @param schema the schema to validate against.
	 * @return the validated JSON node.
	 * @throws NullPointerException      if any parameter is null.
	 * @throws FailedValidationException if the JSON node is invalid.
	 */
	public static JsonNode validate(final JsonNode node, final JsonSchema schema) throws FailedValidationException {
		checkNotNull(node);
		checkNotNull(schema);

		final Set<ValidationMessage> assertions = schema.validate(node.toString(), InputFormat.JSON, executionContext ->
				// By default, since Draft 2019-09 of json-schema, the format keyword only generates annotations and not assertions.
				executionContext.getExecutionConfig().setFormatAssertionsEnabled(false)
		);

		final Optional<ValidationMessage> validationMessage = assertions.stream().findFirst();
		if (validationMessage.isPresent()) {
			throw new FailedValidationException(validationMessage.get().getError());
		}
		return node;
	}
}
