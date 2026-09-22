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
import { OFFICIAL_LANGUAGES } from '../../constants/official-languages';
import { HeadingLevel } from '../../types/heading-level';
import { ElectionGroupSummary, PresentationGroupSummary, VoteSummary } from '../../types/summary';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { LabelledComponent } from '../../utilities/labels/labelled.directive';
import labels from './summary-presentation-group.labels.json';
import { SummaryElectionComponent } from '../summary-election/summary-election.component';
import { SummaryVoteComponent } from '../summary-vote/summary-vote.component';
import { SortByPipe } from '../../pipes/sort-by/sort-by.pipe';

@Component({
    selector: 'ev-summary-presentation-group',
    standalone: true,
    imports: [LabelPipe, SummaryElectionComponent, SummaryVoteComponent, SortByPipe],
    templateUrl: './summary-presentation-group.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class SummaryPresentationGroupComponent extends LabelledComponent {
    @Input({ required: true }) presentationGroupSummary!: PresentationGroupSummary;
    @Input({ required: true }) contests: (VoteSummary | ElectionGroupSummary)[] = [];
    @Input({ required: true }) headingLevel!: Omit<HeadingLevel, 1>;
    readonly OFFICIAL_LANGUAGES = OFFICIAL_LANGUAGES;
    override labels = labels;

    isVote(contest: VoteSummary | ElectionGroupSummary): contest is VoteSummary {
        return 'votePosition' in contest;
    }
}
