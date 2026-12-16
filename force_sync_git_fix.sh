#!/usr/bin/env bash
# Safe synchronization: never rewrite shared branch history.
set -euo pipefail
branch="$(git branch --show-current)"
if [[ -z "$branch" || "$branch" == "main" ]]; then echo "Refusing to push from main. Create a feature branch first." >&2; exit 2; fi
git fetch origin
if ! git merge-base --is-ancestor origin/main HEAD; then echo "Local branch is behind or diverged from origin/main. Rebase manually; no force push performed." >&2; exit 3; fi
git push --set-upstream origin "$branch"
echo "Pushed feature branch $branch without rewriting remote history."
