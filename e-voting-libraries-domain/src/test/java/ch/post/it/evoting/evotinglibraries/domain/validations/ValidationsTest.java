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

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.hasNoDuplicates;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateAbstentionChoiceReturnCode;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateBase64Encoded;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateDateFromDateTo;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateLanguageMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCS;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateNonBlankUCSWithPrefix;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validatePartialUUID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateShortChoiceReturnCode;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateShortVoteCastReturnCode;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateXsToken;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base64Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;
import ch.post.it.evoting.cryptoprimitives.math.LatinAlphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.cryptoprimitives.math.ZqElement;
import ch.post.it.evoting.cryptoprimitives.math.ZqGroup;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.domain.UUIDGenerator;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Language;

class ValidationsTest {

	private static final Random random = RandomFactory.createRandom();
	private static final UUIDGenerator uuidGenerator = UUIDGenerator.getInstance();

	@Nested
	@DisplayName("Calling hasNoDuplicates with")
	class HasNoDuplicates {

		@Test
		@DisplayName("a null input throws a NullPointerException.")
		void nullListThrows() {
			assertThrows(NullPointerException.class, () -> hasNoDuplicates((GroupVector<?, ?>) null));
			assertThrows(NullPointerException.class, () -> hasNoDuplicates((ImmutableList<?>) null));
		}

		@Test
		@DisplayName("an input with duplicates returns false.")
		void collectionWithDuplicatesReturnsFalse() {
			final ZqGroup zqGroup = new ZqGroup(BigInteger.TEN);
			final GroupVector<ZqElement, ZqGroup> duplicateGroupVector = GroupVector.of(
					ZqElement.create(1, zqGroup),
					ZqElement.create(3, zqGroup),
					ZqElement.create(3, zqGroup));

			assertFalse(hasNoDuplicates(duplicateGroupVector));
			assertFalse(hasNoDuplicates(ImmutableList.of("element", "duplicate", "duplicate")));
		}

		@Test
		@DisplayName("an input without duplicates returns true.")
		void collectionWithoutDuplicatesReturnsTrue() {
			final ZqGroup zqGroup = new ZqGroup(BigInteger.TEN);
			final GroupVector<ZqElement, ZqGroup> groupVector = GroupVector.of(ZqElement.create(1, zqGroup), ZqElement.create(3, zqGroup));

			assertTrue(hasNoDuplicates(groupVector));
			assertTrue(hasNoDuplicates(ImmutableList.of("element 1", "element 2")));

			assertTrue(hasNoDuplicates(GroupVector.empty()));
			assertTrue(hasNoDuplicates(ImmutableList.emptyList()));
		}
	}

	@Nested
	@DisplayName("Calling validateUUID with")
	class ValidateUUID {

		@Test
		@DisplayName("a null input string throws a NullPointerException.")
		void nullStringThrows() {
			assertThrows(NullPointerException.class, () -> validateUUID(null));
		}

		private static Stream<String> invalidStrings() {
			final Base16Alphabet base16Alphabet = Base16Alphabet.getInstance();
			return Stream.of(uuidGenerator.generate().toLowerCase(),
					random.genRandomString(ID_LENGTH - 1, base16Alphabet),
					random.genRandomString(ID_LENGTH + 1, base16Alphabet),
					UUID.randomUUID().toString(),
					random.genRandomString(ID_LENGTH, LatinAlphabet.getInstance()),
					".".concat(random.genRandomString(ID_LENGTH - 1, base16Alphabet)),
					random.genRandomString(ID_LENGTH - 2, base16Alphabet).concat("=="));
		}

		@ParameterizedTest
		@MethodSource("invalidStrings")
		@DisplayName("an invalid input string throws a FailedValidationException.")
		void invalidStringThrows(final String invalidString) {
			assertThrows(FailedValidationException.class, () -> validateUUID(invalidString));
		}

		@Test
		@DisplayName("a valid input string does not throw.")
		void validStringDoesNotThrow() {
			assertDoesNotThrow(() -> validateUUID(uuidGenerator.generate()));
		}
	}

	@Nested
	@DisplayName("Calling validateBase64Encoded with")
	class ValidateBase64 {

		@Test
		@DisplayName("a null input string throws a NullPointerException.")
		void nullStringThrows() {
			assertThrows(NullPointerException.class, () -> validateBase64Encoded(null));
		}

