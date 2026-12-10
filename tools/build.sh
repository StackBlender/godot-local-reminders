#!/bin/sh
# Builds the Android library and copies it into the add-on.
# Needs JAVA_HOME (JDK 17) and ANDROID_HOME (Android SDK with platform 35).
set -eu
cd "$(dirname "$0")/../plugin"
./gradlew -q --no-daemon assembleRelease
mkdir -p ../addons/local_reminders/bin
cp build/outputs/aar/local-reminders-release.aar ../addons/local_reminders/bin/
echo "built addons/local_reminders/bin/local-reminders-release.aar"
