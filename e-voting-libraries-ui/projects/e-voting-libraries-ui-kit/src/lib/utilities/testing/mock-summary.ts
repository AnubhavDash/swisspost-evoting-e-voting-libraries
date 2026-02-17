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
import {ElectionTypeSummary, PrimarySecondaryTypeSummary} from '../../types/summary';

export const mockSummary = {
	contestId: '123',
	contestDescription: {
		'en': 'Contest Description',
	},
	electionEventSeed: '456',
	contestDate: 1827097200000,
	evotingFromDate: 1701842400000,
	evotingToDate: 1827180000000,
	gracePeriod: 1,
	voterTotal: 100,
	extendedAuthenticationFactorType: "birthDate",
	authorizations: [
		{
			isTest: false,
			authorizationName: 'First Authorization',
			fromDate: 1701842400000,
			toDate: 1827180000000,
			numberOfVoters: 40
		},
		{
			isTest: false,
			authorizationName: 'Second Authorization',
			fromDate: 1701842400000,
			toDate: 1827180000000,
			numberOfVoters: 60
		},
	],
	electoralBoard: {
		electoralBoardId: '456',
		electoralBoardName: 'Electoral Board Name',
		electoralBoardDescription: 'Electoral Board Description',
		members: [
			"Member A",
			"Member B",
		],
	},
	electionGroups: [
		{
			electionGroupPosition: 2,
			elections: [
				{
					electionPosition: 1,
					electionId: 'def',
					primarySecondaryType: PrimarySecondaryTypeSummary.Primary,
					electionType: ElectionTypeSummary.Proportional,
					numberOfMandates: 6,
					candidateAccumulation: 1,
					writeInsAllowed: false,
					candidates: [],
					lists: [],
					listUnions: [],
					electionDescription: [
						{
							language: 'de',
							shortDescription: 'Short Description DE',
							longDescription: 'Description 1'
						},
						{
							language: 'de',
							shortDescription: 'Short Description DE',
							longDescription: 'Description 2'
						},
					]
				}
			],
			authorizations: [
				{
					isTest: false,
					authorizationName: 'First Authorization',
					fromDate: 1701842400000,
					toDate: 1827180000000,
					numberOfVoters: 40
				},
				{
					isTest: false,
					authorizationName: 'Second Authorization',
					fromDate: 1701842400000,
					toDate: 1827180000000,
					numberOfVoters: 60
				},
			]
		}
	],
	votes: [
		{
			votePosition: 3,
			voteId: 'abc',
			voteDescription: {
				'de': 'Description DE',
				'fr': 'Description FR',
				'it': 'Description IT',
				'rm': 'Description RM',
			},
			authorizations: [
				{
					isTest: false,
					authorizationName: 'First Authorization',
					fromDate: 1701842400000,
					toDate: 1827180000000,
					numberOfVoters: 40
				},
				{
					isTest: false,
					authorizationName: 'Second Authorization',
					fromDate: 1701842400000,
					toDate: 1827180000000,
					numberOfVoters: 60
				},
			],
			ballots: [
				{
					ballotPosition: 1,
					questions: [
						{
							questionPosition: 1,
							questionNumber: '1',
							questionInfo: [
								{
									language: 'de',
									shortDescription: 'Short Description DE',
									longDescription: 'Description 1'
								},
								{
									language: 'de',
									shortDescription: 'Short Description DE',
									longDescription: 'Description 2'
								},
							],
							answers: [
								{
									answerPosition: 1,
									answerInfo: {
										'de': 'Answer DE 1',
										'fr': 'Answer FR 1',
										'it': 'Answer IT 1',
										'rm': 'Answer RM 1',
									}
								},
								{
									answerPosition: 2,
									answerInfo: {
										'de': 'Answer DE 2',
										'fr': 'Answer FR 2',
										'it': 'Answer IT 2',
										'rm': 'Answer RM 2',
									}
								},
							]
						}
					]
				}
			],
		}
	],
};
