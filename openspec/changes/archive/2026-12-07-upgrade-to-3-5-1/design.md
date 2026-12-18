## Context

See `proposal.md` - Why / What Changes. This design covers only the merge and
conflict-resolution approach for moving the Simprints fork from `develop-eyeseetea`
3.5.0 (merge-base `89b2f2e3bb`) to 3.5.1 (`e35c657353`).

Current state (2026-12-04):
- `feature-simprints/upgrade_3.5.1` was branched from `develop-simprints@87852e02c8`
  and the merge of `origin/develop-eyeseetea` is **in progress and uncommitted**,
  with 11 conflicted paths. This change was written after the merge started; the
  merge stays open so nothing is lost.
- A first classification of the 11 conflicted paths is already in
  `eyeseetea-docs/upgrade/simprints/upgrade-3.5.1-notes.md`. It does not yet cover
  the non-conflicted inventory files, §3 or §4.
- The 3.5.0 upgrade is closed and archived
  (`openspec/changes/archive/2026-11-13-upgrade-to-3-5-0/`).
- Baseline changes besides Oslo 3.5.1: CI guards for Slack/BrowserStack/Sonar,
  Sonatype filter, `dhis2Training` duplicate module removal, a ktlint fix in the
  `eyeseetea` flavor, `Either` for typed domain outcomes, and the observable-behavior
  test rules in the OpenSpec config template.
- `eyeseetea-docs/upgrade/conflict-rules.md` is the canonical merge guide; this
  design defers to it for classification mechanics.

## Goals / Non-Goals

**Goals:**
- Finish the merge of `develop-eyeseetea` 3.5.1 with all 14 active Simprints
  capabilities intact and behaviorally unchanged.
- Classify every conflicted file and every file in `customization-files.md` before
  editing it.
- Catch silent loss: automerge drops in shared files and flavor-copy drift.
- Decide B16 (landscape fix) against Oslo ANDROAPP-7717.
- Leave `customization-files.md`, the validation checklist, `AGENTS-simprints.md`
  and `upgrade-3.5.1-notes.md` resumable from cold.

**Non-Goals:**
- Changing what any capability does (`skip_specs: true`).
- Adopting the new baseline `Either` type in Simprints code.
- Finishing the Dagger → Koin migration of the search screen: `SearchTEKoinModule`
  stays empty for as long as the Dagger `SearchTEModule` exists.
- B3 (scaffolding bump in baseline) and `refactors-pending.md` entries.

## Decisions

**Classification order.** Same as 3.5.0, per `conflict-rules.md` "Mandatory
post-merge preclassification":
1. **Direct flavor files** (`app/src/simprints/**`, `app/src/simprintsDebug/**`):
   `accept_ours`. The flavor-copy drift check (B9) over
   `origin/upstream/3.5.0..origin/upstream/3.5.1 -- app/src/dhis2*` is empty, so
   there is nothing to port. Also confirm that removing the `dhis2Training` copy of
   `PostMetadataSyncModule` does not affect the Simprints copy (the `simprints`
   source set does not compile `src/dhis2/java`).
