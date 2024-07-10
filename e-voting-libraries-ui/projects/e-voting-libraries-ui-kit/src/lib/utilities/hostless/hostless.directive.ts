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
      throw new Error('[NoHostComponent] No template found! You must manually wrap the HTML content in a `<ng-template>` element.');
    }

    this.viewContainerRef.createEmbeddedView(this.templateRef);
  }

  ngAfterViewChecked() {
    this.changeDetectorRef.detectChanges();
  }
}
