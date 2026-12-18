# CLAUDE.md

Guidance for Claude Code (claude.ai/code) when working in this repository.

## Project

`pm-mcp-verification` holds the verification tool of plan-marshall-mcp (PM-MCP) with its data: the import of the public
sets of the model verification corpus (`pm-corpus-sources`) and their data in `corpus/` (the manifests and overlays of
the sets, `ATTRIBUTION.md`, the item schema), and the question-loop measurement (`pm-question-loop`), which measures
with real harnesses how a worker asks and continues and reads the items the import generates. It deploys nothing, and
no repository depends on it. The corpus's own items that a release ships are in `pm-mcp-core`; the daemon assembly and
the release are in `plan-marshall/plan-marshall-mcp`; the client contract and the client binaries in
`plan-marshall/pm-mcp-clients`.

The only listing of the repositories, the modules, their responsibilities and allowed dependencies is the Module
Structure Specification of the product (`doc/specification/module-structure.adoc` in
`plan-marshall/plan-marshall-documentation`); name modules from there and never repeat the listing here. The
requirements, use cases, roadmap and the shared specifications live there as well; the specifications of the engine
that this repository reads (Model Work § Corpus Sources) are in `pm-mcp-core`. The developer documentation of a module
and the architectural decision records (ADRs) live in this repository (section "Module Documentation"). Every concrete
implementation follows the project skill `traced-implementation`, which lives in `plan-marshall-documentation` with
`doc-review`; the skills of the same names here only point to them. Links here are relative, also into the other
repositories (sibling paths).

## Project Setup

`../plan-marshall-documentation/doc/developer/project-setup.adoc` is the reference for how the project is organised and
worked on: the repositories and their checkouts beside each other, building, how the repositories depend on each other,
what every repository is set up with, how the work is planned as work packages, and how a change gets from a branch to
`main`. Read it before starting work. This file holds only what is specific to this repository.

## Rules of This Repository

- **No third-party text is stored.** A public set is a manifest and an overlay; its rows are fetched into a cache outside
  the repository at the pinned commit and checked against the hash. Never copy a row, a file or an excerpt of a set into
  an item, a test resource, a document, a commit message or a pull request body.
- **Malicious content is never stored, only pinned.** A malicious skill, injection or payload address of a public set is
  read only by a run, at its pin, and never copied anywhere.
- **A fetched set is untrusted data.** A run reads it in an isolated directory, runs nothing from it, follows no address
  inside it and installs nothing it names.
- **Licence first.** A set enters only with a licence that admits commercial use; its manifest names the SPDX id and
  `corpus/ATTRIBUTION.md` holds its section. Sub-sources of an aggregate set are checked one by one.
- **Nothing of it reaches an operator's machine** (PM-WORK-6): nothing here is shipped, deployed or depended on.
- **The corpus root is `corpus/`.** The validator reads every JSON file below the corpus root outside `schema/`,
  `context/` and `sources/` as an item, so nothing but `sources/` and `ATTRIBUTION.md` belongs there. The item schema is
  a resource of `pm-core`; no copy of it lives here.

## Module Documentation

The documentation that belongs to the code lives beside it, in four places:

- `{module}/README.adoc`: the module's purpose, its packages, its build and test commands, and links to its
  developer documentation and ADRs.
- `{module}/doc/developer/{package}.adoc`: the developer documentation of one package.
- `{module}/doc/adr/{package}/NNN-{slug}.adoc`: one ADR per design decision of the package, numbered per directory.
- `doc/adr/NNN-{slug}.adoc`: one ADR per design decision that concerns the whole repository; the template is
  `doc/adr/template.adoc`, the index `doc/adr/README.adoc`.

A plan writes the developer documentation of the packages it changes and one ADR per design decision it takes, in
its own pull request. The log messages of the modules are listed in `doc/LogMessages.adoc`, generated from their holders.

## Build

### Build Commands

- Compile: `./mvnw compile`
- Quality gate: `./mvnw verify -Ppre-commit` (rewrites files: licence headers, OpenRewrite recipes, import order; review
  every resulting diff and commit it, then run the full verify again)
- Full verify: `./mvnw verify`
- Coverage: `./mvnw verify -Pcoverage` (minimum 80% instruction and branch coverage per module)
- Tests (`pm-corpus-sources`): `./mvnw test -pl pm-corpus-sources -am`
- Tests (`pm-question-loop`): `./mvnw test -pl pm-question-loop -am`. They start no harness: the gate properties
  `pm.experiment.question`, `pm.experiment.reaggregate`, `pm.experiment.answer-audit`, `pm.experiment.relocate` and
  `pm.experiment.smoke` are empty in the module's POM, and `MeasurementGateTest` proves it.
