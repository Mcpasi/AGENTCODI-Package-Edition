# Package Edition

## 0.2.3 — Package Edition

### Improvements

- Give New chat, Active, and Archived visible labels. Filter loaded chats by
  title in either view, keep the query as more chats load, and make room for
  results when the keyboard reduces the available height.
- Show Full access as a compact button with permission details. Show live chat
  status separately and let users open the complete status message.
- Give attached files and connected services separate rows so their summaries
  are easier to inspect. Enable Send when the draft contains text or files.
- Put runtime controls and sign-in near the top of Settings. Keep the header
  visible while scrolling and expand technical diagnostics on demand.


### Verification

- Passed 496 Java host tests, 210 Robolectric UI tests for Android 10 and 15,
  and the Android compilation and signing checks.
- Limit the Android checks in GitHub Actions to one CPU and run UI tests serially.

While testing `0.2.3-testbuild.1`, a bug was discovered that causes files with the `.java` extension to be incorrectly displayed as `.class` files within the editor; this bug has been reproduced on GitHub.



## 0.2.2 — Package Edition

tested and stable

### Features

- Show a compact, collapsible diff for changed text files in the workspace
  editor. A local checkpoint taken before the latest Codex turn lets you
  restore individual files byte for byte. Restoration checks for newer edits
  and uses no additional dependencies.

### Fixes

- Fix false addition and deletion markers on matching lines in shortened
  workspace editor diff previews.
- Keep changes visible in shortened workspace editor diff previews when long
  lines share the same beginning.
- Keep changes to long lines visible in the editor diff preview when adjacent
  lines are inserted or removed.
- Fix false change markers at the boundary of shortened workspace editor diff
  previews when inserted or deleted lines shift matching lines.
- Keep retained lines aligned in shortened editor diffs when a large change
  consists entirely of insertions or entirely of deletions.
- Show the workspace editor diff after saving a new edit to a restored file,
  so the pre-Codex version can be restored again in the same session.

## 0.2.1 — Package Edition

tested and stable

### Features

- Select code in the editor and choose **Share with Codex** to append it as an
  editable code block in the chat draft. Tap **Send** to share the draft with
  Codex and start a conversation if needed.

### Fixes

- Reuse the selected code's trailing LF or CRLF before the closing Markdown fence
  when sharing with Codex. The draft limit uses the resulting block length.
- Keep shortened file-browser names valid Unicode by preserving complete
  characters at the 180 UTF-16 unit display limit in both host and Android
  directory catalogs. Omit an emoji that cannot fit completely, preserve the
  original file and folder paths, and retain the reproduction test confirmed
  to fail on GitHub.
- Omit ZIP entries with Windows-reserved filename characters (`<`, `>`, `"`,
  `|`, `?`, `*`), including affected folders and their contents. Count every
  omitted entry, preserve safe siblings and allow portable contents to be
  exported from a selected folder whose own name is non-portable. Retain the
  unchanged reproduction test.
- Keep file-browser pages stable when distinct long filenames share the same
  shortened display name. Use the full relative path to break sorting ties,
  preventing repeated or missing files when directory enumeration order changes.
  Retain the reproduction test confirmed to fail on GitHub.

### Verification

- Local verification of Unicode file-browser names: **473 Java host tests**,
  including the unchanged reproduction test confirmed to fail on GitHub and
  locally before the fix, Unicode boundary cases and preserved file/folder
  access, plus **10 isolated Android directory-frame checks** and
  architecture/source contracts passed.
- Local verification of Windows-compatible ZIP names: **471 Java host tests**,
  including the unchanged reproduction test confirmed to fail locally before
  the fix, omitted subtree counts, exact file and byte limits, selected-folder
  exports and valid punctuation/Unicode names, and architecture/source
  contracts passed.
- Local verification of file-browser paging: **468 Java host tests**, including
  the unchanged reproduction test confirmed to fail on GitHub and locally before
  the fix, and architecture/source contracts passed.

## 0.2.0 — Package Edition 

tested and stable

### Features

- Add automatic Java syntax highlighting for `.java` files in a separate pure
  Java module, covering keywords, annotations, methods, comments, character and
  string literals, text blocks, numeric literals and operators. Add host tests
  for Java syntax, incomplete edits, Unicode offsets and cancellation.

### Fixes

- End Java line comments at eligible Unicode-escaped line terminators such as
  `\u000a` and `\u000d`, so following code receives syntax highlighting. Preserve
  original UTF-16 token offsets, backslash eligibility and method lookahead
  through comments. Retain the reproduction test confirmed to fail on GitHub.
- Highlight qualified Java method calls with explicit type arguments, such as
  `this.<String>yield()`, as methods instead of contextual keywords. Preserve
  nested type arguments, annotations, comments and `yield` statements. Retain
  the reproduction test confirmed to fail on GitHub.
- Preserve Java method-reference highlighting when explicit type arguments
  contain annotations with arguments, such as
  `Collections::<@TypeHint("demo") String>emptyList`. Keep nested annotation
  values, literals, operators and comments highlighted and recover from
  incomplete annotation arguments. Retain the reproduction test confirmed to
  fail on GitHub.
- Highlight Java method references with explicit type arguments such as
  `Collections::<String>emptyList` correctly. Preserve type and comment
  highlighting through nested type arguments and recover from incomplete edits.
  Retain the reproduction test confirmed to fail on GitHub.
- Highlight Python matrix multiplication such as `left@right` as an operator
  instead of a decorator. Recognize decorators only at logical statement starts,
  preserving indented decorators, continued expressions and f-string fields.
  Retain the reproduction test confirmed to fail on GitHub.
- Highlight JavaScript regular expressions after function declarations,
  including async, generator and exported declarations, correctly in the
  editor. Preserve division after function expressions and retain the
  reproduction test confirmed to fail on GitHub.
- Highlight JavaScript regular expressions after control blocks such as
  `if (...) { ... }` correctly in the editor instead of treating their slashes
  as division. Track nested braces without changing division after object,
  function or arrow expressions. Retain the reproduction test confirmed to
  fail on GitHub.

### Codex runtime

- Update the Community Android ARM64 Codex CLI/app-server from
  `0.156.1-termux.1` to `0.163.0-termux.3`, based on OpenAI Codex `rust-v0.163.0`,
  including the matching code-mode host.
- Refresh archive, source, native binary, relocation and protocol-schema pins.
  Renew dependency license and provenance material, including complete MPL
  source delivery.

### Verification

- Local verification of Unicode-escaped Java line-comment termination: **463
  Java host tests**, including the unchanged reproduction test confirmed to
  fail on GitHub and locally before the fix, backslash eligibility, mixed
  physical and escaped line endings, method lookahead, malformed and incomplete
  escapes, and architecture/source contracts passed.
- Local verification of qualified Java method-call highlighting: **459 Java
  host tests**, including the unchanged reproduction test confirmed to fail on
  GitHub and locally before the fix, nested type arguments, type annotations,
  comments across LF/CRLF/CR line endings and incomplete-edit recovery, and
  architecture/source contracts passed.
- Local verification of Java method references with type-annotation arguments:
  **456 Java host tests**, including the unchanged reproduction test confirmed
  to fail on GitHub and locally before the fix, nested annotation values,
  expression operators, comments across LF/CRLF/CR line endings and
  incomplete-edit recovery, and architecture/source contracts passed.
