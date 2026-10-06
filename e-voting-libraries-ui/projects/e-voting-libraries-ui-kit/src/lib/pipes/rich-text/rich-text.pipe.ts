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
import { Pipe, PipeTransform, inject } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';

interface RichTextOption {
    allowLinks: boolean;
    allowBlocks: boolean;
}

const DEFAULT_RICH_TEXT_OPTION: RichTextOption = { allowLinks: false, allowBlocks: false };

// Allowed tags
const INLINE_TAGS = new Set(['b', 'i', 'sub', 'sup']);
const BLOCK_TAGS = new Set(['ul', 'ol', 'li', 'br']);
const VOID_TAGS = new Set(['br']); // self-closing, no matching close tag

// Attributes allowed on <a> tags.
const ALLOWED_LINK_ATTRS = new Set(['href', 'target', 'title', 'rel']);
// Protocols that are never allowed in href values.
const DANGEROUS_HREF_VALUES = /^\s*(javascript|data|vbscript)\s*:/i;

// Delimiter for link placeholders — a Unicode Private Use Area character
// that will never appear in real content.
const PLACEHOLDER_DELIMITER = '\uE000';

interface Token {
    type: 'open' | 'close' | 'void' | 'text';
    tag?: string;
    value?: string;
}

/**
 * Sanitizes a single `<a …>…</a>` match.
 *
 * Only the attributes listed in ALLOWED_LINK_ATTRS are kept.
 * If the href uses a dangerous protocol the entire tag is escaped to plain text.
 * When target="_blank" is present, rel="noopener noreferrer" is enforced.
 */
function sanitizeAnchorTag(openTag: string, content: string): string | null {
    const attrRegex = /([a-z][a-z0-9-]*)\s*=\s*(?:"([^"]*)"|'([^']*)')/gi;
    const attrs: Record<string, string> = {};
    let attrMatch: RegExpExecArray | null;

    while ((attrMatch = attrRegex.exec(openTag)) !== null) {
        const name = attrMatch[1].toLowerCase();
        const val = attrMatch[2] ?? attrMatch[3];
        if (ALLOWED_LINK_ATTRS.has(name)) {
            attrs[name] = val;
        }
    }

    if (!attrs['href'] || DANGEROUS_HREF_VALUES.test(attrs['href'])) {
        return null; // unsafe – caller will escape
    }

    if (attrs['target'] === '_blank') {
        attrs['rel'] = 'noopener noreferrer';
    }

    const attrStr = Object.entries(attrs)
        .map(([k, v]) => `${k}="${v.replaceAll('"', '&quot;')}"`)
        .join(' ');

    return `<a ${attrStr}>${escapeHtml(content)}</a>`;
}

/** Escapes HTML special characters to prevent injection. */
function escapeHtml(text: string): string {
    return text
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;');
}

/** Extracts and sanitizes <a> tags, replacing them with delimited placeholders. */
function extractLinks(value: string): { text: string; linkPlaceholders: string[] } {
    const placeholders: string[] = [];
    const text = value.replaceAll(
        /<a\s([^>]*)>([\s\S]*?)<\/a>/gi,
        (_match, attrs: string, content: string) => {
            const sanitized = sanitizeAnchorTag(attrs, content);
            if (sanitized === null) {
                return _match;
            }
            const idx = placeholders.length;
            placeholders.push(sanitized);
            return `${PLACEHOLDER_DELIMITER}LINK${idx}${PLACEHOLDER_DELIMITER}`;
        },
    );
    return { text, linkPlaceholders: placeholders };
}

/** Restore links placeholders */
function restoreLinks(text: string, placeholders: string[]): string {
    const placeholderPattern = new RegExp(
        String.raw`${PLACEHOLDER_DELIMITER}LINK(\d+)${PLACEHOLDER_DELIMITER}`,
        'g',
    );
    return text.replaceAll(placeholderPattern, (_m, idx) => placeholders[Number(idx)]);
}

/** Classifies a single bracket regex match into a Token. */
function classifyBracket(match: RegExpExecArray, allowedTags: Set<string>): Token {
    const inner = match[1].toLowerCase();
    const isClose = inner.startsWith('/');
    const tagName = isClose ? inner.slice(1) : inner;

    if (!allowedTags.has(tagName)) {
        return { type: 'text', value: match[0] };
    }
    if (!isClose && VOID_TAGS.has(tagName)) {
        return { type: 'void', tag: tagName };
    }
    return isClose ? { type: 'close', tag: tagName } : { type: 'open', tag: tagName };
}

