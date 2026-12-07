## 1. Pre-merge setup

Commit: none on its own. Nothing is committed until the conflicts are resolved and it builds: these files go into the merge commit (6.3).

- [x] 1.1 Confirm `develop-eyeseetea` carries Oslo 3.5.1 (Phase 1 of the runbook) and `feature-simprints/upgrade_3.5.1` starts from `develop-simprints@87852e02c8`. Verify with `git log -1` on both. **Done** (2026-12-04): `develop-eyeseetea@e35c657353` (PRs #348, #349), SDK `1.15.1-eyeseetea-fork-1`.
- [x] 1.2 Create `eyeseetea-docs/upgrade/simprints/upgrade-3.5.1-notes.md` from the template. Verify the file exists with the header filled in. **Done** (2026-12-04).
- [x] 1.3 Add an "Inherited context" table to the notes that re-checks the open 3.5.0 items against `develop-eyeseetea@e35c657353`: B3, B6, B7, B9, B12, B13, B14, B15, B16. Also record the known issues carried forward (`connectedSimprintsDebugAndroidTest`, flows 15 and 9 step 5). Verify every item has a "Verified now" value. **Done** (2026-12-04): B7, B12 and B15 absorbed; B3, B6, B9, B13, B14 still open; B16 goes to 4.4.
- [x] 1.4 Confirm `origin/develop-simprints` has no commits ahead of `87852e02c8`. Verify with `git log 87852e02c8..origin/develop-simprints`. **Done** (2026-12-04): 0 commits ahead.

## 2. Merge and preclassification

Commit: none (merge in progress).

- [x] 2.1 Merge `origin/develop-eyeseetea` into `feature-simprints/upgrade_3.5.1` (never `upstream/3.5.1`). Verify with `git status`. **Done** (2026-12-04, by the user, before this change was written): `MERGE_HEAD` = `e35c657353`, 11 conflicted paths, uncommitted.
- [x] 2.2 Flavor-copy drift check (B9): `git diff --name-status origin/upstream/3.5.0 origin/upstream/3.5.1 -- app/src/dhis2 app/src/dhis2PlayServices app/src/dhis2Training`. Verify the result is recorded in the notes. **Done**: empty, nothing to port.
- [x] 2.3 Classify the 11 conflicted paths. Verify each has a row in the notes' Decisions table. **Done** (2026-12-04).
- [x] 2.4 Classify every non-conflicted file in `customization-files.md` §2 that the baseline range `89b2f2e3bb..e35c657353` touched, including `SearchTEIViewModel`, `SearchTEActivity`, `SearchRepositoryImplKt`, `SearchTeiViewModelFactory`, `TEICardMapper`, `DashboardViewModel`, `TeiDashboardMobileActivity`, `TEIDataFragment`, `TeiDetailDashboard`, `SyncStatusDialog`, `FormView`, `FormRepositoryImpl`, `login/.../LoginModule` and `SearchTEIViewModelTest`. Verify each has a row with classification and expected delta. **Done** (2026-12-04): 12 automerged files; fork delta identical before and after the merge in all of them (numstat), Oslo's changes routed to priority checks 4.1, 4.3 and 4.4.
- [x] 2.5 Classify §3 files touched by the baseline range as `accept_theirs`, after grepping each for `biometric`/`simprints`. Verify the grep results are noted. **Done**: only the `login/` KMP module and `SyncStatusDialog` were touched, no fork drift; the `biometric` hits in `login/.../LoginModule.kt` are Oslo's fingerprint login.
- [x] 2.6 Classify §4 shared-drift files (`app/build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`). Verify they are recorded in the notes. **Done**: `app/build.gradle.kts` fork delta intact (+10/-0).
- [x] 2.7 Pause and review the full preclassification with the user before resolving anything. Verify with an explicit user OK. **Done (2026-12-04)**: the 11 conflicts were reviewed with the user one by one.

## 3. Resolve easy conflicts

Commit: none (merge in progress).

- [x] 3.1 Resolve the additive `manual_reapply_on_theirs` files (keep both sides): `ProgramModule`, `ProgramViewModel`, `ProgramViewModelFactory`, `ProgramViewModelTest`, `SearchTEScreenState`, `SearchTeiModel`. Verify there are no conflict markers and each diff against `develop-eyeseetea` contains only the Simprints lines. **Done** (2026-12-04): all at the 3.5.0 fork delta; `SearchTEIViewModel` `SearchList` calls now pass `biometricsMode` by name (Oslo's out-of-position `canSync` broke the positional argument).
- [x] 3.2 Resolve `settings.gradle.kts` as `accept_theirs` (B12 absorbed) and `SearchTEKoinModule.kt` as `accept_ours`, after confirming the Dagger `SearchTEModule` still exists. Verify there are no conflict markers. **Done**: settings 0 diff vs baseline; Koin module empty, no Koin consumer.
- [x] 3.3 Resolve `gradle/libs.versions.toml` with the baseline plus `vCode = "160"` and `vName = "3.5.1-simprints-fork-1"`. Run the post-merge fork identity check from `conflict-rules.md`. Verify the flavor `simprints` (`org.simprints.dhis2`), SDK `1.15.1-eyeseetea-fork-1`, `libsimprints` and the `@AGENTS-simprints.md` import are intact. **Done**: first whole-file `--theirs` dropped `libsimprints`; redone hunk-only (B18).
- [x] 3.4 Pause and review the easy batch with the user before the manual batch. Verify with an explicit user OK. **Done**: reviewed file by file with the user.

## 4. Priority checks for known 3.5.1 baseline changes

Commit: none (merge in progress). Record the expected delta in the notes before editing each file.

- [x] 4.1 ANDROAPP-7917 / ANDROAPP-7772 (card labels off the main thread, `DisplayNameProvider` deprecated) against §2.1 and §2.10. Resolve `TEICardMapperTest.kt`: drop `CustomLabelProvider`, keep the biometrics-mode stubs and `addToAllAttributes`. Verify `TEICardMapper`'s biometric blocks still run on the new flow and the test diff matches the expected delta. **Done** (2026-12-04): no fork block reads the labels; all `SearchTeiModel` sources go through the repository; `TEICardMapperTest` 6/6 in both flavors. Dead `addEnrollmentDate()` noted for `refactors-pending.md`.
- [x] 4.2 ANDROAPP-7697 / ANDROAPP-7944 (`NavigateToSingleProgram`) against §2.2. Verify `SelectBiometricsConfig` still runs when a single-program user is navigated straight into the program, or record the gap and stop to ask the user. **Done** (2026-12-04): gap confirmed (auto-navigation skipped `onItemClick`); user chose option A, the auto-navigation now calls `onItemClick`. Test first, red → green; `simprints` 7/7, `dhis2` 6/6 + 1 skipped.
- [x] 4.3 Resolve `FormViewModel.kt`: take Oslo's `replay = 1` and keep the `onFieldsLoadingListener` / `onFieldsLoadedListener` hooks. Check ANDROAPP-7825 and ANDROAPP-7591 in `FormView` / `FormRepositoryImpl` against the biometric form field and the B6 debounce. Verify the diff matches the expected delta. **Done** (2026-12-04): no Oslo change reaches the biometric field (`ProvideBiometricsAttribute` does not use `modifierWithFocus`; it reads only `value`; completion percentage untouched; `onSaveClick`/`onFinishDataEntry` path unchanged). On-device rotation check added to the checklist (flow 10 step 8). Inventory gap found (see notes).
- [x] 4.4 B16 against ANDROAPP-7717. Decide whether Oslo's `loadNavigationBarItems()` call fixes the duplicated panel after rotation. If it does, remove the `// EyeSeeTea fix` blocks in `DashboardViewModel` and `TeiDashboardMobileActivity`; if not, keep them on Oslo's shape. Verify the decision is recorded in the notes; the on-device check is in 8.2. **Done** (2026-12-04): Oslo fixes it only partly (reload after the fetch on `onResume`); fork fix kept unchanged, user decision.
- [x] 4.5 R8 repackaging (`1d177c0d8a`) and APK shrink (ANDROAPP-7784) against the `libsimprints` intent contract and the Simprints keep rules in `app/proguard-rules.pro`. Verify the keep rules still match or record what needs a release build. **Done** (2026-12-04): no rule change needed (Gson models fully `@SerializedName`, kotlinx config, `libsimprints` never covered by the removed keeps); minified release smoke test added to the checklist for 8.2.

## 5. Resolve the remaining manual conflicts

Commit: none (merge in progress).

- [x] 5.1 Resolve any remaining `manual_reapply_on_theirs` file from 2.4, starting from `develop-eyeseetea` and reapplying only the minimum Simprints delta, with `// EyeSeeTea customization - [spec title]`. Verify there are no conflict markers and each diff matches the expected delta. **Done (2026-12-04)**: none left; all 11 conflicts resolved in section 3.
- [x] 5.2 Pause and confirm with the user any file whose diff is significantly larger than expected. Verify with an explicit user OK, or "none". **Done (2026-12-04)**: none.

## 6. Build, deferred files and merge commit

Commit: 6.3 is the merge commit. It contains everything from sections 1–6 except 6.4 and 6.5. 6.4 is its own commit, "docs(simprints): complete customization-files inventory", made before section 7. 6.5 is its own commit, "fix(simprints): confirm identity with the GUID of the search result".

- [x] 6.1 Reconcile the §4 build files only as far as needed to compile, and migrate Simprints code that breaks on Oslo API changes mechanically (Compose/Koin BOMs, removed dependencies, `DisplayNameProvider`). Verify `./gradlew assembleSimprintsDebug` succeeds. **Done** (2026-12-04): `assembleSimprintsDebug` succeeds; the only migration was `BiometricsDuplicatesDialogModule` (ANDROAPP-7772 API removals).
- [x] 6.2 Run `./gradlew ktlintCheck` (`ktlintFormat` first if needed). Verify it passes. **Done** (2026-12-04): `ktlintCheck` passes without formatting.
- [x] 6.3 Commit the merge after the project review and the personal reviews (`clean-architecture-code-smells`, `pillar-based-testing`, `testing-code-smells`). Verify `git log -1` shows a merge commit with two parents. **Done** (2026-12-04): merge commit with parents `87852e02c8` and `e35c657353`. The reviews were skipped by user decision.

- [x] 6.4 Close the `customization-files.md` gap found in 4.3 (about 75 fork files outside the inventory; breakdown in the notes): assign every file the fork changes against `develop-eyeseetea` (outside docs and the flavor source sets) to its customization section by spec, review one by one the Oslo files changed without a biometrics keyword (e.g. `SearchTEExtra.kt`, `FormViewFragmentFactory.kt`, `FieldUiModel.kt`), drop pure formatting drift, add any missing `// EyeSeeTea customization - [Title]` comment in Oslo files only (not in fork-only files), and decide on `viewpagerdotsindicator/` (stale build folder?). Verify that re-running the sweep (fork diff vs baseline, paths not named in the inventory) leaves only explained entries. **Done** (2026-12-04). The sweep is now clean: 0 unexplained entries.
  - Inventory: about 75 files assigned to §2.1–2.4, 2.7 and 2.9–2.12, plus the test mock in §1.3.
  - Markers: 79 added in 41 Oslo files, and 6 malformed ones fixed (`// Eyeseetea`, `// EyeSeetea customization`, untitled).
  - Merge leftovers and formatting drift aligned with the baseline, in their own commit "chore(simprints): drop leftovers of old merges": `viewpagerdotsindicator/build/` (235 files), the stale `values-b+es+419` and `values-prs` copies, `EyeSeeTea.md`, `android_biometrics.md` restored, plus 5 drift-only Oslo files.
  - Unused fork code recorded in `refactors-pending.md` (user decision).

- [x] 6.5 Fix F1 (notes, "Emulator validation findings"): confirm identity (automatic and manual) must not crash on a TEI that is not on the device. Take the GUID from the search result (`SearchTeiModel.biometricsGuid()`), not from the local database. Write the failing unit test first. Verify the test passes, and that automatic confirm on a TEI found online only opens its dashboard and sends `CONFIRM_IDENTITY` with its GUID.

## 7. Automerge verification

Commit: one commit, "fix(simprints): recover customizations dropped by 3.5.1 automerge", only if 7.2 recovers code.

- [x] 7.1 For every file in `customization-files.md`, run `git diff develop-eyeseetea..HEAD -- <file>` (two-dot) and confirm that every documented customization line survived. Grep each file Oslo deleted or renamed for `biometric`/`simprints`. Verify there is a per-section result in the notes.
- [x] 7.2 Recover any customization code silently dropped in 7.1. Verify the recovered behavior with a test or a manual-checklist entry.

## 8. Validation

Commit: one commit for the checklist and notes updates.

- [x] 8.1 Clear the kapt/KSP caches, then run `./gradlew testSimprintsDebugUnitTest testDhis2DebugUnitTest testAndroidHostTest` and fix regressions. Verify all tests pass in both flavors and record the counts in the notes.
- [x] 8.2 Manually validate the flows in `upgrade-validation-checklist.md` on an emulator. Prioritize the high-risk capabilities (#1, #2, #9, #10, #13), priority checks 4.1, 4.2 and 4.4 (a single-program user, TEI cards in search, dashboard rotation in both directions). Verify each flow has a status in the checklist.
- [x] 8.3 (not run, user decision 2026-12-07; recorded in the notes) Retry `connectedSimprintsDebugAndroidTest` once. If it is still blocked by the Room identity-hash mismatch, record it as a carried-forward known issue. Verify the status is recorded.
- [x] 8.4 Apply the documentation decisions from the emulator validation (notes, "Emulator validation findings"):
  - F2: add the problem to `refactors-pending.md`, with repro and impact, and no solution.
  - F3: reword the "Credential-only match" scenario of `biometrics-duplicate-review-confirm-identity` and the flow 9 expected-result line in the checklist ("Verify", or the state of an earlier verification that is still valid).
  - Q1: reword checklist flow 1 step 5 and its expected result ("a TEI that is not on the device yet appears in the biometric results").

  Verify `npx openspec validate --specs --strict` passes.

## 9. Close out

Commit: 9.1–9.5 in one commit, "docs(simprints): close out 3.5.1 upgrade". 9.6 is its own commit, "chore(openspec): archive upgrade-to-3-5-1 change".

- [x] 9.1 Update `customization-files.md` with the surviving customizations, the new 3.5.1 file locations and any absorbed items. Verify every §2 entry points at existing files.
- [x] 9.2 Update `AGENTS-simprints.md`: current version `3.5.1-simprints-fork-1`, the upgrade context and the key-docs list. Verify by reading the file.
- [x] 9.3 Close out `upgrade-3.5.1-notes.md`: progress, finalization and proposed reusable rules. Add to the baseline candidates: the runbook should say when to create the OpenSpec upgrade change (before Phase 2). Verify `Status: closed`.
- [x] 9.4 Run `python3 eyeseetea-docs/scripts/check_upgrade_docs.py --client simprints`. Verify only the expected noise remains.
- [x] 9.5 Run `npx openspec validate --specs --strict`. Verify 14/14 pass.
- [x] 9.6 Archive this change. Verify `npx openspec list` no longer shows it as active.

## 10. Pull request

- [ ] 10.1 Push `feature-simprints/upgrade_3.5.1` and open a PR against `develop-simprints` in the style of PR #346, with `[skip size]` in the title and the known issues listed. Verify the PR URL and that the CI checks are green.
