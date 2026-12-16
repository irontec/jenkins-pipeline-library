#!/usr/bin/env groovy

/**
 * Reports the current stage to GitHub as a cancelled (grey) check run
 *
 * Wire it to both post conditions a cancelled build runs: notBuilt, when
 * disableConcurrentBuilds(abortPrevious: true) cancels it for a newer
 * build, and aborted, for a timeout or a manual abort. See githubCheck.
 *
 * @example
 * post {
 *     aborted  { githubCheckCancelled() }
 *     notBuilt { githubCheckCancelled() }
 * }
 */
def call() {
    githubCheck.cancelled()
}
