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

import { StandardBallot, VariantBallot } from './presentation-groups';

export function isStandardBallot(ballot: StandardBallot | VariantBallot): ballot is StandardBallot {
    return 'ballotQuestion' in ballot;
}

export function isVariantBallot(ballot: StandardBallot | VariantBallot): ballot is VariantBallot {
    return 'standardQuestions' in ballot;
}
