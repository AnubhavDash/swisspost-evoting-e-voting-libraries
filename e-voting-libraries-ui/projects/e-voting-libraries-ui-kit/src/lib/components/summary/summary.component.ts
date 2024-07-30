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
import {Component, Input, OnChanges, SimpleChanges} from '@angular/core';
import {HeadingLevel} from '../../types/heading-level';
import {ElectionGroup, Summary, Vote} from '../../types/summary';
import {SummaryAuthorizationsComponent} from '../summary-authorizations/summary-authorizations.component';
import {SummaryElectionEventComponent} from '../summary-election-event/summary-election-event.component';
import {SummaryElectionGroupComponent} from '../summary-election-group/summary-election-group.component';
import {SummaryElectoralBoardComponent} from '../summary-electoral-board/summary-electoral-board.component';
import {SummaryVoteComponent} from '../summary-vote/summary-vote.component';

@Component({
	selector: 'ev-summary',
	standalone: true,
	imports: [
		CommonModule,
		SummaryElectionEventComponent,
		SummaryElectoralBoardComponent,
		SummaryVoteComponent,
		SummaryElectionGroupComponent,
		SummaryAuthorizationsComponent,
	],
	templateUrl: './summary.component.html'
})
export class SummaryComponent implements OnChanges {
	@Input({required: true}) summary!: Summary;
	@Input({required: true}) headingLevel!: Omit<HeadingLevel, 1>;
	contests: (Vote | ElectionGroup)[] = [];

	ngOnChanges(changes: SimpleChanges) {
		if (changes['summary']) {
			this.updateContestList();
		}
	}

	updateContestList() {
		const allContests: (Vote | ElectionGroup)[] = [
			...this.summary.votes,
			...this.summary.electionGroups,
		];

		this.contests = allContests.sort((a, b) => this.getPosition(a) - this.getPosition(b));
	}

	isVote(contest: Vote | ElectionGroup): contest is Vote {
		return 'votePosition' in contest;
	}

	isElectionGroup(contest: Vote | ElectionGroup): contest is ElectionGroup {
		return 'electionGroupPosition' in contest;
	}

	private getPosition(contest: Vote | ElectionGroup) {
		return this.isVote(contest) ? contest.votePosition : contest.electionGroupPosition;
	}
}
