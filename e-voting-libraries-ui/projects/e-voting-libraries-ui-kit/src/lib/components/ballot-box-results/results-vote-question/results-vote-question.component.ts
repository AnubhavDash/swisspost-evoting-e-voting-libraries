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
import { TranslatableText } from '../../../types/translatable-text';
import { TranslateTextPipe } from '../../../pipes/translate-text/translate-text.pipe';
import { RichTextPipe } from '../../../pipes/rich-text/rich-text.pipe';

@Component({
    selector: 'ev-results-vote-question',
    templateUrl: './results-vote-question.component.html',
    imports: [TranslateTextPipe, RichTextPipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: true,
})
export class ResultsVoteQuestionComponent {
    @Input({ required: true }) questionNumber!: string;
    @Input({ required: true }) question!: TranslatableText;
}
