#!/usr/bin/env bash
# Downloads the pinned command-line tools into .tools/, which is gitignored.
# Nothing is installed system-wide: no Homebrew Java, nothing in /Library, no
# ~/.gradle or ~/.android. Deleting the .tools folder removes all of it.
#
#   scripts/tools.sh lint      ktfmt and gitleaks (native binaries, no Java)
#   scripts/tools.sh android   JDK and Android SDK, for building the app
#
# Dependabot can't read these pins, so bump them by hand: change the version and
# both checksums. The next task that needs the tool downloads it. This script
# never deletes anything, so old versions stay in .tools until you clear it.
#
# The SDK packages come straight from Google's repository, the same zips that
# sdkmanager would fetch. sdkmanager itself is deprecated, and now downloads a
# separate CLI that reports usage metrics to Google. Using the SDK means
# accepting its license: https://developer.android.com/studio/terms
set -euo pipefail

KTFMT_VERSION=0.65.1
GITLEAKS_VERSION=8.30.1
JDK_VERSION=21.0.13.1+2
BUILD_TOOLS_VERSION=36.0.0
PLATFORM=android-33
PLATFORM_ZIP=platform-33-ext3_r03.zip
PLATFORM_SHA=b32b10f787867987f03ae8e101d217e053a9065b7136379fb353b388379aed1d

case "$(uname -s)-$(uname -m)" in
  Darwin-arm64)
    KTFMT_PLATFORM=macos-aarch64
    KTFMT_SHA=693acc38e0f922e74560f2fde43b5b2af9ff7a9070fcc79401cd49c5cce9fa66
    GITLEAKS_PLATFORM=darwin_arm64
    GITLEAKS_SHA=b40ab0ae55c505963e365f271a8d3846efbc170aa17f2607f13df610a9aeb6a5
    JDK_PLATFORM=aarch64_mac
    JDK_SHA=48067f2b7c958ed104a9d8a5749be7d25220b0a356b4d2d1bcfaab3e16ad0b14
    JDK_HOME=Contents/Home
    BUILD_TOOLS_ZIP=build-tools_r36_macosx.zip
    BUILD_TOOLS_SHA=04e7f3a72044de4926fa038fa0e251a37bba1e1c3fb8beab6f8401bfd9eb4bf3
    ;;
  Linux-x86_64)
    KTFMT_PLATFORM=linux-x86_64
    KTFMT_SHA=3793d49fd547cc83c78722167f515ee63b46b5cff5bccd48b50a8aa9502b9e2a
    GITLEAKS_PLATFORM=linux_x64
    GITLEAKS_SHA=551f6fc83ea457d62a0d98237cbad105af8d557003051f41f3e7ca7b3f2470eb
    JDK_PLATFORM=x64_linux
    JDK_SHA=bb8a93f9ae6e7a693b2b721e85dbeff26ae1a77447985a8d7afcdd9c7cf6222e
    JDK_HOME=.
    BUILD_TOOLS_ZIP=build-tools_r36_linux.zip
    BUILD_TOOLS_SHA=5d9ac77fb6ff43d9da518a337b4fcf8f9097113df531d99ccefe80ef7ce8250b
    ;;
  *)
    # Google publishes no arm64 Linux build of aapt2, so an arm64 container on an
    # Apple Silicon Mac can't build the app either.
    echo "Unsupported platform: $(uname -sm). Use Apple Silicon macOS or x86-64 Linux." >&2
    exit 1
    ;;
esac

cd "$(dirname "${BASH_SOURCE[0]}")/.."
mkdir -p .tools/bin .tools/dl

# fetch URL SHA256 FILE: skips the download if FILE is already the right one.
fetch() {
  echo "$2  $3" | shasum -a 256 -c - >/dev/null 2>&1 && return
  echo "Downloading ${1##*/}"
  curl -fsSL --retry 3 -o "$3" "$1"
  echo "$2  $3" | shasum -a 256 -c - >/dev/null || {
    echo "Checksum mismatch: $1" >&2
    exit 1
  }
}

# Stamps are written last, so an interrupted install runs again.
up_to_date() { [ "$(cat "$1" 2>/dev/null)" = "$2" ]; }

install_lint() {
  local stamp="ktfmt $KTFMT_VERSION gitleaks $GITLEAKS_VERSION"
  if up_to_date .tools/lint.version "$stamp"; then return; fi
  fetch "https://github.com/facebook/ktfmt/releases/download/v$KTFMT_VERSION/ktfmt-$KTFMT_PLATFORM-$KTFMT_VERSION.tar.gz" \
    "$KTFMT_SHA" .tools/dl/ktfmt.tar.gz
  fetch "https://github.com/gitleaks/gitleaks/releases/download/v$GITLEAKS_VERSION/gitleaks_${GITLEAKS_VERSION}_$GITLEAKS_PLATFORM.tar.gz" \
    "$GITLEAKS_SHA" .tools/dl/gitleaks.tar.gz
  tar -xzf .tools/dl/ktfmt.tar.gz -C .tools/bin --strip-components 1
  tar -xzf .tools/dl/gitleaks.tar.gz -C .tools/bin gitleaks
  echo "$stamp" >.tools/lint.version
}

# install_sdk ZIP SHA256 DEST: unpacks an SDK zip, which holds a single folder.
install_sdk() {
  if [ -d "$3" ]; then return; fi
  fetch "https://dl.google.com/android/repository/$1" "$2" ".tools/dl/$1"
  mkdir -p "$(dirname "$3")" ".tools/dl/${1%.zip}"
  unzip -qo ".tools/dl/$1" -d ".tools/dl/${1%.zip}"
  mv ".tools/dl/${1%.zip}"/android-* "$3"
}

install_android() {
  local stamp="jdk $JDK_VERSION build-tools $BUILD_TOOLS_VERSION $PLATFORM_ZIP"
  if up_to_date .tools/android.version "$stamp"; then return; fi

  local jdk="jdk-$JDK_VERSION"
  fetch "https://github.com/adoptium/temurin21-binaries/releases/download/jdk-${JDK_VERSION/+/%2B}/OpenJDK21U-jdk_${JDK_PLATFORM}_hotspot_${JDK_VERSION/+/_}.tar.gz" \
    "$JDK_SHA" .tools/dl/jdk.tar.gz
  mkdir -p ".tools/$jdk"
  tar -xzf .tools/dl/jdk.tar.gz -C ".tools/$jdk" --strip-components 1
  ln -sfn "$jdk/$JDK_HOME" .tools/jdk

  install_sdk "$PLATFORM_ZIP" "$PLATFORM_SHA" ".tools/sdk/platforms/$PLATFORM"
  install_sdk "$BUILD_TOOLS_ZIP" "$BUILD_TOOLS_SHA" ".tools/sdk/build-tools/$BUILD_TOOLS_VERSION"
  echo "$stamp" >.tools/android.version
}

case "${1:-}" in
  lint) install_lint ;;
  android) install_android ;;
  *)
    echo "usage: scripts/tools.sh lint|android" >&2
    exit 2
    ;;
esac
