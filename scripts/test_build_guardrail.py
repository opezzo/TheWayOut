#!/usr/bin/env python3
"""Focused unit tests for Ranger Saga Phase 2C-1 / 2E-1 build_guardrail hardening."""

from __future__ import annotations

import contextlib
import hashlib
import io
import json
import os
import signal
import subprocess
import sys
import tempfile
import time
import unittest
from unittest import mock

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
REPO_ROOT = os.path.dirname(SCRIPT_DIR)
if SCRIPT_DIR not in sys.path:
    sys.path.insert(0, SCRIPT_DIR)

import build_guardrail as bg


def _sha256(path: str) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


class WorkerAndPreflightTests(unittest.TestCase):
    def test_active_gradle_worker_blocks_preflight_with_pid_and_reason(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            idle_log = os.path.join(tmp, "daemon-72.out.log")
            with open(idle_log, "w") as f:
                f.write(
                    "2026-12-17T13:46:05.950+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "Command execution: started DaemonCommandExecution[command = Build{id=abc-1, currentDir=/app/applet}]\n"
                    "2026-12-17T13:46:45.667+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "Command execution: completed DaemonCommandExecution[command = Build{id=abc-1, currentDir=/app/applet}]\n"
                )
            procs = [
                {
                    "pid": "72",
                    "rss_kb": "1024000",
                    "etime": "10:00",
                    "stat": "Ssl",
                    "comm": "java",
                    "args": "/usr/lib/jvm/java/bin/java -cp gradle-launcher.jar org.gradle.launcher.daemon.bootstrap.GradleDaemon 9.3.1",
                },
                {
                    "pid": "999",
                    "rss_kb": "512000",
                    "etime": "00:14",
                    "stat": "Sl",
                    "comm": "java",
                    "args": "/usr/lib/jvm/java/bin/java worker.org.gradle.process.internal.worker.GradleWorkerMain 'Gradle Test Executor 5'",
                },
            ]
            res = bg.evaluate_preflight(
                procs=procs,
                mem={"total_mb": 12288, "available_mb": 6000, "shared_mb": 1000, "swap_total_mb": 0},
                daemon_logs=[idle_log],
            )
            self.assertEqual(res["verdict"], "CONFLICT_ACTIVE")
            self.assertEqual(res["exit_code"], 2)
            self.assertTrue(any("PID=999" in r and "gradle_worker" in r for r in res["blocking_reasons"]))

    def test_idle_daemon_and_unrelated_java_do_not_false_trigger(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            idle_log = os.path.join(tmp, "daemon-72.out.log")
            with open(idle_log, "w") as f:
                f.write(
                    "2026-12-17T13:46:05.950+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "Command execution: started DaemonCommandExecution[command = Build{id=abc-2, currentDir=/app/applet}]\n"
                    "2026-12-17T13:46:45.667+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "Command execution: completed DaemonCommandExecution[command = Build{id=abc-2, currentDir=/app/applet}]\n"
                    "2026-12-17T13:46:45.668+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "daemon is running. Sleeping until state changes.\n"
                )
            procs = [
                {
                    "pid": "72",
                    "rss_kb": "1024000",
                    "etime": "10:00",
                    "stat": "Ssl",
                    "comm": "java",
                    "args": "/usr/lib/jvm/java/bin/java org.gradle.launcher.daemon.bootstrap.GradleDaemon 9.3.1",
                },
                {
                    "pid": "888",
                    "rss_kb": "64000",
                    "etime": "05:00",
                    "stat": "Sl",
                    "comm": "java",
                    "args": "/usr/bin/java -jar /opt/tools/unrelated-helper.jar",
                },
            ]
            res = bg.evaluate_preflight(
                procs=procs,
                mem={"total_mb": 12288, "available_mb": 6000, "shared_mb": 1000, "swap_total_mb": 0},
                daemon_logs=[idle_log],
            )
            self.assertEqual(res["verdict"], "CLEAR")
            self.assertEqual(res["exit_code"], 0)
            self.assertEqual(res["blocking_reasons"], [])

    def test_ambiguous_or_failed_process_inspection_fails_safe(self) -> None:
        res_err = bg.evaluate_preflight(
            procs=[],
            proc_error="Failed to execute process inspection (`ps`): permission denied",
            mem={"total_mb": 12288, "available_mb": 6000, "shared_mb": 1000, "swap_total_mb": 0},
            daemon_logs=[],
        )
        self.assertEqual(res_err["verdict"], "UNCERTAIN_FAIL_SAFE")
        self.assertNotEqual(res_err["exit_code"], 0)

        res_ambig = bg.evaluate_preflight(
            procs=[{"pid": "500", "rss_kb": "100", "etime": "00:01", "stat": "S", "comm": "java", "args": ""}],
            mem={"total_mb": 12288, "available_mb": 6000, "shared_mb": 1000, "swap_total_mb": 0},
            daemon_logs=[],
        )
        self.assertEqual(res_ambig["verdict"], "UNCERTAIN_FAIL_SAFE")
        self.assertEqual(res_ambig["exit_code"], 2)

        with mock.patch("build_guardrail.subprocess.check_output", side_effect=OSError("ps missing")):
            procs, err = bg.read_java_gradle_processes()
            self.assertEqual(procs, [])
            self.assertIsNotNone(err)


class BoundedDaemonLogTests(unittest.TestCase):
    def test_warning_heavy_active_build_beyond_120_lines_detected_busy(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            log_path = os.path.join(tmp, "daemon-72.out.log")
            with open(log_path, "w") as f:
                f.write(
                    "2026-12-17T14:00:00.000+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "Command execution: started DaemonCommandExecution[command = Build{id=active-warn-99, currentDir=/app/applet}]\n"
                )
                for i in range(600):
                    f.write(f"w: file:///app/applet/app/src/main/java/com/example/File{i}.kt:10:5 Unnecessary safe call\n")

            info = bg.inspect_daemon_log(log_path, max_scan_bytes=2 * 1024 * 1024, chunk_bytes=4096)
            self.assertEqual(info["state"], "BUSY")
            self.assertEqual(info["log_path"], log_path)
            self.assertEqual(info["exec_id"], "Build{id=active-warn-99")
            self.assertIn("active-warn-99", info["marker"])

    def test_old_completed_execution_records_remain_idle(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            log_path = os.path.join(tmp, "daemon-72.out.log")
            with open(log_path, "w") as f:
                f.write(
                    "2026-12-17T12:00:00.000+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "Command execution: started DaemonCommandExecution[command = Build{id=old-orphan, currentDir=/app/applet}]\n"
                    "2026-12-17T13:00:00.000+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "Command execution: started DaemonCommandExecution[command = Build{id=latest-done, currentDir=/app/applet}]\n"
                    "2026-12-17T13:01:00.000+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "Command execution: completed DaemonCommandExecution[command = Build{id=latest-done, currentDir=/app/applet}]\n"
                    "2026-12-17T13:01:01.000+0000 [DEBUG] [org.gradle.launcher.daemon.server.DaemonStateCoordinator] "
                    "daemon is running. Sleeping until state changes.\n"
                )
            info = bg.inspect_daemon_log(log_path, max_scan_bytes=1024 * 1024, chunk_bytes=256)
            self.assertEqual(info["state"], "IDLE")

    def test_bounded_scan_cap_fails_safe_as_ambiguous(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            log_path = os.path.join(tmp, "daemon-72.out.log")
            with open(log_path, "w") as f:
                f.write("Command execution: started DaemonCommandExecution[command = Build{id=far-back}]\n")
                for i in range(400):
                    f.write(f"w: file:///app/applet/app/src/main/java/com/example/File{i}.kt:1:1 warning text padding\n")
            info = bg.inspect_daemon_log(log_path, max_scan_bytes=1024, chunk_bytes=512)
            self.assertEqual(info["state"], "AMBIGUOUS")
            self.assertLessEqual(info["bytes_scanned"], 1024)


class FailureClassificationTests(unittest.TestCase):
    def test_generic_gradle_task_failure_not_command_harness(self) -> None:
        txt = (
            "FAILURE: Build failed with an exception.\n"
            "* What went wrong:\n"
            "Execution failed for task ':app:processDebugResources'.\n"
            "> AAPT2 aapt2-9.1.1-123456-linux Daemon #0: Unexpected error during link\n"
        )
        res = bg.classify_failure(txt, exit_code=1)
        self.assertEqual(res["category"], "GRADLE_TASK_EXECUTION_FAILURE")
        self.assertNotEqual(res["app_defect"], False)
        self.assertEqual(res["task"], ":app:processDebugResources")

    def test_network_gradle_task_failure_identifies_infra(self) -> None:
        txt = (
            "Execution failed for task ':app:mergeDebugAssets'.\n"
            "> java.net.SocketTimeoutException: Read timed out\n"
        )
        res = bg.classify_failure(txt, exit_code=1)
        self.assertEqual(res["category"], "GRADLE_TASK_EXECUTION_FAILURE")
        self.assertIs(res["app_defect"], False)
        self.assertEqual(res["origin"], "INFRASTRUCTURE_OR_NETWORK")

    def test_preserves_existing_categories_and_marks_insufficient_unknown(self) -> None:
        self.assertEqual(
            bg.classify_failure("e: file:///app/applet/A.kt:1:1 Unresolved reference: foo")["category"],
            "KOTLIN_COMPILATION_FAILURE",
        )
        self.assertEqual(
            bg.classify_failure("A problem occurred configuring project ':app'.")["category"],
            "GRADLE_CONFIGURATION_FAILURE",
        )
        self.assertEqual(
            bg.classify_failure("There were failing tests. See the report at...")["category"],
            "TEST_ASSERTION_FAILURE",
        )
        self.assertEqual(
            bg.classify_failure("RPC::DEADLINE_EXCEEDED: Timed out waiting for applet file system condition to be met.")["category"],
            "AI_STUDIO_RPC_INFRA_TIMEOUT",
        )
        self.assertEqual(
            bg.classify_failure("Reading file timed out. context deadline exceeded")["category"],
            "FILESYSTEM_READ_FAILURE",
        )
        self.assertEqual(
            bg.classify_failure("process finished", exit_code=137)["category"],
            "RESOURCE_EXHAUSTION_OOM",
        )
        self.assertEqual(
            bg.classify_failure("./gradlew: Permission denied")["category"],
            "COMMAND_EXECUTION_FAILURE",
        )
        unk = bg.classify_failure("Exit code 1", exit_code=1)
        self.assertEqual(unk["category"], "UNKNOWN_OR_AMBIGUOUS_FAILURE")
        self.assertEqual(unk["app_defect"], "INDETERMINATE")


class TierReportPreservationTests(unittest.TestCase):
    def _write_xml(self, directory: str, fqcn: str, tests: int = 3, failures: int = 0, skipped: int = 0) -> str:
        path = os.path.join(directory, f"TEST-{fqcn}.xml")
        with open(path, "w") as f:
            f.write(
                f'<?xml version="1.0" encoding="UTF-8"?>\n'
                f'<testsuite name="{fqcn}" tests="{tests}" skipped="{skipped}" '
                f'failures="{failures}" errors="0" time="0.250">\n'
                f'  <testcase name="ok" classname="{fqcn}" time="0.250"/>\n'
                f'</testsuite>\n'
            )
        return path

    def test_preserve_success_exact_bytes_html_and_collision_detection(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            live_xml = os.path.join(tmp, "live_xml")
            tiers_xml = os.path.join(tmp, "tiers_xml")
            live_html = os.path.join(tmp, "live_html")
            tiers_html = os.path.join(tmp, "tiers_html")
            os.makedirs(live_xml)
            os.makedirs(live_html)

            classes = ["com.example.AlphaTest", "com.example.BetaTest"]
            pre_stats = bg.snapshot_xml_stats(live_xml)
            p1 = self._write_xml(live_xml, classes[0], tests=4)
            p2 = self._write_xml(live_xml, classes[1], tests=5)
            # Stray XML from another tier must NOT be pulled into this tier's archive
            self._write_xml(live_xml, "com.example.OtherTierTest", tests=2)
            with open(os.path.join(live_html, "index.html"), "w") as hf:
                hf.write("<html><body>OK</body></html>")

            res1 = bg.preserve_tier_reports(
                tier_name="pure-jvm",
                expected_classes=classes,
                gradle_exit_code=0,
                pre_stats=pre_stats,
                task_status="EXECUTED",
                test_results_dir=live_xml,
                tiers_results_dir=tiers_xml,
                html_report_dir=live_html,
                tiers_html_dir=tiers_html,
            )
            self.assertEqual(res1["status"], "PASSED")
            self.assertEqual(len(res1["preserved_files"]), 2)
            self.assertEqual(res1["tests"], 9)
            self.assertEqual(res1["collisions"], [])
            archived_1 = os.path.join(tiers_xml, "pure-jvm", f"TEST-{classes[0]}.xml")
            self.assertEqual(_sha256(p1), _sha256(archived_1))
            self.assertFalse(os.path.exists(os.path.join(tiers_xml, "pure-jvm", "TEST-com.example.OtherTierTest.xml")))
            self.assertTrue(os.path.isfile(os.path.join(tiers_html, "pure-jvm", "index.html")))

            # Second run collides with existing archive -> must explicitly detect/report collision
            pre_stats2 = bg.snapshot_xml_stats(live_xml)
            time.sleep(0.01)
            self._write_xml(live_xml, classes[0], tests=4)
            self._write_xml(live_xml, classes[1], tests=5)
            res2 = bg.preserve_tier_reports(
                tier_name="pure-jvm",
                expected_classes=classes,
                gradle_exit_code=0,
                pre_stats=pre_stats2,
                task_status="EXECUTED",
                test_results_dir=live_xml,
                tiers_results_dir=tiers_xml,
                html_report_dir=live_html,
                tiers_html_dir=tiers_html,
            )
            self.assertEqual(res2["status"], "PASSED")
            self.assertTrue(any("COLLISION_DETECTED" in msg for msg in res2["collisions"]))

    def test_failed_and_incomplete_runs_cannot_be_marked_passed_and_reject_stale(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            live_xml = os.path.join(tmp, "live_xml")
            tiers_xml = os.path.join(tmp, "tiers_xml")
            live_html = os.path.join(tmp, "live_html")
            tiers_html = os.path.join(tmp, "tiers_html")
            os.makedirs(live_xml)
            os.makedirs(live_html)

            classes = ["com.example.AlphaTest", "com.example.BetaTest"]
            # Simulate an old untouched stale XML already on disk before a compile failure
            self._write_xml(live_xml, classes[0], tests=4)
            pre_stats = bg.snapshot_xml_stats(live_xml)

            res_stale_fail = bg.preserve_tier_reports(
                tier_name="pure-jvm",
                expected_classes=classes,
                gradle_exit_code=1,
                pre_stats=pre_stats,
                task_status="NOT_OBSERVED",
                test_results_dir=live_xml,
                tiers_results_dir=tiers_xml,
                html_report_dir=live_html,
                tiers_html_dir=tiers_html,
            )
            self.assertEqual(res_stale_fail["status"], "FAILED")
            self.assertEqual(res_stale_fail["preserved_files"], [])
            self.assertIn(f"TEST-{classes[0]}.xml", res_stale_fail["stale_skipped"])
            self.assertIn("failed", res_stale_fail["archive_dir"])
            self.assertTrue(os.path.isfile(os.path.join(res_stale_fail["archive_dir"], "RUN_FAILED.json")))

            # Incomplete run (rc=0, only 1 of 2 expected classes generated) -> must be INCOMPLETE, not PASSED
            pre_stats2 = bg.snapshot_xml_stats(live_xml)
            time.sleep(0.01)
            self._write_xml(live_xml, classes[0], tests=4)
            res_incomplete = bg.preserve_tier_reports(
                tier_name="pure-jvm",
                expected_classes=classes,
                gradle_exit_code=0,
                pre_stats=pre_stats2,
                task_status="EXECUTED",
                test_results_dir=live_xml,
                tiers_results_dir=tiers_xml,
                html_report_dir=live_html,
                tiers_html_dir=tiers_html,
            )
            self.assertEqual(res_incomplete["status"], "INCOMPLETE")
            self.assertFalse(os.path.isfile(os.path.join(tiers_xml, "pure-jvm", "tier-status.json")))

            # Run with rc=0 but skipped > 0 -> must also be INCOMPLETE, not PASSED
            pre_stats_skip = bg.snapshot_xml_stats(live_xml)
            time.sleep(0.01)
            self._write_xml(live_xml, classes[0], tests=4, skipped=1)
            self._write_xml(live_xml, classes[1], tests=5, skipped=0)
            res_skipped = bg.preserve_tier_reports(
                tier_name="pure-jvm",
                expected_classes=classes,
                gradle_exit_code=0,
                pre_stats=pre_stats_skip,
                task_status="EXECUTED",
                test_results_dir=live_xml,
                tiers_results_dir=tiers_xml,
                html_report_dir=live_html,
                tiers_html_dir=tiers_html,
            )
            self.assertEqual(res_skipped["status"], "INCOMPLETE")
            self.assertFalse(os.path.isfile(os.path.join(tiers_xml, "pure-jvm", "tier-status.json")))

            # Assertion failure with rc=1 writes failure XML under failed/<run>/ without touching passing dir
            pre_stats3 = bg.snapshot_xml_stats(live_xml)
            time.sleep(0.01)
            self._write_xml(live_xml, classes[0], tests=4, failures=1)
            res_assert_fail = bg.preserve_tier_reports(
                tier_name="pure-jvm",
                expected_classes=classes,
                gradle_exit_code=1,
                pre_stats=pre_stats3,
                task_status="FAILED",
                test_results_dir=live_xml,
                tiers_results_dir=tiers_xml,
                html_report_dir=live_html,
                tiers_html_dir=tiers_html,
            )
            self.assertEqual(res_assert_fail["status"], "FAILED")
            self.assertEqual(len(res_assert_fail["preserved_files"]), 1)
            with open(os.path.join(res_assert_fail["archive_dir"], "RUN_FAILED.json"), "r", encoding="utf-8") as mf:
                manifest = json.load(mf)
            self.assertEqual(manifest["status"], "FAILED")
            self.assertEqual(manifest["failures"], 1)


class AllTiersRejectionTests(unittest.TestCase):
    def test_all_tiers_without_run_succeeds_and_never_spawns_gradle(self) -> None:
        out = io.StringIO()
        err = io.StringIO()
        with mock.patch(
            "build_guardrail.discover_test_tiers",
            return_value={
                "pure-jvm": ["a.Test1"],
                "robolectric-standard": ["b.Test2"],
                "robolectric-compose": ["c.Test3"],
                "robolectric-native": ["d.Test4"],
            },
        ), mock.patch("build_guardrail.subprocess.Popen") as popen_mock:
            with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
                rc = bg.cmd_tier("all-tiers", run_tests=False)
        self.assertEqual(rc, 0)
        popen_mock.assert_not_called()
        stdout_text = out.getvalue()
        self.assertIn("pure-jvm: 1 classes", stdout_text)
        self.assertIn("robolectric-native: 1 classes", stdout_text)

    def test_all_tiers_with_run_exits_nonzero_and_explains_usage_without_gradle(self) -> None:
        out = io.StringIO()
        err = io.StringIO()
        with mock.patch("build_guardrail.cmd_preflight") as preflight_mock, \
             mock.patch("build_guardrail.subprocess.Popen") as popen_mock:
            with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
                rc = bg.cmd_tier("all-tiers", run_tests=True)
        self.assertNotEqual(rc, 0)
        preflight_mock.assert_not_called()
        popen_mock.assert_not_called()
        err_text = err.getvalue()
        self.assertIn("discovery/reporting operation", err_text)
        for supported in bg.SUPPORTED_RUN_TIERS:
            self.assertIn(f"tier --name {supported} --run", err_text)
        self.assertNotIn("PASSED", out.getvalue())

    def test_cli_all_tiers_run_exits_nonzero(self) -> None:
        proc = subprocess.run(
            [sys.executable, os.path.join(SCRIPT_DIR, "build_guardrail.py"), "tier", "--name", "all-tiers", "--run"],
            cwd=REPO_ROOT,
            capture_output=True,
            text=True,
            timeout=15,
        )
        self.assertNotEqual(proc.returncode, 0)
        self.assertIn("cannot be combined with '--run'", proc.stderr)
        self.assertIn("robolectric-compose --run", proc.stderr)


class _FakePopen:
    def __init__(self, lines: list[str], returncode: int, on_stream: Any = None) -> None:
        self._lines = lines
        self._returncode = returncode
        self._on_stream = on_stream
        self.stdout = self._LineReader(lines, on_stream)
        self.terminated = False

    class _LineReader:
        def __init__(self, lines: list[str], on_stream: Any) -> None:
            self._idx = 0
            self._lines = lines
            self._on_stream = on_stream

        def readline(self) -> str:
            if self._idx >= len(self._lines):
                return ""
            ln = self._lines[self._idx]
            self._idx += 1
            if self._on_stream is not None:
                self._on_stream(self._idx, ln)
            return ln if ln.endswith("\n") else (ln + "\n")

    def wait(self, timeout: int | None = None) -> int:
        return self._returncode

    def poll(self) -> int | None:
        return self._returncode

    def terminate(self) -> None:
        self.terminated = True

    def kill(self) -> None:
        self.terminated = True


class GuardrailLockTests(unittest.TestCase):
    def test_lock_acquisition_non_inheritable_and_release_cycle(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            lock_path = os.path.join(tmp, "test.lock")
            lock = bg.GuardrailLock(lock_path=lock_path, owner_info={"tier": "pure-jvm"})
            lock.acquire()
            self.assertTrue(lock.acquired)
            self.assertIsNotNone(lock._fd)
            assert lock._fd is not None
            self.assertFalse(os.get_inheritable(lock._fd))
            with open(lock_path, "r", encoding="utf-8") as f:
                holder = json.load(f)
            self.assertEqual(holder["pid"], os.getpid())
            self.assertEqual(holder["tier"], "pure-jvm")
            lock.release()
            self.assertFalse(lock.acquired)

            # Re-acquiring after release must succeed
            with bg.GuardrailLock(lock_path=lock_path, owner_info={"tier": "robolectric-native"}) as lock2:
                self.assertTrue(lock2.acquired)

    def test_lock_contention_same_process_raises_conflict_with_holder_details(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            lock_path = os.path.join(tmp, "test.lock")
            with bg.GuardrailLock(lock_path=lock_path, owner_info={"tier": "pure-jvm"}):
                contender = bg.GuardrailLock(lock_path=lock_path, owner_info={"tier": "robolectric-native"})
                with self.assertRaises(bg.GuardrailLockConflictError) as ctx:
                    contender.acquire()
                self.assertIn("LOCK_CONFLICT", str(ctx.exception))
                self.assertIn("pure-jvm", str(ctx.exception))

    def test_cross_process_concurrent_guardrail_rejection_and_post_release_acquire(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            lock_path = os.path.join(tmp, "cross.lock")
            ready_flag = os.path.join(tmp, "ready.flag")
            release_flag = os.path.join(tmp, "release.flag")
            holder_code = (
                "import os, sys, time\n"
                f"sys.path.insert(0, {SCRIPT_DIR!r})\n"
                "import build_guardrail as bg\n"
                f"with bg.GuardrailLock(lock_path={lock_path!r}, owner_info={{'tier': 'pure-jvm'}}):\n"
                f"    open({ready_flag!r}, 'w').write('ok')\n"
                f"    while not os.path.exists({release_flag!r}):\n"
                "        time.sleep(0.02)\n"
            )
            holder = subprocess.Popen([sys.executable, "-c", holder_code])
            try:
                deadline = time.monotonic() + 5.0
                while not os.path.exists(ready_flag) and time.monotonic() < deadline:
                    time.sleep(0.02)
                self.assertTrue(os.path.exists(ready_flag), "Child process did not acquire lock in time")

                out = io.StringIO()
                err = io.StringIO()
                with mock.patch("build_guardrail.discover_test_tiers", return_value={"pure-jvm": ["com.example.A"]}), \
                     mock.patch("build_guardrail.cmd_preflight") as preflight_mock, \
                     mock.patch("build_guardrail.subprocess.Popen") as popen_mock:
                    with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
                        rc = bg.cmd_tier("pure-jvm", run_tests=True, lock_path=lock_path, run_snapshot=False)
                self.assertEqual(rc, 2)
                preflight_mock.assert_not_called()
                popen_mock.assert_not_called()
                self.assertIn("LOCK_CONFLICT", err.getvalue())
                self.assertIn(f"PID={holder.pid}", err.getvalue())
            finally:
                open(release_flag, "w").close()
                holder.wait(timeout=5)

            # After holder releases on exit, a new acquisition succeeds immediately
            with bg.GuardrailLock(lock_path=lock_path, owner_info={"tier": "pure-jvm"}) as lock_after:
                self.assertTrue(lock_after.acquired)

    def test_lock_released_after_exception_and_after_failed_preflight(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            lock_path = os.path.join(tmp, "exc.lock")
            with self.assertRaises(RuntimeError):
                with bg.GuardrailLock(lock_path=lock_path, owner_info={"tier": "pure-jvm"}):
                    raise RuntimeError("boom")

            with mock.patch("build_guardrail.discover_test_tiers", return_value={"pure-jvm": ["com.example.A"]}), \
                 mock.patch("build_guardrail.cmd_preflight", return_value=2), \
                 mock.patch("build_guardrail.subprocess.Popen") as popen_mock:
                with contextlib.redirect_stdout(io.StringIO()), contextlib.redirect_stderr(io.StringIO()):
                    rc = bg.cmd_tier("pure-jvm", run_tests=True, lock_path=lock_path, run_snapshot=False)
            self.assertEqual(rc, 2)
            popen_mock.assert_not_called()

            # Must still be acquirable cleanly
            with bg.GuardrailLock(lock_path=lock_path) as lock_ok:
                self.assertTrue(lock_ok.acquired)

    def test_lock_released_on_sigterm_signal_and_allows_reacquire(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            lock_path = os.path.join(tmp, "sig.lock")
            lock = bg.GuardrailLock(lock_path=lock_path, owner_info={"tier": "pure-jvm"})
            with self.assertRaises(bg.GuardrailInterruptedError):
                with lock:
                    os.kill(os.getpid(), signal.SIGTERM)
            self.assertFalse(lock.acquired)
            with bg.GuardrailLock(lock_path=lock_path) as lock2:
                self.assertTrue(lock2.acquired)


class FailedEvidenceAndConsoleCaptureTests(unittest.TestCase):
    def _write_xml(self, directory: str, fqcn: str, tests: int = 3, failures: int = 0, skipped: int = 0) -> str:
        path = os.path.join(directory, f"TEST-{fqcn}.xml")
        with open(path, "w") as f:
            f.write(
                f'<?xml version="1.0" encoding="UTF-8"?>\n'
                f'<testsuite name="{fqcn}" tests="{tests}" skipped="{skipped}" '
                f'failures="{failures}" errors="0" time="0.250">\n'
                f'  <testcase name="ok" classname="{fqcn}" time="0.250"/>\n'
                f'</testsuite>\n'
            )
        return path

    def test_successful_console_capture_tees_live_output_and_archives_pass(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            live_xml = os.path.join(tmp, "live_xml")
            tiers_xml = os.path.join(tmp, "tiers_xml")
            live_html = os.path.join(tmp, "live_html")
            tiers_html = os.path.join(tmp, "tiers_html")
            lock_path = os.path.join(tmp, "run.lock")
            os.makedirs(live_xml)
            os.makedirs(live_html)
            with open(os.path.join(live_html, "index.html"), "w") as hf:
                hf.write("<html><body>PASS</body></html>")

            classes = ["com.example.PurePassTest"]
            lines = [
                "> Task :app:compileDebugKotlin UP-TO-DATE",
                "> Task :app:testDebugUnitTest",
                "BUILD SUCCESSFUL in 1s",
            ]

            def _emit_xml_on_stream(_idx: int, ln: str) -> None:
                if "BUILD SUCCESSFUL" in ln:
                    self._write_xml(live_xml, classes[0], tests=5)

            fake_proc = _FakePopen(lines=lines, returncode=0, on_stream=_emit_xml_on_stream)
            out = io.StringIO()
            err = io.StringIO()
            with mock.patch("build_guardrail.discover_test_tiers", return_value={"pure-jvm": classes}), \
                 mock.patch("build_guardrail.cmd_preflight", return_value=0), \
                 mock.patch("build_guardrail.subprocess.Popen", return_value=fake_proc):
                with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
                    rc = bg.cmd_tier(
                        "pure-jvm",
                        run_tests=True,
                        lock_path=lock_path,
                        test_results_dir=live_xml,
                        tiers_results_dir=tiers_xml,
                        html_report_dir=live_html,
                        tiers_html_dir=tiers_html,
                        run_snapshot=False,
                    )
            self.assertEqual(rc, 0)
            stdout_text = out.getvalue()
            self.assertIn("BUILD SUCCESSFUL in 1s", stdout_text)
            self.assertIn("TIER_VERDICT=PASSED", stdout_text)
            status_path = os.path.join(tiers_xml, "pure-jvm", "tier-status.json")
            self.assertTrue(os.path.isfile(status_path))
            with open(status_path, "r", encoding="utf-8") as sf:
                status_data = json.load(sf)
            self.assertEqual(status_data["status"], "PASSED")
            self.assertIn("elapsed_sec", status_data)
            self.assertFalse(os.path.isdir(os.path.join(tiers_xml, "pure-jvm", "failed")))
            # Lock released after success
            with bg.GuardrailLock(lock_path=lock_path) as post_lock:
                self.assertTrue(post_lock.acquired)

    def test_failed_console_capture_persists_full_log_classification_and_protects_prior_pass(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            live_xml = os.path.join(tmp, "live_xml")
            tiers_xml = os.path.join(tmp, "tiers_xml")
            live_html = os.path.join(tmp, "live_html")
            tiers_html = os.path.join(tmp, "tiers_html")
            lock_path = os.path.join(tmp, "run.lock")
            os.makedirs(live_xml)
            os.makedirs(live_html)
            with open(os.path.join(live_html, "index.html"), "w") as hf:
                hf.write("<html><body>PASS</body></html>")

            classes = ["com.example.AlphaTest", "com.example.BetaTest"]
            pre_stats = bg.snapshot_xml_stats(live_xml)
            p1 = self._write_xml(live_xml, classes[0], tests=4)
            p2 = self._write_xml(live_xml, classes[1], tests=5)
            prior_pass = bg.preserve_tier_reports(
                tier_name="robolectric-standard",
                expected_classes=classes,
                gradle_exit_code=0,
                pre_stats=pre_stats,
                task_status="EXECUTED",
                test_results_dir=live_xml,
                tiers_results_dir=tiers_xml,
                html_report_dir=live_html,
                tiers_html_dir=tiers_html,
            )
            self.assertEqual(prior_pass["status"], "PASSED")
            pass_sha_1 = _sha256(os.path.join(tiers_xml, "robolectric-standard", f"TEST-{classes[0]}.xml"))
            pass_status_sha = _sha256(os.path.join(tiers_xml, "robolectric-standard", "tier-status.json"))

            fail_lines = [
                "> Task :app:compileDebugUnitTestKotlin FAILED",
                "e: file:///app/applet/app/src/test/java/com/example/AlphaTest.kt:12:5 Unresolved reference: brokenSymbol",
                "FAILURE: Build failed with an exception.",
            ]
            fake_proc = _FakePopen(lines=fail_lines, returncode=1)
            out = io.StringIO()
            err = io.StringIO()
            with mock.patch("build_guardrail.discover_test_tiers", return_value={"robolectric-standard": classes}), \
                 mock.patch("build_guardrail.cmd_preflight", return_value=0), \
                 mock.patch("build_guardrail.subprocess.Popen", return_value=fake_proc):
                with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
                    rc = bg.cmd_tier(
                        "robolectric-standard",
                        run_tests=True,
                        lock_path=lock_path,
                        test_results_dir=live_xml,
                        tiers_results_dir=tiers_xml,
                        html_report_dir=live_html,
                        tiers_html_dir=tiers_html,
                        run_snapshot=False,
                    )
            self.assertEqual(rc, 1)
            self.assertIn("Unresolved reference: brokenSymbol", out.getvalue())

            # Prior passing archive must remain byte-identical
            self.assertEqual(
                pass_sha_1,
                _sha256(os.path.join(tiers_xml, "robolectric-standard", f"TEST-{classes[0]}.xml")),
            )
            self.assertEqual(
                pass_status_sha,
                _sha256(os.path.join(tiers_xml, "robolectric-standard", "tier-status.json")),
            )

            # Failed archive directory holds RUN_FAILED.json, console.log, and diagnostic-summary.txt
            failed_root = os.path.join(tiers_xml, "robolectric-standard", "failed")
            failed_runs = sorted(os.listdir(failed_root))
            self.assertEqual(len(failed_runs), 1)
            run_dir = os.path.join(failed_root, failed_runs[0])
            manifest_path = os.path.join(run_dir, "RUN_FAILED.json")
            console_path = os.path.join(run_dir, "console.log")
            diag_path = os.path.join(run_dir, "diagnostic-summary.txt")
            self.assertTrue(os.path.isfile(manifest_path))
            self.assertTrue(os.path.isfile(console_path))
            self.assertTrue(os.path.isfile(diag_path))

            with open(manifest_path, "r", encoding="utf-8") as mf:
                manifest = json.load(mf)
            self.assertEqual(manifest["tier"], "robolectric-standard")
            self.assertEqual(manifest["status"], "FAILED")
            self.assertEqual(manifest["gradle_exit_code"], 1)
            self.assertEqual(manifest["task_status"], "NOT_OBSERVED")
            self.assertIsNotNone(manifest["elapsed_sec"])
            self.assertEqual(manifest["failure_classification"]["category"], "KOTLIN_COMPILATION_FAILURE")
            self.assertEqual(manifest["console_log"], "console.log")
            self.assertTrue(manifest["console_log_persisted"])
            self.assertIsNone(manifest["console_log_error"])
            self.assertEqual(manifest["preserved_xml_count"], 0)
            self.assertEqual(len(manifest["stale_skipped"]), 2)
            with open(console_path, "r", encoding="utf-8") as cf:
                self.assertIn("Unresolved reference: brokenSymbol", cf.read())

            # Lock must be released after failure
            with bg.GuardrailLock(lock_path=lock_path) as post_lock:
                self.assertTrue(post_lock.acquired)

    def test_missing_xml_and_incomplete_results_preserve_console_log(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            live_xml = os.path.join(tmp, "live_xml")
            tiers_xml = os.path.join(tmp, "tiers_xml")
            live_html = os.path.join(tmp, "live_html")
            tiers_html = os.path.join(tmp, "tiers_html")
            lock_path = os.path.join(tmp, "run.lock")
            os.makedirs(live_xml)
            os.makedirs(live_html)

            classes = ["com.example.OnlyOneRanTest", "com.example.MissingSecondTest"]
            lines = [
                "> Task :app:testDebugUnitTest",
                "BUILD SUCCESSFUL in 1s",
            ]

            def _emit_partial(_idx: int, ln: str) -> None:
                if "BUILD SUCCESSFUL" in ln:
                    self._write_xml(live_xml, classes[0], tests=3, skipped=1)

            fake_proc = _FakePopen(lines=lines, returncode=0, on_stream=_emit_partial)
            with mock.patch("build_guardrail.discover_test_tiers", return_value={"pure-jvm": classes}), \
                 mock.patch("build_guardrail.cmd_preflight", return_value=0), \
                 mock.patch("build_guardrail.subprocess.Popen", return_value=fake_proc):
                with contextlib.redirect_stdout(io.StringIO()), contextlib.redirect_stderr(io.StringIO()):
                    rc = bg.cmd_tier(
                        "pure-jvm",
                        run_tests=True,
                        lock_path=lock_path,
                        test_results_dir=live_xml,
                        tiers_results_dir=tiers_xml,
                        html_report_dir=live_html,
                        tiers_html_dir=tiers_html,
                        run_snapshot=False,
                    )
            self.assertNotEqual(rc, 0)
            self.assertFalse(os.path.isfile(os.path.join(tiers_xml, "pure-jvm", "tier-status.json")))
            failed_runs = os.listdir(os.path.join(tiers_xml, "pure-jvm", "failed"))
            self.assertEqual(len(failed_runs), 1)
            self.assertTrue(failed_runs[0].endswith("_incomplete"))
            run_dir = os.path.join(tiers_xml, "pure-jvm", "failed", failed_runs[0])
            with open(os.path.join(run_dir, "RUN_FAILED.json"), "r", encoding="utf-8") as mf:
                manifest = json.load(mf)
            self.assertEqual(manifest["status"], "INCOMPLETE")
            self.assertEqual(manifest["gradle_exit_code"], 0)
            self.assertEqual(manifest["task_status"], "EXECUTED")
            self.assertIn(f"TEST-{classes[1]}.xml", manifest["missing_classes"])
            self.assertTrue(os.path.isfile(os.path.join(run_dir, "console.log")))

    def test_log_write_failure_reports_secondary_error_and_preserves_manifest(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            live_xml = os.path.join(tmp, "live_xml")
            tiers_xml = os.path.join(tmp, "tiers_xml")
            live_html = os.path.join(tmp, "live_html")
            tiers_html = os.path.join(tmp, "tiers_html")
            os.makedirs(live_xml)
            os.makedirs(live_html)

            diag_err = io.StringIO()
            with mock.patch(
                "build_guardrail._write_text_artifact_safely",
                side_effect=[(False, "Disk full simulated"), (True, None)],
            ):
                res = bg.preserve_tier_reports(
                    tier_name="pure-jvm",
                    expected_classes=["com.example.FailTest"],
                    gradle_exit_code=1,
                    pre_stats={},
                    task_status="FAILED",
                    test_results_dir=live_xml,
                    tiers_results_dir=tiers_xml,
                    html_report_dir=live_html,
                    tiers_html_dir=tiers_html,
                    elapsed_sec=4.2,
                    console_lines=["line 1", "Execution failed for task ':app:testDebugUnitTest'."],
                    diagnostic_lines=["diag summary"],
                    diagnostic_stream=diag_err,
                )
            self.assertEqual(res["status"], "FAILED")
            self.assertIsNone(res["console_log_path"])
            self.assertEqual(res["console_log_error"], "Disk full simulated")
            self.assertIn("WARNING: Failed to persist full console log", diag_err.getvalue())
            with open(os.path.join(res["archive_dir"], "RUN_FAILED.json"), "r", encoding="utf-8") as mf:
                manifest = json.load(mf)
            self.assertFalse(manifest["console_log_persisted"])
            self.assertEqual(manifest["console_log_error"], "Disk full simulated")
            self.assertIn("Execution failed for task ':app:testDebugUnitTest'.", manifest["trailing_output"])

    def test_report_xml_copy_failure_still_preserves_console_log(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            live_xml = os.path.join(tmp, "live_xml")
            tiers_xml = os.path.join(tmp, "tiers_xml")
            live_html = os.path.join(tmp, "live_html")
            tiers_html = os.path.join(tmp, "tiers_html")
            os.makedirs(live_xml)
            os.makedirs(live_html)

            classes = ["com.example.AlphaTest"]
            self._write_xml(live_xml, classes[0], tests=2)

            with mock.patch("build_guardrail.shutil.copy2", side_effect=OSError("XML copy blocked")):
                res = bg.preserve_tier_reports(
                    tier_name="pure-jvm",
                    expected_classes=classes,
                    gradle_exit_code=0,
                    pre_stats={},
                    task_status="EXECUTED",
                    test_results_dir=live_xml,
                    tiers_results_dir=tiers_xml,
                    html_report_dir=live_html,
                    tiers_html_dir=tiers_html,
                    elapsed_sec=2.0,
                    console_lines=["> Task :app:testDebugUnitTest", "BUILD SUCCESSFUL"],
                )
            self.assertEqual(res["status"], "FAILED")
            self.assertTrue(res["report_errors"])
            self.assertIsNotNone(res["console_log_path"])
            self.assertTrue(os.path.isfile(res["console_log_path"]))
            self.assertTrue(os.path.isfile(os.path.join(res["archive_dir"], "RUN_FAILED.json")))


if __name__ == "__main__":
    unittest.main()
