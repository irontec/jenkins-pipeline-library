#!/usr/bin/env groovy

import org.pipeline.Checks

/**
 * State and publication behind githubCheckStart(), githubCheckPassed(),
 * githubCheckFailed() and githubCheckCancelled(), which report the current
 * stage as a GitHub check run (github-checks plugin). Call those: a
 * declarative pipeline refuses githubCheck.start() outside a script block.
 *
 * Unlike a commit status, a check run has a grey state, so a build cancelled
 * by a newer one (disableConcurrentBuilds(abortPrevious: true), which ends it
 * as NOT_BUILT) leaves its unfinished stages grey instead of red. Its details
 * carry how long the stage took, links to the build and, when the stage runs
 * its commands through checkedSh(), one row per command and the tail of the
 * output of a stage that failed.
 *
 * The check is named "${GITHUB_CONTEXT_PREFIX}-${STAGE_NAME}", as
 * notifySuccessGithub() names its status. The GitHub App the multibranch
 * source signs in with needs the "Checks: read and write" permission: without
 * it every publication fails with a 403 that the plugin only logs, and the
 * build stays green with no checks.
 *
 * @example
 * stage('tests') {
 *     steps {
 *         githubCheckStart()
 *         checkedSh 'make lint'
 *         checkedSh 'make test'
 *     }
 *     post {
 *         success  { githubCheckPassed() }
 *         failure  { githubCheckFailed() }
 *         aborted  { githubCheckCancelled() }
 *         notBuilt { githubCheckCancelled() }
 *     }
 * }
 */

def start() {
    env.setProperty(Checks.envKey("STARTED", env.STAGE_NAME), System.currentTimeMillis().toString())
    env.setProperty(Checks.envKey("STEPS", env.STAGE_NAME), "")
    publishChecks name: Checks.checkName(env), status: 'IN_PROGRESS', title: 'Running',
        summary: "Running in ${Checks.buildLinks(env.BUILD_NUMBER, env.BUILD_URL)}"
}

def passed(String title = 'Passed') {
    publishChecks name: Checks.checkName(env), conclusion: 'SUCCESS', title: title,
        summary: summary('Passed')
}

def failed() {
    publishChecks name: Checks.checkName(env), conclusion: 'FAILURE',
        title: Checks.failedTitle(steps()),
        summary: summary('Failed'),
        text: Checks.logTailText(logTail())
}

def cancelled() {
    // github-checks sends CANCELED to GitHub as failure (red); NEUTRAL is the grey one.
    publishChecks name: Checks.checkName(env), conclusion: 'NEUTRAL', title: 'Cancelled',
        summary: summary("Cancelled (build ${currentBuild.currentResult})")
}

/** Called by checkedSh() after each command. */
def record(String command, int status, long millis) {
    String key = Checks.envKey("STEPS", env.STAGE_NAME)
    env.setProperty(key, Checks.appendStep(env.getProperty(key) as String, command, status, millis))
}

/** Where checkedSh() copies the current stage's output. */
String logFile() {
    return "${env.WORKSPACE_TMP}/github-checks/${Checks.logFileName(env.STAGE_NAME)}".toString()
}

private List steps() {
    return Checks.decodeSteps((env.getProperty(Checks.envKey("STEPS", env.STAGE_NAME)) as String))
}

private String summary(String outcome) {
    String startedValue = (env.getProperty(Checks.envKey("STARTED", env.STAGE_NAME)) as String)
    Long started = startedValue ? startedValue as Long : null
    Long elapsed = started != null ? System.currentTimeMillis() - started : null
    return Checks.summary(outcome, elapsed, steps(), env.BUILD_NUMBER, env.BUILD_URL)
}

private String logTail() {
    return sh(returnStdout: true, script: """#!/bin/bash
tail -n ${Checks.LOG_TAIL_LINES} ${Checks.shellQuote(logFile())} 2>/dev/null \\
    | sed -e 's/\\x1b\\[[0-9;]*[A-Za-z]//g' | cut -c1-${Checks.LOG_LINE_MAX_CHARS}
""")
}
