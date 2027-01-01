#!/usr/bin/env python3
"""Select and run headless checks that cover the files an agent changed.

The repository is split into small concern-focused files, so a full JVM suite
is usually unnecessary while iterating. This selector maps changed paths to:

* the sibling unit test for a changed production file (same package + name),
* explicit rule-based test groups for cross-cutting concerns, and
* repository validators for contracts and generated docs.

If a production source file cannot be mapped to any check, the selector falls
back to the full `:app:testQaUnitTest` suite so unmapped work never slips
through unchecked. `--dry-run` prints the exact commands without running them.
"""

from __future__ import annotations

import argparse
import dataclasses
import subprocess
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
MAIN_SOURCE_PREFIX = "app/src/main/java/"
TEST_SOURCE_PREFIX = "app/src/test/java/"
CORE_TESTS = ("com.doraeffectz.editor.HeadlessFeatureFlowTest",)
CLASS_PREFIX = "com.doraeffectz.editor."


@dataclasses.dataclass(frozen=True)
class Rule:
    name: str
    fragments: tuple[str, ...]
    tests: tuple[str, ...]


RULES: tuple[Rule, ...] = (
    Rule(
        name="preview-manipulation",
        fragments=(
            "ui/editor/PreviewManipulation",
            "ui/editor/PreviewPanel.kt",
            "ui/editor/PreviewOverlayRenderers.kt",
            "ui/editor/PreviewStateViews.kt",
            "ui/editor/PreviewGuideOverlays.kt",
            "ui/editor/TransformOverlay.kt",
            "ui/editor/OverlayDelegate.kt",
            "ui/editor/ToolPanel.kt",
        ),
        tests=(
            "com.doraeffectz.editor.ui.editor.PreviewManipulationGeometryTest",
            "com.doraeffectz.editor.ui.editor.TransformOverlayPolicyTest",
            "com.doraeffectz.editor.ui.editor.FullscreenPreviewContractTest",
            "com.doraeffectz.editor.ui.editor.PreviewSurfaceRecoveryTest",
            "com.doraeffectz.editor.ui.editor.GestureSurfaceAccessibilityTest",
            "com.doraeffectz.editor.ui.editor.GestureCancelledMidDragTest",
            "com.doraeffectz.editor.ui.editor.GestureUndoTransactionTest",
            "com.doraeffectz.editor.ui.editor.PreviewOverlayPolicyTest",
            "com.doraeffectz.editor.ui.editor.EditorPreviewLayoutContractTest",
            "com.doraeffectz.editor.ui.editor.PreviewClipDisplayPolicyTest",
        ),
    ),
    Rule(
        name="theme-and-chrome",
        fragments=(
            "ui/theme/",
            "ui/icons/",
            "ui/editor/AppChrome.kt",
            "ui/editor/PremiumEditorPanels.kt",
        ),
        tests=(
            "com.doraeffectz.editor.ui.theme.SemanticThemeSourcePolicyTest",
            "com.doraeffectz.editor.ui.theme.MonochromeChromePolicyTest",
            "com.doraeffectz.editor.ui.theme.DoraeffectzAppearancePolicyTest",
            "com.doraeffectz.editor.UiHardcodedLiteralRatchetTest",
            "com.doraeffectz.editor.ui.editor.CompactControlAccessibilityContractTest",
        ),
    ),
    Rule(
        name="color-and-drawing",
        fragments=(
            "ColorMatch",
            "ColorGradingPanel.kt",
            "ColorGradingDelegate.kt",
            "DrawingOverlayPanel.kt",
            "DrawingExportPolicy.kt",
            "ExportDrawingOverlay.kt",
            "ui/editor/EditorClipAdjustmentPanelHost.kt",
        ),
        tests=(
            "com.doraeffectz.editor.engine.ColorMatchEngineTest",
            "com.doraeffectz.editor.engine.ExportDrawingOverlayRobolectricTest",
            "com.doraeffectz.editor.HeadlessFeatureFlowTest",
            "com.doraeffectz.editor.engine.AutoSaveStateTest",
        ),
    ),
    Rule(
        name="text-and-fonts",
        fragments=(
            "TextEditorSheet.kt",
            "TextFontPreview.kt",
            "FontRegistry.kt",
            "SubtitleExporter.kt",
            "BidiTextPolicy.kt",
        ),
        tests=(
            "com.doraeffectz.editor.engine.ExportDrawingOverlayRobolectricTest",
            "com.doraeffectz.editor.engine.FontRegistryTest",
            "com.doraeffectz.editor.engine.CaptionFontFallbackPolicyTest",
            "com.doraeffectz.editor.engine.CaptionRendererRobolectricTest",
            "com.doraeffectz.editor.engine.BidiTextPolicyTest",
            "com.doraeffectz.editor.ui.editor.CompactControlAccessibilityContractTest",
            "com.doraeffectz.editor.HeadlessFeatureFlowTest",
        ),
    ),
    Rule(
        name="markers-and-timeline",
        fragments=(
            "MarkerNavigation.kt",
            "MarkerListPanel.kt",
            "ui/editor/Timeline.kt",
            "ui/editor/TimelineToolbar.kt",
            "ui/editor/TimelineEditing.kt",
            "ui/editor/EditorUtilityPanelHost.kt",
        ),
        tests=(
            "com.doraeffectz.editor.ui.editor.TimelineEditingTest",
            "com.doraeffectz.editor.ui.editor.TimelineClipLayoutTest",
            "com.doraeffectz.editor.ui.editor.TimelineToolbarContractTest",
            "com.doraeffectz.editor.ui.editor.TimelineToolbarPolicyTest",
            "com.doraeffectz.editor.ui.editor.TimelineMuteRangeTest",
            "com.doraeffectz.editor.ui.editor.TimelineRollEditTest",
            "com.doraeffectz.editor.ui.editor.TimelineEdgeScrollPolicyTest",
            "com.doraeffectz.editor.ui.editor.StateRestorationCoverageTest",
            "com.doraeffectz.editor.HeadlessFeatureFlowTest",
        ),
    ),
    Rule(
        name="export-pipeline",
        fragments=(
            "engine/VideoEngine.kt",
            "ui/editor/ExportDelegate.kt",
            "engine/TrimEdgePlanner.kt",
            "engine/TrimEdgePreviewer.kt",
            "engine/Media3TrimOptimizationPolicy.kt",
            "engine/ExportResumePolicy.kt",
            "ui/export/",
        ),
        tests=(
            "com.doraeffectz.editor.engine.ExportContractTest",
            "com.doraeffectz.editor.engine.ExportOutputContractTest",
            "com.doraeffectz.editor.engine.ExportResumePolicyTest",
            "com.doraeffectz.editor.engine.Media3TrimOptimizationPolicyTest",
            "com.doraeffectz.editor.engine.TrimEdgePlannerTest",
            "com.doraeffectz.editor.engine.ExportImageOverlayTest",
            "com.doraeffectz.editor.engine.ExportDrawingOverlayRobolectricTest",
            "com.doraeffectz.editor.engine.StreamCopyExportEngineTest",
            "com.doraeffectz.editor.engine.MixedRenderExportPlannerTest",
            "com.doraeffectz.editor.engine.StraightAlphaOverlayBitmapTest",
            "com.doraeffectz.editor.ui.export.ExportSheetTimingTest",
            "com.doraeffectz.editor.ui.export.ExportHistoryRowTest",
            "com.doraeffectz.editor.ui.export.ExportPreviewPlayerContractTest",
            "com.doraeffectz.editor.HeadlessFeatureFlowTest",
        ),
    ),
    Rule(
        name="persistence-and-state",
        fragments=(
            "engine/ProjectAutoSave.kt",
            "engine/ProjectDocument",
            "model/",
            "ui/editor/EditorViewModel.kt",
        ),
        tests=(
            "com.doraeffectz.editor.engine.AutoSaveStateTest",
            "com.doraeffectz.editor.engine.AutoSaveSchemaVersionTest",
            "com.doraeffectz.editor.engine.AutoSaveRecoveryTest",
            "com.doraeffectz.editor.ui.editor.StateRestorationCoverageTest",
            "com.doraeffectz.editor.engine.ProjectDocumentApplicatorTest",
            "com.doraeffectz.editor.ui.editor.EditorDomainStateTest",
            "com.doraeffectz.editor.HeadlessFeatureFlowTest",
        ),
    ),
    Rule(
        name="resources-and-copy",
        fragments=(
            "app/src/main/res/values",
            "app/src/main/res/xml/locales_config.xml",
        ),
        tests=(
            "com.doraeffectz.editor.LocaleResourceCoverageTest",
            "com.doraeffectz.editor.UiHardcodedLiteralRatchetTest",
            "com.doraeffectz.editor.ui.editor.CompactControlAccessibilityContractTest",
        ),
    ),
    Rule(
        name="public-docs-and-automation",
        fragments=(
            "README.md",
            "docs/",
            "build.md",
            ".github/workflows/",
            "scripts/",
            "capability_registry",
            "CapabilityRegistryGenerated.kt",
        ),
        tests=(
            "com.doraeffectz.editor.PublicFeatureClaimsTest",
            "com.doraeffectz.editor.PublicCapabilityParityTest",
            "com.doraeffectz.editor.TrackedFilesAuditTest",
            "com.doraeffectz.editor.LocaleResourceCoverageTest",
        ),
    ),
)

