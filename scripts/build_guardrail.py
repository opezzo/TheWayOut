#!/usr/bin/env python3
"""Ranger Saga Phase 2A/2B/2C-1 Build Reliability Guardrail Helper.

Non-destructive utility for:
  1. preflight : Verify no conflicting Gradle daemon/worker/compiler processes are active and inspect container RAM.
  2. classify  : Deterministically classify build, task, command, filesystem, and infrastructure failures.
  3. snapshot  : Summarize APK size, disk footprint, live & preserved per-tier JUnit XML timings, and memory state.
  4. tier      : Discover or execute isolated unit-test tiers with serialized preflight and per-tier archival.
"""

from __future__ import annotations

import argparse
import datetime
import errno
import fcntl
import glob
import json
import os
import re
import shutil
import signal
import subprocess
import sys
import tempfile
import threading
import time
import xml.etree.ElementTree as ET
from typing import Any, TextIO


FAILURE_CATEGORIES = (
    "KOTLIN_COMPILATION_FAILURE",
    "GRADLE_CONFIGURATION_FAILURE",
    "GRADLE_TASK_EXECUTION_FAILURE",
    "TEST_ASSERTION_FAILURE",
    "FILESYSTEM_READ_FAILURE",
    "AI_STUDIO_RPC_INFRA_TIMEOUT",
    "RESOURCE_EXHAUSTION_OOM",
    "COMMAND_EXECUTION_FAILURE",
    "UNKNOWN_OR_AMBIGUOUS_FAILURE",
)

DEFAULT_DAEMON_LOG_GLOB = "/opt/gradle/.gradle/daemon/*/*.log"
DEFAULT_DAEMON_SCAN_BYTES = 8 * 1024 * 1024  # 8 MiB bounded tail scan
DEFAULT_DAEMON_CHUNK_BYTES = 256 * 1024

DEFAULT_TEST_RESULTS_DIR = os.path.join("app", "build", "test-results", "testDebugUnitTest")
DEFAULT_TIERS_RESULTS_DIR = os.path.join("app", "build", "test-results", "tiers")
DEFAULT_HTML_REPORT_DIR = os.path.join("app", "build", "reports", "tests", "testDebugUnitTest")
DEFAULT_TIERS_HTML_DIR = os.path.join("app", "build", "reports", "tests", "tiers")
DEFAULT_LOCK_FILE = os.path.join(tempfile.gettempdir(), "ranger_saga_build_guardrail.lock")

SUPPORTED_RUN_TIERS = (
    "pure-jvm",
    "robolectric-standard",
    "robolectric-compose",
    "robolectric-native",
)


class GuardrailInterruptedError(BaseException):
    """Raised when a signal (e.g. SIGTERM) interrupts a locked guardrail operation."""

    def __init__(self, signum: int) -> None:
        self.signum = signum
        super().__init__(f"Interrupted by signal {signum}")


class GuardrailLockError(Exception):
    """Base error for exclusive guardrail lock failures."""


class GuardrailLockConflictError(GuardrailLockError):
    """Raised when another guardrail process already holds the OS lock."""

    def __init__(self, lock_path: str, holder: dict[str, Any] | str | None, message: str) -> None:
        self.lock_path = lock_path
        self.holder = holder
        super().__init__(message)


class GuardrailLock:
    """Exclusive non-blocking OS-level lock using POSIX `fcntl.flock`.

    Stays bound to an open file descriptor so the kernel automatically releases the
    lock even on SIGKILL/crashes (preventing permanent stale locks). Never unlinks
    the lock file on release to avoid inode races between concurrent waiters.
    """

    def __init__(self, lock_path: str = DEFAULT_LOCK_FILE, owner_info: dict[str, Any] | None = None) -> None:
        self.lock_path = lock_path
        self.owner_info = dict(owner_info or {})
        self._fd: int | None = None
        self.acquired = False
        self._prev_sigint: Any = None
        self._prev_sigterm: Any = None
        self._signals_installed = False

    def _read_holder_info(self) -> dict[str, Any] | str | None:
        try:
            with open(self.lock_path, "r", encoding="utf-8", errors="replace") as f:
                raw = f.read().strip()
        except OSError:
            return None
        if not raw:
            return None
        try:
            parsed = json.loads(raw)
            if isinstance(parsed, dict):
                return parsed
        except json.JSONDecodeError:
            pass
        return raw

    def _install_signal_handlers(self) -> None:
        if threading.current_thread() is not threading.main_thread():
            return

        def _on_sigterm(signum: int, _frame: Any) -> None:
            raise GuardrailInterruptedError(signum)

        def _on_sigint(_signum: int, _frame: Any) -> None:
            raise KeyboardInterrupt()

        try:
            self._prev_sigint = signal.getsignal(signal.SIGINT)
            self._prev_sigterm = signal.getsignal(signal.SIGTERM)
            signal.signal(signal.SIGINT, _on_sigint)
            signal.signal(signal.SIGTERM, _on_sigterm)
            self._signals_installed = True
        except (ValueError, OSError):
            self._signals_installed = False

    def _restore_signal_handlers(self) -> None:
        if not self._signals_installed:
            return
        try:
            if self._prev_sigint is not None:
                signal.signal(signal.SIGINT, self._prev_sigint)
            if self._prev_sigterm is not None:
                signal.signal(signal.SIGTERM, self._prev_sigterm)
        except (ValueError, OSError):
            pass
        finally:
            self._signals_installed = False

    def acquire(self) -> "GuardrailLock":
        parent = os.path.dirname(self.lock_path)
        if parent:
            os.makedirs(parent, exist_ok=True)
        fd: int | None = None
        try:
            fd = os.open(self.lock_path, os.O_CREAT | os.O_RDWR, 0o644)
            try:
                fcntl.flock(fd, fcntl.LOCK_EX | fcntl.LOCK_NB)
            except OSError as exc:
                holder = self._read_holder_info()
                os.close(fd)
                fd = None
                if exc.errno in (errno.EACCES, errno.EAGAIN):
                    if isinstance(holder, dict):
                        holder_desc = (
                            f"PID={holder.get('pid', '?')}, tier={holder.get('tier', '?')}, "
                            f"acquired_at={holder.get('acquired_at_utc', '?')}"
                        )
                    elif holder:
                        holder_desc = str(holder)
                    else:
                        holder_desc = "holder metadata unavailable"
                    raise GuardrailLockConflictError(
                        lock_path=self.lock_path,
                        holder=holder,
                        message=(
                            f"LOCK_CONFLICT: Exclusive guardrail lock '{self.lock_path}' is already held "
                            f"({holder_desc}). Wait for the active guardrail operation to finish before starting another."
                        ),
                    ) from exc
                raise GuardrailLockError(f"Failed to acquire lock '{self.lock_path}': {exc}") from exc

            self._fd = fd
            self.acquired = True
            self._install_signal_handlers()

            meta = {
                "pid": os.getpid(),
                "ppid": os.getppid(),
                "acquired_at_utc": datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
                **self.owner_info,
            }
            payload = (json.dumps(meta, indent=2) + "\n").encode("utf-8")
            os.ftruncate(fd, 0)
            os.lseek(fd, 0, os.SEEK_SET)
            os.write(fd, payload)
            try:
                os.fsync(fd)
            except OSError:
                pass
            return self
        except BaseException:
            if fd is not None and not self.acquired:
                try:
                    os.close(fd)
                except OSError:
                    pass
            elif self.acquired:
                self.release()
            raise

    def release(self) -> None:
        self._restore_signal_handlers()
        if self._fd is not None:
            fd = self._fd
            self._fd = None
            if self.acquired:
                try:
                    os.ftruncate(fd, 0)
                except OSError:
                    pass
                try:
                    fcntl.flock(fd, fcntl.LOCK_UN)
                except OSError:
                    pass
                self.acquired = False
            try:
                os.close(fd)
            except OSError:
                pass

    def __enter__(self) -> "GuardrailLock":
        return self.acquire()

    def __exit__(self, _exc_type: Any, _exc: Any, _tb: Any) -> bool:
        self.release()
        return False