- Local verification of the Java method-reference highlighting fix:
  **452 Java host tests**, including the unchanged reproduction test confirmed
  to fail on GitHub, nested and multiple type arguments, comments across
  LF/CRLF/CR line endings and incomplete-edit recovery, and architecture/source
  contracts passed.
- Local verification of Java syntax highlighting: **448 Java host tests**,
  including 16 new Java-specific tests and shared incomplete-edit, random-input
  and 1 MiB document checks, plus **9 local-build tests**, architecture/source
  contracts, isolated Java 8 compilation of both syntax modules and shell syntax
  checks passed. APK builds and physical-device tests were not run.
- Local verification of the Python matrix-multiplication highlighting fix:
  **432 Java host tests**, including the unchanged reproduction test confirmed
  to fail on GitHub, continued expressions, f-string fields and indented
  decorators across LF/CRLF/CR line endings, and architecture/source contracts
  passed.
- Local verification of the JavaScript function-declaration highlighting fix:
  **429 Java host tests**, including the unchanged reproduction test confirmed
  to fail on GitHub, async/generator/export variants, comments, nested parameters
  and blocks, template expressions and function-expression division regressions,
  and architecture/source contracts passed.
- Local verification of the JavaScript control-block highlighting fix:
  **426 Java host tests**, including the unchanged reproduction test confirmed
  to fail on GitHub, nested blocks, comments, template expressions and division
  regressions, and architecture/source contracts passed.
- **421 Java host tests**, **109 Python tests** and **all seven portable C++
  suites** passed. **487 Java RPCs** and **15 MCP approval responses** matched
  the generated schemas. The pinned Android app-server passed its initialize
  handshake and returned the required Full access permission profile. APK
  

## 0.1.11 — Package Edition

tested and stable

### Fixes

- Treat parentheses inside single- or double-quoted Markdown link titles as
  literal title text. Keep complete URLs, formatted labels and adjacent links
  intact, including escaped title quotes. Preserve image alt text and inactive
  unsafe destinations. Retain the reproduction test confirmed to fail on GitHub.
- Parse Markdown link destinations wrapped in `<...>` with literal, unbalanced
  parentheses. Preserve the complete clickable URL, formatted link text, optional
  titles and surrounding text. Keep image alt text and unsafe destinations
  inactive. Retain the reproduction test confirmed to fail on GitHub.
- Keep Unicode characters intact when truncating a complete crash report at its
  16,384-character limit. Omit an emoji that cannot fit completely before the
  final newline, preserving valid UTF-16 and the report size limit. Retain the
  reproduction test confirmed to fail on GitHub.
- Keep Unicode characters intact when secret masking expands streamed chat-card
  output beyond the visible length limit. Omit an emoji that cannot fit completely
  before the ellipsis, including limits too small for an ellipsis. Preserve earlier
  stream snapshots. Retain the reproduction test confirmed to fail on GitHub and
  cover surrounding character limits and segmented streams.

### Verification

- Local verification of the Markdown quoted-title fix: **420 Java host tests**,
  including the unchanged reproduction test confirmed to fail on GitHub, escaped
  and opposite quotes, URL apostrophes, unfinished titles, image alt text, unsafe
  destinations and streaming prefixes, and architecture/source contracts passed.
- Local verification of the Markdown angle-destination fix: **416 Java host
  tests**, including the unchanged reproduction test confirmed to fail on
  GitHub, adjacent links, image alt text, unsafe destinations and streaming
  prefixes, and architecture/source contracts passed.
- Local verification of the crash-report truncation fix: **413 Java host
  tests**, including the unchanged reproduction test confirmed to fail on
  GitHub, and architecture/source contracts passed.
- Local verification: **412 Java host tests**, including the unchanged
  reproduction test confirmed to fail on GitHub and Unicode boundary cases for
  literal and segmented streams, and architecture/source contracts passed.

## 0.1.10 — Package Edition

tested and stable

### Fixes

- Highlight Python f-string format specifiers such as `#x` as literal format
  text in the editor instead of treating them as comments. Preserve highlighting
  of the remaining string, nested replacement fields and genuine Python
  comments. Retain the reproduction test confirmed to fail on GitHub.
- Keep Unicode characters intact when truncating redacted error messages in
  chat and crash reports. Omit an emoji that cannot fit completely, including
  character limits too small for an ellipsis. Retain the reproduction test
  confirmed to fail on GitHub.
- Keep Unicode characters intact when clipping long tool output to fit a chat
  card's heading and length limit. Omit an emoji that cannot fit completely
  instead of retaining half of its surrogate pair. Retain the reproduction
  test confirmed to fail on GitHub and cover the surrounding character limits.
- Reject non-ASCII digits and letters in JSON Unicode escapes instead of
  silently decoding fullwidth or Arabic-Indic lookalikes. Accept only `0-9`,
  `a-f` and `A-F`, preserving valid Unicode escapes. Retain the reproduction
  test confirmed to fail on GitHub.
- Distinguish file headers from header-shaped content inside diff hunks. Count
  removed SQL comments such as `-- old comment` and spaced increment/decrement
  statements correctly, and apply the same classification to line colors in
  chat and approval cards. Keep actual file headers out of the change counts.
  Retain the reproduction test confirmed to fail on GitHub.

### Verification

- Local verification of the Python f-string highlighting fix: **410 Java host
  tests**, including the unchanged reproduction test confirmed to fail on
  GitHub, format-specifier variants, nested fields and expression regressions,
  and architecture/source contracts passed.
- Local verification of the Unicode error-message truncation fix: **406 Java
  host tests**, including the unchanged reproduction test confirmed to fail
  on GitHub, and architecture/source contracts passed.
- Local verification of the Unicode tool-section clipping fix: **405 Java host
  tests**, including the unchanged reproduction test confirmed to fail on
  GitHub and adjacent Unicode boundary cases, and architecture/source contracts
  passed.
- Local verification of the JSON Unicode-escape fix: **403 Java host tests**,
  including the unchanged reproduction test confirmed to fail on GitHub, and
  architecture/source contracts passed.
- Local verification: **402 Java host tests**, including the unchanged
  reproduction test and hunk-classification regressions, and architecture/source
  contracts passed.

## 0.1.9 — Package Edition — Tested and stable

**Successfully tested and stable.**

### Fixes

- Keep Unicode characters intact when truncating streamed chat output. Discard
  an emoji that cannot fit completely, including when its surrogate pair spans
  incoming chunks, and prevent later chunks from using the freed code unit.
  Retain the reproduction test confirmed to fail on GitHub and cover character
  limits, chunk boundaries and immutable earlier snapshots.
- Recognize tabs and mixed spaces/tabs as Markdown code indentation at
  four-column tab stops. Preserve literal code, entities and additional tabs
  without activating emphasis or links; keep nested list indentation and code
  fences intact. Retain the reproduction test confirmed to fail on GitHub and
  cover the surrounding indentation cases.
- Fix file-change counts and highlighting for increment/decrement statements
  such as `++counter;` and `--counter;`, whose diff lines were mistaken for file
  headers. Retain the reproduction test confirmed to fail on GitHub.
- Reject hard-linked Arch command launchers before writing their contents or
  changing their permissions. Runtime preparation preserves the linked original
  file and its permissions.
