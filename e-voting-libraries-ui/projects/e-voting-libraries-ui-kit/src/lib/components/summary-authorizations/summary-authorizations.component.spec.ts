import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MockPipe, MockProvider } from 'ng-mocks';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';

import { SummaryAuthorizationsComponent } from './summary-authorizations.component';

describe('SummaryAuthorizationsComponent', () => {
  let component: SummaryAuthorizationsComponent;
  let fixture: ComponentFixture<SummaryAuthorizationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SummaryAuthorizationsComponent, MockPipe(LabelPipe)]
    })
    .overrideProvider(LabelService, MockProvider(LabelService))
    .compileComponents();
    
    fixture = TestBed.createComponent(SummaryAuthorizationsComponent);
    component = fixture.componentInstance;

    component.authorizations = [];
    
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
