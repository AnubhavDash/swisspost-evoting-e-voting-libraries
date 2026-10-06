/*
 * (c) Copyright 2026 Swiss Post Ltd.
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

import { Component, Input, OnChanges, SimpleChanges, ChangeDetectionStrategy } from '@angular/core';
import { HeadingLevel } from '../../types/heading-level';
import { ElectionGroupSummary, Summary, VoteSummary } from '../../types/summary';
import { SummaryAuthorizationsComponent } from '../summary-authorizations/summary-authorizations.component';
import { SummaryElectionEventComponent } from '../summary-election-event/summary-election-event.component';
import { SummaryElectoralBoardComponent } from '../summary-electoral-board/summary-electoral-board.component';
import { SummaryPresentationGroupComponent } from '../summary-presentation-group/summary-presentation-group.component';
import { SortByPipe } from '../../pipes/sort-by/sort-by.pipe';

@Component({
    selector: 'ev-summary',
    standalone: true,
    imports: [
        SummaryElectionEventComponent,
        SummaryElectoralBoardComponent,
        SummaryAuthorizationsComponent,
        SummaryPresentationGroupComponent,
        SortByPipe,
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './summary.component.html',
})
export class SummaryComponent implements OnChanges {
    @Input({ required: true }) summary!: Summary;
    @Input({ required: true }) headingLevel!: Omit<HeadingLevel, 1>;
    contestMap: Record<string, (VoteSummary | ElectionGroupSummary)[]> = {};

    ngOnChanges(changes: SimpleChanges) {
        if (changes['summary']) {
            this.updateContestMap();
        }
    }

    updateContestMap() {
        const contestsByPresentationGroup: Record<string, (VoteSummary | ElectionGroupSummary)[]> =
            {};

        this.summary.presentationGroups.forEach(presentationGroup => {
            const allContests: (VoteSummary | ElectionGroupSummary)[] = [];
            presentationGroup.voteIdentifications.forEach(voteIdentification => {
                const vote: VoteSummary | undefined = this.summary.votes.find(
                    vote => vote.voteIdentification === voteIdentification,
                );
                if (vote) {
                    allContests.push(vote);
                }
            });
            presentationGroup.electionGroupIdentifications.forEach(electionGroupIdentification => {
                const electionGroup: ElectionGroupSummary | undefined =
                    this.summary.electionGroups.find(
                        electionGroup =>
                            electionGroup.electionGroupIdentification ===
                            electionGroupIdentification,
                    );
                if (electionGroup) {
                    allContests.push(electionGroup);
                }
            });
            contestsByPresentationGroup[presentationGroup.presentationGroupIdentification] =
                allContests;
        });

        this.contestMap = contestsByPresentationGroup;
    }
}