2. **`customization-files.md` §2**, conflicted or not. Conflicted files as already
   classified in the notes:
   - `manual_reapply_on_theirs`, additive (keep both sides): `ProgramModule`,
     `ProgramViewModel`, `ProgramViewModelFactory`, `ProgramViewModelTest`,
     `SearchTEScreenState`, `SearchTeiModel`.
   - `manual_reapply_on_theirs`, reshaped by Oslo: `TEICardMapperTest` (labels
     moved to `SearchTeiModel`), `FormViewModel` (`replay = 1`).
   - `accept_ours`: `SearchTEKoinModule` (still empty; the Dagger module and
     injection still exist).

   Named priority checks, done before the rest of the manual batch:
   - (a) ANDROAPP-7917 / ANDROAPP-7772: search card labels resolved off the main
     thread and set on `SearchTeiModel`; the biometric blocks in `TEICardMapper`
     must still run on the new flow (§2.1, §2.10).
   - (b) ANDROAPP-7697 / ANDROAPP-7944, `NavigateToSingleProgram`: when the user has
     a single program, the app navigates straight into it. `SelectBiometricsConfig`
     must still run on that path, not only when the program list is tapped (§2.2).
   - (c) `FormViewModel` `replay = 1` (ANDROAPP-7676) and ANDROAPP-7825 focus
     changes in non-text fields, against the biometric form field hooks and the B6
     debounce in `EnrollmentActivity` (§2.10).
   - (d) B16: does ANDROAPP-7717 fix the duplicated panel after rotation? If yes,
     remove the `// EyeSeeTea fix` in `DashboardViewModel` and
     `TeiDashboardMobileActivity`; if not, keep it and rebase it on Oslo's shape.
   - (e) R8 repackaging / APK shrink: the `libsimprints` intent contract and the
     biometrics model classes survive minification (check `proguard-rules.pro`; a
     release build is only needed if a keep rule is in doubt).
3. **§3 (areas not preserved)**: `accept_theirs`, after grepping each touched file for
   `biometric`/`simprints`.
4. **§4 shared drift**: `gradle/libs.versions.toml` takes baseline plus fork identity
   (`3.5.1-simprints-fork-1`, `160`). `settings.gradle.kts` takes `accept_theirs`
   (B12 absorbed). `app/build.gradle.kts` is `defer_after_build_verification`.
5. **Anything else conflicted**: classify by "Default rules by path"; flag any
   inventory gap.

**SDK fork dependency.** SDK moves `1.15.0` → `1.15.1-eyeseetea-fork-1`, a patch
release. No new EyeSeeTea SDK patch surface is expected. Compile errors from Oslo
API changes are migrated mechanically; if an API the biometrics flow needs is gone,
stop and ask the user.

**Pause points.** After the full preclassification; after the easy batch; after the
priority checks if a delta is larger than expected.

**Expected-delta rule.** Write the expected Simprints delta in the notes before
editing each manual file; if the resulting diff against `develop-eyeseetea` is much
larger, redo it.

**Commit policy.** As in 3.5.0, nothing is committed until the conflicts are
resolved and it builds: the notes, this change and the resolutions go into the
merge commit.

## Risks / Trade-offs

- [`NavigateToSingleProgram` skips the program list, so biometrics config is not
  selected for single-program users] → priority check (b), plus a manual check with
  a single-program user.
- [Card labels now resolved asynchronously; biometric card blocks read stale or
  missing attributes] → priority check (a) and manual check of TEI cards in search.
- [`replay = 1` re-emits form items to new collectors, so biometric field hooks run
  twice or not at all] → priority check (c); the hooks run upstream of `shareIn`, so
  this is expected to be safe; confirm on device.
- [Automerge silently drops wiring] → automerge verification over the whole inventory.
- [R8 repackaging breaks reflection-based parsing of Simprints results in release
  only] → priority check (e).
- [AGP/kapt cache noise] → clear `app/build/kspCaches` and kapt dirs before the
  first test run.
- [`connectedSimprintsDebugAndroidTest` blocked by the Room identity-hash mismatch]
  → retry once; if still blocked, carry it forward.

## Migration Plan

1. Notes file created; merge started (done).
2. Complete the preclassification (§2 non-conflicted, §3, §4). Pause.
3. Resolve the easy batch. Pause.
4. Priority checks (a)–(e), then remaining manual reapplies.
5. Build and fix the `defer_after_build_verification` files; commit the merge.
6. Automerge verification over the inventory.
7. Validate: unit tests (`simprints` and `dhis2` flavors) and the manual checklist.
8. Close out docs; archive this change; open the PR.

Rollback: before the commit, `git merge --abort`; after it, reset to `87852e02c8`
only with explicit user confirmation.

## Open Questions

- none
