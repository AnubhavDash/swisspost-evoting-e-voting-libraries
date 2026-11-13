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
import { BallotBoxResults } from '../../../types/ballot-box-results';

import { ConcatPipe } from '../../../pipes/concat/concat.pipe';
import { SortByPipe } from '../../../pipes/sort-by/sort-by.pipe';
import { isElectionTexts, isVoteTexts } from '../../../types/electoral-model';
import { ElectionTypeSummary } from '../../../types/summary';
import { TranslateTextPipe } from '../../../pipes/translate-text/translate-text.pipe';
import { NgbAccordionModule } from '@ng-bootstrap/ng-bootstrap';
import { ResultsVoteComponent } from '../results-vote/results-vote.component';
import { ResultsElectionListsComponent } from '../results-election-lists/results-election-lists.component';
import { ResultsElectionComponent } from '../results-election/results-election.component';
import { LabelledComponent } from '../../../utilities/labels/labelled.directive';
import { LabelService } from '../../../utilities/labels/label.service';
import { LabelPipe } from '../../../utilities/labels/label.pipe';

import labels from './results.labels.json';

@Component({
    selector: 'ev-results',
    templateUrl: './results.component.html',
    standalone: true,
    imports: [
        ConcatPipe,
        SortByPipe,
        TranslateTextPipe,
        LabelPipe,
        NgbAccordionModule,
        ResultsVoteComponent,
        ResultsElectionListsComponent,
        ResultsElectionComponent,
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class ResultsComponent extends LabelledComponent {
    @Input({ required: true }) ballotBoxResults!: BallotBoxResults;
    @Input({ required: false }) forceExpanded = false;
    override labels = labels;
    protected readonly isVoteTexts = isVoteTexts;
    protected readonly isElectionTexts = isElectionTexts;
    readonly ElectionType = ElectionTypeSummary;
}
