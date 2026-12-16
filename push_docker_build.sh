#!/bin/bash
# SolveX-Integrated-Pipeline: push_docker_build.sh
# Purpose: Push the latest main.yml which uses direct docker run

git add .github/workflows/main.yml
git commit -m "[SolveX] Use official ghcr.io/kivy/buildozer docker image directly to bypass action failure" || true
git push origin main
