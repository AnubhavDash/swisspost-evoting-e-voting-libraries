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

import { MultiLanguage } from './multi-language';

/**
 * Election Event Summary
 */
export interface Summary {
    contestIdentification: string;
    contestDescription: MultiLanguage<string>;
    contestDate: number;
    electionEventSeed: string;
    evotingFromDate: number;
    evotingToDate: number;
    gracePeriod: number;
    voterTotal: number;
    extendedAuthenticationFactorType: ExtendedAuthenticationFactorTypeSummary;
    electoralBoard: ElectoralBoardSummary;
    electionGroups: ElectionGroupSummary[];
    votes: VoteSummary[];
    presentationGroups: PresentationGroupSummary[];
    authorizations: AuthorizationSummary[];
}

export enum ExtendedAuthenticationFactorTypeSummary {
    BirthDate = 'birthDate',
    BirthYear = 'birthYear',
    EGovToken = 'eGovToken',
}

export interface ElectoralBoardSummary {
    electoralBoardIdentification: string;
    electoralBoardName: string;
    electoralBoardDescription: string;
    electoralBoardMembers?: string[];
}

export interface PresentationGroupSummary {
    presentationGroupIdentification: string;
    presentationGroupPosition: number;
    presentationGroupDescription: MultiLanguage<string>;
    abstentionAllowed: boolean;
    voteIdentifications: string[];
    electionGroupIdentifications: string[];
}

/**
 * Vote Summary
 */
export interface VoteSummary {
    voteIdentification: string;
    votePosition: number;
    voteDescription: MultiLanguage<string>;
    authorizations: AuthorizationSummary[];
    ballots: BallotSummary[];
}

export interface BallotSummary {
    ballotPosition: number;
    questions: QuestionSummary[];
}

export interface QuestionSummary {
    questionPosition: number;
    questionNumber: string;
    questionInfo: MultiLanguage<string>;
    answers: AnswerSummary[];
}

export interface AnswerSummary {
    answerPosition: number;
    answerInfo: MultiLanguage<string>;
}

/**
 * Election Group Summary
 */
export interface ElectionGroupSummary {
    electionGroupIdentification: string;
    electionGroupPosition: number;
    elections: ElectionSummary[];
    authorizations: AuthorizationSummary[];
}

export interface ElectionSummary {
    electionIdentification: string;
    electionPosition: number;
    electionDescription: MultiLanguage<string>;
    electionType: ElectionTypeSummary;
    primarySecondaryType: PrimarySecondaryTypeSummary;
    numberOfMandates: number;
    writeInsAllowed: boolean;
    candidateAccumulation: number;
    numberOfCandidates: number;
    numberOfNonEmptyLists: number;
    numberOfUnionLists: number;
}

export enum ElectionTypeSummary {
    Proportional = 1,
    Majority = 2,
}

export enum PrimarySecondaryTypeSummary {
    None,
    Primary,
    Secondary,
}

/**
 * Shared
 */
export interface AuthorizationSummary {
    isTest: boolean;
    authorizationName: string;
    fromDate: number;
    toDate: number;
    numberOfVoters: number;
}
