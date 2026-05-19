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
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotQuestionType.BallotQuestionInfo;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardAnswerType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardBallotType;

/**
 * Adapter for {@link StandardBallotTypeAdapter}.
 */
public final class StandardBallotTypeAdapter implements QuestionType {

	final StandardBallotType standardBallotType;

	public StandardBallotTypeAdapter(final StandardBallotType standardBallotType) {
		this.standardBallotType = standardBallotType;
	}

	@Override
	public String getQuestionIdentification() {
		return standardBallotType.getQuestionIdentification();
	}

	@Override
	public ImmutableList<BallotQuestionInfo> getBallotQuestionInfo() {
		return standardBallotType.getBallotQuestion().getBallotQuestionInfo().stream()
				.sorted(Comparator.comparing(BallotQuestionInfo::getLanguage))
				.collect(toImmutableList());
	}

	@Override
	public String getQuestionNumber() {
		return standardBallotType.getQuestionNumber();
	}

	@Override
	public int getQuestionPosition() {
		return 0;
	}

	public ImmutableList<AnswerType> getAnswer() {
		return standardBallotType.getAnswer().stream()
				.sorted(Comparator.comparing(StandardAnswerType::getAnswerPosition))
				.<AnswerType>map(StandardAnswerTypeAdapter::new)
				.collect(toImmutableList());
	}
}
