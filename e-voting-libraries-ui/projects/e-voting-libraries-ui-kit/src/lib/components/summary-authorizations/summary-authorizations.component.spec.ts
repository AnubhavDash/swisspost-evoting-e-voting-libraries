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
import { MockPipe, MockProvider } from 'ng-mocks';
import { TranslateService } from '@ngx-translate/core';
import { LabelPipe } from '../../utilities/labels/label.pipe';
import { LabelService } from '../../utilities/labels/label.service';
import { SummaryAuthorizationsComponent } from './summary-authorizations.component';

describe('SummaryAuthorizationsComponent', () => {
    let component: SummaryAuthorizationsComponent;
    let fixture: ComponentFixture<SummaryAuthorizationsComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [SummaryAuthorizationsComponent, MockPipe(LabelPipe)],
            providers: [MockProvider(TranslateService)],
        })
            .overrideProvider(LabelService, MockProvider(LabelService))
            .compileComponents();

        fixture = TestBed.createComponent(SummaryAuthorizationsComponent);
        component = fixture.componentInstance;

        component.authorizations = [];
        component.headingLevel = 2 as any;

        // Prevent hostless base class lifecycle hooks from running in isolation
        component.ngAfterViewInit = () => {};
        component.ngAfterViewChecked = () => {};
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
