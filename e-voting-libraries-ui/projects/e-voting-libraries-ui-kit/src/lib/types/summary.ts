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

import { MultiLanguage } from './multi-language';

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
	extendedAuthenticationType: ExtendedAuthenticationFactor[];
	electoralBoard: ElectoralBoard;
	electionGroups: ElectionGroup[];
	votes: Vote[];
	authorizations: Authorization[];
}

export enum ExtendedAuthenticationFactor {
	BirthDate = 'birthDate',
	BirthYear = 'birthYear',
}

export interface ElectoralBoard {
	electoralBoardId: string;
	electoralBoardName: string;
	electoralBoardDescription: string;
	members?: string[];
}

/**
 * Vote Summary
 */

export interface Vote {
	votePosition: number;
	voteDescription: MultiLanguage<string>;
	voteId: string;
	authorizations: Authorization[];
	ballots: Ballot[];
}

export interface Ballot {
	ballotPosition: number;
	questions: Question[];
}

export interface Question {
	questionPosition: number;
	questionNumber: string;
	questionInfo: Description[];
	answers: Answer[];
}


export interface Answer {
	answerPosition: number;
	answerInfo: MultiLanguage<string>;
}

/**
 * Election Group Summary
 */

export interface ElectionGroup {
	electionGroupPosition: number;
	elections: Election[];
	authorizations: Authorization[];
}

export interface Election {
	electionPosition: number;
	electionId: string;
	primarySecondaryType: PrimarySecondaryType;
	electionType: ElectionType;
	numberOfMandates: number;
	candidateAccumulation: number;
	writeInsAllowed: boolean;
	electionDescription: Description[];
}

export enum ElectionType {
	Proportional = 1,
	Majority = 2
}

export enum PrimarySecondaryType {
	None,
	Primary,
	Secondary
}

/**
 * Shared
 */

export interface Description {
	language: string;
	shortDescription: string;
	longDescription: string;
}

export interface Authorization {
	isTest: boolean;
	authorizationName: string;
	fromDate: number;
	toDate: number;
	numberOfVoters: number;
}