- Mask complete quoted passwords and other named credentials in crash reports
  and chat, including spaces, punctuation, escaped quotes and unfinished streamed
  values. Preserve escape state across chunks and apply masking when a quoted
  value spans a tool-output heading.
- Retain both reproduction tests, confirmed to fail against unchanged production
  code on GitHub. Add coverage for escaped and unfinished values, long quoted
  secrets, crash/chat output and streaming chunk boundaries.

### Arch Terminal integration

- Replace the APT bootstrap, package catalog and custom terminal with the unchanged Arch Terminal 0.2.0 snapshot. Preserve legacy user data for export.
- Include Arch Terminal's German/English language selection and updated pacman mirrors; stage both upstream translations and verify the actual launch arguments in both languages.
- Share one Arch installation and workspace between terminal sessions, Codex commands and stdio MCP tools; install development tools with pacman.
- Retain the existing ARM64 APK/signing pipeline and replace its reusable bootstrap job with an upstream native-runtime build. Temporarily enable `Mcpasi/Fusion_Arch_Termux` with reset-to-main TODO comments.
- Add source-integrity, command-quoting, workspace, environment, default-shell, cancellation and Android navigation/DEX checks; retain upstream terminal tests and corresponding-source artifacts.
- Credit Mcpasi as the author of Arch Terminal's main application code in the documentation and the English, German and Simplified Chinese legal-notices UI. Preserve the third-party component attributions and GPL-3.0-or-later distribution terms; clarify that the original AGENTCODI work remains under Apache 2.0.

### Verification

- Local verification of the Unicode stream-truncation fix: **399 Java host
  tests**, including the unchanged reproduction test and the additional Unicode
  boundary regression, and architecture/source contracts passed.
- Local verification of the Markdown tab-indentation fix: **397 Java host
  tests**, including the unchanged reproduction test and three additional
  indentation regressions, and architecture/source contracts passed.
- Local verification of the diff-header fix: **393 Java host tests**, including
  the unchanged diff reproduction test, and architecture/source contracts passed.
- Local bug-fix verification before the release version bump: **392 Java host
  tests**, including both unchanged reproduction tests, **19 Arch integration
  tests**, and architecture/source contracts passed.
- Version 0.1.9 has been successfully tested and is stable. Historical device
  results below apply to their respective releases.


## 0.1.6 — Package Edition (Android versionCode 9) — 2026-10-18

**Experimental prerelease (published). Device tests: passed on physical Android hardware.**