def read_memory_mb() -> dict[str, int]:
    out = subprocess.check_output(["free", "-m"], text=True)
    result: dict[str, int] = {}
    for line in out.splitlines():
        if line.startswith("Mem:"):
            parts = line.split()
            result = {
                "total_mb": int(parts[1]),
                "used_mb": int(parts[2]),
                "free_mb": int(parts[3]),
                "shared_mb": int(parts[4]),
                "buff_cache_mb": int(parts[5]),
                "available_mb": int(parts[6]),
            }
        elif line.startswith("Swap:"):
            parts = line.split()
            result["swap_total_mb"] = int(parts[1])
            result["swap_used_mb"] = int(parts[2])
    return result


def classify_jvm_process(proc: dict[str, str]) -> dict[str, Any]:
    """Distinguish active Gradle workers/clients/compilers, idle-capable daemons, and unrelated Java."""
    comm = (proc.get("comm") or "").strip()
    args = (proc.get("args") or "").strip()
    comm_low = comm.lower()
    args_low = args.lower()

    if not args or not comm:
        return {
            "role": "ambiguous_jvm",
            "blocking": False,
            "ambiguous": True,
            "reason": "Incomplete process command line or executable name returned during inspection",
        }

    # Unfinished Gradle worker JVMs (e.g. test workers, build workers)
    if (
        "worker.org.gradle" in args_low
        or "gradleworkermain" in args_low
        or "org.gradle.process.internal.worker" in args_low
        or "org.gradle.api.internal.tasks.testing.worker" in args_low
    ):
        return {
            "role": "gradle_worker",
            "blocking": True,
            "ambiguous": False,
            "reason": "Active Gradle worker process representing unfinished build or test execution",
        }

    # Gradle CLI client / wrapper invocations
    if (
        comm_low == "gradlew"
        or "org.gradle.wrapper.gradlewrappermain" in args_low
        or re.search(r"(^|[\s/])gradlew(\s|$)", args_low) is not None
        or "org.gradle.launcher.gradlemain" in args_low
    ):
        return {
            "role": "gradle_client",
            "blocking": True,
            "ambiguous": False,
            "reason": "Active Gradle wrapper/CLI build invocation",
        }

    # Kotlin compiler / compile daemon invocations
    if (
        comm_low == "kotlinc"
        or re.search(r"(^|[\s/])kotlinc(\s|$)", args_low) is not None
        or "org.jetbrains.kotlin.cli" in args_low
        or "kotlincompiledaemon" in args_low
    ):
        return {
            "role": "kotlin_compiler",
            "blocking": True,
            "ambiguous": False,
            "reason": "Active Kotlin compilation process",
        }

    # Persistent GradleDaemon (may be IDLE or BUSY; checked via daemon logs)
    if (
        "org.gradle.launcher.daemon.bootstrap.gradledaemon" in args_low
        or ("org.gradle." in args_low and "gradledaemon" in args_low)
    ):
        return {
            "role": "gradle_daemon",
            "blocking": False,
            "ambiguous": False,
            "reason": "Persistent GradleDaemon (busy/idle status verified from daemon log)",
        }

    # Any other org.gradle.* JVM process not recognized as the persistent daemon
    if "org.gradle." in args_low or "gradle" in comm_low:
        return {
            "role": "other_gradle",
            "blocking": True,
            "ambiguous": False,
            "reason": "Active unclassified Gradle process (fail-safe block)",
        }

    # Unrelated Java process (not Gradle, not Kotlin compiler) -> ignore for conflict detection
    if comm_low in ("java", "javaw"):
        return {
            "role": "unrelated_java",
            "blocking": False,
            "ambiguous": False,
            "reason": "Unrelated non-Gradle Java process (not blocking Gradle builds)",
        }

    return {
        "role": "ambiguous_jvm",
        "blocking": False,
        "ambiguous": True,
        "reason": "Unrecognized JVM/build process entry",
    }


def read_java_gradle_processes() -> tuple[list[dict[str, Any]], str | None]:
    """Inspect active JVM/Gradle/Kotlin processes safely. Returns (procs, inspection_error)."""
    try:
        out = subprocess.check_output(
            ["ps", "-eo", "pid,ppid,pcpu,pmem,rss,etime,stat,comm,args"],
            text=True,
        )
    except (OSError, subprocess.SubprocessError) as exc:
        return [], f"Failed to execute process inspection (`ps`): {exc}"

    lines = [ln for ln in out.splitlines() if ln.strip()]
    if not lines or "PID" not in lines[0] or "COMMAND" not in lines[0].upper() and "ARGS" not in lines[0].upper():
        return [], "Process inspection (`ps`) returned missing or malformed header output"

    self_pids = {str(os.getpid()), str(os.getppid())}
    procs: list[dict[str, Any]] = []
    for line in lines[1:]:
        parts = line.split(None, 8)
        if len(parts) < 8:
            return [], f"Incomplete process row in `ps` output: {line!r}"
        if len(parts) == 8:
            pid, ppid, pcpu, pmem, rss_kb, etime, stat, comm = parts
            args = ""
        else:
            pid, ppid, pcpu, pmem, rss_kb, etime, stat, comm, args = parts

        if pid in self_pids or "build_guardrail.py" in args or "test_build_guardrail.py" in args:
            continue

        comm_low = comm.lower()
        args_low = args.lower()
        is_candidate = (
            comm_low in ("java", "javaw", "gradlew", "kotlinc")
            or "org.gradle." in args_low
            or "worker.org.gradle" in args_low
            or "gradleworkermain" in args_low
            or "kotlincompiledaemon" in args_low
        )
        if not is_candidate:
            continue

        proc_entry: dict[str, Any] = {
            "pid": pid,
            "ppid": ppid,
            "pcpu": pcpu,
            "pmem": pmem,
            "rss_kb": rss_kb,
            "etime": etime,
            "stat": stat,
            "comm": comm,
            "args": args,
        }
        proc_entry.update(classify_jvm_process(proc_entry))
        procs.append(proc_entry)
    return procs, None


def _extract_exec_id(line: str) -> str:
    m = re.search(r"DaemonCommandExecution\[command = ([^,\]]+)", line)
    if m:
        return m.group(1).strip()
    m_full = re.search(r"DaemonCommandExecution\[([^\]]+)\]", line)
    if m_full:
        return m_full.group(1).strip()
    return line.strip()


