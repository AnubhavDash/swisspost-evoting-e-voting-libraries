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
import { TestBed } from '@angular/core/testing';
import { DomSanitizer } from '@angular/platform-browser';
import { RichTextPipe, parseAndRender, sanitizeAnchorTag } from './rich-text.pipe';

describe('RichTextPipe', () => {
    let pipe: RichTextPipe;

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [RichTextPipe],
            providers: [
                RichTextPipe,
                {
                    provide: DomSanitizer,
                    useValue: {
                        sanitize: (_ctx: unknown, val: string) => val,
                        bypassSecurityTrustHtml: (val: string) => val,
                    },
                },
            ],
        });
        pipe = TestBed.inject(RichTextPipe);
    });

    it('create an instance of the Pipe', () => {
        expect(pipe).toBeTruthy();
    });

    it('returns empty string for undefined input', () => {
        expect(pipe.transform(undefined)).toBe('');
    });

    it('returns empty string for empty string input', () => {
        expect(pipe.transform('')).toBe('');
    });

    it('renders plain text without any markup unchanged', () => {
        expect(pipe.transform('Simple question text')).toBe('Simple question text');
    });
});

describe('parseAndRender – inline constructs', () => {
    it('renders [b]text[/b] as bold', () => {
        expect(parseAndRender('[b]bold[/b]')).toBe('<b>bold</b>');
    });

    it('renders [i]text[/i] as italic', () => {
        expect(parseAndRender('[i]italic[/i]')).toBe('<i>italic</i>');
    });

    it('renders [sub]text[/sub] as subscript', () => {
        expect(parseAndRender('[sub]2[/sub]')).toBe('<sub>2</sub>');
    });

    it('renders [sup]text[/sup] as superscript', () => {
        expect(parseAndRender('[sup]1st[/sup]')).toBe('<sup>1st</sup>');
    });

    it('renders nested inline tags', () => {
        expect(parseAndRender('[b][i]bold italic[/i][/b]')).toBe('<b><i>bold italic</i></b>');
    });
});

describe('parseAndRender – block constructs (allowBlocks: true)', () => {
    it('renders [br] as a line break', () => {
        expect(parseAndRender('Line one[br]Line two', false, true)).toBe('Line one<br>Line two');
    });

    it('renders [ul][li]item[/li][/ul] as an unordered list', () => {
        expect(parseAndRender('[ul][li]item[/li][/ul]', false, true)).toBe(
            '<ul><li>item</li></ul>',
        );
    });

    it('renders [ol][li]item[/li][/ol] as an ordered list', () => {
        expect(parseAndRender('[ol][li]item[/li][/ol]', false, true)).toBe(
            '<ol><li>item</li></ol>',
        );
    });

    it('renders multiple list items', () => {
        expect(parseAndRender('[ul][li]A[/li][li]B[/li][/ul]', false, true)).toBe(
            '<ul><li>A</li><li>B</li></ul>',
        );
    });

    it('renders nested lists', () => {
        expect(parseAndRender('[ul][li]A[ul][li]A1[/li][/ul][/li][/ul]', false, true)).toBe(
            '<ul><li>A<ul><li>A1</li></ul></li></ul>',
        );
    });

    it('renders bold text inside a list item', () => {
        expect(parseAndRender('[ul][li][b]bold[/b][/li][/ul]', false, true)).toBe(
            '<ul><li><b>bold</b></li></ul>',
        );
    });
});

describe('parseAndRender – block tags disabled by default', () => {
    it('renders [br] as plain text when allowBlocks is false', () => {
        expect(parseAndRender('text[br]more')).toBe('text[br]more');
    });

    it('renders [ul][li]item[/li][/ul] as plain text when allowBlocks is false', () => {
        expect(parseAndRender('[ul][li]item[/li][/ul]')).toBe('[ul][li]item[/li][/ul]');
    });
});

describe('parseAndRender – unknown bracket tokens rendered as plain text (BR_Rendering_2)', () => {
    it('keeps an unknown opening tag as plain text', () => {
        expect(parseAndRender('[h1]heading[/h1]')).toBe('[h1]heading[/h1]');
    });

    it('keeps [img] as plain text', () => {
        expect(parseAndRender('[img]')).toBe('[img]');
    });

    it('keeps [a] link tag as plain text', () => {
        expect(parseAndRender('[a]link[/a]')).toBe('[a]link[/a]');
    });

    it('renders surrounding valid markup while keeping unknown tag as plain text', () => {
        expect(parseAndRender('[b]text[/b][foo]bar[/foo]')).toBe('<b>text</b>[foo]bar[/foo]');
    });
});

describe('parseAndRender – malformed markup returns escaped plain text (BR_Rendering_3)', () => {
    it('returns escaped text for an unclosed tag', () => {
        expect(parseAndRender('[b]unclosed')).toBe('[b]unclosed');
    });

    it('returns escaped text for a close tag without matching open tag', () => {
        expect(parseAndRender('text[/b]')).toBe('text[/b]');
    });

    it('returns escaped text for incorrectly nested tags', () => {
        expect(parseAndRender('[b][i]text[/b][/i]')).toBe('[b][i]text[/b][/i]');
    });

    it('returns escaped text for an unknown closing tag that has no open counterpart', () => {
        expect(parseAndRender('[b]text[/i]')).toBe('[b]text[/i]');
    });

    it('escapes HTML in malformed markup', () => {
        expect(parseAndRender('[b]<script>alert(1)</script>')).toBe(
            '[b]&lt;script&gt;alert(1)&lt;/script&gt;',
        );
    });
});

