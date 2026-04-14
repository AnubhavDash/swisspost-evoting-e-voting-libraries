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

import static com.google.common.base.Preconditions.checkArgument;

public class GracePeriodValidation {
	public static final int MINIMUM_GRACE_PERIOD = 0;
	public static final int MAXIMUM_GRACE_PERIOD = 3600;

	private GracePeriodValidation() {
		// Intentionally left blank.
	}

	public static int validate(final int gracePeriod) {
		checkArgument(MINIMUM_GRACE_PERIOD <= gracePeriod && gracePeriod <= MAXIMUM_GRACE_PERIOD,
				"The grace period must be in the range [%s, %s]. [gracePeriod: %s]", MINIMUM_GRACE_PERIOD, MAXIMUM_GRACE_PERIOD, gracePeriod);
		return gracePeriod;
	}
}