def inspect_daemon_log(
    log_path: str,
    max_scan_bytes: int = DEFAULT_DAEMON_SCAN_BYTES,
    chunk_bytes: int = DEFAULT_DAEMON_CHUNK_BYTES,
) -> dict[str, Any]:
    """Bounded reverse-chunk scan of a Gradle daemon log to detect active vs idle execution.

    Scans backwards from EOF in bounded chunks up to `max_scan_bytes` so warning-heavy
    compilations cannot push `DaemonCommandExecution` start markers out of view, while
    idle daemons with recent completion markers stop after a single tail chunk.
    """
    try:
        file_size = os.path.getsize(log_path)
    except OSError as exc:
        return {
            "log_path": log_path,
            "state": "AMBIGUOUS",
            "marker": None,
            "exec_id": None,
            "bytes_scanned": 0,
            "file_size": -1,
            "reason": f"Could not stat daemon log: {exc}",
        }

    if file_size == 0:
        return {
            "log_path": log_path,
            "state": "AMBIGUOUS",
            "marker": None,
            "exec_id": None,
            "bytes_scanned": 0,
            "file_size": 0,
            "reason": "Daemon log is empty (0 bytes); idle/busy state cannot be verified safely",
        }

    completed_ids: set[str] = set()
    saw_activity = False
    saw_lifecycle_text = False
    bytes_scanned = 0
    carry = b""
    pos = file_size

    try:
        with open(log_path, "rb") as f:
            while pos > 0 and bytes_scanned < max_scan_bytes:
                remaining_budget = max_scan_bytes - bytes_scanned
                read_len = min(chunk_bytes, pos, remaining_budget)
                pos -= read_len
                f.seek(pos)
                chunk = f.read(read_len)
                bytes_scanned += len(chunk)

                combined = chunk + carry
                if pos > 0:
                    nl_idx = combined.find(b"\n")
                    if nl_idx == -1:
                        # Single giant line spans chunk boundary; keep carrying leftwards
                        carry = combined
                        continue
                    carry = combined[:nl_idx]
                    segment = combined[nl_idx + 1 :]
                else:
                    carry = b""
                    segment = combined

                lines = segment.decode("utf-8", errors="replace").splitlines()
                for raw_line in reversed(lines):
                    line = raw_line.rstrip()
                    if not line:
                        continue

                    if (
                        "Daemon will be shut down" in line
                        or "Daemon vm is shutting down" in line
                        or "Graceful shutdown" in line
                    ):
                        return {
                            "log_path": log_path,
                            "state": "IDLE",
                            "marker": line,
                            "exec_id": None,
                            "bytes_scanned": bytes_scanned,
                            "file_size": file_size,
                            "reason": "Daemon shutdown marker reached with no newer active command",
                        }

                    if (
                        "Command execution: completed DaemonCommandExecution[" in line
                        or "Command execution: finished waiting for DaemonCommandExecution[" in line
                    ):
                        eid = _extract_exec_id(line)
                        completed_ids.add(eid)
                        return {
                            "log_path": log_path,
                            "state": "IDLE",
                            "marker": line,
                            "exec_id": eid,
                            "bytes_scanned": bytes_scanned,
                            "file_size": file_size,
                            "reason": "Latest DaemonCommandExecution completed cleanly",
                        }

                    if "Command execution: started DaemonCommandExecution[" in line:
                        eid = _extract_exec_id(line)
                        if eid not in completed_ids:
                            return {
                                "log_path": log_path,
                                "state": "BUSY",
                                "marker": line,
                                "exec_id": eid,
                                "bytes_scanned": bytes_scanned,
                                "file_size": file_size,
                                "reason": "DaemonCommandExecution started with no subsequent completion marker",
                            }

                    if (
                        line.startswith("> Task ")
                        or line.startswith("w: file:///")
                        or "Compiling" in line
                        or "Calculating task graph" in line
                    ):
                        saw_activity = True
                    if (
                        "DaemonStateCoordinator" in line
                        or "Daemon started" in line
                        or "Sleeping until state changes" in line
                    ):
                        saw_lifecycle_text = True
    except OSError as exc:
        return {
            "log_path": log_path,
            "state": "AMBIGUOUS",
            "marker": None,
            "exec_id": None,
            "bytes_scanned": bytes_scanned,
            "file_size": file_size,
            "reason": f"Could not read daemon log: {exc}",
        }

    # Handle any leftover first line at pos == 0 (if carry wasn't emptied)
    if carry:
        first_line = carry.decode("utf-8", errors="replace").rstrip()
        if "Command execution: completed DaemonCommandExecution[" in first_line:
            eid = _extract_exec_id(first_line)
            return {
                "log_path": log_path,
                "state": "IDLE",
                "marker": first_line,
                "exec_id": eid,
                "bytes_scanned": bytes_scanned,
                "file_size": file_size,
                "reason": "Latest DaemonCommandExecution completed cleanly",
            }
        if "Command execution: started DaemonCommandExecution[" in first_line:
            eid = _extract_exec_id(first_line)
            if eid not in completed_ids:
                return {
                    "log_path": log_path,
                    "state": "BUSY",
                    "marker": first_line,
                    "exec_id": eid,
                    "bytes_scanned": bytes_scanned,
                    "file_size": file_size,
                    "reason": "DaemonCommandExecution started with no subsequent completion marker",
                }

    if pos > 0 and bytes_scanned >= max_scan_bytes:
        return {
            "log_path": log_path,
            "state": "AMBIGUOUS",
            "marker": None,
            "exec_id": None,
            "bytes_scanned": bytes_scanned,
            "file_size": file_size,
            "reason": (
                f"Reached bounded scan limit ({max_scan_bytes} bytes) without finding "
                "DaemonCommandExecution start or completion markers"
            ),
        }

    if saw_activity:
        return {
            "log_path": log_path,
            "state": "AMBIGUOUS",
            "marker": None,
            "exec_id": None,
            "bytes_scanned": bytes_scanned,
            "file_size": file_size,
            "reason": "Daemon log shows build/warning activity without DaemonCommandExecution markers",
        }

    if saw_lifecycle_text:
        return {
            "log_path": log_path,
            "state": "IDLE",
            "marker": None,
            "exec_id": None,
            "bytes_scanned": bytes_scanned,
            "file_size": file_size,
            "reason": "Daemon lifecycle log shows idle startup with no command executions",
        }

    return {
        "log_path": log_path,
        "state": "AMBIGUOUS",
        "marker": None,
        "exec_id": None,
        "bytes_scanned": bytes_scanned,
        "file_size": file_size,
        "reason": "No recognizable Gradle daemon lifecycle markers found in log",
    }


def check_gradle_status_non_spawning(
    live_daemon_pids: list[str] | None = None,
    daemon_logs: list[str] | None = None,
    max_scan_bytes: int = DEFAULT_DAEMON_SCAN_BYTES,
) -> dict[str, Any]:
    """Inspect recent daemon log(s) without spawning a new Gradle daemon."""
    if daemon_logs is None:
        try:
            logs = sorted(glob.glob(DEFAULT_DAEMON_LOG_GLOB), key=os.path.getmtime, reverse=True)
        except OSError as exc:
            return {
                "status": "AMBIGUOUS",
                "inspections": [],
                "notes": [f"Failed to enumerate Gradle daemon logs: {exc}"],
            }
    else:
        logs = list(daemon_logs)

    notes: list[str] = []
    if not logs:
        notes.append("No Gradle daemon logs found in /opt/gradle/.gradle/daemon/.")
        return {
            "status": "NO_LOGS",
            "inspections": [],
            "notes": notes,
        }

    # Prefer logs matching active GradleDaemon PIDs when known
    target_logs: list[str] = []
    if live_daemon_pids:
        for pid in live_daemon_pids:
            pid_matches = [p for p in logs if f"daemon-{pid}." in os.path.basename(p)]
            for m in pid_matches:
                if m not in target_logs:
                    target_logs.append(m)
    if not target_logs:
        target_logs = [logs[0]]

    inspections: list[dict[str, Any]] = []
    any_busy = False
    any_ambiguous = False
    for log_path in target_logs:
        info = inspect_daemon_log(log_path, max_scan_bytes=max_scan_bytes)
        inspections.append(info)
        st = info["state"]
        notes.append(
            f"Daemon log: {info['log_path']} -> {st} "
            f"(scanned {info['bytes_scanned']:,}/{info['file_size']:,} B: {info['reason']})"
        )
        if info["marker"] and st in ("BUSY", "AMBIGUOUS"):
            notes.append(f"  Triggering marker: {info['marker'][:180]}")

        if st == "BUSY":
            if live_daemon_pids is not None and len(live_daemon_pids) == 0:
                notes.append(
                    "  Note: No live GradleDaemon PID is currently running; treating unclosed marker as stale dead-daemon log."
                )
            else:
                any_busy = True
        elif st == "AMBIGUOUS":
            if live_daemon_pids is None or len(live_daemon_pids) > 0:
                any_ambiguous = True

    overall = "BUSY" if any_busy else ("AMBIGUOUS" if any_ambiguous else "IDLE")
    return {
        "status": overall,
        "inspections": inspections,
        "notes": notes,
    }


