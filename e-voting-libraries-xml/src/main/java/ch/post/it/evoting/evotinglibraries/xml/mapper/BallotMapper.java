/*
 * (c) Copyright 2024 Swiss Post Ltd.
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
package ch.post.it.evoting.evotinglibraries.xml.mapper;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.Ballot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardBallot;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.StandardQuestion;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.TieBreakQuestion;
import ch.post.it.evoting.evotinglibraries.domain.electoralmodel.VariantBallot;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.BallotType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.StandardQuestionType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.TieBreakQuestionType;

@Mapper(uses = { BallotQuestionMapper.class, StandardQuestionMapper.class, TieBreakQuestionMapper.class, StandardAnswerMapper.class })
public interface BallotMapper {

	BallotMapper INSTANCE = Mappers.getMapper(BallotMapper.class);

	default List<Ballot> ballotTypesToBallots(final List<BallotType> ballotTypes) {
		return ballotTypes.stream().map(this::ballotTypeToBallot).toList();
	}

	default Ballot ballotTypeToBallot(final BallotType ballotType) {
		if (ballotType.getVariantBallot() != null) {
			return mapVariantBallot(ballotType);
		} else {
			return mapStandardBallot(ballotType);
		}
	}

	@Mapping(target = "ballotPosition", source = "ballotPosition")
	@Mapping(target = "questionIdentification", source = "ballotType.standardBallot.questionIdentification")
	@Mapping(target = "questionNumber", source = "ballotType.standardBallot.questionNumber")
	@Mapping(target = "ballotQuestion", source = "ballotType.standardBallot.ballotQuestion")
	@Mapping(target = "answers", source = "ballotType.standardBallot.answer")
	StandardBallot mapStandardBallot(final BallotType ballotType);

	@Mapping(target = "ballotPosition", source = "ballotPosition")
	@Mapping(target = "standardQuestions", source = "variantBallot.standardQuestion")
	@Mapping(target = "tieBreakQuestions", source = "variantBallot.tieBreakQuestion")
	VariantBallot mapVariantBallot(final BallotType ballotType);

	default ImmutableList<StandardQuestion> mapStandardQuestions(final List<StandardQuestionType> values) {
		return values.stream()
				.map(StandardQuestionMapper.INSTANCE::standardQuestionTypeToStandardQuestion)
				.collect(toImmutableList());
	}

	default ImmutableList<TieBreakQuestion> mapTieBreakQuestions(final List<TieBreakQuestionType> values) {
		return values.stream()
				.map(TieBreakQuestionMapper.INSTANCE::tieBreakQuestionTypeToTieBreakQuestion)
				.collect(toImmutableList());
	}
}
