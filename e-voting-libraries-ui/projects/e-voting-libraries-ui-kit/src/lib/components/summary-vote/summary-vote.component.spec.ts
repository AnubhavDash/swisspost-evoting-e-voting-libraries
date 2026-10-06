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
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { TranslateService } from '@ngx-translate/core';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { mockSummary } from '../../utilities/testing/mock-summary';
import { SummaryAuthorizationsComponent } from '../summary-authorizations/summary-authorizations.component';

import { SummaryVoteComponent } from './summary-vote.component';

describe('SummaryVoteComponent', () => {
    let component: SummaryVoteComponent;
    let fixture: ComponentFixture<SummaryVoteComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [
                SummaryVoteComponent,
                MockPipe(LabelPipe),
                MockComponent(SummaryAuthorizationsComponent),
            ],
            providers: [MockProvider(TranslateService)],
        })
            .overrideProvider(LabelService, MockProvider(LabelService))
            .compileComponents();

        fixture = TestBed.createComponent(SummaryVoteComponent);
        component = fixture.componentInstance;

        component.vote = mockSummary.votes[0];
        component.headingLevel = 2;

        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
