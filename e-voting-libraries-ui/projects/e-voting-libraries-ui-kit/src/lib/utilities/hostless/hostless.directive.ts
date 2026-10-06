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
import {
    AfterViewChecked,
    AfterViewInit,
    ChangeDetectorRef,
    Directive,
    ElementRef,
    inject,
    TemplateRef,
    ViewChild,
    ViewContainerRef,
} from '@angular/core';

/**
 * @description
 * A class that causes a component to render without a host element
 */
@Directive()
export class HostlessComponent implements AfterViewInit, AfterViewChecked {
    @ViewChild(TemplateRef) protected templateRef!: TemplateRef<{}>;
    protected readonly viewContainerRef = inject(ViewContainerRef);
    protected readonly changeDetectorRef = inject(ChangeDetectorRef);
    protected readonly el = inject(ElementRef);

    ngAfterViewInit() {
        const templateEl = this.templateRef.elementRef.nativeElement as HTMLElement;
        if (templateEl.parentElement !== this.el.nativeElement) {
            throw new Error(
                '[NoHostComponent] No template found! You must manually wrap the HTML content in a `<ng-template>` element.',
            );
        }

        this.viewContainerRef.createEmbeddedView(this.templateRef);
    }

    ngAfterViewChecked() {
        this.changeDetectorRef.detectChanges();
    }
}
