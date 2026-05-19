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
package ch.post.it.evoting.evotinglibraries.xml.primesmappingtable;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.Comparator;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AnswerInformationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;

/**
 * Adapter for {@link StandardAnswerType}.
 */
public final class StandardAnswerTypeAdapter implements AnswerType {

	final StandardAnswerType standardAnswerType;

	public StandardAnswerTypeAdapter(final StandardAnswerType standardAnswerType) {
		this.standardAnswerType = standardAnswerType;
	}

	@Override
	public boolean isBlankAnswer() {
		return ch.post.it.evoting.evotinglibraries.domain.electoralmodel.AnswerType.EMPTY.name().equals(standardAnswerType.getStandardAnswerType());
	}

	@Override
	public String getAnswerIdentification() {
		return standardAnswerType.getAnswerIdentification();
	}

	@Override
	public ImmutableList<AnswerInformationType> getAnswerInfo() {
		return standardAnswerType.getAnswerInfo().stream()
				.sorted(Comparator.comparing(AnswerInformationType::getLanguage))
				.collect(toImmutableList());
	}
}