CORE_VALIDATORS: tuple[tuple[str, ...], ...] = (
    ("scripts/generate_capability_registry.py", "--check"),
    ("scripts/validate_package_identity.py", "--self-test"),
    ("scripts/validate_package_identity.py",),
    ("scripts/validate_public_claims.py", "--self-test"),
    ("scripts/validate_public_claims.py",),
    ("scripts/validate_android_audio_api_policy.py",),
    ("scripts/validate_ci_policy.py", "--self-test"),
    ("scripts/validate_ci_policy.py",),
    ("scripts/test_smart_headless_qa.py",),
)


@dataclasses.dataclass(frozen=True)
class Plan:
    changed_files: tuple[str, ...]
    tests: tuple[str, ...]
    full_suite: bool
    validators: tuple[tuple[str, ...], ...]
    notes: tuple[str, ...]


def git_output(repo_root: Path, *args: str) -> list[str]:
    result = subprocess.run(
        ["git", *args],
        cwd=repo_root,
        check=False,
        capture_output=True,
        text=True,
    )
    if result.returncode != 0:
        return []
    return [line.strip() for line in result.stdout.splitlines() if line.strip()]


def collect_changed_files(repo_root: Path, base: str) -> list[str]:
    paths: set[str] = set()
    # Committed changes since the merge-base plus uncommitted and untracked work.
    if git_output(repo_root, "rev-parse", "--verify", base):
        paths.update(git_output(repo_root, "diff", "--name-only", "--diff-filter=ACMR", f"{base}...HEAD"))
        paths.update(git_output(repo_root, "diff", "--name-only", "--diff-filter=ACMR", base))
    else:
        paths.update(git_output(repo_root, "diff", "--name-only", "--diff-filter=ACMR", "HEAD"))
    paths.update(git_output(repo_root, "ls-files", "--others", "--exclude-standard"))
    return sorted(paths)


