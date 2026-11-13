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
import { BallotBoxResults } from '../../types/ballot-box-results';
import {
    Candidate,
    ElectionInformation,
    Eligibility,
    List,
    VoteTexts,
    WriteInPosition,
} from '../../types/electoral-model';
import { TranslatableText } from '../../types/translatable-text';
import { ElectionTypeSummary } from '../../types/summary';

function text(value: string): TranslatableText {
    return { DE: value, FR: value, IT: value, RM: value };
}

function candidate(id: string, position: number): Candidate {
    return {
        candidateIdentification: id,
        familyName: `Family ${id}`,
        callName: `Call ${id}`,
        position,
        eligibility: Eligibility.EXPLICIT,
        displayCandidateLine1: text(`Candidate ${id}`),
        displayCandidateLine2: text(''),
    };
}

function list(id: string, order: number, candidateIds: string[]): List {
    return {
        listIdentification: id,
        listIndentureNumber: order.toString(),
        listDescription: text(`List ${id}`),
        listOrderOfPrecedence: order,
        candidatePositions: candidateIds.map((candidateIdentification, index) => ({
            candidateListIdentification: `${id}|${candidateIdentification}`,
            positionOnList: index + 1,
            candidateIdentification,
        })),
        displayListLine1: text(`List ${id}`),
    };
}

interface ElectionOptions {
    electionIdentification: string;
    typeOfElection: ElectionTypeSummary;
    writeInsAllowed: boolean;
    candidates: Candidate[];
    lists: List[];
    electionPosition?: number;
    candidateAccumulation?: number;
    minimalCandidateSelectionInList?: number;
    writeInPositions?: WriteInPosition[];
}

function electionInformation(options: ElectionOptions): ElectionInformation {
    return {
        election: {
            electionIdentification: options.electionIdentification,
            typeOfElection: options.typeOfElection,
            electionDescription: text(`Election ${options.electionIdentification}`),
            electionPosition: options.electionPosition ?? 1,
            numberOfMandates: 1,
            writeInsAllowed: options.writeInsAllowed,
            candidateAccumulation: options.candidateAccumulation ?? 1,
            minimalCandidateSelectionInList: options.minimalCandidateSelectionInList ?? 0,
        },
        candidates: options.candidates,
        lists: options.lists,
        emptyList: {
            listIdentification: `${options.electionIdentification}|empty`,
            listDescription: text('Empty list'),
            emptyPositions: [],
        },
        listUnions: [],
        writeInPositions: options.writeInPositions ?? [],
        implicitWriteInCandidates: null,
        abstentionPositions: null,
    };
}

function voteTexts(id: string): VoteTexts {
    return {
        voteIdentification: id,
        domainOfInfluence: 'CH',
        votePosition: 1,
        voteDescription: text(`Vote ${id}`),
        ballots: [],
        abstentionPositions: [],
    };
}

function ballotBoxResults(
    electionsInformation: ElectionInformation[],
    votes: VoteTexts[] = [],
    electionsResults: Record<string, number> = { 'election|candidate': 7 },
): BallotBoxResults {
    const writeInsResults: Record<string, string[]> = {};
    electionsInformation.forEach(electionInformation => {
        electionInformation.writeInPositions.forEach(writeInPosition => {
            const resultIdentification =
                electionInformation.election.electionIdentification +
                '|' +
                writeInPosition.writeInPositionIdentification;
            writeInsResults[resultIdentification] = ['Written candidate'];
        });
    });

    return {
        ballotBoxId: 'ballot-box-1',
        description: 'Ballot box',
        numberOfEligibleVoters: 100,
        numberOfVotes: 80,
        voteTexts: votes,
        votesResults: { 'vote-1|answer-1': 42 },
        electionTexts: [
            {
                electionGroupIdentification: 'group-1',
                domainOfInfluence: 'CH',
                electionGroupPosition: 1,
                electionsInformation,
            },
        ],
        electionsResults,
        writeInsResults,
    };
}

