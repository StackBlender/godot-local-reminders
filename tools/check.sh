#!/bin/sh
# Everything before a commit: build the library, load the demo in Godot, export the demo
# with Gradle and check the APK requests only POST_NOTIFICATIONS.
# Needs G (Godot 4.7 editor binary), JAVA_HOME (JDK 17) and ANDROID_HOME.
set -eu
cd "$(dirname "$0")/.."
: "${G:?set G to the Godot editor binary}"
tools/build.sh
"$G" --headless --path . --import >/dev/null 2>&1
out=$("$G" --headless --path . --quit-after 5 2>&1)
if echo "$out" | grep -qE "SCRIPT ERROR|Parse Error"; then echo "$out" >&2; exit 1; fi
if [ ! -f android/.build_version ]; then
  echo "Install the Android build template first (README, Trying the demo)." >&2; exit 1
fi
mkdir -p build
"$G" --headless --path . --export-debug Android build/local-reminders-demo.apk >build/export.log 2>&1 \
  || { tail -20 build/export.log >&2; exit 1; }
tools/check-permissions.sh build/local-reminders-demo.apk
echo "all checks passed"
