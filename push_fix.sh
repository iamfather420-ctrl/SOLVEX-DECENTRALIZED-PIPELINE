#!/bin/bash
# SolveX-Integrated-Pipeline: push_fix.sh
echo "Removing build.yml from git..."
git rm .github/workflows/build.yml || true
git add .github/workflows/main.yml
git commit -m "[SolveX] Remove outdated build.yml workflow to fix artifact v3 error" || true
git push origin main
echo "Pushed removal of build.yml to trigger proper main.yml"
