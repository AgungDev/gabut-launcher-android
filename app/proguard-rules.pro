# GABUT Launcher ProGuard / R8 Rules

# Preserve all launcher classes, activities, components, and DI
-keep class com.ganz.launcher.** { *; }
-keep interface com.ganz.launcher.** { *; }

# Keep explicit entry points and Android components
-keep public class com.ganz.launcher.MainActivity { *; }
-keep public class com.ganz.launcher.GabutApplication { *; }
-keep public class com.ganz.launcher.core.platform.LockScreenAccessibilityService { *; }
-keep public class com.ganz.launcher.core.platform.LockScreenAlarmReceiver { *; }

# Preserve Room Database, Entities, and Generated DAOs
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# Optimizations for Jetpack Compose & Kotlin Coroutines
-dontwarn androidx.compose.**
-dontwarn kotlinx.coroutines.**
