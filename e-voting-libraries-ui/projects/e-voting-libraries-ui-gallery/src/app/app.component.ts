import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { SummaryElectionEventComponent, Summary } from 'e-voting-libraries-ui-kit';

@Component({
  selector: 'ui-root',
  standalone: true,
  imports: [RouterOutlet, SummaryElectionEventComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent {
  summary: Summary = {
    contestId: '123',
    contestDescription: {
      'en': 'Contest Description',
    },
    electionEventSeed: '456',
    contestDate: '10/12/2024',
    evotingFromDate: '10/12/2024',
    evotingToDate: '10/12/2024',
    gracePeriod: 1,
    voterTotal: 100,
    extendedAuthenticationType: []
  };
}
