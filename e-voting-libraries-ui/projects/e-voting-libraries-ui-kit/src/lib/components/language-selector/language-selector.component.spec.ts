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
import { DebugElement } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { Locale } from '../../types/locale';
import { MockModule, MockProvider } from 'ng-mocks';
import { LanguageSelectorComponent } from './language-selector.component';
import { LabelService } from '../../utilities/labels/label.service';
import { vi } from 'vitest';

describe('LanguageSelectorComponent', () => {
    let component: LanguageSelectorComponent;
    let fixture: ComponentFixture<LanguageSelectorComponent>;

    let defaultLocale: Locale;
    let translateService: TranslateService;

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [
                LanguageSelectorComponent,
                MockModule(NgbDropdownModule),
                MockModule(TranslateModule),
            ],
            providers: [
                MockProvider(TranslateService, {
                    getFallbackLang: () => 'de',
                }),
            ],
        }).overrideProvider(LabelService, MockProvider(LabelService));

        fixture = TestBed.createComponent(LanguageSelectorComponent);
        component = fixture.componentInstance;
        translateService = TestBed.inject(TranslateService);
        defaultLocale = component.appLocales.find(locale => locale.id === 'de') as Locale;

        // Prevent hostless base class lifecycle hooks from running in isolation
        component.ngAfterViewInit = () => {};
        component.ngAfterViewChecked = () => {};
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    it('should show the current language', () => {
        const currentLanguage = fixture.debugElement.query(By.css('[data-test="currentLanguage"]'));

        expect(currentLanguage).toBeTruthy();
        expect(currentLanguage.nativeElement.textContent).toContain(
            component.currentLocale.id.toUpperCase(),
        );
    });

    describe('initial language', () => {
        let storageGetItemSpy: ReturnType<typeof vi.spyOn>;
        let navigatorLanguageSpy: ReturnType<typeof vi.spyOn>;

        beforeEach(() => {
            storageGetItemSpy = vi.spyOn(localStorage['__proto__'], 'getItem');
            navigatorLanguageSpy = vi.spyOn(navigator, 'language', 'get');
        });

        it('should use the stored language if there is one', () => {
            const expectedLocale = component.appLocales.find(
                locale => locale !== defaultLocale,
            ) as Locale;

            storageGetItemSpy.mockReturnValue(expectedLocale.id);
            component.ngOnInit();

            expect(component.currentLocale).toBe(expectedLocale);
        });

        it('should use the navigator language if there is a matching locale', () => {
            const expectedLocale = component.appLocales.find(
                locale => locale !== defaultLocale,
            ) as Locale;

            storageGetItemSpy.mockReturnValue(null);
            navigatorLanguageSpy.mockReturnValue(expectedLocale.id);
            component.ngOnInit();

            expect(component.currentLocale).toBe(expectedLocale);
        });

        it('should use the default language if there is no stored language and no locale matching the navigator language', () => {
            storageGetItemSpy.mockReturnValue(null);
            navigatorLanguageSpy.mockReturnValue('sw');
            component.ngOnInit();

            expect(component.currentLocale.id).toBe(defaultLocale.id);
        });
    });

    describe('language options', () => {
        let localeOptions: Locale[];
        let languageLinks: DebugElement[];

        beforeEach(() => {
            localeOptions = component.appLocales.filter(
                locale => locale !== component.currentLocale,
            );
            languageLinks = fixture.debugElement.queryAll(By.css('[data-test="language"]'));
        });

        it('should show all language options', () => {
            expect(languageLinks.length).toBe(localeOptions.length);
            languageLinks.forEach((languageLink, i) => {
                expect(languageLink.nativeElement.textContent).toContain(
                    localeOptions.at(i)?.id.toUpperCase(),
                );
            });
        });

        it('should have a "title" and a "lang" attribute on all language options', () => {
            languageLinks.forEach((languageLink, i) => {
                const locale = localeOptions.at(i) as Locale;

                expect(languageLink.attributes['title']).toBe(locale.name);
                expect(languageLink.attributes['lang']).toBe(locale.id);
            });
        });

        it('should change the current locale on click', () => {
            const translateUseSpy = vi.spyOn(translateService, 'use');
            const selectedLocale = localeOptions[0];
            component.setLocale(selectedLocale);

            expect(component.currentLocale).toBe(selectedLocale);
            expect(translateUseSpy.mock.calls[0]).toEqual([selectedLocale.id]);
        });

        it('should update the document "lang" attribute on click', () => {
            const selectedLocale = localeOptions[0];
            component.setLocale(selectedLocale);
            expect(document.documentElement.lang).toBe(selectedLocale.id);
        });

        it('should store the selected locale in the local storage', () => {
            const storageSetItemSpy = vi.spyOn(Storage.prototype, 'setItem');
            const selectedLocale = localeOptions[0];
            component.setLocale(selectedLocale);

            expect(storageSetItemSpy).toHaveBeenCalledWith(expect.any(String), selectedLocale.id);
        });
    });
});