def evaluate_preflight(
    procs: list[dict[str, Any]] | None = None,
    proc_error: str | None = None,
    mem: dict[str, int] | None = None,
    daemon_logs: list[str] | None = None,
    max_scan_bytes: int = DEFAULT_DAEMON_SCAN_BYTES,
) -> dict[str, Any]:
    """Evaluate preflight safety without spawning Gradle."""
    if mem is None:
        mem = read_memory_mb()
    if procs is None and proc_error is None:
        procs, proc_error = read_java_gradle_processes()
    if procs is None:
        procs = []

    blocking_reasons: list[str] = []
    uncertain_reasons: list[str] = []

    if proc_error:
        uncertain_reasons.append(proc_error)

    live_daemon_pids: list[str] = []
    relevant_procs: list[dict[str, Any]] = []
    for p in procs:
        if "role" not in p:
            p = {**p, **classify_jvm_process(p)}
        role = p["role"]
        if role == "unrelated_java":
            continue
        relevant_procs.append(p)
        if role == "gradle_daemon":
            live_daemon_pids.append(str(p.get("pid", "?")))
        if p.get("blocking"):
            blocking_reasons.append(
                f"Active {role} process PID={p.get('pid')} ({p.get('reason')}): {str(p.get('args', ''))[:110]}"
            )
        elif p.get("ambiguous"):
            uncertain_reasons.append(
                f"Ambiguous process PID={p.get('pid')} ({p.get('reason')}): {str(p.get('args', ''))[:110]}"
            )

    daemon_status = check_gradle_status_non_spawning(
        live_daemon_pids=live_daemon_pids,
        daemon_logs=daemon_logs,
        max_scan_bytes=max_scan_bytes,
    )

    if daemon_status["status"] == "BUSY":
        for insp in daemon_status["inspections"]:
            if insp["state"] == "BUSY":
                marker_preview = (insp.get("marker") or "")[:160]
                blocking_reasons.append(
                    f"Busy Gradle daemon per log {insp['log_path']} (marker: {marker_preview})"
                )
    elif daemon_status["status"] == "AMBIGUOUS":
        for insp in daemon_status["inspections"]:
            if insp["state"] == "AMBIGUOUS":
                uncertain_reasons.append(
                    f"Ambiguous Gradle daemon log {insp['log_path']}: {insp['reason']}"
                )
        if not daemon_status["inspections"] and daemon_status["notes"]:
            uncertain_reasons.extend(daemon_status["notes"])
    elif daemon_status["status"] == "NO_LOGS" and live_daemon_pids:
        uncertain_reasons.append(
            f"Live GradleDaemon PID(s) {','.join(live_daemon_pids)} present but no daemon log found to confirm idle state"
        )

    if blocking_reasons:
        verdict = "CONFLICT_ACTIVE"
        exit_code = 2
    elif uncertain_reasons:
        verdict = "UNCERTAIN_FAIL_SAFE"
        exit_code = 2
    else:
        verdict = "CLEAR"
        exit_code = 0

    return {
        "verdict": verdict,
        "exit_code": exit_code,
        "mem": mem,
        "relevant_procs": relevant_procs,
        "all_procs": procs,
        "blocking_reasons": blocking_reasons,
        "uncertain_reasons": uncertain_reasons,
        "daemon_status": daemon_status,
    }


def cmd_preflight() -> int:
    res = evaluate_preflight()
    mem = res["mem"]
    print("=== BUILD PREFLIGHT CHECK ===")
    print(
        f"Memory: total={mem.get('total_mb')}MB available={mem.get('available_mb')}MB "
        f"shared_tmpfs={mem.get('shared_mb')}MB swap={mem.get('swap_total_mb')}MB"
    )
    print(f"Active Gradle/Kotlin processes: {len(res['relevant_procs'])} (total JVM scanned: {len(res['all_procs'])})")
    for p in res["relevant_procs"]:
        rss_kb = str(p.get("rss_kb", "0"))
        rss_mb = int(rss_kb) // 1024 if rss_kb.isdigit() else 0
        print(
            f"  PID={p.get('pid')} ROLE={p.get('role')} BLOCKING={p.get('blocking')} "
            f"RSS={rss_mb}MB ELAPSED={p.get('etime')} STAT={p.get('stat')} CMD={str(p.get('args', ''))[:110]}"
        )

    for note in res["daemon_status"]["notes"]:
        print(f"  {note}")

    for reason in res["blocking_reasons"]:
        print(f"BLOCKING_REASON: {reason}")
    for reason in res["uncertain_reasons"]:
        print(f"FAIL_SAFE_REASON: {reason}")

    if mem.get("available_mb", 9999) < 1500:
        print("WARNING: Available container RAM is below 1500 MB in a 0-swap environment.")

    verdict = res["verdict"]
    if verdict == "CONFLICT_ACTIVE":
        print("PREFLIGHT_RESULT: CONFLICT_ACTIVE (do NOT launch compile_applet or ./gradlew yet)")
    elif verdict == "UNCERTAIN_FAIL_SAFE":
        print("PREFLIGHT_RESULT: UNCERTAIN_FAIL_SAFE (inspection incomplete/ambiguous; blocking build)")
    else:
        print("PREFLIGHT_RESULT: CLEAR (safe to run a single serialized Gradle operation)")
    return int(res["exit_code"])


def classify_failure(text: str, exit_code: int | None = None) -> dict[str, Any]:
    """Deterministically classify build, task, command-harness, filesystem, and infra failures."""
    low = text.lower()

    # 1. AI Studio RPC & platform infrastructure timeouts
    if (
        "rpc::deadline_exceeded" in low
        or "timed out waiting for applet file system condition to be met" in low
        or "remote server deadline" in low
        or "rpcstreaminternalcontext" in low
    ):
        return {
            "category": "AI_STUDIO_RPC_INFRA_TIMEOUT",
            "origin": "INFRASTRUCTURE",
            "app_defect": False,
            "reason": "Matched Google AI Studio RPC deadline or applet filesystem condition timeout.",
        }

    # 2. Filesystem and file-sync I/O failures
    if (
        "reading file timed out" in low
        or ("context deadline exceeded" in low and ("filesystem" in low or "read" in low or "view_file" in low))
        or "could not be loaded and was omitted" in low
        or "no space left on device" in low
        or "read-only file system" in low
        or "stale file handle" in low
    ):
        return {
            "category": "FILESYSTEM_READ_FAILURE",
            "origin": "INFRASTRUCTURE_OR_IO",
            "app_defect": False,
            "reason": "Matched filesystem/storage read, sync timeout, disk-space, or I/O error.",
        }

    # 3. Resource exhaustion / OOM / SIGKILL
    if (
        exit_code == 137
        or "outofmemoryerror" in low
        or "java heap space" in low
        or "gc overhead limit exceeded" in low
        or "daemon because jvm heap space is exhausted" in low
        or "cannot allocate memory" in low
        or ("exited unexpectedly" in low and "gradle" in low)
        or ("daemon disappeared unexpectedly" in low)
        or ("killed" in low and "sigkill" in low)
    ):
        return {
            "category": "RESOURCE_EXHAUSTION_OOM",
            "origin": "CONTAINER_OR_JVM_LIMIT",
            "app_defect": False,
            "reason": "Matched JVM/container OOM, daemon disappearance, or SIGKILL (exit 137) signature.",
        }

    # 4. JUnit / Robolectric test failures (check before generic task failure!)
    if (
        "testdebugunittest failed" in low
        or ("tests completed," in low and "failed" in low)
        or "there were failing tests" in low
        or "assertionerror" in low
        or "comparisonfailure" in low
    ):
        return {
            "category": "TEST_ASSERTION_FAILURE",
            "origin": "APPLICATION_OR_TEST_CODE",
            "app_defect": True,
            "reason": "Matched JUnit/Robolectric test failure output.",
        }

    # 5. Kotlin compilation failures
    if (
        "unresolved reference" in low
        or "compiledebugkotlin failed" in low
        or "compiledebugunittestkotlin failed" in low
        or "compilation error. see log for more details" in low
        or "argument type mismatch" in low
        or re.search(r"e:\s*file:///.*\.kt:\d+:\d+", low) is not None
    ):
        return {
            "category": "KOTLIN_COMPILATION_FAILURE",
            "origin": "APPLICATION_OR_TEST_CODE",
            "app_defect": True,
            "reason": "Matched Kotlin compiler diagnostic or compilation task failure.",
        }

    # 6. Gradle configuration & dependency resolution failures
    if (
        "problem occurred configuring" in low
        or "could not resolve all files" in low
        or ("plugin with id" in low and "was not found" in low)
        or "script compilation error" in low
        or "could not compile build file" in low
        or "could not compile settings file" in low
        or "configuration cache problems found" in low
    ):
        return {
            "category": "GRADLE_CONFIGURATION_FAILURE",
            "origin": "BUILD_CONFIGURATION",
            "app_defect": True,
            "reason": "Matched Gradle project configuration, DSL script, or dependency resolution failure.",
        }

    # 7. Generic or specific Gradle task execution failures
    task_match = re.search(r"execution failed for task\s+['\"]([^'\"]+)['\"]", text, flags=re.IGNORECASE)
    if not task_match:
        task_match = re.search(r">\s*task\s+(:[^\s]+)\s+failed", text, flags=re.IGNORECASE)

    has_gradle_build_fail = (
        task_match is not None
        or "execution failed for task" in low
        or "build failed with an exception" in low
        or "build failed in " in low
    )
    if has_gradle_build_fail:
        task_name = task_match.group(1) if task_match else "unknown_task"
        # Use surrounding context to check network/external transport outages
        is_network_infra = any(
            sig in low
            for sig in (
                "unknownhostexception",
                "temporary failure in name resolution",
                "connection timed out",
                "read timed out",
                "connection refused",
                "could not get 'https://",
                "could not get \"https://",
            )
        )
        if is_network_infra:
            return {
                "category": "GRADLE_TASK_EXECUTION_FAILURE",
                "origin": "INFRASTRUCTURE_OR_NETWORK",
                "app_defect": False,
                "task": task_name,
                "reason": (
                    f"Gradle task `{task_name}` failed due to external network/transport error; "
                    "not an application source defect."
                ),
            }
        return {
            "category": "GRADLE_TASK_EXECUTION_FAILURE",
            "origin": "GRADLE_BUILD_TASK",
            "app_defect": "INDETERMINATE",
            "task": task_name,
            "reason": (
                f"Gradle task execution failed (`{task_name}`). Not a command-harness error; "
                "inspect `* What went wrong:` context to determine project vs build-environment cause."
            ),
        }

    # 8. Explicit command-harness / shell / script execution failures
    if (
        "command not found" in low
        or "permission denied" in low
        or "no such file or directory" in low
        or "traceback (most recent call last)" in low
        or "syntaxerror:" in low
        or "preflight detected an active gradle/java conflict" in low
        or "could not find or load main class" in low
        or "could not create the java virtual machine" in low
        or "timed out waiting to lock" in low
        or "lock held by" in low
        or "unrecognized option:" in low
    ):
        return {
            "category": "COMMAND_EXECUTION_FAILURE",
            "origin": "COMMAND_HARNESS",
            "app_defect": False,
            "reason": "Matched shell, script, JVM launcher, or Gradle lock command-harness failure.",
        }

    # 9. Insufficient evidence -> explicit ambiguous/unknown (never claim healthy or guess command harness)
    return {
        "category": "UNKNOWN_OR_AMBIGUOUS_FAILURE",
        "origin": "INDETERMINATE",
        "app_defect": "INDETERMINATE",
        "reason": (
            "Insufficient failure context to distinguish build/application defect from infrastructure; "
            "capture full Gradle or command output."
        ),
    }


