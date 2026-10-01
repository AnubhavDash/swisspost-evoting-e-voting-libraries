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
import { Component, Input, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { ElectionInformation } from '../../../types/electoral-model';
import {
    getCandidateResult,
    getCandidateText,
    getListAdditionalVotesResult,
    getListCandidateVotesResult,
    getListPartyVotesResult,
    getUniqueCandidateIdentifications,
} from '../results-helpers';
import { ResultsNumberComponent } from '../results-number/results-number.component';
import { TranslateTextPipe } from '../../../pipes/translate-text/translate-text.pipe';
import { CommonModule } from '@angular/common';
import { NgbCollapseModule } from '@ng-bootstrap/ng-bootstrap';
import { LabelledComponent } from '../../../utilities/labels/labelled.directive';
import { LabelService } from '../../../utilities/labels/label.service';
import { LabelPipe } from '../../../utilities/labels/label.pipe';

import labels from './results-election-lists.labels.json';

@Component({
    selector: 'ev-results-election-list',
    templateUrl: './results-election-lists.component.html',
    imports: [
        CommonModule,
        NgbCollapseModule,
        ResultsNumberComponent,
        TranslateTextPipe,
        LabelPipe,
    ],
    standalone: true,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class ResultsElectionListsComponent extends LabelledComponent implements OnInit {
    @Input({ required: true }) electionInformation!: ElectionInformation;
    @Input({ required: true }) electionsResults!: Record<string, number>;
    @Input({ required: false }) forceExpanded = false;
    override labels = labels;
    collapsedStates: boolean[] = [];

    protected readonly getCandidateName = getCandidateText;
    protected readonly getCandidateResult = getCandidateResult;
    protected readonly getListPartyVotesResult = getListPartyVotesResult;
    protected readonly getListCandidateVotesResult = getListCandidateVotesResult;
    protected readonly getListAdditionalVotesResult = getListAdditionalVotesResult;
    protected readonly getUniqueCandidateIdentifications = getUniqueCandidateIdentifications;

    override ngOnInit() {
        super.ngOnInit();
        if (this.forceExpanded) {
            this.collapsedStates = this.electionInformation.lists.map(() => true);
        }
    }

    toggleCollapse(index: number) {
        this.collapsedStates[index] = !this.collapsedStates[index];
    }
}
