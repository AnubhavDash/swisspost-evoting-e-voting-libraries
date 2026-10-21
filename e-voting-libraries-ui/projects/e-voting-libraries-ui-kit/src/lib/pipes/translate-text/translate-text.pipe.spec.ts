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

import { EventEmitter } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { LangChangeEvent, TranslateService } from '@ngx-translate/core';
import { MockProvider } from 'ng-mocks';
import { TranslatableText } from '../../types/translatable-text';
import { TranslateTextPipe } from './translate-text.pipe';

const translatableText: TranslatableText = {
    DE: 'DE: text',
    FR: 'FR: text',
    IT: 'IT: text',
    RM: 'RM: text',
};

describe('TranslateTextPipe', () => {
    let pipe: TranslateTextPipe;
    let langChangeEmitter: EventEmitter<LangChangeEvent>;

    beforeEach(() => {
        langChangeEmitter = new EventEmitter<LangChangeEvent>();

        TestBed.configureTestingModule({
            providers: [
                TranslateTextPipe,
                MockProvider(TranslateService, {
                    onLangChange: langChangeEmitter,
                    getCurrentLang: () => 'fr',
                }),
            ],
        });

        pipe = TestBed.inject(TranslateTextPipe);
    });

    it('should create an instance', () => {
        expect(pipe).toBeTruthy();
    });

    it('should return the translation for the current language', () => {
        expect(pipe.transform(translatableText)).toBe('FR: text');
    });

    it('should update translation when the language changes', () => {
        langChangeEmitter.emit({ lang: 'de', translations: {} });
        expect(pipe.transform(translatableText)).toBe('DE: text');
    });

    it('should return the translation for the default language if current language is not available', () => {
        langChangeEmitter.emit({ lang: 'es', translations: {} });

        expect(pipe.transform(translatableText, 'it')).toBe('IT: text');
    });

    it('should return an empty string if the translation is not available in any language', () => {
        langChangeEmitter.emit({ lang: 'nl', translations: {} });

        expect(pipe.transform(translatableText, 'pl')).toBe('');
    });
});
