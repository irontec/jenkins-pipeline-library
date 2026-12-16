#!/usr/bin/env groovy

import org.pipeline.Checks

/**
 * Runs one command of a stage and records it for its GitHub check run
 *
 * The command runs under bash with pipefail; its exit status and duration go
 * to the check's summary, and its output is copied to WORKSPACE_TMP, outside
 * the workspace, so a gate that checks for a clean tree never sees it. The
 * check of a stage that fails carries the tail of that copy.
 *
 * Never run a command under withCredentials through checkedSh: Jenkins masks
 * secrets in the console, not in the copy, which githubCheckFailed() sends
 * to GitHub.
 *
 * @param command the shell command, as it would be given to sh
 *
 * @example
 * steps {
 *     githubCheckStart()
 *     checkedSh 'ci/scripts/build.sh'
 *     checkedSh 'ci/scripts/test.sh'
 * }
 */
def call(String command) {
    String log = githubCheck.logFile()
    long started = System.currentTimeMillis()
    int status = sh(returnStatus: true, script: """#!/bin/bash
set -o pipefail
mkdir -p "\$(dirname ${Checks.shellQuote(log)})"
${command} 2>&1 | tee -a ${Checks.shellQuote(log)}
""")
    githubCheck.record(command, status, System.currentTimeMillis() - started)
    if (status != 0) {
        error("${command} exited with status ${status}")
    }
}
