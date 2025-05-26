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
import {getCandidateResult, getCandidateText} from "../results-helpers";
import {SortByPipe} from "../../../pipes/sort-by/sort-by.pipe";
import {TranslateTextPipe} from "../../../pipes/translate-text/translate-text.pipe";
import {ResultsElectionWriteInsComponent} from "../results-election-write-ins/results-election-write-ins.component";
import {LabelPipe} from "../../../utilities/labels/label.pipe";
import {LabelledComponent} from "../../../utilities/labels/labelled.directive";
import {LabelService} from "../../../utilities/labels/label.service";

import labels from './results-election.labels.json';

@Component({
	selector: 'ev-results-election',
	templateUrl: './results-election.component.html',
	imports: [
		SortByPipe,
		TranslateTextPipe,
		LabelPipe,
		ResultsElectionWriteInsComponent
	],
	standalone: true,
	providers: [LabelService]
})
export class ResultsElectionComponent extends LabelledComponent {
	@Input({required: true}) electionInformation!: ElectionInformation;
	@Input({required: true}) electionsResults!: Record<string, number>;
	@Input({required: false}) writeInResults: Record<string, string[]> | undefined;
	@Input({required: false}) forceExpanded = false;
	override labels = labels;
	protected readonly getCandidateName = getCandidateText;
	protected readonly getCandidateResult = getCandidateResult;

	isShownWriteInPositionValues: boolean = false;

	get aggregatedWriteInResults() {
		let writeInResult = 0;
		const writeInValues: string[] = [];
		this.electionInformation.writeInPositions.forEach(writeInPosition => {
			const writeInIdentification = this.electionInformation.election.electionIdentification + '|' + writeInPosition.writeInPositionIdentification;
			if (this.writeInResults && this.writeInResults[writeInIdentification]) {
				writeInResult += this.writeInResults[writeInIdentification].length;
				writeInValues.push(...this.writeInResults[writeInIdentification]);
			}
		})
		return {result: writeInResult, values: writeInValues.sort((a, b) => a.localeCompare(b))};
	}

	toggleWriteInsValues() {
		this.isShownWriteInPositionValues = !this.isShownWriteInPositionValues;
	}
}
