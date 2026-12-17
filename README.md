# GABUT LAUNCHER
## Android Launcher — Product Requirements & Implementation Guide

**Project Name:** GABUT LAUNCHER  
**Tagline:** Great Apps, Beautifully Unified Today.  
**Platform:** Android  
**Application Type:** Custom Android Home Launcher  
**Primary Design:** Dark Futuristic Glassmorphism  
**Development Status:** Initial Development

---

# 1. PROJECT OVERVIEW

GABUT LAUNCHER is a custom Android launcher designed with a futuristic dark interface, violet-blue accents, glassmorphism components, and smooth interactions.

The application aims to provide a visually distinctive Android home screen while maintaining native Android application functionality.

The design must closely follow the provided three-panel reference image.

The launcher consists of four primary sections:

1. Lock Screen
2. Home Screen
3. All Applications (App Drawer)
4. Launcher Settings

The implementation must prioritize functional Android integration rather than creating a static UI mockup.

All application information, icons, and launch actions must use actual Android system data.

## Main Objectives

- Create a functional custom Android launcher.
- Reproduce the supplied reference design as closely as possible.
- Display installed applications dynamically.
- Provide customizable visual themes.
- Support wallpaper-based automatic color generation.
- Implement smooth navigation and gestures.
- Preserve native Android application icons.
- Maintain good performance and responsive layouts.

---

# 2. DESIGN REFERENCE

Use the attached image as the primary visual reference.

The reference consists of three smartphone screens:

- Left: Lock Screen.
- Center: Home Screen.
- Right: All Applications.

The implementation should reproduce:

- Overall composition.
- Component positioning.
- Typography hierarchy.
- Icon proportions.
- Background appearance.
- Glass panel transparency.
- Violet-blue lighting effects.
- Spacing and alignment.
- Rounded corners.
- Navigation and gesture indicators.

Do not redesign the interface into a conventional Android launcher.

Do not replace the futuristic visual identity with Material You default styling.

The final interface should remain visually consistent across all three screens.

---

# 3. BRAND IDENTITY

## Application Identity

**Application Name:** GABUT LAUNCHER

**Logo:** GBT

**Tagline:**

Great Apps, Beautifully Unified Today.

## Home Screen Branding

Replace the original reference branding:

- NEXUS → GABUT
- Original star logo → GBT logo

Preserve the original typography style, proportions, and placement.

The GBT logo should be a minimal geometric monogram, not a complicated 3D illustration.

The branding should use violet as its primary accent.

---

# 4. VISUAL DESIGN SYSTEM

## 4.1 Color Palette

Use the following palette as the default launcher theme.

| Element | Color |
|---|---|
| Main Background | #050713 |
| Secondary Background | #10152B |
| Glass Panel | #171B35 |
| Primary Violet | #842BFF |
| Electric Blue | #287BFF |
| Accent Cyan | #36CFFF |
| Primary Text | #FFFFFF |
| Secondary Text | #A8AAC4 |

All colors should be centralized in the theme configuration.

Avoid hardcoding colors inside individual UI components.

## 4.2 Visual Specifications

| Property | Specification |
|---|---|
| Theme | Dark Futuristic |
| Design Style | Glassmorphism |
| Corner Radius | 18–28 dp |
| Icon Container | Rounded Square |
| Shadow | Soft Blue-Violet |
| Border | White, 8–15% opacity |
| Font | Roboto / Inter |
| Wallpaper | Abstract 3D Violet-Blue |
| Animation | Smooth |
| Animation Duration | 250–350 ms |

## 4.3 Glassmorphism

Glass components should include:

- Semi-transparent dark background.
- Subtle blur where supported.
- Thin transparent white border.
- Soft violet-blue shadow.
- Rounded corners.

Blur must be optimized for performance.

Provide a fallback appearance on devices where real-time blur is expensive or unavailable.

## 4.4 Application Icons

IMPORTANT:

Application icons must retain their original appearance.

Examples:

