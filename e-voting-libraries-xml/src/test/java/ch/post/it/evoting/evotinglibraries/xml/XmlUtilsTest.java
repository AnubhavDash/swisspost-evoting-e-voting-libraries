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
package ch.post.it.evoting.evotinglibraries.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class XmlUtilsTest {

	private static Stream<Arguments> xsTokenNormalizeSource() {
		return Stream.of(
				Arguments.of("", ""),
				Arguments.of("normal", "normal"),
				Arguments.of(" ", ""),
				Arguments.of(" leadingSpace", "leadingSpace"),
				Arguments.of("trailingSpace ", "trailingSpace"),
				Arguments.of("	leadingTab", "leadingTab"),
				Arguments.of("trailingTab	", "trailingTab"),
				Arguments.of("\rleadingCarriageReturn", "leadingCarriageReturn"),
				Arguments.of("trailingCarriageReturn\r", "trailingCarriageReturn"),
				Arguments.of("  leadingSpace", "leadingSpace"),
				Arguments.of("trailingSpace  ", "trailingSpace"),
				Arguments.of("		leadingTab", "leadingTab"),
				Arguments.of("trailingTab		", "trailingTab"),
				Arguments.of("\r\rleadingCarriageReturn", "leadingCarriageReturn"),
				Arguments.of("trailingCarriageReturn\r\r", "trailingCarriageReturn"),
				Arguments.of("\r\n\t leadingMix", "leadingMix"),
				Arguments.of("trailingMix\n\r\t ", "trailingMix"),
				Arguments.of("single space", "single space"),
				Arguments.of("double  space", "double space"),
				Arguments.of("multiple       space", "multiple space"),
				Arguments.of("multiple \t\n\rmix", "multiple mix"),
				Arguments.of(" \t all   mix\n\r     test", "all mix test")
		);
	}

	@ParameterizedTest
	@MethodSource("xsTokenNormalizeSource")
	void xsTokenNormalize(final String input, final String expectedOutput) {
		final String normalizedOutput = XmlUtils.xsTokenNormalize(input);
		assertEquals(expectedOutput, normalizedOutput);
	}

}
