#!/usr/bin/env bash
# Checks gradle/libs.versions.toml against Google Maven and Maven Central.
# Usage: ./scripts/update-deps.sh [--apply]
set -euo pipefail

TOML="$(cd "$(dirname "$0")/.." && pwd)/gradle/libs.versions.toml"
APPLY=false
if [[ "${1:-}" == "--apply" ]]; then
  APPLY=true
fi

if ! command -v python3 >/dev/null 2>&1; then
  echo "Error: python3 is required." >&2
  exit 1
fi

python3 - "$TOML" "$APPLY" <<'PY'
import re, sys, urllib.request, xml.etree.ElementTree as ET
from pathlib import Path

toml_path = Path(sys.argv[1])
apply_changes = sys.argv[2].lower() == "true"
content = toml_path.read_text(encoding="utf-8")

TARGETS = {
    "androidGradlePlugin": ("com.android.application", "com.android.application.gradle.plugin", "google"),
    "androidxCore": ("androidx.core", "core-ktx", "google"),
    "androidxDatastore": ("androidx.datastore", "datastore-preferences", "google"),
    "androidxLifecycle": ("androidx.lifecycle", "lifecycle-runtime-ktx", "google"),
    "androidxActivity": ("androidx.activity", "activity-compose", "google"),
    "androidxComposeBom": ("androidx.compose", "compose-bom", "google"),
    "androidxMaterial3NavSuite": ("androidx.compose.material3", "material3-adaptive-navigation-suite", "google"),
    "androidxSplashscreen": ("androidx.core", "core-splashscreen", "google"),
    "androidxTest": ("androidx.test", "core", "google"),
    "androidxTestExt": ("androidx.test.ext", "junit", "google"),
    "androidxTestRunner": ("androidx.test", "runner", "google"),
    "androidxTestEspresso": ("androidx.test.espresso", "espresso-core", "google"),
    "coroutines": ("org.jetbrains.kotlinx", "kotlinx-coroutines-test", "central"),
    "junit": ("junit", "junit", "central"),
    "kotlin": ("org.jetbrains.kotlin.plugin.compose", "org.jetbrains.kotlin.plugin.compose.gradle.plugin", "central"),
}

STABLE_EXCLUDE = re.compile(r"-(alpha|beta|rc|dev|SNAPSHOT|M\d)", re.I)

def latest_stable(group, artifact, repo):
    base = "https://dl.google.com/dl/android/maven2" if repo == "google" else "https://repo1.maven.org/maven2"
    url = f"{base}/{group.replace('.', '/')}/{artifact}/maven-metadata.xml"
    try:
        with urllib.request.urlopen(url, timeout=15) as resp:
            root = ET.fromstring(resp.read())
        versions = [v.text for v in root.findall("./versioning/versions/version") if v.text and not STABLE_EXCLUDE.search(v.text)]
        return versions[-1] if versions else None
    except Exception:
        return None

updates = 0
updated = content
print("Checking dependency versions in gradle/libs.versions.toml...")
for key, (group, artifact, repo) in TARGETS.items():
    m = re.search(rf'^{key}\s*=\s*"([^"]+)"', content, re.M)
    if not m:
        continue
    current = m.group(1)
    latest = latest_stable(group, artifact, repo)
    if latest is None:
        print(f"  [SKIP]   {key} = {current}")
    elif latest != current:
        updates += 1
        print(f"  [UPDATE] {key} : {current} -> {latest}")
        if apply_changes:
            updated = re.sub(rf'^{key}\s*=\s*"{re.escape(current)}"', f'{key} = "{latest}"', updated, flags=re.M)
    else:
        print(f"  [OK]     {key} = {current}")

if apply_changes and updates > 0:
    toml_path.write_text(updated, encoding="utf-8")
    print(f"\nUpdated {updates} version(s). Run ./gradlew testDebugUnitTest lintDebug assembleRelease to verify.")
elif updates > 0:
    print("\nRun with --apply to write these updates.")
else:
    print("\nAll tracked dependencies are up to date.")
PY
