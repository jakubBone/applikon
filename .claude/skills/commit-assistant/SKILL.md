---
name: commit-assistant
description: Use whenever the user wants to commit, or asks to propose, prepare or make a commit, including phrases like "commitujemy", "zrób commit", "poponuj commit", "zacommituj", "commit this", "let's commit", "propose a commit". Proposes a Conventional Commit message and the exact files to stage, then waits for explicit approval. Never runs git add or git commit before approval.
argument-hint: "[optional hint about scope or intent]"
---

# Commit assistant (Applikon)

This skill applies to every commit in this repository. CLAUDE.md requires it: commits are never made autonomously.

## Workflow

1. Run `git status` and `git diff HEAD` to see staged and unstaged changes. Read the modified files when the diff alone does not show intent.
2. Leave out anything unrelated to the request (for example unfinished work). Name those files as "not included" in the proposal.
3. Pick the type by intent, scope by where the primary change lives, and write the message.
4. Show the proposal and stop. Do not run `git add` or `git commit` in this turn.

## Proposal format

```
type(scope): description

<2-4 sentences explaining why, not what>
```

Then:
- **Files to stage:** the exact list of paths.
- **Not included:** unrelated files left out, if any.
- **Scope rationale:** one short line, if the scope or type was a judgment call.

## Rules

- Types: `feat` · `fix` · `refactor` · `test` · `docs` · `chore`
- Scopes: `backend` · `frontend` · `spec` · `db` · `infra`. Omit the scope if the change is genuinely cross-cutting.
- Subject: imperative mood, lowercase, no trailing period, 72 characters or fewer.
- One commit is one logical change. If the work spans unrelated changes, propose separate commits.
- No `Co-Authored-By` trailers. The user commits alone.
- Approval means an explicit yes to the specific proposal. A request to "commit" is not approval of a message, so ask.
- Three separate approvals, in order:
  1. The proposal (message and files). Wait for a yes.
  2. Once the proposal is approved, ask for approval of `git add -- <paths>` and `git commit`. Run them only after a clear yes to that step.
  3. After the commit, ask separately whether to push. Never push in the same turn as the commit.
