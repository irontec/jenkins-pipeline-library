#!/usr/bin/env groovy

/**
 * Reports the current stage to GitHub as a check run in progress
 *
 * See githubCheck for what the check carries and what it needs.
 *
 * @example
 * steps {
 *     githubCheckStart()
 *     checkedSh 'make test'
 * }
 */
def call() {
    githubCheck.start()
}
