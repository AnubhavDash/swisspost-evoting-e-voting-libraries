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

import { RandomInt } from './random-int';

export function RandomItem<T>(
    iterable: T[] | Record<string, T>,
    filter?: (value: T, index: number) => boolean,
): T {
    let arr = Object.values(iterable);

    if (!arr.length)
        throw new Error(
            `[RandomItem] the ${Array.isArray(iterable) ? 'array' : 'object'} provided is empty`,
        );

    if (filter) {
        arr = arr.filter((value, index) => filter(value, index));
    }

    if (!arr.length)
        throw new Error(
            `[RandomItem] the ${
                Array.isArray(iterable) ? 'array' : 'object'
            } provided is empty after applying the filter`,
        );

    return arr[RandomInt(arr.length)];
}
