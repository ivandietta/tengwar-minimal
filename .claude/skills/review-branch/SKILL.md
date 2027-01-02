---
name: review-branch
description: Have the branch-reviewer agent review the current branch in the background, then check its findings and ask the maintainer which to fix. Use once per branch, when its work is committed and /check passes or is not needed, before handing it over.
---

# Review the branch

1. **Start the review.** Start the `branch-reviewer` agent with the prompt `Review the current branch.` and nothing else: your account of the change would bias it.
2. **Leave the branch alone.** The review runs in the background for a few minutes and reads the files as they are at that moment: until it reports, do not edit, commit or switch branches. You can go on answering the maintainer.
3. **Check the findings** against the code and the documentation, and ask the maintainer which to fix, with your recommendation. For one that was there before the branch and that its slice does not cover, propose an issue of its own. If the review failed, stopped early or mixed two versions of the branch, say so and offer to run it again.
