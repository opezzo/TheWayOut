# Ranger Saga — Build & Verification Workflow Guardrails (Phase 2A–2E-1)

This document defines the mandatory build, test, diagnostic capture, and failure-classification workflow for **Ranger Saga** inside Google AI Studio's `12 GiB` / `0-swap` container environment.

---

## 1. Gradle Execution Serialization & Guardrail Locking Rules

To prevent Gradle cache/configuration-cache lock deadlocks, `899.88s` RPC timeouts, and out-of-memory thrashing inside a `0-swap` container:

1. **Never execute `compile_applet` and `./gradlew` concurrently.**  
   Both invoke Gradle against `/app/applet` and `/opt/gradle/.gradle`. They must never appear in the same parallel tool batch or overlap in time.
2. **Never launch a second Gradle operation while any Gradle/Java build or test process is actively building.**  
   Run `python3 scripts/build_guardrail.py preflight` before starting any compilation or test command.
3. **Exclusive OS-level guardrail lock (`GuardrailLock`):**  
   `python3 scripts/build_guardrail.py tier --name <tier> --run` acquires a non-blocking exclusive POSIX `fcntl.flock(LOCK_EX | LOCK_NB)` lock (`/tmp/ranger_saga_build_guardrail.lock`) **before** running its final `preflight` check and holds it continuously through Gradle execution and report archival.
   - Prevents check-then-act races between concurrent guardrail invocations: any second contender fails fast (`exit 2`, `LOCK_CONFLICT`) with the active holder's PID, tier, and acquisition timestamp without running Gradle.
   - Bound to a non-inheritable (`O_CLOEXEC`) open file descriptor (and never unlinked on release), so the kernel releases it automatically on normal completion, exceptions, `SIGINT`/`SIGTERM`, crashes, or `SIGKILL` with no permanent stale-lock deadlock.
   - **Lock scope & limitations:** `GuardrailLock` coordinates builds launched **through `scripts/build_guardrail.py`** only. It does **not** lock external AI Studio `compile_applet` / platform auto-builds, raw `./gradlew` commands run outside the guardrail, or external CI pipelines. Because those external operations can still run independently, `preflight` process and daemon-log inspection remains mandatory.
4. **Tier discovery vs. execution (`all-tiers`):**  
   - `python3 scripts/build_guardrail.py tier --name all-tiers` is a **discovery and reporting operation only** (prints class counts per tier without launching Gradle).
   - Combining `--name all-tiers --run` is **rejected with exit code `2`**, launches no `preflight` or Gradle process, never reports success, and prints the four supported individual tier commands (`pure-jvm`, `robolectric-standard`, `robolectric-compose`, `robolectric-native`).
5. **Wait for each operation to finish and capture its full result before starting the next step.**
6. **Do NOT use `--rerun-tasks`** unless an explicit cache-corruption diagnostic justifies forcing full recompilation of project sources and resources.
7. **Do NOT blindly retry failed or interrupted commands.** Classify the failure first using Section 3. After an interrupted/killed run, kernel `flock` release clears the guardrail lock; re-run `python3 scripts/build_guardrail.py preflight` to confirm no lingering Gradle workers or Kotlin compilers remain before resuming.

---

## 2. Standard 7-Step Build & Verification Sequence

Every code change or verification cycle must follow this sequential pipeline:

