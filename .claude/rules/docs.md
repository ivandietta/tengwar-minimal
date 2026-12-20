---
paths:
  - "**/*.md"
---

# Documentation

- **Current decisions only.** When a decision changes, edit the document or ADR that owns it and delete what it replaces; git history keeps the old version. The AI workflow log, `docs/ai-workflow.md`, is the exception: each entry records its milestone as it happened, and is not rewritten when a decision changes. The table at the top of the brief says which document owns what.
- **Technical decisions have ADRs.** A change to section 5 of the brief also updates its ADR, or writes one with `/adr` if there is none yet.
- **Open questions** go in section 12 of the brief. When one is answered, move the answer to the section that owns it and delete the row.
- **`CLAUDE.md` stays under 200 lines.** It points to documents by path instead of importing them.