def _class_name_for_test_path(path: str) -> str | None:
    if not path.startswith(TEST_SOURCE_PREFIX) or not path.endswith("Test.kt"):
        return None
    relative = path[len(TEST_SOURCE_PREFIX): -len(".kt")]
    return relative.replace("/", ".")


def _sibling_tests(repo_root: Path, source_path: str) -> list[str]:
    if not source_path.startswith(MAIN_SOURCE_PREFIX) or not source_path.endswith(".kt"):
        return []
    relative = source_path[len(MAIN_SOURCE_PREFIX): -len(".kt")]
    candidates = [
        f"{TEST_SOURCE_PREFIX}{relative}Test.kt",
        f"{TEST_SOURCE_PREFIX}{relative}PolicyTest.kt",
        f"{TEST_SOURCE_PREFIX}{relative}ContractTest.kt",
    ]
    tests: list[str] = []
    for candidate in candidates:
        if (repo_root / candidate).is_file():
            class_name = _class_name_for_test_path(candidate)
            if class_name:
                tests.append(class_name)
    return tests


def _rule_matches(rule: Rule, path: str) -> bool:
    return any(fragment in path for fragment in rule.fragments)


def build_plan(changed_files: list[str], repo_root: Path, force_all: bool = False) -> Plan:
    normalized = sorted({path.replace("\\", "/").removeprefix("./") for path in changed_files})
    notes: list[str] = []
    if force_all:
        return Plan(
            changed_files=tuple(normalized),
            tests=(),
            full_suite=True,
            validators=CORE_VALIDATORS,
            notes=("--all requested: running the complete JVM unit-test suite",),
        )

    selected: set[str] = set(CORE_TESTS)
    matched_rules: set[str] = set()

    for path in normalized:
        test_class = _class_name_for_test_path(path)
        if test_class:
            selected.add(test_class)
            continue
        siblings = _sibling_tests(repo_root, path)
        if siblings:
            selected.update(siblings)
            notes.append(f"{path}: sibling tests {', '.join(siblings)}")
        matched_rule = False
        for rule in RULES:
            if _rule_matches(rule, path):
                selected.update(rule.tests)
                matched_rules.add(rule.name)
                matched_rule = True
        if (
            path.startswith(MAIN_SOURCE_PREFIX)
            and path.endswith(".kt")
            and not siblings
            and not matched_rule
        ):
            return Plan(
                changed_files=tuple(normalized),
                tests=(),
                full_suite=True,
                validators=CORE_VALIDATORS,
                notes=(
                    *notes,
                    f"{path}: no sibling test or rule matched; falling back to full suite",
                ),
            )

    if matched_rules:
        notes.append("matched rules: " + ", ".join(sorted(matched_rules)))
    if not normalized:
        notes.append("no changed files detected; running the headless smoke test only")

    return Plan(
        changed_files=tuple(normalized),
        tests=tuple(sorted(selected)),
        full_suite=False,
        validators=CORE_VALIDATORS,
        notes=tuple(notes),
    )


