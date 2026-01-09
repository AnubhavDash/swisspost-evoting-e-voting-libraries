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

import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.mixnet.ZeroArgument;

import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;

@SuppressWarnings({ "java:S100", "java:S116", "java:S117", "unused" })
@JsonPropertyOrder({ "c_A_0", "c_B_m", "c_d", "a_prime", "b_prime", "r_prime", "s_prime", "t_prime" })
@JsonDeserialize(builder = ZeroArgument.Builder.class)
@JsonAutoDetect(getterVisibility = JsonAutoDetect.Visibility.NONE)
public abstract class ZeroArgumentMixIn {

	@JsonProperty
	GqElement c_A_0;

	@JsonProperty
	GqElement c_B_m;

	@JsonProperty
	GroupVector<GqElement, GqGroup> c_d;

	@JsonProperty
	GroupVector<ZqElement, ZqGroup> a_prime;

	@JsonProperty
	GroupVector<ZqElement, ZqGroup> b_prime;

	@JsonProperty
	ZqElement r_prime;

	@JsonProperty
	ZqElement s_prime;

	@JsonProperty
	ZqElement t_prime;

	@JsonPOJOBuilder(withPrefix = "with_")
	public interface ZeroArgumentBuilderMixIn {

		@JsonProperty("c_A_0")
		ZeroArgument.Builder with_c_A_0(final GqElement c_A_0);

		@JsonProperty("c_B_m")
		ZeroArgument.Builder with_c_B_m(final GqElement c_B_m);

		@JsonProperty("c_d")
		@JsonDeserialize(using = GqGroupVectorDeserializer.class)
		ZeroArgument.Builder with_c_d(final GroupVector<GqElement, GqGroup> c_d);

		@JsonProperty("a_prime")
		@JsonDeserialize(using = ZqGroupVectorDeserializer.class)
		ZeroArgument.Builder with_a_prime(final GroupVector<ZqElement, ZqGroup> a_prime);

		@JsonProperty("b_prime")
		@JsonDeserialize(using = ZqGroupVectorDeserializer.class)
		ZeroArgument.Builder with_b_prime(final GroupVector<ZqElement, ZqGroup> b_prime);

		@JsonProperty("r_prime")
		ZeroArgument.Builder with_r_prime(final ZqElement r_prime);

		@JsonProperty("s_prime")
		ZeroArgument.Builder with_s_prime(final ZqElement s_prime);

		@JsonProperty("t_prime")
		ZeroArgument.Builder with_t_prime(final ZqElement t_prime);

	}

}