- YouTube must use its original YouTube icon.
- WhatsApp must use its original WhatsApp icon.
- Chrome must use its original Chrome icon.
- Gmail must use its original Gmail icon.

Do not recolor all application icons into a single violet theme.

Use native Android package icons obtained from PackageManager.

The launcher may use rounded containers behind icons, but must not modify their original artwork.

---

# 5. SCREEN 1 — LOCK SCREEN

## 5.1 Overview

Create a minimal futuristic lock screen based on the left panel of the reference image.

The screen must remain visually clean.

Avoid unnecessary widgets and additional information.

IMPORTANT ANDROID LIMITATION:

An ordinary launcher Activity cannot replace Android's real system lock screen or bypass device authentication.

Implement this screen as a visual simulation or companion interface.

Actual device locking and authentication must remain under Android's security mechanisms.

Do not attempt to intercept, replace, or bypass the secure Android lock screen.

## 5.2 Component Specifications

| Component | Specification |
|---|---|
| Status Bar | Time, signal, Wi-Fi, battery |
| Lock Icon | Centered near upper area |
| Digital Clock | 09:41 reference layout |
| Clock Color | White + Violet |
| Date | Indonesian date format |
| Greeting | Selamat Pagi |
| Subtitle | Semoga harimu menyenangkan ✨ |
| Fingerprint | Centered near bottom |
| Unlock Text | Geser untuk membuka |
| Navigation | White gesture bar |

## 5.3 Layout Position

Use screen-relative positioning.

| Component | Approximate Position |
|---|---|
| Status Bar | Top |
| Lock Icon | 8% screen height |
| Digital Clock | 23% screen height |
| Date | Immediately below clock |
| Greeting | 42% screen height |
| Fingerprint | 80% screen height |
| Unlock Instruction | Below fingerprint |

The clock must be the largest visual element.

## 5.4 Clock

- Large digital typography.
- White hour digits.
- Violet minute accent.
- Responsive font sizing.
- Real-time system clock.
- Update automatically.

Do not hardcode 09:41.

The displayed time must always reflect the actual device time.

## 5.5 Date and Greeting

Use Indonesian locale.

Example:

Sel, 09 Des 2025

Greeting must change according to local time:

- Morning: Selamat Pagi
- Afternoon: Selamat Siang
- Evening: Selamat Sore
- Night: Selamat Malam

Subtitle:

Semoga harimu menyenangkan ✨

## 5.6 Unlock Interaction

Implement an upward swipe gesture for the visual simulation.

The application must not claim that this gesture authenticates or unlocks the device.

If authentication is required for an actual protected action, use Android BiometricPrompt or the appropriate Android security mechanism.

---

# 6. SCREEN 2 — HOME SCREEN

## 6.1 Overview

This is the most important screen of GABUT LAUNCHER.

Reproduce the center panel of the supplied reference image.

Maintain the original visual hierarchy and component positioning.

The home screen should provide quick access to applications, shortcuts, search, time, weather, and frequently used applications.

## 6.2 Main Layout

The screen contains:

1. Header and Branding
2. Settings Button
3. Digital Clock
4. Date
5. Weather Widget
6. Search Bar
7. Favorite Applications
8. Shortcut Panel
9. Recent Applications
10. Page Indicator
11. Bottom Dock

## 6.3 Header

Left side:

- GBT logo.
- GABUT text.
- Tagline below the brand name.

Right side:

- Settings button.

Branding:

GABUT

Great Apps, Beautifully Unified Today.

Preserve the typography and proportions from the reference.

## 6.4 Digital Clock

Specifications:

- Approximately 58–66 sp.
- White hour digits.
- Violet minute digits.
- Real-time clock.
- Indonesian date below the clock.

Example:

09:41

Sel, 09 Des 2025

The clock must automatically update.

## 6.5 Weather Widget

Display a glassmorphism weather card.

Components:

- Weather icon.
- Temperature.
- Weather condition.
- Location.

Example:

26°C  
Berawan  
Jakarta

Requirements:

- Weather data must come from a real weather provider.
- Do not hardcode weather information.
- Support loading, error, and unavailable states.
- Obtain location only with appropriate user permission.
- Allow manual location configuration.

