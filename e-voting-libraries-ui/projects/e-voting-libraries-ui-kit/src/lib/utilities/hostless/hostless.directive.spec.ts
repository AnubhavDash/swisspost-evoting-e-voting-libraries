import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';

import { HostlessComponent } from './hostless.directive';

@Component({
  selector: 'child-with-host',
  template: `
    <p id="child-with-host">Some Content</p>
  `,
  standalone: true
})
class ChildWithHostComponent {}

@Component({
  selector: 'child-without-host',
  template: `
    <ng-template>
        <p id="child-without-host">Some Content</p>
    </ng-template>
  `,
  standalone: true
})
class ChildWithoutHostComponent extends HostlessComponent {}

@Component({
  template: `
    <child-with-host></child-with-host>
    <child-without-host></child-without-host>
  `,
  imports: [ChildWithHostComponent, ChildWithoutHostComponent],
  standalone: true
})
class ParentComponent {}

describe('NoHostComponent', () => {
  let component: ParentComponent;
  let fixture: ComponentFixture<ParentComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ParentComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(ParentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should show basic components with a host', () => {
    const {parent } = fixture.debugElement.query(By.css('#child-with-host'));
    expect(parent && parent.nativeElement.localName).toBe('child-with-host');
  });

  it('should show components extending NoHostComponent without  a host', () => {
    const {parent } = fixture.debugElement.query(By.css('#child-without-host'));
    expect(parent && parent.nativeElement.localName).not.toBe('child-without-host');
  });
});
