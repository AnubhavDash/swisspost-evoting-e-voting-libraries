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
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ProgressbarComponent } from './progressbar.component';

describe('ProgressComponent', () => {
    let component: ProgressbarComponent;
    let fixture: ComponentFixture<ProgressbarComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ProgressbarComponent],
        }).compileComponents();

        fixture = TestBed.createComponent(ProgressbarComponent);
        component = fixture.componentInstance;
        component.value = 50;
        component.label = 'Test';
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
