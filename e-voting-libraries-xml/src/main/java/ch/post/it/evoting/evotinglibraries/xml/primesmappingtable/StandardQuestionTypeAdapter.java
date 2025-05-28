/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;

/**
 * Adapter for {@link StandardQuestionType}.
 */
public final class StandardQuestionTypeAdapter implements QuestionType {

	final StandardQuestionType standardQuestionType;

	public StandardQuestionTypeAdapter(final StandardQuestionType standardQuestionType) {
		this.standardQuestionType = standardQuestionType;
	}

	@Override
	public String getQuestionIdentification() {
		return standardQuestionType.getQuestionIdentification();
	}

	@Override
	public ImmutableList<BallotQuestionType.BallotQuestionInfo> getBallotQuestionInfo() {
		return standardQuestionType.getBallotQuestion().getBallotQuestionInfo().stream()
				.sorted(Comparator.comparing(BallotQuestionType.BallotQuestionInfo::getLanguage))
				.collect(toImmutableList());
	}

	@Override
	public String getQuestionNumber() {
		return standardQuestionType.getQuestionNumber();
	}

	@Override
	public int getQuestionPosition() {
		return standardQuestionType.getQuestionPosition();
	}

	@Override
	public ImmutableList<AnswerType> getAnswer() {
		return standardQuestionType.getAnswer().stream()
				.sorted(Comparator.comparingInt(StandardAnswerType::getAnswerPosition))
				.<AnswerType>map(StandardAnswerTypeAdapter::new)
				.collect(toImmutableList());
	}
}