def cmd_classify(text: str | None, file_path: str | None, exit_code: int | None) -> int:
    payload = text or ""
    if file_path:
        with open(file_path, "r", errors="replace") as f:
            payload = (payload + "\n" + f.read()).strip()
    if not payload:
        print("Error: provide --text or --file to classify.", file=sys.stderr)
        return 1

    result = classify_failure(payload, exit_code=exit_code)
    print(f"Category   : {result['category']}")
    print(f"Origin     : {result['origin']}")
    print(f"App Defect?: {result['app_defect']}")
    if result.get("task"):
        print(f"Task       : {result['task']}")
    print(f"Reason     : {result['reason']}")
    return 0


def cmd_snapshot() -> int:
    mem = read_memory_mb()
    print("=== BUILD & TEST DIAGNOSTIC SNAPSHOT ===")
    print(
        f"Memory: total={mem.get('total_mb')}MB used={mem.get('used_mb')}MB "
        f"available={mem.get('available_mb')}MB shared={mem.get('shared_mb')}MB swap={mem.get('swap_total_mb')}MB"
    )

    apk = "app/build/outputs/apk/debug/app-debug.apk"
    if os.path.exists(apk):
        print(f"Debug APK: {os.path.getsize(apk):,} bytes ({apk})")
    else:
        print("Debug APK: not present")

    xml_files = sorted(glob.glob(os.path.join(DEFAULT_TEST_RESULTS_DIR, "TEST-*.xml")))
    print(f"Live Test XML files present ({DEFAULT_TEST_RESULTS_DIR}): {len(xml_files)}")
    total_tests = 0
    total_failures = 0
    total_errors = 0
    total_skipped = 0
    total_time = 0.0
    suites: list[tuple[float, int, int, str]] = []
    for p in xml_files:
        try:
            root = ET.parse(p).getroot()
            t = int(root.attrib.get("tests", "0"))
            f_cnt = int(root.attrib.get("failures", "0"))
            e_cnt = int(root.attrib.get("errors", "0"))
            s_cnt = int(root.attrib.get("skipped", "0"))
            tm = float(root.attrib.get("time", "0.0"))
            total_tests += t
            total_failures += f_cnt
            total_errors += e_cnt
            total_skipped += s_cnt
            total_time += tm
            suites.append((tm, t, f_cnt + e_cnt, root.attrib.get("name", os.path.basename(p))))
        except ET.ParseError:
            pass

    if xml_files:
        print(
            f"JUnit Summary: tests={total_tests} failures={total_failures} "
            f"errors={total_errors} skipped={total_skipped} sum_suite_time={total_time:.2f}s"
        )
        for tm, t, bad, name in sorted(suites, reverse=True)[:10]:
            print(f"  {tm:>6.2f}s  tests={t:>2}  bad={bad}  {name}")

    if os.path.isdir(DEFAULT_TIERS_RESULTS_DIR):
        tier_dirs = sorted(
            d for d in os.listdir(DEFAULT_TIERS_RESULTS_DIR)
            if os.path.isdir(os.path.join(DEFAULT_TIERS_RESULTS_DIR, d))
        )
        if tier_dirs:
            print(f"Preserved tier archives ({DEFAULT_TIERS_RESULTS_DIR}):")
            for td in tier_dirs:
                tpath = os.path.join(DEFAULT_TIERS_RESULTS_DIR, td)
                status_file = os.path.join(tpath, "tier-status.json")
                txmls = sorted(glob.glob(os.path.join(tpath, "TEST-*.xml")))
                failed_runs = sorted(glob.glob(os.path.join(tpath, "failed", "*")))
                status_lbl = "UNRECORDED"
                if os.path.exists(status_file):
                    try:
                        with open(status_file, "r", encoding="utf-8") as sf:
                            status_lbl = json.load(sf).get("status", "UNKNOWN")
                    except (OSError, json.JSONDecodeError):
                        status_lbl = "CORRUPT_MANIFEST"
                print(f"  {td}: status={status_lbl} passed_xmls={len(txmls)} failed_archives={len(failed_runs)}")
    return 0


def discover_test_tiers() -> dict[str, list[str]]:
    tiers: dict[str, list[str]] = {
        "pure-jvm": [],
        "robolectric-standard": [],
        "robolectric-compose": [],
        "robolectric-native": [],
    }
    test_root = os.path.join("app", "src", "test", "java")
    for path in sorted(glob.glob(os.path.join(test_root, "**", "*.kt"), recursive=True)):
        with open(path, "r", errors="replace") as f:
            txt = f.read()
        if "@Test" not in txt:
            continue
        rel = os.path.relpath(path, test_root)
        fqcn = rel[:-3].replace(os.sep, ".")
        is_rob = "Robolectric" in txt
        is_nat = "GraphicsMode.Mode.NATIVE" in txt or "GraphicsMode(GraphicsMode.Mode.NATIVE)" in txt
        is_cmp = "createComposeRule" in txt or "createAndroidComposeRule" in txt
        if is_rob and is_nat:
            tiers["robolectric-native"].append(fqcn)
        elif is_rob and is_cmp:
            tiers["robolectric-compose"].append(fqcn)
        elif is_rob:
            tiers["robolectric-standard"].append(fqcn)
        else:
            tiers["pure-jvm"].append(fqcn)
    return tiers


def snapshot_xml_stats(test_results_dir: str) -> dict[str, tuple[int, int]]:
    stats: dict[str, tuple[int, int]] = {}
    if not os.path.isdir(test_results_dir):
        return stats
    for p in glob.glob(os.path.join(test_results_dir, "TEST-*.xml")):
        try:
            st = os.stat(p)
            stats[os.path.basename(p)] = (st.st_mtime_ns, st.st_size)
        except OSError:
            pass
    return stats


def _detect_test_task_status(output_lines: list[str]) -> str:
    for line in output_lines:
        if line.startswith("> Task :app:testDebugUnitTest"):
            if line.endswith("UP-TO-DATE"):
                return "UP-TO-DATE"
            if line.endswith("FROM-CACHE"):
                return "FROM-CACHE"
            if line.endswith("FAILED"):
                return "FAILED"
            if line.endswith("NO-SOURCE"):
                return "NO-SOURCE"
            return "EXECUTED"
    return "NOT_OBSERVED"


def _write_text_artifact_safely(
    path: str,
    content: str,
) -> tuple[bool, str | None]:
    try:
        with open(path, "w", encoding="utf-8", errors="replace") as f:
            f.write(content)
        return True, None
    except OSError as exc:
        return False, str(exc)


