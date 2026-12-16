#!/usr/bin/env groovy

/**
 * Reports the current stage to GitHub as a failed check run
 *
 * The title names the command that failed and the details carry the tail
 * of the stage output checkedSh copied. See githubCheck.
 *
 * @example
 * post {
 *     failure { githubCheckFailed() }
 * }
 */
def call() {
    githubCheck.failed()
}
