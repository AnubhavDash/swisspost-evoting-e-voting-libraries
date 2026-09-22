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

import { AbstentionPosition } from './presentation-groups';

export interface VoterAnswers {
    presentationGroupAnswers: PresentationGroupAnswers[];
}

export interface PresentationGroupAnswers {
    presentationGroupIdentification: string;
    position: number;
    abstention: boolean;
    voteAnswers?: VoteAnswers[];
    electionAnswers?: ElectionAnswers[];
}

export interface VoteAnswers {
    voteIdentification: string;
    votePosition: number;
    chosenAnswers: ChosenAnswer[];
    abstentionPositions?: AbstentionPosition[];
}

export interface ChosenAnswer {
    ballotIdentification: string;
    questionIdentification: string;
    answerIdentification: string;
}

export interface ElectionAnswers {
    electionGroupIdentification: string;
    electionGroupPosition: number;
    electionsInformation: ElectionInformationAnswers[];
}

export interface ElectionInformationAnswers {
    electionIdentification: string;
    chosenCandidates: ChosenCandidate[];
    chosenList?: ChosenList;
    emptyListIds: EmptyListIds;
    chosenWriteIns?: ChosenWriteIn[];
    abstentionPositions?: AbstentionPosition[];
}

export interface ChosenCandidate {
    candidateIdentification: string | null;
    candidateListIdentification?: string | null;
}

export interface ChosenList {
    listIdentification: string;
}

export interface EmptyListIds {
    listIdentification: string;
    emptyPositionIds: EmptyPositionId[];
}

export interface EmptyPositionId {
    emptyPositionIdentification: string;
}

export interface ChosenWriteIn {
    writeInPositionIdentification: string;
    writeIn: string | null;
}