def _derive_failure_classification(
    gradle_exit_code: int,
    console_lines: list[str] | None,
    total_failures: int,
    total_errors: int,
    total_skipped: int,
    missing_classes: list[str],
    corrupt_xmls: list[str],
) -> dict[str, Any]:
    joined = "\n".join((console_lines or [])[-200:])
    if joined.strip() and (gradle_exit_code != 0 or total_failures > 0 or total_errors > 0):
        return classify_failure(joined, exit_code=gradle_exit_code)
    if total_failures > 0 or total_errors > 0:
        return classify_failure("There were failing tests.", exit_code=gradle_exit_code)
    if gradle_exit_code != 0:
        return classify_failure(joined or f"Process exited with code {gradle_exit_code}", exit_code=gradle_exit_code)
    if total_skipped > 0 or missing_classes or corrupt_xmls:
        return {
            "category": "UNKNOWN_OR_AMBIGUOUS_FAILURE",
            "origin": "INDETERMINATE",
            "app_defect": "INDETERMINATE",
            "reason": (
                "Gradle exited 0 but test verification was incomplete "
                f"(skipped={total_skipped}, missing_classes={len(missing_classes)}, corrupt_xmls={len(corrupt_xmls)})."
            ),
        }
    return classify_failure(joined or "Incomplete test execution", exit_code=gradle_exit_code)


