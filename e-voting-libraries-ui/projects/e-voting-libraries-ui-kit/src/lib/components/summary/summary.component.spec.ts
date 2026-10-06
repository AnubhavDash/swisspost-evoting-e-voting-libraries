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
import { MockComponent, MockProvider } from 'ng-mocks';
import { TranslateService } from '@ngx-translate/core';
import { LabelService } from '../../utilities/labels/label.service';
import { SummaryAuthorizationsComponent } from '../summary-authorizations/summary-authorizations.component';
import { SummaryElectionEventComponent } from '../summary-election-event/summary-election-event.component';
import { SummaryElectionComponent } from '../summary-election/summary-election.component';
import { SummaryElectoralBoardComponent } from '../summary-electoral-board/summary-electoral-board.component';
import { SummaryVoteComponent } from '../summary-vote/summary-vote.component';
import { SummaryComponent } from './summary.component';
import { Summary } from '../../types/summary';
import { mockSummary } from '../../utilities/testing/mock-summary';
import { SummaryPresentationGroupComponent } from '../summary-presentation-group/summary-presentation-group.component';

describe('SummaryComponent', () => {
    let component: SummaryComponent;
    let fixture: ComponentFixture<SummaryComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [SummaryComponent],
            providers: [MockProvider(TranslateService)],
        })
            .overrideProvider(LabelService, MockProvider(LabelService))
            .overrideComponent(SummaryComponent, {
                remove: {
                    imports: [
                        SummaryElectionEventComponent,
                        SummaryElectoralBoardComponent,
                        SummaryVoteComponent,
                        SummaryElectionComponent,
                        SummaryAuthorizationsComponent,
                        SummaryPresentationGroupComponent,
                    ],
                },
                add: {
                    imports: [
                        MockComponent(SummaryElectionEventComponent),
                        MockComponent(SummaryElectoralBoardComponent),
                        MockComponent(SummaryVoteComponent),
                        MockComponent(SummaryElectionComponent),
                        MockComponent(SummaryAuthorizationsComponent),
                        MockComponent(SummaryPresentationGroupComponent),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(SummaryComponent);
        component = fixture.componentInstance;
        component.summary = mockSummary as Summary;
        component.headingLevel = 2 as any;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