		private static String randomBase64String(final int length) {
			final Base64Alphabet base64Alphabet = Base64Alphabet.getInstance();
			return random.genRandomString(length, base64Alphabet);
		}

		private static Stream<String> invalidStrings() {
			final SecureRandom secureRandom = new SecureRandom();

			final String paddingCharacterAtTheBeginning = "=".concat(randomBase64String(secureRandom.nextInt(1, 8) * 4 - 1));
			final String paddingCharacterInTheMiddle = randomBase64String(secureRandom.nextInt(1, 4) * 4 - 1).concat("=")
					.concat(randomBase64String(secureRandom.nextInt(1, 4) * 4));
			final String stringNotMultipleOfFour = randomBase64String(secureRandom.nextInt(1, 8) * 4 - 3);
			final String incorrectPaddingAtTheEnd = randomBase64String(secureRandom.nextInt(1, 8) * 4).concat("=");
			final String characterNotInBase64 = "$a==";
			return Stream.of(paddingCharacterAtTheBeginning,
					paddingCharacterInTheMiddle,
					stringNotMultipleOfFour,
					incorrectPaddingAtTheEnd,
					characterNotInBase64);
		}

		@ParameterizedTest
		@MethodSource("invalidStrings")
		@DisplayName("an invalid input string throws a FailedValidationException.")
		void invalidStringThrows(final String invalidString) {
			assertThrows(FailedValidationException.class, () -> validateBase64Encoded(invalidString));
		}

		@Test
		@DisplayName("a valid input string does not throw.")
		void validStringDoesNotThrow() {
			final String validString = "QmFzZTY0RXhhbXBsZVN0cmluZw==";
			assertDoesNotThrow(() -> validateBase64Encoded(validString));
		}
	}

	@Nested
	@DisplayName("Calling validateNonBlankUCS with")
	class ValidateUCSTest {

		@Test
		@DisplayName("a null input string throws a NullPointerException.")
		void nullStringThrows() {
			assertThrows(NullPointerException.class, () -> validateNonBlankUCS(null));
		}

		@Test
		@DisplayName("an empty string throws a FailedValidationException.")
		void emptyStringThrows() {
			final FailedValidationException exception = assertThrowsExactly(FailedValidationException.class, () -> validateNonBlankUCS(""));
			assertEquals("String to validate must not be blank.", exception.getMessage());
		}

		private static Stream<String> blankCharacters() {
			return IntStream.of(0x0009, 0x000A, 0x000B, 0x000C, 0x000D, 0x001C, 0x001D, 0x001E, 0x001F, 0x0020, 0x00A0, 0x1680, 0x2000, 0x2001,
							0x2002, 0x2003, 0x2004, 0x2005, 0x2006, 0x2007, 0x2008, 0x2009, 0x200A, 0x2028, 0x2029, 0x202F, 0x205F, 0x3000, 0xFEFF)
					.mapToObj(Character::toString);
		}

		@ParameterizedTest
		@MethodSource("blankCharacters")
		@DisplayName("a string made only of blank characters throws a FailedValidationException.")
		void blankStringThrows(final String blankCharacter) {
			final FailedValidationException singleCharacterException = assertThrowsExactly(FailedValidationException.class,
					() -> validateNonBlankUCS(blankCharacter));
			assertEquals("String to validate must not be blank.", singleCharacterException.getMessage());

			final FailedValidationException repeatedCharacterException = assertThrowsExactly(FailedValidationException.class,
					() -> validateNonBlankUCS(blankCharacter.repeat(3)));
			assertEquals("String to validate must not be blank.", repeatedCharacterException.getMessage());
		}

		@ParameterizedTest
		@ValueSource(strings = { "\u0008", "\u001B", "\u0021", "\u0085", "\u009F", "\u167F", "\u1681", "\u180E", "\u200B", "\u2027", "\u202A",
				"\u205E", "\u2060", "\u2FFF", "\u3001", "\uFEFE" })
		@DisplayName("a string made only of non-blank characters adjacent to or historically confused with the blank alphabet does not throw.")
		void nearBlankStringDoesNotThrow(final String nonBlankCharacter) {
			assertEquals(nonBlankCharacter, assertDoesNotThrow(() -> validateNonBlankUCS(nonBlankCharacter)));
		}

