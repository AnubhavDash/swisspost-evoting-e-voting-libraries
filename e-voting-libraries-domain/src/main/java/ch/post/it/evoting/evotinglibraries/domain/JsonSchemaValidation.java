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
package ch.post.it.evoting.evotinglibraries.domain;

import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.InputFormat;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

public class JsonSchemaValidation {

	private static final JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012, builder ->
			builder.schemaMappers(schemaMappers -> schemaMappers.mapPrefix("https://evoting.ch/",
					"classpath:json-schema/ch/post/it/evoting/evotinglibraries/domain/"))
	);
	private static final SchemaValidatorsConfig config = SchemaValidatorsConfig.builder().build();

	public static final JsonSchema CONTROL_COMPONENT_BALLOT_BOX_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/tally/ControlComponentBallotBoxPayload.schema.json"), config);
	public static final JsonSchema CONTROL_COMPONENT_CODE_SHARES_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/returncodes/ControlComponentCodeSharesPayload.schema.json"), config);
	public static final JsonSchema CONTROL_COMPONENT_PUBLIC_KEYS_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/configuration/ControlComponentPublicKeysPayload.schema.json"), config);
	public static final JsonSchema CONTROL_COMPONENT_SHUFFLE_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/mixnet/ControlComponentShufflePayload.schema.json"), config);
	public static final JsonSchema ELECTION_EVENT_CONTEXT_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/mixnet/ElectionEventContextPayload.schema.json"), config);
	public static final JsonSchema SETUP_COMPONENT_PUBLIC_KEYS_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/mixnet/SetupComponentPublicKeysPayload.schema.json"), config);
	public static final JsonSchema SETUP_COMPONENT_TALLY_DATA_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/configuration/SetupComponentTallyDataPayload.schema.json"), config);
	public static final JsonSchema SETUP_COMPONENT_VERIFICATION_DATA_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/returncodes/SetupComponentVerificationDataPayload.schema.json"), config);
	public static final JsonSchema TALLY_COMPONENT_SHUFFLE_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/mixnet/TallyComponentShufflePayload.schema.json"), config);

	private JsonSchemaValidation() {
		// Left black intentionally
	}

	public static JsonNode validateJson(final JsonNode node, final JsonSchema schema) throws FailedValidationException {
		final Set<ValidationMessage> assertions = schema.validate(node.toString(), InputFormat.JSON, executionContext -> {
			// By default, since Draft 2019-09 of json-schema, the format keyword only generates annotations and not assertions
			executionContext.getExecutionConfig().setFormatAssertionsEnabled(false);
		});

		if (!assertions.isEmpty()) {
			throw new FailedValidationException(assertions.stream().findFirst().get().getError());
		}
		return node;
	}

}
