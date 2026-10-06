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
import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
    name: 'concat',
    standalone: true,
})
export class ConcatPipe implements PipeTransform {
    transform<T1, T2>(firstArray: T1[] | undefined, secondArray: T2[] | undefined): (T1 | T2)[] {
        if (firstArray && secondArray) return [...firstArray, ...secondArray];
        if (firstArray) return firstArray;
        if (secondArray) return secondArray;
        return [];
    }
}