		@ParameterizedTest
		@ValueSource(strings = { "x\u00A0\uFEFF", "\u001C\u2007x" })
		@DisplayName("a non-blank character at the start or end of blank characters does not throw.")
		void nonBlankAtEdgeDoesNotThrow(final String toValidate) {
			assertEquals(toValidate, assertDoesNotThrow(() -> validateNonBlankUCS(toValidate)));
		}

		@Test
		@DisplayName("a string containing a blank character between non-blank characters does not throw.")
		void stringWithBlankCharacterDoesNotThrow() {
			final String validString = "a\u00A0b";
			assertEquals(validString, assertDoesNotThrow(() -> validateNonBlankUCS(validString)));
		}

		@ParameterizedTest
		@ValueSource(strings = { "a\uD800b", "a\uDBFFb", "a\uDC00b", "a\uDFFFb", "a\uDC00\uD800b", "\uD800", "\uDFFF", "\uD83Dab",
				"ab\uDE00" })
		@DisplayName("a string containing an unpaired surrogate throws a FailedValidationException.")
		void unpairedSurrogateStringThrows(final String unpairedSurrogateString) {
			final FailedValidationException exception = assertThrowsExactly(FailedValidationException.class,
					() -> validateNonBlankUCS(unpairedSurrogateString));
			assertEquals("The string does not correspond to a valid sequence of UTF-8 encoding.", exception.getMessage());
		}

		@ParameterizedTest
		@ValueSource(strings = { "\uD83D\uDE00", "a\uD83D\uDE00b", "\uD83D\uDE00 at the start", "at the end \uD83D\uDE00" })
		@DisplayName("a string containing a valid surrogate pair does not throw.")
		void validSurrogatePairStringDoesNotThrow(final String surrogatePairString) {
			assertEquals(surrogatePairString, assertDoesNotThrow(() -> validateNonBlankUCS(surrogatePairString)));
		}

		@Test
		@DisplayName("a valid input string does not throw.")
		void validStringDoesNotThrow() {
			final String validString = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ!\"#$%&'()*+,-./:;<=>?@€äöüàéè";
			final String validatedString = assertDoesNotThrow(() -> validateNonBlankUCS(validString));
			assertEquals(validString, validatedString);
		}
	}

	@Nested
	@DisplayName("Calling validateNonBlankUCSWithPrefix with")
	class ValidateNonBlankUCSWithPrefixTest {

		private final String prefix = "prefix_";
		private final String validString = prefix + "validString";

		@Test
		@DisplayName("null input throws NullPointerException")
		void nullStringThrows() {
			assertThrows(NullPointerException.class, () -> validateNonBlankUCSWithPrefix(null, prefix));
		}

		@Test
		@DisplayName("null prefix throws NullPointerException")
		void nullPrefixThrows() {
			assertThrows(NullPointerException.class, () -> validateNonBlankUCSWithPrefix(validString, null));
		}

		@Test
		@DisplayName("string not starting with prefix throws successfully")
		void notStartingWithPrefixThrows() {
			assertThrows(FailedValidationException.class, () -> validateNonBlankUCSWithPrefix(validString, "wrong_"));

		}

		@Test
		@DisplayName("valid parameters does not throw")
		void validParamsDoesNotThrow() {
			final String validatedString = assertDoesNotThrow(() -> validateNonBlankUCSWithPrefix(validString, prefix));
			assertEquals(validString, validatedString);
		}
	}

	@Nested
	@DisplayName("Calling validateXsToken with")
	class ValidateXsTokenTest {

		@Test
		@DisplayName("null string throws NullPointerException")
		void nullStringThrows() {
			assertThrows(NullPointerException.class, () -> validateXsToken(null));
		}

		@Test
		@DisplayName("wrong length token throws FailedValidationException")
		void wrongLengthTokenThrows() {
			assertThrows(FailedValidationException.class, () -> validateXsToken(""));
			assertThrows(FailedValidationException.class, () -> validateXsToken("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXY"));
		}

