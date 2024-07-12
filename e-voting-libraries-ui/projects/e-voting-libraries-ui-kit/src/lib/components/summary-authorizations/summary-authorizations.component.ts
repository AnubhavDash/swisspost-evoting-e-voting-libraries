import { CommonModule } from '@angular/common';
import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { Authorization } from '../../types/summary';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { LabelledHostlessComponent } from '../../utilities/labels/labelled.directive';
import labels from './summary-authorizations.labels.json';

@Component({
  selector: 'ev-summary-authorizations',
  standalone: true,
  imports: [
    CommonModule,
    LabelPipe,
  ],
  templateUrl: './summary-authorizations.component.html',
  providers: [LabelService]
})
export class SummaryAuthorizationsComponent extends LabelledHostlessComponent implements OnChanges {
  @Input({required: true}) authorizations!: Authorization[];
  override labels = labels;
  regularAuthorizations: Authorization[] = [];
  testAuthorizations: Authorization[] = [];

  ngOnChanges(changes: SimpleChanges) {
    if (changes['authorizations']) {
      this.updateAuthorizations();
    }
  }

  private updateAuthorizations() {
    this.regularAuthorizations.length = 0;
    this.testAuthorizations.length = 0;

    this.authorizations.forEach(authorization => {
      if (authorization.isTest) {
        this.testAuthorizations.push(authorization)
      } else {
        this.regularAuthorizations.push(authorization)
      }
    });
  }
}
