---
paths:
  - "**/*.md"
---

# Documentation

- **One rule, one owner.** State a rule, check or decision in full only in the document that owns it; the table at the top of the brief says which one. Anywhere else, such as `CLAUDE.md`, `REVIEW.md`, a rule, a skill, a code comment or KDoc, give it at most one line, in the owner's terms, and name or link the owner. A change edits the owner and every line that points to it, in the same pull request.
- **Distinct names.** Two similar things get different names, such as the permission allowlist and the license allowlist.
- **Current decisions only.** When a decision changes, edit its owner and delete what it replaces; git history keeps the old version. The AI workflow log, `docs/ai-workflow.md`, is the exception: each entry records its milestone as it happened and is not rewritten when a decision changes.
- **One ADR per area** (brief, section 5). A change to section 5 also updates the ADR of its area. `/adr` writes a new ADR only for an area that has none.
- **Open questions** go in section 12 of the brief. When one is answered, move the answer to its owner and delete the row.
- **Keep it short.** Say what is true and why, once. Leave out what the code, a linked document or the official documentation already says. `CLAUDE.md` stays under 200 lines and points to documents by path instead of importing them.
