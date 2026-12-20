---
name: adr
description: Write a new architecture decision record from the template in docs/decisions, and link it from section 5 of the brief.
argument-hint: "<decision title>"
disable-model-invocation: true
---

# New ADR: $ARGUMENTS

An ADR records a decision the maintainer has already made. If the decision is not settled in this conversation, put the options to the maintainer as a multiple-choice question first.

Each ADR covers one area (`.claude/rules/docs.md`). If an existing ADR covers the decision's area, as ADR-0002 covers the build, or if its row in section 5 of the brief explains it in full, ask the maintainer first, as a multiple-choice question: editing that ADR, or keeping the row alone, is the recommended option, and a new ADR the last one. Go on only if they choose a new ADR.

1. Take the next number after the highest one in `docs/decisions/`, with four digits.
2. Copy `docs/decisions/0000-template.md` to `docs/decisions/<number>-<short-kebab-case-title>.md` and fill it in: the context, the decision stated as current fact, and its consequences. Set "Last changed" to today's date.
3. Link it from the row of section 5 of `docs/project-brief.md` that it covers, the way ADR-0001 is linked. If no row fits, propose a new one.
4. If it replaces an earlier decision, edit that ADR or row instead of leaving both (see `.claude/rules/docs.md`).

Show the ADR and the brief change, and wait for the maintainer to read them before committing.
