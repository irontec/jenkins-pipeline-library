// Exercises org.pipeline.Checks outside Jenkins. Run from the repository root:
//
//     groovy -cp src:test/stubs test/ChecksTest.groovy
//
// or, without a local Groovy:
//
//     docker run --rm -v "$PWD:/w" -w /w groovy:4-jdk17 groovy -cp src:test/stubs test/ChecksTest.groovy

import org.pipeline.Checks

int fails = 0
def check = { String name, actual, expected ->
    if (actual != expected) {
        println "FAIL ${name}\n  got  ${actual}\n  want ${expected}"
        fails++
    } else {
        println "ok   ${name}"
    }
}

// --- checkName -------------------------------------------------------------

check('check name with prefix',
    Checks.checkName([GITHUB_CONTEXT_PREFIX: 'nixon-testing', STAGE_NAME: 'backend-tests']),
    'nixon-testing-backend-tests')
check('check name without prefix',
    Checks.checkName([STAGE_NAME: 'lint']),
    'ci-lint')

// --- logFileName -----------------------------------------------------------

check('plain stage name', Checks.logFileName('backend-tests'), 'backend-tests.log')
check('stage name a shell or path could misread',
    Checks.logFileName("it's a/b stage"), 'it_s_a_b_stage.log')

// --- envKey, appendStep, decodeSteps -----------------------------------------

check('env key of a stage', Checks.envKey('STEPS', 'backend-tests'), 'GITHUB_CHECK_STEPS_BACKEND_TESTS')
check('no steps decode to an empty list', Checks.decodeSteps(''), [])
check('no steps decode from null', Checks.decodeSteps(null), [])

String encoded = Checks.appendStep(null, 'make build', 0, 3_000L)
encoded = Checks.appendStep(encoded, "make test\t--verbose\nlater", 2, 21_000L)
check('steps round-trip', Checks.decodeSteps(encoded), [
    [status: 0, millis: 3_000L, command: 'make build'],
    [status: 2, millis: 21_000L, command: 'make test --verbose later'],
])

// --- formatDuration --------------------------------------------------------

check('under a second rounds', Checks.formatDuration(400L), '0 s')
check('seconds', Checks.formatDuration(41_499L), '41 s')
check('a minute exactly', Checks.formatDuration(60_000L), '1 min 0 s')
check('minutes and seconds', Checks.formatDuration(219_400L), '3 min 39 s')

// --- summary ---------------------------------------------------------------

String url = 'https://jenkins.example/job/x/5/'
check('summary without steps or start',
    Checks.summary('Passed', null, [], '5', url),
    "**Passed** · build [#5](${url}) · [console](${url}console)")
check('summary with steps',
    Checks.summary('Failed', 36_000L, [
        [command: 'make build', status: 0, millis: 3_000L],
        [command: 'make test', status: 2, millis: 21_000L],
    ], '5', url),
    """**Failed** in 36 s · build [#5](${url}) · [console](${url}console)

| Command | Result | Duration |
|---|---|---|
| `make build` | ✅ passed | 3 s |
| `make test` | ❌ exit 2 | 21 s |""")

// --- failedTitle -----------------------------------------------------------

check('title names the failed command',
    Checks.failedTitle([[command: 'a', status: 0], [command: 'b', status: 1]]), 'Failed: b')
check('title without recorded steps', Checks.failedTitle([]), 'Failed')

// --- logTailText -----------------------------------------------------------

check('empty tail gives no text', Checks.logTailText('  \n'), '')
check('tail is fenced',
    Checks.logTailText('--- FAIL: TestX\nFAIL\n'),
    "Last lines of the output:\n\n````text\n--- FAIL: TestX\nFAIL\n````")

// --- shellQuote ------------------------------------------------------------

check('plain value', Checks.shellQuote('/tmp/a b.log'), "'/tmp/a b.log'")
check('value with a single quote', Checks.shellQuote("it's"), "'it'\"'\"'s'")

if (fails) {
    println "\n${fails} failing"
    System.exit(1)
}
println '\nall passed'
