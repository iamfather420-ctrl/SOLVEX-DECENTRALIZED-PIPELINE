#!/bin/bash
# SolveX-Integrated-Pipeline: safe_install_and_build.sh

echo "=========================================================="
echo " Safe Install & Build Script for Termux / Proot           "
echo "=========================================================="
echo "This script limits CPU usage to prevent Android from killing Termux."

COMMANDS="apt update && apt install -y sudo git zip unzip openjdk-17-jdk python3-pip autoconf libtool pkg-config zlib1g-dev libncurses-dev libtinfo-dev cmake libffi-dev libssl-dev build-essential ccache && pip3 install --break-system-packages buildozer cython virtualenv && cd /data/data/com.termux/files/home/agate-core-build && export CPU_COUNT=1 && export MAKEFLAGS='-j1' && yes | buildozer android debug"

proot-distro login ubuntu -- bash -c "$COMMANDS"
