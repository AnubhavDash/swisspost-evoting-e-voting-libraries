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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.proofofcorrectkeygeneration;

import static ch.post.it.evoting.cryptoprimitives.math.RandomFactory.createRandom;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.cryptoprimitives.test.tools.TestGroupSetup;
import ch.post.it.evoting.cryptoprimitives.zeroknowledgeproofs.SchnorrProof;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("VerifyCCSchnorrProofsInput with")
class VerifyCCSchnorrProofsInputTest extends TestGroupSetup {

	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();
	private static int numberOfComponentsToVerify;
	private static int numberOfElementsOfPublicKey;
	private static GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> publicKeys;
	private static GroupVector<GroupVector<SchnorrProof, ZqGroup>, ZqGroup> schnorrProofs;
	private static List<String> additionalInformation;

	@BeforeAll
	static void setUpAll() {
		numberOfComponentsToVerify = 4;
		numberOfElementsOfPublicKey = 2;

		publicKeys = IntStream.range(0, numberOfComponentsToVerify)
				.mapToObj(j -> new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(numberOfElementsOfPublicKey)))
				.collect(GroupVector.toGroupVector());
		schnorrProofs = IntStream.range(0, numberOfComponentsToVerify)
				.mapToObj(j -> IntStream.range(0, numberOfElementsOfPublicKey)
						.mapToObj(i -> new SchnorrProof(zqGroupGenerator.genRandomZqElementMember(), zqGroupGenerator.genRandomZqElementMember()))
						.collect(GroupVector.toGroupVector()))
				.collect(GroupVector.toGroupVector());
		additionalInformation = List.of(createRandom().genRandomString(ID_LENGTH, base16Alphabet), "GenKeysCCR");
	}

	@Test
	@DisplayName("null parameters throws NullPointerException.")
	void nullParametersThrows() {
		final List<String> additionalInformationWithNull = new ArrayList<>(additionalInformation);
		additionalInformationWithNull.add(null);

		assertAll(
				() -> assertThrows(NullPointerException.class, () -> new VerifyCCSchnorrProofsInput(null, schnorrProofs, additionalInformation)),
				() -> assertThrows(NullPointerException.class, () -> new VerifyCCSchnorrProofsInput(publicKeys, null, additionalInformation)),
				() -> assertThrows(NullPointerException.class, () -> new VerifyCCSchnorrProofsInput(publicKeys, schnorrProofs, null)),
				() -> assertThrows(NullPointerException.class,
						() -> new VerifyCCSchnorrProofsInput(publicKeys, schnorrProofs, additionalInformationWithNull))
		);
	}

	@Test
	@DisplayName("non-UTF8 additional information throws FailedValidationException.")
	void invalidAdditionalInformationThrows() {
		final List<String> nonUTF8 = List.of("invalidAdditionalInformation\uDFFF");
		assertThrows(FailedValidationException.class, () -> new VerifyCCSchnorrProofsInput(publicKeys, schnorrProofs, nonUTF8));
	}

	@Test
	@DisplayName("groups of different order throws IllegalArgumentException.")
	void differentGroupsThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> otherGroupPublicKeys = IntStream.range(0, numberOfComponentsToVerify)
				.mapToObj(j -> new ElGamalMultiRecipientPublicKey(otherGqGroupGenerator.genRandomGqElementVector(numberOfElementsOfPublicKey)))
				.collect(GroupVector.toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyCCSchnorrProofsInput(otherGroupPublicKeys, schnorrProofs, additionalInformation));
		assertEquals("The groups of the CC public keys and the CC Schnorr proofs must be of same order.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different size of public keys and Schnorr proofs throws IllegalArgumentException.")
	void differentSizeThrows() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> differentSizePublicKeys = publicKeys.subVector(0,
				numberOfComponentsToVerify - 1);

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyCCSchnorrProofsInput(differentSizePublicKeys, schnorrProofs, additionalInformation));
		assertEquals("The size of the CC public keys must be equal to the size of the CC Schnorr proofs.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("different element size of public keys and Schnorr proofs throws IllegalArgumentException.")
	void differentElementSize() {
		final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> differentElementSizePublicKeys = IntStream.range(0, numberOfComponentsToVerify)
				.mapToObj(j -> new ElGamalMultiRecipientPublicKey(gqGroupGenerator.genRandomGqElementVector(numberOfElementsOfPublicKey + 1)))
				.collect(GroupVector.toGroupVector());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new VerifyCCSchnorrProofsInput(differentElementSizePublicKeys, schnorrProofs, additionalInformation));
		assertEquals("The CC public keys and the CC Schnorr proofs must be of same size.", Throwables.getRootCause(exception).getMessage());
	}
}
