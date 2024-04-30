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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static ch.post.it.evoting.evotinglibraries.domain.ControlComponentConstants.NODE_IDS;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.stream.Collectors;

import com.google.common.base.Preconditions;

import ch.post.it.evoting.evotinglibraries.domain.signature.SignedControlComponentPayload;

public class ControlComponentPayloadListValidation {

	private ControlComponentPayloadListValidation() {
		// static usage only.
	}

	/**
	 * Validates the consistency of a list of payloads.
	 * <ul>
	 *     <li>the list must not contain null elements</li>
	 *     <li>all payloads must have the same group</li>
	 *     <li>there must be exactly one payload per online control component</li>
	 * </ul>
	 *
	 * @param payloadList a list of {@link SignedControlComponentPayload}s. Must be non-null.
	 * @param <T>         the type of the payloads in the list
	 * @return a copy of the payload list
	 * @throws java.lang.NullPointerException     if the list or any of its elements is null.
	 * @throws java.lang.IllegalArgumentException if
	 *                                            <ul>
	 *                                                <li>the payloads do not all have the same group</li>
	 *                                                <li>if the number of payloads in the list does not correspond to the number of CCs</li>
	 *                                                <li>if the node ids do not correspond to the node ids of the CCs</li>
	 *                                            </ul>
	 */
	public static <T extends SignedControlComponentPayload> List<T> validate(final List<T> payloadList) {
		final List<T> payloadListCopy = checkNotNull(payloadList).stream()
				.map(Preconditions::checkNotNull)
				.toList();
		final String payloadName = payloadListCopy.stream()
				.map(payload -> payload.getClass().getSimpleName())
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("The list of Control Component payloads must not be empty."));
		checkArgument(payloadListCopy.size() == NODE_IDS.size(), "There must be exactly %s %ss.",
				NODE_IDS.size(), payloadName);
		checkArgument(allEqual(payloadListCopy.stream(), SignedControlComponentPayload::getEncryptionGroup),
				"All %ss must have the same group.", payloadName);
		checkArgument(payloadListCopy.stream()
						.map(SignedControlComponentPayload::getNodeId)
						.collect(Collectors.toSet()).equals(NODE_IDS),
				"A %s for each node id must be present.", payloadName);

		return payloadListCopy;
	}
}
