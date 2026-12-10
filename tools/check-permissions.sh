#!/bin/sh
# Fails unless the APK requests exactly one permission: POST_NOTIFICATIONS.
# Usage: tools/check-permissions.sh <apk>   (needs ANDROID_HOME)
set -eu
AAPT=$(ls -d "${ANDROID_HOME:?set ANDROID_HOME}"/build-tools/*/aapt | sort -V | tail -1)
perms=$("$AAPT" dump permissions "$1" | grep -E "uses-permission" | sed "s/.*name='\([^']*\)'.*/\1/" | sort -u)
if [ "$perms" != "android.permission.POST_NOTIFICATIONS" ]; then
  echo "FAIL: $1 requests:" >&2
  echo "$perms" >&2
  exit 1
fi
echo "ok: $1 requests only POST_NOTIFICATIONS"
