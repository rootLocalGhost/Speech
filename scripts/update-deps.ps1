# Checks gradle/libs.versions.toml and prints the latest stable versions
# from Google Maven and Maven Central. Run from the repository root:
#   powershell -ExecutionPolicy Bypass -File scripts/update-deps.ps1

param(
    [switch]$Apply
)

$ErrorActionPreference = "Stop"
$tomlPath = Join-Path $PSScriptRoot "..\gradle\libs.versions.toml"
$content = Get-Content $tomlPath -Raw

# Map version keys to Maven coordinates for update checks.
$targets = [ordered]@{
    "androidGradlePlugin"     = @{ group = "com.android.application"; artifact = "com.android.application.gradle.plugin"; repo = "google" }
    "androidxCore"            = @{ group = "androidx.core"; artifact = "core-ktx"; repo = "google" }
    "androidxDatastore"       = @{ group = "androidx.datastore"; artifact = "datastore-preferences"; repo = "google" }
    "androidxLifecycle"       = @{ group = "androidx.lifecycle"; artifact = "lifecycle-runtime-ktx"; repo = "google" }
    "androidxActivity"        = @{ group = "androidx.activity"; artifact = "activity-compose"; repo = "google" }
    "androidxComposeBom"      = @{ group = "androidx.compose"; artifact = "compose-bom"; repo = "google" }
    "androidxMaterial3NavSuite" = @{ group = "androidx.compose.material3"; artifact = "material3-adaptive-navigation-suite"; repo = "google" }
    "androidxSplashscreen"    = @{ group = "androidx.core"; artifact = "core-splashscreen"; repo = "google" }
    "androidxTest"            = @{ group = "androidx.test"; artifact = "core"; repo = "google" }
    "androidxTestExt"         = @{ group = "androidx.test.ext"; artifact = "junit"; repo = "google" }
    "androidxTestRunner"      = @{ group = "androidx.test"; artifact = "runner"; repo = "google" }
    "androidxTestEspresso"    = @{ group = "androidx.test.espresso"; artifact = "espresso-core"; repo = "google" }
    "coroutines"              = @{ group = "org.jetbrains.kotlinx"; artifact = "kotlinx-coroutines-test"; repo = "central" }
    "junit"                   = @{ group = "junit"; artifact = "junit"; repo = "central" }
    "kotlin"                  = @{ group = "org.jetbrains.kotlin.plugin.compose"; artifact = "org.jetbrains.kotlin.plugin.compose.gradle.plugin"; repo = "central" }
}

function Get-LatestStableVersion($group, $artifact, $repo) {
    $path = ($group -replace '\.', '/') + "/" + $artifact + "/maven-metadata.xml"
    $baseUrl = if ($repo -eq "google") { "https://dl.google.com/dl/android/maven2" } else { "https://repo1.maven.org/maven2" }
    try {
        [xml]$xml = Invoke-RestMethod -Uri "$baseUrl/$path" -TimeoutSec 15
        $versions = @($xml.metadata.versioning.versions.version) | Where-Object { $_ -notmatch '-(alpha|beta|rc|dev|SNAPSHOT|M\d)' }
        if ($versions.Count -gt 0) {
            return $versions[-1]
        }
    } catch {
        return $null
    }
    return $null
}

$updated = $content
$updatesFound = 0

Write-Output "Checking dependency versions in gradle/libs.versions.toml..."
foreach ($key in $targets.Keys) {
    if ($content -match "(?m)^$key\s*=\s*`"([^`"]+)`"") {
        $current = $Matches[1]
        $meta = $targets[$key]
        $latest = Get-LatestStableVersion $meta.group $meta.artifact $meta.repo
        if ($null -eq $latest) {
            Write-Output "  [SKIP]   $key = $current (could not fetch metadata)"
        } elseif ($latest -ne $current) {
            $updatesFound++
            Write-Output "  [UPDATE] $key : $current -> $latest"
            if ($Apply) {
                $updated = $updated -replace "(?m)^$key\s*=\s*`"$([regex]::Escape($current))`"", "$key = `"$latest`""
            }
        } else {
            Write-Output "  [OK]     $key = $current"
        }
    }
}

if ($Apply -and $updatesFound -gt 0) {
    Set-Content -Path $tomlPath -Value $updated -NoNewline
    Write-Output "`nUpdated $updatesFound version(s). Run ./gradlew testDebugUnitTest lintDebug assembleRelease to verify."
} elseif ($updatesFound -gt 0) {
    Write-Output "`nRun with -Apply to write these updates to gradle/libs.versions.toml."
} else {
    Write-Output "`nAll tracked dependencies are up to date."
}
