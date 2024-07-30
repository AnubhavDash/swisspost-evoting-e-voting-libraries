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
import {Component} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {SummaryComponent} from '../../../e-voting-libraries-ui-kit/src/lib/components/summary/summary.component';
import {ExtendedAuthenticationFactor, Summary} from '../../../e-voting-libraries-ui-kit/src/lib/types/summary';
import {ScrollbarComponent} from "../../../e-voting-libraries-ui-kit/src/lib/components/scrollbar/scrollbar.component";
import {ProgressbarComponent} from "../../../e-voting-libraries-ui-kit/src/lib/components/progressbar/progressbar.component";
import {NgIf} from "@angular/common";

@Component({
	selector: 'ui-root',
	standalone: true,
	imports: [RouterOutlet, SummaryComponent, ScrollbarComponent, ProgressbarComponent, NgIf],
	templateUrl: './app.component.html',
	styleUrl: './app.component.scss',
})
export class AppComponent {

	summary: Summary = {
		contestId: 'Post_E2E_DEV',
		contestDescription: {
			de: 'Urnengang Template',
			it: 'Urnengang Template (it)',
			rm: 'Urnengang Template (rm)',
			fr: 'Urnengang Template (fr)',
		},
		contestDate: 1827097200000,
		electionEventSeed: 'NE_20231124_TT05',
		evotingFromDate: 1701842400000,
		evotingToDate: 1827180000000,
		gracePeriod: 900,
		voterTotal: 43,
		extendedAuthenticationType: [
			'birthDate' as ExtendedAuthenticationFactor
		],
		electoralBoard: {
			electoralBoardId: 'Post_E2E_DEV',
			electoralBoardName: 'Post_E2E_DEV',
			electoralBoardDescription: 'Post_E2E_DEV',
		},
		authorizations: [
			{
				authorizationName: 'CH_Testurne1',
				isTest: true,
				fromDate: 1701842400000,
				toDate: 1827180000000,
				numberOfVoters: 1
			},
			{
				authorizationName: 'CH_Testurne3',
				isTest: true,
				fromDate: 1701842400000,
				toDate: 1827180000000,
				numberOfVoters: 5
			},
			{
				authorizationName: 'CH_Testurne2',
				isTest: true,
				fromDate: 1701842400000,
				toDate: 1827180000000,
				numberOfVoters: 5
			},
			{
				authorizationName: 'CH_Testurne4',
				isTest: true,
				fromDate: 1701842400000,
				toDate: 1827180000000,
				numberOfVoters: 32
			},
		],
		electionGroups: [
			{
				electionGroupPosition: 2,
				authorizations: [
					{
						authorizationName: 'CH_Testurne1',
						isTest: true,
						fromDate: 1701842400000,
						toDate: 1827180000000,
						numberOfVoters: 1
					},
					{
						authorizationName: 'CH_Testurne2',
						isTest: true,
						fromDate: 1701842400000,
						toDate: 1827180000000,
						numberOfVoters: 5
					},
					{
						authorizationName: 'CH_Testurne4',
						isTest: true,
						fromDate: 1701842400000,
						toDate: 1827180000000,
						numberOfVoters: 32
					},
				],
				elections: [
					{
						electionId: 'nrw_test',
						electionPosition: 1,
						electionType: 1,
						primarySecondaryType: 0,
						electionDescription: [
							{
								longDescription: 'Beispielwahl mit Listen',
							},
							{
								longDescription: 'Election d\'exemple avec listes',
							},
							{
								longDescription: 'Elezioni d\'esempio con lista',
							},
							{
								longDescription: 'Elecziuns d\'exempel cun glistas',
							},
						],
						numberOfMandates: 6,
						writeInsAllowed: false,
						candidateAccumulation: 2,
					},
				],
			},
			{
				electionGroupPosition: 3,
				authorizations: [
					{
						authorizationName: 'CH_Testurne2',
						isTest: true,
						fromDate: 1701842400000,
						toDate: 1827180000000,
						numberOfVoters: 5
					},
					{
						authorizationName: 'CH_Testurne3',
						isTest: true,
						fromDate: 1701842400000,
						toDate: 1827180000000,
						numberOfVoters: 5
					},
				],
				elections: [
					{
						electionId: 'majorz_test',
						electionPosition: 1,
						electionType: 2,
						primarySecondaryType: 0,
						electionDescription: [
							{
								longDescription: 'Beispielwahl mit Write-Ins',
							},
							{
								longDescription: 'Election d\'exemple avec Write-Ins',
							},
							{
								longDescription: 'Elezioni d\'esempio con Write-Ins',
							},
							{
								longDescription: 'Elecziuns d\'exempel cun Write-Ins',
							},
						],
						numberOfMandates: 1,
						writeInsAllowed: true,
						candidateAccumulation: 1,
					},
				],
			},
		],
		votes: [
			{
				voteId: 'ch_test',
				votePosition: 1,
				voteDescription: {
					de: 'Beispielabstimmung',
					it: 'Votazione d\'esempio',
					rm: 'votaziun d\'exempel',
					fr: 'Votation d\'exemple',
				},
				authorizations: [
					{
						authorizationName: 'CH_Testurne1',
						isTest: true,
						fromDate: 1701842400000,
						toDate: 1827180000000,
						numberOfVoters: 1
					},
					{
						authorizationName: 'CH_Testurne2',
						isTest: true,
						fromDate: 1701842400000,
						toDate: 1827180000000,
						numberOfVoters: 5
					},
					{
						authorizationName: 'CH_Testurne4',
						isTest: true,
						fromDate: 1701842400000,
						toDate: 1827180000000,
						numberOfVoters: 32
					},
				],
				ballots: [
					{
						questions: [
							{
								questionNumber: '1',
								questionInfo: [
									{
										longDescription: 'Wollen Sie den ersten «**Vorschlag**» annehmen?',
									},
									{
										longDescription: 'Acceptez-vous la première «**proposition**» ?',
									},
									{
										longDescription: 'accettate la prima «**proposta**» ?',
									},
									{
										longDescription: 'acceptar l’emprima «**proposta**» ?',
									},
								],
								answers: [
									{
										answerPosition: 1,
										answerInfo: {
											de: 'Ja',
											it: 'Si',
											rm: 'Gea',
											fr: 'Oui',
										},
									},
									{
										answerPosition: 2,
										answerInfo: {
											de: 'Nein',
											it: 'No',
											rm: 'Na',
											fr: 'Non',
										},
									},
									{
										answerPosition: 3,
										answerInfo: {
											de: 'Leer',
											it: 'Bianco',
											rm: 'Vid',
											fr: 'Blanc',
										},
									},
								],
							},
						],
					},
					{
						questions: [
							{
								questionNumber: '2a',
								questionInfo: [
									{
										longDescription: 'Wollen Sie den zweiten Vorschlag annehmen?',
									},
									{
										longDescription: 'Acceptez-vous la deuxième proposition ?',
									},
									{
										longDescription: 'Accettare la seconda proposta ?',
									},
									{
										longDescription: 'Acceptar la segunda proposta ?',
									},
								],
								answers: [
									{
										answerPosition: 1,
										answerInfo: {
											de: 'Ja',
											it: 'Si',
											rm: 'Gea',
											fr: 'Oui',
										},
									},
									{
										answerPosition: 2,
										answerInfo: {
											de: 'Nein',
											it: 'No',
											rm: 'Na',
											fr: 'Non',
										},
									},
									{
										answerPosition: 3,
										answerInfo: {
											de: 'Leer',
											it: 'Bianco',
											rm: 'Vid',
											fr: 'Blanc',
										},
									},
								],
							},
							{
								questionNumber: '2b',
								questionInfo: [
									{
										longDescription: 'Wollen Sie den **«Gegenvorschlag»** annehmen?',
									},
									{
										longDescription: 'Acceptez-vous la **«contre proposition»** ?',
									},
									{
										longDescription: 'Accettare la **«contra proposta»** ?',
									},
									{
										longDescription: 'Acceptar la **«cuntra proposta»** ?',
									},
								],
								answers: [
									{
										answerPosition: 1,
										answerInfo: {
											de: 'Ja',
											it: 'Si',
											rm: 'Gea',
											fr: 'Oui',
										},
									},
									{
										answerPosition: 2,
										answerInfo: {
											de: 'Nein',
											it: 'No',
											rm: 'Na',
											fr: 'Non',
										},
									},
									{
										answerPosition: 3,
										answerInfo: {
											de: 'Leer',
											it: 'Bianco',
											rm: 'Vid',
											fr: 'Blanc',
										},
									},
								],
							},
							{
								questionNumber: '2c',
								questionInfo: [
									{
										longDescription: 'Bei *Gleichstand*: Wollen Sie den «**Vorschlag**» oder den **«Gegenvorschlag»** annehmen?',
									},
									{
										longDescription: 'En cas d\'*égalité* : voulez-vous accepter «**la proposition**» ou la **«contre-proposition»** ?',
									},
									{
										longDescription: 'In caso di *parità di voti*: volete accettare la «**proposta**» o la **«controproposta»**?',
									},
									{
										longDescription: 'En connex cun l’*egualitad*: vulais Vus acceptar la «**proposta**» u la **«cuntraproposta»**?',
									},
								],
								answers: [
									{
										answerPosition: 1,
										answerInfo: {
											de: 'Initiative',
											it: 'Iniziativa',
											rm: 'Iniziativa',
											fr: 'Initiative',
										},
									},
									{
										answerPosition: 2,
										answerInfo: {
											de: 'Gegenentwurf',
											it: 'Controprogetto',
											rm: 'Cuntraproposta',
											fr: 'Contre-projet',
										},
									},
									{
										answerPosition: 3,
										answerInfo: {
											de: 'Leer',
											it: 'Bianco',
											rm: 'Vid',
											fr: 'Blanc',
										},
									},
								],
							},
						],
					},
				],
			},
		],
	};
}
