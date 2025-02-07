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
import {CommonModule} from '@angular/common';
import {Component, Input, OnChanges, SimpleChanges} from '@angular/core';
import {MarkdownPipe, provideMarkdown} from 'ngx-markdown';
import {OFFICIAL_LANGUAGES} from '../../constants/official-languages';
import {HeadingLevel} from '../../types/heading-level';
import {Question, Vote} from '../../types/summary';
import {LabelPipe} from '../../utilities/labels/label.pipe';
import {LabelService} from '../../utilities/labels/label.service';
import {LabelledComponent} from '../../utilities/labels/labelled.directive';
import {SummaryAuthorizationsLiteComponent} from '../summary-authorizations-lite/summary-authorizations-lite.component';
import {SummaryQuestionComponent} from "../summary-question/summary-question.component";
import labels from './summary-vote.labels.json';

@Component({
	selector: 'ev-summary-vote',
	standalone: true,
	imports: [
		CommonModule,
		SummaryAuthorizationsLiteComponent,
		LabelPipe,
		MarkdownPipe,
		SummaryQuestionComponent,
	],
	templateUrl: './summary-vote.component.html',
	providers: [
		LabelService,
		provideMarkdown(),
	]
})
export class SummaryVoteComponent extends LabelledComponent implements OnChanges {
	@Input({required: true}) vote!: Vote;
	@Input({required: true}) headingLevel!: Omit<HeadingLevel, 1>;
	readonly OFFICIAL_LANGUAGES = OFFICIAL_LANGUAGES;
	override labels = labels;
	questions: Question[] = [];

	ngOnChanges(changes: SimpleChanges) {
		if (changes['vote']) {
			this.updateQuestions();
		}
	}

	private updateQuestions() {
		const sortedBallots = this.vote.ballots.sort((a, b) => a.ballotPosition - b.ballotPosition);
		this.questions = sortedBallots.flatMap(
			(ballot) => ballot.questions.sort((a, b) => a.questionPosition - b.questionPosition),
		);
	}
}
