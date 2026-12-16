#!/usr/bin/env groovy

import org.pipeline.Stack

/**
 * Whether the pull request sits on another branch of a stack
 *
 * True when it targets a branch other than the bases. Read from
 * CHANGE_TARGET alone, with no call to GitHub. Commit-based checks such as
 * hasCommitTag() count from the target, so on such a pull request they
 * leave out the commits of the pull requests beneath it.
 *
 * @param bases List<String> branches a pull request merges into
 *              (default: main, prod)
 * @return Boolean, false on a build that is not a pull request
 *
 * @example
 * if (isStackedAbove()) {
 *     echo "stacked on ${env.CHANGE_TARGET}"
 * }
 */
def call(List<String> bases = Stack.DEFAULT_BASES) {
    return env.CHANGE_ID ? Stack.isStackedAbove(env.CHANGE_TARGET, bases) : false
}
