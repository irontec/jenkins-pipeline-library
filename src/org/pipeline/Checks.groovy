package org.pipeline

/**
 * The text of the GitHub check runs githubCheck publishes: no Jenkins step
 * runs here, so it can be exercised outside Jenkins (test/ChecksTest.groovy).
 */
class Checks implements Serializable {

    static final int LOG_TAIL_LINES = 120
    static final int LOG_LINE_MAX_CHARS = 400

    static String checkName(def env) {
        String prefix = env.GITHUB_CONTEXT_PREFIX ?: 'ci'
        return "${prefix}-${env.STAGE_NAME}".toString()
    }

    /**
     * A file name for the stage's output copy: the stage name with every
     * character a shell or a path could misread replaced by an underscore.
     */
    static String logFileName(String stageName) {
        return (stageName ?: 'stage').replaceAll(/[^A-Za-z0-9_.-]/, '_') + '.log'
    }

    static String formatDuration(long millis) {
        long seconds = Math.round(millis / 1000.0d)
        if (seconds < 60) {
            return "${seconds} s".toString()
        }
        return "${seconds.intdiv(60)} min ${seconds % 60} s".toString()
    }

    static String buildLinks(String buildNumber, String buildUrl) {
        return "build [#${buildNumber}](${buildUrl}) · [console](${buildUrl}console)".toString()
    }

    /**
     * The check's summary: the outcome, how long the stage took when it is
     * known, links to the build, and one row per command checkedSh ran.
     *
     * @param steps maps with command (String), status (int) and millis (long)
     */
    static String summary(String outcome, Long elapsedMillis, List steps, String buildNumber, String buildUrl) {
        String links = buildLinks(buildNumber, buildUrl)
        List<String> lines = []
        if (elapsedMillis != null) {
            lines << "**${outcome}** in ${formatDuration(elapsedMillis)} · ${links}".toString()
        } else {
            lines << "**${outcome}** · ${links}".toString()
        }
        if (steps) {
            lines << ''
            lines << '| Command | Result | Duration |'
            lines << '|---|---|---|'
            steps.each { step ->
                String result = step.status == 0 ? '✅ passed' : "❌ exit ${step.status}"
                lines << "| `${step.command}` | ${result} | ${formatDuration(step.millis as long)} |".toString()
            }
        }
        return lines.join('\n')
    }

    static String failedTitle(List steps) {
        def failed = (steps ?: []).find { it.status != 0 }
        return failed ? "Failed: ${failed.command}".toString() : 'Failed'
    }

    static String logTailText(String tail) {
        if (!tail?.trim()) {
            return ''
        }
        return "Last lines of the output:\n\n````text\n${tail.trim()}\n````".toString()
    }

    /** Wraps a value in single quotes for a POSIX shell. */
    static String shellQuote(String value) {
        return "'" + value.replace("'", "'\"'\"'") + "'"
    }
}