1. **Inspect available build state:** Check modified files, existing build/APK state, and available RAM (`free -m`).
2. **Confirm no conflicting build operation is running:** Verify via `python3 scripts/build_guardrail.py preflight` that no active `GradleDaemon` build, Kotlin compiler, or test worker is busy (`BUSY`).
3. **Execute the required compilation:** Run `compile_applet` (or a single scoped `./gradlew :app:compileDebugKotlin --console=plain` if `compile_applet` is not used) **alone**.
4. **Capture the actual result:** Record build status, elapsed duration, failed task (if any), exit code, and post-build memory (`free -m`).
5. **Execute targeted tests where appropriate:** After compilation completes, confirm idle preflight state and run either a scoped test (`--tests <FullyQualifiedClassOrMethod> --console=plain`) or a single guardrail tier serially (`python3 scripts/build_guardrail.py tier --name <pure-jvm|robolectric-standard|robolectric-compose|robolectric-native> --run`). Never invoke `--name all-tiers --run` or run tiers concurrently.
6. **Run broader verification when required:** Schedule multiple serial tier runs only after targeted checks pass and container RAM headroom is healthy, verifying `preflight` and monitoring duration against the 900s RPC ceiling.
7. **Report incomplete verification honestly:** If verification fails or cannot complete due to RPC timeouts, container FS stalls, or memory limits, explicitly state what ran, what passed/failed, and what remains unverified. Never claim verification succeeded without observed output.

---

## 3. Canonical Failure Classification Matrix

Every failure must be assigned to one of these **9 categories** (`scripts/build_guardrail.py classify`) before taking action. **Never classify an AI Studio infrastructure/RPC timeout as an application code defect, and never misclassify generic Gradle task failures as `COMMAND_EXECUTION_FAILURE`.**

| Category | Origin | Signature Patterns | Required Response |
| :--- | :--- | :--- | :--- |
| **1. Kotlin Compilation Failure** | Application / Test Code | `e: file:///...`, `Unresolved reference`, `compileDebugKotlin FAILED`, `compileDebugUnitTestKotlin FAILED` | Fix the reported Kotlin symbol, import, or type error; re-run serialized compile. |
| **2. Gradle Configuration Failure** | Build Config / Dependencies | `A problem occurred configuring project`, `Could not resolve all files`, plugin/DSL script errors | Inspect Gradle file and version catalog; fix build script or dependency resolution. |
| **3. Gradle Task Execution Failure** | Gradle Task / Env | `Execution failed for task '...'`, `> Task :... FAILED`, `Build failed with an exception` (distinguishes external network outages vs indeterminate task causes) | Inspect `* What went wrong:` task output; do not treat as a harness issue or blindly assume app-source defect without task context. |
| **4. Test Assertion Failure** | Application / Test Code | `AssertionError`, `ComparisonFailure`, `There were failing tests`, `> Task :app:testDebugUnitTest FAILED` | Inspect XML report (`app/build/test-results/testDebugUnitTest/` or tier `failed/` archive) and `console.log`, diagnose test vs. implementation bug. |
| **5. Filesystem Read / Sync Failure** | AI Studio Infra / IO | `Reading file timed out`, `context deadline exceeded` (FS/read), `No space left on device`, `Read-only file system`, `Stale file handle` | Record failure; do not assume file is missing; avoid parallel I/O; pause for FS recovery. |
| **6. Command Execution Failure** | Command Harness / Shell | `command not found`, `permission denied`, Python/script tracebacks, `Unrecognized option`, Gradle lock contention, `LOCK_CONFLICT` | Check stderr, working directory, and concurrent processes (`preflight`); do not blindly retry. |
| **7. AI Studio RPC & Infrastructure Timeout** | AI Studio Infra | `RPC::DEADLINE_EXCEEDED`, `Remote server deadline (...s) expired`, `[INTERNAL] Timed out waiting for applet file system condition to be met.` | Classify as **Infrastructure / Not an App Defect**. Check for lingering parallel Gradle/I/O pressure and report honestly. |
| **8. Resource Exhaustion / Suspected OOM** | Container / JVM Limits | `OutOfMemoryError`, `GC overhead limit exceeded`, `Expiring Daemon because JVM heap space is exhausted`, daemon disappearance, exit `137` (`SIGKILL`) | Do not stack parallel builds or `--rerun-tasks`; record `free -m` and daemon RSS; scope future test runs tightly. |
| **9. Unknown or Ambiguous Failure** | Indeterminate | Unrecognized non-zero failure snippets lacking compile, task, test, harness, or infra markers | Inspect full captured `console.log` before classifying or retrying; never treat as healthy. |

