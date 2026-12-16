#!/bin/bash
# SolveX-Integrated-Pipeline: patch_buildozer.sh
# Purpose: Auto-patch buildozer.spec to accept Android SDK licenses for GitHub Actions

echo "==============================================="
echo "   SOLVEX NODE: BUILDOZER LICENSE PATCH        "
echo "==============================================="

SPEC_FILE="buildozer.spec"

if [ ! -f "$SPEC_FILE" ]; then
    echo "[!] $SPEC_FILE not found in current directory."
    echo "    Run this script from the directory containing buildozer.spec"
    exit 1
fi

echo "[-] Modifying $SPEC_FILE to auto-accept Android SDK licenses..."

# Check if android.accept_sdk_license is already in the file
if grep -q "^android.accept_sdk_license" "$SPEC_FILE"; then
    echo "[-] License flag exists. Forcing it to True..."
    sed -i 's/^android.accept_sdk_license.*/android.accept_sdk_license = True/' "$SPEC_FILE"
elif grep -q "^#android.accept_sdk_license" "$SPEC_FILE"; then
    echo "[-] Uncommenting license flag..."
    sed -i 's/^#android.accept_sdk_license.*/android.accept_sdk_license = True/' "$SPEC_FILE"
else
    echo "[-] Adding license flag to android section..."
    sed -i '/\[app\]/a android.accept_sdk_license = True' "$SPEC_FILE"
fi

echo "[-] Modifying p4a.branch to master as a fallback for newer SDKs (Optional but recommended)..."
if grep -q "^p4a.branch" "$SPEC_FILE"; then
    sed -i 's/^p4a.branch.*/p4a.branch = master/' "$SPEC_FILE"
elif grep -q "^#p4a.branch" "$SPEC_FILE"; then
    sed -i 's/^#p4a.branch.*/p4a.branch = master/' "$SPEC_FILE"
fi

echo "==============================================="
echo " [✓] BUILDOZER SPEC PATCHED SUCCESSFULLY       "
echo "     Please commit and push changes to GitHub. "
echo "==============================================="
