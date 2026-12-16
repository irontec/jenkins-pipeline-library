#!/usr/bin/env groovy

/**
 * Reports the current stage to GitHub as a successful check run
 *
 * See githubCheck for what the check carries and what it needs.
 *
 * @param title String title of the check (default: "Passed")
 *
 * @example
 * post {
 *     success { githubCheckPassed() }
 * }
 */
def call(String title = 'Passed') {
    githubCheck.passed(title)
}
