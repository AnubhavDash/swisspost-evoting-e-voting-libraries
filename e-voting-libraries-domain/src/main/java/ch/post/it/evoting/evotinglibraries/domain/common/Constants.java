/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.evotinglibraries.domain.common;

import static ch.post.it.evoting.evotinglibraries.domain.VotingOptionsConstants.MAXIMUM_NUMBER_OF_VOTING_OPTIONS;

import java.util.Map;

public final class Constants {

	public static final int AES_GCM_NONCE_LENGTH = 12;
	public static final int ARGON2ID_SALT_LENGTH = 16;
	public static final int BASE16_ID_LENGTH = 32;
	public static final int BASE64_ENCODED_CAST_RETURN_CODE_LENGTH = 48;
	public static final int BASE64_ENCODED_HASH_OUTPUT_LENGTH = 44;
	public static final int BCK_LENGTH = 9;
	public static final String BIRTH_DATE = "birthDate";
	private static final int BIRTH_DATE_LENGTH = 8;
	private static final String BIRTH_DATE_REGEX = "^\\d{4}-\\d{2}-\\d{2}$";
	public static final String BIRTH_YEAR = "birthYear";
	private static final int BIRTH_YEAR_LENGTH = 4;
	private static final String BIRTH_YEAR_REGEX = "^\\d{4}$";
	public static final Map<String, ExtendedAuthenticationFactor> EXTENDED_AUTHENTICATION_FACTORS = Map.of(
			BIRTH_YEAR, new ExtendedAuthenticationFactor(BIRTH_YEAR, BIRTH_YEAR_LENGTH, BIRTH_YEAR_REGEX),
			BIRTH_DATE, new ExtendedAuthenticationFactor(BIRTH_DATE, BIRTH_DATE_LENGTH, BIRTH_DATE_REGEX)
	);
	public static final int ID_LENGTH = 32;
	public static final int KEY_DERIVATION_BYTES_LENGTH = 32;
	public static final int KEY_LENGTH = 3;
	public static final int MIN_PASSWORD_LENGTH = 12;
	public static final int NUMBER_OF_CONTROL_COMPONENTS = 4;
	public static final int OMEGA = MAXIMUM_NUMBER_OF_VOTING_OPTIONS;
	public static final int SHORT_CHOICE_RETURN_CODE_LENGTH = 4;
	public static final int SHORT_VOTE_CAST_RETURN_CODE_LENGTH = 8;
	public static final int SIGNING_KEY_LENGTH = 1024;
	public static final int SVK_LENGTH = 24;
	public static final String BLANK_SEMANTIC_PREFIX = "BLANK";
	public static final String WRITE_IN_SEMANTIC_PREFIX = "WRITE_IN";

	private Constants() {
		// static usage only.
	}

}
