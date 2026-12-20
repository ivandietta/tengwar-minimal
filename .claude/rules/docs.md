---
paths:
  - "**/*.md"
---

# Documentation

- **Current decisions only.** When a decision changes, edit the document or ADR that owns it and delete what it replaces; git history keeps the old version. The AI workflow log, `docs/ai-workflow.md`, is the exception: each entry records its milestone as it happened, and is not rewritten when a decision changes. The table at the top of the brief says which document owns what.
- **Technical decisions have ADRs, one per area.** A change to section 5 of the brief also updates the ADR of its area, such as ADR-0002 for the build. A decision with no ADR yet goes into the ADR of its area, as the SDK levels went into ADR-0002. `/adr` writes a new ADR only for an area that has none, and a decision that its row in section 5 explains in full needs no ADR.
- **One rule, one wording.** When a rule or check is described in more than one place, such as the brief, `CLAUDE.md`, an ADR, `REVIEW.md`, a skill, a CI comment, KDoc or a test name, every place uses the same terms and states the same facts, and a change to it updates every place in the same pull request. Two similar things get distinct names, such as the permission allowlist and the license allowlist.
- **Open questions** go in section 12 of the brief. When one is answered, move the answer to the section that owns it and delete the row.
- **`CLAUDE.md` stays under 200 lines.** It points to documents by path instead of importing them.
