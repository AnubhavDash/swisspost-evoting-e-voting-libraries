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
import { CommonModule } from '@angular/common';
import localeDeCH from '@angular/common/locales/de-CH';
import localeEnCH from '@angular/common/locales/en-CH';
import localeFrCH from '@angular/common/locales/fr-CH';
import localeItCH from '@angular/common/locales/it-CH';
import localeRm from '@angular/common/locales/rm';
import {
    ChangeDetectionStrategy,
    Component,
    DestroyRef,
    EventEmitter,
    inject,
    Input,
    OnChanges,
    OnInit,
    Output,
    SimpleChanges,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NgbCollapseModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { TranslateTextPipe } from '../../pipes/translate-text/translate-text.pipe';
import { ExternalHeaderConfiguration } from '../../types/external-header-configuration';
import { Locale } from '../../types/locale';
import { SkipLink } from '../../types/skip-link';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { LabelledComponent } from '../../utilities/labels/labelled.directive';
import labels from './external-header.labels.json';

const LOCALE_ID = 'ev.language';

@Component({
    selector: 'ev-external-header',
    standalone: true,
    imports: [
        CommonModule,
        RouterLink,
        NgbCollapseModule,
        TranslateModule,
        LabelPipe,
        TranslateTextPipe,
    ],
    templateUrl: './external-header.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [LabelService],
})
export class ExternalHeaderComponent extends LabelledComponent implements OnInit, OnChanges {
    @Input({ required: true }) configuration?: ExternalHeaderConfiguration;
    // Default supported languages: [de, fr, it, rm, en]
    @Input({ required: false }) appLocales: Locale[] = [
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
            id: 'rm',
            name: 'Rumantsch',
            data: localeRm,
        },
        {
            id: 'en',
            name: 'English',
            data: localeEnCH,
        },
    ];
    @Input({ required: false }) skipLinks: SkipLink[] = [];

    @Output() languageChange = new EventEmitter<string>();

    currentLocaleId!: (typeof this.appLocales)[number]['id'];
    override labels = labels;
    isCollapsed = true;
    currentRoute = '.';

    private readonly destroyRef = inject(DestroyRef);
    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly translateService = inject(TranslateService);

    constructor() {
        super();

        this.route.fragment.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(fragment => {
            this.currentRoute = this.router.url.replace(new RegExp(`#${fragment}$`), '');
        });
    }

    ngOnChanges(changes: SimpleChanges) {
        if ('configuration' in changes) {
            const logoTitles = this.configuration?.logo.title;
            if (
                logoTitles &&
                Object.keys(logoTitles)
                    .map(k => k.toLowerCase())
                    .includes(this.currentLocale.id)
            )
                return;

            console.warn('[ev-external-header] No logo title found for current locale');
        }
    }

    override ngOnInit() {
        super.ngOnInit();
        this.setLocale(this.currentLocale);
    }

    setLocale(locale: Locale) {
        this.currentLocaleId = locale.id;
        this.translateService.use(locale.id);
        document.documentElement.lang = locale.id;
        localStorage.setItem(LOCALE_ID, locale.id);
        this.languageChange.emit(locale.id);
    }

    private get currentLocale(): Locale {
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
}
