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
import { MockProvider } from 'ng-mocks';
import { TranslateService } from '@ngx-translate/core';
import { LabelService } from '../../utilities/labels/label.service';
import { SummaryElectionComponent } from './summary-election.component';
import { mockSummary } from '../../utilities/testing/mock-summary';

describe('SummaryElectionComponent', () => {
    let component: SummaryElectionComponent;
    let fixture: ComponentFixture<SummaryElectionComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [SummaryElectionComponent],
            providers: [MockProvider(TranslateService)],
        })
            .overrideProvider(LabelService, MockProvider(LabelService))
            .compileComponents();

        fixture = TestBed.createComponent(SummaryElectionComponent);
        component = fixture.componentInstance;
        component.electionGroup = mockSummary.electionGroups[0] as any;
        component.election = mockSummary.electionGroups[0].elections[0] as any;
        component.headingLevel = 2 as any;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
