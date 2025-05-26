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
package ch.post.it.evoting.evotinglibraries.domain;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;

public final class JsonSchemaConstants {

	private static final JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012, builder ->
			builder.schemaMappers(schemaMappers -> schemaMappers.mapPrefix("https://evoting.ch/evotinglibraries/",
					"classpath:json-schema/ch/post/it/evoting/evotinglibraries/domain/"))
	);
	private static final SchemaValidatorsConfig config = SchemaValidatorsConfig.builder().build();

	public static final JsonSchema CONTROL_COMPONENT_BALLOT_BOX_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/tally/ControlComponentBallotBoxPayload.schema.json"), config);
	public static final JsonSchema CONTROL_COMPONENT_CODE_SHARES_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/returncodes/ControlComponentCodeSharesPayload.schema.json"), config);
	public static final JsonSchema CONTROL_COMPONENT_PUBLIC_KEYS_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/configuration/ControlComponentPublicKeysPayload.schema.json"), config);
	public static final JsonSchema CONTROL_COMPONENT_SHUFFLE_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/mixnet/ControlComponentShufflePayload.schema.json"), config);
	public static final JsonSchema ELECTION_EVENT_CONTEXT_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/mixnet/ElectionEventContextPayload.schema.json"), config);
	public static final JsonSchema SETUP_COMPONENT_PUBLIC_KEYS_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/mixnet/SetupComponentPublicKeysPayload.schema.json"), config);
	public static final JsonSchema SETUP_COMPONENT_TALLY_DATA_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/configuration/SetupComponentTallyDataPayload.schema.json"), config);
	public static final JsonSchema SETUP_COMPONENT_VERIFICATION_DATA_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/returncodes/SetupComponentVerificationDataPayload.schema.json"), config);
	public static final JsonSchema TALLY_COMPONENT_SHUFFLE_PAYLOAD_SCHEMA = factory.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/mixnet/TallyComponentShufflePayload.schema.json"), config);

	private JsonSchemaConstants() {
		// Intentionally left blank.
	}
}
