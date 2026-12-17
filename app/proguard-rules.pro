# GABUT Launcher R8 / ProGuard Rules
#
# Notes:
# - Android components declared in AndroidManifest.xml (MainActivity, GabutApplication,
#   LockScreenAccessibilityService, LockScreenAlarmReceiver) are kept automatically by AAPT2.
# - Room, AndroidX, Jetpack Compose, and Kotlin Coroutines ship their own embedded
#   consumer keep rules; avoid blanket package-wide -keep rules so R8 can shrink,
#   inline, and optimize app bytecode in full mode.

# Retain readable stack trace file names and line numbers for Play Console crash symbolication
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Strip verbose and debug Android Log calls from release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
