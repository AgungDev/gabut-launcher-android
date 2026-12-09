# GABUT Launcher ProGuard / R8 Precise Optimization Rules

# Preserve Device Policy Admin Receiver registered in Manifest and invoked via reflection
-keep class com.ganz.launcher.core.platform.LauncherAdminReceiver { *; }

# Preserve DataStore preference models & Enum types used in serialization
-keepclassmembers class com.ganz.launcher.data.LauncherThemeSettings { *; }
-keepclassmembers class com.ganz.launcher.core.design.widget.LauncherWidgetInfo { *; }
-keepclassmembers class com.ganz.launcher.core.platform.AppInfo { *; }
-keepclassmembers enum com.ganz.launcher.core.design.widget.WidgetType { *; }
-keepclassmembers enum com.ganz.launcher.core.design.widget.WidgetSize { *; }
-keepclassmembers enum com.ganz.launcher.feature.appdrawer.AppCategory { *; }

# Optimizations for Jetpack Compose & Kotlin Coroutines
-dontwarn androidx.compose.**
-dontwarn kotlinx.coroutines.**
