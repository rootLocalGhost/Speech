package com.rootlocalghost.speech.data

import androidx.compose.runtime.Immutable

@Immutable
data class ChangelogEntry(
    val version: String,
    val date: String,
    val summary: String,
    val changes: List<String>
)

object AppChangelog {
    val entries: List<ChangelogEntry> = listOf(
        ChangelogEntry(
            version = "2.0.0",
            date = "2026-12-29",
            summary = "Signature Lime redesign, persistence, security fixes, and font options.",
            changes = listOf(
                "Added signature Lime theme as default with Light, Dark, and Black (AMOLED) modes.",
                "Added optional dynamic colors in Settings.",
                "Bundled Plus Jakarta Sans, Inter, and JetBrains Mono locally alongside Google Sans Flex and System font.",
                "Saved settings with DataStore and transcript history in app-private storage.",
                "Fixed audio recorder stop race condition and buffer allocation churn.",
                "Fixed path traversal and MediaCodec buffer issues in audio import.",
                "Added timeout, cancellation cleanup, and language allowlist to Whistle engine.",
                "Wired auto-copy, word/segment timestamp display, and real-time voice level sensitivity.",
                "Added Material 3 Expressive shapes, spring motion, and in-app changelog viewer.",
                "Removed duplicate native binaries and enabled R8 minification for smaller release APKs.",
                "Changed license from PolyForm Noncommercial License 1.0.0 to AGPL-3.0."
            )
        ),
        ChangelogEntry(
            version = "1.5.0",
            date = "2026-11-20",
            summary = "Microphone logo update and splash launch animation.",
            changes = listOf(
                "Updated SpeechLogo vector and soundwave animation.",
                "Added shared WAV header helper and unit tests.",
                "Switched license to PolyForm Noncommercial 1.0.0."
            )
        ),
        ChangelogEntry(
            version = "1.0.0",
            date = "2026-10-01",
            summary = "Initial on-device transcription release.",
            changes = listOf(
                "Added live microphone recording and local audio file import.",
                "Added offline Whistle transcription engine with word timestamps."
            )
        )
    )
}
