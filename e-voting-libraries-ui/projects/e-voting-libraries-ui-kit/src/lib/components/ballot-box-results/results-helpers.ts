/*
 * (c) Copyright 2025 Swiss Post Ltd.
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



import {ElectionInformation, TranslatableText} from "../../types/electoral-model";

export function getCandidateText(electionInformation: ElectionInformation, candidateIdentification: string): TranslatableText {
	const candidate = electionInformation.candidates.find((candidate) => candidate.candidateIdentification === candidateIdentification);
	if (candidate) {
		return candidate.displayCandidateLine1;
	}
	throw new Error("Candidate not found");
}

export function getWriteInPositionText(electionInformation: ElectionInformation, writeInPositionIdentification: string): TranslatableText {
	const writeInPosition = electionInformation.writeInPositions.find((writeInPosition) => writeInPosition.writeInPositionIdentification === writeInPositionIdentification);
	if (writeInPosition) {
		return writeInPosition.returnCodeWriteInDescription;
	}
	throw new Error("Write-in position not found");
}

export function getWriteInPositionResult(electionInformation: ElectionInformation, writeInPositionIdentification: string, writeInResults: Record<string, string[]> | undefined): number {
	if (writeInResults) {
		const resultIdentification = electionInformation.election.electionIdentification + '|' + writeInPositionIdentification;
		return writeInResults[resultIdentification].length;
	}
	throw new Error("Write-in results not found");
}

export function getWriteInPositionValues(electionInformation: ElectionInformation, writeInPositionIdentification: string, writeInResults: Record<string, string[]> | undefined): string[] {
	if (writeInResults) {
		const resultIdentification = electionInformation.election.electionIdentification + '|' + writeInPositionIdentification;
		return writeInResults[resultIdentification];
	}
	throw new Error("Write-in values not found");
}

export function getCandidateResult(electionInformation: ElectionInformation, candidateIdentification: string, electionsResults: Record<string, number>): number {
	const resultIdentification = electionInformation.election.electionIdentification + '|' + candidateIdentification;
	return electionsResults[resultIdentification];
}

export function getListAdditionalVotesResult(electionInformation: ElectionInformation, listIdentification: string, electionsResults: Record<string, number>): number {
	const resultIdentification = electionInformation.election.electionIdentification + '|' + listIdentification;
	return electionsResults[resultIdentification];
}

export function getListCandidateVotesResult(electionInformation: ElectionInformation, listIdentification: string, electionsResults: Record<string, number>): number {
	return electionInformation.lists
		.filter(list => list.listIdentification === listIdentification)
		.flatMap(list => list.candidatePositions)
		.reduce((total, candidatePosition) =>
			total + getCandidateResult(electionInformation, candidatePosition.candidateIdentification, electionsResults), 0
		);
}

export function getListPartyVotesResult(electionInformation: ElectionInformation, listIdentification: string, electionsResults: Record<string, number>): number {
	return getListAdditionalVotesResult(electionInformation, listIdentification, electionsResults)
		+ getListCandidateVotesResult(electionInformation, listIdentification, electionsResults);
}