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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.writeins;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;

/**
 * Regroups the input values needed by the DecodeWriteIns algorithm.
 * <ul>
 *     <li>p&#770;, the selected encoded voting options. Not null.</li>
 *     <li>w, the list of encoded write-ins. Not null.</li>
 * </ul>
 */
public record DecodeWriteInsInput(GroupVector<PrimeGqElement, GqGroup> selectedEncodedVotingOptions,
								  GroupVector<GqElement, GqGroup> encodedWriteIns) {

	public DecodeWriteInsInput {
		checkNotNull(selectedEncodedVotingOptions);
		checkNotNull(encodedWriteIns);

		checkArgument(!selectedEncodedVotingOptions.isEmpty(), "The selected encoded voting options must not be empty.");
		final GqGroup group = selectedEncodedVotingOptions.getGroup();

		checkArgument(encodedWriteIns.isEmpty() || encodedWriteIns.getGroup().equals(group),
				"The group of the encoded write-in options must be equal to the group of selected encoded voting options.");
	}
}
