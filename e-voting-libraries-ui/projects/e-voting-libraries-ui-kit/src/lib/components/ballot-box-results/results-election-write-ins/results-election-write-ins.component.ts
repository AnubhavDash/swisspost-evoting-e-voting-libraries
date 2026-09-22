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
import { LabelledComponent } from '../../../utilities/labels/labelled.directive';
import { LabelPipe } from '../../../utilities/labels/label.pipe';
import { LabelService } from '../../../utilities/labels/label.service';

import labels from './results-election-write-ins.labels.json';

@Component({
    selector: 'ev-results-election-write-ins',
    templateUrl: './results-election-write-ins.component.html',
    imports: [LabelPipe],
    standalone: true,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class ResultsElectionWriteInsComponent extends LabelledComponent {
    @Input({ required: false }) writeInPositionValues: string[] | undefined;
    override labels = labels;
}
