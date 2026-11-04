---
name: commit-message
description: Generate a concise Git commit message based on current repository changes. Use whenever the user asks to generate, write, or suggest a commit message.
---

# Commit Message Generation

## Instructions

1. Analyze the current Git changes to understand what should be committed.
2. Do not require changes to be staged.
3. If staged changes exist, analyze them first.
4. If no staged changes exist, analyze all unstaged changes, including modified, deleted and untracked files.
5. Never modify, stage, reset or commit any files.
6. Write the commit message in English.
7. Use a short, clear, imperative sentence.
8. Capitalize the first word.
9. Do not use Conventional Commits prefixes such as feat:, fix: or chore:.
10. Append the related GitHub issue number in parentheses when available.
11. Determine the issue number from the current Git branch name or available GitHub context.
12. Never invent an issue number.
13. Keep the subject to one concise line.
14. Include additional details in the commit body only when genuinely necessary. Separate the body from the subject with a blank line.

## Output Rules

- Return only the commit message.
- Do not include explanations, introductions, markdown formatting, quotes or alternatives.
- Do not include a commit body unless necessary.
- If there are no detectable changes, ask the user for clarification instead of inventing a message.

## Examples

Add a new login button (#12)

Fix incorrect user validation (#45)

Update authentication handling (#23)

Handle expired access tokens and refresh the session automatically.