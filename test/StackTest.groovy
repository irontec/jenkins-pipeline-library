// Exercises org.pipeline.Stack outside Jenkins. Run from the repository root:
//
//     groovy -cp src:test/stubs test/StackTest.groovy
//
// or, without a local Groovy:
//
//     docker run --rm -v "$PWD:/w" -w /w groovy:4-jdk17 groovy -cp src:test/stubs test/StackTest.groovy

import org.pipeline.Stack

int fails = 0
def check = { String name, actual, expected ->
    if (actual != expected) {
        println "FAIL ${name}\n  got  ${actual}\n  want ${expected}"
        fails++
    } else {
        println "ok   ${name}"
    }
}

// --- isForceTestsLabel, hasForceTestsLabel ------------------------------------

check('the plain force label', Stack.isForceTestsLabel('ci-force-tests'), true)
check('a suite force label', Stack.isForceTestsLabel('ci-force-tests-webphone'), true)
check('a label that only shares the prefix', Stack.isForceTestsLabel('ci-force-testsuite'), false)
check('another label', Stack.isForceTestsLabel('preview'), false)
check('no label', Stack.isForceTestsLabel(null), false)

check('labels with a force label', Stack.hasForceTestsLabel(['preview', 'ci-force-tests-helm']), true)
check('labels without one', Stack.hasForceTestsLabel(['preview', 'wip']), false)
check('no labels', Stack.hasForceTestsLabel([]), false)
check('labels from null', Stack.hasForceTestsLabel(null), false)
check('labels as a set', Stack.hasForceTestsLabel(['ci-force-tests'] as Set), true)

// --- isStackedAbove ----------------------------------------------------------

check('target main', Stack.isStackedAbove('main'), false)
check('target prod', Stack.isStackedAbove('prod'), false)
check('target another pull request', Stack.isStackedAbove('DEITU-1714-checks'), true)
check('no target, not a pull request', Stack.isStackedAbove(null), false)
check('bases given', Stack.isStackedAbove('master', ['master']), false)
check('main outside the bases given', Stack.isStackedAbove('main', ['master']), true)

// --- deferredTitle -----------------------------------------------------------

check('one pull request stacked on top', Stack.deferredTitle([432]), 'Tests deferred to #432')
check('several stacked on top', Stack.deferredTitle([12, 14]), 'Tests deferred to #12, #14')

if (fails) {
    println "\n${fails} failing"
    System.exit(1)
}
println '\nall passed'