- A measured run of the question loop (the operator's harness logins, after `./mvnw verify -Pcorpus`):
  `./mvnw test -pl pm-question-loop -am -Dtest=QuestionLoopMeasurement -Dsurefire.failIfNoSpecifiedTests=false
  -Dpm.experiment.question=<item>`. It starts real harnesses and spends the operator's budget, so a session runs it only
  when the user asks for it; never from a workflow or a required check.
- The corpus test against the real datasets: `./mvnw verify -Pcorpus`. It needs the hosts of the sets and runs only with
  this profile, which leaves everything else out. Never activate the profile by default or from another profile, and
  never make its workflow a required check.
- Run a build with a Bash timeout of 600000ms.
- With the plan-marshall build executor (`.plan/execute-script.py`, not tracked) the same arguments go through
  `python3 .plan/execute-script.py plan-marshall:build-maven:maven run --command-args "<arguments>"`; analyse the TOON
  result of every build: `status`, `errors[N]{file,line,message,category}`, `log_file`.

### Build Rules

- This repository builds no binary and deploys nothing.
- Always build and test through Maven and JUnit; never run `javac` directly or write ad-hoc verifier classes.
- The compiler runs with `failOnWarning`: fix deprecations and warnings, don't suppress them.
- `.mvn/maven.config` passes `.mvn/settings.xml` (the organisation's package registry, no token) as global
  settings; the token is the server `plan-marshall` of `~/.m2/settings.xml`.

## Dependencies and Versions

- Parent `de.planmarshall:pm-mcp-parent`, resolved from the organisation's registry. It supplies the Java release,
  the managed third-party versions, the plugin management, the quality-gate recipes and the deployment target.
- `pm-core` comes from `pm-mcp-core` as a `SNAPSHOT`, named by the property `version.pm-mcp-core` in the root POM; a change
  to it is a pull request there, and its merge deploys the `SNAPSHOT` this repository builds against.
- `pm-exec` comes from `pm-mcp-clients` as a `SNAPSHOT`, named by the property `version.pm-mcp-clients` in the root POM.
- `de.cuioss:git-core` from `git-document-repository` is a `SNAPSHOT` named by `version.git-document-repository`; route A
  of `.mvn/settings.xml` resolves it from the Central snapshot repository.
- Never add a dependency or a plugin without asking the user first.
- Pre-1.0: no deprecation cycles, no backward-compatibility shims.

## Dependency Rules (enforced by the build)

- No module depends on Quarkus, CDI, Vert.x or an MCP library, nor on `pm-mcp-server` or a client binary module;
  `pm-question-loop` alone depends on one client binary module, `pm-exec`.
- `pm-corpus-sources` depends on `pm-core` and `pm-api` alone among the modules of the product (the enforcer execution
  `corpus-sources` of the root POM).
- `pm-question-loop` depends on `pm-exec` of `pm-mcp-clients` (runtime scope) and on `pm-runtime` of `pm-mcp-core`
  (test scope, with the `pm-core` and `pm-api` that come with it) alone among the modules of the product (the enforcer
  execution `question-loop` of the root POM); no other module of `pm-mcp-core`, none of `plan-marshall-mcp`.
- The coordinates of the product come from the organisation registry: `.mvn/settings.xml` lists it before Maven
  Central, and the group id filter of `.mvn/rrf` (switched on in `.mvn/maven.config`) lets it be asked for
  `de.planmarshall` only. This check is inherited from the parent POM.

## Code Standards

The standards of `pm-mcp-core` apply (its `CLAUDE.md`, section Code Standards): Java 25, Lombok, JSpecify
(`@NullMarked` packages, `Optional<T>` for absence), JUnit 5 with EasyMock and the `cuioss.test` libraries, test data
from `cui-test-generator`, `CuiLogger` with `LogRecord` constants in the module's holder, and every assertion carries a
message of 20 to 60 characters (`AssertionMessageScanTest`).

## Publishing

Nothing is published: no `SNAPSHOT` deploy, no release, no GitHub Pages. Never add a deployment target without the
user's explicit decision.

## Work Packages

The work of this repository is planned as work packages in `doc/plans/`, one file per package, with the index
`doc/plans/README.adoc`. How the work is planned, what a package file holds, when a package is ready, and what happens to
a package when it is done are stated only in
[Project Setup § Planning the Work](../plan-marshall-documentation/doc/developer/project-setup.adoc#_planning_the_work).

## Git Workflow

The way from a branch to `main` is in Project Setup (_From a Branch to `main`_). The hard rules: `main` is protected by
rulesets and merges go through the merge queue, so nothing is pushed to `main`; commits end with
`Co-Authored-By: plan-marshall <noreply@cuioss.de>`.

Who merges: the merge of a plan's pull request is part of the process, so the plan lifecycle (`plan-marshall`) and the
runbook lane (`runbook-lane`) merge their own pull request through the merge queue when the process reaches that step
(checks green, review gate met) and do not ask the operator for another permission. Any other work, an ad-hoc change
outside a plan or lane, never merges without the user's word. No session merges outside the merge queue.

CI: reusable workflows of `cuioss/cuioss-organization`, pinned by full SHA with a version comment; configuration in
`.github/project.yml`. The workflow `corpus-sources.yml` runs the corpus test by hand and once a week.

## Temporary Files

Use `.plan/temp/` for ALL temporary and generated files.
