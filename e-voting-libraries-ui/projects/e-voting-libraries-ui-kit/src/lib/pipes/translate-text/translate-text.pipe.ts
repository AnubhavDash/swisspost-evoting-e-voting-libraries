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
import { ChangeDetectorRef, inject, Pipe, PipeTransform } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { TranslateService } from '@ngx-translate/core';
import { map, startWith } from 'rxjs';
import { TranslatableText } from '../../types/translatable-text';

@Pipe({
    name: 'translateText',
    pure: false,
    standalone: true,
})
export class TranslateTextPipe implements PipeTransform {
    private readonly translate = inject(TranslateService);
    private readonly changeDetectorRef = inject(ChangeDetectorRef, { optional: true });

    private currentLang!: string;

    constructor() {
        this.translate.onLangChange
            .pipe(
                map(langChange => langChange.lang),
                startWith(this.translate.getCurrentLang()),
                takeUntilDestroyed(),
            )
            .subscribe(currentLang => {
                this.currentLang = currentLang;
                this.changeDetectorRef?.markForCheck();
            });
    }

    transform(value: TranslatableText, defaultLang?: string): string {
        const currentLang = this.currentLang.toUpperCase();
        if (currentLang in value) return value[currentLang as keyof typeof value] as string;

        const defaultLangUpperCase = defaultLang ? defaultLang.toUpperCase() : 'DE';
        if (defaultLangUpperCase in value)
            return value[defaultLangUpperCase as keyof typeof value] as string;

        return '';
    }
}
