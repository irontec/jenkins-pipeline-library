# Changelog

All notable changes to the Irontec Jenkins Shared Library will be 
documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com),
and this project adheres to [Semantic Versioning](https://semver.org).

## [Unreleased]

### Added
- `resolveStackPosition()`, the stack stage of a pipeline in one step. It
  sets `STACKED_ABOVE` when the pull request sits on another branch, whose
  commit tags leave out the pull requests beneath it, and
  `STACK_SKIP_TESTS` when another open pull request is stacked on this one,
  posting the check `Tests deferred to #N`. A force label or a GitHub that
  cannot be asked leaves the suites to run.
- `isStackedAbove()`, whether the pull request targets a branch other than
  `main` or `prod`, read from `CHANGE_TARGET` with no call to GitHub.
- `hasForceTestsLabel()`, whether the pull request carries `ci-force-tests`
  or any `ci-force-tests-<suite>` label.

## [0.0.11]

### Added
- `githubCheckStart()`, `githubCheckPassed()`, `githubCheckFailed()` and
  `githubCheckCancelled()`, which report a stage as a GitHub check run
  instead of a commit status. A cancelled stage is neutral (grey), so a build cancelled
  by a newer one no longer leaves red or missing checks. The details carry
  the stage's duration, links to the build, one row per command and, on
  failure, the tail of the output. Needs the `github-checks` plugin and the
  *Checks: read and write* permission on the GitHub App.
- `checkedSh()`, which runs one command of a stage and records its result,
  duration and output for the stage's check.
- `harborVersionParam()` takes `rcTenants`: the tenants listed are also
  offered the `X.Y.Z-rc.N` release candidates, every other tenant only
  releases. The tenant parameter comes from `tenantParam` or `current`.

### Fixed
- `harborVersionParam()` ordered a version with a suffix above the same
  version without one (`1.2.0-rc.0` above `1.2.0`). A suffixed version now
  sits below its release, and candidates are numbered numerically
  (`rc.10` above `rc.9`).

## [0.0.10]

### Added
- `githubListPullRequests()`, one GitHub REST call listing the repository's
  pull requests filtered by state, base or head; and on top of it
  `stackedPullRequests()`, the open pull requests whose base is the branch
  being built, and `stackParentPullRequest()`, the open pull request whose
  head is the target branch. A pipeline reads the first to leave the test
  suites to the top of a stack of pull requests, which merges in one action.
- `Helpers.getGithubRepository(env)`, the `owner/name` of the repository
  being built, read from `CHANGE_URL` or `GIT_URL`.

### Changed
- `validateMergeability()` no longer blocks a task pull request whose
  target is not `main` when that target is the head of another open pull
  request: the pull request is stacked and merges with its stack, never
  alone.

## [0.0.9]

### Fixed
- `harborPruneTags()` kept every `<prefix>*` tag on the digest the moving
  tag points at. A target that comes out byte-identical commit after
  commit (deitu-mbaas, whose build ignores the version build args) hangs
  all its tags on that one digest, so none was ever pruned. Only the
  newest `<prefix>*` tag on that digest is protected now; the rest count
  towards `keep` like any other.

## [0.0.7]

### Fixed
- `harborPruneTags()` skipped every artifact carrying a tag other than the
  moving one or `<prefix>*`. A build byte-identical to a release or a
  preview shares their digest, so its `<prefix>*` tag was neither pruned
  nor counted towards `keep`, and the history grew past `keep` with every
  release. Every `<prefix>*` tag is now a candidate; the step still
  deletes only `<prefix>*` tags, so the release, `latest` and preview tags
  on a shared digest stay, and so does the artifact.

## [0.0.5]

### Fixed
- `notifyFailureMattermost()` and `notifyFixedMattermost()` compared the
  raw `GIT_BRANCH` against the target branch name. Depending on the
  checkout refspec, the git plugin sets that variable to `origin/main` or
  `refs/heads/main`, so the comparison silently never matched and no
  notification was ever sent. Both now resolve the branch through
  `Helpers.getCurrentBranch()`, which prefers the multibranch
  `BRANCH_NAME` and strips the `refs/heads/` and `origin/` prefixes, and
  log a line when they skip the notification instead of returning
  silently.

### Added
- `Helpers.getCurrentBranch(env)` and `Helpers.normalizeBranch(String)`.

## [0.0.10]

### Added
- `gitopsTenantParam()`: Active Choices build parameter, reactive on an
  environment parameter, listing the tenants found in that environment's
  GitOps repository on GitHub
- `harborVersionParam()`: Active Choices build parameter listing a
  Harbor repository's version tags, newest first, compared numerically.
  With `current`, it labels the version the selected tenant has in its
  GitOps repository; the newest one stays preselected
- Harbor registry housekeeping, deleting tags rather than artifacts so
  byte-identical images sharing a digest do not take each other down:
  - `harborListArtifacts()`: List a repository's artifacts with their tags
  - `harborDeleteTags()`: Delete tags from a repository
  - `harborDeleteTagsByPrefix()`: Delete every `pr-<n>-*` style tag
  - `harborPruneTags()`: Keep the newest N `main-<commit>` tags, retention
    counted over tags and ordered by the tag's own push time. Untagged
    artifacts are left to Harbor's scheduled garbage collection
  - `HARBOR_REGISTRY` / `HARBOR_CREDENTIALS_ID` environment defaults
  - `test/HarborTest.groovy`: selection logic exercised outside Jenkins
- Initial release of the shared library
- Git and Branch management functions:
  - `getJiraTicket()`: Extract JIRA ticket from branch name
  - `getBranchName()`: Get current branch name
  - `getBaseBranch()`: Get base branch for comparison
  - `getDockerTag()`: Get Docker tag for current build
  - `hasCommitTag()`: Check for specific tags in commit messages
  - `hasLabel()`: Check if PR has a specific label

- GitHub integration functions:
  - `notifySuccessGithub()`: Notify GitHub of successful stage
  - `notifyFailureGithub()`: Notify GitHub of failed stage
  - `notifyUnstableGithub()`: Notify GitHub of unstable stage
  - `githubMarkApproved()`: Approve a pull request
  - `githubMarkChangesRequested()`: Request changes on a PR
  - `githubUpdatePullRequestTitle()`: Update PR title with JIRA ticket

- JIRA integration functions:
  - `jiraUpdateCustomFields()`: Update JIRA custom fields

- Mattermost notification functions:
  - `notifyFailureMattermost()`: Send failure notification to Mattermost
  - `notifyFixedMattermost()`: Send fixed notification to Mattermost

- Hash and caching functions:
  - `getCurrentHash()`: Calculate directory content hash
  - `isHashTested()`: Check if hash has been tested
  - `saveTestedHash()`: Save tested hash to cache

### Fixed
- Mattermost notifications never firing on `main`
- `saveTestedHash()` read, modified and rewrote the cache file without
  any locking, so two stages or builds saving at the same time could each
  write back their own copy and drop the other's hash. The update now
  runs inside `lock()` on the normalized file path, which needs the
  Lockable Resources plugin

### Documentation
- Comprehensive README.md with function documentation
- Detailed INSTALLATION.md with setup instructions
- QUICKSTART.md for rapid onboarding
- Example Jenkinsfile showing library usage
- Helper script to list all available functions

### Features
- All functions are project-agnostic and configurable
- Support for environment variable defaults
- Optional parameters for maximum flexibility
- No hardcoded project-specific values

## Release Notes

### Version 1.0.0 (Unreleased)

Initial extraction of common pipeline functions into a reusable shared 
library. This library is designed to work with multiple projects.

**Key Features:**
- Configurable contexts for GitHub notifications
- Configurable channels for Mattermost notifications
- Environment variable-based defaults
- Project-agnostic design

**Configuration:**
All project-specific values can be configured via environment variables:
- `GITHUB_CONTEXT_PREFIX`: Prefix for GitHub status contexts
- `MATTERMOST_CHANNEL`: Target channel for notifications
- `GITHUB_CREDENTIALS`: GitHub credentials ID
- `HASH_FILE`: Path to hash cache file
- `MAX_HASHES`: Maximum hashes to store in cache

**Migration Notes:**
- All functions maintain backward compatibility
- Function signatures include optional parameters for flexibility
- Environment variables are used as defaults when parameters are 
  not provided
- GitHub context prefix defaults to "ci" if not configured
- Mattermost notifications are skipped if channel not configured

**Breaking Changes:**
- None (initial release)

**Known Issues:**
- None

---

## How to Update This Changelog

When making changes to the library:

1. Add your changes under the `[Unreleased]` section
2. Use these categories:
   - `Added` for new functions
   - `Changed` for changes in existing functionality
   - `Deprecated` for soon-to-be removed functions
   - `Removed` for removed functions
   - `Fixed` for bug fixes
   - `Security` for security-related changes

3. When creating a release:
   - Change `[Unreleased]` to `[X.Y.Z] - YYYY-MM-DD`
   - Create a new `[Unreleased]` section at the top
   - Update version in README.md

Example:
```markdown
## [0.0.10]

### Added
- New function `doSomething()` for doing something

## [1.0.0] - 2025-10-14

### Added
- Initial release
```