Use `python3 scripts/build_guardrail.py classify --text "<error_text>"` (or `--file <log_path>`) to classify captured errors consistently.

---

## 4. Minimal-Overhead Diagnostic Preservation

Capture concise metrics **without** enabling verbose `--debug` or `--stacktrace` flags by default (which bloat `/opt/gradle/.gradle/daemon/` logs and tmpfs memory):

- **Always use `--console=plain`** for `./gradlew` invocations in `run_command` to avoid ANSI progress-bar spam.
- **Preflight process & daemon-log checks (`scripts/build_guardrail.py preflight`):** Inspects active Gradle workers (`worker.org.gradle`), CLI wrappers, Kotlin compilers, live `GradleDaemon` PIDs, and a bounded (`8 MiB`) reverse scan of the daemon log so warning-heavy builds cannot hide active execution markers; fails safe (`UNCERTAIN_FAIL_SAFE`) when process or log inspection is incomplete or ambiguous, while ignoring unrelated Java processes.
- **Per-tier report archival & failed console/diagnostic capture (`scripts/build_guardrail.py tier --name <tier> --run`):**
  - Streams live combined stdout/stderr directly to the console (`tee`) while capturing the full line log in memory for deterministic classification and archival.
  - Because Gradle overwrites `app/build/test-results/testDebugUnitTest/` per invocation, `build_guardrail.py` validates exit codes, task status, skipped/failure counts, XML parseability, and expected class completeness before archiving verified `PASSED` XMLs (plus HTML when present) into `app/build/test-results/tiers/<tier>/` and `app/build/reports/tests/tiers/<tier>/` with `tier-status.json` (`elapsed_sec` included) and explicit `COLLISION_DETECTED` logging when replacing prior passing evidence.
  - `FAILED` and `INCOMPLETE` runs never mark a tier as passed and never overwrite or remove prior passing XML/HTML/`tier-status.json` archives. Instead, they create `app/build/test-results/tiers/<tier>/failed/<timestamp>_<status>/` containing:
    - `console.log`: full captured Gradle stdout/stderr output (written even if XML copy/discovery fails).
    - `diagnostic-summary.txt`: wall-clock elapsed time, exit code, task status, task milestones, and failure classification summary.
    - `RUN_FAILED.json`: structured failure manifest recording `tier`, `status`, `gradle_exit_code`, `task_status`, `timestamp_utc`, `elapsed_sec`, `failure_classification`, `console_log`, `console_log_persisted`, `console_log_error`, `trailing_output`, and `report_errors`.
    - Any fresh XML reports produced before/during the failure (stale untouched pre-run XMLs are excluded).
  - If persisting `console.log` itself fails due to disk/I/O errors, a secondary warning is printed to `stderr`, `console_log_error` is recorded in `RUN_FAILED.json`, and `trailing_output` (or `stderr` fallback if manifest creation fails) is still preserved.
- **Record on every build/test run:**
  1. Command / operation (`compile_applet`, exact tier, or `./gradlew` task + `--tests` filter)
  2. Wall-clock duration (`seconds`)
  3. Exit code / status (`PASSED`, `FAILED`, or `INCOMPLETE`)
  4. Failed Gradle task name + failure classification (if failed)
  5. Test counts & XML duration (`python3 scripts/build_guardrail.py snapshot`)
  6. Pre/post container memory snapshot (`MemAvailable` and `GradleDaemon` RSS via `free -m` / `ps`)

---

## 5. Existing Safeguards Preserved

- `.github/workflows/build-apk.yml`: CI pipeline (`compileDebugKotlin` -> `testDebugUnitTest` -> upload test XML/HTML -> `assembleDebug`, `--no-daemon --console=plain`, `debug.keystore` & Firebase SHA-1 checks) remains untouched.
- `app/build.gradle.kts`, `gradle.properties`, application source, test suites, manifests, and `res/drawable-nodpi/` assets remain untouched during guardrail hardening (`scripts/build_guardrail.py`, `scripts/test_build_guardrail.py`, and `BUILD_WORKFLOW_GUARDRAILS.md` only).

