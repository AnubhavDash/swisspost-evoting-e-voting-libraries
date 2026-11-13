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
import { EventEmitter } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TranslateService } from '@ngx-translate/core';
import { MockComponent, MockProvider, ngMocks } from 'ng-mocks';
import { LabelService } from '../../../utilities/labels/label.service';
import {
    mockElectionWithoutLists,
    mockMajoritarianElectionWithListsAndWriteIns,
    mockMajoritarianElectionWithListsWithoutWriteIns,
    mockMixedElectionsBallotBox,
    mockProportionalElectionWithCandidateAccumulationThree,
    mockProportionalElectionWithLists,
    mockProportionalElectionWithNoCandidateVotes,
    mockVoteBallotBox,
} from '../../../utilities/testing/mock-ballot-box-results';
import { ResultsElectionListsComponent } from '../results-election-lists/results-election-lists.component';
import { ResultsElectionComponent } from '../results-election/results-election.component';
import { ResultsVoteComponent } from '../results-vote/results-vote.component';
import { getListCandidateVotesResult, getListPartyVotesResult } from '../results-helpers';
import { ResultsComponent } from './results.component';

describe('ResultsComponent', () => {
    let component: ResultsComponent;
    let fixture: ComponentFixture<ResultsComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ResultsComponent],
            providers: [
                MockProvider(TranslateService, {
                    onLangChange: new EventEmitter(),
                    getCurrentLang: () => 'de',
                }),
            ],
        })
            .overrideProvider(LabelService, MockProvider(LabelService))
            .overrideComponent(ResultsComponent, {
                remove: {
                    imports: [
                        ResultsVoteComponent,
                        ResultsElectionListsComponent,
                        ResultsElectionComponent,
                    ],
                },
                add: {
                    imports: [
                        MockComponent(ResultsVoteComponent),
                        MockComponent(ResultsElectionListsComponent),
                        MockComponent(ResultsElectionComponent),
                    ],
                },
            })
            .compileComponents();

        fixture = TestBed.createComponent(ResultsComponent);
        component = fixture.componentInstance;
        // Expand the accordion so the election bodies, and therefore the result views, are rendered.
        component.forceExpanded = true;
    });

    it('should create', () => {
        component.ballotBoxResults = mockProportionalElectionWithLists;
        fixture.detectChanges();

        expect(component).toBeTruthy();
    });

    it('should show the list view for a proportional election with lists', () => {
        component.ballotBoxResults = mockProportionalElectionWithLists;
        fixture.detectChanges();

        expect(fixture.nativeElement.querySelector('ev-results-election-list')).not.toBeNull();
        expect(fixture.nativeElement.querySelector('ev-results-election')).toBeNull();
    });

    it('should show the candidate view for a majoritarian election with lists and shared candidates', () => {
        component.ballotBoxResults = mockMajoritarianElectionWithListsAndWriteIns;
        fixture.detectChanges();

        expect(fixture.nativeElement.querySelector('ev-results-election')).not.toBeNull();
        expect(fixture.nativeElement.querySelector('ev-results-election-list')).toBeNull();
    });

    it('should show the candidate view for a majoritarian election with lists and no write-ins', () => {
        component.ballotBoxResults = mockMajoritarianElectionWithListsWithoutWriteIns;
        fixture.detectChanges();

        expect(fixture.nativeElement.querySelector('ev-results-election')).not.toBeNull();
        expect(fixture.nativeElement.querySelector('ev-results-election-list')).toBeNull();
        expect(
            mockMajoritarianElectionWithListsWithoutWriteIns.electionTexts[0]
                .electionsInformation[0].writeInPositions,
        ).toHaveLength(0);
    });

    it('should show the candidate view for an election without lists', () => {
        component.ballotBoxResults = mockElectionWithoutLists;
        fixture.detectChanges();

        expect(fixture.nativeElement.querySelector('ev-results-election')).not.toBeNull();
        expect(fixture.nativeElement.querySelector('ev-results-election-list')).toBeNull();
    });

    it('should show the vote view for vote texts', () => {
        component.ballotBoxResults = mockVoteBallotBox;
        fixture.detectChanges();

        expect(fixture.nativeElement.querySelector('ev-results-vote')).not.toBeNull();

        const voteView = ngMocks.findInstance(ResultsVoteComponent);
        expect(voteView.voteTexts).toBe(mockVoteBallotBox.voteTexts[0]);
        expect(voteView.votesResults).toBe(mockVoteBallotBox.votesResults);
    });

    it('should pass the election results and write-ins to the candidate view', () => {
        component.ballotBoxResults = mockMajoritarianElectionWithListsAndWriteIns;
        fixture.detectChanges();

        const candidateView = ngMocks.findInstance(ResultsElectionComponent);
        expect(candidateView.electionInformation).toBe(
            mockMajoritarianElectionWithListsAndWriteIns.electionTexts[0].electionsInformation[0],
        );
        expect(candidateView.electionsResults).toBe(
            mockMajoritarianElectionWithListsAndWriteIns.electionsResults,
        );
        expect(candidateView.writeInResults).toBe(
            mockMajoritarianElectionWithListsAndWriteIns.writeInsResults,
        );
        expect(candidateView.forceExpanded).toBe(true);
    });

    it('should retain the list vote when no candidate votes were cast', () => {
        const [electionInformation] =
            mockProportionalElectionWithNoCandidateVotes.electionTexts[0].electionsInformation;
        const [list] = electionInformation.lists;
        const electionIdentification = electionInformation.election.electionIdentification;

        expect(electionInformation.election.minimalCandidateSelectionInList).toBe(0);
        expect(
            getListCandidateVotesResult(
                electionIdentification,
                list,
                mockProportionalElectionWithNoCandidateVotes.electionsResults,
            ),
        ).toBe(0);
        expect(
            getListPartyVotesResult(
                electionIdentification,
                list,
                mockProportionalElectionWithNoCandidateVotes.electionsResults,
            ),
        ).toBe(12);
    });

    it('should support candidate accumulation of three in proportional elections', () => {
        const [electionInformation] =
            mockProportionalElectionWithCandidateAccumulationThree.electionTexts[0]
                .electionsInformation;

        expect(electionInformation.election.candidateAccumulation).toBe(3);
    });

    it('should choose the view per election in a mixed ballot box', () => {
        component.ballotBoxResults = mockMixedElectionsBallotBox;
        fixture.detectChanges();

        expect(fixture.nativeElement.querySelector('ev-results-election-list')).not.toBeNull();
        expect(fixture.nativeElement.querySelector('ev-results-election')).not.toBeNull();
    });
});
