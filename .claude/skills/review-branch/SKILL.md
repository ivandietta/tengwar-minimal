---
name: review-branch
description: Review the current branch with /code-review in a subagent that did not write it, and return the findings. Use once a change is committed and /check passes, before handing it over or pushing it. It runs in the background for a few minutes.
context: fork
agent: general-purpose
disallowed-tools: Edit, Write, NotebookEdit
---

# Review the branch

You did not write this change. Judge it by the diff, the code and the documents in the repository, not by what its commits say about it.

1. Run `git status --short`. The review covers the commits that `origin/main` does not have and the uncommitted changes to tracked files, so an untracked file stays out of it: name any in your reply.
2. Run the `code-review` skill with the arguments `high --include-nits` and follow it to the end. Do not add `--fix`, `--comment` or a target, and do not edit, commit or push anything.
3. Reply as soon as the review ends, without checking its findings again: the session that called you does that, and it sees only your reply. Give every finding, most severe first, with its severity, `file:line`, what is wrong, when it fails and the fix you suggest. If there are none, say so and say what you checked.
