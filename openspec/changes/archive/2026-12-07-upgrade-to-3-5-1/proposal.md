## Why

The Simprints fork is on `3.5.0-simprints-fork-1` (`develop-simprints@87852e02c8`,
PR #346; merge-base with baseline `89b2f2e3bb`). The shared baseline has moved to
Oslo **3.5.1** (`develop-eyeseetea@e35c657353`: PR #348 upgrade, PR #349
customizations doc) with SDK `1.15.1-eyeseetea-fork-1`. 3.5.1 is an Oslo patch
release: 85 commits in `origin/upstream/3.5.0..origin/upstream/3.5.1`, mostly bug
fixes, but several touch the search, TEI card, TEI dashboard, program list and
form surfaces the 14 active Simprints customizations are built on. Upgrading now
keeps the fork on a supported upstream version and picks up the crash/ANR fixes.

## What Changes

- Merge `develop-eyeseetea@e35c657353` into `feature-simprints/upgrade_3.5.1`.
  This moves the implementation baseline for all 14 active Simprints
  customizations from 3.5.0 to 3.5.1. **The merge was started before this change
  was written** (2026-12-04, 11 conflicted paths, uncommitted); `tasks.md` records
  it as done.
- Classify every conflicted file, and every file in `customization-files.md` even
  when not conflicted, per `eyeseetea-docs/upgrade/conflict-rules.md`.
- Resolve `accept_ours` / `accept_theirs` first, then reapply the Simprints logic on
  top of the new baseline for `manual_reapply_on_theirs` files.
- Re-check the items carried over from 3.5.0 against the new baseline:
  - **B12** Sonatype 429 fix: the fork's `// EyeSeeTea fix` is superseded by
    baseline/Oslo (`includeGroupAndSubgroups("org.hisp.dhis")`, Oslo #5326).
  - **B15** duplicate `PostMetadataSyncModule` in `dhis2Training`: now removed in
    baseline (`28b1dcc67a`).
  - **B16** landscape duplicated panel `// EyeSeeTea fix`: Oslo ANDROAPP-7717
    (`7e0c3e8e0b`) adds a `loadNavigationBarItems()` call in `DashboardViewModel`;
    check whether it fixes the rotation case and drop the fork fix if so.
  - **B7** test-quality rules: now in the baseline template (`6c24d641ef`).
  - **B3** OpenSpec scaffolding still `1.2.0` in baseline vs `1.8.0` in the fork.
- Run the automerge verification rule for every file in `customization-files.md`.
- Validate against `eyeseetea-docs/upgrade/simprints/upgrade-validation-checklist.md`.
- Update `customization-files.md` and `AGENTS-simprints.md`, then close out
  `eyeseetea-docs/upgrade/simprints/upgrade-3.5.1-notes.md`.

No **BREAKING** changes to Simprints-facing behavior are intended.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. All 14 active Simprints capabilities in `openspec/specs/` stay unchanged at
the requirements level; only the implementation baseline moves from 3.5.0 to
3.5.1. If a manual reapply surfaces an unavoidable behavior change, it is raised
with the user and proposed separately. Hence `skip_specs: true`.

## Impact

- **Flavor source set (`app/src/simprints/`, `app/src/simprintsDebug/`)**: no git
  conflict risk. Oslo did not touch `app/src/dhis2`, `app/src/dhis2PlayServices` or
  `app/src/dhis2Training` in 3.5.0..3.5.1, so no flavor copy needs porting. Compile
  risk remains from Oslo API changes (ANDROAPP-7772 deprecates
  `DisplayNameProvider`; ANDROAPP-7870 moves Compose and Koin to BOMs;
  ANDROAPP-7871 removes unused dependencies).
- **Shared code**: 11 conflicted paths, plus baseline changes to automerged files in
  the inventory:
  - **§2.1 / §2.8 / §2.9 search** — `SearchTEIViewModel`, `SearchTEActivity`,
    `SearchRepositoryImplKt`, `SearchTeiViewModelFactory`, `SearchTEScreenState`
    (conflict), `SearchTeiModel` (conflict), `SearchTEKoinModule` (conflict).
    Oslo: ANDROAPP-7860 (`canSync`), ANDROAPP-7917 (card labels off the main
    thread), ANDROAPP-7772.
  - **§2.10 TEI UI surfaces** — `TEICardMapper` (labels now come from
    `SearchTeiModel`, `CustomLabelProvider` removed) and its test (conflict),
    `TeiDetailDashboard`, `TEIDataFragment`, `form/.../FormViewModel` (conflict:
    `shareIn` replay 0 → 1, ANDROAPP-7676), `FormView`, `FormRepositoryImpl`
    (ANDROAPP-7591, ANDROAPP-7825).
  - **§2.2 config selection** — `ProgramModule`, `ProgramViewModel`,
    `ProgramViewModelFactory` and the test (conflicts: Oslo adds
    `NavigateToSingleProgram`, ANDROAPP-7697 / ANDROAPP-7944), `login/.../LoginModule`.
  - **TEI dashboard** — `DashboardViewModel`, `TeiDashboardMobileActivity` (B16 fix,
    ANDROAPP-7717, ANDROAPP-7863, ANDROAPP-7864).
- **Build/dependency files**: `gradle/libs.versions.toml` (conflict: identity must end
  as `3.5.1-simprints-fork-1` / `160`), `settings.gradle.kts` (conflict),
  `app/build.gradle.kts` (automerged; Compose/Koin BOMs). Oslo also repackages R8
  classes (`1d177c0d8a`) and shrinks the release APK (ANDROAPP-7784): check that the
  `libsimprints` intent contract survives release minification.
- **OpenSpec/Claude scaffolding**: no `.claude/` conflicts in this merge; the fork
  stays on CLI `1.8.0`.
- **Tests**: `ProgramViewModelTest`, `TEICardMapperTest` (conflicts),
  `SearchTEIViewModelTest` (automerged) and the fork's biometrics tests.
