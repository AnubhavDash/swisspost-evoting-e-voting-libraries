import {Component, DestroyRef, EventEmitter, inject, Input, OnChanges, OnInit, Output, SimpleChanges} from '@angular/core';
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