Do not introduce an API key without a documented configuration mechanism.

If no weather provider is configured, display a graceful unavailable state.

## 6.6 Search Bar

Create a rounded glass search component.

Elements:

- Google logo.
- Placeholder: Cari aplikasi, web...
- Microphone icon.
- Google Lens icon.

Interactions:

- Tapping the search field opens an application search interface.
- Search can find installed applications.
- Web search can be opened through an appropriate Android search intent.
- Microphone must use a supported Android speech recognition intent.
- Google Lens must only be activated when an appropriate application or supported intent is available.

Do not implement fake buttons.

Unavailable integrations must provide a graceful fallback.

## 6.7 Favorite Applications

Create a glass panel with:

- Title: Aplikasi Favorit
- Four application icons.
- Application names.
- Management arrow button.

Requirements:

- Favorites must be configurable.
- Store favorite package names persistently.
- Load actual application icons and labels.
- Allow applications to be launched by tapping.
- Allow users to change favorite applications.

Default favorite applications must be derived from available installed applications or configured by the user.

Do not assume that every device has the same applications.

## 6.8 Shortcut Panel

Position the shortcut panel to the right of the favorites panel.

Title:

Shortcut

Items:

1. Bersihkan Memori
2. Kunci Layar
3. Pengaturan

Implementation requirements:

**Bersihkan Memori**

Android does not allow ordinary applications to arbitrarily force-stop other applications or guarantee RAM cleanup.

Do not implement misleading RAM-cleaning behavior.

Use a legitimate supported alternative, such as opening the appropriate system settings or providing a lightweight launcher cache-management function.

**Kunci Layar**

Use an Android-supported device-lock mechanism where available.

Device locking may require device administrator privileges and explicit user activation.

Do not silently activate device administrator privileges.

Provide a clear explanation before requesting additional privileges.

**Pengaturan**

Open GABUT LAUNCHER settings.

## 6.9 Recent Applications

Title:

Aplikasi Terbaru

Display up to five recent applications.

Each item contains:

- Original application icon.
- Application name.

Requirements:

- Horizontal scrolling.
- Tap to launch.
- Dynamic application data.
- Persistent recent-launch history.

Do not assume unrestricted access to Android's system-wide recent-task list.

For the initial implementation, maintain recent applications using launch history recorded by GABUT LAUNCHER itself.

If UsageStatsManager is introduced later, request the required special access explicitly and explain its purpose.

## 6.10 Page Indicator

Display small dots representing the available Home Screen pages.

Specifications:

- Active page uses violet.
- Inactive pages use muted gray.
- Smooth transition.

The Home Screen must support three horizontal pages.

The main dashboard is the default page.

Other pages may contain additional launcher widgets or user-configurable content.

Do not confuse these three Home pages with the four main launcher sections.

## 6.11 Bottom Dock

Create a glass capsule dock with five icons:

1. Phone
2. Messages
3. App Drawer
4. Camera
5. Settings

Requirements:

- Rounded capsule background.
- Transparent glass appearance.
- Original application icons.
- Consistent spacing.
- Smooth press animation.

The App Drawer button must open All Applications.

If a particular application is unavailable, allow the user to configure the dock item.

---

# 7. SCREEN 3 — ALL APPLICATIONS

## 7.1 Overview

Reproduce the right panel of the supplied reference image.

This screen must display all available installed applications dynamically.

Do not limit the application list to 20, 24, or any other fixed number.

The application list must be obtained from Android PackageManager.

## 7.2 Layout Components

1. Status Bar
2. Search Bar
3. Category Tabs
4. Application Grid
5. Alphabet Index
6. Navigation Bar

IMPORTANT:

The App Drawer must not display:

- Recent Applications.
- Bottom Dock.
- Home Screen Shortcut Panel.

Use the available screen area for the application grid.

## 7.3 Application Discovery

Use Android PackageManager to discover applications that can be launched.

Recommended discovery approach:

