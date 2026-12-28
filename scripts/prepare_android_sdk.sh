#!/usr/bin/env bash
set -euo pipefail

# GitHub-hosted Ubuntu runners already provide the Android SDK.
# Do not downgrade cmdline-tools or request the retired legacy package "tools".
sdk_root="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
if [[ ! -d "$sdk_root" ]]; then
  echo "::error::Android SDK directory not found: $sdk_root"
  exit 1
fi

echo "Android SDK: $sdk_root"
if [[ -n "${GITHUB_ENV:-}" ]]; then
  printf 'ANDROID_HOME=%s\nANDROID_SDK_ROOT=%s\n' "$sdk_root" "$sdk_root" >> "$GITHUB_ENV"
fi
export ANDROID_HOME="$sdk_root"
export ANDROID_SDK_ROOT="$sdk_root"

packages=()
[[ -f "$sdk_root/platforms/android-35/android.jar" ]] || packages+=("platforms;android-35")
[[ -x "$sdk_root/build-tools/35.0.0/aapt2" ]] || packages+=("build-tools;35.0.0")

if (( ${#packages[@]} > 0 )); then
  manager="$sdk_root/cmdline-tools/latest/bin/sdkmanager"
  if [[ ! -x "$manager" ]]; then
    manager="$(find "$sdk_root/cmdline-tools" -type f -path '*/bin/sdkmanager' -executable 2>/dev/null | sort -V | tail -n 1 || true)"
  fi
  if [[ -z "$manager" || ! -x "$manager" ]]; then
    manager="$(command -v sdkmanager || true)"
  fi
  if [[ -z "$manager" || ! -x "$manager" ]]; then
    echo "::error::Android SDK command-line tools are not available."
    exit 1
  fi
  echo "Installing required SDK packages: ${packages[*]}"
  "$manager" --sdk_root="$sdk_root" --install "${packages[@]}"
else
  echo "API 35 and build-tools 35.0.0 already installed."
fi

test -f "$sdk_root/platforms/android-35/android.jar"
test -x "$sdk_root/build-tools/35.0.0/aapt2"
echo "Android SDK preparation passed."
