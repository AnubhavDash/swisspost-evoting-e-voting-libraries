import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MockComponent } from 'ng-mocks';
import { SummaryElectionEventComponent } from '../summary-election-event/summary-election-event.component';
import { SummaryElectionGroupComponent } from '../summary-election-group/summary-election-group.component';
import { SummaryElectoralBoardComponent } from '../summary-electoral-board/summary-electoral-board.component';
import { SummaryVoteComponent } from '../summary-vote/summary-vote.component';

import { SummaryComponent } from './summary.component';

describe('SummaryComponent', () => {
  let component: SummaryComponent;
  let fixture: ComponentFixture<SummaryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        SummaryComponent,
        MockComponent(SummaryElectionEventComponent),
        MockComponent(SummaryElectoralBoardComponent),
        MockComponent(SummaryVoteComponent),
        MockComponent(SummaryElectionGroupComponent),
      ]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(SummaryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