- Query applications with ACTION_MAIN and CATEGORY_LAUNCHER.
- Retrieve application labels.
- Retrieve original application icons.
- Retrieve package names.
- Filter duplicate entries where necessary.
- Sort alphabetically.

Use the appropriate modern PackageManager APIs.

Account for Android package visibility restrictions introduced in Android 11.

If broad application visibility is required, configure QUERY_ALL_PACKAGES only when justified by the launcher functionality and applicable Google Play policies.

Do not assume that querying PackageManager automatically grants unrestricted visibility into every installed package.

## 7.4 Application Grid

Specifications:

| Property | Value |
|---|---|
| Columns | 4 |
| Icon Size | 54–62 dp |
| Horizontal Spacing | 18–24 dp |
| Vertical Spacing | 24–30 dp |
| Application Name | 12–14 sp |
| Name Lines | Maximum 2 |
| Scrolling | Vertical |

Each grid item contains:

- Original application icon.
- Application name.
- Rounded-square visual container.

The grid must support an unlimited number of discovered applications within available device memory and practical UI performance limits.

Use lazy rendering rather than rendering all application items simultaneously.

## 7.5 Application Categories

Implement four category tabs:

**Semua**

Display all discoverable launchable applications.

**Favorit**

Display applications selected as favorites.

**Sistem**

Display applications classified as system applications.

**Media**

Display multimedia applications.

For Media, use an appropriate classification strategy based on available application information and configurable rules.

Do not assume every application has reliable category metadata.

Category filtering must update the grid without reloading the entire launcher.

## 7.6 Alphabet Index

Position the alphabet index on the right side.

Characters:

# A B C D E F G H I J K L M N O P Q R S T U V W X Y Z

Behavior:

- Tapping a letter scrolls to the first matching application.
- Alphabet index must follow the currently filtered and sorted list.
- Missing letters must not cause crashes.
- Active letter uses a violet highlight.
- Inactive letters use secondary text color.

Implement efficient section indexing.

## 7.7 Search Applications

Search must filter applications dynamically.

Search criteria:

- Application name.
- Application package name, if useful.

Requirements:

- Real-time filtering.
- Case-insensitive matching.
- Clear search button.
- Empty state when no results exist.
- Preserve the selected category where appropriate.

## 7.8 Application Interaction

**Single Tap**

Launch the selected application using its launch intent.

**Long Press**

Open an application context menu.

Possible actions:

- Open.
- App Info.
- Add to Favorites.
- Remove from Favorites.
- Uninstall, when supported and permitted by Android.

Do not implement actions that require unsupported permissions or privileged system access.

---

# 8. SCREEN 4 — LAUNCHER SETTINGS

## 8.1 Overview

Create a dedicated settings interface.

The settings screen must follow the same dark futuristic glassmorphism design.

Provide controls for customizing the launcher appearance and behavior.

## 8.2 Settings Categories

Organize settings into the following sections:

1. Appearance
2. Wallpaper
3. Color Palette
4. Home Screen
5. Application Drawer
6. Gestures
7. Default Applications
8. About GABUT

## 8.3 Visual Theme Configuration

Provide two theme configuration modes.

**Automatic Mode**

Generate the launcher color palette from the currently applied wallpaper.

The generated palette should update relevant UI elements while preserving readable text contrast.

**Manual Mode**

Allow users to customize each color individually.

Manual configuration must not be overwritten automatically unless the user explicitly switches back to Automatic Mode.

## 8.4 Color Palette Controls

Provide the following configurable colors:

| Element | Default |
|---|---|
| Background Utama | #050713 |
| Background Sekunder | #10152B |
| Panel Glass | #171B35 |
| Primary Violet | #842BFF |
| Electric Blue | #287BFF |
| Accent Cyan | #36CFFF |
| Text Utama | #FFFFFF |
| Text Sekunder | #A8AAC4 |

Each color setting should support:

- Color preview.
- HEX value.
- Manual color selection.
- Copy HEX button.
- Reset to default.

Changes should be reflected in the launcher preview.

