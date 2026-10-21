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

import { ElectionInformation, List } from '../../types/electoral-model';
import { TranslatableText } from '../../types/translatable-text';

export function getCandidateText(
    electionInformation: ElectionInformation,
    candidateIdentification: string,
): TranslatableText {
    const candidate = electionInformation.candidates.find(
        candidate => candidate.candidateIdentification === candidateIdentification,
    );
    if (candidate) {
        return candidate.displayCandidateLine1;
    }
    throw new Error('Candidate not found');
}

export function getCandidateResult(
    electionIdentification: string,
    candidateIdentification: string,
    electionsResults: Record<string, number>,
): number {
    const resultIdentification = electionIdentification + '|' + candidateIdentification;
    return electionsResults[resultIdentification];
}

export function getListAdditionalVotesResult(
    electionIdentification: string,
    listIdentification: string,
    electionsResults: Record<string, number>,
): number {
    const resultIdentification = electionIdentification + '|' + listIdentification;
    return electionsResults[resultIdentification];
}

export function getListCandidateVotesResult(
    electionIdentification: string,
    list: List,
    electionsResults: Record<string, number>,
): number {
    return getUniqueCandidateIdentifications(list).reduce(
        (total, candidateIdentification) =>
            total +
            getCandidateResult(electionIdentification, candidateIdentification, electionsResults),
        0,
    );
}

export function getListPartyVotesResult(
    electionIdentification: string,
    list: List,
    electionsResults: Record<string, number>,
): number {
    return (
        getListAdditionalVotesResult(
            electionIdentification,
            list.listIdentification,
            electionsResults,
        ) + getListCandidateVotesResult(electionIdentification, list, electionsResults)
    );
}

export function getUniqueCandidateIdentifications(list: List) {
    const candidateIdentifications = new Set<string>();
    list.candidatePositions.forEach(candidate => {
        candidateIdentifications.add(candidate.candidateIdentification);
    });
    return Array.from(candidateIdentifications);
}
