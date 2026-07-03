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
package ch.post.it.evoting.evotinglibraries.domain.validations;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet.toImmutableSet;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.ControlComponentNode;
import ch.post.it.evoting.evotinglibraries.domain.signature.SignedControlComponentPayload;

public class ControlComponentPayloadListValidation {

	private ControlComponentPayloadListValidation() {
		// static usage only.
	}

	/**
	 * Validates the consistency of an {@link ImmutableList} of payloads.
	 * <ul>
	 *     <li>the list must not contain null elements</li>
	 *     <li>all payloads must have the same group</li>
	 *     <li>there must be exactly one payload per online control component</li>
	 * </ul>
	 *
	 * @param payloadList an {@link ImmutableList} of {@link SignedControlComponentPayload}s. Must be non-null.
	 * @param <T>         the type of the payloads in the list
	 * @throws java.lang.NullPointerException     if the list or any of its elements is null.
	 * @throws java.lang.IllegalArgumentException if
	 *                                            <ul>
	 *                                                <li>the payloads do not all have the same group</li>
	 *                                                <li>if the number of payloads in the list does not correspond to the number of CCs</li>
	 *                                                <li>if the node ids do not correspond to the node ids of the CCs</li>
	 *                                            </ul>
	 */
	public static <T extends SignedControlComponentPayload> void validate(final ImmutableList<T> payloadList) {
		checkNotNull(payloadList);
		checkArgument(!payloadList.isEmpty(), "The list of Control Component payloads must not be empty.");
		final String payloadName = payloadList.get(0).getClass().getSimpleName();

		checkArgument(payloadList.size() == ControlComponentNode.numberOfIds(), "There must be exactly %s %ss.",
				ControlComponentNode.numberOfIds(), payloadName);
		checkArgument(allEqual(payloadList.stream(), SignedControlComponentPayload::getEncryptionGroup),
				"All %ss must have the same group.", payloadName);
		checkArgument(payloadList.stream()
						.map(SignedControlComponentPayload::getNodeId)
						.collect(toImmutableSet()).equals(ControlComponentNode.ids()),
				"A %s for each node id must be present.", payloadName);
	}
}
