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

export interface PresentationGroup {
    presentationGroupIdentification: string;
    presentationGroupDescriptions: TranslatableText;
    position: number;
    votesTexts: VoteTexts[];
    electionsTexts: ElectionTexts[];
    abstentionAllowed: boolean;
}

export interface AbstentionPosition {
    abstentionPositionIdentification: string;
    position: number;
}

export interface VoteTexts {
    voteIdentification: string;
    domainOfInfluence: string;
    votePosition: number;
    voteDescription: TranslatableText;
    ballots: Ballot[];
    abstentionPositions: AbstentionPosition[];
}

export type Ballot = StandardBallot | VariantBallot;

export type StandardBallot = BallotBase & QuestionBase<StandardAnswer>;

export interface BallotQuestion {
    question: TranslatableText;
}

export interface StandardAnswer extends AnswerBase {
    answerType: AnswerType;
}

export interface VariantBallot extends BallotBase {
    standardQuestions: StandardQuestion[];
    tieBreakQuestions?: TieBreakQuestion[];
}

export interface StandardQuestion extends QuestionBase<StandardAnswer> {
    questionPosition: number;
}

export interface TieBreakQuestion extends QuestionBase<TieBreakAnswer> {
    questionPosition: number;
}

export interface TieBreakAnswer extends AnswerBase {}

export interface BallotBase {
    ballotIdentification: string;
    ballotPosition: number;
}

export interface QuestionBase<TAnswer extends AnswerBase> {
    questionIdentification: string;
    questionNumber: string;
    ballotQuestion: BallotQuestion;
    answers: TAnswer[];
}

export interface AnswerBase {
    answerIdentification: string;
    answerPosition: number;
    hiddenAnswer: boolean;
    answerInformation: TranslatableText;
}

export interface ElectionTexts {
    electionGroupIdentification: string;
    domainOfInfluence: string;
    electionGroupPosition: number;
    electionsInformation: ElectionInformation[];
}

export interface ElectionInformation {
    election: Election;
    candidates: Candidate[];
    lists: List[];
    emptyList: EmptyList;
    listUnions: ListUnion[];
    writeInPositions: WriteInPosition[];
    implicitWriteInCandidates: string[] | null;
    abstentionPositions: AbstentionPosition[] | null;
}

export interface Election {
    electionIdentification: string;
    typeOfElection: number;
    electionDescription: TranslatableText;
    electionRulesExplanation?: TranslatableText;
    electionPosition: number;
    numberOfMandates: number;
    writeInsAllowed: boolean;
    candidateAccumulation: number;
    minimalCandidateSelectionInList: number;
    referencedElectionsInformation?: ReferencedElectionInformation[];
}

export interface ReferencedElectionInformation {
    referencedElection: string;
    electionRelation: ElectionRelation;
}

export interface Candidate {
    candidateIdentification: string;
    familyName: string;
    callName: string;
    position?: number;
    eligibility: Eligibility;
    displayCandidateLine1: TranslatableText;
    displayCandidateLine2: TranslatableText;
    displayCandidateLine3?: TranslatableText;
    displayCandidateLine4?: TranslatableText;
    displayCandidateLine5?: TranslatableText;
}

export interface List {
    listIdentification: string;
    listIndentureNumber: string;
    listDescription: TranslatableText;
    listOrderOfPrecedence: number;
    candidatePositions: CandidatePosition[];
    displayListLine1: TranslatableText;
    displayListLine2?: TranslatableText;
    displayListLine3?: TranslatableText;
    displayListLine4?: TranslatableText;
    displayListLine5?: TranslatableText;
}

export interface CandidatePosition {
    candidateListIdentification: string;
    positionOnList: number;
    candidateIdentification: string;
}

export interface EmptyList {
    listIdentification: string;
    listDescription: TranslatableText;
    emptyPositions: EmptyPosition[];
}

export interface ListUnion {
    listUnionIdentification: string;
    listUnionDescription: TranslatableText;
    listUnionType: number;
    referencedList: string[];
}

export interface EmptyPosition {
    emptyPositionIdentification: string;
    positionOnList: number;
    emptyPositionText: TranslatableText;
}

export interface WriteInPosition {
    writeInPositionIdentification: string;
    position: number;
    returnCodeWriteInDescription: TranslatableText;
}

export interface TranslatableText {
    DE: string;
    FR: string;
    IT: string;
    RM: string;
    EN?: string;
}

export const enum ElectionRelation {
    PRIMARY = 1,
    SECONDARY = 2,
}

export const enum Eligibility {
    EXPLICIT = 'EXPLICIT',
    IMPLICIT = 'IMPLICIT',
}

export const enum AnswerType {
    YES = 'YES',
    NO = 'NO',
    EMPTY = 'EMPTY',
    UNDEFINED = 'UNDEFINED',
}
