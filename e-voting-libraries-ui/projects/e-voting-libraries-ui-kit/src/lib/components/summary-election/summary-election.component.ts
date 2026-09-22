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
import {
    ElectionGroupSummary,
    ElectionSummary,
    ElectionTypeSummary,
    PrimarySecondaryTypeSummary,
} from '../../types/summary';
import { HeadingLevel } from '../../types/heading-level';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { SummaryAuthorizationsLiteComponent } from '../summary-authorizations-lite/summary-authorizations-lite.component';
import labels from './summary-election.labels.json';
import { OFFICIAL_LANGUAGES } from '../../constants/official-languages';
import { LabelledComponent } from '../../utilities/labels/labelled.directive';

@Component({
    selector: 'ev-summary-election',
    standalone: true,
    templateUrl: './summary-election.component.html',
    imports: [LabelPipe, SummaryAuthorizationsLiteComponent],
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class SummaryElectionComponent extends LabelledComponent {
    @Input({ required: true }) electionGroup!: ElectionGroupSummary;
    @Input({ required: true }) election!: ElectionSummary;
    @Input({ required: true }) headingLevel!: Omit<HeadingLevel, 1>;
    readonly OFFICIAL_LANGUAGES = OFFICIAL_LANGUAGES;
    override labels = labels;
    readonly ElectionType = ElectionTypeSummary;
    readonly PrimarySecondaryType = PrimarySecondaryTypeSummary;
}
