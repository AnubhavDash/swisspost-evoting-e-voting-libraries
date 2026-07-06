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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.agreementalgorithms;

import static com.google.common.base.Preconditions.checkNotNull;

import ch.post.it.evoting.cryptoprimitives.hashing.Hash;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectionEventContext;
import ch.post.it.evoting.evotinglibraries.domain.election.ElectoralModelContext;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.VerificationCardSetContext;

/**
 * Implements the GetHashElectionEventContext algorithm.
 */
public class GetHashElectionEventContextAlgorithm {

	private final Base64 base64;
	private final Hash hash;

	public GetHashElectionEventContextAlgorithm(final Base64 base64, final Hash hash) {
		this.base64 = base64;
		this.hash = hash;
	}

	/**
	 * Gets the hash of the election event context.
	 * <p>
	 * Recursively hashes the election event context and then base64 encodes the result.
	 * </p>
	 *
	 * @param electionEventContext the {@link ElectionEventContext}. Must be non-null. Contains the following:
	 *                             <ul>
	 *                                 <li>ee, the election event id.</li>
	 *                                 <li>eeAlias, the election event alias.</li>
	 *                                 <li>eeDesc, the election event description.</li>
	 *                                 <li>The list of verification card set contexts. Each {@link VerificationCardSetContext} contains the following:
	 *                                 <ul>
	 *                                     <li>vcs, the verification card set id.</li>
	 *                                     <li>vcsAlias, the verification card set alias.</li>
	 *                                     <li>vcsDesc, the verification card set description.</li>
	 *                                     <li>bb, the ballot box id.</li>
	 *                                     <li>t<sub>s,bb</sub>, the ballot box start time.</li>
	 *                                     <li>t<sub>f,bb</sub>, the ballot box finish time.</li>
	 *                                     <li>testBallotBox, the test ballot box boolean.</li>
	 *                                     <li>N<sub>E</sub>, the number of eligible voters for this verification card set.</li>
	 *                                     <li>gracePeriod, the grace period.</li>
	 *                                     <li>pTable, the {@link PrimesMappingTable}.</li>
	 *                                     <li>&Lambda;, the {@link ElectoralModelContext}.</li>
	 *                                     <ul>
	 *                             				<li>&psi;, the number of selections vector.</li>
	 *                             				<li>DoI, the domains of influence.</li>
	 *                             				<li>pg, the presentation groups vector.</li>
	 *                             				<li>ag, the abstention groups vector.</li>
	 *                                     </ul>
	 *                                  </ul></li>
	 *                                  <li>t<sub>s,ee</sub>, the election event start time.</li>
	 *                                  <li>t<sub>f,ee</sub>, the election event finish time.</li>
	 *                                  <li>n<sub>max</sub>, the maximum number of voting options.</li>
	 *                                  <li>&psi;<sub>max</sub>, the maximum number of selections.</li>
	 *                                  <li>&delta;<sub>max</sub>, the maximum number of write-ins + 1.</li>
	 *                              </ul>
	 * @return {@code d}, the hash election event context encoded in Base64.
	 * @throws NullPointerException if the election event context is {@code null}.
	 */
	@SuppressWarnings("java:S117")
	public String getHashElectionEventContext(final ElectionEventContext electionEventContext) {
		checkNotNull(electionEventContext);

		// Operation.

		// The ElectionEventContext method toHashableForm recursively hashes the election event context as specified.
		// The recursiveHash method calls the ElectionEventContext's toHashableForm, which then invokes the VerificationCardSetContext's toHashableForm.
		// This transforms the verification card set context into a hashable list.
		// Subsequently, the toHashableForm method of the verification card set context invokes the PrimesMappingTables' toHashableForm.
		// This approach ensures a type-safe, object-oriented implementation of the algorithm that adheres to the specification.
		return base64.base64Encode(hash.recursiveHash(electionEventContext));
	}
}
