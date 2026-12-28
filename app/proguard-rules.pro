# ProGuard / R8 rules for Speech.

# Keep data models used for JSON serialization.
-keep class com.rootlocalghost.speech.data.TranscriptionResult { *; }
-keep class com.rootlocalghost.speech.data.WordTimestamp { *; }

# Keep Jetpack Compose runtime and ViewModel constructors.
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Remove verbose debug logs in release builds.
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}
