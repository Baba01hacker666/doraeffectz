#!/usr/bin/env python3
"""Validates that repository CI keeps tests and per-ABI APK builds separate."""

from __future__ import annotations

import argparse
import tempfile
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
CI_WORKFLOW = ".github/workflows/ci.yml"
APK_WORKFLOW = ".github/workflows/apk-build.yml"
REQUIRED_APK_ARTIFACTS = {
    "armeabi-v7a": (
        "doraeffectz-debug-armeabi-v7a",
        "app/build/outputs/apk/debug/app-armeabi-v7a-debug.apk",
    ),
    "arm64-v8a": (
        "doraeffectz-debug-arm64-v8a",
        "app/build/outputs/apk/debug/app-arm64-v8a-debug.apk",
    ),
}


def validate(root: Path) -> list[str]:
    errors: list[str] = []
    ci = root / CI_WORKFLOW
    apk = root / APK_WORKFLOW

    if not ci.is_file():
        errors.append(f"Missing push/PR test workflow: {CI_WORKFLOW}")
    else:
        text = ci.read_text(encoding="utf-8")
        for token in ("pull_request", "testQaUnitTest"):
            if token not in text:
                errors.append(f"{CI_WORKFLOW} must contain {token!r}")
        for token in (
            "assembleDebug",
            "assembleRelease",
            "assembleQa",
            "app/build/outputs/apk",
        ):
            if token in text:
                errors.append(
                    f"{CI_WORKFLOW} must not build or upload APKs; found {token!r}"
                )

    if not apk.is_file():
        errors.append(f"Missing separate APK build workflow: {APK_WORKFLOW}")
    else:
        text = apk.read_text(encoding="utf-8")
        for token in ("workflow_dispatch", "assembleDebug"):
            if token not in text:
                errors.append(f"{APK_WORKFLOW} must contain {token!r}")
        if "testQaUnitTest" in text:
            errors.append(f"{APK_WORKFLOW} must not rerun unit tests")
        for abi, (artifact_name, path_glob) in REQUIRED_APK_ARTIFACTS.items():
            if f"name: {artifact_name}" not in text:
                errors.append(
                    f"{APK_WORKFLOW} must upload a distinct {abi} artifact named {artifact_name!r}"
                )
            if path_glob not in text:
                errors.append(
                    f"{APK_WORKFLOW} must upload the {abi} APK path {path_glob!r}"
                )

    return errors


def self_test() -> int:
    good_ci = (
        "on:\n  push:\n  pull_request:\n"
        "jobs:\n  test:\n    steps:\n      - run: ./gradlew :app:testQaUnitTest\n"
    )
    good_apk = (
        "on:\n  workflow_dispatch:\n"
        "jobs:\n  build:\n    steps:\n"
        "      - run: ./gradlew :app:assembleDebug\n"
        "      - uses: actions/upload-artifact@v4\n"
        "        with:\n          name: doraeffectz-debug-armeabi-v7a\n"
        "          path: app/build/outputs/apk/debug/app-armeabi-v7a-debug.apk\n"
        "      - uses: actions/upload-artifact@v4\n"
        "        with:\n          name: doraeffectz-debug-arm64-v8a\n"
        "          path: app/build/outputs/apk/debug/app-arm64-v8a-debug.apk\n"
    )
    with tempfile.TemporaryDirectory() as temp_dir:
        root = Path(temp_dir)
        (root / ".github/workflows").mkdir(parents=True)
        (root / CI_WORKFLOW).write_text(good_ci, encoding="utf-8")
        (root / APK_WORKFLOW).write_text(good_apk, encoding="utf-8")
        if validate(root):
            print("CI policy self-test failed on valid fixtures", file=sys.stderr)
            return 1

        (root / CI_WORKFLOW).write_text(good_ci + "      - run: ./gradlew :app:assembleDebug\n", encoding="utf-8")
        if not validate(root):
            print("CI policy self-test failed to catch APK build in push CI", file=sys.stderr)
            return 1
    print("CI policy validator self-test passed")
    return 0


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--self-test", action="store_true")
    args = parser.parse_args(argv)
    if args.self_test:
        return self_test()
    errors = validate(REPO_ROOT)
    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1
    print("CI policy validator passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