## 8.5 Automatic Wallpaper Color Generation

Allow users to select a wallpaper from their device.

Use Android wallpaper-related APIs or an appropriate color extraction mechanism.

Generate a harmonious color palette containing:

- Main background.
- Secondary background.
- Glass panel.
- Primary accent.
- Secondary accent.
- Text colors.

Preserve the dark futuristic visual identity.

Do not allow generated colors to reduce text readability.

If automatic extraction fails, fall back to the default palette.

## 8.6 Wallpaper Settings

Allow users to:

- Select a wallpaper.
- Preview wallpaper.
- Apply wallpaper.
- Restore default wallpaper.

Wallpaper selection should use Android's supported document or photo selection mechanism.

## 8.7 Persistent Settings

All user settings must persist after:

- Application restart.
- Device restart.
- Launcher process recreation.

Use an appropriate persistent storage mechanism such as DataStore.

Do not store user configuration only in temporary UI state.

---

# 9. NAVIGATION AND GESTURES

## 9.1 Main Navigation

GABUT LAUNCHER has four primary sections:

1. Lock Screen simulation.
2. Home Screen.
3. All Applications.
4. Settings.

The launcher must support Android's normal Home navigation behavior.

Register the application as a HOME launcher using the appropriate Android intent filters and ensure it can be selected as the default launcher.

## 9.2 Navigation Flow

Lock Screen simulation:

Swipe up → Enter the launcher experience.

Home Screen:

Swipe up → Open All Applications.

App Drawer:

Swipe down → Return to Home Screen.

Tap application → Launch application.

Tap settings → Open launcher settings.

## 9.3 Gesture Requirements

| Gesture | Expected Result |
|---|---|
| Swipe Up from Home | Open App Drawer |
| Swipe Down from App Drawer | Return Home |
| Tap Application | Launch Application |
| Long Press Application | Open Context Menu |
| Tap Search | Focus Search |
| Swipe Horizontal on Home | Change Home Page |
| Tap Settings | Open Launcher Settings |

Gestures must not conflict with Android system navigation gestures.

Support Android Back navigation.

---

# 10. ANDROID PLATFORM INTEGRATION

## 10.1 Default Launcher

Configure GABUT LAUNCHER as a valid Android HOME application.

Requirements:

- Correct HOME intent filter.
- Application selectable from Android default Home settings.
- Correct handling of launcher startup.
- Correct handling of Android Back and Home navigation.
- No assumptions that the application is already the default launcher.

## 10.2 Status Bar and Navigation Bar

Respect Android system UI behavior.

The status bar should remain visible where required by the design.

Use edge-to-edge layout carefully.

Do not draw application content over system bars without proper insets handling.

The navigation gesture bar must remain compatible with the device's system navigation mode.

## 10.3 PackageManager

Create a dedicated application discovery layer.

It should handle:

- Application discovery.
- Application labels.
- Application icons.
- Package names.
- System application classification.
- Launch intents.
- Application availability changes.

Handle applications being installed, updated, or uninstalled.

Refresh the application list when necessary.

## 10.4 Application Launching

Before launching an application:

- Validate that the package is still available.
- Retrieve the appropriate launch intent.
- Handle missing or disabled applications.
- Provide graceful error handling.

Never crash the launcher because an application was removed after the list was loaded.

## 10.5 Permissions

Request permissions only when required.

Possible permissions and special access include:

- Package visibility.
- Location for weather.
- Notification access only if a future feature genuinely requires it.
- Usage access only if implementing system usage statistics.
- Device administrator privileges only if implementing an explicitly enabled device-lock feature.

Do not request unnecessary permissions.

Do not use Accessibility Service as a workaround for ordinary launcher functionality.

---

# 11. TECHNICAL ARCHITECTURE

Before implementing features, inspect the existing Android Studio project.

Determine:

- Existing programming language.
- UI framework.
- Minimum SDK.
- Target SDK.
- Gradle configuration.
- Existing dependencies.
- Application package name.

Do not replace an existing working architecture without a clear technical reason.