describe('parseAndRender – literal HTML is never interpreted (BR_Rendering_4)', () => {
    it('escapes a literal <b> tag to plain text', () => {
        expect(parseAndRender('<b>bold</b>')).toBe('&lt;b&gt;bold&lt;/b&gt;');
    });

    it('escapes <script> tags', () => {
        expect(parseAndRender('<script>alert(1)</script>')).toBe(
            '&lt;script&gt;alert(1)&lt;/script&gt;',
        );
    });

    it('escapes <img src=...> to plain text', () => {
        expect(parseAndRender('<img src="x" onerror="alert(1)">')).toBe(
            '&lt;img src=&quot;x&quot; onerror=&quot;alert(1)&quot;&gt;',
        );
    });

    it('escapes & characters', () => {
        expect(parseAndRender('A & B')).toBe('A &amp; B');
    });
});

describe('parseAndRender – attributes in bracket constructs are ignored (BR_Rendering_5)', () => {
    it('renders [b class="x"]text[/b] as bold without attributes', () => {
        expect(parseAndRender('[b class="x"]text[/b]')).toBe('<b>text</b>');
    });
});

describe('RichTextPipe – integration with DomSanitizer', () => {
    let pipe: RichTextPipe;

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [RichTextPipe],
            providers: [
                RichTextPipe,
                {
                    provide: DomSanitizer,
                    useValue: {
                        sanitize: (_ctx: unknown, val: string) => val,
                        bypassSecurityTrustHtml: (val: string) => val,
                    },
                },
            ],
        });
        pipe = TestBed.inject(RichTextPipe);
    });

    it('falls back to escaped plain text when markup is malformed', () => {
        const result = pipe.transform('[b]unclosed', { allowLinks: false });
        expect(result).toBe('[b]unclosed');
    });

    it('renders valid bracket markup through the pipe (inline)', () => {
        const result = pipe.transform('[b]bold[/b]', { allowLinks: false });
        expect(result).toBe('<b>bold</b>');
    });

    it('renders valid block markup through the pipe', () => {
        const result = pipe.transform('[ul][li]item[/li][/ul]', { allowBlocks: true });
        expect(result).toBe('<ul><li>item</li></ul>');
    });

    it('escapes literal HTML through the pipe', () => {
        const result = pipe.transform('<b>bold</b>', { allowLinks: false });
        expect(result).toBe('&lt;b&gt;bold&lt;/b&gt;');
    });

    it('falls back to escaped plain text for malformed markup and preserves the original text', () => {
        const result = pipe.transform('[b]text[/i]', { allowLinks: false });
        expect(result).toBe('[b]text[/i]');
    });
});

describe('sanitizeAnchorTag', () => {
    it('returns a sanitised anchor with href', () => {
        expect(sanitizeAnchorTag('href="https://example.com"', 'click')).toBe(
            '<a href="https://example.com">click</a>',
        );
    });

    it('preserves target and title attributes', () => {
        expect(
            sanitizeAnchorTag(
                'href="https://example.com" target="_blank" title="Example"',
                'click',
            ),
        ).toBe(
            '<a href="https://example.com" target="_blank" title="Example" rel="noopener noreferrer">click</a>',
        );
    });

    it('enforces rel="noopener noreferrer" when target="_blank"', () => {
        const result = sanitizeAnchorTag('href="https://example.com" target="_blank"', 'click');
        expect(result).toContain('rel="noopener noreferrer"');
    });

    it('strips disallowed attributes like onclick', () => {
        expect(sanitizeAnchorTag('href="https://example.com" onclick="alert(1)"', 'click')).toBe(
            '<a href="https://example.com">click</a>',
        );
    });

    it('strips disallowed attributes like class and style', () => {
        expect(
            sanitizeAnchorTag('href="https://example.com" class="x" style="color:red"', 'click'),
        ).toBe('<a href="https://example.com">click</a>');
    });

    it('returns null for javascript: protocol', () => {
        expect(sanitizeAnchorTag('href="javascript:alert(1)"', 'click')).toBeNull();
    });

    it('returns null for data: protocol', () => {
        expect(
            sanitizeAnchorTag('href="data:text/html,<script>alert(1)</script>"', 'click'),
        ).toBeNull();
    });

    it('returns null for vbscript: protocol', () => {
        expect(sanitizeAnchorTag('href="vbscript:msgbox"', 'click')).toBeNull();
    });

    it('returns null for javascript: with mixed case', () => {
        expect(sanitizeAnchorTag('href="JavaScript:alert(1)"', 'click')).toBeNull();
    });

    it('returns null when href is missing', () => {
        expect(sanitizeAnchorTag('title="no link"', 'click')).toBeNull();
    });

    it('escapes HTML in link content to prevent XSS', () => {
        expect(
            sanitizeAnchorTag('href="https://example.com"', '<img src=x onerror=alert(1)>'),
        ).toBe('<a href="https://example.com">&lt;img src=x onerror=alert(1)&gt;</a>');
    });

    it('escapes script tags in link content', () => {
        expect(sanitizeAnchorTag('href="https://example.com"', '<script>alert(1)</script>')).toBe(
            '<a href="https://example.com">&lt;script&gt;alert(1)&lt;/script&gt;</a>',
        );
    });

    it('escapes double quotes in single-quoted attribute values to prevent attribute breakout', () => {
        expect(sanitizeAnchorTag('href=\'x" onclick="alert(1)\'', 'click')).toBe(
            '<a href="x&quot; onclick=&quot;alert(1)">click</a>',
        );
    });
});

