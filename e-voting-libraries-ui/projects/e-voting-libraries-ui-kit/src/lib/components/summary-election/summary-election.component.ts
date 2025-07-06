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
import {CommonModule} from '@angular/common';
import {Component, Input, OnChanges, SimpleChanges} from '@angular/core';
import {DescriptionSummary, ElectionGroupSummary, ElectionSummary, ElectionTypeSummary, PrimarySecondaryTypeSummary} from '../../types/summary';
import {HeadingLevel} from '../../types/heading-level';
import {LabelPipe} from '../../utilities/labels/label.pipe';
import {LabelService} from '../../utilities/labels/label.service';
import {SummaryAuthorizationsLiteComponent} from '../summary-authorizations-lite/summary-authorizations-lite.component';
import labels from './summary-election.labels.json';
import {OFFICIAL_LANGUAGES} from "../../constants/official-languages";

@Component({
	selector: 'ev-summary-election',
	standalone: true,
	templateUrl: './summary-election.component.html',
	imports: [CommonModule, LabelPipe, SummaryAuthorizationsLiteComponent],
	providers: [LabelService],
})
export class SummaryElectionComponent implements OnChanges {
	@Input({required: true}) electionGroup!: ElectionGroupSummary;
	@Input({required: true}) election!: ElectionSummary;
	@Input({required: true}) headingLevel!: Omit<HeadingLevel, 1>;
	readonly OFFICIAL_LANGUAGES = OFFICIAL_LANGUAGES;
	readonly ElectionType = ElectionTypeSummary;
	readonly PrimarySecondaryType = PrimarySecondaryTypeSummary;
	descriptionByLanguage = new Map<DescriptionSummary['language'], DescriptionSummary>;
	numberOfCandidates!: number;
	numberOfNonEmptyLists!: number;
	numberOfUnionLists!: number;


	constructor(
		private readonly labelService: LabelService,
	) {
		this.labelService.register(labels);
	}

	ngOnChanges(changes: SimpleChanges) {
		if ('election' in changes && this.election) {
			this.descriptionByLanguage.clear();
			this.election.electionDescription.forEach(description => {
				this.descriptionByLanguage.set(description.language, description);
			});
			this.numberOfCandidates = this.election.candidates.length;
			this.numberOfNonEmptyLists = this.election.lists.length;
			this.numberOfUnionLists = this.election.listUnions.length;
		}
	}



}
