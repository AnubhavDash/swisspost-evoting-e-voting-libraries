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
import { HeadingLevel } from '../../types/heading-level';
import { Summary } from '../../types/summary';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { LabelledComponent } from '../../utilities/labels/labelled.directive';
import labels from './summary-electoral-board.labels.json';

@Component({
    selector: 'ev-summary-electoral-board',
    standalone: true,
    imports: [LabelPipe],
    templateUrl: './summary-electoral-board.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class SummaryElectoralBoardComponent extends LabelledComponent {
    @Input({ required: true }) summary!: Summary;
    @Input({ required: true }) headingLevel!: Omit<HeadingLevel, 1>;
    override labels = labels;
}
