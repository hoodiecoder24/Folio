#!/usr/bin/env bash
# Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
# Modified by Bilal Maisoor, 2026.
#
# Builds the signed standard release APK, names it Folio.apk and publishes it as a GitHub
# release, which the website's download button (releases/latest/download/Folio.apk) serves.
# Every release must be signed with the same upload key (docs/folio-v1/ROADMAP.md, FOL-57).
#
# Usage (Git Bash, repo root, clean tree on the folio branch): ./scripts/folio-web-release.sh
set -euo pipefail
cd "$(dirname "$0")/.."

grep -q '^RELEASE_STORE_FILE=' local.properties 2>/dev/null || [ -n "${RELEASE_STORE_FILE:-}" ] || {
  echo "No upload keystore configured. Do FOL-27 first (docs/play-store/keystore.md)." >&2; exit 1; }
command -v gh >/dev/null || { echo "Install the GitHub CLI: winget install GitHub.cli, then gh auth login." >&2; exit 1; }
[ -z "$(git status --porcelain)" ] || { echo "Commit or stash your changes first." >&2; exit 1; }

version=$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' app/build.gradle.kts | head -1)
# folio- prefix: upstream PennyWise already has v<version> tags.
tag="folio-v$version"
gh release view "$tag" -R hoodiecoder24/Folio >/dev/null 2>&1 && { echo "$tag already exists." >&2; exit 1; }

./gradlew :app:assembleStandardRelease --no-parallel --max-workers=2 "-Dorg.gradle.jvmargs=-Xmx3g"
mkdir -p build/web-release
cp app/build/outputs/apk/standard/release/app-standard-universal-release.apk build/web-release/Folio.apk
sha=$(sha256sum build/web-release/Folio.apk | cut -d' ' -f1)
echo "Folio.apk $version  SHA-256 $sha"

git tag "$tag"
git push origin "$tag"
gh release create "$tag" build/web-release/Folio.apk -R hoodiecoder24/Folio --title "Folio $version" \
  --notes "Download from https://hoodiecoder24.github.io/Folio/

SHA-256: \`$sha\`"
echo "Published. The website picks up the version, size and checksum by itself."
