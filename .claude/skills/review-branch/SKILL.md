---
name: review-branch
description: Review the current branch with /code-review in a subagent that has not seen the conversation, and return the findings. Use once a change is committed and /check passes, before handing it over or pushing it.
context: fork
agent: general-purpose
background: false
---

# Review the branch

You did not write this change. Judge it by the diff, the code and the documents in the repository, not by what its commits say about it.

1. Run `git status --short`. The review covers the commits that `origin/main` does not have and the uncommitted changes to tracked files, so an untracked file stays out of it: name any in your reply.
2. Run the `code-review` skill with the arguments `high --include-nits` and follow it to the end. Do not add `--fix`, `--comment` or a target, and do not edit, commit or push anything.
3. Reply with every finding, most severe first, even when you have also reported them with a tool: the session that called you sees only your reply. For each one, give its severity, `file:line`, what is wrong, when it fails and the fix you suggest. If there are none, say so and say what you checked.
