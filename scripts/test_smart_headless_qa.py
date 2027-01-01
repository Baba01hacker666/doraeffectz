#!/usr/bin/env python3
"""Unit tests for the smart headless QA selector."""

from __future__ import annotations

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import smart_headless_qa as qa


class SmartHeadlessQaTest(unittest.TestCase):
    def test_preview_change_selects_preview_geometry_and_contracts(self) -> None:
        plan = qa.build_plan(
            ["app/src/main/java/com/doraeffectz/editor/ui/editor/PreviewManipulationLayer.kt"],
            qa.REPO_ROOT,
        )

        self.assertFalse(plan.full_suite)
        self.assertIn("com.doraeffectz.editor.ui.editor.PreviewManipulationGeometryTest", plan.tests)
        self.assertIn("com.doraeffectz.editor.ui.editor.PreviewManipulationGeometryTest", plan.tests)
        self.assertIn("com.doraeffectz.editor.ui.editor.TransformOverlayPolicyTest", plan.tests)
        self.assertIn("com.doraeffectz.editor.HeadlessFeatureFlowTest", plan.tests)

    def test_sibling_test_is_discovered_and_changed_test_selects_itself(self) -> None:
        plan = qa.build_plan(
            [
                "app/src/main/java/com/doraeffectz/editor/engine/ColorMatchEngine.kt",
                "app/src/test/java/com/doraeffectz/editor/ui/editor/MarkerNavigationTest.kt",
            ],
            qa.REPO_ROOT,
        )

        self.assertFalse(plan.full_suite)
        self.assertIn("com.doraeffectz.editor.engine.ColorMatchEngineTest", plan.tests)
        self.assertIn("com.doraeffectz.editor.ui.editor.MarkerNavigationTest", plan.tests)

    def test_unmapped_production_source_falls_back_to_full_suite(self) -> None:
        plan = qa.build_plan(
            ["app/src/main/java/com/doraeffectz/editor/engine/UnheardOfWidget.kt"],
            qa.REPO_ROOT,
        )

        self.assertTrue(plan.full_suite)
        self.assertEqual((), plan.tests)
        self.assertTrue(any("falling back to full suite" in note for note in plan.notes))

    def test_resources_and_workflow_changes_select_validators_and_contracts(self) -> None:
        plan = qa.build_plan(
            [
                "app/src/main/res/values/strings.xml",
                ".github/workflows/apk-build.yml",
            ],
            qa.REPO_ROOT,
        )

        self.assertFalse(plan.full_suite)
        self.assertIn("com.doraeffectz.editor.LocaleResourceCoverageTest", plan.tests)
        self.assertIn("com.doraeffectz.editor.TrackedFilesAuditTest", plan.tests)
        validator_names = [" ".join(command) for command in plan.validators]
        self.assertTrue(any("validate_ci_policy.py" in name for name in validator_names))

    def test_gradle_command_filters_selected_classes(self) -> None:
        selected = qa.gradle_command(("a.b.FirstTest", "a.b.SecondTest"), full_suite=False)
        self.assertIn(":app:testQaUnitTest", selected)
        self.assertEqual(selected.count("--tests"), 2)
        self.assertIn("a.b.FirstTest", selected)
        self.assertIn("a.b.SecondTest", selected)

        full = qa.gradle_command((), full_suite=True)
        self.assertIn(":app:testQaUnitTest", full)
        self.assertNotIn("--tests", full)


if __name__ == "__main__":
    unittest.main()
