/*
 * (c) Copyright 2023 Swiss Post Ltd.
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

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.evotinglibraries.domain.mixnet.ControlComponentVotesHashPayload;

public class ControlComponentVotesHashPayloadValidation {

	private ControlComponentVotesHashPayloadValidation() {
		// Intentionally left blank.
	}

	public static List<ControlComponentVotesHashPayload> validate(final String electionEventId, final String ballotBoxId,
			final List<ControlComponentVotesHashPayload> toValidate) {

		validateUUID(electionEventId);
		validateUUID(ballotBoxId);

		final List<ControlComponentVotesHashPayload> controlComponentVotesHashPayloads = checkNotNull(toValidate).stream()
				.map(Preconditions::checkNotNull)
				.toList();

		checkArgument(controlComponentVotesHashPayloads.size() == NODE_IDS.size(), "There must be exactly %s Control Component Votes Hash Payloads.",
				NODE_IDS.size());
		checkArgument(controlComponentVotesHashPayloads.get(0).getElectionEventId().equals(electionEventId),
				"The election event id must match the election event id of the Control Component Votes Hash Payloads.");
		checkArgument(controlComponentVotesHashPayloads.get(0).getBallotBoxId().equals(ballotBoxId),
				"The ballot box id must match the ballot box id of the Control Component Votes Hash Payloads.");
		checkArgument(allEqual(controlComponentVotesHashPayloads.stream(), ControlComponentVotesHashPayload::getElectionEventId),
				"All Control Component Votes Hash Payloads must have the same election event id.");
		checkArgument(allEqual(controlComponentVotesHashPayloads.stream(), ControlComponentVotesHashPayload::getBallotBoxId),
				"All Control Component Votes Hash Payloads must have the same ballot box id.");
		checkArgument(allEqual(controlComponentVotesHashPayloads.stream(), ControlComponentVotesHashPayload::getEncryptedConfirmedVotesHash),
				"All Control Component Votes Hash Payloads must have the same encrypted confirmed votes hash.");
		checkArgument(hasNoDuplicates(controlComponentVotesHashPayloads.stream().map(ControlComponentVotesHashPayload::getNodeId).toList()),
				"There must be no duplicated Control Component Votes Hash payload node id.");

		return controlComponentVotesHashPayloads;
	}
}
