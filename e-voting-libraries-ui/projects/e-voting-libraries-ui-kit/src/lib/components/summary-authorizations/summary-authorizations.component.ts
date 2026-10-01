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
import { CommonModule } from '@angular/common';
import { Component, Input, OnChanges, SimpleChanges, ChangeDetectionStrategy } from '@angular/core';
import { AuthorizationSummary } from '../../types/summary';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { LabelledHostlessComponent } from '../../utilities/labels/labelled.directive';
import labels from './summary-authorizations.labels.json';
import { HeadingLevel } from '../../types/heading-level';

@Component({
    selector: 'ev-summary-authorizations',
    standalone: true,
    imports: [CommonModule, LabelPipe],
    templateUrl: './summary-authorizations.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class SummaryAuthorizationsComponent extends LabelledHostlessComponent implements OnChanges {
    @Input({ required: true }) authorizations!: AuthorizationSummary[];
    @Input({ required: true }) headingLevel!: Omit<HeadingLevel, 1>;
    override labels = labels;
    regularAuthorizations: AuthorizationSummary[] = [];
    testAuthorizations: AuthorizationSummary[] = [];

    ngOnChanges(changes: SimpleChanges) {
        if (changes['authorizations']) {
            this.updateAuthorizations();
        }
    }

    private sortByName(a: AuthorizationSummary, b: AuthorizationSummary): number {
        return a.authorizationName.localeCompare(b.authorizationName);
    }

    private updateAuthorizations() {
        this.regularAuthorizations.length = 0;
        this.testAuthorizations.length = 0;

        this.authorizations.forEach(authorization => {
            if (authorization.isTest) {
                this.testAuthorizations.push(authorization);
            } else {
                this.regularAuthorizations.push(authorization);
            }
        });
        this.testAuthorizations.sort(this.sortByName);
        this.regularAuthorizations.sort(this.sortByName);
    }
}
