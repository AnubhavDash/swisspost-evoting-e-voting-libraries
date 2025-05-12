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
import {Component, Input, OnChanges, SimpleChanges} from '@angular/core';
import {CommonModule} from "@angular/common";

import {OFFICIAL_LANGUAGES} from "../../constants/official-languages";
import {AnswerSummary, DescriptionSummary, QuestionSummary} from '../../types/summary';
import {MarkdownPipe} from "../../pipes/markdown/markdown.pipe";


@Component({
	selector: 'ev-summary-question',
	standalone: true,
	templateUrl: './summary-question.component.html',
	imports: [CommonModule, MarkdownPipe]
})
export class SummaryQuestionComponent implements OnChanges {
	@Input({required: true}) question!: QuestionSummary;
	readonly OFFICIAL_LANGUAGES = OFFICIAL_LANGUAGES;
	questionByLanguage = new Map<DescriptionSummary['language'], DescriptionSummary['longDescription']>;
	answers: AnswerSummary[] = [];

	ngOnChanges(changes: SimpleChanges) {
		if ('question' in changes && this.question) {
			this.questionByLanguage.clear();
			this.question.questionInfo.forEach(questionInfo => {
				this.questionByLanguage.set(questionInfo.language, questionInfo.longDescription);
			});

			this.answers = this.question.answers.sort((answerA, answerB) => {
				return answerA.answerPosition - answerB.answerPosition;
			});
		}
	}
}
