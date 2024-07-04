/*
 * (c) Copyright 2024 Swiss Post Ltd.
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
import { DestroyRef, ElementRef, inject, Injectable } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { TranslateService } from '@ngx-translate/core';
import { filter, map, Observable, startWith } from 'rxjs';

@Injectable({
	providedIn: 'root'
})
export class LabelService {
	componentSelector: string | null = null;
	private languageChanges$: Observable<string>;

	constructor(
		private readonly translate: TranslateService,
	) {
		this.languageChanges$ = this.translate.onLangChange.pipe(
			map(languageChange => languageChange.lang),
			startWith(this.translate.currentLang || this.translate.defaultLang),
			takeUntilDestroyed(),
		);
	}

	register(labels: Record<string, object>): void {
		const el = inject(ElementRef<HTMLElement>);
		const destroyRef = inject(DestroyRef);

		// save the component selector to use it in the label pipe
		this.componentSelector = el.nativeElement.tagName.toLowerCase();
		destroyRef.onDestroy(() => this.componentSelector = null)

		// add the component labels to the app translations using the current language
		this.languageChanges$.pipe(
			filter(language => language in labels),
		).subscribe(language => {
			if (!this.componentSelector) return;
			this.translate.setTranslation(language, { [this.componentSelector]: labels[language] }, true);
		});
	}

	getLabelFrom<T>(data: Record<string, T>): Observable<T> {
		return this.languageChanges$.pipe(
			map(currentLanguage => data[currentLanguage] ?? data[this.translate.defaultLang])
		);
	}
}
