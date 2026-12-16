#!/bin/bash
# SolveX-Integrated-Pipeline: local_storage_wipe.sh
# Purpose: Clear corrupted NDK/SDK caches that filled the device storage in the Proot environment.

echo "=========================================================="
echo " [!] Forensic Audit: Initiating Local Storage Cleanup"
echo "=========================================================="
# Clean buildozer global caches that might have failed to extract
proot-distro login ubuntu -- bash -c "rm -rf ~/.buildozer/"
proot-distro login ubuntu -- bash -c "cd /data/data/com.termux/files/home/agate-core-build && rm -rf .buildozer .cxx"

echo "=========================================================="
echo " [✓] Corrupted artifacts wiped. Space recovered."
echo "     Recommend using remote GitHub Actions for compilation."
echo "=========================================================="
