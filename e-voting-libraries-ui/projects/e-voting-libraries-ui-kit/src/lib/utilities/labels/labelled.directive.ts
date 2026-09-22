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
import { inject, OnInit } from '@angular/core';
import { HostlessComponent } from '../hostless/hostless.directive';
import { LabelService } from './label.service';

// Since a class cannot extend multiple classes, we use typescript mixins to merge classes together
// https://www.typescriptlang.org/docs/handbook/mixins.html

export type Constructor<T = {}> = new (...args: any[]) => T;

function Labelled<TBase extends Constructor>(Base: TBase) {
    return class extends Base implements OnInit {
        readonly labelService = inject(LabelService);
        readonly labels?: Record<string, any>;

        ngOnInit() {
            if (this.labels) this.labelService.register(this.labels);
        }
    };
}

/**
 * @description
 * A class that makes labels available for a component
 *
 * @usageNotes
 * Extend the class and override the `labels` property with the component labels
 */
export const LabelledComponent = Labelled(class {});

/**
 * @description
 * A class that makes labels available for a component with no host
 *
 * @usageNotes
 * Extend the class and override the `labels` property with the component labels
 */
export const LabelledHostlessComponent = Labelled(HostlessComponent);
