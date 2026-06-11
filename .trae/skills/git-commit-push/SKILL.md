---
name: "git-commit-push"
description: "Generates formatted git commit messages based on conversation context, commits staged changes, and pushes to remote. Invoke when user asks to commit, push, or submit code changes."
---

# Git Commit & Push

This skill generates well-formatted git commit messages by summarizing the current conversation context, then commits and pushes the changes.

## Workflow

### Step 1: Gather Information

Run the following commands in parallel:
1. `git status` — check modified/untracked files
2. `git diff` — review all changes in detail
3. `git log --oneline -5` — understand existing commit style

### Step 2: Generate Commit Message

Based on the conversation context and the actual code changes, generate a structured commit message following this format:

```
<type>: <short summary in user's language>

1. <module/category>: <what changed and why>
2. <module/category>: <what changed and why>
3. ...
```

**Type conventions:**
- `feat`: New feature
- `fix`: Bug fix
- `refactor`: Code restructuring without behavior change
- `docs`: Documentation only
- `style`: Formatting, whitespace (no logic change)
- `chore`: Build, dependencies, config

**Rules:**
- Summary line: concise, under 72 chars, in user's language
- Body: numbered list, each item explains WHAT changed and WHY
- Supplement missing context from the conversation (e.g., root cause analysis, design decisions)
- Do NOT include trivial changes (e.g., formatting, unused imports) unless they are significant
- Use the same language as the user's latest message

### Step 3: Stage and Commit

1. `git add` only the relevant files (exclude `.env`, credentials, IDE configs, `.trae/` files)
2. Commit using HEREDOC format:
   ```bash
   git commit -m "$(cat <<'EOF'
   <commit message here>
   EOF
   )"
   ```

### Step 4: Push

1. `git push` to the current branch's remote
2. If the branch has no upstream, use `git push -u origin <branch>`
3. Verify push succeeded

### Step 5: Verify

Run `git status` after commit to confirm clean state.

## Important Notes

- NEVER commit `.env`, credentials, or sensitive files
- NEVER use `git add -A` or `git add .` — always add specific files
- NEVER use `--force` push unless user explicitly requests
- If there are no changes to commit, inform the user instead of creating an empty commit
- If user only asks to commit (not push), skip the push step
