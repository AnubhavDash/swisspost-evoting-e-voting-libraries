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
package ch.post.it.evoting.evotinglibraries.domain.common;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;

public final class Constants {

	public static final int AES_GCM_NONCE_LENGTH = 12;
	public static final int ARGON2ID_SALT_LENGTH = 16;
	public static final int BASE64_ENCODED_CAST_RETURN_CODE_LENGTH = 48;
	public static final int BASE64_ENCODED_HASH_OUTPUT_LENGTH = 44;
	public static final int BCK_LENGTH = 9;
	public static final String BIRTH_DATE = "birthDate";
	public static final String BIRTH_YEAR = "birthYear";
	public static final String E_GOV_TOKEN = "eGovToken";
	public static final int ID_LENGTH = 32;
	public static final int KEY_DERIVATION_BYTES_LENGTH = 32;
	public static final int KEY_LENGTH = 3;
	public static final int MIN_PASSWORD_LENGTH = 12;
	public static final int NUMBER_OF_CONTROL_COMPONENTS = 4;
	public static final int SHORT_CHOICE_RETURN_CODE_LENGTH = 4;
	public static final int SHORT_VOTE_CAST_RETURN_CODE_LENGTH = 8;
	public static final int SIGNING_KEY_LENGTH = 1024;
	public static final int SVK_LENGTH = 24;
	public static final String TENANT_ID = "tenantId";
	private static final int BIRTH_DATE_LENGTH = 8;
	private static final String BIRTH_DATE_REGEX = "^\\d{4}-\\d{2}-\\d{2}$";
	private static final int BIRTH_YEAR_LENGTH = 4;
	private static final String BIRTH_YEAR_REGEX = "^\\d{4}$";
	private static final int E_GOV_TOKEN_LENGTH = 32;
	private static final String E_GOV_TOKEN_REGEX = "^[a-zA-Z0-9]{" + E_GOV_TOKEN_LENGTH + "}$";
	public static final ImmutableMap<String, ExtendedAuthenticationFactor> EXTENDED_AUTHENTICATION_FACTORS = ImmutableMap.of(
			BIRTH_YEAR, new ExtendedAuthenticationFactor(BIRTH_YEAR, BIRTH_YEAR_LENGTH, BIRTH_YEAR_REGEX),
			BIRTH_DATE, new ExtendedAuthenticationFactor(BIRTH_DATE, BIRTH_DATE_LENGTH, BIRTH_DATE_REGEX),
			E_GOV_TOKEN, new ExtendedAuthenticationFactor(E_GOV_TOKEN, E_GOV_TOKEN_LENGTH, E_GOV_TOKEN_REGEX)
	);

	private Constants() {
		// static usage only.
	}

}
