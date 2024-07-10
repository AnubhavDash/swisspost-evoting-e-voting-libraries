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
import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { ElectionGroup, ElectionType, PrimarySecondaryType } from '../../types/summary';
import { HeadingLevel } from '../../types/heading-level';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { HostlessComponent } from '../../utilities/hostless/hostless.directive';
import { SummaryAuthorizationsComponent } from '../summary-authorizations/summary-authorizations.component';
import labels from './summary-election-group.labels.json';

@Component({
  selector: 'ev-summary-election-group',
  standalone: true,
  templateUrl: './summary-election-group.component.html',
  imports: [CommonModule, LabelPipe, SummaryAuthorizationsComponent],
  providers: [LabelService],
})
export class SummaryElectionGroupComponent extends HostlessComponent {
  @Input({ required: true }) electionGroup!: ElectionGroup;
  @Input({ required: true }) headingLevel!: Omit<HeadingLevel, 1>;
  readonly ElectionType = ElectionType;
  readonly PrimarySecondaryType = PrimarySecondaryType;

  constructor(
      private readonly labelService: LabelService,
  ) {
    super();
    this.labelService.register(labels);
  }
}
