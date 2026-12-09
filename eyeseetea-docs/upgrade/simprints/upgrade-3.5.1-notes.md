# Upgrade Notes — Simprints 3.5.1

Temporary working notes for this upgrade. Stable rules go to `conflict-rules.md`;
surviving customizations go to `customization-files.md`.

## Header

- Client: `simprints`
- Target version: `3.5.1-simprints-fork-1`
- Base branch: `develop-eyeseetea` (`e35c657353`, Oslo 3.5.1 + SDK `1.15.1-eyeseetea-fork-1`)
- Upgrade branch: `feature-simprints/upgrade_3.5.1`
- Started on: 2026-12-04
- Status: `closed`
- Fork base: `develop-simprints@87852e02c8` (PR #346); `origin/develop-simprints` has no
  commits ahead (checked 2026-12-04, task 1.4)
- OpenSpec change: `openspec/changes/upgrade-to-3-5-1/` (written after the merge started)

## Inherited context from the 3.5.0 upgrade

Re-checked against `develop-eyeseetea@e35c657353` on 2026-12-04 (task 1.3).

| Item | Status at 3.5.0 close | Verified now | Action in this upgrade |
|------|----------------------|--------------|------------------------|
| B3: OpenSpec scaffolding 1.2.0 in baseline vs 1.8.0 in fork | pending | **still pending** (baseline `.claude/skills/openspec-*` `generatedBy: "1.2.0"`) | no `.claude/` conflict this round; fork stays on `1.8.0` |
| B6: `fieldListChannel` `DROP_OLDEST` race | pending | **still pending** (`FormViewModel.kt:126` in baseline) | the `EnrollmentActivity` 500 ms debounce (`PENDING_SAVE_DEBOUNCE_MS`) is intact; re-verify with priority check 4.3 and on device |
| B7: 2 test-quality rules missing from baseline OpenSpec template | partially promoted | **promoted** (`6c24d641ef`: observable behavior + test named by contract) | closed; fork `openspec/config.yaml` already has them |
| B9: flavor-copy drift rule for `conflict-rules.md` | proposed | **not in baseline `conflict-rules.md`** | applied by hand (task 2.2: empty); still to promote |
| B12: Sonatype 429 | in baseline (`d56ca188d5`) | **absorbed and superseded** by Oslo #5326 (`includeGroupAndSubgroups("org.hisp.dhis")`) | `settings.gradle.kts` `accept_theirs`; drop the B12 line from `customization-files.md` §1.3 at close-out |
| B13: customization tests must not assume the Simprints flavor | proposed | **not in baseline `conflict-rules.md`**; already in `AGENTS-simprints.md` | run `testDhis2DebugUnitTest` too (task 8.1); still to promote |
| B14: two workflows with overlapping tests | open | **still open**: baseline `eyeseetea-main.yml` runs `testEyeseeteaDebugUnitTest`; fork keeps `testSimprintsDebugUnitTest` (automerged, no conflict) | no action; check the fork line survives at close-out |
| B15: duplicate `PostMetadataSyncModule` in `dhis2Training` | removed in baseline (`28b1dcc67a`) | **absorbed** | Simprints copy (`app/src/simprints/java/org/dhis2/di/PostMetadataSyncModule.kt`) unaffected |
| B16: duplicated panel after rotating the TEI dashboard | `// EyeSeeTea fix` kept in fork | **partly fixed by Oslo** ANDROAPP-7717 (`7e0c3e8e0b`): items reload on `onResume` after the fetch; flash and portrait reselection not covered | fork fix kept (4.4, user decision); re-check next upgrade |

Known issues carried forward: `connectedSimprintsDebugAndroidTest` not run (Room
identity-hash mismatch); checklist flows 15 and 9 step 5 blocked by Simprints.

## Progress

- baseline prepared: `yes` (PR #348 upgrade, PR #349 customizations doc)
- merge started: `yes` (11 conflicted files)
- preclassification complete: `yes` (2026-12-04, pending user review, task 2.7)
- easy conflicts resolved: `yes` (2026-12-04, 9 of 11; manual pending: `TEICardMapperTest.kt`, `FormViewModel.kt`)
- manual conflicts pending: `no` (all 11 resolved 2026-12-04; priority checks 4.1–4.5 done)
- validation started: `yes` (done 2026-12-07, see the checklist)

## Post-merge fork identity check

- `vName`/`vCode`: resolved as `3.5.1-simprints-fork-1` / `160`; `libsimprints 2024.2.2` kept in the catalog and in `app/build.gradle.kts`; `simprints` flavor (`org.simprints.dhis2`) and `@AGENTS-simprints.md` import intact (task 3.3).
- `dhis2sdk`: `1.15.1-eyeseetea-fork-1` from baseline (correct, automerged).
- Removed catalog entries (`cardview`, `legacysupport`, `compose`): not used by fork code
  (biometrics duplicates dialog uses `MaterialCardView` from Material).
- Flavor source sets `app/src/simprints/` and `app/src/simprintsDebug/` present; `simprints`
  flavor still defined in `app/build.gradle.kts`.

## Decisions

| File | Classification | Expected delta | Customization | Status | Notes |
|------|----------------|----------------|---------------|--------|-------|
| `gradle/libs.versions.toml` | manual_reapply_on_theirs | `vCode = "160"`, `vName = "3.5.1-simprints-fork-1"` | n/a (fork identity) | resolved_manual_merge | Only the version hunk resolved; the automerged `libsimprints` entries kept. Fork delta = vName + 2 `libsimprints` lines, same as 3.5.0. A first `git checkout --theirs` dropped `libsimprints`; redone with `git checkout -m` (see B18) |
| `settings.gradle.kts` | accept_theirs | none | n/a | resolved_keep_theirs | Fork carried an `EyeSeeTea fix` for the Sonatype 429 (`snapshotsOnly()`); baseline now solves the same problem with `includeGroupAndSubgroups("org.hisp.dhis")`. Absorbed. |
| `app/.../main/program/ProgramModule.kt` | manual_reapply_on_theirs | keep both: biometrics imports + `selectBiometricsConfig` arg, after base `NavigateToSingleProgram(programRepository)` | Biometrics Configuration Selection Per Program Or Org Unit Group | resolved_manual_merge | Additive; both sides added a constructor arg at the same spot. Order: base `NavigateToSingleProgram` then fork `selectBiometricsConfig` (last). Fork delta +23/-0 vs baseline, same as 3.5.0 |
| `app/.../main/program/ProgramViewModel.kt` | manual_reapply_on_theirs | keep both constructor params and imports | Biometrics Configuration Selection Per Program Or Org Unit Group | resolved_manual_merge | Same pattern and order. Fork delta +11/-0 vs baseline, same as 3.5.0. Single-program auto-navigation (line 118) bypasses `onItemClick`, so `selectBiometricsConfig` is not called there: priority check 4.2 |
| `app/.../main/program/ProgramViewModelFactory.kt` | manual_reapply_on_theirs | keep both params/args/imports | Biometrics Configuration Selection Per Program Or Org Unit Group | resolved_manual_merge | Same pattern and order; positional args match the `ProgramViewModel` constructor. Fork delta +3/-0, same as 3.5.0 |
| `app/src/test/.../ProgramViewModelTest.kt` | manual_reapply_on_theirs | keep both mocks/args/imports | Biometrics Configuration Selection Per Program Or Org Unit Group | resolved_manual_merge | Same pattern and order. Fork delta +7/-0, same as 3.5.0. Runs in 8.1 |
| `app/.../searchTrackEntity/SearchTEScreenState.kt` | manual_reapply_on_theirs | keep both `biometricsMode` and base `canSync` | Biometrics Mode Controls Per Program | resolved_manual_merge | `canSync` then fork `biometricsMode` last. Fork delta +3/-0, same as 3.5.0. Automerged `SearchTEIViewModel` mixed Oslo's named out-of-position `canSync = ...` with the fork's positional last argument, which does not compile: the 3 `SearchList(...)` calls (MAP uses `BiometricsMode.zero`) now pass `biometricsMode = ...` by name. Fork-only lines, delta still +255/-10 |
| `app/.../searchTrackEntity/SearchTeiModel.java` | manual_reapply_on_theirs | keep base `enrollmentLabel`/`followUpLabel` accessors + fork `getAllAttributeValues()` | Biometrics In TEI Cards, TEI Dashboard, Enrollment, And TEI Form | resolved_manual_merge | Additive: base label accessors, then fork `getAllAttributeValues()` / `addToAllAttributes()` / `biometricsGuid()` grouped at the end. Fork delta +34/-0, same as 3.5.0. Pre-existing: a `// EyeSeeTea customization` comment sits above the static import (line 3), against the no-comments-in-imports rule |
| `app/.../searchTrackEntity/di/SearchTEKoinModule.kt` | accept_ours | keep module empty | Biometric Search Integration | resolved_keep_ours | Baseline only dropped `displayNameProvider`. The Dagger `SearchTEModule` still exists and `SearchTEActivity` still injects the factory via Dagger, so the rationale in the file note still holds |
| `app/src/test/.../TEICardMapperTest.kt` | manual_reapply_on_theirs | base: no `CustomLabelProvider`, labels set on `SearchTeiModel`; fork: keep `SharedPreferences` biometrics-mode stubs + `addToAllAttributes` loop | Biometrics In TEI Cards, TEI Dashboard, Enrollment, And TEI Form | resolved_manual_merge | Fork delta +122/-0, same as 3.5.0. Base moved follow-up/enrollment labels from `CustomLabelProvider` into `SearchTeiModel` (ANDROAPP-7772 area). Drop `customLabelProvider` from fork side |
| `form/.../ui/FormViewModel.kt` | manual_reapply_on_theirs | keep fork `onFieldsLoadingListener`/`onFieldsLoadedListener` hooks, take base `replay = 1` | Biometrics In TEI Cards, TEI Dashboard, Enrollment, And TEI Form | resolved_manual_merge | Fork delta +15/-1, same as 3.5.0 (a first resolution kept both `0` and `replay = 1`, which does not compile; fixed). Base changed `shareIn` replay 0 → 1 (ANDROAPP-7676 landscape). With replay=1 the loaded listener is not re-invoked on resubscribe, since it runs in `map` upstream — verify no double side effects |

### Automerged inventory files touched by the baseline range (task 2.4)

Method: inventory paths from `customization-files.md` crossed with
`git diff --name-only 89b2f2e3bb e35c657353`; for each file, the fork delta before the merge
(`89b2f2e3bb..87852e02c8`) is compared with the fork delta now (working tree vs
`e35c657353`). Equal numstat means the automerge kept the fork lines and only Oslo's lines
moved. This is a line-count check, not a semantic one: priority checks (section 4 of
`tasks.md`) and the Phase 7 verification still apply.

| File | Section | Fork delta before → now | Baseline change | Classification | Expected delta | Status | Notes |
|------|---------|-------------------------|-----------------|----------------|----------------|--------|-------|
| `SearchTEIViewModel.kt` | §2.3, §2.4, §2.5, §2.8, §2.9 | +255/-10 → +255/-10 | +9/-9 | manual_reapply_on_theirs (automerged) | none | resolved_manual_merge | ANDROAPP-7860 `canSync` (named, out of position) broke the fork's positional `biometricsMode`: now passed by name in the 3 `SearchList` calls. Compile check in 6.1 |
| `SearchTEActivity.kt` | §2.9 | +275/-6 → +275/-6 | +3/-2 | manual_reapply_on_theirs (automerged) | none | needs_validation | |
| `SearchRepositoryImplKt.kt` | §2.10 | +11/-6 → +11/-6 | +8/-1 | manual_reapply_on_theirs (automerged) | none | needs_validation | ANDROAPP-7917 labels off the main thread: priority check 4.1 |
| `SearchTeiViewModelFactory.kt` | §2.8 | +9/-0 → +9/-0 | +0/-3 | manual_reapply_on_theirs (automerged) | none | needs_validation | baseline drops `displayNameProvider` |
| `TEICardMapper.kt` | §2.4, §2.9, §2.10 | +183/-10 → +183/-10 | +33/-48 | manual_reapply_on_theirs (automerged) | none | needs_validation | labels now from `SearchTeiModel`, `CustomLabelProvider` removed: priority check 4.1 |
| `SearchTEIViewModelTest.kt` | §2.4, §2.9 | +42/-7 → +42/-7 | +80/-7 | manual_reapply_on_theirs (automerged) | none | needs_validation | runs in 8.1 |
| `TeiDashboardMobileActivity.kt` | §2.10 + B16 fix | +46/-10 → +46/-10 | +31/-16 | manual_reapply_on_theirs (automerged) | none, or remove B16 fix | needs_validation | priority check 4.4 |
| `DashboardViewModel.kt` | §1.3 (transfer cache) + B16 fix | +39/-0 → +39/-0 | +24/-11 | manual_reapply_on_theirs (automerged) | none, or remove B16 fix | needs_validation | ANDROAPP-7717: priority check 4.4 |
| `TEIDataFragment.kt` | §2.4, §2.10 | +232/-1 → +232/-1 | +16/-3 | manual_reapply_on_theirs (automerged) | none | needs_validation | |
| `TeiDetailDashboard.kt` | §2.4 | +21/-1 → +21/-1 | +3/-2 | manual_reapply_on_theirs (automerged) | none | needs_validation | |
| `form/.../FormView.kt` | §2.10 | +63/-2 → +63/-2 | +130/-75 | manual_reapply_on_theirs (automerged) | none | needs_validation | ANDROAPP-7825 focus change: priority check 4.3 |
| `form/.../FormRepositoryImpl.kt` | §2.10 | +2/-1 → +2/-1 | +85/-16 | manual_reapply_on_theirs (automerged) | none | needs_validation | ANDROAPP-7591 not-unique error as field: priority check 4.3 |

Inventory files touched by the baseline that also conflicted are in the Decisions table
above. §1.2 localized `strings.xml` hits are `app/src/main` resources, not the flavor ones
the inventory refers to: no action.

### §3 out-of-scope areas (task 2.5)

| File / area | Baseline change | `biometric`/`simprints` grep | Fork drift vs baseline | Classification | Status |
|-------------|-----------------|------------------------------|------------------------|----------------|--------|
| `login/` KMP module (13 files, incl. `LoginModule.kt`, `CredentialsViewModel.kt`, `WebRecoveryr*.kt`) | ANDROAPP-7753 recovery URL and related | 9 hits in `LoginModule.kt`, all Oslo's own biometric (fingerprint) login, not Simprints | none | accept_theirs (automerged) | resolved_keep_theirs |
| `app/.../usescases/login/` (`LoginModule.kt`, `SyncBiometricsConfig.kt`) | not touched | fork lines (+45, +21) | kept: the §3 exception (biometrics config sync at login) | n/a | resolved_keep_ours |
| `OpenIdSession.kt`, notifications | not touched | — | none | n/a | resolved_keep_theirs |
| `SyncStatusDialog.kt` | +17/-14 | 0 hits | none | accept_theirs (automerged) | resolved_keep_theirs |
| `app/src/eyeseetea/.../GranularSyncModule.kt` | B8 ktlint fix | 0 hits | none (other fork's flavor) | accept_theirs (automerged) | resolved_keep_theirs |

### §4 / §1.3 shared drift and build files (task 2.6)

| File | Conflicted | Classification | Expected delta | Status |
|------|-----------|----------------|----------------|--------|
| `gradle/libs.versions.toml` | yes | manual_reapply_on_theirs | fork identity + `libsimprints`; SDK now equals baseline (`1.15.1-eyeseetea-fork-1`) | resolved_manual_merge |
| `settings.gradle.kts` | yes | accept_theirs | none (B12 absorbed) | resolved_keep_theirs: 0 diff vs baseline; `Include SDK's modules` block intact |
| `app/build.gradle.kts` | no | defer_after_build_verification | `simprints` flavor + `BIOMETRICS_ENABLED`; fork delta +10/-0 before and now | needs_validation (6.1); baseline +5/-5 is the Compose/Koin BOM move (ANDROAPP-7870) |

§4 "Shared drift still differing" in `customization-files.md` is empty; nothing else to classify.

### Phase 7

- Run the automerge verification rule over every file in
  `eyeseetea-docs/customizations/simprints/customization-files.md`, including files the
  baseline did not touch.

## Priority checks

- **4.2 `NavigateToSingleProgram` vs §2.2 (resolved 2026-12-04, user decision: option A).**
  Oslo ANDROAPP-7697 auto-opens the only program with `view.navigateTo(...)`, skipping
  `onItemClick`, so `SelectBiometricsConfig` never ran for single-program users (the flag is
  cleared on every `SplashActivity.goToMain()`, so it happens on every app start). This broke
  the spec scenario "User navigates into a program". Fix: the auto-navigation calls
  `onItemClick(result.first())` (one Oslo line changed, `// EyeSeeTea customization` with
  Base/Simprints behavior). Behavior in `dhis2` is unchanged (Oslo's `onItemClick` only calls
  `view.navigateTo`). Test first: `ProgramViewModelTest` "selects the biometrics config of the
  only program when it is opened automatically" (real `SelectBiometricsConfig`, fake
  repository at the boundary, `assumeTrue(BIOMETRICS_ENABLED)`): red (`was: null`) → green.
  `simprints` 7/7, `dhis2` 6/6 + 1 skipped. Pre-existing, out of scope: `onItemClick` launches
  the selection and navigates without waiting for it (theoretical race) → `refactors-pending.md`.
- **4.1 ANDROAPP-7917 / ANDROAPP-7772 vs §2.1 / §2.10 (resolved 2026-12-04).** Oslo now
  resolves the enrollment and follow-up labels off the main thread in the (now `suspend`)
  `SearchRepositoryImplKt.mapTrackedEntitySearchItemResultToSearchTeiModel` and stores them in
  `SearchTeiModel`; `TEICardMapper` only reads them. None of the fork blocks in `TEICardMapper`
  (initials avatar, biometric/NHIS attribute filter, biometric/NHIS icons and age threshold,
  `mapForConfirmationDialog`, optional sync button) reads the labels; fork delta unchanged
  (+183/-10). Every `SearchTeiModel` that reaches `map()` comes from the repository (Oslo search,
  biometric search at `SearchTEIViewModel.kt:657` and `:1321`, duplicates dialog), so labels are
  set; the confirmation dialog shows no labels. `TEICardMapperTest`: 6/6 in `simprints` and in
  `dhis2`. Pre-existing, out of scope: `TEICardMapper.addEnrollmentDate()` (fork, private) is never
  called and still uses the blocking `formatWithEnrollmentLabel` → `refactors-pending.md` at
  close-out. On device (8.2): completed/cancelled and follow-up labels on search and duplicates
  cards, plus biometric/NHIS icons.
- **4.3 form changes vs the biometric field (resolved 2026-12-04).** `FormViewModel` `replay = 1`
  (ANDROAPP-7676): hooks run inside `map`, upstream of `shareIn`, so a new collector gets the
  already-processed list. ANDROAPP-7825 (`FieldProvider` `isFocused` → `hasFocus`) only touches
  `modifierWithFocus`, which `ProvideBiometricsAttribute` does not receive. `FormRepositoryImpl`
  (7591 not-unique error in the field, 7937 `refreshOptions`, mandatory-field rules, 7772
  `userFriendlyValue` display names) does not touch `calculateCompletionPercentage`, the only fork
  change there; the biometric component reads only `value`. Edge case, no action: the biometric
  component paints no field errors, so a not-unique error on the biometrics attribute (before a
  dialog) would not show; GUIDs come from Simprints, so a collision is unlikely. `FormView`
  leave-form refactor (7676/7699): `onSaveClick()` unchanged, `leaveForm()` falls back to
  `onFinishDataEntry`, `EnrollmentActivity` calls `onBackPressed()` with the defaults. Manual check
  added to the checklist: flow 10 step 8 (rotate the enrollment form opened after a biometric
  search, then `registerLast`), plus flow 2 step 7 (4.2) and the card labels in flow 10 step 1 (4.1).
- **4.4 B16 vs ANDROAPP-7717 (resolved 2026-12-04, user decision: keep the fork fix).** Oslo now
  calls `loadNavigationBarItems()` at the end of `fetchDashboardModel()`, which `onResume()` reaches
  through `updateDashboard()` after every rotation. It covers B16 only partly: portrait → landscape
  the items and the duplicated panel correct themselves only after the database fetch (likely a
  visible flash), and landscape → portrait keeps the previously selected tab instead of `DETAILS`.
  The fork fix (`reloadNavigationBarItems()` + `removeRestoredDetailsFragmentInLandscape()`) acts
  in `onCreate`, before that fetch, and coexists with Oslo's reload (both load the same items).
  Kept unchanged; re-check on the next upgrade. On device: dashboard rotation in both directions
  (checklist, 3.5.1 status section).
- **4.5 R8 repackaging and APK shrink vs the fork (resolved 2026-12-04, no rule change).** Oslo adds
  `-repackageclasses 'r8'` (`1d177c0d8a`) and drops the broad keeps for `org.hisp.dhis.**`,
  `androidx.**`, `material.**` and `org.dhis2.maps.**` (ANDROAPP-7784). The fork does not change
  `app/proguard-rules.pro`. Reflection in fork code: the six Simprints response models
  (`models/sid/*SID.kt`) are read with `Gson().fromJson` and every field has
  `@field:SerializedName`, which the Gson `@SerializedName` keep rules (still present) cover;
  `BiometricsConfigDTO` uses kotlinx.serialization (generated serializers, library rules).
  `libsimprints` 2024.2.2 ships no consumer rules, and the removed keeps never covered it.
  Remaining risk: the fork has only ever been validated on debug APKs (no R8), so a minified
  release smoke test is added to the checklist for 8.2.
- **Inventory gap (found during 4.3; task 6.4).** `customization-files.md`
  misses fork files, so the automerge verification rule cannot cover them. Started from
  `FieldProvider.kt` (+53/-46, biometric branch with no `// EyeSeeTea customization` comment) and
  `FieldViewModelFactoryImpl.kt` (+18, `createBiometrics`). A rough sweep (fork diff vs baseline,
  paths not named in the inventory, excluding docs and flavor source sets) gives about 90 files
  besides translations, e.g. `form/` (`EnrollmentRepository`, `FieldUiModel`,
  `FieldViewModelFactory`, `FormViewFragmentFactory`, biometric components, `styles.xml`),
  `commons/` (`Constants.java`, `biometrics/`, `BasicPreferenceProvider*`), `app/`
  (`SearchTEModule.java`, `SearchTeiLiveAdapter`, `SearchTEUi`, `EnrollmentModule`, `FormInjector`,
  layouts, `AndroidManifest.xml`), `tracker/.../SearchTrackedEntities.kt`, biometrics tests. The
  count overestimates (directory entries in the inventory only matched the immediate folder;
  `viewpagerdotsindicator/` shows 235 paths that look like a stale build folder).
  Follow-up check (same day): only 2 files are whitespace-only; 12 are covered by inventory
  folder entries (false positives); the real gap is about 75 files: 33 fork-only files outside
  inventoried folders (`commons/.../biometrics/`, `BasicPreferenceProvider*`, `form/` biometric
  components and drawables, biometrics tests), 24 Oslo files with biometrics code (including
  `ProgramModule`, `ProgramViewModelFactory`, `ProgramViewModelTest`, `SearchTEModule.java`,
  `EnrollmentModule`, `TEIDataContracts`, `AndroidManifest.xml`, `strings.xml`), and 20 Oslo files
  changed without a biometrics keyword to review one by one (e.g. `SearchTEExtra.kt` adds
  `mapToJsonString`). **User decision: full sweep as task 6.4, before section 7.**
  **Closed (6.4, 2026-12-04).**
  - The ~246 merge leftovers are aligned with the baseline: Oslo had renamed or removed them, and the fork kept them in 2025 merges.
  - About 75 files are now in the inventory, and 79 markers were added.
  - Dead code went to `refactors-pending.md`.
  - Pre-existing inventory entries that point at missing paths (§3 notifications/granular sync, `SyncPresenterImpl.kt`, an elided `tracker/.../SearchTrackedEntities.kt`) are left for 9.1.
- **Side result: full `:app:testSimprintsDebugUnitTest` passed (2026-12-04, 1022/1022).** Gradle
  applied `--tests` only to the last task in the command, so the `simprints` suite ran whole.
  Not a substitute for 8.1: `dhis2` and `testAndroidHostTest` still pending, and code may still change.
- **Compile fix found while running 4.2 (part of 6.1).** `BiometricsDuplicatesDialogModule.kt`
  (Simprints-only, no git conflict) used APIs removed by ANDROAPP-7772: `DisplayNameProviderImpl`
  in `FieldViewModelFactoryImpl` and `CustomLabelProvider` in `TEICardMapper`. Migrated the same
  way Oslo did in `SearchTEModule.java` (+1/-14). The dialog's cards keep their enrollment and
  follow-up labels: its `SearchTeiModel`s come from
  `searchRepositoryKt.mapTrackedEntitySearchItemResultToSearchTeiModel`, which sets them.

## Automerge verification (2026-12-07)

**Method:** compared with the merged baseline (`e35c657353`), at `3240b8b9e4` (merge plus cleanup, before the F1 fix). Every line the fork added or changed before the merge, in every file it touched, was looked for after it, counting occurrences. Files Oslo deleted or renamed were searched for `biometric`/`simprints`: none matched.

**Result: no customization code was dropped, nothing to recover.**

| Inventory section | Result |
|---|---|
| §1 flavor surface and build wiring | Intact. `vName` moved to `3.5.1-simprints-fork-1`. `settings.gradle.kts` takes the baseline version of the Sonatype filter |
| §2.1, §2.3 search and mode controls | Intact. `SearchTEIViewModel` only changed to named arguments |
| §2.2 configuration selection | Intact. The `KoinInitialization.kt` registration is now identical to the baseline |
| §2.4–§2.8, §2.11–§2.14 | Intact |
| §2.9 duplicates and confirm identity | Intact. `BiometricsDuplicatesDialogModule` follows the 3.5.1 constructors of `FieldViewModelFactoryImpl` and `TEICardMapper` |
| §2.10 TEI cards, dashboard, enrollment, form | Intact. Some old marker comments were replaced by titled ones |
| §3 out of scope | Not checked for preservation |

Other differences are the leftovers removed on purpose in `a225653624`. Stale inventory paths in §2.9 and §3 are left for task 9.1.

## Emulator validation findings (2026-12-04)

Flows 1, 9 and 10 were run on a phone AVD and a tablet AVD (`Pixel_Tablet_API_34`) against `simprints-dev`. The build was the uncommitted merge.
- **The 3.5.1-specific checks pass:**
  - flow 10 step 8, enrollment form rotated twice, then `registerLast` in 1.7 s;
  - flow 10 step 6, landscape dashboard;
  - B16, dashboard rotated both ways;
  - flow 10 step 1, follow-up label on the search and duplicates-dialog cards.
- **Not tested:** the completed/cancelled card label, because Child Health had no such enrollment.

None of the findings below comes from the merge: none of the files involved is changed by it.

- **F1. Crash in automatic confirm identity on a TEI that is not on the device.**
  - **Repro:** identify returns one match with `isVerified=true` whose TEI was found online but never downloaded.
  - **Crash:** `NullPointerException` in `SearchTEPresenter.getBiometricsValueFromTEI` ← `getBiometricsAttributeValue` ← `sendAutomaticBiometricsConfirmIdentity`.
  - **Cause:** `getBiometricsAttributeValue` reads the TEI from the local database only. The manual confirm path called the same function, but it did not crash: a TEI that is not on the device never reaches the confirmation dialog (F4).
  - **Pre-existing:** the code is unchanged since `4ae9b53909` (2025-10).
  - **User decision: fix it in this upgrade**, as its own commit after the merge commit (task 6.5).
  - **Fixed (2026-12-07):** the GUID comes from the search result, in `ConfirmIdentityAutomaticallyUseCase` and `ConfirmIdentityManuallyUseCase`. Checked on an emulator: automatic confirm on a TEI found online only sends `CONFIRM_IDENTITY` and opens its dashboard.
- **F4. On a TEI that is not on the device, tapping its card skips the confirmation dialog.** The card downloads the TEI and opens the dashboard, so no `CONFIRM_IDENTITY` is sent (`SearchTeiLiveAdapter`, `isOnline` branch). Recorded in `refactors-pending.md`.
- **F5. Automatic confirm on a TEI that is not on the device does not store the verification**, because it is saved before the TEI is downloaded (`updateBiometricsAttributeValue` returns early). Recorded in `refactors-pending.md`.
- **F2. A result card tapped within about 1 s of the biometric results appearing opens the dashboard without the confirmation dialog.**
  - **Effect:** no `CONFIRM_IDENTITY` is sent and no verification is stored.
  - **Seen:** twice when tapping in under 1 s. Never with a 3 s wait (4 of 4).
  - **Suspected cause (not confirmed):** `sequentialSearch` is set with `postValue` (`SearchTEIViewModel`) and read on click (`SearchTEPresenter.onSearchTEIModelClick`).
  - **Pre-existing.**
  - **User decision: record the problem in `refactors-pending.md`, do not fix it in this upgrade** (task 8.4).
- **F3. A credential-only match confirmed manually leaves the dashboard on the neutral "Verify", not "Verification failed".**
  - **Spec wording:** the "Credential-only match" scenario of `biometrics-duplicate-review-confirm-identity`, and the flow 9 expected result in the checklist, say "failed".
  - **What the code does:** nothing ever stores a failure on that path. "Verification failed" only follows a dashboard verify that returns `NoMatch`. This has been the case since at least `13b1181cfc` (2026-09-24), unchanged by the merge.
  - **User decision: fix the documents, not the app.** The spec scenario and the checklist line should say "Verify", or the state of an earlier verification that is still valid (task 8.4).
- **Q1. Flow 1 step 5 (search the GUID as text) cannot be run.**
  - **Why:** the fork hides the biometrics attribute from the search form on purpose (`SearchTEIViewModel`, `.filter { it.label.isNotBiometricText() }`). Oslo would otherwise show it, because the attribute is `unique`.
  - **The spec point is still met:** the biometric search returned a TEI that was not on the device (`PrwyzJgm9hq`), which only the DHIS2 server search can do.
  - **User decision: reword the step** to "a TEI that is not on the device yet appears in the biometric results". The spec stays as it is (task 8.4).

- **F6. The app crashes when no `default` biometrics config exists** (found 2026-12-07, flow 2 step 6). Pre-existing. **User decision: record it in `refactors-pending.md`, do not fix it in this upgrade.**

## Improvements to promote to `develop-eyeseetea`

- **B17. The runbook never says when to create the OpenSpec upgrade change.**
  `upgrade-plan-client-forks.md` goes straight from Phase 1 (baseline) to Phase 2
  (merge). In 3.5.0 the change (`upgrade-to-3-5-0`) was written before the merge and
  drove it; in 3.5.1 the merge was started first and the change was written afterwards
  (`openspec/changes/upgrade-to-3-5-1/`, 2026-12-04), so the first preclassification
  only covered the conflicted files. Problem only, no design agreed: the runbook should
  state the step for forks that use OpenSpec.

- **B18. `git checkout --theirs/--ours <file>` takes the whole file, not only the
  conflicted hunks.** On `libs.versions.toml` it silently dropped the fork's automerged
  `libsimprints` entries (caught by diffing against the pre-merge fork delta). Candidate rule
  for `conflict-rules.md`: before a whole-file `--theirs`/`--ours`, compare
  `git diff <old-base> <fork-head> -- <file>` with what the conflicted hunks contain; if the
  fork (or base) has other hunks, resolve the conflicted hunk only and keep the rest.
  Verified `settings.gradle.kts` (fork delta was only the 429 fix) and `SearchTEKoinModule.kt`
  (baseline change was only `displayNameProvider`, inside the definitions we drop): nothing lost.

## Open Questions

- none yet

## Validation Notes

- **`connectedSimprintsDebugAndroidTest` (task 8.3): not run (user decision, 2026-12-07).** Carried forward as a known issue: blocked by a Room identity-hash mismatch in 3.4.1 / 3.4.2, root cause not found.

- **Minified release build (2026-12-07, task 4.5 check):** `assembleSimprintsRelease` signed with the debug key, on an emulator. Login and config sync, identify, manual confirm identity, `registerLast` and verify from the dashboard work, with no crash. Upload of the new TEI not verified: the server rejected it because mandatory test fields were left empty.

- **Unit tests (2026-12-07, `a25cf05b93`):** `testSimprintsDebugUnitTest testDhis2DebugUnitTest testAndroidHostTest`, kapt/KSP caches cleared and all tasks rerun: 2476 run, 2471 passed, 0 failed, 5 skipped.

- **Manual flows:** see `upgrade-validation-checklist.md` ("Status: 3.5.1 upgrade").

- **Docs checks (2026-12-07):** `check_upgrade_docs.py --client simprints` exits 1 with expected noise only: the list of files that still differ from `develop-eyeseetea` and the marker `avoid calls to database in recompositions` (documented in §1.3, no spec). `openspec validate --specs --strict`: 14 passed.

## Finalization

- surviving customizations moved to `customization-files.md`: `yes` (task 9.1)
- stable rules moved to `conflict-rules.md`: `no`. Proposed, still to add: B9 (flavor-copy drift check after a merge), B13 (customization tests must not assume the fork flavor) and B18 (compare the fork delta before a whole-file `--theirs`/`--ours`)
- temporary notes ready to archive/remove: `yes`
- unexplained shared drift remaining: `none` (§4 of `customization-files.md` is empty)

Carried forward: `connectedSimprintsDebugAndroidTest` not run (task 8.3); pass with the Simprints app on a real device still pending; defects F2, F4, F5 and F6 in `refactors-pending.md`; B16 landscape fix kept in the fork.