- Published [AGENTCODI Package Edition V0.1.6](https://github.com/Mcpasi/AGENTCODI-Package-Edition/releases/tag/v.0.1.6.package.3) on 2026-10-18, tagged `v.0.1.6.package.3`.
  The release asset is `AGENTCODI-Package-0.1.6-arm64-v8a-release.apk`.
- Physical Android device tests for version 0.1.6 passed.

- Show generated Codex images and image-view results directly in the chat, even
  while technical tool details are collapsed. Load validated workspace snapshots
  off the UI thread and downsample previews without cropping or stretching.
  Reuse previews across chat refreshes, preserve the reading position, and release
  images when rows disappear, threads change or the chat closes. Keep image export
  available when a preview exceeds its limits or cannot be decoded.
- Add seven image UI regression cases on API 29 and 35. Validation: all 458 Java
  host tests and 190 Robolectric Android UI tests pass, along with Android source
  and resource compilation, debug signing, architecture contracts and workflow lint.
- Fix list and task markers in indented code being rendered as active Markdown.
  Preserve their literal text and code styling while retaining nested lists and
  indented paragraph continuations.
- Fix unfinished inline code swallowing table column separators and preventing
  header recognition. Keep unmatched backticks literal and preserve completed
  code spans containing pipes.
- Decode named and numeric entities consistently in bare and angle-bracket link
  destinations. Process escaped punctuation and entities once, then validate the
  decoded destination before creating a clickable link.
- Add three parser regression tests, each verified to fail against the unchanged
  parser before its fix. Validation: all 458 Java host tests and the architecture
  contracts pass.

- Render Codex answers, reasoning and plan cards as selectable native Markdown:
  headings, bold/italic/strikethrough, nested and numbered lists, task lists,
  quotations, rules, inline and fenced/indented code, and aligned text tables.
  Use the current light/dark theme for code and links. Preserve literal code,
  escaped punctuation, Unicode and incomplete streamed markup; render image alt
  text and literal HTML as text. Activate HTTP, HTTPS and mailto links.
- Cache each text field's Markdown source and reuse its spans when only status
  changes. Render updated content inside the existing transcript rows on the
  chat's established 250-ms active refresh. Preserve reading position, composer
  focus and selectable/copyable text. Keep user/system messages and technical
  tool output in their literal presentation.
- Add pure Java and Android regression coverage for nested formatting, code
  fences, lists/tables, link destinations, streamed prefixes, Unicode offsets,
  adversarial input, source preservation, row/span reuse, copy and link actions,
  narrow-phone layout and light/dark colors.
- Bump the application, manifest, APK builder and native identity to `0.1.6`,
  Android versionCode 9, with matching architecture checks and test fixtures.
- Temporarily enable debug APK builds exclusively on `fix/codex-markdown-0.1.6`.
  Scope the reusable bootstrap exception to the `APK` caller on that branch.
  Add TODO comments at the workflow gates to restore debug builds to `main`
  before merging; release and package workflows retain their existing gates.

- Validation: 455 Java host tests and 176 Robolectric Android UI tests on API 29/35 pass.
  Architecture contracts, Android source/resource compilation, installation
  identity checks, six debug-signing checks and ten benchmark-reporting checks
  pass. Markdown is also visually checked at 320 px on API 35.
- Rerun the unchanged terminal, chat and protocol replays once, plus the separate
  complete-text-consumer replay, on OpenJDK 17.0.20.1 / Linux x86_64 / AMD EPYC
  9V74. Use three JVM forks, two warmups and five measured samples per workload,
  with `-Xms128m -Xmx512m -XX:+UseG1GC -XX:ActiveProcessorCount=2`.
  All 17 primary workloads pass the original diagnostic gates; all four
  consumer workloads pass their content checks. These are final-source host
  measurements; Android layout, device FPS, native PTY and network are outside
  the replays. The earlier 0.1.4 measurements used a different host/JDK.

| Workload | Median ms | Allocated MiB |
| --- | ---: | ---: |
| `terminal.output-256b` | 21.98 | 54.519 |
| `terminal.output-4096b` | 19.02 | 52.335 |
| `terminal.utf8-7b` | 13.31 | 10.081 |
| `terminal.idle-empty` | 0.0073 | 0.000 |
| `terminal.idle-full` | 0.0036 | 0.000 |
| `chat.assistant-16k-64b` | 4.20 | 0.686 |
| `chat.assistant-32k-64b` | 6.03 | 1.372 |
| `chat.assistant-64k-64b` | 12.36 | 2.744 |
| `chat.assistant-64k-4096b` | 8.67 | 0.363 |
| `chat.assistant-64k-64b-history` | 12.91 | 6.416 |
| `chat.tool-16k-128b` | 2.61 | 0.423 |
| `chat.tool-32k-128b` | 5.01 | 0.846 |
| `chat.reasoning-16k-128b` | 2.56 | 0.410 |
| `chat.reasoning-32k-128b` | 4.47 | 0.819 |
| `protocol.history-16x4096` | 5.71 | 5.835 |
| `protocol.history-240x4096` | 19.81 | 29.067 |
| `protocol.history-240x16384` | 38.20 | 56.736 |
| `consumer.assistant-64k-64b` | 20.45 | 34.815 |
| `consumer.tool-32k-128b` | 6.99 | 4.876 |
| `consumer.reasoning-32k-128b` | 5.85 | 4.844 |
| `consumer.reasoning-multipart-32k-128b` | 9.24 | 9.339 |

- Add a standalone `ChatMarkdownBenchmark` companion for the new pure Java
  presentation projection, keeping the established core replay harness intact.
  Measure 65,536-character plain, rich Markdown and delimiter-heavy unfinished
  documents with three forks, two warmups and five samples of 20 parses each.
  Rich input repeats headings, emphasis, links, lists, fenced code and tables.
  Span binding and Android layout are outside this parser measurement.

| Markdown projection | Median ms/parse | Allocated MiB/parse |
| --- | ---: | ---: |
| `plain` | 0.69 | 1.393 |
| `markdown` | 5.03 | 4.449 |
| `unfinished` | 1.98 | 1.512 |

Reproduce the host replays from a clean checkout with JDK 17 on `PATH`, using
fresh output directories:

```sh
python3 -B .github/ci/run-performance-benchmarks.py --suite all --output /tmp/agentcodi-016-core --fail-on-findings
python3 -B .github/ci/run-stream-consumer-benchmark.py --output /tmp/agentcodi-016-consumer
mkdir -p /tmp/agentcodi-016-markdown
javac --release 17 -encoding UTF-8 -d /tmp/agentcodi-016-markdown app/src/main/java/de/agentcodi/app/ChatMarkdown.java .github/ci/ChatMarkdownBenchmark.java
for fork in 1 2 3; do
  java -Xms128m -Xmx512m -XX:+UseG1GC -XX:ActiveProcessorCount=2 -cp /tmp/agentcodi-016-markdown de.agentcodi.app.ChatMarkdownBenchmark > "/tmp/agentcodi-016-markdown/fork-$fork.jsonl"
done
```

## 0.1.5 — Package Edition (Android versionCode 8) — 2026-10-14

**Experimental prerelease (published). Device tests: passed on physical Android hardware.**

- Published [AGENTCODI Package Edition V0.1.5](https://github.com/Mcpasi/AGENTCODI-Package-Edition/releases/tag/V.0.1.5-package) on 2026-10-14, tagged `V.0.1.5-package`.
  The release asset is `AGENTCODI-Package-0.1.5-arm64-v8a-release.apk`.
- Physical Android device tests for version 0.1.5 passed.

- Give Package Edition its own launcher icon using the supplied AC package
  artwork, with density-specific fallback images and adaptive launcher masking.
  Remove the previous shared launcher vector.

<img src="app/src/main/res/drawable-nodpi/ic_package_edition.png" alt="AGENTCODI Package Edition launcher icon" width="192" />

- Add an Android freedom module and a native Settings page expressing AGENTCODI's
  support for Keep Android Open, with the campaign's goals, developer-verification
  context, an independent-support disclaimer and a link to its official website.
  Include English, German and Simplified Chinese translations, localized website
  destinations, light/dark styling and scrollable content.

- Bump the application, manifest, APK builder and native identity to `0.1.5`,
  Android versionCode 8, with the matching identity checks and test fixtures.

- Add automatic JavaScript, HTML, CSS and Python syntax highlighting in an
  independent pure Java syntax module, with dedicated language lexers, embedded
  HTML script/style support and light/dark colors. Debounce background scans,
  reject stale results and render color spans only around the visible viewport.
- Add a separate scrolling line-number gutter that follows actual text baselines,
  numbers logical source lines rather than wrapped continuations, and resizes at
  digit boundaries. Display LF, CRLF and CR without rewriting the editable source.
- Cover language detection, comments, strings, interpolation, numeric literals,
  incomplete edits, Unicode offsets, large documents and cancellation with host
  tests. Add Android tests for live colors, scrolling, gutter geometry, IME spans,
  cursor retention, lifecycle cleanup and byte-preserving saves on API 29/35.

- Add **New file** for the selected workspace folder, with a translated filename
  dialog and a new-file draft state. Create the file only on first Save, including
  empty files; preserve the draft after failures and leave no file after Discard.
- Reject invalid filenames and existing file/folder names. Publish new Android
  files atomically without replacement, including concurrent creation of the same
  filename. Keep package areas read-only and check narrow-phone controls.

- Open workspace UTF-8 text and code files up to 1 MiB in a modular native editor
  with Save, Ctrl+S, saved/unsaved status and guarded Back/Refresh navigation.
- Save complete files through a synced temporary sibling and atomic replacement,
  preserving UTF-8 BOMs, line endings and executable permissions. Detect external
  content changes and retain the draft after conflicts or write failures.
- Wrap long lines on narrow phones, resize around the soft keyboard, keep touch
  controls accessible, and retain drafts and cursor positions across orientation
  changes. Add German, English and Simplified Chinese editor translations.
- Keep installed package files, images, binary files and oversized text in their
  read-only previews. Text-file export remains available after saving.
- Separate editor contracts, pure client, runtime persistence and Android
  view/controller code. Codex integration remains future work.
- Preserve original source text during copy/cut and treat displayed CRLF as a
  complete line break during IME deletion. Keep composition and Unicode intact.
- Retain unsaved text, empty new-file drafts, selection, scroll position and
  pending save revisions across Activity recreation. Draft retention covers
  configuration changes, not process termination.
- Correct JavaScript regular-expression context after control conditions and
  keyword-named properties, Python escaped CRLF strings, HTML raw-text closing
  tags and CSS selectors inside grouping rules. The eight reproduced fixes and
  their regression evidence are recorded in the [editor bug report](EDITOR_BUGFIX_REPORT.md).
- Restore debug APK and reusable bootstrap workflow guards to `main`, matching
  the signed release and package workflows. Tests still run on all branches
  and pull requests; bootstrap reuse still requires verified `main` provenance.
- Editor validation at `43861cf`: 441 Java host tests, 152 Android UI tests on API 29/35, architecture
  checks, Android source/resource compilation, isolated module/DEX compilation
  and signing checks pass. The [Tests workflow](https://github.com/Mcpasi/AGENTCODI-Package-Edition/actions/runs/38271484384)
  and [debug APK build](https://github.com/Mcpasi/AGENTCODI-Package-Edition/actions/runs/38271484746)
  succeeded before this release-preparation bump. Native
  file-reader/save regressions and a host JNI persistence smoke pass. Physical
  Android device tests for the published version 0.1.5 also passed.
- Release-preparation checks: 441 Java host tests, native workspace file-reader
  regressions, architecture/payload contracts, 44 Python signing/build-input/
  APK/MPL checks and workflow lint pass. Main branch guards, build path filters
  and PR test triggers are verified; implementation changes are limited to
  release identity.

## 0.1.4 — Package Edition (Android versionCode 7) — 2026-10-11

**Experimental prerelease (published). Device tests: passed on physical Android hardware.**

- Published [AGENTCODI Package Edition V0.1.4](https://github.com/Mcpasi/AGENTCODI-Package-Edition/releases/tag/v.0.1.4.package.3) on 2026-10-11 as an experimental prerelease, tagged `v.0.1.4.package.3`.
- Physical Android device tests for version 0.1.4 passed.

- Remove the interactive terminal's 30-minute server deadline and its additional
  client deadline. Use the pinned protocol's `disableTimeout` flag and wait for
  process exit, explicit Stop, interruption or transport closure. Keep ordinary
  administrative, finite streaming and terminal-control RPC timeouts intact.
- Stream terminal output without the 8-MiB per-stream capture quota or the
  16-MiB cumulative session limit. Retain the rolling 128-K-character display,
  redaction, PTY rendering and strict chunk/Base64 validation. Long builds no
  longer terminate because their lifetime output exhausts a capture budget.
- Accept valid output chunks up to 72 KiB. The unchanged Codex server coalesces
  towards 64 KiB and can append another 8-KiB native read; real captured chunks
  above the former 64-KiB limit previously caused a terminal protocol failure.
  Oversized and malformed chunks and unexpected server capture failures still
  terminate the affected PTY and report their cause.
- Extend the local wait for command/file/MCP approvals and user questions from
  ten minutes to seven days. Honor explicit shorter user-input deadlines,
  including a one-hour deadline that was previously shortened to ten minutes.
  Preserve all decisions, server resolution, overload/stale rejection and
  fail-closed expiry; waiting never automatically approves an action.
- Cancel and remove interactive-request timers immediately on answers,
  dismissals, decisions, server resolution, turn completion and shutdown. Guard
  already-running callbacks by their timer identity so an expired old request
  cannot cancel a new request that reuses its server RPC id.
- Add deterministic long-work replays and a pinned, source-matched native host
  PTY probe. All eight regression cases fail on the original three production
  classes at `1f714a1` and pass after the fixes. The real server probe reproduces
  timeout exit code 124 and the old output cap, streams 18 MiB to completion
  with the new flags, and verifies explicit Stop on a quiet unlimited PTY.
  Preserve commands, source hashes and before/after results in
  [the long-running work evidence](.github/performance/0.1.4/long-running-work/).
- Long-work validation: all 402 Java host tests, architecture contracts,
  Android source/resource compilation and six signing/update checks pass.
  Added checks preserve natural completion, interruption, transport failure,
  finite RPC deadlines, malformed/oversized output handling, bounded display
  storage, approval expiry, timer cleanup and cancellation races. Native host
  probes verify the shared execution implementation; physical Android screen
  lock, Doze and OEM process-management behavior remain device tests.

- Reuse immutable terminal snapshots while their revision is unchanged. Rebuild
  the bounded, redacted output after output, state, clear, resize and session
  changes. Preserve PTY geometry, cursor handling, scrollback, UTF-8 and errors.
- Replace whole-prefix chat concatenation and repeated whole-text redaction with
  immutable text segments and incremental redaction of the unsettled suffix.
  Share settled text across snapshots and ordinary reasoning parts; preserve
  complete redaction across sensitive part boundaries and clipping.
- Apply the stream storage to assistant, plan, reasoning, tool-output, MCP
  progress and terminal-interaction cards. Keep every accepted delta, snapshot
  revision, history limit, metadata and authoritative completion event.
- Reuse thread-local regex matcher storage, clearing input in `finally`.
  Preserve the existing secret patterns and their replacement order.
- Compare the unchanged build-independent replays on the same JDK/host, with
  three JVM forks, two warmups and five samples per fork. A full unchanged
  terminal workload (12 refreshes, two snapshots each) drops from 343.44 ms /
  49.57 MiB allocated to 0.003 ms / 0 bytes. The 64 KiB assistant stream in
  64-byte deltas drops from 1654.43 ms / 35.69 MiB to 7.91 ms / 2.74 MiB.
  Tool and reasoning streams at 32 KiB drop from 617.80 / 422.30 ms to
  3.04 / 2.82 ms. All 17 primary workloads pass the original diagnostic gates.
- Add a separate chat-workflow replay that reads the complete text after every
  delta, including multipart reasoning. Its assistant workload drops from
  1652.39 to 10.84 ms; allocations remain 35.69 → 34.81 MiB because a full
  `String` is requested on every event. Keep this consumption cost visible.
- Preserve the baseline, post-fix source hashes, configuration and raw fork
  samples in [the 0.1.4 evidence](.github/performance/0.1.4/).
  [The 0.1.4 roadmap record](ROADMAP-package-edition.md#package-edition-014-performance-fixes-published)
  contains the full comparison and reproduction commands.
- Validation: 389 Java host tests, architecture contracts, ten benchmark
  reporting checks and chat workflow lint pass. Added checks cover immutable
  snapshots, terminal invalidation, chunk/word/Unicode boundaries, exact
  clipping, NUL removal, over 50,000 randomized stream transitions, concurrent
  redaction, matcher input release, multipart secrets and final-item authority.
- Bump the application, manifest, APK builder and native identity to `0.1.4`,
  Android versionCode 7, after confirming both performance fixes.

## 0.1.3 — Package Edition (Android versionCode 6) — 2026-10-11

**Experimental prerelease (published). Device tests: passed on physical Android hardware.**

- Published [AGENTCODI Package Edition V0.1.3](https://github.com/Mcpasi/AGENTCODI-Package-Edition/releases/tag/v0.1.3-package.3) on 2026-10-11 as an experimental prerelease, tagged `v0.1.3-package.3`.
- Physical Android device tests for version 0.1.3 passed.

- Fix live package diagnostics being redirected through user `printf` or
  `command` aliases and functions. Use shell builtins for internal helpers while
  preserving user tool resolution and the interactive shell's customizations.
- Remove diagnostic scratch-variable assignments so inherited readonly or
  integer shell variables cannot abort the report. Keep non-exported live paths,
  caller variables, positional arguments and shell options intact.
- Append the complete dpkg status to the existing package name, version and
  state columns. Expose held packages and `reinstreq` errors that were previously
  hidden behind an `installed` state.
- Fix Backspace and ANSI cursor-left after reaching the terminal's right margin.
  Cancel the pending wrap before moving from the physical last cell, preventing
  stale characters during long command and diagnostic redraws.
- Package diagnostics validation: all 379 Java host tests, 14 mksh/VT tests and
  architecture checks pass. Eight added Java checks and four added mksh/VT checks
  cover helper collisions, readonly/integer variables, missing tools,
  non-exported paths, caller-state preservation, complete package status and
  cursor movement after pending wrap. Replay the captured failing PTY output
  against the independent VT reference, including every byte boundary.
  The bug reproductions fail on the previous implementation.
- Fix duplicated terminal command fragments on narrow screens at the renderer:
  track PTY-sized text cells and cursor positions, apply carriage returns,
  backspaces and ANSI cursor/erase sequences, and wrap output at the PTY margin.
  Restore mksh's interactive line editor, including Tab completion and history
  navigation. Keep bounded, redacted in-memory output and synchronize renderer
  geometry with terminal start and resize. Retain offscreen text across width
  changes and overwrite owned screen and scrollback character arrays when
  clearing output. Verify real mksh redraws against an independent VT parser.
- Fix terminal submission: accept empty Enter presses, send hardware Enter only
  once per keypress, and forward the current input draft before Tab completion.
- Handle ANSI character insertion, deletion and erasure, including wide Unicode
  characters, so interactive shell edits render correctly.
- Preserve physical terminal lines and allow horizontal scrolling through wide
  output and scrollback. Follow new output only while reading at the bottom;
  preserve the reading position and input focus when reviewing earlier output.
- Apply system-bar insets in addition to the terminal's intended content padding.
- Start each new PTY with a fresh screen, cursor and terminal modes while keeping
  previous output in scrollback. Skip canceled starts and terminate stale PTYs
  during rapid start/stop/start sequences.
- Synchronize terminal geometry after the server confirms a resize. Preserve the
  last accepted dimensions after a rejected resize, allow retrying, and clear
  the resize error after a successful retry.
- Terminal fix validation: 371 Java host tests and 60 Android chat/terminal UI
  checks pass on API 29 and 35. Regression coverage includes empty and repeated
  Enter events, Tab drafts, ANSI edits, wide output, reading position and focus,
  system insets, session restarts, canceled starts and rejected resize retries.
  Android source/resource compilation and architecture checks pass; terminal UI
  regressions are included in the CI runner.
- Make every loaded chat accessible in the recycled thread list. Remove the
  80-row display limit so all entries from the initial four pages remain
  reachable, including chats beyond row 80.
- Add a localized **Load more** control for active and archived chats. Continue
  from the saved app-server cursor, loading up to four further 50-chat pages
  per request and appending them to the existing list. Hide the control when
  pagination ends and disable it while chat navigation is unavailable.
- Deduplicate thread IDs across pages and loading batches, stop repeated
  cursors, and preserve the existing list and cursor after a failed batch so
  loading can be retried. Refreshing or switching between active and archived
  chats starts a fresh list and cursor.
- Keep previously loaded chats when a new or updated chat is moved to the top
  of the list; remove the former 200-chat eviction limit.
- Reconcile transcript rows by item ID and kind: append new messages and tool
  cards, detach removed rows individually, and move existing rows into their
  updated order. Keep message views, expanded tool cards and image inspection
  state instead of rebuilding the entire transcript when its length changes.
- Follow new messages, streaming text and tool updates while reading at the
  end of the transcript. Preserve the visible row and its offset while reading
  older entries, including changes above that row; use the nearest surviving
  row when it is removed. Keep composer focus during automatic scrolling.
- Show a small localized **New output** control over the transcript when output
  arrives while reading older entries. Tapping it jumps to the latest output
  and resumes following; returning to the end also clears the hint. Coalesce
  updates until layout, let scrolling gestures take precedence, and reset
  pending positions and hints when switching chats or closing the screen.
- Bump application, build and native runtime identities to `0.1.3` and Android
  versionCode 6.
- Validation: 338 Java host tests, all seven portable C++ suites, architecture
  checks, Android API 35 source/resource compilation and six APK signing
  regressions pass. All 48 Android chat UI checks pass on API 29 and 35,
  including access to the 240th loaded chat, row updates beyond the former
  display limit, pagination visibility and busy states, transcript row reuse,
  stable reading anchors, following streaming output without stealing focus,
  new-output hints, gesture precedence, and thread/lifecycle cleanup.

## 0.1.2 — Package Edition (Android versionCode 5) — 2026-10-08

**Experimental prerelease (published). Device tests: passed on physical Android hardware.**

- Published [AGENTCODI Package Edition V0.1.2](https://github.com/Mcpasi/AGENTCODI/releases/tag/v0.1.2-package.3) as an experimental prerelease, tagged `v0.1.2-package.3`.
- Post-publication maintenance within version `0.1.2` / versionCode 5: split
  MainActivity into focused chat-screen, composer/import/connector, transcript/
  image-export, model-selector and thread-list components, with shared byte-size
  formatting. Preserve navigation, rendering, Send/steering/Stop/review, picker
  permissions, credential checks and asynchronous transaction/lifecycle cleanup.
- Refactor validation: all 333 Java host tests, architecture checks, Android API
  35 source/resource compilation and six APK signing regressions pass. All 28
  Android chat UI checks pass on API 29 and 35, including new regressions for
  picker result routing, canceled image exports, abandoned/stale prepared sends
  and transcript updates across thread changes.
- Wrap terminal output to the available screen width so long directory paths,
  command lines and package diagnostics remain readable on smartphones.
- Show long command input across up to three visible lines while retaining Send,
  keyboard submission and the existing terminal controls.
- Calculate PTY columns and rows from the actual monospace font metrics and
  viewport padding. Resize the PTY when the output viewport changes size.
- Bump the application, build and native runtime identities to `0.1.2` and
  Android versionCode 5.
- Redesign the conversation view with compact, labelled model and thinking
  selectors, a full-width multiline prompt editor and a separate action row.
  Keep file import, connectors, review, Send, steering and Stop accessible with
  48 dp touch targets; review remains visible while a turn is active.
- Open model and thinking descriptions in a scrollable details dialog. Show
  compact attachment summaries with independent detach controls and inspectable
  lists containing every selected file and connector.
- Adapt the editor to the available viewport height. Keep the action row fixed
  when the keyboard or landscape orientation reduces space, move selectors into
  the scrollable editor area when needed and restore them above the transcript
  when space returns. Preserve prompt text, selection and caret visibility.
- Retain thread navigation, workspace and terminal access, settings, runtime
  status, model-specific thinking options and existing send/import validation.
  Keep selector adapters stable across session refreshes.
- Validation: all 333 Java host tests, seven portable C++ suites, architecture
  checks, Android API 35 source/resource compilation and six APK signing
  regressions pass. Four Android UI checks cover smartphone widths from 320 to
  430 dp, tablet layouts, viewport resizing, larger terminal fonts and command
  submission. Twenty additional Android chat UI checks run on API 29 and 35 and
  cover smartphone/tablet widths, keyboard and landscape resizing, long drafts,
  model/effort changes, attachment inspection/detachment, navigation and action
  handlers, credential validation, larger German text, Chinese labels and night
  mode. Chat checks and rendered previews are included in CI.
  Physical-device validation for version 0.1.2 passed.

## 0.1.1 — Package Edition (Android versionCode 4) — Published

**Experimental prerelease (published). Device tests: passed on 2026-10-07.**

- Fix architecture CI timing out during host ripgrep installation on the Azure
  Ubuntu APT mirror. Use authenticated official Ubuntu HTTPS sources with fresh
  isolated lists and bounded downloads on Ubuntu 24.04. Update/install failures
  remain fatal; all architecture and package/license checks remain mandatory.
  Add eight installer regressions, including privileged temporary-list cleanup.
  Android API-29 Bionic and APK inputs are
  unchanged.
- Add a complete Simplified Chinese interface, including dialogs, accessibility
  labels, runtime status and notifications. Offer 简体中文 in Settings and Android
  app-language settings, and detect Simplified Chinese device locales (including
  `zh-Hans`, `zh-CN` and `zh-SG`) using the same language resolution throughout.
  Explicit script tags take precedence over regions; unsupported Traditional
  Chinese device locales retain the English fallback. Version and versionCode
  remain unchanged.
- Simplified Chinese validation: all 333 Java host tests, architecture checks,
  Android API 35 source/resource compilation and six signing regressions pass.
  Resource checks cover the complete translation inventory, Chinese plurals and
  format arguments; locale regressions cover device detection, saved selection,
  explicit overrides and script-versus-region precedence.
- Fix single-file inspection/export following a replaced package root symlink.
  Reject noncanonical roots and pass the original selected root to the no-follow
  opener, preventing exports from a symlink target outside the selected area.
- Fix ZIP export accepting an in-place file change when size, inode and original
  modification time are preserved. Retain the opened file's Unix change time
  (`ctime`) in Java/native metadata and compare it across archive snapshots.
- Add two reproducible regressions covering both the managed APT prefix and the
  user package prefix. Both fail on the previous implementation and pass with
  these fixes; existing export rollback and timestamp-precision coverage remain.
- Align manifest, Java/native identities, build scripts, architecture checks,
  runtime fixtures and current documentation at `0.1.1` / Android versionCode 4.
- Local validation: 327 Java tests, all seven portable C++ suites, architecture
  checks and release-signing/build-input/APK/MPL-source contracts pass. Android
  API 35 source/resource compilation, Package Edition identity and stable-signing
  fixtures with versionCode 4 → 5 pass.

## 0.1.0-package.3 (Android versionCode 3) — 2026-10-06

**Experimental prerelease (published). Device tests: passed.**

- Published [AGENTCODI Package Edition V0.1.0](https://github.com/Mcpasi/AGENTCODI/releases/tag/v0.1.0-package.3) as an experimental prerelease, tagged `v0.1.0-package.3`, on 2026-10-06. The signed release asset is `AGENTCODI-Package-0.1.0-package.3-arm64-v8a-release.apk`; SHA-256: `028679df0ebeb2f1a5f9d8b373320122cba1778e67e0f198ac877c2771bc25ed`.
- Deliver complete original sources for all twelve MPL components in the APK, with offline saving through the license view. [Tests CI](https://github.com/Mcpasi/AGENTCODI/actions/runs/37533009175) and [signed release APK build](https://github.com/Mcpasi/AGENTCODI/actions/runs/37533013532) passed.
- Fix debug update conflicts caused by a new CI keystore on each fresh runner. Use a tracked public AOSP development test identity, verify its key/certificate hashes and the actual APK signer, and fail instead of generating a replacement.
- Keep old local debug keystores untouched. Reject the public development certificate in the external private-key release path.
- Add real APK signing regression coverage for independent cold builds with a higher versionCode, an existing legacy cache key, missing/modified material and the release rejection.
- Align Java, manifest, build, architecture and native version pins at `0.1.0-package.3` / code 3.
- Validation: [Tests CI](https://github.com/Mcpasi/AGENTCODI/actions/runs/37503097714) passed all seven jobs, including the five signing regressions. [APK build](https://github.com/Mcpasi/AGENTCODI/actions/runs/37502586391) passed with the pinned actual signer, code 3, and final payload/license checks.
- [Debug APK artifact](https://github.com/Mcpasi/AGENTCODI/actions/runs/37502586391/artifacts/11430427890); APK SHA-256: `3816238666301182bae8d53d4534c67a19ee16442580f111ac971e76b2e6e430`.
- Existing randomly signed CI installations cannot upgrade to the new identity without their original private key. Export and verify required data before the one-time removal/reinstallation; private app data is deleted by uninstalling. Future APKs retain the same debug signing identity.
- Release APK device tests from APT through MCP passed. The experimental nested code-mode callback failure was subsequently reproduced and resolved as a CI Bionic-version mismatch on 2026-10-07; details are retained in the [roadmap](ROADMAP-package-edition.md#code-mode-sigsegv-ci-fix--2026-10-07).


## 0.1.0-package.2 (Android versionCode 2) — 2026-10-06

- Handle `mcpServer/elicitation/request` tool approvals with an explicit, per-call dialog and the Runtime's `action/content/_meta` response format.
- Show MCP server, request and redacted parameters, including on the MCP management screen. Preserve `prompt`; session/permanent approval is not granted.
- Add reproduction and regression coverage for allow/decline/cancel, nullable turn IDs, stale/overloaded requests, invalid forms, server resolution and timeout. Verify actual Java request/response shapes and the real ARM64/Bionic MCP prompt gate in CI.
- Validation: [Tests CI](https://github.com/Mcpasi/AGENTCODI/actions/runs/37494809156) passed all seven jobs with 325 Java tests, generated-schema checks and real ARM64/Bionic MCP accept/decline/cancel coverage. [APK build](https://github.com/Mcpasi/AGENTCODI/actions/runs/37493949315) passed, including final identity, payload and license-byte verification.
- [Debug APK artifact](https://github.com/Mcpasi/AGENTCODI/actions/runs/37493949315/artifacts/11427764122); APK SHA-256: `7e929e795da754b21b493c1066110def67a4e6901b0d66159d88dcf3e92269eb`.
- Physical device tests are skipped in hosted CI. At this milestone package installation/use worked on a physical device; full device validation and a device retest of the MCP fix were outstanding. The later release APK test report is recorded under `0.1.0-package.3` above.

# Historical regular-edition changelog

**  CHANGELOG.md is being introduced starting with version 0.6.10. ** 

#  Internal versions

## AGENTCODI 0.6.10 

- Enhanced security in "danger-full-access" mode: after activation, you can now enable approval for file or command changes.

230 Java and 297 C++ tests passed

SHA-256: 1624a919c6bcb7358bc59e582002847982059920913943f90445a764f463e4a8

## AGENTCODI 0.6.11 

Fixed terminal backspace handling for emojis and other Unicode characters, preventing corrupted characters in shell output.

231 java and 297 C++ tests passed 

SHA-256: 4e3d825c54ab29389e5989b819a087efb1baa2dbb3daaee76a2f60614088dc39

## AGENTCODI 0.6.12 

- Refined the shared UI theme with softer corners, subtle elevation, and improved button styling.

- Unified card, status banner, thread list, and icon button styling across the app.

- Improved system bar and accent colors for a more consistent Android UI.
231 Java and 297 C++ tests passed

SHA-256: a9be3287860eb91962a9ed565fae76140657a7d0319933de8c054c423d33b0e3

## AGENTCODI 0.6.13 

- Refined the native interface with redesigned tool cards, clearer status badges, improved command and diff presentation, and better visual separation of tool details.

- Improved the thread list with more spacious cards, two-line titles, and clearer highlighting of the currently opened chat.

- Adjusted interface colors and badge contrast for improved readability in both light and dark themes.

236 Java and 297 C++ tests passed

SHA-256: bc8f66420f8b6376a22eef13dd483d9d67de0dd5c1e77d0c192ae54d07d1da9b

## AGENTCODI 0.7.0 

-  The pinned app server has been upgraded to version 0.153.2; the new app server includes support for GPT6-Astra.

258 Java and 302 C++ tests passed

The release will follow shortly after extensive device testing.

Update: Device tests are considered to have failed due to a missing Android backend in the codex app server's sandbox for this reason, I have written a sandbox for the codex app server; this is integrated into a separate fork (0.153.3-agentcodi.1) and is included in version 0.7.1

SHA-256: 22447a04daca6622199143bd785ed62346c817d31d2d144c8b85c8214ad26349

## AGENTCODI 0.7.2

- Just-in-Time permissions have been added and implemented in the new app server (0.153.3-agentcodi.2); consequently, the permission profile is enforced directly within the app server.

- A stop function for the runtime was added via a button.

The tests and the SHA-256 will only be included in the final release.

278 Java and 323 c++ tests passed

SHA-256: 5d16ec3b89a3b9e89c1e95cb8d43afe83d6105e67f876bad502a5838c93ef725

## AGENTCODI 0.7.4 

- The command and file-change cards were designed to be collapsible.

- "Just-in-Time" processing has been hardened; a security vulnerability arising from permissions—which allowed the model to access areas outside its intended scope—has now been fixed.

A downside of just-in-time hardening is that the model can no longer reliably execute Node.js in sandbox mode; however, Python and ripgrep continue to work without restrictions.

At this time, there are no plans to relax JIT or the sandbox for Node.js; however, experienced users can use `Danger-full-access` to gain full access to Node.js.

280 java and 323 c++ tests passed 

SHA-256:bf93ca5993d451af6b1ed38eb1575e64c1844edf775e00fd295159793d88a0b4

## AGENTCODI 0.7.5

#### Import and export bug fix

- Hardened workspace imports by validating sanitized provider names before any file data is read, preventing credential-like filenames from bypassing the import guard.

- Fixed workspace archive file-limit accounting so files omitted during export no longer consume the regular-file limit.

#### Supervisor bug fix

- Fixed C++ app-server transport handling so a NUL byte inside a received transport chunk no longer causes valid JSON frames in the same chunk to be discarded.

- Fixed handling of in-progress `imageGeneration` items. Image-generation events without a `result` field are now accepted while still enforcing full validation once a result is present.


292  Java and 329  C++ tests passed

SHA-256:15e104b33759c89bd4fe00c5e58bac30823fa077ac7f7414d9f5898db064dd1f
    
## AGENTCODI 0.7.6-preview.1

#### File change UI

- Redesigned file-change details so each changed file is displayed in its own card with a dedicated ADD, DELETE, or UPDATE badge, filename, directory, and line-change counters.

- Improved diff readability with line-by-line highlighting for additions and deletions, clearer hunk headers, and better handling of wrapped diff lines.

- Added per-file change summaries and improved handling of renamed files.

- Empty file changes now display a localized "No text diff available." message instead of appearing as empty diff content.

- The approval dialog now uses the same file-change cards as the regular tool output, with commands displayed separately from the diff.

#### Interface improvements

- Redesigned tool cards with collapsible headers and compact previews for collapsed cards.

- Improved message presentation with clearer visual separation between user messages, system warnings, and Codex output.

- Updated the runtime status area with clearer state indicators for ready, working, waiting, and error states.

- Redesigned the composer with a rounded input field and a dedicated model and reasoning selector.

- Updated shared UI roles for cards, warnings, code blocks, status indicators, and other interface elements.

- Redesigned workspace browser entries as cards.

#### Localization and file-change parsing fixes

- Fixed file-change parsing when section headers produced by the controller contain a trailing colon, which could previously become part of the parsed filename.

- Added regression coverage using the actual file-change detail format produced by the controller.

- Improved localization of file-change headings and approval-dialog content.

- Fixed localization of truncated streamed output so the appended truncation marker is correctly translated in the German interface.

304 Java tests passed

`./scripts/check-architecture.sh` passed.

The app and modules were successfully type-checked against Android API 35.   

SHA-256: 62b91245fd8ed0aa38598b8f755695d93648307d69fd861c26549ba624b0cebd
    
    
# RELEASE_APK

## AGENTCODI 0.6.11 - RELEASE - 2026-09-04

- Enhanced security in "danger-full-access" mode: after activation, you can now enable approval for file or command changes.

- Fixed terminal backspace handling for emojis and other Unicode characters, preventing corrupted characters in shell output.

231 Java and 297 C++ tests passed

SHA-256: 279d86e0b418a9d7cfa611a3d45b10b85eee8e6cfe767048fa9fd400007e67c1

## AGENTCODI 0.7.1 - RELEASE - 2026-09-09

After testing on several devices, this artifact (version 0.7.1) passed; testing was conducted on the Samsung Galaxy 05s, Redmi Pad 2, Redmi 14c, and Redmi Note 15.

I need your help here: if you are having problems with the new sandbox—for example, if you cannot access it—please open an issue and specify your model and Android version.

- Added an Android sandbox backend through the custom Codex app-server fork "0.153.3-agentcodi.1", restoring effective filesystem isolation for Protected mode on Android.

- Sandboxed commands are enforced through a seccomp and ptrace supervisor, allowing Codex to work inside the permitted workspace while blocking filesystem access outside the granted boundary.

- Added runtime verification for syscall interception. If sandbox enforcement cannot be verified on the device, command execution is refused instead of silently falling back to unrestricted execution.

- Improved sandbox compatibility across Android devices and expanded regression coverage for sandbox initialization, syscall interception, filesystem boundaries and platform-specific failure cases.

265 java tests and 321 C++ tests passed

SHA256: b7a5c3e1a26378510d42f360fc28b6412c6267efaa5a72ca8d9b56eb490f268e

## AGENTCODI 0.7.2 - RELEASE - 2026-09-11

This version was also tested on real devices, including the Samsung Galaxy A05s, Samsung Galaxy A07, Redmi 14c, Redmi Note 15, and the Redmi Pad 2.

- Just-in-Time permissions have been added and implemented in the new app server (0.153.3-agentcodi.2) conseqently, the permission Profile is enforced directly within the app-server

- A stop function for the runtime was added via a button.

Update: This version has been submitted to APKPure and is currently awaiting approval.

278 Java and 325 C++ tests passed

sha256:867afc6e2f8acb39be6b71d190bfff4a4a2e3d74a4eef2bb54a3d5daf557551e

## AGENTCODI 0.7.4 - RELEASE - 2026-09-13

- The command and file-change cards were designed to be collapsible.

- "Just-in-Time" processing has been hardened; a security vulnerability arising from permissions—which allowed the model to access areas outside its intended scope—has now been fixed.

A downside of just-in-time hardening is that the model can no longer reliably execute Node.js in sandbox mode; however, Python and ripgrep continue to work without restrictions.

At this time, there are no plans to relax JIT or the sandbox for Node.js; however, experienced users can use `Danger-full-access` to gain full access to Node.js.

Device tests were conducted on the following devices: Samsung Galaxy A05s, Samsung Galaxy A07, Redmi C14, Redmi Note 15, and Redmi Pad 2.

280 java and 323 c++ tests passed.

SHA256:d47090a2d97aa2827c7eb1f38834f52e25c3260e6c89d24b8ee364e736bfff28

## AGENTCODI 0.7.5 - RELEASE - 2026-09-16

#### Import and export bug fix

- Hardened workspace imports by validating sanitized provider names before any file data is read, preventing credential-like filenames from bypassing the import guard.

- Fixed workspace archive file-limit accounting so files omitted during export no longer consume the regular-file limit.

#### Supervisor bug fix

- Fixed C++ app-server transport handling so a NUL byte inside a received transport chunk no longer causes valid JSON frames in the same chunk to be discarded.

- Fixed handling of in-progress `imageGeneration` items. Image-generation events without a `result` field are now accepted while still enforcing full validation once a result is present.

292 Java and 329 C++ tests passed

SHA-256:099e43e9fdbd4c547d237b9c3b22dc63d1dfcae0f7fa0d3dd7344e52b48d2238
