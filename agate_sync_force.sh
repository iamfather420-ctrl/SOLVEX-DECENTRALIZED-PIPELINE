#!/usr/bin/env bash
# Safe AGATE/SOLVEX sync helper. Never stages all files or force-pushes main.
set -euo pipefail
cd "$HOME/.agate_node"
branch="$(git branch --show-current)"
if [[ -z "$branch" || "$branch" == "main" ]]; then echo "Refusing to sync from main. Create a feature branch first." >&2; exit 2; fi
git status --short
echo "Review and stage only intended files, then commit them."
echo "When ready, use: git push --set-upstream origin $branch"