/** Splits escaped text into a sequence of bracket tokens and text nodes. */
function tokenize(escaped: string, allowedTags: Set<string>): Token[] {
    const tokens: Token[] = [];
    const bracketRegex = /\[(\/?[a-z][a-z0-9]*)(?:\s[^\]]*)?\]/gi;
    let lastIndex = 0;
    let match: RegExpExecArray | null;

    while ((match = bracketRegex.exec(escaped)) !== null) {
        if (match.index > lastIndex) {
            tokens.push({ type: 'text', value: escaped.slice(lastIndex, match.index) });
        }
        tokens.push(classifyBracket(match, allowedTags));
        lastIndex = match.index + match[0].length;
    }

    if (lastIndex < escaped.length) {
        tokens.push({ type: 'text', value: escaped.slice(lastIndex) });
    }
    return tokens;
}

/** Returns true when every open tag has a matching close tag and nesting is valid. */
function validateNesting(tokens: Token[]): boolean {
    const stack: string[] = [];
    for (const token of tokens) {
        if (token.type === 'open') {
            stack.push(token.tag!);
        } else if (token.type === 'close') {
            if (stack.length === 0 || stack.at(-1) !== token.tag) {
                return false;
            }
            stack.pop();
        }
    }
    return stack.length === 0;
}

/** Converts an array of validated tokens to an HTML string. */
function renderTokens(tokens: Token[]): string {
    let result = '';
    for (const token of tokens) {
        switch (token.type) {
            case 'text':
                result += token.value!;
                break;
            case 'open':
            case 'void':
                result += `<${token.tag}>`;
                break;
            case 'close':
                result += `</${token.tag}>`;
                break;
        }
    }
    return result;
}

/**
 * Parses a bracket-encoded string and renders it as HTML.
 *
 * Rules:
 *  - Only whitelisted bracket constructs are interpreted.
 *  - Unknown bracket tokens are output as plain text (escaped).
 *  - Malformed markup (bad nesting / unclosed tags) → returns escaped plain text.
 *  - Literal <…> sequences are escaped and never treated as HTML.
 *  - Attributes inside brackets are ignored.
 *
 * When allowLinks is true, literal `<a href="…">…</a>` tags are preserved (with sanitized attributes).
 * All other HTML tags are still escaped.
 */
function parseAndRender(
    value: string,
    allowLinks: boolean = false,
    allowBlocks: boolean = false,
): string {
    const allowedTags = allowBlocks ? new Set([...INLINE_TAGS, ...BLOCK_TAGS]) : INLINE_TAGS;

    // Strip any placeholder delimiters that may exist in the raw input so that
    // user-supplied content can never collide with the internal link placeholders
    // (e.g. "\uE000LINK0\uE000") that extractLinks() inserts later.
    value = value.replaceAll(PLACEHOLDER_DELIMITER, '');

    // When allowLinks is true, extract and sanitize <a> tags before HTML escaping.
    // Valid links are replaced with placeholder-delimited markers so they never collide with real content.
    const { text, linkPlaceholders } = allowLinks
        ? extractLinks(value)
        : { text: value, linkPlaceholders: [] };

    const escaped = escapeHtml(text);
    const tokens = tokenize(escaped, allowedTags);

    if (!validateNesting(tokens)) {
        return escaped;
    }

    const renderedResult = renderTokens(tokens);
    return restoreLinks(renderedResult, linkPlaceholders);
}

@Pipe({
    name: 'richText',
    standalone: true,
})
export class RichTextPipe implements PipeTransform {
    private readonly sanitizer = inject(DomSanitizer);

    transform(value: string | undefined, option: Partial<RichTextOption> = {}): SafeHtml {
        if (!value) {
            return this.sanitizer.bypassSecurityTrustHtml('');
        }

        const options: RichTextOption = { ...DEFAULT_RICH_TEXT_OPTION, ...option };
        const rendered = parseAndRender(value, options.allowLinks, options.allowBlocks);

        // The output is already sanitized by parseAndRender.
        // We bypass Angular's DomSanitizer to prevent it from re-interpreting our escaped entities.
        return this.sanitizer.bypassSecurityTrustHtml(rendered);
    }
}

// Export helpers for unit testing.
export { parseAndRender, sanitizeAnchorTag };
