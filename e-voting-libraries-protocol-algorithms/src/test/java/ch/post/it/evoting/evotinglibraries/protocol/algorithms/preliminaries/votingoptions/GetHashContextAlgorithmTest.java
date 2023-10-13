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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.votingoptions;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE16_ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.BASE64_ENCODED_HASH_OUTPUT_LENGTH;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.math.Base64;
import ch.post.it.evoting.cryptoprimitives.math.BaseEncodingFactory;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.PrimeGqElement;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.test.tools.data.GroupTestData;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.ElGamalGenerator;
import ch.post.it.evoting.cryptoprimitives.test.tools.generator.GqGroupGenerator;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTableEntry;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@DisplayName("GetHashContextAlgorithm calling")
class GetHashContextAlgorithmTest {

	private static final Random RANDOM = RandomFactory.createRandom();
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private static GetHashContextAlgorithm getHashContextAlgorithm;

	private GqGroup encryptionGroup;
	private String electionEventId;
	private String verificationCardSetId;
	private PrimesMappingTable primesMappingTable;
	private ElGamalMultiRecipientPublicKey electionPublicKey;
	private ElGamalMultiRecipientPublicKey choiceReturnCodesEncryptionPublicKey;

	@BeforeAll
	static void setupAll() {
		getHashContextAlgorithm = new GetHashContextAlgorithm();
	}

	@BeforeEach
	void setup() {
		encryptionGroup = GroupTestData.getGqGroup();
		electionEventId = RANDOM.genRandomBase16String(BASE16_ID_LENGTH);
		verificationCardSetId = RANDOM.genRandomBase16String(BASE16_ID_LENGTH);

		final String actualVotingOption = RANDOM.genRandomBase32String(50);
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(encryptionGroup);
		final PrimeGqElement encodedVotingOption = gqGroupGenerator.genSmallPrimeMember();
		final PrimesMappingTableEntry primesMappingTableEntry = new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption,
				"NON_BLANK|First|John|John|1975-02-02", "correctness-information");
		primesMappingTable = new PrimesMappingTable(encryptionGroup, GroupVector.of(primesMappingTableEntry));

		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(encryptionGroup);
		final int electionPublicKeyLength = SECURE_RANDOM.nextInt(MAXIMUM_NUMBER_OF_WRITE_IN_OPTIONS + 1) + 1;
		electionPublicKey = elGamalGenerator.genRandomPublicKey(electionPublicKeyLength);
		final int choiceReturnCodesEncryptionPublicKeyLength =
				SECURE_RANDOM.nextInt(electionPublicKeyLength, MAXIMUM_NUMBER_OF_SELECTABLE_VOTING_OPTIONS) + 1;
		choiceReturnCodesEncryptionPublicKey = elGamalGenerator.genRandomPublicKey(choiceReturnCodesEncryptionPublicKeyLength);
	}

	@Test
	@DisplayName("getHashContext with null arguments throws a NullPointerException")
	void getHashContextWithNullArgumentsThrows() {
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(null, electionEventId, verificationCardSetId, primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, null, verificationCardSetId, primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, null, primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, null, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable, null,
						choiceReturnCodesEncryptionPublicKey));
		assertThrows(NullPointerException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
						electionPublicKey, null));
	}

	@Test
	@DisplayName("getHashContext with non UUIDs throws a FailedValidationException")
	void getHashContextWithNonUuidsThrows() {
		assertThrows(FailedValidationException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, "nonUUID", verificationCardSetId, primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey));
		assertThrows(FailedValidationException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, "nonUUID", primesMappingTable, electionPublicKey,
						choiceReturnCodesEncryptionPublicKey));
	}

	@Test
	@DisplayName("getHashContext with the primes mapping table group different from the encryption group throws an IllegalArgumentException")
	void getHashContextWithBadPrimeMappingTableGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final String actualVotingOption = RANDOM.genRandomBase32String(50);
		final GqGroupGenerator gqGroupGenerator = new GqGroupGenerator(differentGqGroup);
		final PrimeGqElement encodedVotingOption = gqGroupGenerator.genSmallPrimeMember();
		final PrimesMappingTableEntry primesMappingTableEntry = new PrimesMappingTableEntry(actualVotingOption, encodedVotingOption,
				"NON_BLANK|First|John|John|1975-02-02", "correctness-information");
		final PrimesMappingTable differentPrimesMappingTable = new PrimesMappingTable(differentGqGroup, GroupVector.of(primesMappingTableEntry));

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, differentPrimesMappingTable,
						electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertEquals("The pTable's group must be the same as the encryption group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("getHashContext with the election public key's group different from the encryption group throws an IllegalArgumentException")
	void getHashContextWithBadElectionPublicKeyGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(differentGqGroup);
		final ElGamalMultiRecipientPublicKey differentElectionPublicKey = elGamalGenerator.genRandomPublicKey(electionPublicKey.size());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
						differentElectionPublicKey, choiceReturnCodesEncryptionPublicKey));
		assertEquals("The election public key's group must be the same as the encryption group.", Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("getHashContext with the choice return codes public key's group different from the encryption group throws an IllegalArgumentException")
	void getHashContextWithBadChoiceReturnCodesEncryptionPublicKeyGroupThrows() {
		final GqGroup differentGqGroup = GroupTestData.getDifferentGqGroup(encryptionGroup);
		final ElGamalGenerator elGamalGenerator = new ElGamalGenerator(differentGqGroup);
		final ElGamalMultiRecipientPublicKey differentChoiceReturnCodesEncryptionPublicKey = elGamalGenerator.genRandomPublicKey(
				choiceReturnCodesEncryptionPublicKey.size());

		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
						electionPublicKey, differentChoiceReturnCodesEncryptionPublicKey));
		assertEquals("The choice return codes encryption public key's group must be the same as the encryption group.",
				Throwables.getRootCause(exception).getMessage());
	}

	@Test
	@DisplayName("getHashContext with valid arguments returns a Base64 encoded string")
	void setGetHashContextWithValidArgumentsReturns() {
		final String result = assertDoesNotThrow(
				() -> getHashContextAlgorithm.getHashContext(encryptionGroup, electionEventId, verificationCardSetId, primesMappingTable,
						electionPublicKey, choiceReturnCodesEncryptionPublicKey));
		final Base64 base64 = BaseEncodingFactory.createBase64();
		assertEquals(BASE64_ENCODED_HASH_OUTPUT_LENGTH, result.length());
		assertDoesNotThrow(() -> base64.base64Decode(result));
	}
}
