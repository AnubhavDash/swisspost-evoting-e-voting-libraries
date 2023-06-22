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
package ch.post.it.evoting.evotinglibraries.xml;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants;

public class XmlUtils {

	private XmlUtils() {
		//Intentionally left blank
	}

	private static final String REPLACE_CHARACTERS = "[\r\n\t]";
	private static final String LEADING_SPACE = "^ *";
	private static final String TRAILING_SPACE = " *$";
	private static final String REPEATED_SPACE = " +";

	/**
	 * Normalize a string according to the xs:token specification https://www.w3.org/TR/xmlschema-2/#token
	 * @param toNormalize the string to normalize
	 * @return the normalized String
	 */
	public static String xsTokenNormalize(final String toNormalize) {
		checkNotNull(toNormalize);
		checkState(toNormalize.length() <= VotingOptionsConstants.MAXIMUM_WRITE_IN_OPTION_LENGTH,
				"The length of the xsToken to normalize cannot exceed the maximum write-in option length [toNormalizeLength: %s, max: %s].",
				toNormalize.length(), VotingOptionsConstants.MAXIMUM_WRITE_IN_OPTION_LENGTH);
		return toNormalize.replaceAll(REPLACE_CHARACTERS, " ")
				.replaceFirst(LEADING_SPACE, "")
				.replaceFirst(TRAILING_SPACE, "")
				.replaceAll(REPEATED_SPACE, " ");
	}
}