		@ParameterizedTest
		@DisplayName("invalid xml xs:token throws a FailedValidationException.")
		@ValueSource(strings = { " leadingWhitespace", "trailingWhitespace  ", "double  whitespace", "carriage\return", "li\nefeed", "with\tab",
				"apéosidvnbq13458zœ¶@¼←“þ“ ¢@]œ“→”@µ€ĸ@{þ", "<ycx", "pk23]", "asdacà!32", "<xyz>" })
		void invalidXMLXsTokenThrows(final String invalidXsToken) {
			final FailedValidationException failedValidationException = assertThrows(FailedValidationException.class,
					() -> validateXsToken(invalidXsToken));

			final String expectedMessage = String.format(
					"The given string does not comply with the required format. [string: %s, format: ^[\\w-]{1,50}$].",
					invalidXsToken);
			assertEquals(expectedMessage, Throwables.getRootCause(failedValidationException).getMessage());
		}

		@ParameterizedTest
		@DisplayName("valid xml xs:token does not throw")
		@ValueSource(strings = { "aposidvnbq13458z", "ab", "vaner82", "xyz", "a_token", "another-token" })
		void validXMLXsTokenDoesNotThrow(final String validXsToken) {
			assertDoesNotThrow(() -> validateXsToken(validXsToken));
		}
	}

	@Nested
	@DisplayName("Calling validatePartialUUID with")
	class ValidatePartialUUIDTest {

		private final String validString = "23232323";
		private final int minExpectedLength = 3;

		@Test
		@DisplayName("null string throws NullPointerException")
		void nullStringThrows() {
			assertThrows(NullPointerException.class, () -> validatePartialUUID(null, minExpectedLength));
		}

		@Test
		@DisplayName("invalid min expected length throws IllegalArgumentException")
		void invalidMinExpectedLengthThrows() {
			assertThrows(IllegalArgumentException.class, () -> validatePartialUUID(validString, 0));
			assertThrows(IllegalArgumentException.class, () -> validatePartialUUID(validString, -1));
		}

		@ParameterizedTest
		@DisplayName("invalid string throws FailedValidationException")
		@ValueSource(strings = { "ABCD", "abcdef", "ABçDE", "123e4567-e89b-12d3-a456-426614174000", "123E4567E89B12D3A4564266141740==" })
		void invalidParamsThrows(final String invalidString) {
			assertThrows(FailedValidationException.class, () -> validatePartialUUID(invalidString, 5));
		}

		@Test
		@DisplayName("valid parameters does not throw")
		void validParamsDoesNotThrow() {
			final String validatedString = assertDoesNotThrow(() -> validatePartialUUID(validString, minExpectedLength));
			assertEquals(validString, validatedString);
		}
	}

	@Nested
	@DisplayName("Calling validateDateFromDateTo with")
	class ValidateDateFromDateToTest {

		private final LocalDateTime from = LocalDateTimeUtils.now();
		private final LocalDateTime to = from.plusDays(1);

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParamsThrows() {
			assertThrows(NullPointerException.class, () -> validateDateFromDateTo(null, to));
			assertThrows(NullPointerException.class, () -> validateDateFromDateTo(from, null));
		}

		@Test
		@DisplayName("from after to throws FailedValidationException")
		void fromAfterToThrows() {
			assertThrows(FailedValidationException.class, () -> validateDateFromDateTo(to, from));
		}

		@Test
		@DisplayName("valid parameters does not throw")
		void validParamsDoesNotThrow() {
			assertDoesNotThrow(() -> validateDateFromDateTo(from, to));
		}
	}

	@Nested
	@DisplayName("Calling validateLanguageMap with")
	class ValidateLanguageMapTest {

		private final ImmutableMap<Language, String> languageMap = Arrays.stream(Language.values())
				.map(language -> ImmutableMap.entry(language, "Text for " + language))
				.collect(toImmutableMap());

		@Test
		@DisplayName("null parameters throws NullPointerException")
		void nullParamsThrows() {
			assertThrows(NullPointerException.class, () -> validateLanguageMap(null));
		}

		@Test
		@DisplayName("not all languages throws FailedValidationException")
		void notAllLanguagesThrows() {
			final ImmutableMap<Language, String> notAllLanguages = languageMap.entrySet().stream()
					.limit(languageMap.size() - 1)
					.collect(toImmutableMap());
			assertThrows(FailedValidationException.class, () -> validateLanguageMap(notAllLanguages));
		}

		@Test
		@DisplayName("invalid UTF8 string throws a FailedValidationException.")
		void invalidUTF8StringThrows() {
			final ImmutableMap<Language, String> invalidUTF8 = Arrays.stream(Language.values())
					.map(language -> ImmutableMap.entry(language, "Invalid text \uDFFF for " + language))
					.collect(toImmutableMap());
			assertThrows(FailedValidationException.class, () -> validateLanguageMap(invalidUTF8));
		}

