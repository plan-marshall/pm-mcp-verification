---
name: traced-implementation
description: Pointer. The mandatory frame for every concrete implementation in plan-marshall-mcp lives in the repository plan-marshall/plan-marshall-documentation; read and follow .claude/skills/traced-implementation/SKILL.md there before planning or implementing anything here.
---

# Traced Implementation (pointer)

The skill lives with the documents it works on, in the repository `plan-marshall/plan-marshall-documentation`:

- checked out beside this repository: `../plan-marshall-documentation/.claude/skills/traced-implementation/SKILL.md`
- on GitHub: https://github.com/plan-marshall/plan-marshall-documentation/blob/main/.claude/skills/traced-implementation/SKILL.md

Read that file and follow it. If the documentation repository is not checked out, clone it beside this one first
(`gh repo clone plan-marshall/plan-marshall-documentation ../plan-marshall-documentation`).

What it means here: this repository holds the import of the public sets of the model verification corpus and their
data. The requirements and the specifications it implements (Model Work § Corpus Sources) live in
`plan-marshall-documentation` and `pm-mcp-core`; the developer documentation of a module lives here, in
`<module>/doc/developer/`, with the ADRs in `doc/adr/` and `<module>/doc/adr/`. The plan that implements a change
makes one pull request here; it opens a pull request in `plan-marshall-documentation` only to correct a requirement or
to change a document that stays there, and that one is merged after the pull request here.
