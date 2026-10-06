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

import localeDeCH from '@angular/common/locales/de-CH';
import localeFrCH from '@angular/common/locales/fr-CH';
import localeItCH from '@angular/common/locales/it-CH';
import localeEnCH from '@angular/common/locales/en-CH';
import { Component, Input, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { NgbDropdownModule } from '@ng-bootstrap/ng-bootstrap';
import { Locale } from '../../types/locale';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import labels from './language-selector-label.json';
import { LabelledHostlessComponent } from '../../utilities/labels/labelled.directive';
import { LabelService } from '../../utilities/labels/label.service';

const LOCALE_ID = 'ev.language';

@Component({
    selector: 'ev-language-selector',
    templateUrl: './language-selector.component.html',
    standalone: true,
    imports: [CommonModule, NgbDropdownModule, TranslateModule, LabelPipe],
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class LanguageSelectorComponent extends LabelledHostlessComponent implements OnInit {
    // Default supported languages: [de, fr, it, en]
    @Input() appLocales: Locale[] = [
        {
            id: 'de',
            name: 'Deutsch',
            data: localeDeCH,
        },
        {
            id: 'fr',
            name: 'Français',
            data: localeFrCH,
        },
        {
            id: 'it',
            name: 'Italiano',
            data: localeItCH,
        },
        {
            id: 'en',
            name: 'English',
            data: localeEnCH,
        },
    ];

    override labels = labels;

    currentLocale!: Locale;

    constructor(private readonly translateService: TranslateService) {
        super();
    }

    private get initialLocale(): Locale {
        const storedLocaleId = localStorage.getItem(LOCALE_ID);
        const storedLocale =
            !!storedLocaleId && this.appLocales.find(locale => locale.id === storedLocaleId);

        if (storedLocale) return storedLocale;

        const navigatorLocale = this.appLocales.find(locale =>
            navigator.language.startsWith(locale.id),
        );

        if (navigatorLocale) return navigatorLocale;

        const defaultLocale = this.appLocales.find(
            locale => locale.id === this.translateService.getFallbackLang(),
        );

        return defaultLocale as Locale;
    }

    override ngOnInit() {
        super.ngOnInit();
        this.setLocale(this.initialLocale);
    }

    setLocale(locale: Locale) {
        this.currentLocale = locale;
        this.translateService.use(locale.id);
        document.documentElement.lang = locale.id;
        localStorage.setItem(LOCALE_ID, locale.id);
    }
}