describe('parseAndRender – allowLinks', () => {
    it('renders an anchor tag when allowLinks is true', () => {
        expect(parseAndRender('Click <a href="https://example.com">here</a>', true)).toBe(
            'Click <a href="https://example.com">here</a>',
        );
    });

    it('escapes anchor tags when allowLinks is false', () => {
        expect(parseAndRender('Click <a href="https://example.com">here</a>', false)).toBe(
            'Click &lt;a href=&quot;https://example.com&quot;&gt;here&lt;/a&gt;',
        );
    });

    it('preserves target="_blank" and adds rel="noopener noreferrer"', () => {
        const result = parseAndRender(
            '<a href="https://example.com" target="_blank">link</a>',
            true,
        );
        expect(result).toBe(
            '<a href="https://example.com" target="_blank" rel="noopener noreferrer">link</a>',
        );
    });

    it('strips dangerous attributes from links', () => {
        expect(
            parseAndRender('<a href="https://example.com" onclick="alert(1)">link</a>', true),
        ).toBe('<a href="https://example.com">link</a>');
    });

    it('escapes links with javascript: href even when allowLinks is true', () => {
        expect(parseAndRender('<a href="javascript:alert(1)">xss</a>', true)).toBe(
            '&lt;a href=&quot;javascript:alert(1)&quot;&gt;xss&lt;/a&gt;',
        );
    });

    it('renders links alongside bracket markup', () => {
        expect(parseAndRender('[b]bold[/b] <a href="https://example.com">link</a>', true)).toBe(
            '<b>bold</b> <a href="https://example.com">link</a>',
        );
    });

    it('escapes non-anchor HTML tags even when allowLinks is true', () => {
        expect(parseAndRender('<img src="x"> <a href="https://example.com">link</a>', true)).toBe(
            '&lt;img src=&quot;x&quot;&gt; <a href="https://example.com">link</a>',
        );
    });

    it('renders multiple links', () => {
        const input = '<a href="https://a.com">A</a> and <a href="https://b.com">B</a>';
        expect(parseAndRender(input, true)).toBe(
            '<a href="https://a.com">A</a> and <a href="https://b.com">B</a>',
        );
    });

    it('strips placeholder delimiters to prevent placeholder collision', () => {
        const input = '\uE000LINK0\uE000 <a href="https://example.com">real</a>';
        expect(parseAndRender(input, true)).toBe('LINK0 <a href="https://example.com">real</a>');
    });

    it('escapes HTML inside link content when allowLinks is true', () => {
        expect(
            parseAndRender('<a href="https://example.com"><img src=x onerror=alert(1)></a>', true),
        ).toBe('<a href="https://example.com">&lt;img src=x onerror=alert(1)&gt;</a>');
    });
});

describe('RichTextPipe – integration with allowLinks', () => {
    let pipe: RichTextPipe;

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [RichTextPipe],
            providers: [
                RichTextPipe,
                {
                    provide: DomSanitizer,
                    useValue: {
                        sanitize: (_ctx: unknown, val: string) => val,
                        bypassSecurityTrustHtml: (val: string) => val,
                    },
                },
            ],
        });
        pipe = TestBed.inject(RichTextPipe);
        const result = pipe.transform('<a href="https://example.com">click</a>', {
            allowLinks: true,
        });
        expect(result).toBe('<a href="https://example.com">click</a>');
    });

    it('escapes links through the pipe when allowLinks is false', () => {
        const result = pipe.transform('<a href="https://example.com">click</a>', {
            allowLinks: false,
        });
        expect(result).toBe('&lt;a href=&quot;https://example.com&quot;&gt;click&lt;/a&gt;');
    });

    it('renders links with bold text through the pipe', () => {
        const result = pipe.transform('[b]bold[/b] <a href="https://example.com">link</a>', {
            allowLinks: true,
        });
        expect(result).toBe('<b>bold</b> <a href="https://example.com">link</a>');
    });

    it('blocks javascript: links through the pipe', () => {
        const result = pipe.transform('<a href="javascript:alert(1)">xss</a>', {
            allowLinks: true,
        });
        expect(result).toBe('&lt;a href=&quot;javascript:alert(1)&quot;&gt;xss&lt;/a&gt;');
    });
});
