import { CommonModule } from '@angular/common';
import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { MarkdownPipe, provideMarkdown } from 'ngx-markdown';
import { OFFICIAL_LANGUAGES } from '../../constants/official-languages';
import { HeadingLevel } from '../../types/heading-level';
import { Question, Vote } from '../../types/summary';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { LabelledComponent } from '../../utilities/labels/labelled.directive';
import { SummaryAuthorizationsComponent } from '../summary-authorizations/summary-authorizations.component';
import labels from './summary-vote.labels.json';

@Component({
  selector: 'ev-summary-vote',
  standalone: true,
  imports: [
    CommonModule,
    SummaryAuthorizationsComponent,
    LabelPipe,
    MarkdownPipe,
  ],
  templateUrl: './summary-vote.component.html',
  providers: [
    LabelService,
    provideMarkdown(),
  ]
})
export class SummaryVoteComponent extends LabelledComponent implements OnChanges {
  @Input({ required: true }) vote!: Vote;
  @Input({ required: true }) headingLevel!: Omit<HeadingLevel, 1>;
  readonly OFFICIAL_LANGUAGES = OFFICIAL_LANGUAGES;
  override labels = labels;
  questions: Question[] = [];

  ngOnChanges(changes: SimpleChanges) {
    if (changes['vote']) {
      this.updateQuestions();
    }
  }

  private updateQuestions() {
    this.questions = this.vote.ballots.flatMap(
        (ballot) => ballot.questions,
    );
  }
}
