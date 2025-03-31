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
import {getCandidateResult, getCandidateText, getWriteInPositionResult, getWriteInPositionText} from "../results-helpers";
import {SortByPipe} from "../../../pipes/sort-by/sort-by.pipe";
import {TranslateTextPipe} from "../../../pipes/translate-text/translate-text.pipe";
import {TranslateModule} from "@ngx-translate/core";
import {ResultsElectionWriteInsComponent} from "../results-election-write-ins/results-election-write-ins.component";

@Component({
	selector: 'ev-results-election',
	templateUrl: './results-election.component.html',
	imports: [
		SortByPipe,
		TranslateTextPipe,
		TranslateModule,
		ResultsElectionWriteInsComponent
	],
	standalone: true
})
export class ResultsElectionComponent {
	@Input({required: true}) electionInformation!: ElectionInformation;
	@Input({required: true}) electionsResults!: Record<string, number>;
	@Input({required: false}) writeInResults: Record<string, string[]> | undefined;

	protected readonly getCandidateName = getCandidateText;
	protected readonly getCandidateResult = getCandidateResult;
	protected readonly getWriteInText = getWriteInPositionText;
	protected readonly getWriteInPositionResult = getWriteInPositionResult;

	selectedWriteInPositionIdentification: string = '';

	toggleWriteInsValues(writeInPositionIdentification: string) {
		if (this.selectedWriteInPositionIdentification === writeInPositionIdentification) {
			this.selectedWriteInPositionIdentification = '';
			return;
		}
		this.selectedWriteInPositionIdentification = writeInPositionIdentification;
	}

	isSelectedWriteInValues(writeInPositionIdentification: string) {
		return this.selectedWriteInPositionIdentification === writeInPositionIdentification;
	}

	isShownWriteInValues() {
		return this.selectedWriteInPositionIdentification.length > 0;
	}
}