export const mockProportionalElectionWithLists: BallotBoxResults = ballotBoxResults([
    electionInformation({
        electionIdentification: 'proportional',
        typeOfElection: ElectionTypeSummary.Proportional,
        writeInsAllowed: false,
        candidates: [candidate('c1', 1), candidate('c2', 2)],
        lists: [list('l1', 1, ['c1']), list('l2', 2, ['c2'])],
    }),
]);

export const mockMajoritarianElectionWithListsAndWriteIns: BallotBoxResults = ballotBoxResults([
    electionInformation({
        electionIdentification: 'majoritarian',
        typeOfElection: ElectionTypeSummary.Majority,
        writeInsAllowed: true,
        candidates: [candidate('c-shared', 1), candidate('c3', 2)],
        lists: [list('l1', 1, ['c-shared', 'c3']), list('l2', 2, ['c-shared'])],
        writeInPositions: [
            {
                writeInPositionIdentification: 'write-in',
                position: 1,
                returnCodeWriteInDescription: text('Write-in candidate'),
            },
        ],
    }),
]);

export const mockMajoritarianElectionWithListsWithoutWriteIns: BallotBoxResults = ballotBoxResults([
    electionInformation({
        electionIdentification: 'majoritarian-without-write-ins',
        typeOfElection: ElectionTypeSummary.Majority,
        writeInsAllowed: false,
        candidates: [candidate('c1', 1), candidate('c2', 2)],
        lists: [list('l1', 1, ['c1', 'c2'])],
    }),
]);

export const mockElectionWithoutLists: BallotBoxResults = ballotBoxResults([
    electionInformation({
        electionIdentification: 'without-lists',
        typeOfElection: ElectionTypeSummary.Majority,
        writeInsAllowed: false,
        candidates: [candidate('c1', 1), candidate('c2', 2)],
        lists: [],
    }),
]);

export const mockProportionalElectionWithNoCandidateVotes: BallotBoxResults = ballotBoxResults(
    [
        electionInformation({
            electionIdentification: 'proportional-no-candidate-votes',
            typeOfElection: ElectionTypeSummary.Proportional,
            writeInsAllowed: false,
            candidates: [candidate('c1', 1), candidate('c2', 2)],
            lists: [list('l1', 1, ['c1', 'c2'])],
            minimalCandidateSelectionInList: 0,
        }),
    ],
    [],
    {
        'proportional-no-candidate-votes|c1': 0,
        'proportional-no-candidate-votes|c2': 0,
        'proportional-no-candidate-votes|l1': 12,
    },
);

export const mockProportionalElectionWithCandidateAccumulationThree: BallotBoxResults =
    ballotBoxResults(
        [
            electionInformation({
                electionIdentification: 'proportional-candidate-accumulation-three',
                typeOfElection: ElectionTypeSummary.Proportional,
                writeInsAllowed: false,
                candidates: [candidate('c1', 1)],
                lists: [list('l1', 1, ['c1'])],
                candidateAccumulation: 3,
            }),
        ],
        [],
        {
            'proportional-candidate-accumulation-three|c1': 3,
        },
    );

// A proportional and a majoritarian election with lists in the same ballot box to assert that the
// view is chosen per election, not per ballot box.
export const mockMixedElectionsBallotBox: BallotBoxResults = ballotBoxResults([
    electionInformation({
        electionIdentification: 'proportional',
        typeOfElection: ElectionTypeSummary.Proportional,
        electionPosition: 1,
        writeInsAllowed: false,
        candidates: [candidate('c1', 1)],
        lists: [list('l1', 1, ['c1'])],
    }),
    electionInformation({
        electionIdentification: 'majoritarian',
        typeOfElection: ElectionTypeSummary.Majority,
        electionPosition: 2,
        writeInsAllowed: true,
        candidates: [candidate('c2', 1)],
        lists: [list('l2', 1, ['c2'])],
    }),
]);

export const mockVoteBallotBox: BallotBoxResults = ballotBoxResults([], [voteTexts('vote-1')]);
