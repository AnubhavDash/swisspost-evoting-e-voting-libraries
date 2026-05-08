/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
import {Pipe, PipeTransform, SecurityContext, inject} from '@angular/core';
import {DomSanitizer} from '@angular/platform-browser';
import {marked, Renderer, Tokens} from 'marked';

interface MarkdownOption {
	allowLinks: boolean;
	allowBlock: boolean;
}

@Pipe({
	name: 'markdown',
	standalone: true
})
export class MarkdownPipe implements PipeTransform {
	private readonly sanitizer = inject(DomSanitizer);


	transform(
		value: string | undefined,
		markdownOption: MarkdownOption = {allowLinks: true, allowBlock: false}
	): string {
		if (!value || !window) {
			return '';
		}

		marked.setOptions({renderer: new RestrictedRenderer(markdownOption)});

		const parsedValue = markdownOption.allowBlock
			? marked.parse(value)
			: marked.parseInline(value);

		return this.sanitizer.sanitize(SecurityContext.HTML, parsedValue) ?? '';
	}
}

class RestrictedRenderer extends Renderer {
	denyList = ['image', 'paragraph'];

	constructor(markdownOption: MarkdownOption) {
		super();

		if (!markdownOption.allowLinks) this.denyList.push('link');

		this.denyList.forEach((deniedToken) => {
			Object.assign(this, {
				[deniedToken]: (text: Tokens.Text | Tokens.Escape) => super.text(text),
			});
		});
	}
}
