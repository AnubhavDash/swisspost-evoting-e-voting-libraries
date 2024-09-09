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
import {CommonModule} from '@angular/common';
import {Component} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {
	LanguageSelectorComponent,
	HeaderComponent,
	ProgressbarComponent,
	ScrollbarComponent,
	Summary,
	SummaryComponent
} from 'e-voting-libraries-ui-kit';
import summary from "./data/summary.json";
import {NgIf} from "@angular/common";
import {PageActionsComponent} from "../../../e-voting-libraries-ui-kit/src/lib/components/page-action/page-actions.component";
import {StatusType} from "../../../e-voting-libraries-ui-kit/src/lib/types/status-type";
import {TranslateModule} from "@ngx-translate/core";
import {AppModule} from "./app.module";

@Component({
	selector: 'ui-root',
	standalone: true,
	imports: [CommonModule, RouterOutlet, SummaryComponent, ScrollbarComponent, ProgressbarComponent, NgIf, PageActionsComponent, LanguageSelectorComponent, HeaderComponent, TranslateModule, AppModule],
	templateUrl: './app.component.html',
	styleUrl: './app.component.scss',
})
export class AppComponent {
	summary = summary as Summary;

	title: string = '';

	status: StatusType = StatusType.Ready;
	private statusIndex = 0;
	private statuses = [
		StatusType.Ready,
		StatusType.InProgress,
		StatusType.Complete,
		StatusType.Error,
	];

	ngOnInit() {
		setInterval(() => {
			this.statusIndex = (this.statusIndex + 1) % this.statuses.length;
			this.status = this.statuses[this.statusIndex];
		}, 1000);
	}

	action(){
	}
}
