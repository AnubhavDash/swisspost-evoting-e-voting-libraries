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
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';

import { HostlessComponent } from './hostless.directive';

@Component({
    selector: 'child-with-host',
    template: ` <p id="child-with-host">Some Content</p> `,
    standalone: true,
})
class ChildWithHostComponent {}

@Component({
    selector: 'child-without-host',
    template: `
        <ng-template>
            <p id="child-without-host">Some Content</p>
        </ng-template>
    `,
    standalone: true,
})
class ChildWithoutHostComponent extends HostlessComponent {}

@Component({
    template: `
        <child-with-host></child-with-host>
        <child-without-host></child-without-host>
    `,
    imports: [ChildWithHostComponent, ChildWithoutHostComponent],
    standalone: true,
})
class ParentComponent {}

describe('NoHostComponent', () => {
    let component: ParentComponent;
    let fixture: ComponentFixture<ParentComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ParentComponent],
        }).compileComponents();

        fixture = TestBed.createComponent(ParentComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should show basic components with a host', () => {
        const { parent } = fixture.debugElement.query(By.css('#child-with-host'));
        expect(parent && parent.nativeElement.localName).toBe('child-with-host');
    });

    it('should show components extending NoHostComponent without  a host', () => {
        const { parent } = fixture.debugElement.query(By.css('#child-without-host'));
        expect(parent && parent.nativeElement.localName).not.toBe('child-without-host');
    });
});
