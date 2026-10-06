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
import { ElectionTypeSummary, PrimarySecondaryTypeSummary } from '../../types/summary';

export const mockSummary = {
    contestIdentification: '123',
    contestDescription: {
        en: 'Contest Description',
    },
    electionEventSeed: '456',
    contestDate: 1827097200000,
    evotingFromDate: 1701842400000,
    evotingToDate: 1827180000000,
    gracePeriod: 1,
    voterTotal: 100,
    extendedAuthenticationFactorType: 'birthDate',
    authorizations: [
        {
            isTest: false,
            authorizationName: 'First Authorization',
            fromDate: 1701842400000,
            toDate: 1827180000000,
            numberOfVoters: 40,
        },
        {
            isTest: false,
            authorizationName: 'Second Authorization',
            fromDate: 1701842400000,
            toDate: 1827180000000,
            numberOfVoters: 60,
        },
    ],
    electoralBoard: {
        electoralBoardIdentification: '456',
        electoralBoardName: 'Electoral Board Name',
        electoralBoardDescription: 'Electoral Board Description',
        members: ['Member A', 'Member B'],
    },
    electionGroups: [
        {
            electionGroupIdentification: 'majorz',
            electionGroupPosition: 2,
            elections: [
                {
                    electionPosition: 1,
                    electionIdentification: 'def1',
                    primarySecondaryType: PrimarySecondaryTypeSummary.Primary,
                    electionType: ElectionTypeSummary.Proportional,
                    numberOfMandates: 6,
                    candidateAccumulation: 1,
                    writeInsAllowed: false,
                    numberOfCandidates: 4,
                    numberOfNonEmptyLists: 0,
                    numberOfUnionLists: 0,
                    electionDescription: {
                        de: 'Description DE',
                        fr: 'Description FR',
                        it: 'Description IT',
                        rm: 'Description RM',
                    },
                },
                {
                    electionPosition: 2,
                    electionIdentification: 'def2',
                    primarySecondaryType: PrimarySecondaryTypeSummary.Secondary,
                    electionType: ElectionTypeSummary.Proportional,
                    numberOfMandates: 4,
                    candidateAccumulation: 2,
                    writeInsAllowed: false,
                    numberOfCandidates: 10,
                    numberOfNonEmptyLists: 0,
                    numberOfUnionLists: 0,
                    electionDescription: {
                        de: 'Description DE',
                        fr: 'Description FR',
                        it: 'Description IT',
                        rm: 'Description RM',
                    },
                },
            ],
            authorizations: [
                {
                    isTest: false,
                    authorizationName: 'First Authorization',
                    fromDate: 1701842400000,
                    toDate: 1827180000000,
                    numberOfVoters: 40,
                },
                {
                    isTest: false,
                    authorizationName: 'Second Authorization',
                    fromDate: 1701842400000,
                    toDate: 1827180000000,
                    numberOfVoters: 60,
                },
            ],
        },
    ],
    votes: [
        {
            votePosition: 3,
            voteIdentification: 'abc',
            voteDescription: {
                de: 'Description DE',
                fr: 'Description FR',
                it: 'Description IT',
                rm: 'Description RM',
            },
            authorizations: [
                {
                    isTest: false,
                    authorizationName: 'First Authorization',
                    fromDate: 1701842400000,
                    toDate: 1827180000000,
                    numberOfVoters: 40,
                },
                {
                    isTest: false,
                    authorizationName: 'Second Authorization',
                    fromDate: 1701842400000,
                    toDate: 1827180000000,
                    numberOfVoters: 60,
                },
            ],
            ballots: [
                {
                    ballotPosition: 1,
                    questions: [
                        {
                            questionPosition: 1,
                            questionNumber: '1',
                            questionInfo: {
                                de: 'Description DE',
                                fr: 'Description FR',
                                it: 'Description IT',
                                rm: 'Description RM',
                            },
                            answers: [
                                {
                                    answerPosition: 1,
                                    answerInfo: {
                                        de: 'Answer DE 1',
                                        fr: 'Answer FR 1',
                                        it: 'Answer IT 1',
                                        rm: 'Answer RM 1',
                                    },
                                },
                                {
                                    answerPosition: 2,
                                    answerInfo: {
                                        de: 'Answer DE 2',
                                        fr: 'Answer FR 2',
                                        it: 'Answer IT 2',
                                        rm: 'Answer RM 2',
                                    },
                                },
                            ],
                        },
                    ],
                },
            ],
        },
    ],
    presentationGroups: [
        {
            presentationGroupIdentification: 'pg_1',
            presentationGroupPosition: 1,
            presentationGroupDescription: {
                de: 'Description DE',
                fr: 'Description FR',
                it: 'Description IT',
                rm: 'Description RM',
            },
            abstentionAllowed: false,
            voteIdentifications: ['abc'],
            electionGroupIdentifications: [],
        },
        {
            presentationGroupIdentification: 'pg_2',
            presentationGroupPosition: 2,
            presentationGroupDescription: {
                de: 'Description DE',
                fr: 'Description FR',
                it: 'Description IT',
                rm: 'Description RM',
            },
            abstentionAllowed: false,
            voteIdentifications: [],
            electionGroupIdentifications: ['majorz'],
        },
    ],
};
