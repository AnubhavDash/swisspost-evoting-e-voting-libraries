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
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TiebreakAnswerType;

/**
 * Adapter for {@link TieBreakQuestionType}.
 */
public final class TieBreakQuestionTypeAdapter implements QuestionType {

	final TieBreakQuestionType tieBreakQuestionType;

	public TieBreakQuestionTypeAdapter(final TieBreakQuestionType tieBreakQuestionType) {
		this.tieBreakQuestionType = tieBreakQuestionType;
	}

	@Override
	public String getQuestionIdentification() {
		return tieBreakQuestionType.getQuestionIdentification();
	}

	@Override
	public ImmutableList<BallotQuestionInfo> getBallotQuestionInfo() {
		return tieBreakQuestionType.getBallotQuestion().getBallotQuestionInfo().stream()
				.sorted(Comparator.comparing(BallotQuestionInfo::getLanguage))
				.collect(toImmutableList());
	}

	@Override
	public String getQuestionNumber() {
		return tieBreakQuestionType.getQuestionNumber();
	}

	@Override
	public int getQuestionPosition() {
		return tieBreakQuestionType.getQuestionPosition();
	}

	@Override
	public ImmutableList<AnswerType> getAnswer() {
		return tieBreakQuestionType.getAnswer().stream()
				.sorted(Comparator.comparing(TiebreakAnswerType::getAnswerPosition))
				.<AnswerType>map(TiebreakAnswerTypeAdapter::new)
				.collect(toImmutableList());
	}
}
