#!/usr/bin/env bash
# Tests and builds a signed release APK. Used by build-apk.yml and release.yml.
# Needs: VERSION_NAME, VERSION_CODE, KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS,
# KEY_PASSWORD, SUPABASE_URL, SUPABASE_PUBLISHABLE_KEY, GOOGLE_WEB_CLIENT_ID,
# GOOGLE_SERVICES_JSON, and APP_ID_SUFFIX (".dev" for test builds, empty for production).
set -euo pipefail

if [ ! -x android/gradlew ]; then
  echo "::error::The Android app does not exist on this branch yet." >&2
  exit 1
fi
for name in KEYSTORE_BASE64 KEYSTORE_PASSWORD KEY_ALIAS KEY_PASSWORD SUPABASE_URL SUPABASE_PUBLISHABLE_KEY GOOGLE_WEB_CLIENT_ID; do
  if [ -z "${!name:-}" ]; then
    echo "::error::Secret $name is not set. See docs/releasing.md." >&2
    exit 1
  fi
done

export KEYSTORE_PATH="${RUNNER_TEMP:?}/release.jks"
trap 'rm -f "$KEYSTORE_PATH"' EXIT
printf '%s' "$KEYSTORE_BASE64" | base64 -d > "$KEYSTORE_PATH"
if [ -n "${GOOGLE_SERVICES_JSON:-}" ]; then
  printf '%s' "$GOOGLE_SERVICES_JSON" > android/app/google-services.json
fi

cd android
./gradlew testDebugUnitTest assembleRelease --stacktrace \
  -PappVersionName="$VERSION_NAME" \
  -PappVersionCode="$VERSION_CODE" \
  -PappIdSuffix="${APP_ID_SUFFIX:-}"
