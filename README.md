# phlox

<!-- ph-badge-start -->
[![Sonatype Central](https://maven-badges.sml.io/sonatype-central/com.helger.phlox/phlox-parent-pom/badge.svg)](https://maven-badges.sml.io/sonatype-central/com.helger.phlox/phlox-parent-pom/)
[![javadoc](https://javadoc.io/badge2/com.helger.phlox/phlox-api/javadoc.svg)](https://javadoc.io/doc/com.helger.phlox/phlox-api)

> If this project saved you some time or made your day a little easier, a star would mean a lot — it helps others find it too.
<!-- ph-badge-end -->

![Logo](https://github.com/phax/phlox/blob/main/docs/logo/phlox-logo-644-180.png)

Visualizer for EN 16931 electronic invoices.

Reads invoices in **UBL** or **CII** syntax, lifts them into a syntax-neutral intermediate model, and renders the result to **HTML**, **PDF** (optionally as **PDF/A**, **PDF/UA** or **ZUGFeRD / Factur-X** hybrid invoice) or **plain text** in Dutch, English, French, German or Spanish.

```
┌────────────────┐     ┌──────────────────┐     ┌────────────────┐
│ UBL 2.1 / 2.5  │ ──▶ │                  │ ──▶ │ HTML output    │
│ Invoice and    │     │   PhloxInvoice   │     │                │
│ CreditNote     │     │  (EN 16931 BGs)  │ ──▶ │ PDF output     │
│ CII D16B / D25A│ ──▶ │                  │     │                │
│                │     │                  │ ──▶ │ PDF/A output   │
│                │     │                  │     │ (+ PDF/UA,     │
│                │     │                  │     │ ZUGFeRD)       │
│                │     │                  │     │                │
│                │     │                  │ ──▶ │ Plain text     │
└────────────────┘     └──────────────────┘     └────────────────┘
  Source readers        Intermediate model            Writers
```

## Features

- **Both editions of the standard:** EN 16931:2017 (UBL 2.1, CII D16B) and EN 16931:2026 (UBL 2.5, CII D25A). The edition is detected from BT-24 or chosen explicitly.
- **Complete model:** every EN 16931 business group and business term is represented; terms that only exist in 2026 stay empty for 2017 documents.
- **Nothing gets lost:** all data of the XML appears in the output of the default template, every occurrence of a repeated element as well; a test enforces it on all example invoices.
- **Template driven output:** HTML, PDF and plain text are rendered from a `.ptpl` template (JMustache plus CommonMark). The default template ships with phlox; your own replaces it without writing Java.
- **Themes:** colours, fonts, page layout, block styles, language, logo and watermark come from one JSON file. See [Styling](https://github.com/phax/phlox/wiki/Styling).
- **Any script in PDF:** embed TTF or OTF fonts (for example Roboto for Cyrillic and Greek) in HTML and PDF with `--font`, the theme or the API. The standard PDF fonts only contain Western European characters.
- **Page header and footer:** the default template repeats the seller and the invoice number at the top (from the second page on) and the invoice number with "Page 1 of 3" at the bottom of every page, in PDF and in printed HTML. Both can be switched off, also for the first page.
- **Watermarks:** a user watermark such as `DRAFT`, plus the program watermark.
- **PDF/A, PDF/UA and ZUGFeRD:** archivable PDF/A-2b, -2u, -3a (tagged), -3b and -3u, accessible PDF/UA-1, optionally with the source XML and the attached documents embedded, and ZUGFeRD / Factur-X hybrid invoices from CII invoices of EN 16931:2017. The output is checked with veraPDF and kaltblut in the tests. See [PDF/A and ZUGFeRD](https://github.com/phax/phlox/wiki/PDF-A).
- **Command line:** `phlox-cli` renders an invoice file to HTML, PDF (also PDF/A, PDF/UA and ZUGFeRD) or plain text.
- **No validation:** phlox only visualizes. Use `phive-rules-en16931` to check business rules.

## Modules

| Module | Purpose |
|--------|---------|
| `phlox-api` | Intermediate model, SPIs and localization |
| `phlox-ubl` | UBL 2.1 and 2.5 reader |
| `phlox-cii` | CII D16B and D25A reader |
| `phlox-template` | Template engine and the default template |
| `phlox-theme` | JSON theme reader |
| `phlox-html` | HTML5 writer |
| `phlox-pdf` | PDF writer, including PDF/A, PDF/UA and ZUGFeRD / Factur-X |
| `phlox-text` | Plain-text writer |
| `phlox-cli` | Command line tool |
| `phlox-testfiles` | Shared example invoices for tests |

Readers and writers depend only on `phlox-api` (and `phlox-template`), never on each other, so you can depend on, for example, the HTML writer without pulling in the PDF libraries.

## Build

```bash
mvn clean package
```

Requires Java 17+ and Maven 3.

The command line tool is `phlox-cli/target/phlox-cli-full.jar` (the shaded jar):

```bash
java -jar phlox-cli/target/phlox-cli-full.jar -i invoice.xml -f PDF -o invoice.pdf
```

A ZUGFeRD / Factur-X hybrid invoice from a CII invoice, as tagged PDF/A-3a and PDF/UA-1 (PDF/A and PDF/UA need an embedded font):

```bash
java -jar phlox-cli/target/phlox-cli-full.jar -i invoice-cii.xml -f PDF -o invoice.pdf --zugferd --pdfa 3a --pdfua --font Roboto-Regular.ttf --font-bold Roboto-Bold.ttf
```

| Option | Meaning |
|--------|---------|
| `-i`, `--in` | Input invoice XML file (stdin if omitted) |
| `-o`, `--out` | Output file (stdout if omitted, HTML and TEXT only) |
| `-f`, `--format` | `HTML` (default), `PDF` or `TEXT` |
| `-s`, `--syntax` | `AUTO` (default), `UBL` or `CII` |
| `--en-version` | `auto` (default), `2017` or `2026` |
| `-l`, `--lang` | Output language, `en`, `de`, `es`, `fr` or `nl` |
| `-t`, `--template` | `default`, `classpath:<path>` or the path of a `.ptpl` file |
| `--template-coverage` | `WARN` (default) logs the BTs a template does not show, `REJECT` refuses such a template |
| `--theme` | JSON theme file |
| `--logo` | Logo image (PNG, JPEG or GIF) |
| `--font` | Regular font file (TTF or OTF) for HTML and PDF; also `--font-bold`, `--font-italic` and `--font-bold-italic` |
| `--watermark` | User watermark text; see also `--watermark-opacity` and `--watermark-rotation` |
| `--line-width` | Width at which the `TEXT` output wraps paragraphs; `0` for no wrapping |
| `--annotate-bt-ids` | Show the Business Term number after each label |
| `--date-style` | Style of formatted dates: `SHORT`, `MEDIUM`, `LONG` or `FULL` |
| `--amount-min-fraction-digits`, `--percent-min-fraction-digits` | Minimum number of fraction digits of amounts and percentages; a value with more digits shows them |
| `--negative-style` | Negative amounts: `MINUS_SIGN` or `PARENTHESES` |
| `--no-page-header`, `--no-page-footer` | `PDF` and `HTML`: leave out the page header or footer of the template |
| `--page-header-on-first-page`, `--page-footer-on-first-page` | `true` or `false`: show the page header (default `false`) or footer (default `true`) on the first page too |
| `--creation-date-time` | `PDF` only: fixed creation date and time in the metadata, for reproducible output |
| `--pdfa` | PDF/A level of the PDF: `2b`, `2u`, `3a` (tagged), `3b` or `3u`; needs `--font` (or fonts in the theme) |
| `--pdfua` | Create a PDF/UA-1 (accessible, tagged PDF); can be combined with `--pdfa`; needs `--font` (or fonts in the theme) |
| `--embed-source` | Embed the input XML into the PDF (PDF/A-3, `3b` unless `--pdfa` is given) |
| `--embed-attachments` | Embed the attached documents of the invoice (BG-24) into the PDF (PDF/A-3, `3b` unless `--pdfa` is given). A file name reserved for the ZUGFeRD / Factur-X invoice XML gets `.orig` before its extension |
| `--force-attachments` | With `--zugferd` and `--embed-attachments`: embed attached documents that ZUGFeRD / Factur-X does not permit (see below) |
| `--zugferd` | Create a ZUGFeRD / Factur-X hybrid invoice from a CII invoice of EN 16931:2017 (PDF/A-3); `--zugferd-profile` overrides the profile derived from BT-24 |

## ZUGFeRD / Factur-X

phlox follows the PDF carrier rules of ZUGFeRD 1.0 to 2.6 / Factur-X 1.10 (2.6 applies from 2027-01-04).
The output is checked with [kaltblut](https://github.com/phax/kaltblut) against the rules of ZUGFeRD 2.3.2 and of ZUGFeRD 2.6.

- **Attached documents:** ZUGFeRD / Factur-X permits only PDF, TXT, GIF, TIFF, JPG, CSV, XML, JSON, XLS, XLSX and ODS, and from 2.6 the MIME type must match the content (BR-HYBRID-19).
  EN 16931 also permits PNG, so a valid invoice can carry an attachment that a ZUGFeRD PDF must not have.
  phlox detects the format from the content; such an attachment stops the creation of the PDF, unless `PdfRenderContext.setForceAttachments (true)` (`--force-attachments`, `pdf.forceAttachments` in a theme) embeds it anyway - the PDF then does not conform to ZUGFeRD / Factur-X.
- **Reserved file names:** an attached document named like the invoice XML of any ZUGFeRD generation (`factur-x.xml`, `xrechnung.xml`, `zugferd-invoice.xml`, `ZUGFeRD-invoice.xml`, ignoring case) gets `.orig` before its extension (e.g. `factur-x.orig.xml`), so that no tool takes it for the invoice (BR-HYBRID-16). This applies to every PDF with embedded attachments.

### Known gap: `fx:Version` of the XRECHNUNG profile

phlox writes `fx:Version` `1.0` for all profiles, also for XRECHNUNG.
ZUGFeRD 2.6 says that for XRECHNUNG `fx:Version` is the version of the embedded XRechnung specification, e.g. `3.0` (§6.6.1, §7.7), and BR-HYBRID-10 ("SHOULD be `1.0`") no longer applies to XRECHNUNG.
The official XRechnung samples of ZUGFeRD 2.2, 2.5.2 and 2.6 carry `2.1` or `3.0`.

phlox stays with `1.0` for now, because the specification contradicts itself:
BR-HYBRID-09 (fatal) requires `fx:Version` to be a value of the code list HybridDocumentVersion, which in 2.6 still contains only `1.0`, `1p0`, `2p0`, `2p1` and `2p2` - not `3.0`.
Until 2027-01-03 the rules of 2.5.2 apply, under which any value other than `1.0` is a BR-HYBRID-10 warning.
`1.0` is the only value that passes every rule of every release.
This will be revisited once the code list contains the XRechnung versions.

## Docker

The command line tool is also available as Docker image `phelger/phlox` (linux/amd64 and linux/arm64).
Mount the folder with the invoice to `/data`; input and output paths are relative to it:

```bash
docker run --rm -v "$PWD:/data" phelger/phlox -i invoice.xml -f PDF -o invoice.pdf
```

Only files below the mounted folder are visible, so fonts, logos, themes and templates must be inside it too.
On Linux add `--user "$(id -u):$(id -g)"`, so that the written files belong to you and not to root.

The image contains an AOT cache of JDK 25 (classes loaded and linked ahead of time) and the PDFBox font cache, both
created when the image is built - a run starts about 40% faster, and no volume is needed for that.

`docker/build-all.sh [version]` (run from `docker/`) builds the image of a released version for linux/amd64 and linux/arm64
and pushes it, tagged `<version>` and `latest`; without the parameter, the version set in the script is used.
The `Dockerfile` (`phlox-cli/Dockerfile`, build argument `VERSION`, required) always downloads `phlox-cli-<version>-shaded.jar`
from the GitHub release of the tag `phlox-parent-pom-<version>` - a local build is never used, so that no local files end up in the image.
Pushing needs a `docker login` first.

## Where to find things

The default template, its model and the stylesheet:

| What | Location |
|------|----------|
| Default template | [`default.ptpl`](phlox-template/src/main/resources/templates/default.ptpl) |
| Names usable in the template (BTs and BGs) | [`PhloxModelRegistry`](phlox-template/src/main/java/com/helger/phlox/template/adapter/PhloxModelRegistry.java) |
| Default HTML stylesheet (CSS template, class prefix `{p}`) | [`phlox-default.tcss`](phlox-html/src/main/resources/phlox-default.tcss) |

The reference files (golden masters) show the current output for each example invoice in English and German.
`HtmlMastersTest`, `PdfMastersTest` and `TextMastersTest` compare the output with them:

| Output | Reference files | Test |
|--------|-----------------|------|
| HTML | [`phlox-html/src/test/resources/masters`](phlox-html/src/test/resources/masters) | [`HtmlMastersTest`](phlox-html/src/test/java/com/helger/phlox/html/HtmlMastersTest.java) |
| PDF (layout description `.txt` plus `.pdf`) | [`phlox-pdf/src/test/resources/masters`](phlox-pdf/src/test/resources/masters) | [`PdfMastersTest`](phlox-pdf/src/test/java/com/helger/phlox/pdf/PdfMastersTest.java) |
| Plain text | [`phlox-text/src/test/resources/masters`](phlox-text/src/test/resources/masters) | [`TextMastersTest`](phlox-text/src/test/java/com/helger/phlox/text/TextMastersTest.java) |

The example invoices are in [`phlox-testfiles/src/main/resources/external/en16931`](phlox-testfiles/src/main/resources/external/en16931) (`2017`, `2026` and `synthetic`); the selection used for the reference files is in [`MockPhloxTestFiles`](phlox-testfiles/src/main/java/com/helger/phlox/testfiles/MockPhloxTestFiles.java).
After an intended change of the output, write the reference files again with `-Dphlox.updateMasters=true` and review the `git diff`:

```bash
mvn -pl phlox-html test -Dtest=HtmlMastersTest -Dphlox.updateMasters=true
mvn -pl phlox-pdf test -Dtest=PdfMastersTest -Dphlox.updateMasters=true
mvn -pl phlox-text test -Dtest=TextMastersTest -Dphlox.updateMasters=true
```

## Documentation

See the [wiki](https://github.com/phax/phlox/wiki/Home) for the full documentation, including the [domain model](https://github.com/phax/phlox/wiki/Domain-Model), the [template language](https://github.com/phax/phlox/wiki/Template-Language), [themes](https://github.com/phax/phlox/wiki/Themes), [PDF/A and ZUGFeRD](https://github.com/phax/phlox/wiki/PDF-A), the [maven module structure](https://github.com/phax/phlox/wiki/Maven-Module-Structure), the [roadmap](https://github.com/phax/phlox/wiki/Roadmap) and the [news and noteworthy](https://github.com/phax/phlox/wiki/News-and-noteworthy).

[Adding Business Terms](docs/Adding-Business-Terms.md) describes the steps to add a new BT or BG of EN 16931 to the model, the readers, the default template and the labels.

## License

Apache License 2.0, see [LICENSE](LICENSE). Third-party notes are in [NOTICE](NOTICE).

---

My personal [Coding Styleguide](https://github.com/phax/meta/blob/master/CodingStyleguide.md) |
It is appreciated if you star the GitHub project if you like it.
