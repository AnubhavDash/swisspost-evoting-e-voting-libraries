/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.evotinglibraries.domain.election;

public enum VerificationCardState {

	INITIAL,
	SENT,
	CONFIRMING,
	CONFIRMED,
	BLOCKED,
	AUTHENTICATION_ATTEMPTS_EXCEEDED,
	CONFIRMATION_ATTEMPTS_EXCEEDED;

	public boolean isInactive() {
		return BLOCKED.equals(this) || AUTHENTICATION_ATTEMPTS_EXCEEDED.equals(this) || CONFIRMATION_ATTEMPTS_EXCEEDED.equals(this);
	}
}
