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
import {DebugElement} from "@angular/core";
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {By} from "@angular/platform-browser";
import {NgbDropdownModule} from "@ng-bootstrap/ng-bootstrap";
import {TranslateModule, TranslateService} from "@ngx-translate/core";
import {RandomItem} from "../../types/random-item";
import {RandomIndex} from "../../types/random-index";
import {Locale} from "../../types/locale";
import {MockModule, MockProvider} from 'ng-mocks';
import {LanguageSelectorComponent} from "./language-selector.component";
import {APP_NAME} from "../../utilities/config/app-tokens";

describe('LanguageSelectorComponent', () => {
  let component: LanguageSelectorComponent;
  let fixture: ComponentFixture<LanguageSelectorComponent>;

  let applicationName: string;
  let defaultLocale: Locale;
  let translateService: TranslateService;

  beforeEach(() => {
    applicationName = 'MOCK APPLICATION NAME';
    defaultLocale = RandomItem(component.appLocales);

    TestBed.configureTestingModule({
      imports: [
        LanguageSelectorComponent,
        MockModule(NgbDropdownModule),
        MockModule(TranslateModule),
      ],
      providers: [
        MockProvider(TranslateService, {
          getFallbackLang: () => defaultLocale.id,
        }),
        {
          provide: APP_NAME,
          useValue: applicationName,
        },
      ],
    });

    fixture = TestBed.createComponent(LanguageSelectorComponent);
    component = fixture.componentInstance;
    translateService = TestBed.inject(TranslateService);

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should show the application name', () => {
    const navbarBrand = fixture.debugElement.query(By.css('.navbar-brand'));
    expect(navbarBrand.nativeElement.textContent).toBe(applicationName);
  });

  it('should show the current language', () => {
    const currentLanguage = fixture.debugElement.query(
        By.css('[data-test="currentLanguage"]'),
    );

    expect(currentLanguage).toBeTruthy();
    expect(currentLanguage.nativeElement.textContent).toContain(
        component.currentLocale.id.toUpperCase(),
    );
  });

  describe('initial language', () => {
    let storageGetItemSpy: jasmine.Spy;
    let navigatorLanguageSpy: jasmine.Spy;

    beforeEach(() => {
      storageGetItemSpy = spyOn(localStorage['__proto__'], 'getItem');
      navigatorLanguageSpy = spyOnProperty(navigator, 'language', 'get');
    });

    it('should use the stored language if there is one', () => {
      const expectedLocale = component.appLocales.find(
          (locale) => locale !== defaultLocale,
      ) as Locale;

      storageGetItemSpy.and.returnValue(expectedLocale.id);
      component.ngOnInit();

      expect(component.currentLocale).toBe(expectedLocale);
    });

    it('should use the navigator language if there is a matching locale', () => {
      const expectedLocale = component.appLocales.find(
          (locale) => locale !== defaultLocale,
      ) as Locale;

      storageGetItemSpy.and.returnValue(null);
      navigatorLanguageSpy.and.returnValue(expectedLocale.id);
      component.ngOnInit();

      expect(component.currentLocale).toBe(expectedLocale);
    });

    it('should use the default language if there is no stored language and no locale matching the navigator language', () => {
      storageGetItemSpy.and.returnValue(null);
      navigatorLanguageSpy.and.returnValue('sw');
      component.ngOnInit();

      expect(component.currentLocale.id).toBe(defaultLocale.id);
    });
  });

  describe('language options', () => {
    let localeOptions: Locale[];
    let languageLinks: DebugElement[];

    beforeEach(() => {
      localeOptions = component.appLocales.filter(
          (locale) => locale !== component.currentLocale,
      );
      languageLinks = fixture.debugElement.queryAll(
          By.css('[data-test="language"]'),
      );
    });

    function selectLanguage() {
      const randomIndex = RandomIndex(languageLinks);
      languageLinks.at(randomIndex)?.nativeElement.click();
      fixture.detectChanges();
      return localeOptions.at(randomIndex) as Locale;
    }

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
      const translateUseSpy = spyOn(translateService, 'use');
      const selectedLocale = selectLanguage();

      expect(component.currentLocale).toBe(selectedLocale);
      expect(translateUseSpy.calls.argsFor(0)).toEqual([selectedLocale.id]);
    });

    it('should update the document "lang" attribute on click', () => {
      const selectedLocale = selectLanguage();
      expect(document.documentElement.lang).toBe(selectedLocale.id);
    });

    it('should store the selected locale in the local storage', () => {
      const storageSetItemSpy = spyOn(localStorage, 'setItem');
      const selectedLocale = selectLanguage();

      expect(storageSetItemSpy.calls.argsFor(0)).toEqual([jasmine.any(String), selectedLocale.id]);
    });

  });

});
