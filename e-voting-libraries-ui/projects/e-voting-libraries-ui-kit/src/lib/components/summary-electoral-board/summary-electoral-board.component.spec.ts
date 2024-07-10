import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MockPipe, MockProvider } from 'ng-mocks';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { mockSummary } from '../../utilities/testing/mock-summary';

import { SummaryElectoralBoardComponent } from './summary-electoral-board.component';

describe('SummaryElectoralBoardComponent', () => {
  let component: SummaryElectoralBoardComponent;
  let fixture: ComponentFixture<SummaryElectoralBoardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SummaryElectoralBoardComponent, MockPipe(LabelPipe)]
    })
    .overrideProvider(LabelService, MockProvider(LabelService))
    .compileComponents();
    
    fixture = TestBed.createComponent(SummaryElectoralBoardComponent);
    component = fixture.componentInstance;

    component.summary = mockSummary;
    component.headingLevel = 2;

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
