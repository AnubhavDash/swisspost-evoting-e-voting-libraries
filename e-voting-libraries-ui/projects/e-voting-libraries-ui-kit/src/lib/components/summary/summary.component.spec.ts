/*
 * (c) Copyright 2024 Swiss Post Ltd.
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
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {MockComponent} from 'ng-mocks';
import {SummaryElectionEventComponent} from '../summary-election-event/summary-election-event.component';
import {SummaryElectionGroupComponent} from '../summary-election-group/summary-election-group.component';
import {SummaryAuthorizationsComponent} from "../summary-authorizations/summary-authorizations.component";
import {SummaryElectoralBoardComponent} from '../summary-electoral-board/summary-electoral-board.component';
import {SummaryVoteComponent} from '../summary-vote/summary-vote.component';
import {SummaryComponent} from './summary.component';

describe('SummaryComponent', () => {
	let component: SummaryComponent;
	let fixture: ComponentFixture<SummaryComponent>;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				SummaryComponent,
				MockComponent(SummaryElectionEventComponent),
				MockComponent(SummaryElectoralBoardComponent),
				MockComponent(SummaryAuthorizationsComponent),
				MockComponent(SummaryVoteComponent),
				MockComponent(SummaryElectionGroupComponent),
			]
		})
			.compileComponents();

		fixture = TestBed.createComponent(SummaryComponent);
		component = fixture.componentInstance;
		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});
});
