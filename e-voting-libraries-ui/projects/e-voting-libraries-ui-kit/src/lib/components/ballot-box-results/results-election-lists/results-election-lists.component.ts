/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
import {Component, Input} from '@angular/core';
import {ElectionInformation} from "../../../types/electoral-model";
import {
	getCandidateResult,
	getCandidateText,
	getListCandidateVotesResult,
	getListAdditionalVotesResult,
	getListPartyVotesResult
} from "../results-helpers";
import {ResultsNumberComponent} from "../results-number/results-number.component";
import {TranslateTextPipe} from "../../../pipes/translate-text/translate-text.pipe";
import {TranslateModule} from "@ngx-translate/core";
import {SortByPipe} from "../../../pipes/sort-by/sort-by.pipe";
import {CommonModule} from "@angular/common";
import {NgbCollapseModule} from "@ng-bootstrap/ng-bootstrap";

@Component({
	selector: 'ev-results-election-list',
	templateUrl: './results-election-lists.component.html',
	imports: [
		CommonModule,
		NgbCollapseModule,
		TranslateModule,
		ResultsNumberComponent,
		TranslateTextPipe,
		SortByPipe,
	],
	standalone: true
})
export class ResultsElectionListsComponent {
	@Input({required: true}) electionInformation!: ElectionInformation;
	@Input({required: true}) electionsResults!: Record<string, number>;

	collapsedStates: boolean[] = [];

	protected readonly getCandidateName = getCandidateText;
	protected readonly getCandidateResult = getCandidateResult;
	protected readonly getListPartyVotesResult = getListPartyVotesResult;
	protected readonly getListCandidatesResult = getListCandidateVotesResult;
	protected readonly getListAdditionalVotesResult = getListAdditionalVotesResult;

	toggleCollapse(index: number) {
		this.collapsedStates[index] = !this.collapsedStates[index];
	}
}
