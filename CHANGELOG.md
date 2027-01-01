<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# typst-renderer Changelog

## [Unreleased]

## [0.8.0] - 2027-01-01

### Added

- **TODO comments in Typst files now appear in the TODO tool window and are highlighted in the editor**
  ([#134](https://github.com/pndv/typst-renderer/issues/134)). Line comments and block comments are matched against the
  IDE's own patterns under **Settings > Editor > TODO**, so `todo` and `fixme` work in any letter case, as do custom
  patterns. Text that only looks like a comment, such as a `//` in raw text or a link, is ignored.
  - Known limitation: a TODO after a `//` between two quotation marks on the same line of prose is not listed.
  - Known limitation: in a string that spans several lines, a line containing `// todo` is listed although it is not a
    comment.
- **A block comment that is never closed is now marked as an error in the editor**, because Typst silently ignores the
  rest of the document after it. A **Close comment** quick fix adds the missing `*/` at the end of the file. Preview and
  export are not affected.
  - Known limitation: a `/*` inside a string that spans several lines is reported although it is not a comment.

### Changed

- **The PDF preview now uses PDF.js 6.5.438** (was 4.10.38). PDF.js 5.x and later need Chromium 140 or newer, and the
  embedded browser in IntelliJ IDEA 2026.3 runs Chromium 150, so the 4.10.x hold is lifted. Renovate no longer caps
  PDF.js at 4.x but never merges a PDF.js update automatically.

## [0.7.1] - 2026-12-14

### Fixed

- **The Typst project root setting now reaches the language server**
  ([#155](https://github.com/pndv/typst-renderer/issues/155)).
  The root was only used as the language server's working directory, which tinymist ignores when choosing a root. So,
  absolute imports such as `#import "/utils/todo.typ"` in a Typst project inside a sub-folder were resolved against the
  IntelliJ project folder and reported "file not found" error. The root is now sent to tinymist directly.
  - Exported PDFs now go under the configured root as well, for example `<project>/thesis/target/` instead of
    `<project>/target/`. Projects without a root override are unchanged.
  - A relative root such as `thesis` is now resolved against the project folder. It used to be resolved against the
    IDE's own working directory and was silently ignored. An override that does not point to a folder is now logged
    as a warning.

## [0.7.0] - 2026-12-07

### Changed

- **Supports IntelliJ IDEA 2026.3** (build 263) and is built against 2026.3.0.1. **2026.2 is no longer supported**:
  users on 2026.2 can keep using 0.6.2, which stays available from the plugin's **Versions** tab on JetBrains
  Marketplace.
  - The Output console's **Clear** and **Scroll to End** actions use the console data key introduced in 2026.3.
  - Rename refactoring reads the snippet edits that the language-server protocol library in 2026.3 can return,
    applying their text as-is.
  - The bundled tool list (`platforms.json`) is now read without the Jackson library, which 2026.3 no longer makes
    available to plugins.
- **tinymist updated to v0.15.12** (from v0.15.8). The commands the plugin sends, the semantic-token legend and the
  live preview's commands are unchanged upstream. The new version brings:
  - fixes for Windows paths containing backslashes;
  - smoother live-preview scrolling on low-DPI displays;
  - a warning from tinymist when it rejects a setting;
  - a newer formatter (typstyle 0.15.2), so **Reformat Code** may lay out some documents slightly differently.
- Built with Gradle 9.9.3, Kotlin 2.4.21 and the IntelliJ Platform Gradle Plugin 2.20.1.

## [0.6.2] - 2026-09-25

### Added

- **A notification when a tinymist you installed yourself is older than the version the plugin is tested with.** A
  tinymist from Cargo, Homebrew, Scoop, winget or a manual download is never written over; instead the plugin tells you
  which version it expects, once per IDE session, with a link to that release's notes. **Skip this version** keeps it
  quiet until a plugin update moves to a newer tinymist, and **Don't ask again** switches it off — it can be turned back
  on under **Settings > Tools > Typst Renderer**. A tinymist newer than the tested version is left alone.

### Changed

- **tinymist updated to v0.15.8** (from v0.15.2). Every command the plugin sends, and the shape of every answer it
  reads back, was checked against the new version and found unchanged; the live preview's own page was rebuilt upstream
  and still renders in the IDE's embedded browser.

### Fixed

- **A tinymist downloaded by the plugin now follows the plugin when it updates.** A binary used to be downloaded once
  and kept for good, so plugin updates that moved to a newer tinymist never reached existing installs — they stayed on
  whatever version they first downloaded. Downloads now live in a folder named after the version the plugin is built
  for, so a plugin update that changes it fetches the matching tinymist the next time a `.typ` file is opened, and
  removes the old one once nothing is running it. A plugin release that moves back to an earlier tinymist rolls the
  binary back the same way.
- **No language-server start attempt for a restored `.typ` tab whose folder no longer exists.** A file opened from
  outside the project, whose folder had since been deleted or belonged to another machine, was still handed to a new
  language server on the next IDE start, which failed and logged a `WorkingDirectoryNotFoundException`. The folder is
  now checked on disk first.
- Downloading tinymist from the settings while the language server was running failed on Windows, which refuses to
  delete or overwrite the image file of a live process. The old binary is now moved aside to free the name and removed
  once nothing is running it — and if the replacement cannot be completed, the original is put back rather than
  leaving no language server at all.

## [0.6.1] - 2026-08-27

### Fixed

- **Syntax colouring now covers the Typst-specific semantic tokens.** Constructs such as booleans, headings, raw blocks,
  references, labels and markup emphasis were reported by tinymist under token type names the platform does not
  recognise, so they were left uncoloured. These are now mapped to matching IntelliJ text attributes, and semantic
  tokens are requested for the Typst language regardless of the platform's built-in language restriction (issue #115).

### Changed

- Build tooling updated to Gradle 9.7.1.

## [0.6.0] - 2026-08-22

### Added

- **A "New → Typst File" action is now available.** Right-click a directory in the Project view — or use *File → New* —
  and choose **Typst File** to create a `.typ` file with the right extension and icon already applied, instead of using
  *New → File* and typing the extension by hand (issue #126).
- **Ten live templates for common Typst patterns.** Type an abbreviation and press <kbd>Tab</kbd> to expand boilerplate
  for a heading, figure, table, math block, list, footnote, `set` rule, `show` rule, import, or page-setup rule, with
  tab-stop navigation between the placeholders. Available under **Settings > Editor > Live Templates > Typst**, and
  scoped to `.typ` files only (issue #123).

### Changed

- **The Typst file icon has been redesigned.** The previous icon reused the plugin's own "renderer" branding, which
  looked out of place as a file icon; the new one follows the JetBrains file-icon style used by languages like JS and TS
  (issue #116).
- Opening `.typ` files no longer repeatedly re-scans the filesystem for the tinymist binary — the resolved path is now
  cached. The plugin's `bin/` download directory is no longer created as a side effect of every lookup, only when a
  binary is actually downloaded there (issue #54).
- Reduced token and PSI overhead on documents with large blocks of indentation or blank lines: the lexer now groups a
  run of whitespace into a single token instead of creating one token per character (issue #55).

### Fixed

- Closed a latent gap in the Typst Output console's disposal wiring where a console rebuilt mid-session (not currently
  reachable through any existing action) could be left live but silently unreferenced, permanently dropping further
  output. Defensive fix; no known way to trigger it today (issue #125).

## [0.5.1] - 2026-08-14

### Added

- **Renaming a `.typ` file now updates the files that import it.** Renaming `chapter.typ` used to leave every
  `#import "chapter.typ"` elsewhere in the project pointing at a file that no longer existed, so the document stopped
  compiling until each one was corrected by hand. The rename now asks tinymist which paths the change invalidates and
  rewrites them in the same step, so a single undo takes the whole thing back (issue #114).
- **A file can be renamed from its own import statement.** Put the cursor on the path in `#import "chapter.typ": *`,
  press <kbd>Shift+F6</kbd>, and the file on disk is renamed along with every path that refers to it — useful when the
  file you want to rename is one you are reading about rather than one you have in front of you (issue #114).

### Fixed

- **Renaming a `.typ` file is no longer silently ignored.** Choosing **Rename** on a `.typ` file in the Project view —
  or pressing <kbd>Shift+F6</kbd> on it — did nothing at all: no dialog, no error, no change. The plugin's symbol-rename
  support was claiming the file-rename action as well and then had nothing to do with it, which left the IDE's own file
  rename with no chance to run. Symbol rename inside the editor was unaffected and continues to work as before (issue
  #114).
- **The rename dialog is pre-filled with the right name.** It offered a name worked out by scanning the text around the
  cursor rather than the one the language server reported, so anything that was not a plain identifier came through
  truncated — renaming an import path called `chapter.typ` was offered as `chapter`. The server's name is now used for
  every rename (issue #114).
- **Rename is no longer sent to the wrong language server.** With a `.typ` file open from outside the project, a rename
  could be handed to the server responsible for that outside folder, which knows nothing about the project's files and
  answers nothing — so the rename appeared to refuse for no reason, reporting that the symbol could not be renamed. The
  request now goes to the server that owns the file, and waits for one that has finished starting up (issue #114).

### Infrastructure

- Gradle upgraded to 9.7.0

### Known issues

- **Renaming a `.typ` file straight after starting the IDE does not update the files that import it.** The import paths
  are worked out by the tinymist language server, which does not start until the first `.typ` file is opened — so a
  rename done before that renames the file and leaves every `#import "old.typ"` untouched, without saying so. Opening
  any `.typ` file first is enough to avoid it. Being fixed for 0.5.2 (issue #117).

## [0.5.0] - 2026-08-14

### Added

- **Live preview that updates as you type.** The preview pane can now render through tinymist's own preview engine
  instead of exporting a PDF and displaying it. Edits appear in the pane within a few milliseconds of the keystroke — no
  save, no export, and only the changed part of the page is redrawn. A **Live / PDF** toggle in the preview toolbar
  chooses the renderer per editor tab, so several `.typ` files can be open in different modes; the new *Default preview
  mode* setting picks what a freshly opened tab starts in. Live preview is the default. If it cannot start — an old
  tinymist, a refused port — the pane falls back to the PDF renderer on its own and says so in the Typst Output console.
  **Compile** and **Export** write a PDF and report to the console whichever renderer the pane is using, and never
  switch it: a pane in PDF mode reloads, a pane in Live mode carries on rendering live (issue #109).
- **Editors showing the same document share one live preview.** With a main entry pinned, every open chapter compiles
  through that main, so they all display the same document — one render serves them all, started when the first such tab
  opens and stopped when the last one closes. With no main entry pinned, every file gets its own live preview, as do
  `.typ` files outside the project (issue #109).
- **The live preview follows the cursor.** It scrolls to the part of the document you are editing, keeps up as you move
  around, and re-syncs when you switch back to a tab — so the preview shows the passage you are working on rather than
  wherever you last left it. Turn it off with *Scroll the live preview to follow the cursor* in Settings > Tools >
  Typst. Two things to know: editors sharing one live preview scroll together, because the scroll belongs to the shared
  render rather than to a pane; and a file opened for the very first time has its cursor at the start, so the preview
  begins at the top of the document until you move it (issue #109).
- **Click the preview to jump to the source.** Clicking a spot in the live preview takes the editor to the matching
  place in the `.typ` file that produced it, opening the file if it is not already open — useful in a multi-file
  project, where the passage you are looking at often lives in a chapter you do not have in front of you (issue #109).
- **Pin a main entry file for multi-file projects.** In a project where `main.typ` `#include`s a tree of chapter files,
  opening a chapter on its own used to compile it in isolation, so every cross-file reference (`@ch:cases` pointing at a
  label declared elsewhere) reported "label does not exist" — errors that vanished only when `main.typ` was reopened.
  Right-click a `.typ` file and choose **Pin as Typst Main File** (or set it in Settings > Tools > Typst > Project
  Overrides) and the whole project is compiled through that entry instead: cross-references resolve, the editor stops
  reporting phantom errors, and the preview shows the complete document while you edit any chapter. **Unpin Typst Main
  File** reverts to compiling whichever file is focused. The pin is re-applied automatically whenever the language
  server restarts (issue #97).

### Fixed

- **tinymist is no longer re-downloaded after every plugin update.** The managed binary was kept inside the plugin's
  own installation folder, which an update deletes and replaces, so each upgrade silently threw it away and downloaded
  it again. It now lives alongside the IDE's other cached data and survives updates. Upgrading to this version
  downloads it once more, into the new location.
- The preview no longer gets stuck on "Compiling…" after a compile fails. A failed compile now keeps its error pane on
  screen until the next successful compile, instead of being painted over by the waiting splash and hiding the
  diagnostic (issue #98).
- `.typ` files outside the project are compiled as themselves even when a main entry is pinned, rather than being
  redirected to the project's document (issue #99).
- Several reliability problems on the compile path (issue #101):
  - Compiling no longer fails with "failed to persist temporary file: Access is denied" when several editor tabs refresh
    at once; simultaneous compiles of the same document are now merged into one.
  - Compile requests are no longer sent to the wrong language server, which reported "file not found" for files that
    exist — most visibly after a file was created or replaced outside the IDE.
  - Applying a project setting no longer leaves out-of-project `.typ` files without a language server until their editor
    is closed and reopened.
  - **Compile** now saves modified files first, so it no longer produces a PDF of the previously saved text while
    reporting success.
  - A language server that stops unexpectedly is restarted automatically, instead of leaving the preview waiting
    indefinitely.

### Changed

- **Saving no longer writes a PDF while the preview is in Live mode.** Previously the preview refreshed by exporting, so
  every save left an updated PDF in the export directory (`target/` by default) as a side effect. A live preview renders
  without producing a file, so with the new default the PDF on disk is written only when you ask for one — **Compile**
  (<kbd>Ctrl+Shift+T</kbd>) or **Export**. If you relied on save-writes-a-PDF (a build script watching
  `target/`, an external viewer open on the file), switch the preview toolbar toggle to **PDF**, or set *Default preview
  mode* to *PDF* to restore the previous behaviour everywhere.
- **The preview follows your typing rather than your saves.** In Live mode the pane no longer waits for
  <kbd>Ctrl+S</kbd>. It can be put back on a save cadence with the *Update live preview on every keystroke* setting
  without leaving Live mode.
- **A compile error leaves the Live preview showing the last good version, not an error page.** The live renderer keeps
  the most recent successful render, so a document that has never compiled shows an empty pane instead of a message.
  The errors themselves are unaffected — they appear in the editor gutter and in the **Typst Output** console as
  before. Switch the pane to **PDF** for the previous behaviour, where a failed compile replaces the preview with an
  error page.
- **Jumping from the preview to the source does not move the keyboard focus** when the target file is already open in
  front of you: the line is highlighted, but the cursor stays where it was and typing still goes to the preview. Click
  into the editor to carry on. Jumping to a file that is *not* already open behaves normally, placing the cursor and
  moving focus with it. This is the IDE's handling of the language server's request rather than a limit of Typst
  itself, and it is being tracked for a follow-up.
- The bundled tinymist language server is now pinned to **v0.15.2** (from v0.14.18). Users who already have an
  auto-downloaded tinymist keep their existing binary — the new pin applies to fresh downloads.

## [0.4.3] - 2026-07-21

### Fixed

- The live PDF preview no longer crashes with `NoClassDefFoundError: com/intellij/ui/jcef/JBCefApp`
  on the 2026.2 line. From build 262 the platform ships JCEF as a separate bundled plugin (`com.intellij.modules.jcef`)
  that is no longer on every plugin's classpath by default; the plugin now declares a dependency on it so the embedded
  browser previewer loads.
- `.typ` files opened from **outside the project** (a résumé in the home directory, a one-off letter on another drive)
  now get a language server, so compile and the live preview work for them. The platform only lets a plugin start an LSP
  for files inside the project's content roots; such files now get their own tinymist client rooted at the file's
  folder, started explicitly on editor open and swept up at project startup. The exported PDF lands in the configured
  export directory (default `target/`) next to the file (issue #92).

### Changed

- The minimum supported build is now `262` (2026.2); the supported range is `262.*`. The 2026.1 (`261`)
  line is no longer supported — the JCEF split that broke the preview only exists from 262, and pinning the baseline
  there keeps the plugin descriptor honest.

### Infrastructure

- Six extension-dependent integration tests are now gated behind a plugin-loaded check. The minimal 2026.2 test
  framework omits `intellij.libraries.lucene.common`, which excludes the plugin from plugin-set resolution so its
  extensions never register; the affected tests skip with a logged reason on that platform and run in full again once a
  complete test framework ships. The real IDE is unaffected — the JetBrains Plugin Verifier reports the plugin
  compatible with `IU-262.8665.258`.

## [0.4.2] - 2026-07-13

A maintenance release: auto-format now works on prose-heavy documents, and the plugin is compatible with the 2026.2
line following the migration to the platform's `LspClient` integration API.

### Fixed

- **Reformat Code** no longer looks like a dead action on prose-heavy documents. tinymist's `formatterProseWrap`
  option is now enabled, so over-long prose lines reflow to typstyle's print width instead of returning zero edits
  (issue #88).

### Changed

- Migrated the LSP integration from the platform's `LspServer` API to the newer `LspClient` /
  `LspIntegrationProvider` API. This lifts the 0.4.1 compatibility pin: the supported build range is now
  `261`–`262.*`, so the plugin runs on the 2026.2 line.
- Debug logging of tinymist's initialisation options now records the full options map for easier traceability.

### Infrastructure

- The GitHub workflows now derive the JDK version from `gradle.properties` instead of hard-coding it.
- Gradle updated to 9.6.1 and the IntelliJ Platform Gradle plugin to 2.17.0, alongside routine dependency bumps.

## [0.4.1] - 2026-06-19

A maintenance release: bug fixes, responsiveness improvements, and removal of the unwired typst CLI code that
0.4.0 kept in the tree as a revert hatch.

### Fixed

- Console output produced **before** the Typst Output tool window is opened is no longer dropped. Such messages are
  buffered and flushed in order once the console becomes available, so a freshly-opened project keeps its first
  compile's diagnostics.
- **Rename** (`prepareRename`/`rename`) no longer blocks the EDT on the tinymist round-trip. The requests run off the
  EDT under a cancellable modal progress, and cancelling the dialogue aborts quietly instead of being reported as a
  failure.
- Exceptions thrown during a PDF export are now surfaced to the preview pane instead of escaping unhandled;
  `ProcessCanceledException` is always re-thrown.
- The tinymist "already downloading" guard is now atomic, so two near-simultaneous triggers can no longer queue
  duplicate downloads.
- After a successful tinymist auto-download, the language server is (re)started through the platform rather than via a
  stale starter captured from the original file-open, so the server reliably comes up post-download.
- The PDF.js preview server now returns a proper **404** for an unknown previewer resource, instead of a 200 with an
  empty body.
- The Typst project root used for console hyperlink resolution is now read fresh on each use, so a changed root takes
  effect without restarting.
- Windows executable detection no longer relies on `File.canExecute()`, which could misclassify non-executable files.

### Changed

- Readiness polling for the preview now uses an exponential backoff with a capped delay, balancing responsiveness
  against polling cost.
- PDF reload compares paths with `FileUtil.pathsEqual()` for cross-platform, case-insensitive matching.
- `exportJob`, `reloadJob`, and `outputPdf` are now `@Volatile` for safer cross-thread access.
- Declared an explicit upper compatibility bound (`until-build = 261.*`). The LSP integration calls
  `LspServer.sendRequestSync`, which 2026.2 relocates to the `LspClient` super-interface; until that migration lands
  the plugin is pinned to the 2026.1 line to avoid a runtime `NoSuchMethodError`.

### Removed

- The unwired typst CLI code retained as a revert hatch in 0.4.0: `TypstCommandBuilder`, `TypstDownloadService`, and
  the corresponding `TypstCommandBuilderTest` and `ArchiveExtractionTest` suites.
- The unused `<applicationService>` entry from `plugin.xml`.

## [0.4.0] - 2026-06-10

The plugin now compiles entirely through the bundled **tinymist** language server — the standalone `typst`
command-line binary is no longer invoked. This release *stops using* the typst CLI; the CLI-backed code remains
in the tree, unwired, as a revert hatch and will be removed in a later release.

### Added

- Per-project **export directory** setting (`typstExportPath`, default `target`) on the project-scoped settings page.
  The plugin wraps it as tinymist's `$root/<dir>/$dir/$name` output template, so the source tree is mirrored under the
  chosen directory and every file keeps a unique output path.
- `TinymistCommands` — a typed wrapper over tinymist's `workspace/executeCommand` surface (`tinymist.exportPdf`,
  `tinymist.pinMain`, `tinymist.getServerInfo`), with a structured `ExportPdfResult` (`Exported` / `Failed` /
  `Unavailable`) that carries tinymist's formatted compile diagnostic instead of scraping stderr.

### Changed

- **Manual Compile** now triggers a tinymist `tinymist.exportPdf` export rather than spawning a `typst compile`
  subprocess. The PDF is written to the configured export directory and the path is taken from tinymist's response.
- **PDF preview** now drives compilation itself: opening a preview, or saving the previewed file, runs a debounced
  `tinymist.exportPdf` and reloads the panel from the returned path — there is no `typst watch` subprocess. A successful
  render hot-swaps the PDF in place (preserving scroll); the panel falls back to a full reload only when the viewer page
  is not currently shown.
- Preview startup is gated on the language server being ready: while tinymist is still starting, the panel shows a
  waiting page and polls for readiness rather than reporting spurious "no PDF returned" errors. Transient export
  failures while the server is up are retried briefly before surfacing a hard error.
- The compile diagnostic shown in the **Typst Output** console is now tinymist's own formatted `error: …` text
  (multi-line, with file-location links preserved), replacing the previous stderr parsing.
- The tinymist binary is pinned to **v0.14.18** as the download target, which includes the workspace-root output-path
  fix required for the default export layout.

### Removed

- The explicit **Watch** action — both the editor right-click "Watch Typst File" entry and the Watch toggle on the Typst
  Output toolbar. An open preview now recompiles automatically on every save and so serves as the live watch; the
  standalone "watch and write to the project without an open preview" workflow is dropped for the time being.
- The **typst CLI settings UI** — the "Compilation (Typst CLI)" group (binary-path field, "Download typst" button,
  status row, and auto-compile-on-save checkbox) has been removed from the Typst settings page, since compilation now
  goes through tinymist. The underlying settings keys and download service are retained internally for now.

### Tests

- `TinymistCommandsTest` — covers the export-path extraction, error formatting, and Rust-debug unescaping helpers.
- `TypstFilePreviewerDecisionsTest` — covers the preview pipeline's readiness-poll, transient-retry, and
  hot-swap-vs-full-navigation decisions, plus the `ExportPdfResult` contract.
- `TinymistLspServerDescriptorTest` — covers the export-directory → output-path template construction.

### Infrastructure

- PDF.js held at the 4.10.x line with a Renovate `<5.0.0` ceiling and a build-gate assertion, so an automated bump can't
  silently move past what the bundled JCEF Chromium supports.

## [0.3.0] - 2026-05-27

### Added

- Per-project font path setting (`typstFontPath`) in `TypstProjectSettingsState` — a folder-picker row in the new project-scoped settings page lets users point the compiler and LSP at a project-local `fonts/` directory.
- `resolveTypstFontPath(project)` resolver helper alongside the existing `resolveTypstRoot` — returns the configured path if non-blank and the directory exists, otherwise `null`.
- Font path wired into all three typst CLI invocations (`TypstCompileService`, `TypstWatchService`, `TypstFilePreviewer`) and into the tinymist LSP descriptor via `--font-path`.
- `TypstProjectSettingsConfigurable` — dedicated project-scoped settings page under **Settings → Tools → Typst → Project Overrides**, surfacing both the project root and font path overrides.
- Applying a changed project root or font path via settings now bounces the tinymist LSP so the new argv takes effect immediately without an IDE restart.

### Changed

- `TypstCommandBuilder.buildCompileCommand` and `buildWatchCommand` now return `GeneralCommandLine` instead of `List<String>`, constructing the full command — including charset and working directory — in one place. Root and font path are resolved once per call, so `--root` and `withWorkingDirectory` always agree.
- `TypstRootResolver` renamed to `TypstParamResolver`; the file now owns both `resolveTypstRoot` and `resolveTypstFontPath`, each with a `project.isDisposed` guard.
- `TypstConsoleFilter` refactored to a stateless per-line approach — the `LineKind` state machine is replaced by two anchored regexes, with the rich-format anchor (`┌─`) tried before the compact format to prevent false positives on box-drawing characters.

### Fixed

- `resolveTypstRoot(Project)` and `resolveTypstFontPath(Project)` now check `project.isDisposed` before calling `project.getService()`, preventing exceptions when the project is torn down during shutdown.
- `TypstProjectSettingsConfigurable.apply()`: LSP restart baselines are now updated inside the `finally` block of the pooled restart thread. Previously, updating them synchronously on the EDT before the restart ran meant a rapid second Apply() saw no diff and silently skipped its own restart.

### Tests

- `TypstCommandBuilderTest` updated for the `GeneralCommandLine` return type; the shared `@Before` mock setup replaced with explicit per-test `whenever(...)` stubs for correct isolation; `GeneralCommandLine.argv()` extension function added for assertion clarity.

### Infrastructure

- Sandbox builds switched from `intellijIdeaUltimate` to `intellijIdea`.
- Mockito-Kotlin added as a test dependency.
- `downloadSources = true` added for IntelliJ Platform artefacts.

## [0.2.0] - 2026-05-21

### Added

- Compilation errors now route to the Typst Output Console instead of notification bubbles.
- Recompile, watch-toggle, scroll-to-bottom, and clear actions added directly to the Output Console toolbar.
- `TypstConsoleHolder` introduced to hold a reference to the console window and place toolbar icons on the left per IntelliJ platform conventions.
- `TypstLastCompiledTracker` to track the most recently compiled file across sessions.
- Project-scoped settings (`TypstProjectSettingsState`) persisted to `TypstProjectSettings.xml`.
- `TypstRootResolver` to determine the Typst project root via a priority chain (explicit project override → auto-detection), ensuring the correct `--root` argument is passed to the CLI.

### Changed

- Typst compilation moved off the Event Dispatch Thread onto a pooled thread, preventing "Synchronous execution on EDT" exceptions.
- Debug logging added across `TypstWatchService` and `TinymistLspServerDescriptor` for improved traceability.
- PDF.js vendored assets updated to v5.

### Tests

- `TypstLastCompiledTrackerTest` — last-compiled-file tracking behaviour.
- `TypstRootResolverTest` — root resolution priority order and fallback logic.
- `TypstSettingsStateTest` — round-trip persistence, accessor/state-field alignment, and mutation-in-place behaviour.
- CI step added to verify vendored PDF.js assets are present, catching accidental `.gitignore` changes early.

### Infrastructure

- Switched from Dependabot to Renovate for Gradle and library dependency management.
- Gradle wrapper updated to 9.5.1.
- CodeQL and Qodana workflow fixes.

## [0.1.2] - 2026-05-07

### Added

- CodeQL workflow for automated security scanning.
- Reusable GitHub Actions for Java and Gradle setup across workflows.

### Fixed

- Fixed an issue where user settings were not correctly persisted after a settings reload. Thanks to @ixmoyren for the report and fix!
- Improved settings UI reliability by refactoring the configuration page to use modern IntelliJ UI DSL binding.
- Formatting in ARCHITECTURE.md.

### Changed

- Localised all strings on the Typst Settings configuration page using `TypstBundle`.
- Refactored `TypstSettingsConfigurable` to bind UI components directly to the settings state, eliminating redundant local variables.

## [0.1.1] - 2026-05-01

### Fixed

- Action menu showed literal `%compile.action.text` placeholder instead of the resolved bundle string. 
  - Switched to the IntelliJ Platform's automatic key-derivation convention (`action.<id>.text` keys + plugin-level `<resource-bundle>`, no `text=` attribute on actions).
- Manual compile (<kbd>Ctrl+Shift+T</kbd>) and watch toggle now pass `--root <project root>` to typst, matching the auto-watch path. 
  - Fixes "cannot read file outside project root" errors when a `.typ` imports across directories (e.g. `#import "../../template.typ"`).
- PDF preview now refreshes correctly after the user fixes a compilation error. 
  - Previously the preview pane stayed stuck on the error HTML; the cause was `viewerLoaded` not being reset when `loadHTML(errorHtml(...))` replaced the PDF.js viewer page.
- `<br>` tags in preview-pane error messages now render as line breaks instead of literal `&lt;br&gt;` text. The `errorHtml()` helper no longer over-escapes its input; user-supplied substitutions are escaped at the call site via `StringUtil.escapeXmlEntities()`.

### Changed

- Centralised user-visible strings into `TypstBundle` for localisation:
  - Replaced hardcoded messages in `TypstFilePreviewer`, `TypstDownloadService`, `TypstCompileService`, and related classes.
  - Added ~40 new keys to `TypstBundle.properties` covering notifications, download progress text, previewer HTML, and console output.
- Replaced magic strings with named constants: `TYPST_OUTPUT_TOOL_WINDOW_ID` and `TYPST_NOTIFICATION_GROUP_ID` in a new `Constants.kt`.
- Reorganised action definitions:
  - Adopted the IntelliJ Platform `action.<id>.text` / `action.<id>.description` auto-derivation convention.
  - Removed `text=` / `description=` / `resource-bundle=` attributes from `<actions>` block in `plugin.xml`.
- Simplified `TypstParserDefinition` — replaced anonymous inner class with a lambda for creating `PsiParser`.
- Streamlined Gradle `downloadPdfJs` task:
  - Cleaner temporary-file handling.
  - Tightened code comments.

### Tests

- Added `TypstBundleTest`:
  - Validates that every bundle key referenced from Kotlin resolves at runtime.
  - Verifies action registration in the IntelliJ ActionManager.

## [0.1.0] - 2026-04-28

### Added

- PDF preview now remembers scroll position across recompiles, powered by a vendored PDF.js viewer served over IntelliJ's built-in Netty HTTP server
- Gradle task `downloadPdfJs` that vendors a pinned PDF.js distribution into the plugin resources; the resulting assets are committed to git so casual contributors don't need network access to build
- `platforms.json` declarative platform matrix for `tinymist` and `typst` downloads
  - Per-tool base URLs and per-platform asset/archive entries
  - Authoritative `supported` set computed as the intersection of both tools' platforms
- `PlatformConfig` API to parse `platforms.json`, normalise host OS/arch, and gate the auto-download flow on the supported intersection
- `TinymistDownloadService.atomicMove` utility for robust file moves with copy-and-delete fallback when rename isn't possible (e.g. cross-filesystem)
- Plugin screenshots in the README
- Test seam: `PlatformConfig.tinymistBaseUrlOverride` lets tests point the download service at a `MockWebServer` for hermetic offline tests

### Changed

- Replaced hardcoded GitHub URLs in `TinymistDownloadService` and `TypstDownloadService` with dynamic resolution from the `platforms.json` matrix
- Refactored `TinymistManager.resolveTinymistPath` / `resolveTypstPath` onto a single `resolveBinaryPath` helper that centralises the 3-stage lookup (user-configured path → system `PATH` → downloaded binary)
- Switched archive-extraction methods (`extractTypstBinary`, `extractFromTarXz`, `extractFromZip`) from `private` to `internal` to enable focused tests
- Switched the test framework back to JUnit 4 to match the IntelliJ Platform plugin template's convention
- `TinymistDownloadService.downloadInBackground` now uses `Task.Backgroundable.queue()` instead of `ProgressManager.getInstance().run(task)` to avoid `invokeAndWait` from inside read-action contexts (the LSP `fileOpened` callback path)
- `PlatformConfig` JSON loading rewritten on top of `jacksonObjectMapper()` + typed DTOs — eliminates manual map walking and unchecked casts

### Fixed

- README plugin ID and JetBrains Marketplace links corrected
- Cross-platform handling of `BinaryResolutionTest` (now passes on Windows, macOS, and Linux)
- Detailed `unsupportedPlatformMessage` enumerating which platforms are actually supported by both tools

### Tests

- `PlatformConfigTest` — OS/arch normalisation, `platforms.json` schema invariants, intersection logic
- `DownloadUrlResolutionTest` — happy path, 404, network errors, server unavailable, 5xx; runs against a local `MockWebServer`
- `TinymistManagerTest` — platform directory enumeration and binary presence checks
- `ArchiveExtractionTest` — `.tar.xz` (Unix) and `.zip` (Windows) extraction; happy path, invalid archive, missing-binary, temp-dir cleanup; archives are built dynamically in temp dirs so the suite is independent of any vendored binaries
- `AtomicMoveTest` — target overwrite, cross-directory, temp-to-target
- `BinaryResolutionTest` — priority order of the three lookup stages, cross-platform path handling
- `TinymistDownloadThreadingTest` — regression test that exercises `downloadInBackground` from inside a read action against a `MockWebServer`, guarding the `Task.Backgroundable.queue()` fix

## [0.0.1] - 2026-04-15

### Added

- Typst (`.typ`) file type recognition with dedicated file icon
- Syntax highlighting via token boundaries
- Comment toggling with <kbd>Ctrl+/</kbd> and <kbd>Ctrl+Shift+/</kbd>
- LSP integration via [tinymist](https://github.com/Myriad-Dreamin/tinymist) language server:
  - Code completion, diagnostics, hover documentation, go-to-definition, and formatting
  - Rename support via `textDocument/rename`
- Split editor with live PDF preview powered by JCEF (Chromium Embedded)
- `typst watch` integration — preview auto-reloads on every file save
- Single-shot compilation action (<kbd>Ctrl+Shift+T</kbd>), available in editor and project view context menus
- Watch mode toggle action for continuous background compilation
- Auto-download of `tinymist` and `typst` CLI binaries from GitHub releases if not found on PATH
- Binary resolution from user-configured paths, system PATH, well-known install directories (Cargo, Homebrew, Scoop, Nix, Chocolatey), and plugin data directory
- Settings page under <kbd>Settings</kbd> > <kbd>Tools</kbd> > <kbd>Typst</kbd> for configuring binary paths
- "Typst Output" tool window for viewing compilation output

[Unreleased]: https://github.com/pndv/typst-renderer/compare/0.8.0...HEAD
[0.8.0]: https://github.com/pndv/typst-renderer/compare/0.7.1...0.8.0
[0.7.1]: https://github.com/pndv/typst-renderer/compare/0.7.0...0.7.1
[0.7.0]: https://github.com/pndv/typst-renderer/compare/0.6.2...0.7.0
[0.6.2]: https://github.com/pndv/typst-renderer/compare/0.6.1...0.6.2
[0.6.1]: https://github.com/pndv/typst-renderer/compare/0.6.0...0.6.1
[0.6.0]: https://github.com/pndv/typst-renderer/compare/0.5.1...0.6.0
[0.5.1]: https://github.com/pndv/typst-renderer/compare/0.5.0...0.5.1
[0.5.0]: https://github.com/pndv/typst-renderer/compare/0.4.3...0.5.0
[0.4.3]: https://github.com/pndv/typst-renderer/compare/0.4.2...0.4.3
[0.4.2]: https://github.com/pndv/typst-renderer/compare/0.4.1...0.4.2
[0.4.1]: https://github.com/pndv/typst-renderer/compare/0.4.0...0.4.1
[0.4.0]: https://github.com/pndv/typst-renderer/compare/0.3.0...0.4.0
[0.3.0]: https://github.com/pndv/typst-renderer/compare/0.2.0...0.3.0
[0.2.0]: https://github.com/pndv/typst-renderer/compare/0.1.2...0.2.0
[0.1.2]: https://github.com/pndv/typst-renderer/compare/0.1.1...0.1.2
[0.1.1]: https://github.com/pndv/typst-renderer/compare/0.1.0...0.1.1
[0.1.0]: https://github.com/pndv/typst-renderer/compare/0.0.1...0.1.0
[0.0.1]: https://github.com/pndv/typst-renderer/commits/0.0.1