If the project is empty, prefer:

- Kotlin.
- Jetpack Compose.
- Material 3 as a component foundation, with custom visual styling.
- AndroidX libraries.

## 11.1 Suggested Architecture

Use a modular and maintainable structure.

Suggested package organization:

```text
com.gabut.launcher/
│
├── core/
│   ├── design/
│   │   ├── theme/
│   │   ├── colors/
│   │   ├── typography/
│   │   └── components/
│   │
│   ├── platform/
│   │   ├── PackageManagerHelper.kt
│   │   ├── LauncherIntentHelper.kt
│   │   └── SystemUiHelper.kt
│   │
│   └── data/
│
├── feature/
│   ├── lockscreen/
│   ├── home/
│   ├── appdrawer/
│   ├── settings/
│   ├── wallpaper/
│   ├── weather/
│   └── search/
│
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
│
├── data/
│   ├── repository/
│   ├── local/
│   └── preferences/
│
└── MainActivity.kt
```

This is a suggested structure, not a requirement to create unnecessary abstractions.

Keep components separated by responsibility.

## 11.2 State Management

Use a predictable state-management approach.

Recommended:

- ViewModel.
- StateFlow.
- Repository.
- DataStore.

Avoid tightly coupling UI components with Android system APIs.

## 11.3 Performance

The launcher should:

- Start quickly.
- Avoid unnecessary background work.
- Avoid repeatedly querying PackageManager.
- Cache application metadata and icons where appropriate.
- Use lazy rendering for application grids.
- Avoid excessive blur and shadow rendering.
- Avoid memory leaks.
- Handle process recreation.
- Avoid unnecessary recomposition.

## 11.4 Adaptive Layout

The interface must support different Android screen sizes.

Test:

- Standard smartphone screens.
- Small smartphone screens.
- Large smartphone screens.
- Different screen densities.
- Portrait orientation.

Use dp and sp appropriately.

Do not rely on fixed pixel positions.

Preserve the design hierarchy when adapting to different screen sizes.

---

# 12. DATA AND PERSISTENCE

The following information should be persisted locally:

| Data | Storage |
|---|---|
| Favorite Applications | Local Storage |
| Recent Launch History | Local Storage |
| Selected Wallpaper | Persistent URI / Settings |
| Manual Color Palette | DataStore |
| Theme Mode | DataStore |
| Home Screen Configuration | DataStore |
| Dock Configuration | DataStore |
| User Preferences | DataStore |

Application icons and labels should be retrieved from Android rather than manually maintained as static assets.

The launcher should continue functioning when internet access is unavailable.

Weather and web search may require connectivity.

---

# 13. ANIMATION AND INTERACTION DESIGN

Use smooth, subtle animations.

Recommended duration:

250–350 ms.

Examples:

- Page transitions.
- App Drawer opening and closing.
- Icon press feedback.
- Settings navigation.
- Favorite management.
- Theme changes.
- Search focus.
- Panel transitions.

Animations should feel lightweight and responsive.

Avoid excessive bouncing, spinning, or distracting visual effects.

Respect Android animation scale settings where possible.

---

# 14. DEVELOPMENT PHASES

Implement the project incrementally.

Do not attempt to build all features in one large implementation step.

## Phase 1 — Foundation

- Inspect existing project.
- Establish the application architecture.
- Configure Android HOME intent filter.
- Implement the main navigation.
- Establish the default design system.
- Implement wallpaper background.

**Expected Result:** A functional launcher shell.

## Phase 2 — Home Screen

- GBT branding.
- GABUT header.
- Digital clock.
- Date.
- Weather widget interface.
- Search bar.
- Favorite applications.
- Shortcut panel.
- Recent applications.
- Page indicator.
- Bottom dock.

**Expected Result:** Home Screen closely matching the reference image.

## Phase 3 — Application Drawer

- PackageManager integration.
- Dynamic application discovery.
- Original application icons.
- Four-column grid.
- Search.
- Category tabs.
- Alphabet index.
- Long-press menu.
- Application launching.

