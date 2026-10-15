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
package ch.post.it.evoting.evotinglibraries.domain;

import com.networknt.schema.Schema;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.dialect.Dialects;

public final class JsonSchemaConstants {

	private static final SchemaRegistry registry = SchemaRegistry.withDialect(Dialects.getDraft202012(), builder ->
			builder.schemaIdResolvers(schemaIdResolvers -> schemaIdResolvers.mapPrefix("https://evoting.ch/evotinglibraries/",
					"classpath:json-schema/ch/post/it/evoting/evotinglibraries/domain/"))
	);

	public static final Schema CONTROL_COMPONENT_BALLOT_BOX_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/tally/ControlComponentBallotBoxPayload.schema.json"));
	public static final Schema CONTROL_COMPONENT_CODE_SHARES_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/returncodes/ControlComponentCodeSharesPayload.schema.json"));
	public static final Schema CONTROL_COMPONENT_PUBLIC_KEYS_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/configuration/ControlComponentPublicKeysPayload.schema.json"));
	public static final Schema CONTROL_COMPONENT_SHUFFLE_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/mixnet/ControlComponentShufflePayload.schema.json"));
	public static final Schema ELECTION_EVENT_CONTEXT_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/mixnet/ElectionEventContextPayload.schema.json"));
	public static final Schema SETUP_COMPONENT_PUBLIC_KEYS_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/mixnet/SetupComponentPublicKeysPayload.schema.json"));
	public static final Schema SETUP_COMPONENT_TALLY_DATA_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/configuration/SetupComponentTallyDataPayload.schema.json"));
	public static final Schema SETUP_COMPONENT_VERIFICATION_DATA_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/returncodes/SetupComponentVerificationDataPayload.schema.json"));
	public static final Schema TALLY_COMPONENT_SHUFFLE_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/mixnet/TallyComponentShufflePayload.schema.json"));
	public static final Schema TALLY_COMPONENT_VOTES_PAYLOAD_SCHEMA = registry.getSchema(
			SchemaLocation.of("https://evoting.ch/evotinglibraries/tally/TallyComponentVotesPayload.schema.json"));

	private JsonSchemaConstants() {
		// Intentionally left blank.
	}
}
