import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { HeadingLevel } from '../../types/heading-level';
import { Summary } from '../../types/summary';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { LabelledComponent } from '../../utilities/labels/labelled.directive';
import labels from './summary-electoral-board.labels.json';

@Component({
  selector: 'ev-summary-electoral-board',
  standalone: true,
  imports: [
    CommonModule,
    LabelPipe,
  ],
  templateUrl: './summary-electoral-board.component.html',
  providers: [LabelService]
})
export class SummaryElectoralBoardComponent extends LabelledComponent {
  @Input({ required: true }) summary!: Summary;
  @Input({ required: true }) headingLevel!: Omit<HeadingLevel, 1>;
  override labels = labels;
}
