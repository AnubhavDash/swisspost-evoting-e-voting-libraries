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
import { Component, Input, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import {StatusType} from "../../types/status-type";

@Component({
  selector: 'ev-page-actions',
  standalone: true,
  imports: [CommonModule, TranslateModule],
  templateUrl: './page-actions.component.html',
})
export class PageActionsComponent {
  @Input() statusType = '';

  get isReady(): boolean {
    return this.statusType === StatusType.Ready;
  }

  get isInProgress(): boolean {
    return this.statusType === StatusType.InProgress;
  }

  get isComplete(): boolean {
    return this.statusType === StatusType.Complete;
  }

  get isError(): boolean {
    return this.statusType === StatusType.Error;
  }

}
