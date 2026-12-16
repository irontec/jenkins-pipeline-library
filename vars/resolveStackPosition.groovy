#!/usr/bin/env groovy

import org.pipeline.Stack

/**
 * Decides where the test suites of a stacked pull request run
 *
 * A stack merges in one action and the base branch receives the top's
 * tree, so the suites run on the top only. Sets two env flags for the
 * suites' when conditions:
 *
 * - STACKED_ABOVE = 'true' when the pull request sits on another branch
 *   (isStackedAbove()). Its commit tags leave out the pull requests beneath
 *   it, so a pipeline gating suites on commit tags runs them all there and
 *   lets its hash cache decide.
 * - STACK_SKIP_TESTS = 'true' when another open pull request is stacked on
 *   this one (stackedPullRequests()). Posts the check "Tests deferred to #N"
 *   for the current stage. Never set when hasForceTestsLabel(), nor when
 *   GitHub cannot be asked: the suites run then.
 *
 * Does nothing on a build that is not a pull request.
 *
 * @param args.bases List<String> branches a pull request merges into
 *                   (default: main, prod)
 *
 * @example
 * stage('stack') {
 *     when { expression { env.CHANGE_ID } }
 *     steps { resolveStackPosition() }
 * }
 */
def call(Map args = [:]) {
    if (!env.CHANGE_ID) {
        return
    }

    if (isStackedAbove(args.bases ?: Stack.DEFAULT_BASES)) {
        env.STACKED_ABOVE = 'true'
        echo "This pull request sits on ${env.CHANGE_TARGET}: its commit tags leave out the pull requests beneath it"
    }

    if (hasForceTestsLabel()) {
        echo 'A ci-force-tests label is set: the suites run whatever the stack'
        return
    }

    def children = []
    try {
        children = stackedPullRequests()
    } catch (Exception e) {
        echo "Could not list the pull requests stacked on this one, running the suites: ${e.message}"
        return
    }

    if (!children) {
        echo 'No pull request is stacked on this one'
        return
    }

    env.STACK_SKIP_TESTS = 'true'
    def title = Stack.deferredTitle(children)
    echo "${title}: the top of the stack runs the suites"
    githubCheckPassed(title)
}
