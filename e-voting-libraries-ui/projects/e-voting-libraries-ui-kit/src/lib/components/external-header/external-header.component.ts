/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
import {Component, DestroyRef, EventEmitter, inject, Input, OnChanges, Output, SimpleChanges} from '@angular/core';
import {CommonModule} from "@angular/common";
import localeDeCH from '@angular/common/locales/de-CH';
import localeFrCH from '@angular/common/locales/fr-CH';
import localeItCH from '@angular/common/locales/it-CH';
import localeRm from '@angular/common/locales/rm';
import {NgbCollapseModule} from "@ng-bootstrap/ng-bootstrap";
import {ActivatedRoute, Router, RouterLink} from "@angular/router";
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";
import {LabelPipe} from "../../utilities/labels/label.pipe";
import {LabelService} from "../../utilities/labels/label.service";
import {LabelledComponent} from "../../utilities/labels/labelled.directive";
import {ExternalHeaderConfiguration} from "../../types/external-header-configuration";
import {Locale} from "../../types/locale";
import {SkipLink} from "../../types/skip-link";
import labels from './external-header.labels.json';

@Component({
  selector: 'ev-external-header',
  standalone: true,
  imports: [CommonModule, RouterLink, NgbCollapseModule, LabelPipe],
  templateUrl: './external-header.component.html',
  providers: [LabelService]
})
export class ExternalHeaderComponent extends LabelledComponent implements OnChanges {
  @Input({required: true}) currentLocaleId!: (typeof this.appLocales)[number]['id'];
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
      id: 'rm',
      name: 'Rumantsch',
      data: localeRm,
    }
  ];
  @Input({required: true}) skipLinks!: SkipLink[];
  @Input() configuration?: ExternalHeaderConfiguration;

  @Output() languageChange = new EventEmitter<string>();

  override labels = labels;
  isCollapsed = true;
  currentRoute = '.';

  private destroyRef = inject(DestroyRef);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  constructor() {
    super();

    this.route.fragment
      .pipe(
        takeUntilDestroyed(this.destroyRef)
      ).subscribe(fragment => {
        this.currentRoute = this.router.url.replace(new RegExp(`#${fragment}$`), '')
      });
  }

  ngOnChanges(changes: SimpleChanges) {
    if ('configuration' in changes || 'currentLocaleId' in changes) {
      const logoTitles = this.configuration?.logo.title;
      if (logoTitles && this.currentLocaleId in logoTitles) return;

      console.warn('[ev-external-header] No logo title found for current locale');
    }
  }
}
