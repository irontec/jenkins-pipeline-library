package org.pipeline

/**
 * The decisions behind a stack of pull requests: no Jenkins step runs here,
 * so they can be exercised outside Jenkins (test/StackTest.groovy).
 */
class Stack implements Serializable {

    static final List<String> DEFAULT_BASES = ['main', 'prod']
    static final String FORCE_TESTS_LABEL = 'ci-force-tests'

    /**
     * Whether a label forces the test suites: ci-force-tests itself or any
     * ci-force-tests-<suite>.
     */
    static boolean isForceTestsLabel(String label) {
        return label == FORCE_TESTS_LABEL || label?.startsWith("${FORCE_TESTS_LABEL}-")
    }

    static boolean hasForceTestsLabel(Iterable labels) {
        for (def label in (labels ?: [])) {
            if (isForceTestsLabel(label as String)) {
                return true
            }
        }
        return false
    }

    /**
     * Whether a pull request targets a branch other than the bases, which
     * means it sits on another branch of a stack. Its commits, counted from
     * its target, leave out those of the pull requests beneath it.
     */
    static boolean isStackedAbove(String changeTarget, List<String> bases = DEFAULT_BASES) {
        return changeTarget ? !(changeTarget in bases) : false
    }

    /**
     * The title of the check a pull request posts when it leaves its suites
     * to the ones stacked on it: "Tests deferred to #12, #14".
     */
    static String deferredTitle(List children) {
        return "Tests deferred to #${children.join(', #')}".toString()
    }
}
