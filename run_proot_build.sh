#!/bin/bash
# SolveX-Integrated-Pipeline: run_proot_build.sh
# Purpose: Run buildozer safely inside proot without crashing your phone.

echo "=========================================================="
echo " Starting Safe Build Process in Ubuntu Proot              "
echo "=========================================================="
echo ""
echo "[!] IMPORTANT DEVICE PREPARATION:"
echo " 1. Pull down your phone's notification bar."
echo " 2. Find the 'Termux' notification."
echo " 3. Tap 'Acquire wakelock' so Android doesn't put Termux to sleep."
echo "=========================================================="
echo ""
echo "This build limits CPU usage to prevent Android from crashing Termux."
echo "This will make the build take longer, but it is necessary for stability."
echo ""
echo "Press ENTER to begin the compiled build process..."
read dummy

# Enter proot and run the build with CPU_COUNT=1 and MAKEFLAGS="-j1" to prevent Out Of Memory (OOM) kills.
proot-distro login ubuntu -- bash -c "cd /data/data/com.termux/files/home/agate-core-build && export PIP_BREAK_SYSTEM_PACKAGES=1 && export CPU_COUNT=1 && export MAKEFLAGS='-j1' && yes | buildozer android debug"

if [ $? -eq 0 ]; then
    echo "=========================================================="
    echo " [✓] BUILD COMPLETED!"
    echo "     Your APK should be located in the 'bin' directory."
    echo "=========================================================="
else
    echo "=========================================================="
    echo " [X] BUILD FAILED."
    echo "     If Termux still closes unexpectedly, you may need to free"
    echo "     up to 3-5GB of storage, or run this build on a PC/GitHub Action."
    echo "=========================================================="
fi
