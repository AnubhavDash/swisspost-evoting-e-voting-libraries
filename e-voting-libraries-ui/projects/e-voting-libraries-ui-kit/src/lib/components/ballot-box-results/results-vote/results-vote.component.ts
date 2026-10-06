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
import { Component, Input, ChangeDetectionStrategy } from '@angular/core';
import { VoteTexts, isStandardBallot, isVariantBallot } from '../../../types/electoral-model';
import { SortByPipe } from '../../../pipes/sort-by/sort-by.pipe';
import { ConcatPipe } from '../../../pipes/concat/concat.pipe';
import { TranslateTextPipe } from '../../../pipes/translate-text/translate-text.pipe';
import { ResultsVoteQuestionComponent } from '../results-vote-question/results-vote-question.component';
import { ResultsNumberComponent } from '../results-number/results-number.component';

@Component({
    selector: 'ev-results-vote',
    templateUrl: './results-vote.component.html',
    imports: [
        SortByPipe,
        ConcatPipe,
        TranslateTextPipe,
        ResultsVoteQuestionComponent,
        ResultsNumberComponent,
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: true,
})
export class ResultsVoteComponent {
    @Input({ required: true }) voteTexts!: VoteTexts;
    @Input({ required: true }) votesResults!: Record<string, number>;

    protected readonly isStandardBallot = isStandardBallot;
    protected readonly isVariantBallot = isVariantBallot;

    getVoteResult(questionIdentification: string, answerIdentification: string): number {
        const identification = questionIdentification + '|' + answerIdentification;
        return this.votesResults[identification];
    }
}
