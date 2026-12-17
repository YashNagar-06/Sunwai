GIT WORKFLOW (strict)
- main = releases only (owner merges). develop = integration. One branch per feature, named feature/pN-short-name (also fix/, docs/, test/, chore/).
- Start a feature: `git checkout develop`, `git pull origin develop`, `git checkout -b <branch>`.
- Commit small and often with Conventional Commits (feat:, fix:, docs:, test:, chore:), about 3-8 commits per feature. Push after EVERY commit: `git push -u origin <branch>`.
- Finish a feature: run tests, then `gh pr create --base develop --title "<type>: <summary>" --body "<what/why/how to test>" --milestone "<phase milestone>"`. Wait for CI to be green. Then ask me "ready to merge?". Only after I say merge: `gh pr merge --merge --delete-branch`, then `git checkout develop` and `git pull origin develop`.
- Merge commits ONLY. Never squash or rebase-merge. Never force-push. Never commit directly to main or develop.
- Always `git pull origin develop` before creating a new branch.
- Never create fake, empty, padding or back-dated commits. History must reflect real work.
- End of phase: open PR develop -> main titled "Release: Phase N <name>", STOP and ask me to merge. After I merge: tag phase-N-complete and v0.N.0, push tags, create a GitHub Release from docs/progress/PHASE-N.md.

PROGRESS REPORTS
- docs/PROGRESS.md = master table (phase, branch, status, date).
- At each phase end write docs/progress/PHASE-N.md: what was done, WHY for each choice, files changed, commit list, how to test, manual test checklist, known issues, "Manual steps for the owner" (database, dependencies, env vars, backend).
