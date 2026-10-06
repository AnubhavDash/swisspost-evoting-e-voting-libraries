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
import { Component, Input, OnChanges, SimpleChanges, ChangeDetectionStrategy } from '@angular/core';

import { NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap';
import { LabelService } from '../../utilities/labels/label.service';
import { LabelledHostlessComponent } from '../../utilities/labels/labelled.directive';
import { LanguageSelectorComponent } from '../language-selector/language-selector.component';

@Component({
    selector: 'ev-internal-header',
    templateUrl: './internal-header.component.html',
    standalone: true,
    imports: [NgbDropdownModule, LanguageSelectorComponent],
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class InternalHeaderComponent extends LabelledHostlessComponent implements OnChanges {
    /**
     * The `color` property should be a string representing a color in hexadecimal format.
     *
     * @type {string}
     * @example
     * color: string = '#FFFFFF'; // White color
     */
    @Input() color?: string;

    /**
     * The `version` input property is required and should be provided in a specific format.
     * This property is used to set the version number of the application in the header component.
     *
     * @Input
     * @required
     * @type {string}
     *
     * @example
     * version: string = 'e-voting-1.0.0.0';
     */
    @Input({ required: true })
    version: string = '';

    /**
     * The `title` input property is required and should be provided in a specific format.
     * This property is used to set the translation key of the title of the application in the header component.
     *
     * @Input
     * @required
     * @type {string}
     *
     * @example
     * title: string = 'project.title.key';
     */
    @Input({ required: true })
    title: string = '';

    colorMode: string = 'dark';

    ngOnChanges(changes: SimpleChanges): void {
        if (this.color) {
            this.setTextColorWithBackgroundContrast();
        }
    }

    setTextColorWithBackgroundContrast() {
        if (this.color) {
            const r = Number.parseInt(this.color.substring(1, 3), 16);
            const g = Number.parseInt(this.color.substring(3, 5), 16);
            const b = Number.parseInt(this.color.substring(5, 7), 16);
            const yiq = (r * 299 + g * 587 + b * 114) / 1000;
            this.colorMode = yiq >= 128 ? 'light' : 'dark';
        } else {
            this.colorMode = 'dark';
        }
    }
}
