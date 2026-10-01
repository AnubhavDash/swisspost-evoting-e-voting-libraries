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
import { MockProvider } from 'ng-mocks';
import { TranslateService } from '@ngx-translate/core';
import { ActivatedRoute, Router } from '@angular/router';
import { of } from 'rxjs';
import { LabelService } from '../../utilities/labels/label.service';

import { ExternalHeaderComponent } from './external-header.component';

describe('ExternalHeaderComponent', () => {
    let component: ExternalHeaderComponent;
    let fixture: ComponentFixture<ExternalHeaderComponent>;

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ExternalHeaderComponent],
            providers: [
                MockProvider(TranslateService),
                MockProvider(ActivatedRoute, { queryParams: of({}), fragment: of(null) }),
                MockProvider(Router),
            ],
        })
            .overrideProvider(LabelService, MockProvider(LabelService))
            .compileComponents();

        fixture = TestBed.createComponent(ExternalHeaderComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });
});