def preserve_tier_reports(
    tier_name: str,
    expected_classes: list[str],
    gradle_exit_code: int,
    pre_stats: dict[str, tuple[int, int]],
    task_status: str = "EXECUTED",
    test_results_dir: str = DEFAULT_TEST_RESULTS_DIR,
    tiers_results_dir: str = DEFAULT_TIERS_RESULTS_DIR,
    html_report_dir: str = DEFAULT_HTML_REPORT_DIR,
    tiers_html_dir: str = DEFAULT_TIERS_HTML_DIR,
    elapsed_sec: float | None = None,
    console_lines: list[str] | None = None,
    failure_classification: dict[str, Any] | None = None,
    diagnostic_lines: list[str] | None = None,
    diagnostic_stream: TextIO | None = None,
) -> dict[str, Any]:
    """Safely validate and archive per-tier XML, HTML, and failed console diagnostics.

    Never modifies XML contents, never copies stale untouched reports from earlier runs
    as fresh results, explicitly detects and logs collisions before replacing prior
    passing evidence, and separates FAILED/INCOMPLETE evidence into `failed/<run_id>/`.
    """
    diag_out = diagnostic_stream or sys.stderr
    expected_names = {f"TEST-{c}.xml" for c in expected_classes}
    found_valid: list[tuple[str, str]] = []
    stale_skipped: list[str] = []
    corrupt_xmls: list[str] = []
    report_errors: list[str] = []

    total_tests = 0
    total_failures = 0
    total_errors = 0
    total_skipped = 0

    allow_up_to_date = gradle_exit_code == 0 and task_status in ("UP-TO-DATE", "FROM-CACHE")

    try:
        if os.path.isdir(test_results_dir):
            for fname in sorted(expected_names):
                src_path = os.path.join(test_results_dir, fname)
                if not os.path.isfile(src_path):
                    continue
                try:
                    st = os.stat(src_path)
                except OSError:
                    corrupt_xmls.append(fname)
                    continue

                prev = pre_stats.get(fname)
                was_modified_or_new = prev is None or prev != (st.st_mtime_ns, st.st_size)
                if not was_modified_or_new and not allow_up_to_date:
                    stale_skipped.append(fname)
                    continue

                try:
                    root = ET.parse(src_path).getroot()
                    t = int(root.attrib.get("tests", "0"))
                    f_cnt = int(root.attrib.get("failures", "0"))
                    e_cnt = int(root.attrib.get("errors", "0"))
                    s_cnt = int(root.attrib.get("skipped", "0"))
                except (ET.ParseError, ValueError, OSError):
                    corrupt_xmls.append(fname)
                    continue

                total_tests += t
                total_failures += f_cnt
                total_errors += e_cnt
                total_skipped += s_cnt
                found_valid.append((fname, src_path))
    except OSError as exc:
        report_errors.append(f"Report discovery error: {exc}")

    found_names = {fname for fname, _ in found_valid}
    missing_classes = sorted(expected_names - found_names)

    passed = (
        gradle_exit_code == 0
        and len(report_errors) == 0
        and len(missing_classes) == 0
        and len(corrupt_xmls) == 0
        and total_tests > 0
        and total_failures == 0
        and total_errors == 0
        and total_skipped == 0
    )

    if passed:
        tier_status = "PASSED"
    elif gradle_exit_code != 0 or total_failures > 0 or total_errors > 0 or len(report_errors) > 0:
        tier_status = "FAILED"
    else:
        tier_status = "INCOMPLETE"

    timestamp_utc = datetime.datetime.now(datetime.timezone.utc).strftime("%Y%m%dT%H%M%SZ")
    collision_messages: list[str] = []
    preserved_files: list[str] = []
    preserved_html_dir: str | None = None
    console_log_path: str | None = None
    console_log_rel: str | None = None
    console_log_error: str | None = None
    diagnostic_log_path: str | None = None
    manifest_error: str | None = None

    tier_root = os.path.join(tiers_results_dir, tier_name)

    if tier_status == "PASSED":
        try:
            os.makedirs(tier_root, exist_ok=True)
            existing_entries = sorted(
                fn for fn in os.listdir(tier_root)
                if fn != "failed" and os.path.isfile(os.path.join(tier_root, fn))
            )
            if existing_entries:
                collision_messages.append(
                    f"COLLISION_DETECTED: {tier_root} already contained {len(existing_entries)} prior file(s) "
                    f"({', '.join(existing_entries[:5])}{'...' if len(existing_entries) > 5 else ''}); "
                    "clearing prior archive entries before writing verified PASSED reports."
                )
                for fn in existing_entries:
                    os.remove(os.path.join(tier_root, fn))

            for fname, src_path in found_valid:
                dst_path = os.path.join(tier_root, fname)
                shutil.copy2(src_path, dst_path)
                preserved_files.append(dst_path)

            manifest: dict[str, Any] = {
                "tier": tier_name,
                "status": tier_status,
                "gradle_exit_code": gradle_exit_code,
                "task_status": task_status,
                "expected_classes_count": len(expected_classes),
                "preserved_xml_count": len(preserved_files),
                "tests": total_tests,
                "failures": total_failures,
                "errors": total_errors,
                "skipped": total_skipped,
                "timestamp_utc": timestamp_utc,
            }
            if elapsed_sec is not None:
                manifest["elapsed_sec"] = round(float(elapsed_sec), 2)

            with open(os.path.join(tier_root, "tier-status.json"), "w", encoding="utf-8") as mf:
                json.dump(manifest, mf, indent=2)

            # Optional HTML preservation (only on PASSED run when HTML exists)
            if os.path.isfile(os.path.join(html_report_dir, "index.html")):
                html_dest = os.path.join(tiers_html_dir, tier_name)
                if os.path.exists(html_dest):
                    collision_messages.append(
                        f"COLLISION_DETECTED: Replacing existing archived HTML report directory {html_dest}."
                    )
                    shutil.rmtree(html_dest)
                os.makedirs(os.path.dirname(html_dest), exist_ok=True)
                shutil.copytree(html_report_dir, html_dest)
                preserved_html_dir = html_dest

            archive_dir = tier_root
            return {
                "tier": tier_name,
                "status": tier_status,
                "gradle_exit_code": gradle_exit_code,
                "task_status": task_status,
                "timestamp_utc": timestamp_utc,
                "elapsed_sec": round(float(elapsed_sec), 2) if elapsed_sec is not None else None,
                "archive_dir": archive_dir,
                "preserved_files": preserved_files,
                "preserved_html_dir": preserved_html_dir,
                "missing_classes": missing_classes,
                "corrupt_xmls": corrupt_xmls,
                "stale_skipped": stale_skipped,
                "tests": total_tests,
                "failures": total_failures,
                "errors": total_errors,
                "skipped": total_skipped,
                "collisions": collision_messages,
                "failure_classification": None,
                "console_log_path": None,
                "console_log_error": None,
                "report_errors": report_errors,
            }
        except OSError as exc:
            # Passing archive copy failed mid-flight -> fall back to failed archive so logs are never lost!
            report_errors.append(f"Passing report archival failed: {exc}")
            tier_status = "FAILED"
            preserved_files = []
            preserved_html_dir = None

    # FAILED or INCOMPLETE path: never modifies prior passing archive files in `tier_root`
    computed_cls = failure_classification or _derive_failure_classification(
        gradle_exit_code=gradle_exit_code,
        console_lines=console_lines,
        total_failures=total_failures,
        total_errors=total_errors,
        total_skipped=total_skipped,
        missing_classes=missing_classes,
        corrupt_xmls=corrupt_xmls,
    )

    failed_base = os.path.join(tier_root, "failed")
    run_tag = f"{timestamp_utc}_{tier_status.lower()}"
    failed_dest = os.path.join(failed_base, run_tag)
    try:
        os.makedirs(failed_base, exist_ok=True)
        if os.path.exists(failed_dest):
            idx = 1
            while os.path.exists(f"{failed_dest}_{idx}"):
                idx += 1
            collision_messages.append(
                f"COLLISION_DETECTED: {failed_dest} already existed; preserving failed run at {failed_dest}_{idx} instead."
            )
            failed_dest = f"{failed_dest}_{idx}"
        os.makedirs(failed_dest, exist_ok=True)
    except OSError as exc:
        report_errors.append(f"Failed to create failure archive directory {failed_dest}: {exc}")
        print(
            f"ERROR: Could not create failure archive directory '{failed_dest}': {exc}",
            file=diag_out,
        )
        # Preserve diagnostics to stderr so evidence is not silently lost
        for line in (diagnostic_lines or []):
            print(f"DIAGNOSTIC_FALLBACK: {line}", file=diag_out)
        for line in (console_lines or [])[-25:]:
            print(f"CONSOLE_TAIL_FALLBACK: {line}", file=diag_out)
        return {
            "tier": tier_name,
            "status": tier_status,
            "gradle_exit_code": gradle_exit_code,
            "task_status": task_status,
            "timestamp_utc": timestamp_utc,
            "elapsed_sec": round(float(elapsed_sec), 2) if elapsed_sec is not None else None,
            "archive_dir": failed_dest,
            "preserved_files": preserved_files,
            "preserved_html_dir": None,
            "missing_classes": missing_classes,
            "corrupt_xmls": corrupt_xmls,
            "stale_skipped": stale_skipped,
            "tests": total_tests,
            "failures": total_failures,
            "errors": total_errors,
            "skipped": total_skipped,
            "collisions": collision_messages,
            "failure_classification": computed_cls,
            "console_log_path": None,
            "console_log_error": str(exc),
            "report_errors": report_errors,
        }

    for fname, src_path in found_valid:
        dst_path = os.path.join(failed_dest, fname)
        try:
            shutil.copy2(src_path, dst_path)
            preserved_files.append(dst_path)
        except OSError as exc:
            report_errors.append(f"Failed to copy XML '{fname}': {exc}")

    # Persist full console log as a separate artifact even if XML report preservation had errors
    if console_lines is not None:
        candidate_console = os.path.join(failed_dest, "console.log")
        raw_console = "\n".join(console_lines) + ("\n" if console_lines else "")
        ok, err = _write_text_artifact_safely(candidate_console, raw_console)
        if ok:
            console_log_path = candidate_console
            console_log_rel = "console.log"
        else:
            console_log_error = err
            print(
                f"WARNING: Failed to persist full console log at '{candidate_console}': {err}",
                file=diag_out,
            )

    # Persist final diagnostic output summary separately when provided
    diag_summary_list = list(diagnostic_lines or [])
    if not diag_summary_list:
        diag_summary_list = [
            f"tier={tier_name} status={tier_status} exit_code={gradle_exit_code} "
            f"task_status={task_status} timestamp_utc={timestamp_utc}"
            + (f" elapsed_sec={round(float(elapsed_sec), 2):.2f}" if elapsed_sec is not None else ""),
            f"failure_category={computed_cls.get('category')} origin={computed_cls.get('origin')} "
            f"app_defect={computed_cls.get('app_defect')}",
        ]
        if computed_cls.get("task"):
            diag_summary_list.append(f"failed_task={computed_cls['task']}")
        diag_summary_list.append(f"classification_reason={computed_cls.get('reason')}")
        if report_errors:
            diag_summary_list.append(f"report_errors={report_errors}")
    candidate_diag = os.path.join(failed_dest, "diagnostic-summary.txt")
    diag_ok, diag_err = _write_text_artifact_safely(
        candidate_diag,
        "\n".join(diag_summary_list) + "\n",
    )
    if diag_ok:
        diagnostic_log_path = candidate_diag
    else:
        report_errors.append(f"Failed to persist diagnostic summary '{candidate_diag}': {diag_err}")
        print(
            f"WARNING: Failed to persist diagnostic summary at '{candidate_diag}': {diag_err}",
            file=diag_out,
        )

    trailing_lines = list((console_lines or [])[-25:])
    fail_manifest: dict[str, Any] = {
        "tier": tier_name,
        "status": tier_status,
        "gradle_exit_code": gradle_exit_code,
        "task_status": task_status,
        "timestamp_utc": timestamp_utc,
        "elapsed_sec": round(float(elapsed_sec), 2) if elapsed_sec is not None else None,
        "expected_classes_count": len(expected_classes),
        "preserved_xml_count": len(preserved_files),
        "missing_classes": missing_classes,
        "corrupt_xmls": corrupt_xmls,
        "stale_skipped": stale_skipped,
        "tests": total_tests,
        "failures": total_failures,
        "errors": total_errors,
        "skipped": total_skipped,
        "failure_classification": computed_cls,
        "console_log": console_log_rel,
        "console_log_path": console_log_path,
        "console_log_persisted": console_log_path is not None,
        "console_log_error": console_log_error,
        "console_line_count": len(console_lines) if console_lines is not None else 0,
        "diagnostic_summary_file": "diagnostic-summary.txt" if diagnostic_log_path else None,
        "diagnostic_summary": diag_summary_list,
        "trailing_output": trailing_lines,
        "report_errors": report_errors,
    }
    try:
        with open(os.path.join(failed_dest, "RUN_FAILED.json"), "w", encoding="utf-8") as mf:
            json.dump(fail_manifest, mf, indent=2)
    except OSError as exc:
        manifest_error = str(exc)
        report_errors.append(f"Failed to write RUN_FAILED.json: {exc}")
        print(f"ERROR: Failed to write RUN_FAILED.json in '{failed_dest}': {exc}", file=diag_out)
        for line in trailing_lines:
            print(f"CONSOLE_TAIL_FALLBACK: {line}", file=diag_out)

    archive_dir = failed_dest
    return {
        "tier": tier_name,
        "status": tier_status,
        "gradle_exit_code": gradle_exit_code,
        "task_status": task_status,
        "timestamp_utc": timestamp_utc,
        "elapsed_sec": round(float(elapsed_sec), 2) if elapsed_sec is not None else None,
        "archive_dir": archive_dir,
        "preserved_files": preserved_files,
        "preserved_html_dir": preserved_html_dir,
        "missing_classes": missing_classes,
        "corrupt_xmls": corrupt_xmls,
        "stale_skipped": stale_skipped,
        "tests": total_tests,
        "failures": total_failures,
        "errors": total_errors,
        "skipped": total_skipped,
        "collisions": collision_messages,
        "failure_classification": computed_cls,
        "console_log_path": console_log_path,
        "console_log_error": console_log_error,
        "diagnostic_log_path": diagnostic_log_path,
        "manifest_error": manifest_error,
        "report_errors": report_errors,
    }


def _print_all_tiers_run_rejection() -> None:
    print(
        "ERROR: '--name all-tiers' cannot be combined with '--run'. "
        "'all-tiers' is a discovery/reporting operation only, not an executable test tier.",
        file=sys.stderr,
    )
    print(
        "Execute each supported test tier individually and serially using:",
        file=sys.stderr,
    )
    for supported in SUPPORTED_RUN_TIERS:
        print(f"  python3 scripts/build_guardrail.py tier --name {supported} --run", file=sys.stderr)


