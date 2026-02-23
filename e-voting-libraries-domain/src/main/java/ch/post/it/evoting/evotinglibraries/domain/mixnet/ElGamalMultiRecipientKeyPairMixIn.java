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
package ch.post.it.evoting.evotinglibraries.domain.mixnet;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;

import tools.jackson.databind.annotation.JsonDeserialize;

@SuppressWarnings("unused")
@JsonPropertyOrder({"publicKey", "privateKey"})
@JsonDeserialize(using = ElGamalMultiRecipientKeyPairDeserializer.class)
public interface ElGamalMultiRecipientKeyPairMixIn {

	@JsonProperty
	ElGamalMultiRecipientPublicKey getPublicKey();

	@JsonProperty
	ElGamalMultiRecipientPrivateKey getPrivateKey();

	@JsonIgnore
	GqGroup getGroup();

}