def gradle_command(tests: tuple[str, ...], full_suite: bool) -> list[str]:
    gradlew = "gradlew.bat" if sys.platform.startswith("win") else "./gradlew"
    command = [
        gradlew,
        ":app:testQaUnitTest",
        "--dependency-verification=off",
        "--no-daemon",
        "--max-workers=1",
        "-Dorg.gradle.jvmargs=-Xmx3072m -XX:MaxMetaspaceSize=1024m -Dfile.encoding=UTF-8",
        "-Dkotlin.daemon.jvmargs=-Xmx1536m -XX:MaxMetaspaceSize=512m",
    ]
    if not full_suite:
        for test_class in tests:
            command.extend(["--tests", test_class])
    return command


def render_plan(plan: Plan, repo_root: Path, include_validators: bool, include_tests: bool) -> str:
    lines = [
        f"Smart headless QA plan ({len(plan.changed_files)} changed file(s))",
    ]
    for note in plan.notes:
        lines.append(f"  note: {note}")
    if plan.full_suite:
        lines.append("  tests: full :app:testQaUnitTest suite")
    else:
        lines.append(f"  tests: {len(plan.tests)} selected check(s)")
        for test_class in plan.tests:
            lines.append(f"    - {test_class}")
    if include_validators:
        lines.append(f"  validators: {len(plan.validators)} check(s)")
        for command in plan.validators:
            lines.append("    - python3 " + " ".join(command))
    if include_tests:
        lines.append("  gradle: " + " ".join(gradle_command(plan.tests, plan.full_suite)))
    return "\n".join(lines)


def run_command(command: list[str], repo_root: Path) -> int:
    print("+", " ".join(command), flush=True)
    return subprocess.run(command, cwd=repo_root, check=False).returncode


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--base",
        default="origin/main",
        help="Git ref to compare against (default: origin/main).",
    )
    parser.add_argument(
        "--all",
        action="store_true",
        help="Run the complete JVM test suite and validators.",
    )
    parser.add_argument(
        "--dry-run",
        action="store_true",
        help="Print the selected checks and commands without running them.",
    )
    parser.add_argument(
        "--skip-validators",
        action="store_true",
        help="Do not run Python repository validators.",
    )
    parser.add_argument(
        "--skip-tests",
        action="store_true",
        help="Do not run Gradle tests.",
    )
    args = parser.parse_args(argv)

    changed = [] if args.all else collect_changed_files(REPO_ROOT, args.base)
    plan = build_plan(changed, REPO_ROOT, force_all=args.all)
    print(
        render_plan(
            plan,
            REPO_ROOT,
            include_validators=not args.skip_validators,
            include_tests=not args.skip_tests,
        )
    )
    if args.dry_run:
        return 0

    if not args.skip_validators:
        for command in plan.validators:
            code = run_command([sys.executable, *command], REPO_ROOT)
            if code != 0:
                return code

    if not args.skip_tests:
        code = run_command(gradle_command(plan.tests, plan.full_suite), REPO_ROOT)
        if code != 0:
            return code

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
