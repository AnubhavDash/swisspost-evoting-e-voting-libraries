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
package ch.post.it.evoting.evotinglibraries.domain.mapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientCiphertext;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientKeyPair;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientMessage;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPrivateKey;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.GqElement;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.mixnet.HadamardArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.MultiExponentiationArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.ProductArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.ShuffleArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.SingleValueProductArgument;
import ch.post.it.evoting.cryptoprimitives.mixnet.VerifiableShuffle;
import ch.post.it.evoting.cryptoprimitives.mixnet.ZeroArgument;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.DecryptionProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.ExponentiationProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.PlaintextEqualityProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.VerifiableDecryptions;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.DecryptionProofMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElGamalMultiRecipientCiphertextMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElGamalMultiRecipientKeyPairMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElGamalMultiRecipientMessageMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElGamalMultiRecipientPrivateKeyMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ElGamalMultiRecipientPublicKeyMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ExponentiationProofMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.GqElementMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.GqGroupMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.HadamardArgumentMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.MultiExponentiationArgumentMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.PlaintextEqualityProofMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.PrimeGqElementMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ProductArgumentMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SchnorrProofMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ShuffleArgumentMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.SingleValueProductArgumentMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.VerifiableDecryptionsMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.VerifiableShuffleMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ZeroArgumentMixIn;
import ch.post.it.evoting.evotinglibraries.domain.mixnet.ZqElementMixIn;

import tools.jackson.core.StreamReadConstraints;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

/**
 * Global configuration of the {@link JsonMapper} needed to serialize/deserialize the mixnet domain objects. This configuration adds all necessary
 * mixIns and serializers.
 */
public class DomainObjectMapper {

	private DomainObjectMapper() {
		// Intentionally left blank.
	}

	/**
	 * @return a new instance of an already configured {@link JsonMapper}.
	 */
	public static JsonMapper getNewInstance() {
		return addMixInsTo(JsonMapper.builder())
				.build();
	}

	public static JsonMapper getNewInstance(final StreamReadConstraints streamReadConstraints) {
		final JsonFactory jsonFactory = JsonFactory.builder()
				.streamReadConstraints(streamReadConstraints)
				.build();

		return addMixInsTo(JsonMapper.builder(jsonFactory))
				.build();
	}

	static JacksonModule newImmutableByteArray() {
		final SimpleModule module = new SimpleModule();
		module.addSerializer(ImmutableByteArray.class, new ImmutableByteArraySerializer());
		module.addDeserializer(ImmutableByteArray.class, new ImmutableByteArrayDeserializer());
		return module;
	}

	private static JsonMapper.Builder addMixInsTo(final JsonMapper.Builder builder) {
		return builder.addMixIn(GqElement.class, GqElementMixIn.class)
				.addMixIn(ZqElement.class, ZqElementMixIn.class)
				.addMixIn(PrimeGqElement.class, PrimeGqElementMixIn.class)
				.addMixIn(GqGroup.class, GqGroupMixIn.class)
				// ElGamal objects.
				.addMixIn(ElGamalMultiRecipientCiphertext.class, ElGamalMultiRecipientCiphertextMixIn.class)
				.addMixIn(ElGamalMultiRecipientMessage.class, ElGamalMultiRecipientMessageMixIn.class)
				.addMixIn(ElGamalMultiRecipientPublicKey.class, ElGamalMultiRecipientPublicKeyMixIn.class)
				.addMixIn(ElGamalMultiRecipientPrivateKey.class, ElGamalMultiRecipientPrivateKeyMixIn.class)
				.addMixIn(ElGamalMultiRecipientKeyPair.class, ElGamalMultiRecipientKeyPairMixIn.class)
				// Verifiable.
				.addMixIn(VerifiableShuffle.class, VerifiableShuffleMixIn.class)
				.addMixIn(VerifiableDecryptions.class, VerifiableDecryptionsMixIn.class)
				// Proofs.
				.addMixIn(DecryptionProof.class, DecryptionProofMixIn.class)
				.addMixIn(ExponentiationProof.class, ExponentiationProofMixIn.class)
				.addMixIn(PlaintextEqualityProof.class, PlaintextEqualityProofMixIn.class)
				.addMixIn(SchnorrProof.class, SchnorrProofMixIn.class)
				// Arguments.
				.addMixIn(ShuffleArgument.class, ShuffleArgumentMixIn.class)
				.addMixIn(MultiExponentiationArgument.class, MultiExponentiationArgumentMixIn.class)
				.addMixIn(ProductArgument.class, ProductArgumentMixIn.class)
				.addMixIn(SingleValueProductArgument.class, SingleValueProductArgumentMixIn.class)
				.addMixIn(HadamardArgument.class, HadamardArgumentMixIn.class).addMixIn(ZeroArgument.class, ZeroArgumentMixIn.class)
				// Arguments Builders.
				.addMixIn(ShuffleArgument.Builder.class, ShuffleArgumentMixIn.ShuffleArgumentBuilderMixin.class)
				.addMixIn(MultiExponentiationArgument.Builder.class, MultiExponentiationArgumentMixIn.MultiExponentiationArgumentBuilderMixIn.class)
				.addMixIn(SingleValueProductArgument.Builder.class, SingleValueProductArgumentMixIn.SingleValueProductArgumentBuilderMixIn.class)
				.addMixIn(ZeroArgument.Builder.class, ZeroArgumentMixIn.ZeroArgumentBuilderMixIn.class)
				// Collections.
				.addMixIn(ImmutableByteArray.class, ImmutableByteArrayMixIn.class)
				.addMixIn(ImmutableList.class, ImmutableListMixIn.class)
				.addMixIn(ImmutableMap.class, ImmutableMapMixIn.class)
				.addMixIn(ImmutableSet.class, ImmutableSetMixIn.class)
				.disable(MapperFeature.USE_GETTERS_AS_SETTERS)
				.disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
				.disable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
				.disable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
				.disable(DateTimeFeature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS)
				.disable(DateTimeFeature.READ_DATE_TIMESTAMPS_AS_NANOSECONDS)
				.addModule(newImmutableByteArray());
	}

}
