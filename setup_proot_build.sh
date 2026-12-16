#!/bin/bash
# setup_proot_build.sh
# Script to cleanly set up the local Android/Termux environment using proot-distro for Buildozer

echo "=========================================================="
echo " Setting up Ubuntu proot for Local Buildozer Compilation "
echo "=========================================================="

echo "[*] Installing proot-distro in Termux..."
pkg update -y
pkg install proot-distro -y

echo "[*] Initializing Ubuntu virtual filesystem..."
proot-distro install ubuntu

echo "=========================================================="
echo "[+] Proot initialized successfully!"
echo "To build your APK from your phone, run the following command exactly as shown:"
echo "----------------------------------------------------"
echo ""
echo "proot-distro login ubuntu -- bash -c \"apt update && apt install -y sudo git zip unzip openjdk-17-jdk python3-pip autoconf libtool pkg-config zlib1g-dev libncurses-dev libtinfo-dev cmake libffi-dev libssl-dev build-essential ccache && pip3 install --break-system-packages buildozer cython virtualenv && cd /data/data/com.termux/files/home/agate-core-build && yes | buildozer android debug\""
echo ""
echo "----------------------------------------------------"
echo "[Note]: Copy and paste that exact proot-distro line into Termux to start the local build!"