def cmd_tier(
    tier_name: str,
    run_tests: bool,
    lock_path: str = DEFAULT_LOCK_FILE,
    test_results_dir: str = DEFAULT_TEST_RESULTS_DIR,
    tiers_results_dir: str = DEFAULT_TIERS_RESULTS_DIR,
    html_report_dir: str = DEFAULT_HTML_REPORT_DIR,
    tiers_html_dir: str = DEFAULT_TIERS_HTML_DIR,
    run_snapshot: bool = True,
) -> int:
    if tier_name == "all-tiers":
        if run_tests:
            _print_all_tiers_run_rejection()
            return 2
        tiers = discover_test_tiers()
        for k, v in tiers.items():
            print(f"{k}: {len(v)} classes")
        return 0

    tiers = discover_test_tiers()
    classes = tiers.get(tier_name, [])
    if not classes:
        print(f"No test classes discovered for tier '{tier_name}'.", file=sys.stderr)
        return 1

    print(f"=== TEST TIER: {tier_name} ({len(classes)} classes) ===")
    for c in classes:
        print(f"  - {c}")

    if not run_tests:
        return 0

    lock = GuardrailLock(
        lock_path=lock_path,
        owner_info={
            "operation": "tier",
            "tier": tier_name,
        },
    )
    try:
        lock.acquire()
    except GuardrailLockError as exc:
        print(str(exc), file=sys.stderr)
        print(
            "NOTE: The exclusive guardrail lock protects guardrail-launched builds; raw './gradlew' or "
            "external AI Studio auto-builds are checked separately by preflight.",
            file=sys.stderr,
        )
        return 2

    try:
        if cmd_preflight() != 0:
            print(
                "Aborting tier execution because preflight detected an active/uncertain Gradle conflict.",
                file=sys.stderr,
            )
            return 2

        pre_stats = snapshot_xml_stats(test_results_dir)
        cmd = ["./gradlew", ":app:testDebugUnitTest", "--console=plain"]
        for c in classes:
            cmd.extend(["--tests", c])

        t0 = time.monotonic()
        last = t0
        events: list[tuple[float, float, str]] = []
        all_lines: list[str] = []
        proc: subprocess.Popen[str] | None = None
        rc = 1

        try:
            proc = subprocess.Popen(
                cmd,
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
                text=True,
                bufsize=1,
            )
            assert proc.stdout is not None
            for line in iter(proc.stdout.readline, ""):
                sys.stdout.write(line)
                sys.stdout.flush()
                now = time.monotonic()
                s = line.rstrip("\r\n")
                all_lines.append(s)
                if s.startswith("> Task ") or s.startswith("BUILD "):
                    events.append((now - t0, now - last, s))
                    last = now
            rc = proc.wait()
        except OSError as exc:
            err_line = f"Command launch error ({' '.join(cmd[:3])}): {exc}"
            print(err_line, file=sys.stderr)
            all_lines.append(err_line)
            rc = 127 if exc.errno == errno.ENOENT else 126
        except (KeyboardInterrupt, GuardrailInterruptedError) as exc:
            interrupted_msg = f"Guardrail execution interrupted ({type(exc).__name__}: {exc})."
            print(interrupted_msg, file=sys.stderr)
            all_lines.append(interrupted_msg)
            if proc is not None and proc.poll() is None:
                try:
                    proc.terminate()
                    proc.wait(timeout=5)
                except (OSError, subprocess.SubprocessError):
                    try:
                        proc.kill()
                        proc.wait(timeout=2)
                    except (OSError, subprocess.SubprocessError):
                        pass
            if isinstance(exc, GuardrailInterruptedError):
                rc = 128 + exc.signum
            else:
                rc = 130

        total = time.monotonic() - t0
        task_status = _detect_test_task_status(all_lines)

        diag_lines: list[str] = [
            f"=== TIER EXECUTION RESULT ({tier_name}) ===",
            f"EXIT_CODE={rc} TASK_STATUS={task_status} TOTAL_SEC={total:.2f}",
        ]
        print(f"\n{diag_lines[0]}")
        print(diag_lines[1])
        for t_el, dt, s in events:
            if not s.endswith("UP-TO-DATE") or "testDebugUnitTest" in s or "compile" in s.lower() or "packageDebugUnitTest" in s:
                ev_line = f"  @{t_el:6.2f}s (+{dt:5.2f}s) {s}"
                diag_lines.append(ev_line)
                print(ev_line)

        cls: dict[str, Any] | None = None
        if rc != 0:
            joined = "\n".join(all_lines[-200:])
            cls = classify_failure(joined, exit_code=rc)
            cls_line = f"Failure classification: {cls['category']} (App Defect?: {cls['app_defect']})"
            diag_lines.append(cls_line)
            print(cls_line)
            if cls.get("task"):
                task_line = f"Failed task: {cls['task']}"
                diag_lines.append(task_line)
                print(task_line)
            diag_lines.append(f"Classification reason: {cls['reason']}")
            for tail_line in all_lines[-25:]:
                formatted_tail = f"   {tail_line}"
                diag_lines.append(formatted_tail)
                print(formatted_tail)

        archive_res = preserve_tier_reports(
            tier_name=tier_name,
            expected_classes=classes,
            gradle_exit_code=rc,
            pre_stats=pre_stats,
            task_status=task_status,
            test_results_dir=test_results_dir,
            tiers_results_dir=tiers_results_dir,
            html_report_dir=html_report_dir,
            tiers_html_dir=tiers_html_dir,
            elapsed_sec=total,
            console_lines=all_lines,
            failure_classification=cls,
            diagnostic_lines=diag_lines,
        )
        print(
            f"TIER_VERDICT={archive_res['status']} ARCHIVE_DIR={archive_res['archive_dir']} "
            f"XMLS={len(archive_res['preserved_files'])}/{len(classes)} "
            f"TESTS={archive_res['tests']} FAIL={archive_res['failures']} "
            f"ERR={archive_res['errors']} SKIP={archive_res['skipped']}"
        )
        for msg in archive_res["collisions"]:
            print(f"  {msg}")
        if archive_res["missing_classes"]:
            print(f"  Missing expected XMLs ({len(archive_res['missing_classes'])}): {archive_res['missing_classes'][:5]}")
        if archive_res["stale_skipped"]:
            print(f"  Stale pre-run XMLs excluded ({len(archive_res['stale_skipped'])}): {archive_res['stale_skipped'][:5]}")
        if archive_res["preserved_html_dir"]:
            print(f"  HTML archive preserved: {archive_res['preserved_html_dir']}")
        if archive_res.get("console_log_path"):
            print(f"  Failed console log preserved: {archive_res['console_log_path']}")
        elif archive_res.get("console_log_error"):
            print(f"  WARNING: Failed console log not persisted: {archive_res['console_log_error']}", file=sys.stderr)

        if run_snapshot:
            cmd_snapshot()
        return 0 if archive_res["status"] == "PASSED" else (rc if rc != 0 else 1)
    finally:
        lock.release()


def main() -> int:
    parser = argparse.ArgumentParser(description="Ranger Saga Phase 2A/2B/2C-1/2E-1 build workflow guardrail helper")
    sub = parser.add_subparsers(dest="cmd", required=True)

    sub.add_parser("preflight", help="Check active Gradle/Java processes and memory before running builds")

    cls_p = sub.add_parser("classify", help="Classify a build, test, or infrastructure failure")
    cls_p.add_argument("--text", type=str, default=None, help="Error text snippet")
    cls_p.add_argument("--file", type=str, default=None, help="Path to error log file")
    cls_p.add_argument("--exit-code", type=int, default=None, help="Process exit code")

    sub.add_parser("snapshot", help="Summarize current memory, APK size, and JUnit XML timings")

    tier_p = sub.add_parser("tier", help="Discover or execute individual verification tiers under exclusive guardrail lock")
    tier_p.add_argument(
        "--name",
        choices=["pure-jvm", "robolectric-standard", "robolectric-compose", "robolectric-native", "all-tiers"],
        required=True,
    )
    tier_p.add_argument("--run", action="store_true", help="Execute an individual tier serially under lock + preflight")

    args = parser.parse_args()
    if args.cmd == "preflight":
        return cmd_preflight()
    if args.cmd == "classify":
        return cmd_classify(args.text, args.file, args.exit_code)
    if args.cmd == "snapshot":
        return cmd_snapshot()
    if args.cmd == "tier":
        return cmd_tier(args.name, args.run)
    return 1


if __name__ == "__main__":
    sys.exit(main())
