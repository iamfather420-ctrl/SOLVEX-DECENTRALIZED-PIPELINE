#!/bin/bash
# Termux script to bypass PEP-668 and run buildozer

echo "=========================================================="
echo " Installing Buildozer in Ubuntu Proot...                  "
echo "=========================================================="
# Using PIP_BREAK_SYSTEM_PACKAGES to safely bypass PEP-668 in our environment
proot-distro login ubuntu -- bash -c "export PIP_BREAK_SYSTEM_PACKAGES=1 && pip3 install --upgrade cython virtualenv buildozer"

echo "=========================================================="
echo " Running Buildozer...                                     "
echo "=========================================================="
# Notice we use the absolute Termux path, not ~ which evaluates to /root inside proot
proot-distro login ubuntu -- bash -c "export PIP_BREAK_SYSTEM_PACKAGES=1 && cd /data/data/com.termux/files/home/agate-core-build && export CPU_COUNT=1 && export MAKEFLAGS='-j1' && yes | buildozer android debug"