**Expected Result:** A functional App Drawer displaying actual available applications.

## Phase 4 — Settings

- Manual theme configuration.
- Automatic wallpaper color generation.
- Color picker.
- HEX editor.
- Wallpaper selection.
- Persistent configuration.
- Launcher preferences.

**Expected Result:** A configurable launcher.

## Phase 5 — Lock Screen Simulation

- Clock.
- Date.
- Greeting.
- Fingerprint visual.
- Unlock gesture.
- Android security integration where appropriate.

**Expected Result:** A visual lock screen companion without replacing Android's secure lock screen.

## Phase 6 — Optimization and Testing

- Performance optimization.
- Memory management.
- UI consistency.
- Gesture testing.
- Application discovery testing.
- Theme persistence.
- Device compatibility.
- Crash testing.

**Expected Result:** Stable and production-ready launcher candidate.

---

# 15. TESTING REQUIREMENTS

Test the following scenarios.

## Home Screen

- Clock updates correctly.
- Date uses Indonesian locale.
- Weather handles unavailable data.
- Favorite applications launch correctly.
- Dock applications launch correctly.
- Settings button works.
- Home page gestures work.
- Theme changes update the UI.

## App Drawer

- All discoverable launchable applications are displayed.
- No fixed application limit is introduced.
- Icons match installed applications.
- Application names are correct.
- Search works.
- Categories work.
- Alphabet navigation works.
- Application launch works.
- Long-press menu works.
- Empty states are handled.

## Settings

- Manual palette changes work.
- Automatic palette generation works.
- Wallpaper selection works.
- Settings persist after restart.
- Reset to default works.

## Android Integration

- Can be selected as default launcher.
- Works after device restart.
- Handles Android Back navigation.
- Handles missing applications.
- Does not crash when applications are installed or removed.
- Does not bypass Android security.

---

# 16. IMPORTANT DEVELOPMENT RULES

The Android Studio Agent must follow these rules.

1. Do not implement a static mockup as the final application.
2. Do not use hardcoded application lists.
3. Do not use fake application icons.
4. Do not recolor original application icons.
5. Do not hardcode clock or date values.
6. Do not hardcode weather information.
7. Do not create nonfunctional buttons.
8. Do not claim to clean RAM using unsupported Android APIs.
9. Do not bypass Android authentication.
10. Do not request unnecessary permissions.
11. Do not remove existing working functionality without justification.
12. Do not introduce unnecessary dependencies.
13. Do not put all implementation logic inside one Activity.
14. Do not ignore loading, empty, and error states.
15. Do not sacrifice performance for visual effects.

## Agent Workflow

Before changing code:

1. Inspect the project structure.
2. Read existing source files.
3. Understand existing dependencies.
4. Identify the current implementation state.
5. Prepare a concise implementation plan.

During development:

1. Implement one phase at a time.
2. Build after completing each major phase.
3. Resolve compilation errors before moving forward.
4. Test actual Android behavior.
5. Keep the project maintainable.

After implementation:

1. Summarize completed features.
2. List modified and created files.
3. Explain required permissions.
4. Identify incomplete features.
5. Report known Android limitations.
6. Provide build and testing instructions.

Do not claim a feature is completed if it only has a visual representation without functional behavior.

---

# 17. DEFINITION OF DONE

GABUT LAUNCHER is considered functionally complete when:

- The application can be selected as the default Android launcher.
- Home Screen closely matches the supplied reference.
- GBT and GABUT branding are correctly implemented.
- The three primary visual pages are available.
- All discoverable launchable applications are displayed dynamically.
- Original application icons are preserved.
- Search and application launching work.
- Favorites and dock are configurable.
- Settings support manual and automatic visual themes.
- Wallpaper selection works.
- User preferences persist.
- Gestures and navigation work.
- Android system security is respected.
- The application remains stable across supported devices.

**Final Priority:**

Visual accuracy + real Android functionality + performance + maintainability.

GABUT LAUNCHER should feel like a complete Android launcher, not merely a beautiful screenshot recreated in an Activity.