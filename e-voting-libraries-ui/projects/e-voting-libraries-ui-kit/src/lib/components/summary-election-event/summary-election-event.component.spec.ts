/*
 * (c) Copyright 2024 Swiss Post Ltd.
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
import { MockPipe, MockProvider } from 'ng-mocks';
import { ElectoralBoard, ExtendedAuthenticationFactor } from '../../types/summary';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { mockSummary } from '../../utilities/testing/mock-summary';

import { SummaryElectionEventComponent } from './summary-election-event.component';

describe('SummaryElectionEventComponent', () => {
  let component: SummaryElectionEventComponent;
  let fixture: ComponentFixture<SummaryElectionEventComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SummaryElectionEventComponent, MockPipe(LabelPipe)]
    })
    .overrideProvider(LabelService, MockProvider(LabelService))
    .compileComponents();
    
    fixture = TestBed.createComponent(SummaryElectionEventComponent);
    component = fixture.componentInstance;

    component.summary = mockSummary;
    component.headingLevel = 2;

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
