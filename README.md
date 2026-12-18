# pm-mcp-verification

## Status

[![Java CI with Maven](https://github.com/plan-marshall/pm-mcp-verification/actions/workflows/maven.yml/badge.svg)](https://github.com/plan-marshall/pm-mcp-verification/actions/workflows/maven.yml)
[![Corpus Sources](https://github.com/plan-marshall/pm-mcp-verification/actions/workflows/corpus-sources.yml/badge.svg)](https://github.com/plan-marshall/pm-mcp-verification/actions/workflows/corpus-sources.yml)
[![License: proprietary](https://img.shields.io/badge/license-proprietary-lightgrey.svg)](LICENSE.md)

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=plan-marshall_pm-mcp-verification&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=plan-marshall_pm-mcp-verification)
[![Lines of Code](https://sonarcloud.io/api/project_badges/measure?project=plan-marshall_pm-mcp-verification&metric=ncloc)](https://sonarcloud.io/summary/new_code?id=plan-marshall_pm-mcp-verification)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=plan-marshall_pm-mcp-verification&metric=coverage)](https://sonarcloud.io/summary/new_code?id=plan-marshall_pm-mcp-verification)

## What is it?

**pm-mcp-verification** is the verification tool of
[plan-marshall-mcp](https://github.com/plan-marshall/plan-marshall-mcp) with its data. What a release is measured
against on the project's development machine lives here, never in a release and never on an operator's machine:

* `corpus/`: the public sets of the model verification corpus as data. For each set a manifest that pins its
  repository, its commit and the SHA-256 of every file, and an overlay that selects the rows that become items;
  `ATTRIBUTION.md` names the holders and the licence of each set. No third-party text is stored.
* [`pm-corpus-sources`](pm-corpus-sources/README.adoc): the import. It fetches each set at its pin into a cache outside
  the repository, checks the hashes, generates the items and validates them.
* [`pm-question-loop`](pm-question-loop/README.adoc): the question-loop measurement. It measures with real harnesses
  how a worker asks and continues, against its own stub MCP server, reads the items that the import generates and starts
  the workers through `pm-exec`. A build runs only its deterministic tests and starts no harness.

The corpus's own items, which a release ships, are not part of this repository; the measurement of the shipped prompts
and defaults on released binaries will be added here with the milestone that needs it.

The module is proprietary software; see [LICENSE.md](LICENSE.md). It deploys nothing, and no repository depends on it.

## Documentation

The requirements, use cases, roadmap, shared specifications and user documentation live in
[plan-marshall-documentation](https://github.com/plan-marshall/plan-marshall-documentation).

* [Log Messages](doc/LogMessages.adoc) — the log message catalogue of the modules
* [Architecture Decision Records](doc/adr/README.adoc) — the ADR index of the repository
* [Work Packages](doc/plans/README.adoc) — the work-package index and its package files
* [`pm-corpus-sources`](pm-corpus-sources/README.adoc) — the module, its developer documentation and its ADRs
* [`pm-question-loop`](pm-question-loop/README.adoc) — the module and its developer guide

The listing of the repositories and modules lives only in the
[Module Structure Specification](https://github.com/plan-marshall/plan-marshall-documentation/blob/main/doc/specification/module-structure.adoc)
of plan-marshall-documentation.

## Build

```bash
./mvnw compile                 # Compile
./mvnw verify -Ppre-commit     # Quality gate: rewrites licence headers and applies the OpenRewrite recipes (review and commit the diff)
./mvnw verify                  # Full verify
./mvnw verify -Pcoverage       # Coverage (minimum 80% instruction and branch coverage per module)
./mvnw verify -Pcorpus         # The corpus test against the real datasets (needs their hosts)
```

The question-loop measurement starts real harnesses only when a run names its gate property (see
[`pm-question-loop`](pm-question-loop/README.adoc)); no build does:

```bash
./mvnw test -pl pm-question-loop -am   # The deterministic tests of the measurement, without a harness
```

The corpus test runs by hand and once a week in the workflow `corpus-sources.yml`; it is never a required check.

## Registry

A machine that builds needs a token for the GitHub Packages registry of the organisation `plan-marshall`; the
one-time setup is described in
[Registry Setup](https://github.com/plan-marshall/plan-marshall-documentation/blob/main/doc/developer/registry-setup.adoc).
The Maven CLI reads the registry profile from [`.mvn/settings.xml`](.mvn/settings.xml) through
`.mvn/maven.config`; in an IDE, keep the same `plan-marshall` profile and repositories in `~/.m2/settings.xml`
beside the token as well.

## License

pm-mcp-verification is proprietary software; all rights reserved. See [LICENSE.md](LICENSE.md). This repository does
not accept external contributions ([CONTRIBUTING.md](CONTRIBUTING.md)).
