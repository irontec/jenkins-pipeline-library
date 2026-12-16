#!/usr/bin/env groovy

import org.pipeline.Stack

/**
 * Whether the pull request carries a label that forces the test suites
 *
 * True for ci-force-tests and for any ci-force-tests-<suite>. False on a
 * build that is not a pull request.
 *
 * @return Boolean
 *
 * @example
 * when {
 *     not { expression { hasForceTestsLabel() } }
 * }
 */
def call() {
    return env.CHANGE_ID ? Stack.hasForceTestsLabel(pullRequest.labels) : false
}
