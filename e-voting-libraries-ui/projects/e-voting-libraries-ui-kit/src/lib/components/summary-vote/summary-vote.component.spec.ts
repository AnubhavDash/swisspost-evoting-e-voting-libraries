import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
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
      ]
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
