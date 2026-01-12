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

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.MultiExponentiationArgument;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;

@SuppressWarnings({ "java:S100", "java:S116", "java:S117", "unused" })
@JsonPropertyOrder({ "c_A_0", "c_B", "E", "a", "r", "b", "s", "tau" })
@JsonDeserialize(builder = MultiExponentiationArgument.Builder.class)
@JsonAutoDetect(getterVisibility = JsonAutoDetect.Visibility.NONE)
public abstract class MultiExponentiationArgumentMixIn {

	@JsonProperty
	GqElement c_A_0;

	@JsonProperty
	GroupVector<GqElement, GqGroup> c_B;

	@JsonProperty
	GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> E;

	@JsonProperty
	GroupVector<ZqElement, ZqGroup> a;

	@JsonProperty
	ZqElement r;

	@JsonProperty
	ZqElement b;

	@JsonProperty
	ZqElement s;

	@JsonProperty
	ZqElement tau;

	@JsonPOJOBuilder(withPrefix = "with_")
	public interface MultiExponentiationArgumentBuilderMixIn {

		@JsonProperty("c_A_0")
		MultiExponentiationArgument.Builder with_c_A_0(final GqElement c_A_0);

		@JsonProperty("c_B")
		@JsonDeserialize(using = GqGroupVectorDeserializer.class)
		MultiExponentiationArgument.Builder with_c_B(final GroupVector<GqElement, GqGroup> c_B);

		@JsonProperty("E")
		@JsonDeserialize(using = CiphertextGroupVectorDeserializer.class)
		MultiExponentiationArgument.Builder with_E(final GroupVector<ElGamalMultiRecipientCiphertext, GqGroup> E);

		@JsonProperty("a")
		@JsonDeserialize(using = ZqGroupVectorDeserializer.class)
		MultiExponentiationArgument.Builder with_a(final GroupVector<ZqElement, ZqGroup> a);

		@JsonProperty("r")
		MultiExponentiationArgument.Builder with_r(final ZqElement r);

		@JsonProperty("b")
		MultiExponentiationArgument.Builder with_b(final ZqElement b);

		@JsonProperty("s")
		MultiExponentiationArgument.Builder with_s(final ZqElement s);

		@JsonProperty("tau")
		MultiExponentiationArgument.Builder with_tau(final ZqElement tau);

	}

}
