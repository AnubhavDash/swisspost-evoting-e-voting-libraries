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
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MockProvider } from 'ng-mocks';
import { of } from 'rxjs';
import { LabelPipe } from './label.pipe';
import { LabelService } from './label.service';

const componentSelector = 'my-component';
const labelKey = 'label-key';
const expectedLabel = 'Expected Label';

@Component({
    template: '{{ labelKey | label }}',
    imports: [LabelPipe],
})
class HostComponent {
    readonly labelKey = labelKey;
}

describe('LabelPipe', () => {
    let label: HTMLElement;
    let labelService: LabelService;
    let fixture: ComponentFixture<HostComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [HostComponent, LabelPipe, TranslateModule.forRoot()],
            providers: [MockProvider(LabelService)],
        }).compileComponents();

        const translateService = TestBed.inject(TranslateService);
        vi.spyOn(translateService, 'get').mockImplementation((key: string | string[]) =>
            of(key === `${componentSelector}.${labelKey}` ? expectedLabel : key),
        );

        fixture = TestBed.createComponent(HostComponent);
        label = fixture.debugElement.nativeElement;
        labelService = TestBed.inject(LabelService);
    });

    it('should return an empty string if the component selector is not defined', () => {
        labelService.componentSelector = null;

        fixture.detectChanges();

        expect(label.textContent).toBe('');
    });

    it('should return the expected label if the component selector is defined', () => {
        labelService.componentSelector = componentSelector;

        fixture.detectChanges();

        expect(label.textContent).toBe(expectedLabel);
    });
});
