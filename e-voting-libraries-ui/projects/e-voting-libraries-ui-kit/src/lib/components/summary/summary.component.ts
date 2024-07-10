import { CommonModule } from '@angular/common';
import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { HeadingLevel } from '../../types/heading-level';
import { ElectionGroup, Summary, Vote } from '../../types/summary';
import { SummaryElectionEventComponent } from '../summary-election-event/summary-election-event.component';
import { SummaryElectionGroupComponent } from '../summary-election-group/summary-election-group.component';
import { SummaryElectoralBoardComponent } from '../summary-electoral-board/summary-electoral-board.component';
import { SummaryVoteComponent } from '../summary-vote/summary-vote.component';

@Component({
  selector: 'ev-summary',
  standalone: true,
  imports: [
    CommonModule,
    SummaryElectionEventComponent,
    SummaryElectoralBoardComponent,
    SummaryVoteComponent,
    SummaryElectionGroupComponent,
  ],
  templateUrl: './summary.component.html'
})
export class SummaryComponent implements OnChanges {
  @Input({ required: true }) summary!: Summary;
  @Input({ required: true }) headingLevel!: Omit<HeadingLevel, 1>;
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