		@Test
		@DisplayName("blank string throws a FailedValidationException.")
		void blankStringThrows() {
			final ImmutableMap<Language, String> blank = Arrays.stream(Language.values())
					.map(language -> ImmutableMap.entry(language, ""))
					.collect(toImmutableMap());
			assertThrows(FailedValidationException.class, () -> validateLanguageMap(blank));
		}

		@Test
		@DisplayName("valid parameters does not throw")
		void validParamsDoesNotThrow() {
			assertDoesNotThrow(() -> validateLanguageMap(languageMap));
		}
	}

	@Nested
	@DisplayName("Calling validateShortChoiceReturnCode with")
	class ValidateShortChoiceReturnCodeTest {

		private final String validShortChoiceReturnCode = "4659";

		@Test
		@DisplayName("null short choice return code throws NullPointerException")
		void nullShortChoiceReturnCodeThrows() {
			assertThrows(NullPointerException.class, () -> validateShortChoiceReturnCode(null));
		}

		@ParameterizedTest
		@DisplayName("invalid short choice return code throws FailedValidationException")
		@ValueSource(strings = { "", "0", "12345" })
		void invalidShortChoiceReturnCodeThrows(final String invalidShortChoiceReturnCode) {
			assertThrows(FailedValidationException.class, () -> validateShortChoiceReturnCode(invalidShortChoiceReturnCode));
		}

		@Test
		@DisplayName("valid short choice return code does not throw")
		void validShortChoiceReturnCodeDoesNotThrow() {
			final String validatedString = assertDoesNotThrow(() -> validateShortChoiceReturnCode(validShortChoiceReturnCode));
			assertEquals(validShortChoiceReturnCode, validatedString);
		}
	}

	@Nested
	@DisplayName("Calling validateShortVoteCastReturnCode with")
	class ValidateShortVoteCastReturnCodeTest {

		private final String validShortVoteCastReturnCode = "46595978";

		@Test
		@DisplayName("null short vote cast return code throws NullPointerException")
		void nullShortVoteCastReturnCodeThrows() {
			assertThrows(NullPointerException.class, () -> validateShortVoteCastReturnCode(null));
		}

		@ParameterizedTest
		@DisplayName("invalid short vote cast return code throws FailedValidationException")
		@ValueSource(strings = { "", "0", "123456789" })
		void invalidShortVoteCastReturnCodeThrows(final String invalidShortVoteCastReturnCode) {
			assertThrows(FailedValidationException.class, () -> validateShortVoteCastReturnCode(invalidShortVoteCastReturnCode));
		}

		@Test
		@DisplayName("valid short vote cast return code does not throw")
		void validShortVoteCastReturnCodeDoesNotThrow() {
			final String validatedString = assertDoesNotThrow(() -> validateShortVoteCastReturnCode(validShortVoteCastReturnCode));
			assertEquals(validShortVoteCastReturnCode, validatedString);
		}
	}

	@Nested
	@DisplayName("Calling validateAbstentionChoiceReturnCode with")
	class ValidateAbstentionChoiceReturnCodeTest {

		private final String validAbstentionChoiceReturnCode = "564892";

		@Test
		@DisplayName("null abstention choice return code throws NullPointerException")
		void nullAbstentionChoiceReturnCodeThrows() {
			assertThrows(NullPointerException.class, () -> validateAbstentionChoiceReturnCode(null));
		}

		@ParameterizedTest
		@DisplayName("invalid abstention choice return code throws FailedValidationException")
		@ValueSource(strings = { "", "0", "1234567" })
		void invalidAbstentionChoiceReturnCodeThrows(final String invalidAbstentionChoiceReturnCode) {
			assertThrows(FailedValidationException.class, () -> validateAbstentionChoiceReturnCode(invalidAbstentionChoiceReturnCode));
		}

		@Test
		@DisplayName("valid abstention choice return code does not throw")
		void validAbstentionChoiceReturnCodeDoesNotThrow() {
			final String validatedString = assertDoesNotThrow(() -> validateAbstentionChoiceReturnCode(validAbstentionChoiceReturnCode));
			assertEquals(validAbstentionChoiceReturnCode, validatedString);
		}
	}

}
