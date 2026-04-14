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

import {MultiLanguage} from './multi-language';

/**
 * Election Event Summary
 */

export interface Summary {
	contestId: string;
	contestDescription: { [lang: string]: string };
	electionEventSeed: string;
	contestDate: number;
	evotingFromDate: number;
	evotingToDate: number;
	gracePeriod: number;
	voterTotal: number;
	extendedAuthenticationFactorType: ExtendedAuthenticationFactorTypeSummary;
	electoralBoard: ElectoralBoardSummary;
	electionGroups: ElectionGroupSummary[];
	votes: VoteSummary[];
	authorizations: AuthorizationSummary[];
}

export enum ExtendedAuthenticationFactorTypeSummary {
	BirthDate = 'birthDate',
	BirthYear = 'birthYear',
	EGovToken = 'eGovToken',
}

export interface ElectoralBoardSummary {
	electoralBoardId: string;
	electoralBoardName: string;
	electoralBoardDescription: string;
	members?: string[];
}

/**
 * Vote Summary
 */

export interface VoteSummary {
	votePosition: number;
	voteDescription: MultiLanguage<string>;
	voteId: string;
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
	questionInfo: DescriptionSummary[];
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
	electionGroupPosition: number;
	elections: ElectionSummary[];
	authorizations: AuthorizationSummary[];
}

export interface ElectionSummary {
	electionPosition: number;
	electionId: string;
	primarySecondaryType: PrimarySecondaryTypeSummary;
	electionType: ElectionTypeSummary;
	numberOfMandates: number;
	candidateAccumulation: number;
	writeInsAllowed: boolean;
	candidates: CandidateSummary[];
	lists: ListSummary[];
	listUnions: ListUnionSummary[];
	electionDescription: DescriptionSummary[];
}

export enum ElectionTypeSummary {
	Proportional = 1,
	Majority = 2
}

export enum PrimarySecondaryTypeSummary {
	None,
	Primary,
	Secondary
}

/**
 * Shared
 */

type CandidateSummaryBase = {
	candidateId: string;
	familyName: string;
	firstName: string;
	callName: string;
	incumbent: boolean;
	referenceOnPosition: string;
	eligibility: string;
};

export type CandidateSummary =
	| (CandidateSummaryBase & { dateOfBirth: number; yearOfBirth?: never })
	| (CandidateSummaryBase & { yearOfBirth: number; dateOfBirth?: never });

export interface ListSummary {
	listIdentification: string;
	listIndentureNumber: string;
	listDescription: DescriptionSummary[];
	listOrderOfPrecedence: number;
	candidatePositionsSummary: CandidatePositionSummary[];
}

export interface CandidatePositionSummary {
	candidateIdentification: string;
}

export interface ListUnionDescriptionInfo {
	language: string;
	listUnionDescription: string;
}

export interface ListUnionSummary {
	listUnionIdentification: string;
	listUnionDescription: ListUnionDescriptionInfo[];
	listUnionType: number;
	referencedLists: string[];
}

export interface DescriptionSummary {
	language: string;
	shortDescription: string;
	longDescription: string;
}

export interface AuthorizationSummary {
	isTest: boolean;
	authorizationName: string;
	fromDate: number;
	toDate: number;
	numberOfVoters: number;
}
