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
import { ConcatPipe } from './concat.pipe';

describe('ConcatPipe', () => {
    let pipe: ConcatPipe;

    beforeEach(() => {
        pipe = new ConcatPipe();
    });

    it('should create an instance', () => {
        expect(pipe).toBeTruthy();
    });

    it('should concatenate two arrays', () => {
        const firstArray = [1, 2, 3];
        const secondArray = [4, 5, 6];
        const result = pipe.transform(firstArray, secondArray);
        expect(result).toEqual([1, 2, 3, 4, 5, 6]);
    });

    it('should return the first array if the second array is undefined', () => {
        const firstArray = [1, 2, 3];
        const result = pipe.transform(firstArray, undefined);
        expect(result).toEqual([1, 2, 3]);
    });

    it('should return the second array if the first array is undefined', () => {
        const secondArray = [4, 5, 6];
        const result = pipe.transform(undefined, secondArray);
        expect(result).toEqual([4, 5, 6]);
    });

    it('should return an  empty array if the both arrays are undefined', () => {
        const result = pipe.transform(undefined, undefined);
        expect(result).toEqual([]);
    });

    it('should handle empty first array', () => {
        const firstArray: number[] = [];
        const secondArray = [4, 5, 6];
        const result = pipe.transform(firstArray, secondArray);
        expect(result).toEqual([4, 5, 6]);
    });

    it('should handle empty second array', () => {
        const firstArray = [1, 2, 3];
        const secondArray: number[] = [];
        const result = pipe.transform(firstArray, secondArray);
        expect(result).toEqual([1, 2, 3]);
    });

    it('should handle both arrays empty', () => {
        const firstArray: number[] = [];
        const secondArray: number[] = [];
        const result = pipe.transform(firstArray, secondArray);
        expect(result).toEqual([]);
    });

    it('should concatenate arrays with different types', () => {
        const firstArray = [1, 2, 3];
        const secondArray = ['a', 'b', 'c'];
        const result = pipe.transform(firstArray, secondArray);
        expect(result).toEqual([1, 2, 3, 'a', 'b', 'c']);
    });
});
