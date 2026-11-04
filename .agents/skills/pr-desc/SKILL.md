---
name: pr-description
description: Generate concise GitHub Pull Request titles and descriptions based on code changes. Use whenever the user asks to create, write, or suggest a pull request.
---

# Pull Request Generation

## Instructions

1. Analyze the changes between the current branch and its base branch.
2. Generate a clear and concise PR title and description.
3. Write everything in English.
4. Use an imperative sentence for the title.
5. Capitalize the first word.
6. Do not use Conventional Commits prefixes such as feat:, fix: or chore:.
7. Keep the title short and descriptive.
8. Include the related GitHub issue number in the title when available.
9. Determine the issue number from the branch name or available GitHub context.
10. Never invent an issue number.
11. Keep the description concise and focus on what changed and why.
12. Use bullet points for listing multiple changes.
13. Include testing information only when it is known.
14. Add `Closes #NUMBER` at the end of the description when the PR fully resolves an issue.
15. Never claim that an issue is resolved unless the changes actually resolve it.

## Output Format

Return exactly the following structure:

### Title
A concise PR title.

### Description
A short description of the changes.

Closes #NUMBER

Omit the Closes line if no related issue exists or the issue is not fully resolved.

## Output Rules

- Return only the PR title and description.
- Do not include introductions, explanations or alternative versions.
- Do not invent implementation details or test results.
- Avoid unnecessary verbosity.

## Example

### Title
Add a new login button (#12)

### Description
- Add a login button to the navigation.
- Connect the button to the authentication flow.
- Improve the login experience.

Closes #12