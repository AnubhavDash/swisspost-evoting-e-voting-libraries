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
export function RandomInt(max = 100, min = 0): number {
    if (min >= max)
        throw new Error(
            '[RandomInt] provided minimum is greater then or equal to provided maximum',
        );

    const randomInt = globalThis.crypto.getRandomValues(new Uint8Array(1))[0] / Math.pow(2, 8);
    return Math.floor(randomInt * (max - min)) + min;
}
