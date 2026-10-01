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
import { NgbProgressbar, NgbTooltip } from '@ng-bootstrap/ng-bootstrap';

@Component({
    selector: 'ev-progressbar',
    standalone: true,
    imports: [NgbProgressbar, NgbTooltip],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './progressbar.component.html',
})
export class ProgressbarComponent {
    @Input({ required: true }) value!: number;
    @Input({ required: true }) label!: string;
    @Input() icon?: string;
}
