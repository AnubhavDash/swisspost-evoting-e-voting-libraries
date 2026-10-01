# RichTextPipe

Angular pipe that safely renders formatted text using **bracket syntax**, while preventing XSS by escaping all raw HTML.

## Import

```typescript
import { RichTextPipe } from 'e-voting-libraries-ui-kit';
```

Add it to your component's `imports` array:

```typescript
@Component({
  imports: [RichTextPipe],
  // ...
})
```

## Basic usage

```html
<p [innerHTML]="text | richText"></p>
```

## Options

The pipe accepts an optional `Partial<RichTextOption>` object. Both options default to `false` and can be set independently.

| Option        | Type      | Default | Description                          |
|---------------|-----------|---------|--------------------------------------|
| `allowLinks`  | `boolean` | `false` | Allow sanitized `<a>` tags           |
| `allowBlocks` | `boolean` | `false` | Allow block-level bracket constructs |

```html
<!-- Only allow links -->
<p [innerHTML]="text | richText: {allowLinks: true}"></p>

<!-- Only allow blocks -->
<div [innerHTML]="text | richText: {allowBlocks: true}"></div>

<!-- Allow both -->
<div [innerHTML]="text | richText: {allowLinks: true, allowBlocks: true}"></div>
```

## Supported syntax

### Bracket syntax — Inline tags

Always available (no option required).

| Syntax                | Output            |
|-----------------------|-------------------|
| `[b]text[/b]`        | **bold**          |
| `[i]text[/i]`        | *italic*          |
| `[sub]text[/sub]`    | subscript         |
| `[sup]text[/sup]`    | superscript       |

Nesting is supported: `[b][i]bold italic[/i][/b]`

### Bracket syntax — Block tags

Available when `allowBlocks: true`.

| Syntax                                     | Output              |
|--------------------------------------------|----------------------|
| `[ul][li]item[/li][/ul]`                   | Unordered list       |
| `[ol][li]item[/li][/ol]`                   | Ordered list         |
| `[br]`                                     | Line break           |

### Links

Available when `allowLinks: true`. Uses standard HTML `<a>` tag syntax.

```html
<a href="https://example.com">click here</a>
<a href="https://example.com" target="_blank">opens in new tab</a>
```

## Security

The pipe is designed to prevent XSS attacks. The following rules are enforced:

### HTML escaping

All raw HTML (`<`, `>`, `&`, `"`) is escaped before processing. Tags like `<script>`, `<img>`, `<iframe>`, `<div>`, `<form>`, `<svg>`, `<object>`, and `<style>` are **never** rendered — they are displayed as plain text.

### Bracket attribute stripping

Attributes inside bracket constructs are silently ignored:

- `[b class="highlight"]text[/b]` → renders as `<b>text</b>`
- `[i onclick="alert(1)"]text[/i]` → renders as `<i>text</i>`

### Link sanitization

When `allowLinks: true`, `<a>` tags are sanitized:

- **Allowed attributes**: `href`, `target`, `title`, `rel` only
- **Blocked protocols**: `javascript:`, `data:`, `vbscript:` (case-insensitive)
- **Auto-protection**: `rel="noopener noreferrer"` is automatically added when `target="_blank"` is present
- **Disallowed attributes** (`onclick`, `class`, `style`, etc.) are stripped
- **Content escaping**: HTML inside link content is escaped (e.g., `<img>` inside `<a>` is rendered as plain text)
- **Attribute value escaping**: Double quotes in attribute values are escaped to prevent attribute breakout attacks

Links with dangerous protocols are escaped to plain text even when `allowLinks: true`.

### Malformed markup

If bracket nesting is invalid (unclosed tags, wrong nesting order), the entire input is rendered as escaped plain text. No partial rendering occurs.

Examples of malformed markup:

- `[b]unclosed bold` → displayed as plain text
- `[b][i]text[/b][/i]` → displayed as plain text (incorrect nesting)
- `text[/b]` → displayed as plain text (close without open)

### Angular DomSanitizer bypass

The pipe uses `bypassSecurityTrustHtml()` because all sanitization is handled internally. Angular's default `DomSanitizer.sanitize()` would decode our escaped entities (e.g., `&lt;a&gt;` → `<a>`) and re-allow certain tags, defeating the escaping.

## Examples

```html
<!-- Inline formatting -->
<p [innerHTML]="'[b]Bold[/b] and [i]italic[/i]' | richText"></p>

<!-- Subscript and superscript -->
<p [innerHTML]="'H[sub]2[/sub]O and x[sup]3[/sup]' | richText"></p>

<!-- Lists (requires allowBlocks) -->
<div [innerHTML]="'[ul][li]First[/li][li]Second[/li][/ul]' | richText: {allowBlocks: true}"></div>

<!-- Line break (requires allowBlocks) -->
<p [innerHTML]="'Line one[br]Line two' | richText: {allowBlocks: true}"></p>

<!-- Links (requires allowLinks) -->
<p [innerHTML]="'Visit <a href=&quot;https://example.com&quot;>Example</a>' | richText: {allowLinks: true}"></p>

<!-- Mixed: bold text with link -->
<p [innerHTML]="'[b]Important[/b] <a href=&quot;https://example.com&quot;>link</a>' | richText: {allowLinks: true}"></p>

<!-- HTML is escaped by default -->
<p [innerHTML]="'<script>alert(1)</script>' | richText"></p>
<!-- Renders as plain text: <script>alert(1)</script> -->
```
