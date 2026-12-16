cat << 'EOF' > .github/workflows/main.yml
name: Build Android APK

on:
  push:
    branches: [ main ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-22.04
    
    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Setup Python
        uses: actions/setup-python@v5
        with:
          python-version: '3.11'
          
      - name: Setup Java
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'

      - name: Install System Dependencies
        run: |
          sudo apt-get update
          sudo apt-get install -y \
            git zip unzip \
            autoconf libtool pkg-config \
            zlib1g-dev libncurses5-dev libncursesw5-dev \
            libtinfo5 cmake libffi-dev libssl-dev
            
      - name: Install Python Dependencies
        run: |
          pip install --upgrade pip
          pip install buildozer cython virtualenv

      - name: Inject Forensic Data
        run: |
          mkdir -p app/src/main/assets
          mkdir -p app/src/main/java/com/agate/core
          # This copies your synchronized forensic data into the build directory
          cp -r consensus-vault/* app/src/main/assets/ || true
          cp -r os-core/* app/src/main/java/com/agate/core/ || true

      - name: Build with Buildozer
        # 'yes |' handles any unaccepted license prompts automatically
        run: yes | buildozer android debug

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: android-apk
          path: bin/*.apk

      - name: Upload Logs on Failure
        if: failure()
        uses: actions/upload-artifact@v4
        with:
          name: buildozer-logs
          path: .buildozer/
EOF

git add .github/workflows/main.yml
git commit -m "Pipeline Fix: Resolve Git conflict in main.yml and enforce clean dependencies"
git push origin main
